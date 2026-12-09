package de.svws_nrw.service.schueler.schulbesuch;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchMerkmal;
import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchSchule;
import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchsdaten;
import de.svws_nrw.asd.types.jahrgang.PrimarstufeSchuleingangsphaseBesuchsjahre;
import de.svws_nrw.asd.types.schueler.Einschulungsart;
import de.svws_nrw.asd.types.schueler.Hochschulabschluss;
import de.svws_nrw.asd.types.schueler.Uebergangsempfehlung;
import de.svws_nrw.asd.types.schule.Fachklasse;
import de.svws_nrw.asd.types.schule.Kindergartenbesuch;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.SchulabschlussBerufsbildend;
import de.svws_nrw.core.utils.DateUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.data.schule.DataSchulen;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.schulbesuch.SchulbesuchMapper;
import de.svws_nrw.mapper.schueler.schulbesuch.SchulbesuchMappingContext;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import jakarta.ws.rs.core.Response.Status;
import org.apache.commons.lang3.StringUtils;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Service für die Verwaltung der Schulbesuchsdaten von Schülern.
 * <p>
 * Stellt das Lesen und teilweise Aktualisieren (PATCH) der Daten bereit, validiert die Eingaben
 * und löst Schulen und Entlassgründe über ihre Kataloge auf.
 */
public final class SchuelerSchulbesuchService {

	private static final String SCHUELER_NOT_FOUND = "Kein Schüler zur ID %d gefunden.";

	private final SchuelerRepository repository;
	private final SchuelerMerkmalService schuelerMerkmalService;
	private final SchuelerBisherigeSchuleService schuelerBisherigeSchuleService;

	private final EntlassgrundService entlassgrundService;
	private final DataSchulen dataSchulen;

	private final SchulbesuchMapper mapper;

	/**
	 * Constructor
	 *
	 * @param schuelerRepository schuelerRepository
	 * @param schuelerMerkmalService schuelerMerkmalService
	 * @param schuelerBisherigeSchuleService bisherigeSchuleService
	 * @param entlassgrundService Service für den Entlassgrundkatalog
	 * @param dataSchulen dataSchulen
	 * @param schulbesuchMapper schulbesuchMapper
	 */
	public SchuelerSchulbesuchService(
			final SchuelerRepository schuelerRepository,
			final SchuelerMerkmalService schuelerMerkmalService,
			final SchuelerBisherigeSchuleService schuelerBisherigeSchuleService,
			final EntlassgrundService entlassgrundService,
			final DataSchulen dataSchulen,
			final SchulbesuchMapper schulbesuchMapper) {
		this.repository = schuelerRepository;
		this.schuelerMerkmalService = schuelerMerkmalService;
		this.schuelerBisherigeSchuleService = schuelerBisherigeSchuleService;
		this.entlassgrundService = entlassgrundService;
		this.dataSchulen = dataSchulen;
		this.mapper = schulbesuchMapper;
	}

	/**
	 * Ruft alle Schulbesuch-Entitäten für den Schüler mit der gegebenen ID ab.
	 *
	 * @param id id
	 * @return alle Schulbesuch-Entitäten für den Schüler mit der gegebenen ID
	 */
	public SchuelerSchulbesuchsdaten getById(final long id) {
		final var schueler = getSchueler(id);
		return this.map(schueler, getSchulenBySchulnummer(), this.entlassgrundService.getIdsByBezeichnung());
	}

	/**
	 * Ruft alle Schulbesuch-Entitäten für die Schüler mit den gegebenen IDs ab.
	 *
	 * @param ids ids
	 * @return alle Schulbesuch-Entitäten für die Schüler mit der gegebenen IDs
	 */
	public List<SchuelerSchulbesuchsdaten> getByIds(final List<Long> ids) {
		if ((ids == null) || ids.isEmpty()) {
			return Collections.emptyList();
		}
		final var schueler = this.repository.findListByIds(ids);
		if (schueler.isEmpty()) {
			return Collections.emptyList();
		}
		return mapMultiple(schueler).stream()
				.sorted(Comparator.comparing(s -> s.id))
				.toList();
	}

	/**
	 * Aktualisiert einen bestehenden Eintrag eines Schülers teilweise (PATCH).
	 * Nur die im Request angegebenen Felder werden aktualisiert.
	 * Die Operation wird in einer Transaktion ausgeführt.
	 *
	 * @param idSchueler  die ID des zu aktualisierenden Eintrags
	 * @param patchRequest die zu aktualisierenden Felder
	 * @return der aktualisierte Eintrag als API-Modell
	 */
	public SchuelerSchulbesuchsdaten patch(final long idSchueler, final SchuelerSchulbesuchPatchRequest patchRequest) {
		return TransactionSupport.transactional(() -> {
			final var schueler = getSchueler(idSchueler);
			validateAndResolvePatch(schueler, patchRequest);
			mapper.patch(patchRequest, schueler);
			return map(schueler, getSchulenBySchulnummer(), this.entlassgrundService.getIdsByBezeichnung());
		});
	}

	/**
	 * Aktualisiert die Schulbesuchsdaten mehrerer Schüler teilweise (PATCH).
	 * Die Operation wird in einer Transaktion ausgeführt. Ist ein Patch ungültig, so wird keiner ausgeführt.
	 *
	 * @param patchRequests die zu aktualisierenden Felder, jeweils mit der ID des Schülers
	 * @return die aktualisierten Schulbesuchsdaten als API-Modelle
	 */
	public List<SchuelerSchulbesuchsdaten> patchMultiple(final List<SchuelerSchulbesuchBatchPatchRequest> patchRequests) {
		return TransactionSupport.transactional(() -> {
			final var schuelerById = repository.findMapByIds(patchRequests.stream().map(p -> p.id).toList());
			for (final var patchRequest : patchRequests) {
				final var schueler = schuelerById.get(patchRequest.id);
				if (schueler == null) {
					throw new ApiOperationException(Status.NOT_FOUND, SCHUELER_NOT_FOUND.formatted(patchRequest.id));
				}
				validateAndResolvePatch(schueler, patchRequest);
				mapper.patch(patchRequest, schueler);
			}
			return mapMultiple(schuelerById.values());
		});
	}

	private void validateAndResolvePatch(final DTOSchueler entity, final SchuelerSchulbesuchPatchRequest patchRequest) {
		patchVorherigeSchule(entity, patchRequest);
		patchRequest.idEntlassgrundVorherigeSchule.ifPresent(id -> patchLSEntlassgrund(entity, id));
		patchRequest.idEntlassgrundDieseSchule.ifPresent(id -> patchEntlassgrund(entity, id));
		patchRequest.idAufnehmendeSchule.ifPresent(id -> patchSchulwechselNr(entity, id));
		patchRequest.idEinschulungsartGrundschule.ifPresent(id -> patchEinschulungsart(entity, id));
		patchRequest.idEingangsphaseGrundschule.ifPresent(id -> patchEPJahre(entity, id));
		patchRequest.idUebergangsempfehlungGrundschule.ifPresent(id -> patchUebergangsempfehlung(entity, id));
		patchRequest.idDauerKindergartenbesuch.ifPresent(id -> patchKindergartenbesuch(entity, id));
		patchRequest.schluesselAbschlussartAllgemeinbildendVorherigeSchule.ifPresent(
				schluessel -> patchAbschlussartAllgemeinbildendVorherigeSchule(entity, schluessel));
		patchRequest.schluesselCoreTypeFachklasseVorherigeSchule.ifPresent(schluessel -> patchFachklasse(entity, schluessel));
		patchRequest.idHochschulabschluss.ifPresent(this::validateIdHochschulabschluss);
		patchAbschlussartDieseSchule(entity, patchRequest);
	}

	/**
	 * Setzt die Angaben zur vorherigen Schule. Da sich die Attribute in der Datenbank Felder teilen, werden zunächst die Angaben
	 * geleert und erst danach die neuen Werte gesetzt. Sonst würde z.B. eine geleerte Herkunft die Schulform einer zugleich
	 * gesetzten Schule entfernen.
	 *
	 * @param entity         die Schüler-Entity
	 * @param patchRequest   der Patch
	 */
	private void patchVorherigeSchule(final DTOSchueler entity, final SchuelerSchulbesuchPatchRequest patchRequest) {
		for (final boolean clear : new boolean[] { true, false }) {
			final Predicate<JsonNullable<Long>> isRelevant = value -> value.isPresent() && ((value.get() == null) == clear);
			if (isRelevant.test(patchRequest.idVorherigeSchule)) {
				SchuelerSchulbesuchResolver.patchVorherigeSchuleAndSchulform(entity, patchRequest.idVorherigeSchule.get(), dataSchulen);
			}
			if (isRelevant.test(patchRequest.idHerkunftSchulformVorherigeSchule)) {
				SchuelerSchulbesuchResolver.patchSchulformSonstigeVorherigeSchule(entity, patchRequest.idHerkunftSchulformVorherigeSchule.get());
			}
			if (isRelevant.test(patchRequest.idSchulgliederungVorherigeSchule)) {
				SchuelerSchulbesuchResolver.patchHerkunftbildungsgang(entity, patchRequest.idSchulgliederungVorherigeSchule.get());
			}
			if (isRelevant.test(patchRequest.idHerkunftSonstigeVorherigeSchule)) {
				SchuelerSchulbesuchResolver.patchHerkunftSonstigeVorherigeSchule(entity, patchRequest.idHerkunftSonstigeVorherigeSchule.get());
			}
		}
	}

	private void patchFachklasse(final DTOSchueler entity, final String schluessel) {
		if (schluessel == null) {
			entity.LSFachklKennung = null;
			entity.LSFachklSIM = null;
			return;
		}
		if (!schluessel.matches("\\d{2,3}-\\d{5}")) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Der Schlüssel '%s' entspricht nicht dem erwarteten Format (z.B. 'XX-XXXXX' oder 'XXX-XXXXX')."
							.formatted(schluessel));
		}
		if (Fachklasse.data().getWertBySchluessel(schluessel) == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine Fachklasse mit dem Schlüssel %s gefunden.".formatted(schluessel));
		}
		final var sb = new StringBuilder(schluessel);
		entity.LSFachklKennung = sb.insert(sb.length() - 2, "-").toString();
		entity.LSFachklSIM = schluessel.substring(schluessel.indexOf("-") + 1);
	}

	private void patchAbschlussartDieseSchule(final DTOSchueler entity, final SchuelerSchulbesuchPatchRequest patchRequest) {
		final boolean allgemeinbildendPresent = patchRequest.schluesselAbschlussartAllgemeinbildendDieseSchule
				.isPresent();
		final boolean berufsbildendPresent = patchRequest.schluesselAbschlussartBerufsbildendDieseSchule.isPresent();

		if (!allgemeinbildendPresent && !berufsbildendPresent) {
			return;
		}

		final String schluesselAllgemeinbildend = patchRequest.schluesselAbschlussartAllgemeinbildendDieseSchule
				.orElseGet(() -> extractAllgemeinbildend(entity.Entlassart));

		if (schluesselAllgemeinbildend == null) {
			// kein berufsbildend ohne allgemeinbildend möglich
			entity.Entlassart = null;
			return;
		}

		validateSchulabschlussAllgemeinbildend(schluesselAllgemeinbildend);

		final String schluesselBerufsbildend = patchRequest.schluesselAbschlussartBerufsbildendDieseSchule
				.orElseGet(() -> extractBerufsbildend(entity.Entlassart));

		if (schluesselBerufsbildend == null) {
			entity.Entlassart = schluesselAllgemeinbildend;
			return;
		}

		validateSchulabschlussBerufsbildend(schluesselBerufsbildend);
		entity.Entlassart = schluesselBerufsbildend + schluesselAllgemeinbildend;
	}

	private static void validateSchulabschlussBerufsbildend(final String schluesselBerufsbildend) {
		if (SchulabschlussBerufsbildend.data().getWertBySchluessel(schluesselBerufsbildend) == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine berufsbildender Schulabschluss mit dem Schlüssel %s gefunden.".formatted(schluesselBerufsbildend));
		}
	}

	private static void validateSchulabschlussAllgemeinbildend(final String schluesselAllgemeinbildend) {
		if (SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluesselAllgemeinbildend) == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine allgemeiner Schulabschluss mit dem Schlüssel %s gefunden.".formatted(schluesselAllgemeinbildend));
		}
	}

	private String extractAllgemeinbildend(final String lsEntlassArt) {
		if ((lsEntlassArt == null) || lsEntlassArt.isBlank()) {
			return null;
		}
		return lsEntlassArt.substring(lsEntlassArt.length() - 1);
	}

	private String extractBerufsbildend(final String lsEntlassArt) {
		if ((lsEntlassArt == null) || lsEntlassArt.isBlank() || (lsEntlassArt.length() < 2)) {
			return null;
		}
		return lsEntlassArt.substring(0, 1);
	}

	private void patchAbschlussartAllgemeinbildendVorherigeSchule(final DTOSchueler entity, final String schluessel) {
		if (schluessel == null) {
			entity.LSEntlassArt = null;
			return;
		}
		validateSchulabschlussAllgemeinbildend(schluessel);
		entity.LSEntlassArt = schluessel;
	}

	private void patchLSEntlassgrund(final DTOSchueler entity, final Long id) {
		if (id == null) {
			entity.LSEntlassgrund = null;
		} else {
			entity.LSEntlassgrund = this.entlassgrundService.getBezeichnungById(id);
		}
	}

	private void patchEntlassgrund(final DTOSchueler entity, final Long id) {
		if (id == null) {
			entity.Entlassgrund = null;
		} else {
			entity.Entlassgrund = this.entlassgrundService.getBezeichnungById(id);
		}
	}

	private void patchSchulwechselNr(final DTOSchueler entity, final Long id) {
		if (id == null) {
			entity.SchulwechselNr = null;
		} else {
			entity.SchulwechselNr = this.dataSchulen.getEntityById(id).SchulNr;
		}
	}

	private void patchEinschulungsart(final DTOSchueler entity, final Long idEinschulungsart) {
		if (idEinschulungsart == null) {
			entity.EinschulungsartASD = null;
			return;
		}
		final var eintrag = Einschulungsart.data().getEintragByID(idEinschulungsart);
		if (eintrag == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine Einschulungsart mit der ID %d gefunden.".formatted(idEinschulungsart));
		}
		entity.EinschulungsartASD = eintrag.schluessel;
	}

	private void patchEPJahre(final DTOSchueler entity, final Long idGrundschuleJahreEingangsphase) {
		if (idGrundschuleJahreEingangsphase == null) {
			entity.EPJahre = null;
			return;
		}
		final var eintrag = PrimarstufeSchuleingangsphaseBesuchsjahre.data().getEintragByID(idGrundschuleJahreEingangsphase);
		if (eintrag == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine Eingangsphase mit der ID %d vorhanden.".formatted(idGrundschuleJahreEingangsphase));
		}
		entity.EPJahre = Math.toIntExact(eintrag.id);
	}

	private void patchUebergangsempfehlung(final DTOSchueler entity, final Long id) {
		if (id == null) {
			entity.Uebergangsempfehlung_JG5 = null;
			return;
		}
		final var eintrag = Uebergangsempfehlung.data().getEintragByID(id);
		if (eintrag == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Keine Übergangsempfehlung für die ID %d gefunden.".formatted(id));
		}
		entity.Uebergangsempfehlung_JG5 = eintrag.schluessel;
	}

	private void patchKindergartenbesuch(final DTOSchueler entity, final Long id) {
		if (id == null) {
			entity.DauerKindergartenbesuch = null;
			return;
		}
		final var eintrag = Kindergartenbesuch.data().getEintragByID(id);
		if (eintrag == null) {
			throw new ApiOperationException(
					Status.BAD_REQUEST,
					"Kein Kindergartenbesuch mit der ID %d gefunden.".formatted(id));
		}
		entity.DauerKindergartenbesuch = eintrag.schluessel;
	}

	private void validateIdHochschulabschluss(final Long idHochschulabschluss) {
		if (idHochschulabschluss == null) {
			return;
		}
		if (Hochschulabschluss.data().getEintragByID(idHochschulabschluss) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Kein Hochschulabschluss mit der ID %d gefunden.".formatted(idHochschulabschluss));
		}
	}

	private DTOSchueler getSchueler(final long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, SCHUELER_NOT_FOUND.formatted(id)));
	}

	private Map<String, DTOSchuleNRW> getSchulenBySchulnummer() {
		return this.dataSchulen.getAllEntities().stream()
				.collect(Collectors.toMap(s -> s.SchulNr, s -> s));
	}

	private SchuelerSchulbesuchsdaten map(final DTOSchueler schueler, final Map<String, DTOSchuleNRW> schulenBySchulnummer,
			final Map<String, Long> entlassartenByBezeichnung) {
		return map(schueler, schulenBySchulnummer, entlassartenByBezeichnung, this.schuelerMerkmalService.getAllByIdSchueler(schueler.ID),
				this.schuelerBisherigeSchuleService.getAllByIdSchueler(schueler.ID));
	}

	private List<SchuelerSchulbesuchsdaten> mapMultiple(final Collection<DTOSchueler> schueler) {
		final var ids = schueler.stream().map(s -> s.ID).toList();
		final var schulenBySchulnummer = getSchulenBySchulnummer();
		final var entlassartenByBezeichnung = this.entlassgrundService.getIdsByBezeichnung();
		final var merkmale = this.schuelerMerkmalService.getMapByIdsSchueler(ids);
		final var bisherigeSchulen = this.schuelerBisherigeSchuleService.getMapByIdsSchueler(ids);
		return schueler.stream()
				.map(s -> map(s, schulenBySchulnummer, entlassartenByBezeichnung, merkmale.getOrDefault(s.ID, List.of()),
						bisherigeSchulen.getOrDefault(s.ID, List.of())))
				.toList();
	}

	private SchuelerSchulbesuchsdaten map(final DTOSchueler schueler, final Map<String, DTOSchuleNRW> schulenBySchulnummer,
			final Map<String, Long> entlassartenByBezeichnung, final List<SchuelerSchulbesuchMerkmal> merkmale,
			final List<SchuelerSchulbesuchSchule> bisherigeSchulen) {
		final var schuljahr = extractSchuljahrOrNull(schueler.LSSchulEntlassDatum);
		final var ctx = new SchulbesuchMappingContext(
				entlassartenByBezeichnung,
				schulenBySchulnummer,
				merkmale,
				bisherigeSchulen,
				schuljahr
		);
		return mapper.toApi(schueler, ctx);
	}

	/**
	 * Bestimmt das Schuljahr zu einem Datum (Stichtag 1.8.), nach dem die Katalogeinträge aufgelöst werden.
	 *
	 * @param isoDate   das Datum im ISO-8601-Format
	 *
	 * @return das Schuljahr oder null, wenn kein gültiges Datum angegeben ist
	 */
	private static Integer extractSchuljahrOrNull(final String isoDate) {
		if (StringUtils.isBlank(isoDate)) {
			return null;
		}
		try {
			return DateUtils.getSchuljahrFromDateISO8601(LocalDate.parse(isoDate).toString());
		} catch (final DateTimeParseException ex) {
			return null;
		}
	}

}
