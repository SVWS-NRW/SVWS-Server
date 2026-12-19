package de.svws_nrw.service.uv.schueler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.uv.UvPlanungsabschnittSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchuelerPK;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.SchuelerMapper;
import de.svws_nrw.repo.RepositoryException;
import de.svws_nrw.repo.uv.schueler.UvPlanungsabschnittSchuelerRepository;
import jakarta.ws.rs.core.Response.Status;

import static de.svws_nrw.data.TransactionSupport.transactional;

/**
 * Ein Service für den Zugriff auf die UV-Planungsabschnitt-Schüler-Zuordnungen (Tabelle UV_PlanungsabschnittSchueler).
 */
public final class UvPlanungsabschnittSchuelerService {

	private final UvPlanungsabschnittSchuelerRepository repository;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param repository   das Repository
	 */
	public UvPlanungsabschnittSchuelerService(final UvPlanungsabschnittSchuelerRepository repository) {
		this.repository = repository;
	}

	private static UvPlanungsabschnittSchueler toApi(final DTOUvPlanungsabschnittSchueler dto) {
		final var daten = new UvPlanungsabschnittSchueler();
		daten.idPlanungsabschnitt = dto.Planungsabschnitt_ID;
		daten.idSchueler = dto.Schueler_ID;
		daten.idJahrgang = dto.Jahrgang_ID;
		daten.idKlasse = dto.Klasse_ID;
		return daten;
	}

	private List<UvPlanungsabschnittSchueler> enrich(final List<UvPlanungsabschnittSchueler> uvList) {
		if (uvList.isEmpty()) {
			return uvList;
		}
		final Map<Long, DTOSchueler> schuelerMap = repository.getSchuelerByIds(uvList.stream().map(l -> l.idSchueler).toList()).stream()
				.collect(Collectors.toMap(l -> l.ID, Function.identity()));
		uvList.forEach(uv -> uv.daten = SchuelerMapper.INSTANCE.toSchueler(schuelerMap.get(uv.idSchueler)));
		return uvList;
	}

	/**
	 * Ermittelt die Zuordnung anhand der zusammengesetzten ID.
	 *
	 * @param id   die zusammengesetzte ID
	 *
	 * @return die Zuordnung
	 */
	public UvPlanungsabschnittSchueler get(final DTOUvPlanungsabschnittSchuelerPK id) {
		return enrich(List.of(toApi(repository.getById(id)))).getFirst();
	}

	/**
	 * Ermittelt die Zuordnungen anhand der IDs.
	 *
	 * @param ids   die IDs
	 *
	 * @return die Liste
	 */
	public List<UvPlanungsabschnittSchueler> getList(final Collection<DTOUvPlanungsabschnittSchuelerPK> ids) {
		final var result = ladeZuordnungen(ids);
		return enrich(result.stream().map(UvPlanungsabschnittSchuelerService::toApi).toList());
	}

	/**
	 * Liefert alle Planungsabschnitt-Schüler-Zuordnungen eines Planungsabschnitts.
	 *
	 * @param idPlanungsabschnitt   die ID des Planungsabschnitts
	 *
	 * @return die Liste der Zuordnungen
	 */
	public List<UvPlanungsabschnittSchueler> getListByPlanungsabschnitt(final long idPlanungsabschnitt) {
		return enrich(repository.getListByPlanungsabschnitt(idPlanungsabschnitt).stream().map(UvPlanungsabschnittSchuelerService::toApi).toList());
	}

	/**
	 * Erstellt eine neue Planungsabschnitt-Schüler-Zuordnung.
	 *
	 * @param createRequest   der Create-Request
	 *
	 * @return die neue Zuordnung
	 */
	public UvPlanungsabschnittSchueler create(final UvPlanungsabschnittSchuelerCreateRequest createRequest) {
		return createMultiple(List.of(createRequest)).getFirst();
	}

	/**
	 * Erstellt mehrere neue Planungsabschnitt-Schüler-Zuordnungen.
	 *
	 * @param createRequests   die Create-Requests
	 *
	 * @return die neuen Zuordnungen
	 */
	public List<UvPlanungsabschnittSchueler> createMultiple(final Collection<UvPlanungsabschnittSchuelerCreateRequest> createRequests) {
		if (createRequests.isEmpty()) {
			return new ArrayList<>();
		}
		return transactional(() -> {
			final List<DTOUvPlanungsabschnittSchueler> entities = new ArrayList<>();
			for (final UvPlanungsabschnittSchuelerCreateRequest request : createRequests) {
				final DTOUvPlanungsabschnittSchueler dto =
						new DTOUvPlanungsabschnittSchueler(request.idPlanungsabschnitt, request.idSchueler, request.idJahrgang);
				dto.Klasse_ID = request.idKlasse;
				entities.add(dto);
			}
			repository.update(entities);
			repository.flush();
			return enrich(entities.stream().map(UvPlanungsabschnittSchuelerService::toApi).toList());
		});
	}

	/**
	 * Führt einen Patch auf einer Planungsabschnitt-Schüler-Zuordnung aus.
	 *
	 * @param patch   der Patch
	 *
	 * @return die gepatchte Zuordnung
	 */
	public UvPlanungsabschnittSchueler patch(final UvPlanungsabschnittSchuelerPatchRequest patch) {
		return patchMultiple(List.of(patch)).getFirst();
	}

	/**
	 * Führt mehrere Patches auf Planungsabschnitt-Schüler-Zuordnungen aus.
	 *
	 * @param patches   die Patches
	 *
	 * @return die gepatchten Zuordnungen
	 */
	public List<UvPlanungsabschnittSchueler> patchMultiple(final Collection<UvPlanungsabschnittSchuelerPatchRequest> patches) {
		if (patches.isEmpty()) {
			return new ArrayList<>();
		}
		return transactional(() -> {
			final var patchListe = List.copyOf(patches);
			final var ids = patchListe.stream()
					.map(patch -> new DTOUvPlanungsabschnittSchuelerPK(patch.idPlanungsabschnitt, patch.idSchueler))
					.toList();
			final var entities = ladeZuordnungen(ids);
			for (int i = 0; i < patchListe.size(); i++) {
				applyPatch(entities.get(i), patchListe.get(i));
			}
			repository.update(entities);
			repository.flush();
			return enrich(entities.stream().map(UvPlanungsabschnittSchuelerService::toApi).toList());
		});
	}

	private static void applyPatch(final DTOUvPlanungsabschnittSchueler dto, final UvPlanungsabschnittSchuelerPatchRequest patch) {
		patch.idJahrgang.ifPresent(val -> dto.Jahrgang_ID = val);
		if (patch.idKlasse.isPresent()) {
			dto.Klasse_ID = patch.idKlasse.orElse(null);
		}
	}

	/**
	 * Löscht eine Planungsabschnitt-Schüler-Zuordnung.
	 *
	 * @param id   die zusammengesetzte ID
	 *
	 * @return die gelöschte Zuordnung
	 */
	public UvPlanungsabschnittSchueler delete(final DTOUvPlanungsabschnittSchuelerPK id) {
		return deleteMultiple(List.of(id)).getFirst();
	}

	/**
	 * Löscht mehrere Planungsabschnitt-Schüler-Zuordnungen.
	 *
	 * @param ids   die Liste der zusammengesetzten IDs
	 *
	 * @return die gelöschten Zuordnungen
	 */
	public List<UvPlanungsabschnittSchueler> deleteMultiple(final Collection<DTOUvPlanungsabschnittSchuelerPK> ids) {
		if (ids == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für das Löschen müssen IDs angegeben werden. Null ist nicht zulässig.");
		}
		return transactional(() -> {
			final var entities = ladeZuordnungen(ids);
			final var result = enrich(entities.stream().map(UvPlanungsabschnittSchuelerService::toApi).toList());
			repository.delete(entities);
			return result;
		});
	}

	/* Lädt die Schüler je Planungsabschnitt gesammelt und prüft die Zuordnungen in der angeforderten Reihenfolge. */
	private List<DTOUvPlanungsabschnittSchueler> ladeZuordnungen(final Collection<DTOUvPlanungsabschnittSchuelerPK> ids) {
		final var schuelerJeAbschnitt = new HashMap<Long, List<Long>>();
		for (final var id : ids) {
			schuelerJeAbschnitt.computeIfAbsent(id.Planungsabschnitt_ID, k -> new ArrayList<>()).add(id.Schueler_ID);
		}
		final var zuordnungen = new HashMap<DTOUvPlanungsabschnittSchuelerPK, DTOUvPlanungsabschnittSchueler>();
		for (final var eintrag : schuelerJeAbschnitt.entrySet()) {
			for (final var dto : repository.getListByPlanungsabschnittAndSchuelerIds(eintrag.getKey(), eintrag.getValue())) {
				zuordnungen.put(new DTOUvPlanungsabschnittSchuelerPK(dto.Planungsabschnitt_ID, dto.Schueler_ID), dto);
			}
		}
		final var ergebnis = new ArrayList<DTOUvPlanungsabschnittSchueler>();
		for (final var id : ids) {
			final var dto = zuordnungen.get(id);
			if (dto == null) {
				throw new RepositoryException("Es konnte keine Entität der Klasse " + DTOUvPlanungsabschnittSchueler.class + " für die angegebene ID bestimmt werden.");
			}
			ergebnis.add(dto);
		}
		return ergebnis;
	}

}
