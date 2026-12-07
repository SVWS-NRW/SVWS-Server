package de.svws_nrw.service.schueler.abitur;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.schueler.SchuelerAbitur;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFach;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.abitur.SchuelerAbiturMapper;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.gost.GostSchuelerService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Service-Klasse für den Import und Export der Abiturdaten eines Schülers. Die Abiturdaten werden unabhängig von der
 * Prüfungsordnung so gelesen und geschrieben, wie sie gespeichert sind. Leistungsdaten werden nicht einbezogen und
 * Ergebnisse nicht berechnet.
 */
public final class SchuelerAbiturService {

	/** Die ID neuer Einträge, bis beim Anlegen die nächste freie ID vergeben wird */
	private static final long ID_NEU = -1L;

	private final SchuelerAbiturRepositories repos;
	private final GostSchuelerService gostSchuelerService;
	private final BenutzerKompetenzService benutzerKompetenzService;
	private final SchuelerAbiturMapper mapper;
	private final SchuelerAbiturValidator validator;

	/**
	 * Erstellt einen neuen Service für die Abiturdaten eines Schülers.
	 *
	 * @param repos                      die benötigten Repositories
	 * @param gostSchuelerService        der Service zum Bestimmen der Abiturjahrgänge eines Schülers
	 * @param benutzerKompetenzService   der Service zum Prüfen der funktionsbezogenen Kompetenzen
	 * @param mapper                     der Mapper für die Abiturdaten
	 */
	public SchuelerAbiturService(final SchuelerAbiturRepositories repos, final GostSchuelerService gostSchuelerService,
			final BenutzerKompetenzService benutzerKompetenzService, final SchuelerAbiturMapper mapper) {
		this.repos = repos;
		this.gostSchuelerService = gostSchuelerService;
		this.benutzerKompetenzService = benutzerKompetenzService;
		this.mapper = mapper;
		this.validator = new SchuelerAbiturValidator(repos);
	}

	/**
	 * Gibt die gespeicherten Abiturdaten des Schülers zurück.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 403 FORBIDDEN}, wenn der Benutzer für den Schüler nicht zuständig ist, und mit
	 *     {@code 404 NOT_FOUND}, wenn der Schüler nicht existiert oder keine Abiturdaten hat
	 */
	public SchuelerAbitur getByIdSchueler(final long idSchueler) {
		return TransactionSupport.transactional(() -> {
			checkZugriff(idSchueler);
			return toApi(getAbitur(idSchueler));
		});
	}

	/**
	 * Erstellt die Abiturdaten des Schülers oder ersetzt sie vollständig.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Daten nicht zulässig sind, mit {@code 403 FORBIDDEN}, wenn
	 *     der Benutzer für den Schüler nicht zuständig ist, und mit {@code 404 NOT_FOUND}, wenn der Schüler nicht existiert
	 */
	public void put(final long idSchueler, final SchuelerAbiturPutRequest request) {
		if (request.idSchueler != idSchueler) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Abiturdaten gehören zu dem Schüler mit der ID %d und nicht zu dem mit der ID %d.".formatted(request.idSchueler, idSchueler));
		}
		TransactionSupport.transactional(() -> {
			final var daten = SchuelerAbiturImportdaten.load(repos, List.of(request));
			check(request, daten, getIdsMitZugriff(daten.idsSchueler(), daten.lernabschnitte()));
			save(List.of(request), daten);
		});
	}

	/**
	 * Ändert die Abiturdaten des Schülers mit Ausnahme der Fächer.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die zu ändernden Attribute
	 *
	 * @return die gespeicherten Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Daten nicht zulässig sind, mit {@code 403 FORBIDDEN}, wenn
	 *     der Benutzer für den Schüler nicht zuständig ist, und mit {@code 404 NOT_FOUND}, wenn es keine Abiturdaten gibt
	 */
	public SchuelerAbitur patch(final long idSchueler, final SchuelerAbiturPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			checkZugriff(idSchueler);
			final DTOSchuelerAbitur abitur = getAbitur(idSchueler);
			request.idSchuljahresabschnitt.ifPresent(validator::validateSchuljahresabschnitt);
			request.block2PunktSumme.ifPresent(validator::validateBlock2PunktSumme);
			mapper.patch(request, abitur);
			return toApi(repos.abitur().update(abitur));
		});
	}

	/**
	 * Ändert die Abiturdaten des Schülers zu einem Fach.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param idFach       die ID des Faches
	 * @param request      die zu ändernden Attribute
	 *
	 * @return die gespeicherten Abiturdaten zu dem Fach
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Daten nicht zulässig sind, mit {@code 403 FORBIDDEN}, wenn
	 *     der Benutzer für den Schüler nicht zuständig ist, und mit {@code 404 NOT_FOUND}, wenn es zu dem Fach keine Abiturdaten gibt
	 */
	public SchuelerAbiturFach patchFach(final long idSchueler, final long idFach, final SchuelerAbiturFachPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			checkZugriff(idSchueler);
			final List<DTOSchuelerAbiturFach> faecher = repos.abiturFaecher().getListBySchuelerIds(List.of(idSchueler));
			final DTOSchuelerAbiturFach fach = faecher.stream().filter(f -> f.Fach_ID == idFach).findFirst()
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
							"Zu dem Schüler mit der ID %d sind für das Fach mit der ID %d keine Abiturdaten gespeichert.".formatted(idSchueler, idFach)));
			final DTOSchuelerAbitur abitur = repos.abitur().getListBySchuelerIds(List.of(idSchueler)).stream().findFirst().orElse(null);
			validator.validate(request, fach, faecher, abitur);
			mapper.patch(request, fach);
			return mapper.toApi(repos.abiturFaecher().update(fach));
		});
	}

	/**
	 * Entfernt die Abiturdaten des Schülers mit allen Fächern.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die entfernten Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 403 FORBIDDEN}, wenn der Benutzer für den Schüler nicht zuständig ist, und mit
	 *     {@code 404 NOT_FOUND}, wenn der Schüler nicht existiert oder keine Abiturdaten hat
	 */
	public SchuelerAbitur delete(final long idSchueler) {
		return deleteMultiple(List.of(idSchueler)).getFirst();
	}

	/**
	 * Gibt die Abiturdaten aller Schüler zurück, deren Abiturprüfung dem Schuljahresabschnitt zugeordnet ist. Schüler, für die der
	 * Benutzer nicht zuständig ist, sind nicht enthalten.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Liste der Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 404 NOT_FOUND}, wenn der Schuljahresabschnitt nicht existiert
	 */
	public List<SchuelerAbitur> getListBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return TransactionSupport.transactional(() -> {
			if (repos.benutzer().getAktuellerBenutzer().schuleGetAbschnittById(idSchuljahresabschnitt) == null) {
				throw new ApiOperationException(Status.NOT_FOUND,
						"Ein Schuljahresabschnitt mit der ID %d existiert nicht.".formatted(idSchuljahresabschnitt));
			}
			final List<DTOSchuelerAbitur> alle = repos.abitur().getListBySchuljahresabschnitt(idSchuljahresabschnitt);
			final Set<Long> idsSchueler = alle.stream().map(a -> a.Schueler_ID).collect(Collectors.toSet());
			final Set<Long> idsMitZugriff = getIdsMitZugriff(idsSchueler, repos.lernabschnitte().getMapAktuelleBySchuelerIDs(idsSchueler));
			final List<DTOSchuelerAbitur> liste = alle.stream().filter(a -> idsMitZugriff.contains(a.Schueler_ID)).toList();
			final Map<Long, List<DTOSchuelerAbiturFach>> mapFaecher = repos.abiturFaecher()
					.getListBySchuelerIds(liste.stream().map(a -> a.Schueler_ID).toList()).stream()
					.collect(Collectors.groupingBy(f -> f.Schueler_ID));
			return liste.stream().map(a -> mapper.toApi(a, mapFaecher.getOrDefault(a.Schueler_ID, List.of()))).toList();
		});
	}

	/**
	 * Erstellt die Abiturdaten mehrerer Schüler oder ersetzt sie vollständig. Ist ein Eintrag nicht zulässig, so wird keiner gespeichert.
	 *
	 * @param requests   die Abiturdaten der Schüler
	 *
	 * @throws ApiOperationException mit dem Status eines fehlerhaften Eintrags und der ID des zugehörigen Schülers in der Meldung,
	 *     siehe {@link #put(long, SchuelerAbiturPutRequest)}
	 */
	public void putMultiple(final List<SchuelerAbiturPutRequest> requests) {
		if (requests == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für den Import muss eine Liste mit Abiturdaten angegeben werden.");
		}
		final Set<Long> idsSchueler = new HashSet<>();
		for (final SchuelerAbiturPutRequest request : requests) {
			if (request == null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste mit den Abiturdaten darf keine leeren Einträge enthalten.");
			}
			checkEintrag(request, () -> {
				BeanValidator.validate(request);
				if (!idsSchueler.add(request.idSchueler)) {
					throw new ApiOperationException(Status.BAD_REQUEST, "Der Schüler ist mehrfach angegeben.");
				}
			});
		}
		TransactionSupport.transactional(() -> {
			final var daten = SchuelerAbiturImportdaten.load(repos, requests);
			final Set<Long> idsMitZugriff = getIdsMitZugriff(daten.idsSchueler(), daten.lernabschnitte());
			requests.forEach(request -> checkEintrag(request, () -> check(request, daten, idsMitZugriff)));
			save(requests, daten);
		});
	}

	/**
	 * Entfernt die Abiturdaten mehrerer Schüler mit allen Fächern. Ist das bei einem Schüler nicht möglich, so wird nichts entfernt.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die entfernten Abiturdaten
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Liste fehlt oder leere Einträge enthält, sonst siehe
	 *     {@link #delete(long)}
	 */
	public List<SchuelerAbitur> deleteMultiple(final List<Long> idsSchueler) {
		if ((idsSchueler == null) || idsSchueler.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für das Entfernen muss eine Liste mit Schüler-IDs ohne leere Einträge angegeben werden.");
		}
		final List<Long> ids = idsSchueler.stream().distinct().toList();
		return TransactionSupport.transactional(() -> {
			final Set<Long> idsVorhanden = repos.schueler().findMapByIds(ids).keySet();
			final Set<Long> idsMitZugriff = getIdsMitZugriff(idsVorhanden, repos.lernabschnitte().getMapAktuelleBySchuelerIDs(idsVorhanden));
			ids.forEach(id -> checkZugriff(id, idsVorhanden, idsMitZugriff));
			final Map<Long, DTOSchuelerAbitur> mapAbitur = repos.abitur().getListBySchuelerIds(ids).stream()
					.collect(Collectors.toMap(a -> a.Schueler_ID, a -> a));
			final List<DTOSchuelerAbiturFach> faecher = repos.abiturFaecher().getListBySchuelerIds(ids);
			final Map<Long, List<DTOSchuelerAbiturFach>> mapFaecher = faecher.stream().collect(Collectors.groupingBy(f -> f.Schueler_ID));
			final List<SchuelerAbitur> result = new ArrayList<>();
			for (final Long id : ids) {
				if (!mapAbitur.containsKey(id)) {
					throw createAbiturFehlt(id);
				}
				result.add(mapper.toApi(mapAbitur.get(id), mapFaecher.getOrDefault(id, List.of())));
			}
			repos.abiturFaecher().delete(faecher);
			repos.abitur().delete(List.copyOf(mapAbitur.values()));
			return result;
		});
	}

	private static void checkEintrag(final SchuelerAbiturPutRequest request, final Runnable pruefung) {
		try {
			pruefung.run();
		} catch (final ApiOperationException e) {
			throw new ApiOperationException(e.getStatus(), e, "Schüler mit der ID %d: %s".formatted(request.idSchueler, e.getMessage()));
		}
	}

	private void check(final SchuelerAbiturPutRequest request, final SchuelerAbiturImportdaten daten, final Set<Long> idsMitZugriff) {
		checkZugriff(request.idSchueler, daten.idsSchueler(), idsMitZugriff);
		validator.validate(request, daten);
	}

	/**
	 * Speichert die geprüften Abiturdaten. Vorhandene Einträge werden aktualisiert, sodass nur geänderte Werte geschrieben werden. Neue
	 * Einträge werden gemeinsam angelegt, weil die nächste freie ID erst nach dem Schreiben in die Datenbank weitergezählt wird.
	 *
	 * @param requests   die geprüften Requests
	 * @param daten      die gespeicherten Daten zu den Requests
	 */
	private void save(final List<SchuelerAbiturPutRequest> requests, final SchuelerAbiturImportdaten daten) {
		final List<DTOSchuelerAbitur> abitur = new ArrayList<>();
		final List<DTOSchuelerAbiturFach> faecher = new ArrayList<>();
		final List<DTOSchuelerAbiturFach> entfallen = new ArrayList<>();
		for (final SchuelerAbiturPutRequest request : requests) {
			final DTOSchuelerAbitur dto = daten.abitur().getOrDefault(request.idSchueler, new DTOSchuelerAbitur(ID_NEU, request.idSchueler));
			mapper.put(request, dto);
			abitur.add(dto);

			final List<DTOSchuelerAbiturFach> bisher = new ArrayList<>(daten.abiturFaecher().getOrDefault(request.idSchueler, List.of()));
			for (final SchuelerAbiturFachPutRequest fach : request.faecher) {
				final DTOSchuelerAbiturFach dtoFach = bisher.stream().filter(f -> f.Fach_ID == fach.idFach).findFirst()
						.orElseGet(() -> new DTOSchuelerAbiturFach(ID_NEU, request.idSchueler, fach.idFach));
				bisher.remove(dtoFach);
				dtoFach.FachKuerzel = daten.faecher().get(fach.idFach).Kuerzel;
				dtoFach.FachSortierung = daten.faecher().get(fach.idFach).SortierungSekII;
				mapper.put(fach, dtoFach);
				faecher.add(dtoFach);
			}
			entfallen.addAll(bisher);
		}
		repos.abitur().update(abitur.stream().filter(a -> a.ID != ID_NEU).toList());
		repos.abitur().create(abitur.stream().filter(a -> a.ID == ID_NEU).toList());
		repos.abiturFaecher().delete(entfallen);
		repos.abiturFaecher().update(faecher.stream().filter(f -> f.ID != ID_NEU).toList());
		repos.abiturFaecher().create(faecher.stream().filter(f -> f.ID == ID_NEU).toList());
	}

	private void checkZugriff(final long idSchueler) {
		final Set<Long> idsVorhanden = repos.schueler().existsById(idSchueler) ? Set.of(idSchueler) : Set.of();
		checkZugriff(idSchueler, idsVorhanden, getIdsMitZugriff(idsVorhanden, repos.lernabschnitte().getMapAktuelleBySchuelerIDs(idsVorhanden)));
	}

	private static void checkZugriff(final long idSchueler, final Set<Long> idsVorhanden, final Set<Long> idsMitZugriff) {
		if (!idsVorhanden.contains(idSchueler)) {
			throw new ApiOperationException(Status.NOT_FOUND, "Ein Schüler mit der ID %d existiert nicht.".formatted(idSchueler));
		}
		if (!idsMitZugriff.contains(idSchueler)) {
			throw new ApiOperationException(Status.FORBIDDEN,
					"Der Benutzer hat keine funktionsbezogene Kompetenz für den Zugriff auf die Abiturdaten des Schülers mit der ID %d.".formatted(idSchueler));
		}
	}

	/**
	 * Bestimmt die Schüler, auf deren Abiturdaten der Benutzer zugreifen darf. Die Abiturjahrgänge werden nur für die Schüler geladen,
	 * bei denen weder eine allgemeine Kompetenz noch die Klasse genügt, und für diese gemeinsam.
	 *
	 * @param idsSchueler      die IDs der Schüler
	 * @param lernabschnitte   die aktuellen Lernabschnitte zugeordnet zur ID des Schülers
	 *
	 * @return die IDs der Schüler, auf deren Abiturdaten der Benutzer zugreifen darf
	 */
	private Set<Long> getIdsMitZugriff(final Set<Long> idsSchueler, final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		final Set<Long> result = new HashSet<>();
		final List<Long> idsOffen = new ArrayList<>();
		for (final Long idSchueler : idsSchueler) {
			final DTOSchuelerLernabschnittsdaten lernabschnitt = lernabschnitte.get(idSchueler);
			if (benutzerKompetenzService.hatKompetenzAbitur((lernabschnitt == null) ? null : lernabschnitt.Klassen_ID, List::of)) {
				result.add(idSchueler);
			} else {
				idsOffen.add(idSchueler);
			}
		}
		if (!idsOffen.isEmpty()) {
			gostSchuelerService.getMapAbiturjahrgaenge(idsOffen).forEach((idSchueler, abiturjahrgaenge) -> {
				if (benutzerKompetenzService.hatKompetenzAbitur(null, () -> abiturjahrgaenge)) {
					result.add(idSchueler);
				}
			});
		}
		return result;
	}

	private DTOSchuelerAbitur getAbitur(final long idSchueler) {
		return repos.abitur().getListBySchuelerIds(List.of(idSchueler)).stream().findFirst()
				.orElseThrow(() -> createAbiturFehlt(idSchueler));
	}

	private static ApiOperationException createAbiturFehlt(final long idSchueler) {
		return new ApiOperationException(Status.NOT_FOUND, "Zu dem Schüler mit der ID %d sind keine Abiturdaten gespeichert.".formatted(idSchueler));
	}

	private SchuelerAbitur toApi(final DTOSchuelerAbitur abitur) {
		return mapper.toApi(abitur, repos.abiturFaecher().getListBySchuelerIds(List.of(abitur.Schueler_ID)));
	}

}
