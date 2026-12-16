package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service legt einen Unterricht einer Lehrkraft für mehrere Schüler an, d.h. für jeden Schüler werden Leistungsdaten
 * in seinem Lernabschnitt mit der Wechselnummer 0 im Schuljahresabschnitt angelegt. Schüler ohne einen solchen
 * Lernabschnitt und Schüler, die bereits Leistungsdaten zu dem Unterricht haben, werden übersprungen: bei Klassenunterricht
 * Leistungsdaten in dem Fach ohne Kurs mit der gleichen allgemeinen Kursart, bei Kursunterricht Leistungsdaten zu dem Kurs.
 * Außerdem werden Schüler übersprungen, die das Fach mit der gleichen allgemeinen Kursart (z.B. GK oder DK) belegt haben oder in
 * der gymnasialen Oberstufe mit einer Kursart der Laufbahn belegt haben, wenn auch der Unterricht eine solche Kursart hat. Ist das
 * Fach sonst bereits belegt, so wird der Unterricht trotzdem angelegt und der Schüler mit einem Hinweis gemeldet. Das Anlegen erfolgt über
 * {@link SchuelerLeistungsdatenService#createMultiple(List)} in einer Transaktion, einschließlich der dortigen
 * Prüfung der Kompetenzen für die Klassen der Lernabschnitte.
 */
public final class LehrerUnterrichtCreateService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final KurseRepository kurseRepository;
	private final SchuelerLeistungsdatenService leistungsdatenService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param lehrerRepository                  das Repository für die Lehrer
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param kurseRepository                   das Repository für die Kurse
	 * @param leistungsdatenService             der Service zum Anlegen der Leistungsdaten
	 */
	public LehrerUnterrichtCreateService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository, final LehrerRepository lehrerRepository,
			final SchuelerLernabschnittRepository lernabschnittRepository, final SchuelerLeistungsdatenRepository leistungsdatenRepository,
			final KurseRepository kurseRepository, final SchuelerLeistungsdatenService leistungsdatenService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.lehrerRepository = lehrerRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.kurseRepository = kurseRepository;
		this.leistungsdatenService = leistungsdatenService;
	}

	/**
	 * Legt den Unterricht für die Schüler an oder prüft nur, für welche Schüler er angelegt würde.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 * @param checkOnly                true, wenn nur geprüft und nichts angelegt werden soll
	 *
	 * @return das Ergebnis mit den anzulegenden bzw. angelegten und den übersprungenen Schülern
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten, (NOT_FOUND) wenn der Schuljahresabschnitt,
	 *                                 die Lehrkraft oder der Kurs nicht existiert
	 */
	public LehrerUnterrichtCreateResponse create(final long idSchuljahresabschnitt, final LehrerUnterrichtCreateRequest daten, final boolean checkOnly) {
		validate(daten, checkOnly);
		final DTOSchuljahresabschnitte abschnitt = schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
						"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
		if (lehrerRepository.existsByIds(List.of(daten.idLehrer)).isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Lehrer mit der ID %d gefunden werden.".formatted(daten.idLehrer));
		}
		final DTOKurs kurs = (daten.idKurs == null) ? null : getKurs(daten.idKurs, abschnitt.ID);
		final long idFach = (kurs == null) ? daten.idFach : kurs.Fach_ID;
		final boolean istKursunterricht = (kurs != null) || daten.istKursunterricht;
		final String kursartAllg = getKursartAllg((kurs == null) ? daten.kursart : kurs.KursartAllg, abschnitt.Jahr);

		// Bestimme die Lernabschnitte der Schüler und deren Leistungsdaten
		final Set<Long> idsSchueler = new TreeSet<>(daten.idsSchueler);
		final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnittBySchueler = new HashMap<>();
		for (final DTOSchuelerLernabschnittsdaten la : lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(idsSchueler, abschnitt.ID).values()) {
			lernabschnittBySchueler.put(la.Schueler_ID, la);
		}
		final List<Long> idsLernabschnitte = lernabschnittBySchueler.values().stream().map(la -> la.ID).toList();
		final List<DTOSchuelerLeistungsdaten> leistungsdaten = idsLernabschnitte.isEmpty() ? List.of()
				: leistungsdatenRepository.findListByLernabschnitt(idsLernabschnitte);

		// Ordne die Schüler zu und erstelle die Requests für die anzulegenden Leistungsdaten
		final LehrerUnterrichtCreateResponse ergebnis = new LehrerUnterrichtCreateResponse();
		final List<SchuelerLeistungsdatenCreateRequest> requests = new ArrayList<>();
		for (final long idSchueler : idsSchueler) {
			final DTOSchuelerLernabschnittsdaten la = lernabschnittBySchueler.get(idSchueler);
			if (la == null) {
				ergebnis.idsSchuelerOhneLernabschnitt.add(idSchueler);
			} else if (leistungsdaten.stream().anyMatch(ld -> (ld.Abschnitt_ID == la.ID) && exists(ld, kurs, istKursunterricht, idFach, kursartAllg, abschnitt.Jahr))) {
				ergebnis.idsSchuelerVorhanden.add(idSchueler);
			} else {
				final List<DTOSchuelerLeistungsdaten> leistungenFach = leistungsdaten.stream()
						.filter(ld -> (ld.Abschnitt_ID == la.ID) && (ld.Fach_ID == idFach)).toList();
				if (!leistungenFach.isEmpty() && istGesperrt(leistungenFach, kursartAllg, la, abschnitt.Jahr)) {
					ergebnis.idsSchuelerFachBelegt.add(idSchueler);
				} else {
					if (!leistungenFach.isEmpty()) {
						ergebnis.idsSchuelerFachBelegtHinweis.add(idSchueler);
					}
					ergebnis.idsSchuelerAnzulegen.add(idSchueler);
					requests.add(createRequest(la.ID, idFach, kurs, daten));
				}
			}
		}
		if (!checkOnly && !requests.isEmpty()) {
			ergebnis.leistungsdaten.addAll(leistungsdatenService.createMultiple(requests));
		}
		return ergebnis;
	}

	/**
	 * Prüft die Daten des Unterrichts.
	 *
	 * @param daten       die Daten des Unterrichts
	 * @param checkOnly   true, wenn nur geprüft und nichts angelegt werden soll
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten
	 */
	private static void validate(final LehrerUnterrichtCreateRequest daten, final boolean checkOnly) {
		if ((daten == null) || (daten.idsSchueler == null) || daten.idsSchueler.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Daten des anzulegenden Unterrichts oder die Liste der Schüler sind ungültig.");
		}
		if ((daten.idKurs == null) && (daten.idFach < 0)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für Klassenunterricht muss ein Fach angegeben werden.");
		}
		if (daten.istKursunterricht && (daten.idKurs == null) && !checkOnly) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Kursunterricht ohne Kurs kann nur geprüft, aber nicht angelegt werden.");
		}
		if (daten.wochenstunden < 0) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Wochenstunden dürfen nicht negativ sein.");
		}
	}

	/**
	 * Bestimmt den Kurs und prüft, ob er zum Schuljahresabschnitt gehört.
	 *
	 * @param idKurs                   die ID des Kurses
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return der Kurs
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn der Kurs nicht existiert, (BAD_REQUEST) wenn er zu einem anderen Abschnitt gehört
	 */
	private DTOKurs getKurs(final long idKurs, final long idSchuljahresabschnitt) {
		final DTOKurs kurs = kurseRepository.findById(idKurs)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Kurs mit der ID %d gefunden werden.".formatted(idKurs)));
		if (kurs.Schuljahresabschnitts_ID != idSchuljahresabschnitt) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Kurs mit der ID %d gehört nicht zum Schuljahresabschnitt.".formatted(idKurs));
		}
		return kurs;
	}

	/**
	 * Prüft, ob die Leistungsdaten bereits zu dem Unterricht gehören: bei Kursunterricht zu dem Kurs, bei Klassenunterricht
	 * zu dem Fach ohne Kurs mit der gleichen allgemeinen Kursart. Zu einem noch nicht angelegten Kurs gibt es keine Leistungsdaten.
	 *
	 * @param ld                  die Leistungsdaten
	 * @param kurs                der Kurs oder null bei Klassenunterricht bzw. einem noch nicht angelegten Kurs
	 * @param istKursunterricht   true bei Kursunterricht
	 * @param idFach              die ID des Faches
	 * @param kursartAllg         die allgemeine Kursart des Unterrichts
	 * @param schuljahr           das Schuljahr
	 *
	 * @return true, wenn die Leistungsdaten bereits zu dem Unterricht gehören
	 */
	private static boolean exists(final DTOSchuelerLeistungsdaten ld, final DTOKurs kurs, final boolean istKursunterricht, final long idFach,
			final String kursartAllg, final int schuljahr) {
		if (istKursunterricht) {
			return (kurs != null) && (ld.Kurs_ID != null) && (ld.Kurs_ID == kurs.ID);
		}
		return (ld.Kurs_ID == null) && (ld.Fach_ID == idFach) && kursartAllg.equals(getKursartAllg(ld, schuljahr));
	}

	/**
	 * Prüft, ob der Unterricht wegen der vorhandenen Leistungsdaten im Fach nicht zusätzlich angelegt werden kann: bei der
	 * gleichen allgemeinen Kursart oder in der gymnasialen Oberstufe, wenn sowohl der Unterricht als auch eine vorhandene
	 * Belegung eine Kursart der Laufbahn hat. Kursarten ohne allgemeine Kursart (z.B. AG oder ZUV) dürfen mehrfach vorkommen.
	 *
	 * @param leistungenFach   die vorhandenen Leistungsdaten des Lernabschnitts im Fach
	 * @param kursartAllg      die allgemeine Kursart des Unterrichts
	 * @param la               der Lernabschnitt
	 * @param schuljahr        das Schuljahr
	 *
	 * @return true, wenn der Unterricht nicht angelegt werden kann
	 */
	private static boolean istGesperrt(final List<DTOSchuelerLeistungsdaten> leistungenFach, final String kursartAllg,
			final DTOSchuelerLernabschnittsdaten la, final int schuljahr) {
		final boolean pruefeLaufbahn = istGymOb(la) && istLaufbahnKursart(kursartAllg, schuljahr);
		for (final DTOSchuelerLeistungsdaten ld : leistungenFach) {
			final String kursartAllgLd = getKursartAllg(ld, schuljahr);
			if ((hatAllgemeineKursart(kursartAllgLd, schuljahr) && kursartAllgLd.equals(kursartAllg))
					|| (pruefeLaufbahn && istLaufbahnKursart(kursartAllgLd, schuljahr))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Bestimmt die allgemeine Kursart zu dem Kürzel einer Kursart oder einer allgemeinen Kursart. Ohne Kürzel wird
	 * Unterricht im Klassenverband (PUK) angenommen, eine Kursart ohne allgemeine Kursart steht für sich selbst.
	 *
	 * @param kuerzel     das Kürzel oder null
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die allgemeine Kursart
	 */
	private static String getKursartAllg(final String kuerzel, final int schuljahr) {
		final String tmp = ((kuerzel == null) || kuerzel.isBlank()) ? ZulaessigeKursart.PUK.daten(schuljahr).kuerzel : kuerzel;
		final ZulaessigeKursart kursart = ZulaessigeKursart.data().getWertByKuerzel(tmp);
		final var eintrag = (kursart == null) ? null : kursart.daten(schuljahr);
		return ((eintrag == null) || (eintrag.kuerzelAllg == null)) ? tmp : eintrag.kuerzelAllg;
	}

	/**
	 * Bestimmt die allgemeine Kursart von Leistungsdaten.
	 *
	 * @param ld          die Leistungsdaten
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die allgemeine Kursart
	 */
	private static String getKursartAllg(final DTOSchuelerLeistungsdaten ld, final int schuljahr) {
		return getKursartAllg((ld.KursartAllg == null) ? ld.Kursart : ld.KursartAllg, schuljahr);
	}

	/**
	 * Prüft, ob es Kursarten mit dieser allgemeinen Kursart gibt (z.B. GK oder DK). Kursarten ohne allgemeine Kursart
	 * (z.B. PUK, AG oder ZUV) dürfen in einem Fach mehrfach vorkommen.
	 *
	 * @param kursartAllg   die allgemeine Kursart
	 * @param schuljahr     das Schuljahr
	 *
	 * @return true, wenn es sich um eine allgemeine Kursart handelt
	 */
	private static boolean hatAllgemeineKursart(final String kursartAllg, final int schuljahr) {
		return ZulaessigeKursart.data().getWerteBySchuljahr(schuljahr).stream()
				.map(k -> k.daten(schuljahr)).anyMatch(e -> (e != null) && kursartAllg.equals(e.kuerzelAllg));
	}

	/**
	 * Prüft, ob die allgemeine Kursart zur Laufbahn in der gymnasialen Oberstufe gehört (z.B. GK, LK, ZK, VTF oder PJK).
	 * Kursarten der Oberstufe ohne allgemeine Kursart (ZUV) gehören nicht dazu.
	 *
	 * @param kursartAllg   die allgemeine Kursart
	 * @param schuljahr     das Schuljahr
	 *
	 * @return true, wenn die Kursart zur Laufbahn gehört
	 */
	private static boolean istLaufbahnKursart(final String kursartAllg, final int schuljahr) {
		return ZulaessigeKursart.data().getWerteBySchuljahr(schuljahr).stream()
				.map(k -> k.daten(schuljahr)).anyMatch(e -> (e != null) && e.erlaubtGOSt && kursartAllg.equals(e.kuerzelAllg));
	}

	/**
	 * Prüft, ob der Lernabschnitt zu einem Jahrgang der gymnasialen Oberstufe gehört.
	 *
	 * @param la   der Lernabschnitt
	 *
	 * @return true, wenn der Jahrgang zur gymnasialen Oberstufe gehört
	 */
	private static boolean istGymOb(final DTOSchuelerLernabschnittsdaten la) {
		final Jahrgaenge jahrgang = (la.ASDJahrgang == null) ? null : Jahrgaenge.data().getWertBySchluessel(la.ASDJahrgang);
		return (jahrgang != null) && jahrgang.istGymOb();
	}

	/**
	 * Erstellt den Request für die Leistungsdaten eines Lernabschnitts. Bei Kursunterricht bestimmt der Kurs den
	 * Fachlehrer und ggf. die Kursart.
	 *
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 * @param idFach            die ID des Faches
	 * @param kurs              der Kurs oder null bei Klassenunterricht
	 * @param daten             die Daten des Unterrichts
	 *
	 * @return der Request
	 */
	private static SchuelerLeistungsdatenCreateRequest createRequest(final long idLernabschnitt, final long idFach, final DTOKurs kurs,
			final LehrerUnterrichtCreateRequest daten) {
		final var request = new SchuelerLeistungsdatenCreateRequest();
		request.lernabschnittID = idLernabschnitt;
		request.fachID = idFach;
		request.kursID = (kurs == null) ? null : kurs.ID;
		request.kursart = daten.kursart;
		request.lehrerID = (kurs == null) ? daten.idLehrer : null;
		request.wochenstunden = daten.wochenstunden;
		return request;
	}

}
