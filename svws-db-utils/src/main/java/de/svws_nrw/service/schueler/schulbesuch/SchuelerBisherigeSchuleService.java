package de.svws_nrw.service.schueler.schulbesuch;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchSchule;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.data.schule.DataSchulen;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerAbgaenge;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.schulbesuch.SchuelerBisherigeSchuleMapper;
import de.svws_nrw.repo.schueler.schulbesuch.SchuelerBisherigeSchuleRepository;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung der bisher besuchten Schulen eines Schülers.
 * <p>
 * Stellt das Lesen, Erstellen, Aktualisieren und Löschen der Einträge bereit, validiert die Eingaben
 * und löst Schulen und Entlassgründe über ihre Kataloge auf.
 */
public final class SchuelerBisherigeSchuleService {

	private static final String ID_SCHULE_MISSING = "idSchule ist ein Pflichtfeld.";

	private static final String DATUM_BIS_BEFORE_DATUM_VON = "Das Enddatum %s darf nicht vor dem Startdatum %s liegen";

	private final SchuelerBisherigeSchuleRepository repository;
	private final SchuelerBisherigeSchuleMapper mapper;

	private final DataSchulen dataSchulen;
	private final EntlassgrundService entlassgrundService;

	/**
	 * Erstellt einen neuen {@code SchuelerBisherigeSchuleService}.
	 * <p>
	 * Schulen und Entlassgründe werden beim Erzeugen einmalig aus den übergebenen
	 * Katalog-Datenquellen in Maps überführt, um spätere Lookups effizient zu halten.
	 * </p>
	 *
	 * @param repository                  das Repository für {@link DTOSchuelerAbgaenge}-Einträge
	 * @param mapper                      der Mapper zur Konvertierung zwischen Entity und API-Modell
	 * @param dataSchulen                 Datenquelle für den Schulkatalog (Lookup via Schulnummer)
	 * @param entlassgrundService         Service für den Entlassgrundkatalog (Lookup via Bezeichnung)
	 */
	public SchuelerBisherigeSchuleService(
			final SchuelerBisherigeSchuleRepository repository,
			final SchuelerBisherigeSchuleMapper mapper,
			final DataSchulen dataSchulen,
			final EntlassgrundService entlassgrundService) {
		this.mapper = mapper;
		this.repository = repository;
		this.dataSchulen = dataSchulen;
		this.entlassgrundService = entlassgrundService;
	}

	/**
	 * Gibt alle bisherigen Schulen eines Schülers als API-Modelle zurück.
	 *
	 * @param idSchueler die ID des Schülers
	 * @return Liste der bisherigen Schulen, leer wenn keine vorhanden
	 */
	public List<SchuelerSchulbesuchSchule> getAllByIdSchueler(final Long idSchueler) {
		final var schulenBySchulnummer = this.dataSchulen.getAllEntities()
				.stream()
				.collect(Collectors.toMap(s -> s.SchulNr, s -> s));
		final var entlassartenByBezeichnung = this.entlassgrundService.getIdsByBezeichnung();
		return this.repository
				.getAllByIdSchueler(idSchueler)
				.stream()
				.map(s -> this.map(s, schulenBySchulnummer, entlassartenByBezeichnung))
				.toList();
	}

	/**
	 * Gibt alle bisherigen Schulen mehrerer Schüler als API-Modelle zurück.
	 *
	 * @param idsSchueler die IDs der Schüler
	 * @return die bisherigen Schulen, zugeordnet zur ID des Schülers. Schüler ohne bisherige Schulen sind nicht enthalten
	 */
	public Map<Long, List<SchuelerSchulbesuchSchule>> getMapByIdsSchueler(final Collection<Long> idsSchueler) {
		final var schulenBySchulnummer = this.dataSchulen.getAllEntities()
				.stream()
				.collect(Collectors.toMap(s -> s.SchulNr, s -> s));
		final var entlassartenByBezeichnung = this.entlassgrundService.getIdsByBezeichnung();

		return this.repository
				.getAllByIdsSchueler(idsSchueler)
				.stream()
				.collect(Collectors.groupingBy(s -> s.idSchueler,
						Collectors.mapping(s -> this.map(s, schulenBySchulnummer, entlassartenByBezeichnung), Collectors.toList())));
	}

	private SchuelerSchulbesuchSchule map(
			final DTOSchuelerAbgaenge entity,
			final Map<String, DTOSchuleNRW> schulenBySchulnummer,
			final Map<String, Long> entlassartenByBezeichnung) {
		final var idEntlassgrund = Optional.ofNullable(entity.bezeichnungEntlassgrund)
				.map(entlassartenByBezeichnung::get)
				.orElse(null);
		final var idSchule = Optional.ofNullable(entity.schulnummer)
				.map(schulenBySchulnummer::get)
				.map(s -> s.ID)
				.orElse(null);
		return this.mapper.toApi(entity, idEntlassgrund, idSchule);
	}

	/**
	 * Erstellt einen neuen Eintrag einer bisherigen Schule.
	 * Validiert die Eingabedaten und erstellt den Eintrag in einer Transaktion.
	 *
	 * @param dto die Daten für den neuen Eintrag
	 * @return der erstellte Eintrag
	 */
	public SchuelerSchulbesuchSchule create(final SchuelerBisherigeSchuleCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var bisherigeSchule = this.validateCreate(dto);
			final var created = this.repository.create(bisherigeSchule);
			return this.mapper.toApi(created, dto.idEntlassgrund, dto.idSchule);
		});
	}

	/**
	 * Erstellt mehrere neue Einträge bisheriger Schulen.
	 * Validiert die Eingabedaten und erstellt die Einträge in einer Transaktion. Ist ein Eintrag ungültig, so wird keiner erstellt.
	 *
	 * @param dtos die Daten für die neuen Einträge
	 * @return die erstellten Einträge
	 */
	public List<SchuelerSchulbesuchSchule> createMultiple(final List<SchuelerBisherigeSchuleCreateRequest> dtos) {
		return TransactionSupport.transactional(() -> {
			final var created = this.repository.create(dtos.stream().map(this::validateCreate).toList());
			return IntStream.range(0, dtos.size())
					.mapToObj(i -> this.mapper.toApi(created.get(i), dtos.get(i).idEntlassgrund, dtos.get(i).idSchule))
					.toList();
		});
	}

	/**
	 * Aktualisiert einen bestehenden Eintrag einer bisherigen Schule teilweise (PATCH).
	 * Nur die im Request angegebenen Felder werden aktualisiert.
	 * Die Operation wird in einer Transaktion ausgeführt.
	 * <p>
	 * Schule und Entlassgrund werden anhand ihrer IDs validiert und aufgelöst,
	 * bevor der Mapper die übrigen Felder auf die Entity anwendet.
	 * </p>
	 *
	 * @param id  die ID des zu aktualisierenden Eintrags
	 * @param dto die zu aktualisierenden Felder
	 * @return der aktualisierte Eintrag als API-Modell
	 */
	public SchuelerSchulbesuchSchule patch(final long id, final SchuelerBisherigeSchulePatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.getById(id);
			validateAndResolvePatch(entity, dto);
			mapper.patch(dto, entity);
			return this.mapper.toApi(
					entity,
					dto.idEntlassgrund.orElseGet(() -> this.findIdEntlassgrund(entity.bezeichnungEntlassgrund).orElse(null)),
					dto.idSchule.orElseGet(() -> this.dataSchulen.getEntityBySchulnummer(entity.schulnummer).ID)
			);
		});
	}

	private void validateAndResolvePatch(final DTOSchuelerAbgaenge entity, final SchuelerBisherigeSchulePatchRequest dto) {
		dto.idSchule.ifPresent(idSchule ->
				entity.schulnummer = this.validateAndResolveSchulnummer(idSchule));

		dto.idEntlassgrund.ifPresent(idEntlassgrund ->
				entity.bezeichnungEntlassgrund = this.validateAndResolveEntlassgrund(idEntlassgrund));

		final var effectiveDatumVon = dto.datumVon.orElse(entity.datumVon);
		final var effectiveDatumBis = dto.datumBis.orElse(entity.datumBis);
		this.validateDatumBis(effectiveDatumBis, effectiveDatumVon);
	}

	/**
	 * Löscht mehrere Einträge bisheriger Schulen anhand ihrer IDs.
	 * Die Operation wird in einer Transaktion ausgeführt.
	 *
	 * @param idsToDelete die Liste der IDs der zu löschenden Einträge bisheriger Schulen
	 * @return eine Liste von Antworten mit dem Status jeder Löschoperation, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() -> {
			final var entitiesToDelete = repository.findListByIds(idsToDelete);

			return repository.delete(entitiesToDelete)
					.stream()
					.map(entry -> createResponseLog(entry.id))
					.sorted(Comparator.comparingLong(response -> response.id))
					.toList();
		});
	}

	private DTOSchuelerAbgaenge validateCreate(final SchuelerBisherigeSchuleCreateRequest dto) {
		final var bezeichnungEntlassgrund = this.validateAndResolveEntlassgrund(dto.idEntlassgrund);
		final var schulnummer = this.validateAndResolveSchulnummer(dto.idSchule);
		this.validateDatumBis(dto.datumBis, dto.datumVon);
		return this.mapper.toDomain(dto, bezeichnungEntlassgrund, schulnummer);
	}

	private String validateAndResolveEntlassgrund(final Long idEntlassgrund) {
		if (idEntlassgrund == null) {
			return null;
		}
		return this.entlassgrundService.getBezeichnungById(idEntlassgrund);
	}

	private Optional<Long> findIdEntlassgrund(final String bezeichnung) {
		return Optional.ofNullable(bezeichnung)
				.map(this.entlassgrundService::getIdByBezeichnung);
	}

	private String validateAndResolveSchulnummer(final Long idSchule) {
		if (idSchule == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, ID_SCHULE_MISSING);
		}
		return this.dataSchulen.getEntityById(idSchule).SchulNr;
	}

	private void validateDatumBis(final String datumBis, final String datumVon) {
		if ((datumVon != null) && (datumBis != null)) {
			final var von = LocalDate.parse(datumVon);
			final var bis = LocalDate.parse(datumBis);
			if (bis.isBefore(von)) {
				throw new ApiOperationException(Response.Status.BAD_REQUEST, DATUM_BIS_BEFORE_DATUM_VON.formatted(bis, von));
			}
		}
	}

	private static LongIdOperationResponse createResponseLog(final long id) {
		final var log = new LongIdOperationResponse();
		log.id = id;
		log.success = true;
		return log;
	}

}
