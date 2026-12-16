package de.svws_nrw.service.kurse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnung;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.kurse.KursMapper;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenKursartResolver;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenRecordedData;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service verwaltet die Schülerzuordnung von Kursen. Grundlage sind die aktuellen Lernabschnitte (Wechsel-Nr. 0) der Schüler im
 * Schuljahresabschnitt eines Kurses und deren Leistungsdaten im Fach des Kurses. Ein Schüler ist im Kurs, wenn er dort Leistungsdaten mit
 * dem Kurs hat. Zuordnen kann man Schüler, deren Jahrgang zu den Jahrgängen des Kurses gehört; ein Kurs ohne Jahrgänge ist
 * jahrgangsübergreifend. Beim Entfernen bleiben die Leistungsdaten erhalten, es wird nur der Kurs gelöst.
 * <p>
 * Alle Methoden verarbeiten mehrere Kurse auf einmal. Die Daten werden je Typ mit einer Abfrage für alle Kurse geladen, Lernabschnitte
 * und Leistungsdaten mit einer Abfrage je Schuljahresabschnitt. Die Anzahl der Datenbankzugriffe hängt daher weder von der Anzahl der
 * Schüler noch von der Anzahl der Kurse ab.
 */
public final class KursSchuelerZuordnungService {

	private static final String KURS_NOT_FOUND = "Kein Kurs mit der ID %d gefunden.";
	private static final String ABSCHNITT_NOT_FOUND = "Kein Schuljahresabschnitt mit der ID %d gefunden.";
	private static final String SCHUELER_NOT_FOUND = "Es wurden nicht alle Schüler zu den IDs gefunden.";
	private static final String NO_LERNABSCHNITT = "%d Schüler haben keinen aktuellen Lernabschnitt in einem Jahrgang des Kurses.";
	private static final String NO_FACHWAHL = "%d Schüler haben keine zum Kurs passende Fachwahl.";
	private static final String NOT_IN_KURS = "%d Schüler sind nicht im Kurs.";
	private static final String RECORDED_DATA = "%d Schüler können nicht aus dem Kurs entfernt werden, da bereits Noten, Bemerkungen, "
			+ "Mahnungen oder Fehlstunden erfasst sind.";
	private static final String RECORDED_DATA_KURSWECHSEL = "%d Schüler können nicht in den Kurs wechseln, da im bisherigen Kurs bereits Noten, "
			+ "Bemerkungen, Mahnungen oder Fehlstunden erfasst sind.";
	private static final String NOT_DIFFERENZIERUNGSKURS = "Der Kurs ist kein Differenzierungskurs.";
	private static final String INVALID_KURSART = "Die Kursart %s ist bei einem Differenzierungskurs nicht zulässig, erlaubt sind E und G.";
	private static final String SAME_FACH = "%d Schüler sollen mehreren Kursen desselben Fachs zugeordnet werden.";

	private final KursSchuelerZuordnungRepositories repositories;
	private final BenutzerKompetenzService benutzerKompetenzService;
	private final SchuelerLeistungsdatenRecordedData recordedData;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param repositories               die Repositories für den Zugriff auf die Datenbank
	 * @param benutzerKompetenzService   der Service für die Prüfung der Kompetenzen des Benutzers
	 */
	public KursSchuelerZuordnungService(final KursSchuelerZuordnungRepositories repositories, final BenutzerKompetenzService benutzerKompetenzService) {
		this.repositories = repositories;
		this.benutzerKompetenzService = benutzerKompetenzService;
		this.recordedData = new SchuelerLeistungsdatenRecordedData(repositories.leistungsdatenRepository());
	}

	/**
	 * Gibt die Schülerzuordnungen der Kurse zurück.
	 *
	 * @param idsKurse   die IDs der Kurse
	 *
	 * @return die Schülerzuordnungen in der Reihenfolge der IDs
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder sein Schuljahresabschnitt nicht existiert
	 */
	public List<KursSchuelerZuordnung> getByKursIds(final Collection<Long> idsKurse) {
		final List<KursSchuelerZuordnungContext> contexts = loadContexts(idsKurse, null);
		final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> inKurs = new LinkedHashMap<>();
		final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> kandidaten = new LinkedHashMap<>();
		final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> all = new LinkedHashMap<>();
		for (final KursSchuelerZuordnungContext context : contexts) {
			final List<DTOSchuelerLernabschnittsdaten> listInKurs = new ArrayList<>();
			final List<DTOSchuelerLernabschnittsdaten> listKandidaten = new ArrayList<>();
			for (final DTOSchuelerLernabschnittsdaten la : context.lernabschnitte().values()) {
				if (context.isInKurs(la)) {
					listInKurs.add(la);
				} else if (context.isKandidat(la)) {
					listKandidaten.add(la);
				}
			}
			inKurs.put(context, listInKurs);
			kandidaten.put(context, listKandidaten);
			final List<DTOSchuelerLernabschnittsdaten> listAll = new ArrayList<>(listInKurs);
			listAll.addAll(listKandidaten);
			all.put(context, listAll);
		}
		final var factory = new KursSchuelerZuordnungEintragFactory(repositories, recordedData, all);
		final List<KursSchuelerZuordnung> result = new ArrayList<>();
		for (final KursSchuelerZuordnungContext context : contexts) {
			final KursSchuelerZuordnung zuordnung = new KursSchuelerZuordnung();
			zuordnung.idKurs = context.kurs().ID;
			zuordnung.istGost = context.isGost();
			zuordnung.istDifferenzierungskurs = context.isDifferenzierungskurs();
			zuordnung.schueler.addAll(factory.create(context, inKurs.get(context), true));
			zuordnung.kandidaten.addAll(factory.create(context, kandidaten.get(context), false));
			result.add(zuordnung);
		}
		return result;
	}

	/**
	 * Ordnet die Schüler den Kursen zu. Hat ein Schüler Leistungsdaten im Fach ohne Kurs, so wird der Kurs dort eingetragen. Hat er das
	 * Fach in einem anderen Kurs, so wechselt er den Kurs oder es werden zusätzliche Leistungsdaten angelegt, sonst werden neue
	 * Leistungsdaten angelegt. Lehrer, Kursart, Schulnummer und Wochenstunden kommen vom Kurs, Noten und Fehlstunden bleiben erhalten.
	 * In der gymnasialen Oberstufe werden Abiturfach und Schriftlichkeit aus der Fachwahl übernommen. Bei einem Differenzierungskurs
	 * bleibt die Kursart E oder G beim Kurswechsel erhalten, neue Schüler erhalten die Kursart E oder G des Vorjahres im Fach, sonst G.
	 * Schüler, die bereits im Kurs sind, werden nicht geändert. Ist das Entfernen bei erfassten Daten gesperrt, so gilt das auch für den
	 * Kurswechsel: Sind im bisherigen Kurs bereits Daten erfasst, so wird nichts geändert. Alle Kurse werden in einer Transaktion geändert.
	 *
	 * @param requests   die IDs der Schüler und die Einstellungen für das Zuordnen, zugeordnet zur ID des Kurses
	 *
	 * @return die geänderten Schülerzuordnungen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder ein Schüler nicht existiert, (CONFLICT) wenn ein Schüler keinen
	 *                                 aktuellen Lernabschnitt in einem Jahrgang des Kurses oder keine passende Fachwahl hat, bei
	 *                                 gesperrtem Kurswechsel im bisherigen Kurs bereits Daten erfasst sind oder mehreren Kursen
	 *                                 desselben Fachs zugeordnet werden soll, (FORBIDDEN) bei fehlender Kompetenz zum
	 *                                 Ändern der Leistungsdaten
	 */
	public List<KursSchuelerZuordnung> assign(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		TransactionSupport.transactional(() -> {
			final List<KursSchuelerZuordnungContext> contexts = loadContexts(requests.keySet(), getIdsSchueler(requests));
			checkSameFach(contexts, requests);
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte = new LinkedHashMap<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				final List<DTOSchuelerLernabschnittsdaten> list = getLernabschnitte(context, requests.get(context.kurs().ID).idsSchueler).stream()
						.filter(la -> !context.isInKurs(la))
						.toList();
				final long withoutLernabschnitt = list.stream().filter(la -> !context.isKandidat(la)).count();
				if (withoutLernabschnitt > 0) {
					throw new ApiOperationException(Status.CONFLICT, NO_LERNABSCHNITT.formatted(withoutLernabschnitt));
				}
				lernabschnitte.put(context, list);
			}
			checkKompetenz(lernabschnitte.values().stream().flatMap(Collection::stream).toList());
			final var fachwahlen = new KursSchuelerZuordnungFachwahlen(repositories.fachbelegungenRepository(), lernabschnitte);
			for (final var entry : lernabschnitte.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				if (context.isGost() && requests.get(context.kurs().ID).nurMitFachwahl) {
					final long withoutFachwahl = entry.getValue().stream().filter(la -> Boolean.FALSE.equals(fachwahlen.matchesKursart(context, la))).count();
					if (withoutFachwahl > 0) {
						throw new ApiOperationException(Status.CONFLICT, NO_FACHWAHL.formatted(withoutFachwahl));
					}
				}
			}
			final Map<KursSchuelerZuordnungContext, Map<DTOSchuelerLernabschnittsdaten, DTOSchuelerLeistungsdaten>> assignments = new LinkedHashMap<>();
			final List<DTOSchuelerLeistungsdaten> kurswechselLocked = new ArrayList<>();
			for (final var entry : lernabschnitte.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				final Map<DTOSchuelerLernabschnittsdaten, DTOSchuelerLeistungsdaten> map = new LinkedHashMap<>();
				for (final DTOSchuelerLernabschnittsdaten la : entry.getValue()) {
					final DTOSchuelerLeistungsdaten ld = findLeistungToAssign(context, la, request.kurswechsel);
					map.put(la, ld);
					if ((ld != null) && (ld.Kurs_ID != null) && request.sperreBeiErfasstenDaten) {
						kurswechselLocked.add(ld);
					}
				}
				assignments.put(context, map);
			}
			final int countRecordedData = recordedData.getIdsWithRecordedData(kurswechselLocked).size();
			if (countRecordedData > 0) {
				throw new ApiOperationException(Status.CONFLICT, RECORDED_DATA_KURSWECHSEL.formatted(countRecordedData));
			}
			final List<DTOSchuelerLeistungsdaten> updated = new ArrayList<>();
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> withoutLeistungsdaten = new LinkedHashMap<>();
			for (final var entry : assignments.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				for (final var assignment : entry.getValue().entrySet()) {
					final DTOSchuelerLernabschnittsdaten la = assignment.getKey();
					final DTOSchuelerLeistungsdaten ld = assignment.getValue();
					if (ld == null) {
						withoutLeistungsdaten.computeIfAbsent(context, c -> new ArrayList<>()).add(la);
					} else {
						assignKurs(context, ld, fachwahlen.get(context, la), ld.Kursart);
						updated.add(ld);
					}
				}
			}
			final List<DTOSchuelerLeistungsdaten> created = createLeistungsdaten(withoutLeistungsdaten, fachwahlen);
			if (!updated.isEmpty()) {
				repositories.leistungsdatenRepository().update(updated);
			}
			if (!created.isEmpty()) {
				repositories.leistungsdatenRepository().create(created);
			}
		});
		return getByKursIds(requests.keySet());
	}

	/**
	 * Entfernt die Schüler aus den Kursen. Die Leistungsdaten bleiben erhalten, es wird nur der Kurs gelöst. Ist das Entfernen bei
	 * erfassten Daten gesperrt, so wird nichts geändert, wenn bei einem der Schüler Noten, Bemerkungen, Mahnungen oder Fehlstunden
	 * erfasst sind. Alle Kurse werden in einer Transaktion geändert.
	 *
	 * @param requests   die IDs der Schüler und die Angabe, ob das Entfernen bei erfassten Daten gesperrt ist, zugeordnet zur ID des Kurses
	 *
	 * @return die geänderten Schülerzuordnungen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder ein Schüler nicht existiert, (CONFLICT) wenn ein Schüler nicht im
	 *                                 Kurs ist oder bei gesperrtem Entfernen bereits Daten erfasst sind, (FORBIDDEN) bei fehlender
	 *                                 Kompetenz zum Ändern der Leistungsdaten
	 */
	public List<KursSchuelerZuordnung> remove(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		TransactionSupport.transactional(() -> {
			final List<KursSchuelerZuordnungContext> contexts = loadContexts(requests.keySet(), getIdsSchueler(requests));
			final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> leistungenLocked = new ArrayList<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				final List<DTOSchuelerLernabschnittsdaten> list = getLernabschnitteInKurs(context, request.idsSchueler);
				final List<DTOSchuelerLeistungsdaten> listLeistungen = list.stream().map(context::getLeistungInKurs).toList();
				lernabschnitte.addAll(list);
				leistungen.addAll(listLeistungen);
				if (request.sperreBeiErfasstenDaten) {
					leistungenLocked.addAll(listLeistungen);
				}
			}
			checkKompetenz(lernabschnitte);
			final int countRecordedData = recordedData.getIdsWithRecordedData(leistungenLocked).size();
			if (countRecordedData > 0) {
				throw new ApiOperationException(Status.CONFLICT, RECORDED_DATA.formatted(countRecordedData));
			}
			leistungen.forEach(ld -> ld.Kurs_ID = null);
			if (!leistungen.isEmpty()) {
				repositories.leistungsdatenRepository().update(leistungen);
			}
		});
		return getByKursIds(requests.keySet());
	}

	/**
	 * Setzt bei Differenzierungskursen die Kursart E oder G der Schüler. Alle Kurse werden in einer Transaktion geändert.
	 *
	 * @param requests   die IDs der Schüler und die Kursart, zugeordnet zur ID des Kurses
	 *
	 * @return die geänderten Schülerzuordnungen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder ein Schüler nicht existiert, (BAD_REQUEST) wenn ein Kurs kein
	 *                                 Differenzierungskurs ist oder die Kursart nicht E oder G ist, (CONFLICT) wenn ein Schüler nicht im Kurs
	 *                                 ist, (FORBIDDEN) bei fehlender Kompetenz zum Ändern der Leistungsdaten
	 */
	public List<KursSchuelerZuordnung> setKursart(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		TransactionSupport.transactional(() -> {
			final List<KursSchuelerZuordnungContext> contexts = loadContexts(requests.keySet(), getIdsSchueler(requests));
			final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				if (!context.isDifferenzierungskurs()) {
					throw new ApiOperationException(Status.BAD_REQUEST, NOT_DIFFERENZIERUNGSKURS);
				}
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				final String kuerzelE = ZulaessigeKursart.E.daten(context.schuljahr()).kuerzel;
				final String kuerzelG = ZulaessigeKursart.G.daten(context.schuljahr()).kuerzel;
				if (!kuerzelE.equals(request.kursart) && !kuerzelG.equals(request.kursart)) {
					throw new ApiOperationException(Status.BAD_REQUEST, INVALID_KURSART.formatted(request.kursart));
				}
				final List<DTOSchuelerLernabschnittsdaten> list = getLernabschnitteInKurs(context, request.idsSchueler);
				lernabschnitte.addAll(list);
				for (final DTOSchuelerLernabschnittsdaten la : list) {
					final DTOSchuelerLeistungsdaten ld = context.getLeistungInKurs(la);
					ld.Kursart = request.kursart;
					leistungen.add(ld);
				}
			}
			checkKompetenz(lernabschnitte);
			if (!leistungen.isEmpty()) {
				repositories.leistungsdatenRepository().update(leistungen);
			}
		});
		return getByKursIds(requests.keySet());
	}

	private static Map<Long, List<Long>> getIdsSchueler(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		final Map<Long, List<Long>> result = new HashMap<>();
		requests.forEach((idKurs, request) -> result.put(idKurs, request.idsSchueler));
		return result;
	}

	/**
	 * Lädt die Daten der Kurse. Je Schuljahresabschnitt werden die Lernabschnitte und die Leistungsdaten in den Fächern der Kurse mit
	 * je einer Abfrage geladen: beim Lesen die der Jahrgänge der Kurse und der Schüler in den Kursen bzw. alle des Schuljahresabschnitts,
	 * wenn ein jahrgangsübergreifender Kurs dabei ist, beim Ändern nur die der angefragten Schüler, deren Existenz zuvor mit einer
	 * Abfrage geprüft wird. Schüler mit Löschvermerk gelten dabei wie in der Liste als nicht vorhanden.
	 *
	 * @param idsKurse              die IDs der Kurse
	 * @param idsSchuelerByKurs     die IDs der zu ändernden Schüler je ID des Kurses oder null beim Lesen
	 *
	 * @return die Daten der Kurse in der Reihenfolge der IDs
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs, sein Schuljahresabschnitt oder einer der Schüler nicht existiert
	 *                                 bzw. einen Löschvermerk hat
	 */
	private List<KursSchuelerZuordnungContext> loadContexts(final Collection<Long> idsKurse, final Map<Long, List<Long>> idsSchuelerByKurs) {
		final List<Long> ids = List.copyOf(new LinkedHashSet<>(idsKurse));
		final Map<Long, DTOKurs> kurse = ids.isEmpty() ? Map.of() : repositories.kurseRepository().findMapByIds(ids);
		for (final long id : ids) {
			if (!kurse.containsKey(id)) {
				throw new ApiOperationException(Status.NOT_FOUND, KURS_NOT_FOUND.formatted(id));
			}
		}
		final List<Long> idsAbschnitte = kurse.values().stream().map(k -> k.Schuljahresabschnitts_ID).distinct().toList();
		final Map<Long, DTOSchuljahresabschnitte> abschnitte = idsAbschnitte.isEmpty() ? Map.of()
				: repositories.schuljahresabschnitteRepository().findMapByIds(idsAbschnitte);
		for (final long id : idsAbschnitte) {
			if (!abschnitte.containsKey(id)) {
				throw new ApiOperationException(Status.NOT_FOUND, ABSCHNITT_NOT_FOUND.formatted(id));
			}
		}
		if (idsSchuelerByKurs != null) {
			final Set<Long> idsSchueler = idsSchuelerByKurs.values().stream().flatMap(Collection::stream).collect(Collectors.toCollection(LinkedHashSet::new));
			if (repositories.schuelerRepository().existsByIdsWithoutLoeschvermerk(idsSchueler).size() != idsSchueler.size()) {
				throw new ApiOperationException(Status.NOT_FOUND, SCHUELER_NOT_FOUND);
			}
		}
		final Map<Long, KursSchuelerZuordnungContext> contexts = new HashMap<>();
		final Map<Long, List<DTOKurs>> kurseByAbschnitt = ids.stream().map(kurse::get)
				.collect(Collectors.groupingBy(k -> k.Schuljahresabschnitts_ID, LinkedHashMap::new, Collectors.toList()));
		for (final var entry : kurseByAbschnitt.entrySet()) {
			final DTOSchuljahresabschnitte abschnitt = abschnitte.get(entry.getKey());
			final List<DTOKurs> kurseInAbschnitt = entry.getValue();
			final Map<Long, List<Long>> idsJahrgaengeByKurs = kurseInAbschnitt.stream()
					.collect(Collectors.toMap(k -> k.ID, KursMapper.INSTANCE::mapIdJahrgaenge));
			final List<Long> idsFaecher = kurseInAbschnitt.stream().map(k -> k.Fach_ID).distinct().toList();
			final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte;
			final List<DTOSchuelerLeistungsdaten> leistungen;
			if (idsSchuelerByKurs != null) {
				final List<Long> idsSchueler = kurseInAbschnitt.stream().flatMap(k -> idsSchuelerByKurs.get(k.ID).stream()).distinct().toList();
				lernabschnitte = repositories.lernabschnittRepository().getMapBySchuelerIDsAndSchuljahreabschnitt(idsSchueler, abschnitt.ID);
				leistungen = loadLeistungen(lernabschnitte.values(), idsFaecher);
			} else if (idsJahrgaengeByKurs.values().stream().anyMatch(List::isEmpty)) {
				lernabschnitte = toMapBySchueler(repositories.lernabschnittRepository().findListCurrentBySchuljahresabschnitt(abschnitt.ID));
				leistungen = repositories.leistungsdatenRepository().findListBySchuljahresabschnittAndFaecher(abschnitt.ID, idsFaecher);
			} else {
				final List<Long> idsJahrgaenge = idsJahrgaengeByKurs.values().stream().flatMap(List::stream).distinct().toList();
				lernabschnitte = toMapBySchueler(repositories.lernabschnittRepository()
						.findListCurrentByJahrgaengeOrKurse(abschnitt.ID, idsJahrgaenge, kurseInAbschnitt.stream().map(k -> k.ID).toList()));
				leistungen = loadLeistungen(lernabschnitte.values(), idsFaecher);
			}
			final Map<Long, Map<Long, List<DTOSchuelerLeistungsdaten>>> leistungenByFach = leistungen.stream()
					.collect(Collectors.groupingBy(ld -> ld.Fach_ID, Collectors.groupingBy(ld -> ld.Abschnitt_ID)));
			for (final DTOKurs kurs : kurseInAbschnitt) {
				contexts.put(kurs.ID, new KursSchuelerZuordnungContext(kurs, abschnitt, new HashSet<>(idsJahrgaengeByKurs.get(kurs.ID)), lernabschnitte,
						leistungenByFach.getOrDefault(kurs.Fach_ID, Map.of())));
			}
		}
		return ids.stream().map(contexts::get).toList();
	}

	private static Map<Long, DTOSchuelerLernabschnittsdaten> toMapBySchueler(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		return lernabschnitte.stream().collect(Collectors.toMap(la -> la.Schueler_ID, Function.identity(), (a, b) -> a, HashMap::new));
	}

	private List<DTOSchuelerLeistungsdaten> loadLeistungen(final Collection<DTOSchuelerLernabschnittsdaten> lernabschnitte, final List<Long> idsFaecher) {
		if (lernabschnitte.isEmpty()) {
			return List.of();
		}
		return repositories.leistungsdatenRepository().findListByLernabschnittAndFach(lernabschnitte.stream().map(la -> la.ID).toList(), idsFaecher);
	}

	/**
	 * Prüft, dass kein Schüler in einer Anfrage mehreren Kursen desselben Fachs im selben Schuljahresabschnitt zugeordnet werden soll,
	 * da die Kurse sonst dieselben Leistungsdaten ändern würden.
	 *
	 * @param contexts   die Daten der Kurse
	 * @param requests   die Anfragen je ID des Kurses
	 *
	 * @throws ApiOperationException   (CONFLICT) wenn ein Schüler mehreren Kursen desselben Fachs zugeordnet werden soll
	 */
	private static void checkSameFach(final List<KursSchuelerZuordnungContext> contexts, final Map<Long, KursSchuelerZuordnungRequest> requests) {
		final HashMap2D<Long, Long, Set<Long>> idsSchuelerByAbschnittAndFach = new HashMap2D<>();
		final Set<Long> idsConflict = new HashSet<>();
		for (final KursSchuelerZuordnungContext context : contexts) {
			Set<Long> idsSchueler = idsSchuelerByAbschnittAndFach.getOrNull(context.abschnitt().ID, context.kurs().Fach_ID);
			if (idsSchueler == null) {
				idsSchueler = new HashSet<>();
				idsSchuelerByAbschnittAndFach.put(context.abschnitt().ID, context.kurs().Fach_ID, idsSchueler);
			}
			for (final long id : new LinkedHashSet<>(requests.get(context.kurs().ID).idsSchueler)) {
				if (!idsSchueler.add(id)) {
					idsConflict.add(id);
				}
			}
		}
		if (!idsConflict.isEmpty()) {
			throw new ApiOperationException(Status.CONFLICT, SAME_FACH.formatted(idsConflict.size()));
		}
	}

	private static List<DTOSchuelerLernabschnittsdaten> getLernabschnitte(final KursSchuelerZuordnungContext context, final List<Long> idsSchueler) {
		final Set<Long> ids = new LinkedHashSet<>(idsSchueler);
		final long withoutLernabschnitt = ids.stream().filter(id -> !context.lernabschnitte().containsKey(id)).count();
		if (withoutLernabschnitt > 0) {
			throw new ApiOperationException(Status.CONFLICT, NO_LERNABSCHNITT.formatted(withoutLernabschnitt));
		}
		return ids.stream().map(context.lernabschnitte()::get).toList();
	}

	private static List<DTOSchuelerLernabschnittsdaten> getLernabschnitteInKurs(final KursSchuelerZuordnungContext context, final List<Long> idsSchueler) {
		final Set<Long> ids = new LinkedHashSet<>(idsSchueler);
		final List<DTOSchuelerLernabschnittsdaten> result = ids.stream()
				.map(context.lernabschnitte()::get)
				.filter(la -> (la != null) && context.isInKurs(la))
				.toList();
		if (result.size() != ids.size()) {
			throw new ApiOperationException(Status.CONFLICT, NOT_IN_KURS.formatted(ids.size() - result.size()));
		}
		return result;
	}

	private void checkKompetenz(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		// Lernabschnitte ohne Klasse werden mit null geprüft, da eine funktionsbezogene Kompetenz für sie nicht genügt
		final Long[] idsKlassen = lernabschnitte.stream().map(la -> la.Klassen_ID).distinct().toArray(Long[]::new);
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen);
	}

	/**
	 * Bestimmt die vorhandenen Leistungsdaten im Fach, in die der Kurs eingetragen wird: zuerst Leistungsdaten ohne Kurs, beim Kurswechsel
	 * sonst die Leistungsdaten in einem anderen Kurs.
	 *
	 * @param context       die Daten des Kurses
	 * @param la            der Lernabschnitt
	 * @param kurswechsel   true, wenn Leistungsdaten in einem anderen Kurs den Kurs wechseln
	 *
	 * @return die Leistungsdaten oder null, wenn neue Leistungsdaten angelegt werden müssen
	 */
	private static DTOSchuelerLeistungsdaten findLeistungToAssign(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la,
			final boolean kurswechsel) {
		final List<DTOSchuelerLeistungsdaten> leistungen = context.getLeistungen(la);
		final DTOSchuelerLeistungsdaten withoutKurs = leistungen.stream().filter(l -> l.Kurs_ID == null).findFirst().orElse(null);
		if ((withoutKurs != null) || !kurswechsel) {
			return withoutKurs;
		}
		return context.getLeistungForKurswechsel(la);
	}

	/**
	 * Legt neue Leistungsdaten mit dem Kurs an. Die Fächer und die Kursarten des Vorjahres werden nur geladen, wenn Leistungsdaten
	 * anzulegen sind.
	 *
	 * @param lernabschnitte   die Lernabschnitte ohne passende Leistungsdaten, zugeordnet zu den Daten ihres Kurses
	 * @param fachwahlen       die Fachwahlen der Schüler
	 *
	 * @return die neuen, noch nicht gespeicherten Leistungsdaten
	 */
	private List<DTOSchuelerLeistungsdaten> createLeistungsdaten(final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte,
			final KursSchuelerZuordnungFachwahlen fachwahlen) {
		if (lernabschnitte.isEmpty()) {
			return List.of();
		}
		final Map<Long, DTOFach> faecher = repositories.fachRepository()
				.findMapByIds(lernabschnitte.keySet().stream().map(c -> c.kurs().Fach_ID).distinct().toList());
		final var kursartenPreviousYear = new KursSchuelerZuordnungKursartenPreviousYear(repositories.leistungsdatenRepository(), lernabschnitte);
		final List<DTOSchuelerLeistungsdaten> result = new ArrayList<>();
		for (final var entry : lernabschnitte.entrySet()) {
			final KursSchuelerZuordnungContext context = entry.getKey();
			final DTOFach fach = faecher.get(context.kurs().Fach_ID);
			for (final DTOSchuelerLernabschnittsdaten la : entry.getValue()) {
				final DTOSchuelerLeistungsdaten ld = new DTOSchuelerLeistungsdaten(-1L, la.ID, context.kurs().Fach_ID);
				ld.Sortierung = (fach == null) ? null : fach.SortierungAllg;
				ld.AufZeugnis = true;
				ld.Gewichtung = 1;
				ld.FehlStd = 0;
				ld.uFehlStd = 0;
				assignKurs(context, ld, fachwahlen.get(context, la), kursartenPreviousYear.get(context, la.Schueler_ID));
				result.add(ld);
			}
		}
		return result;
	}

	/**
	 * Trägt den Kurs in die Leistungsdaten ein (siehe {@link SchuelerLeistungsdatenKursartResolver#assignKurs}).
	 *
	 * @param context          die Daten des Kurses
	 * @param ld               die Leistungsdaten
	 * @param fachwahl         die Fachwahl in der gymnasialen Oberstufe oder null
	 * @param kursartBefore    die Kursart vor dem Zuordnen bzw. im Vorjahr, die bei einem Differenzierungskurs erhalten bleibt
	 */
	private static void assignKurs(final KursSchuelerZuordnungContext context, final DTOSchuelerLeistungsdaten ld, final KursSchuelerZuordnungFachwahl fachwahl,
			final String kursartBefore) {
		final int schuljahr = context.schuljahr();
		if ((fachwahl != null) && (ld.AbiFach == null) && (fachwahl.abiturfach() != null)) {
			ld.AbiFach = String.valueOf(fachwahl.abiturfach());
		}
		SchuelerLeistungsdatenKursartResolver.assignKurs(ld, context.kurs(), schuljahr);
		if (context.kurs().WochenStd != null) {
			ld.Wochenstunden = context.kurs().WochenStd;
		}
		if (context.isDifferenzierungskurs() && (ZulaessigeKursart.E.daten(schuljahr).kuerzel.equals(kursartBefore)
				|| ZulaessigeKursart.G.daten(schuljahr).kuerzel.equals(kursartBefore))) {
			ld.Kursart = kursartBefore;
		}
		if ((fachwahl != null) && "S".equals(fachwahl.kursart()) && ZulaessigeKursart.GKM.daten(schuljahr).kuerzel.equals(ld.Kursart)) {
			ld.Kursart = ZulaessigeKursart.GKS.daten(schuljahr).kuerzel;
		}
	}

}
