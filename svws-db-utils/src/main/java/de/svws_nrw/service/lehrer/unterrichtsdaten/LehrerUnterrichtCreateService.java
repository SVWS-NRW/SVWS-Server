package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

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
 * Leistungsdaten in dem Fach ohne Kurs, bei Kursunterricht Leistungsdaten zu dem Kurs. Das Anlegen erfolgt über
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
		validate(daten);
		final DTOSchuljahresabschnitte abschnitt = schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
						"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
		if (lehrerRepository.existsByIds(List.of(daten.idLehrer)).isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Lehrer mit der ID %d gefunden werden.".formatted(daten.idLehrer));
		}
		final DTOKurs kurs = (daten.idKurs == null) ? null : getKurs(daten.idKurs, abschnitt.ID);
		final long idFach = (kurs == null) ? daten.idFach : kurs.Fach_ID;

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
			} else if (leistungsdaten.stream().anyMatch(ld -> (ld.Abschnitt_ID == la.ID) && exists(ld, kurs, idFach))) {
				ergebnis.idsSchuelerVorhanden.add(idSchueler);
			} else if (leistungsdaten.stream().anyMatch(ld -> (ld.Abschnitt_ID == la.ID) && (ld.Fach_ID == idFach))) {
				// Ein Fach darf im Lernabschnitt nur einmal belegt sein, auch nicht ohne Kurs und in einem Kurs
				ergebnis.idsSchuelerFachBelegt.add(idSchueler);
			} else {
				ergebnis.idsSchuelerAnzulegen.add(idSchueler);
				requests.add(createRequest(la.ID, idFach, kurs, daten));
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
	 * @param daten   die Daten des Unterrichts
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten
	 */
	private static void validate(final LehrerUnterrichtCreateRequest daten) {
		if ((daten == null) || (daten.idsSchueler == null) || daten.idsSchueler.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Daten des anzulegenden Unterrichts oder die Liste der Schüler sind ungültig.");
		}
		if ((daten.idKurs == null) && (daten.idFach < 0)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für Klassenunterricht muss ein Fach angegeben werden.");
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
	 * zu dem Fach ohne Kurs.
	 *
	 * @param ld       die Leistungsdaten
	 * @param kurs     der Kurs oder null bei Klassenunterricht
	 * @param idFach   die ID des Faches
	 *
	 * @return true, wenn die Leistungsdaten bereits zu dem Unterricht gehören
	 */
	private static boolean exists(final DTOSchuelerLeistungsdaten ld, final DTOKurs kurs, final long idFach) {
		if (kurs != null) {
			return (ld.Kurs_ID != null) && (ld.Kurs_ID == kurs.ID);
		}
		return (ld.Kurs_ID == null) && (ld.Fach_ID == idFach);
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
