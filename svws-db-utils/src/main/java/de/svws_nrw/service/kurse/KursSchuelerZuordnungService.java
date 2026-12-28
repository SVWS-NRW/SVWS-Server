package de.svws_nrw.service.kurse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnung;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.core.types.gost.GostAbiturFach;
import de.svws_nrw.core.types.gost.GostKursart;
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
	private static final String INVALID_KURSART = "Die Kursart %s ist beim Kurs %s nicht zulässig.";
	private static final String NO_FACHWAHL_KURSART = "%d Schüler haben keine zur Kursart %s passende Fachwahl.";
	private static final String SAME_FACH = "%d Schüler sollen mehreren Kursen desselben Fachs zugeordnet werden.";
	private static final String RECORDED_DATA_SCHIENENKONFLIKT = "%d Schüler können nicht zugeordnet werden, da in einem Kurs mit gemeinsamer Schiene "
			+ "bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst sind.";
	private static final String NO_SCHIENENKONFLIKT = "Der Kurs %s hat keine gemeinsame Schiene mit dem Kurs %s im selben Schuljahresabschnitt.";
	private static final String KURSART_ONLY_IN_Q2 = "Die Kursart %s gibt es erst in der Q2, das trifft auf %d Schüler nicht zu.";
	private static final String LEISTUNGSKURS_NOT_IN_EF = "Der Leistungskurs %s ist in der EF nicht zulässig, das trifft auf %d Schüler zu.";
	private static final String SCHIENENKONFLIKT_IN_REQUEST = "Der Kurs mit der ID %d wird in der Anfrage selbst zugeordnet und kann daher nicht verlassen werden.";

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
			final boolean hasQ2 = all.get(context).stream().anyMatch(context::isQ2);
			context.getKursarten().stream()
					.filter(k -> hasQ2 || !KursSchuelerZuordnungContext.isOnlyInQ2(k))
					.forEach(k -> zuordnung.kursarten.add(k.daten(context.schuljahr()).kuerzel));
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
	 * In der gymnasialen Oberstufe werden Abiturfach (erst ab der Q1) und Schriftlichkeit aus der Fachwahl übernommen. Bei einem Differenzierungskurs
	 * bleibt die Kursart E oder G beim Kurswechsel erhalten, neue Schüler erhalten die Kursart E oder G des Vorjahres im Fach, sonst G.
	 * Ist in der Anfrage eine Kursart angegeben, so erhalten die Schüler diese Kursart (siehe {@link #setKursart(Map)}). Sind Kurse mit
	 * gemeinsamer Schiene angegeben, so verlassen die Schüler diese Kurse (Schienenkonflikt): im selben Fach wechselt der Schüler den
	 * Kurs, in einem anderen Fach werden die Leistungsdaten gelöscht, sofern keine Daten erfasst sind, sonst wird nur der Kurs gelöst
	 * bzw. bei gesperrtem Entfernen nichts geändert.
	 * Schüler, die bereits im Kurs sind, werden nicht geändert. Ist das Entfernen bei erfassten Daten gesperrt, so gilt das auch für den
	 * Kurswechsel: Sind im bisherigen Kurs bereits Daten erfasst, so wird nichts geändert. Alle Kurse werden in einer Transaktion geändert.
	 *
	 * @param requests   die IDs der Schüler und die Einstellungen für das Zuordnen, zugeordnet zur ID des Kurses
	 *
	 * @return die geänderten Schülerzuordnungen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder ein Schüler nicht existiert, (BAD_REQUEST) wenn die angegebene
	 *                                 Kursart beim Kurs nicht zulässig ist, Schüler der EF einem Leistungskurs zugeordnet werden sollen
	 *                                 oder ein angegebener Kurs keine gemeinsame Schiene mit dem Kurs hat, (CONFLICT) wenn ein Schüler keinen aktuellen Lernabschnitt in einem Jahrgang des
	 *                                 Kurses oder keine passende Fachwahl hat, bei gesperrtem Kurswechsel im bisherigen Kurs bzw.
	 *                                 gesperrtem Entfernen in einem Kurs mit gemeinsamer Schiene bereits Daten erfasst sind oder
	 *                                 mehreren Kursen desselben Fachs zugeordnet werden soll, (FORBIDDEN) bei fehlender Kompetenz zum
	 *                                 Ändern der Leistungsdaten
	 */
	public List<KursSchuelerZuordnung> assign(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		TransactionSupport.transactional(() -> {
			final Map<Long, List<Long>> idsSchuelerByKurs = getIdsSchuelerWithSchienenkonflikte(requests);
			final List<KursSchuelerZuordnungContext> allContexts = loadContexts(idsSchuelerByKurs.keySet(), idsSchuelerByKurs);
			final List<KursSchuelerZuordnungContext> contexts = allContexts.subList(0, requests.size());
			final Map<Long, KursSchuelerZuordnungContext> contextsById = allContexts.stream()
					.collect(Collectors.toMap(c -> c.kurs().ID, Function.identity()));
			checkSchienenkonflikte(contexts, requests, contextsById);
			final Map<KursSchuelerZuordnungContext, ZulaessigeKursart> kursarten = new HashMap<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				final String kursart = requests.get(context.kurs().ID).kursart;
				if (kursart != null) {
					kursarten.put(context, getKursartOrException(context, kursart));
				}
			}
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
			checkKursartHalbjahr(lernabschnitte, kursarten);
			checkLeistungskursEF(lernabschnitte);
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
			checkKursartFachwahl(lernabschnitte, requests, fachwahlen);
			final Map<KursSchuelerZuordnungContext, Map<DTOSchuelerLernabschnittsdaten, DTOSchuelerLeistungsdaten>> assignments = new LinkedHashMap<>();
			final List<DTOSchuelerLeistungsdaten> kurswechselLocked = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> conflictLeistungen = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> conflictLeistungenLocked = new ArrayList<>();
			for (final var entry : lernabschnitte.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				final Map<DTOSchuelerLernabschnittsdaten, DTOSchuelerLeistungsdaten> map = new LinkedHashMap<>();
				for (final DTOSchuelerLernabschnittsdaten la : entry.getValue()) {
					final List<DTOSchuelerLeistungsdaten> leistungenInConflictKurse = request.idsKurseSchienenkonflikt.stream()
							.map(id -> contextsById.get(id).getLeistungInKurs(la))
							.filter(Objects::nonNull)
							.toList();
					// Im selben Fach wechselt der Schüler aus dem Kurs mit gemeinsamer Schiene in den Kurs, in anderen Fächern wird dieser verlassen
					final DTOSchuelerLeistungsdaten ld = leistungenInConflictKurse.stream().filter(l -> l.Fach_ID == context.kurs().Fach_ID).findFirst()
							.orElseGet(() -> findLeistungToAssign(context, la, request.kurswechsel));
					map.put(la, ld);
					if ((ld != null) && (ld.Kurs_ID != null) && request.sperreBeiErfasstenDaten) {
						kurswechselLocked.add(ld);
					}
					for (final DTOSchuelerLeistungsdaten conflict : leistungenInConflictKurse) {
						if (conflict != ld) {
							conflictLeistungen.add(conflict);
							if (request.sperreBeiErfasstenDaten) {
								conflictLeistungenLocked.add(conflict);
							}
						}
					}
				}
				assignments.put(context, map);
			}
			final List<DTOSchuelerLeistungsdaten> checkRecordedData = new ArrayList<>(kurswechselLocked);
			checkRecordedData.addAll(conflictLeistungen);
			final Set<Long> idsRecordedData = recordedData.getIdsWithRecordedData(checkRecordedData);
			final long countRecordedData = kurswechselLocked.stream().filter(ld -> idsRecordedData.contains(ld.ID)).count();
			if (countRecordedData > 0) {
				throw new ApiOperationException(Status.CONFLICT, RECORDED_DATA_KURSWECHSEL.formatted(countRecordedData));
			}
			final long countRecordedDataConflicts = conflictLeistungenLocked.stream().filter(ld -> idsRecordedData.contains(ld.ID)).count();
			if (countRecordedDataConflicts > 0) {
				throw new ApiOperationException(Status.CONFLICT, RECORDED_DATA_SCHIENENKONFLIKT.formatted(countRecordedDataConflicts));
			}
			final List<DTOSchuelerLeistungsdaten> updated = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> deleted = new ArrayList<>();
			for (final DTOSchuelerLeistungsdaten conflict : conflictLeistungen) {
				if (idsRecordedData.contains(conflict.ID)) {
					conflict.Kurs_ID = null;
					updated.add(conflict);
				} else {
					deleted.add(conflict);
				}
			}
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> withoutLeistungsdaten = new LinkedHashMap<>();
			for (final var entry : assignments.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				for (final var assignment : entry.getValue().entrySet()) {
					final DTOSchuelerLernabschnittsdaten la = assignment.getKey();
					final DTOSchuelerLeistungsdaten ld = assignment.getValue();
					if (ld == null) {
						withoutLeistungsdaten.computeIfAbsent(context, c -> new ArrayList<>()).add(la);
					} else {
						assignKurs(context, la, ld, fachwahlen.get(context, la), ld.Kursart);
						applyKursart(context, la, ld, kursarten.get(context));
						updated.add(ld);
					}
				}
			}
			final List<DTOSchuelerLeistungsdaten> created = createLeistungsdaten(withoutLeistungsdaten, fachwahlen, kursarten);
			if (!updated.isEmpty()) {
				repositories.leistungsdatenRepository().update(updated);
			}
			if (!deleted.isEmpty()) {
				repositories.leistungsdatenRepository().delete(deleted);
			}
			if (!created.isEmpty()) {
				repositories.leistungsdatenRepository().create(created);
			}
		});
		return getByKursIds(requests.keySet());
	}

	/**
	 * Gibt die IDs der Schüler je Kurs zurück, zuerst für die Kurse der Anfragen und danach für die Kurse mit gemeinsamer Schiene, die
	 * die Schüler verlassen sollen. Diese werden mit den Kursen der Anfragen in einem Zug geladen und teilen sich daher deren
	 * Lernabschnitte und, bei gleichem Fach, deren Leistungsdaten.
	 *
	 * @param requests   die Anfragen je ID des Kurses
	 *
	 * @return die IDs der Schüler je ID des Kurses
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn ein Kurs, der verlassen werden soll, selbst Kurs einer Anfrage ist
	 */
	private static Map<Long, List<Long>> getIdsSchuelerWithSchienenkonflikte(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		final Map<Long, List<Long>> result = new LinkedHashMap<>(getIdsSchueler(requests));
		final Map<Long, Set<Long>> idsSchuelerByConflictKurs = new LinkedHashMap<>();
		requests.forEach((idKurs, request) -> {
			for (final Long idConflictKurs : request.idsKurseSchienenkonflikt) {
				if ((idConflictKurs == null) || requests.containsKey(idConflictKurs)) {
					throw new ApiOperationException(Status.BAD_REQUEST, SCHIENENKONFLIKT_IN_REQUEST.formatted(idConflictKurs));
				}
				idsSchuelerByConflictKurs.computeIfAbsent(idConflictKurs, id -> new LinkedHashSet<>()).addAll(request.idsSchueler);
			}
		});
		idsSchuelerByConflictKurs.forEach((idKurs, idsSchueler) -> result.put(idKurs, new ArrayList<>(idsSchueler)));
		return result;
	}

	/**
	 * Prüft, dass jeder Kurs, den die Schüler beim Zuordnen verlassen sollen, im selben Schuljahresabschnitt liegt und mindestens eine
	 * Schiene mit dem Kurs der Anfrage gemeinsam hat.
	 *
	 * @param contexts       die Daten der Kurse der Anfragen
	 * @param requests       die Anfragen je ID des Kurses
	 * @param contextsById   die Daten aller geladenen Kurse je ID
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn ein Kurs keine gemeinsame Schiene mit dem Kurs der Anfrage hat
	 */
	private static void checkSchienenkonflikte(final List<KursSchuelerZuordnungContext> contexts, final Map<Long, KursSchuelerZuordnungRequest> requests,
			final Map<Long, KursSchuelerZuordnungContext> contextsById) {
		for (final KursSchuelerZuordnungContext context : contexts) {
			final Set<Integer> schienen = new HashSet<>(KursMapper.INSTANCE.mapSchienen(context.kurs().Schienen));
			for (final long idConflictKurs : requests.get(context.kurs().ID).idsKurseSchienenkonflikt) {
				final KursSchuelerZuordnungContext conflictContext = contextsById.get(idConflictKurs);
				if ((conflictContext.abschnitt().ID != context.abschnitt().ID)
						|| KursMapper.INSTANCE.mapSchienen(conflictContext.kurs().Schienen).stream().noneMatch(schienen::contains)) {
					throw new ApiOperationException(Status.BAD_REQUEST, NO_SCHIENENKONFLIKT.formatted(conflictContext.kurs().KurzBez, context.kurs().KurzBez));
				}
			}
		}
	}

	/**
	 * Entfernt die Schüler aus den Kursen. Die Leistungsdaten bleiben erhalten und es wird nur der Kurs gelöst, sofern nicht das Löschen
	 * der Leistungsdaten angegeben ist. Ist das Entfernen bei erfassten Daten gesperrt oder sollen die Leistungsdaten gelöscht werden, so
	 * wird nichts geändert, wenn bei einem der Schüler Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst sind. Alle Kurse werden in einer Transaktion geändert.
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
			final List<DTOSchuelerLeistungsdaten> leistungenDelete = new ArrayList<>();
			final List<DTOSchuelerLeistungsdaten> leistungenLocked = new ArrayList<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				final List<DTOSchuelerLernabschnittsdaten> list = getLernabschnitteInKurs(context, request.idsSchueler);
				final List<DTOSchuelerLeistungsdaten> listLeistungen = list.stream().map(context::getLeistungInKurs).toList();
				lernabschnitte.addAll(list);
				(request.leistungsdatenLoeschen ? leistungenDelete : leistungen).addAll(listLeistungen);
				if (request.sperreBeiErfasstenDaten || request.leistungsdatenLoeschen) {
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
			if (!leistungenDelete.isEmpty()) {
				repositories.leistungsdatenRepository().delete(leistungenDelete);
			}
		});
		return getByKursIds(requests.keySet());
	}

	/**
	 * Setzt die Kursart der Schüler: E oder G bei einem Differenzierungskurs, GKM, GKS, AB3, AB4 oder AB5 bei einem Grundkurs und LK1 oder
	 * LK2 bei einem Leistungskurs der gymnasialen Oberstufe. In der gymnasialen Oberstufe wird das Abiturfach der Leistungsdaten
	 * entsprechend gesetzt, die Fachwahl in der Laufbahnplanung bleibt unverändert. Ist nur eine Kursart im Rahmen der Fachwahl erlaubt,
	 * so muss die Kursart zur Fachwahl passen. Erfasste Daten sperren das Setzen der Kursart nicht. Alle Kurse werden in einer
	 * Transaktion geändert.
	 *
	 * @param requests   die IDs der Schüler und die Kursart, zugeordnet zur ID des Kurses
	 *
	 * @return die geänderten Schülerzuordnungen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn ein Kurs oder ein Schüler nicht existiert, (BAD_REQUEST) wenn die Kursart beim
	 *                                 Kurs oder in der EF nicht zulässig ist, (CONFLICT) wenn ein Schüler nicht im Kurs ist oder die Kursart nicht zur
	 *                                 Fachwahl passt, (FORBIDDEN) bei fehlender Kompetenz zum Ändern der Leistungsdaten
	 */
	public List<KursSchuelerZuordnung> setKursart(final Map<Long, KursSchuelerZuordnungRequest> requests) {
		TransactionSupport.transactional(() -> {
			final List<KursSchuelerZuordnungContext> contexts = loadContexts(requests.keySet(), getIdsSchueler(requests));
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte = new LinkedHashMap<>();
			final Map<KursSchuelerZuordnungContext, ZulaessigeKursart> kursarten = new HashMap<>();
			for (final KursSchuelerZuordnungContext context : contexts) {
				final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
				kursarten.put(context, getKursartOrException(context, request.kursart));
				lernabschnitte.put(context, getLernabschnitteInKurs(context, request.idsSchueler));
			}
			checkKursartHalbjahr(lernabschnitte, kursarten);
			checkLeistungskursEF(lernabschnitte);
			checkKompetenz(lernabschnitte.values().stream().flatMap(Collection::stream).toList());
			checkKursartFachwahl(lernabschnitte, requests, new KursSchuelerZuordnungFachwahlen(repositories.fachbelegungenRepository(), lernabschnitte));
			final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();
			for (final var entry : lernabschnitte.entrySet()) {
				final KursSchuelerZuordnungContext context = entry.getKey();
				for (final DTOSchuelerLernabschnittsdaten la : entry.getValue()) {
					final DTOSchuelerLeistungsdaten ld = context.getLeistungInKurs(la);
					applyKursart(context, la, ld, kursarten.get(context));
					leistungen.add(ld);
				}
			}
			if (!leistungen.isEmpty()) {
				repositories.leistungsdatenRepository().update(leistungen);
			}
		});
		return getByKursIds(requests.keySet());
	}

	/**
	 * Gibt die Kursart zum Kürzel zurück, sofern bei den Schülern des Kurses zu ihr gewechselt werden kann.
	 *
	 * @param context   die Daten des Kurses
	 * @param kuerzel   das Kürzel der Kursart
	 *
	 * @return die Kursart
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Kursart beim Kurs nicht zulässig ist
	 */
	private static ZulaessigeKursart getKursartOrException(final KursSchuelerZuordnungContext context, final String kuerzel) {
		final ZulaessigeKursart kursart = (kuerzel == null) ? null : context.getKursart(kuerzel);
		if (kursart == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, INVALID_KURSART.formatted(kuerzel, context.kurs().KurzBez));
		}
		return kursart;
	}

	/**
	 * Prüft in der gymnasialen Oberstufe, dass die angegebene Kursart zur Fachwahl der Schüler passt, sofern nur im Rahmen der Fachwahl
	 * zugeordnet werden darf.
	 *
	 * @param lernabschnitte   die Lernabschnitte der Schüler, zugeordnet zu den Daten ihres Kurses
	 * @param requests         die Anfragen je ID des Kurses
	 * @param fachwahlen       die Fachwahlen der Schüler
	 *
	 * @throws ApiOperationException   (CONFLICT) wenn die Kursart bei einem Schüler nicht zur Fachwahl passt
	 */
	private static void checkKursartFachwahl(final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte,
			final Map<Long, KursSchuelerZuordnungRequest> requests, final KursSchuelerZuordnungFachwahlen fachwahlen) {
		for (final var entry : lernabschnitte.entrySet()) {
			final KursSchuelerZuordnungContext context = entry.getKey();
			final KursSchuelerZuordnungRequest request = requests.get(context.kurs().ID);
			if (!context.isGost() || !request.nurMitFachwahl || (request.kursart == null)) {
				continue;
			}
			final ZulaessigeKursart kursart = context.getKursart(request.kursart);
			final long withoutFachwahl = entry.getValue().stream()
					.filter(la -> (context.getHalbjahr(la) != null) && (fachwahlen.getKursart(context, la) != kursart))
					.count();
			if (withoutFachwahl > 0) {
				throw new ApiOperationException(Status.CONFLICT, NO_FACHWAHL_KURSART.formatted(withoutFachwahl, request.kursart));
			}
		}
	}

	/**
	 * Prüft, dass die angegebene Kursart im Halbjahr der Schüler zulässig ist (siehe {@link KursSchuelerZuordnungContext#isOnlyInQ2}).
	 *
	 * @param lernabschnitte   die Lernabschnitte der Schüler, zugeordnet zu den Daten ihres Kurses
	 * @param kursarten        die in den Anfragen angegebenen Kursarten, zugeordnet zu den Daten ihres Kurses
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Kursart bei einem Schüler im Halbjahr nicht zulässig ist
	 */
	private static void checkKursartHalbjahr(final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte,
			final Map<KursSchuelerZuordnungContext, ZulaessigeKursart> kursarten) {
		for (final var entry : kursarten.entrySet()) {
			final KursSchuelerZuordnungContext context = entry.getKey();
			final ZulaessigeKursart kursart = entry.getValue();
			if (!KursSchuelerZuordnungContext.isOnlyInQ2(kursart)) {
				continue;
			}
			final long notInQ2 = lernabschnitte.get(context).stream().filter(la -> !context.isQ2(la)).count();
			if (notInQ2 > 0) {
				throw new ApiOperationException(Status.BAD_REQUEST, KURSART_ONLY_IN_Q2.formatted(kursart.daten(context.schuljahr()).kuerzel, notInQ2));
			}
		}
	}

	/**
	 * Prüft, dass kein Schüler der EF in einem Leistungskurs ist, da es dort noch keine Abiturfächer gibt.
	 *
	 * @param lernabschnitte   die Lernabschnitte der Schüler, zugeordnet zu den Daten ihres Kurses
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn Schüler der EF einen Leistungskurs betreffen
	 */
	private static void checkLeistungskursEF(final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte) {
		for (final var entry : lernabschnitte.entrySet()) {
			final DTOKurs kurs = entry.getKey().kurs();
			if (GostKursart.fromKuerzel(kurs.KursartAllg) != GostKursart.LK) {
				continue;
			}
			final long inEF = entry.getValue().stream().filter(KursSchuelerZuordnungContext::isEF).count();
			if (inEF > 0) {
				throw new ApiOperationException(Status.BAD_REQUEST, LEISTUNGSKURS_NOT_IN_EF.formatted(kurs.KurzBez, inEF));
			}
		}
	}

	/**
	 * Setzt die Kursart der Leistungsdaten. In der gymnasialen Oberstufe wird das zur Kursart gehörende Abiturfach gesetzt. In der Q1 bleibt
	 * das Abiturfach bei GKM und GKS erhalten, da diese Kursarten dort auch für die Abiturfächer gelten. In der EF gibt es kein Abiturfach.
	 *
	 * @param context   die Daten des Kurses
	 * @param la        der Lernabschnitt der Leistungsdaten
	 * @param ld        die Leistungsdaten
	 * @param kursart   die Kursart oder null, wenn die Kursart unverändert bleibt
	 */
	private static void applyKursart(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la, final DTOSchuelerLeistungsdaten ld,
			final ZulaessigeKursart kursart) {
		if (kursart == null) {
			return;
		}
		ld.Kursart = kursart.daten(context.schuljahr()).kuerzel;
		if (context.isGost()) {
			ld.AbiFach = switch (kursart) {
				case LK1 -> "1";
				case LK2 -> "2";
				case AB3 -> "3";
				case AB4 -> "4";
				case AB5 -> "5";
				default -> (context.isQ2(la) || KursSchuelerZuordnungContext.isEF(la)) ? null : ld.AbiFach;
			};
		}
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
	 * @param kursarten        die in den Anfragen angegebenen Kursarten, zugeordnet zu den Daten ihres Kurses
	 *
	 * @return die neuen, noch nicht gespeicherten Leistungsdaten
	 */
	private List<DTOSchuelerLeistungsdaten> createLeistungsdaten(final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte,
			final KursSchuelerZuordnungFachwahlen fachwahlen, final Map<KursSchuelerZuordnungContext, ZulaessigeKursart> kursarten) {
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
				assignKurs(context, la, ld, fachwahlen.get(context, la), kursartenPreviousYear.get(context, la.Schueler_ID));
				applyKursart(context, la, ld, kursarten.get(context));
				result.add(ld);
			}
		}
		return result;
	}

	/**
	 * Trägt den Kurs in die Leistungsdaten ein (siehe {@link SchuelerLeistungsdatenKursartResolver#assignKurs}). Wird dabei die Kursart in
	 * einem Grundkurs neu bestimmt, so richtet sie sich nach dem Halbjahr und der Fachwahl. In der EF gibt es noch kein Abiturfach, es wird
	 * daher nicht aus der Fachwahl übernommen.
	 *
	 * @param context          die Daten des Kurses
	 * @param la               der Lernabschnitt der Leistungsdaten
	 * @param ld               die Leistungsdaten
	 * @param fachwahl         die Fachwahl in der gymnasialen Oberstufe oder null
	 * @param kursartBefore    die Kursart vor dem Zuordnen bzw. im Vorjahr, die bei einem Differenzierungskurs erhalten bleibt
	 */
	private static void assignKurs(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la, final DTOSchuelerLeistungsdaten ld,
			final KursSchuelerZuordnungFachwahl fachwahl, final String kursartBefore) {
		final int schuljahr = context.schuljahr();
		if ((fachwahl != null) && (ld.AbiFach == null) && (fachwahl.abiturfach() != null) && !KursSchuelerZuordnungContext.isEF(la)) {
			ld.AbiFach = String.valueOf(fachwahl.abiturfach());
		}
		final boolean isNewGrundkurs = (GostKursart.fromKuerzel(context.kurs().KursartAllg) == GostKursart.GK)
				&& !context.kurs().KursartAllg.equals(ld.KursartAllg);
		SchuelerLeistungsdatenKursartResolver.assignKurs(ld, context.kurs(), schuljahr, la.ASDJahrgang);
		// Ohne Fachwahl gilt in der gymnasialen Oberstufe die Kursart nach dem Abiturfach der Leistungsdaten
		if (isNewGrundkurs && ((context.getHalbjahr(la) == null) || ((fachwahl != null) && (fachwahl.kursart() != null)))) {
			final GostAbiturFach abiturfach = GostAbiturFach.fromIDString(ld.AbiFach);
			ld.Kursart = KursSchuelerZuordnungFachwahlen.getGrundkursart(context, la, (fachwahl == null) ? null : fachwahl.kursart(),
					(abiturfach == null) ? null : abiturfach.id).daten(schuljahr).kuerzel;
		}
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
