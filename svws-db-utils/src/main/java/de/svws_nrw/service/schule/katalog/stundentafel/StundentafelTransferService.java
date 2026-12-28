package de.svws_nrw.service.schule.katalog.stundentafel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenKursartResolver;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service überträgt die Fächer einer Stundentafel in die Leistungsdaten der Schüler von Klassen. Für jeden Schüler
 * ohne Löschvermerk mit einem Lernabschnitt (Wechselnummer 0) in einer der Klassen im Schuljahresabschnitt werden Leistungsdaten zu den
 * sichtbaren Fächern der Stundentafel angelegt. Hat ein Schüler ein Fach bereits in den Leistungsdaten, so wird das Fach
 * bei ihm übersprungen. Die spezielle Kursart der Leistungsdaten wird wie beim Zuordnen eines Kurses aus der allgemeinen
 * Kursart des Faches und dem Jahrgang des Lernabschnitts bestimmt, ein Abiturfach wird dabei nicht gesetzt. Die Kompetenz
 * des Benutzers für die Klassen wird vorab geprüft, auch wenn nichts anzulegen ist. Das Anlegen erfolgt über
 * {@link SchuelerLeistungsdatenService#createMultiple(List)} in einer Transaktion.
 */
public final class StundentafelTransferService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final StundentafelRepository stundentafelRepository;
	private final StundentafelFachRepository stundentafelFachRepository;
	private final KlassenRepository klassenRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final SchuelerLeistungsdatenService leistungsdatenService;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param stundentafelRepository            das Repository für die Stundentafeln
	 * @param stundentafelFachRepository        das Repository für die Fächer der Stundentafeln
	 * @param klassenRepository                 das Repository für die Klassen
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param leistungsdatenService             der Service zum Anlegen der Leistungsdaten
	 * @param benutzerKompetenzService          der Service zur Prüfung der Kompetenzen des Benutzers
	 */
	public StundentafelTransferService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final StundentafelRepository stundentafelRepository, final StundentafelFachRepository stundentafelFachRepository,
			final KlassenRepository klassenRepository, final SchuelerLernabschnittRepository lernabschnittRepository,
			final SchuelerLeistungsdatenRepository leistungsdatenRepository, final SchuelerLeistungsdatenService leistungsdatenService,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.stundentafelRepository = stundentafelRepository;
		this.stundentafelFachRepository = stundentafelFachRepository;
		this.klassenRepository = klassenRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.leistungsdatenService = leistungsdatenService;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Überträgt die sichtbaren Fächer der Stundentafel in die Leistungsdaten der Schüler der Klassen.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param request                  die Stundentafel und die Klassen
	 *
	 * @return das Ergebnis mit den angelegten Leistungsdaten und den Schülern, bei denen Fächer übersprungen wurden
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten oder einer Klasse aus einem anderen Schuljahresabschnitt,
	 *                                 (NOT_FOUND) wenn der Schuljahresabschnitt, die Stundentafel oder eine Klasse nicht existiert
	 */
	public StundentafelTransferResponse transfer(final long idSchuljahresabschnitt, final StundentafelTransferRequest request) {
		if ((request == null) || (request.idsKlassen == null) || request.idsKlassen.isEmpty() || request.idsKlassen.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es muss mindestens eine Klasse angegeben werden.");
		}
		final List<Long> idsKlassen = request.idsKlassen.stream().distinct().toList();
		return TransactionSupport.transactional(() -> {
			// Die Kompetenz wird ohne Datenbankzugriff vorab geprüft, damit sie auch gilt, wenn nichts anzulegen ist
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen.toArray(new Long[0]));
			final DTOSchuljahresabschnitte abschnitt = findSchuljahresabschnitt(idSchuljahresabschnitt);
			if (stundentafelRepository.findById(request.idStundentafel).isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Keine Stundentafel mit der ID %d gefunden.".formatted(request.idStundentafel));
			}
			validateKlassen(idsKlassen, idSchuljahresabschnitt);
			final List<DTOStundentafelFaecher> faecher = findVisibleFaecher(request.idStundentafel);

			// Bestimme die Lernabschnitte (Wechselnummer 0) der Schüler ohne Löschvermerk der Klassen im Schuljahresabschnitt, sortiert nach der ID des Schülers
			final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnittBySchueler = new TreeMap<>();
			for (final DTOSchuelerLernabschnittsdaten la : lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(idsKlassen, idSchuljahresabschnitt)) {
				lernabschnittBySchueler.putIfAbsent(la.Schueler_ID, la);
			}
			return createLeistungsdaten(lernabschnittBySchueler.values(), faecher, abschnitt.Jahr);
		});
	}

	/**
	 * Überträgt die sichtbaren Fächer der Stundentafel in die Leistungsdaten eines Lernabschnitts eines Schülers.
	 * Der Lernabschnitt kann auch eine Wechselnummer ungleich 0 haben.
	 *
	 * @param idStundentafel    die ID der Stundentafel
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 *
	 * @return das Ergebnis mit den angelegten Leistungsdaten und dem Schüler, falls Fächer übersprungen wurden
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn die Stundentafel oder der Lernabschnitt nicht existiert
	 */
	public StundentafelTransferResponse transferToLernabschnitt(final long idStundentafel, final long idLernabschnitt) {
		return TransactionSupport.transactional(() -> {
			if (stundentafelRepository.findById(idStundentafel).isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Keine Stundentafel mit der ID %d gefunden.".formatted(idStundentafel));
			}
			final DTOSchuelerLernabschnittsdaten lernabschnitt = lernabschnittRepository.findById(idLernabschnitt)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Kein Lernabschnitt mit der ID %d gefunden.".formatted(idLernabschnitt)));
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(lernabschnitt.Klassen_ID);
			final DTOSchuljahresabschnitte abschnitt = findSchuljahresabschnitt(lernabschnitt.Schuljahresabschnitts_ID);
			return createLeistungsdaten(List.of(lernabschnitt), findVisibleFaecher(idStundentafel), abschnitt.Jahr);
		});
	}

	/**
	 * Bestimmt den Schuljahresabschnitt.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return der Schuljahresabschnitt
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn der Schuljahresabschnitt nicht existiert
	 */
	private DTOSchuljahresabschnitte findSchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return schuljahresabschnitteRepository.findById(idSchuljahresabschnitt).orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
				"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
	}

	/**
	 * Bestimmt die sichtbaren Fächer der Stundentafel, sortiert nach der Sortierung und der ID. Dabei wird geprüft, ob
	 * Wochenstunden und Gewichtung im Wertebereich der Leistungsdaten liegen, da ältere Daten diesen überschreiten können.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 *
	 * @return die sichtbaren Fächer
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn bei einem sichtbaren Fach ein Wert außerhalb des Wertebereichs liegt
	 */
	private List<DTOStundentafelFaecher> findVisibleFaecher(final long idStundentafel) {
		final List<DTOStundentafelFaecher> faecher = stundentafelFachRepository.findListByStundentafeln(List.of(idStundentafel)).stream()
				.filter(f -> (f.Sichtbar == null) || f.Sichtbar)
				.sorted(Comparator.comparing((final DTOStundentafelFaecher f) -> (f.Sortierung == null) ? Integer.MAX_VALUE : f.Sortierung)
						.thenComparingLong(f -> f.ID))
				.toList();
		for (final DTOStundentafelFaecher fach : faecher) {
			validateWertebereich(fach.ID, "Wochenstunden", fach.WochenStd, StundentafelFachCreateRequest.MAX_WOCHENSTUNDEN);
			validateWertebereich(fach.ID, "Gewichtung", fach.Gewichtung, StundentafelFachCreateRequest.MAX_GEWICHTUNG);
		}
		return faecher;
	}

	/**
	 * Prüft, ob ein Wert eines Faches der Stundentafel im Wertebereich von 0 bis zum Maximum liegt. Ein fehlender Wert ist zulässig.
	 *
	 * @param idFach        die ID des Faches der Stundentafel
	 * @param bezeichnung   die Bezeichnung des Wertes für die Fehlermeldung
	 * @param wert          der Wert oder null
	 * @param max           das Maximum
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn der Wert außerhalb des Wertebereichs liegt
	 */
	private static void validateWertebereich(final long idFach, final String bezeichnung, final Integer wert, final int max) {
		if ((wert != null) && ((wert < 0) || (wert > max))) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Wert für die %s des Fachs mit der ID %d in der Stundentafel liegt außerhalb des zulässigen Bereichs (0 bis %d)."
					.formatted(bezeichnung, idFach, max));
		}
	}

	/**
	 * Legt in den Lernabschnitten die Leistungsdaten zu den Fächern an, die dort noch nicht vorhanden sind.
	 *
	 * @param lernabschnitte   die Lernabschnitte, höchstens einer je Schüler
	 * @param faecher          die zu übertragenden Fächer der Stundentafel
	 * @param schuljahr        das Schuljahr der Lernabschnitte
	 *
	 * @return das Ergebnis mit den angelegten Leistungsdaten und den Schülern, bei denen Fächer übersprungen wurden
	 */
	private StundentafelTransferResponse createLeistungsdaten(final Collection<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final List<DTOStundentafelFaecher> faecher, final int schuljahr) {
		final StundentafelTransferResponse result = new StundentafelTransferResponse();
		for (final DTOSchuelerLernabschnittsdaten la : lernabschnitte) {
			result.idsSchueler.add(la.Schueler_ID);
		}
		if (lernabschnitte.isEmpty() || faecher.isEmpty()) {
			return result;
		}

		// Bestimme die bereits vorhandenen Fächer je Lernabschnitt
		final Set<String> existing = new HashSet<>();
		for (final DTOSchuelerLeistungsdaten ld : leistungsdatenRepository.findListByLernabschnitt(lernabschnitte.stream().map(la -> la.ID).toList())) {
			existing.add(ld.Abschnitt_ID + ":" + ld.Fach_ID);
		}

		// Erstelle die Requests für die fehlenden Fächer
		final Set<Long> idsSchuelerFachVorhanden = new TreeSet<>();
		final List<SchuelerLeistungsdatenCreateRequest> requests = new ArrayList<>();
		for (final DTOSchuelerLernabschnittsdaten la : lernabschnitte) {
			for (final DTOStundentafelFaecher fach : faecher) {
				if (existing.contains(la.ID + ":" + fach.Fach_ID)) {
					idsSchuelerFachVorhanden.add(la.Schueler_ID);
				} else {
					requests.add(createRequest(la, fach, schuljahr));
				}
			}
		}
		result.idsSchuelerFachVorhanden.addAll(idsSchuelerFachVorhanden);
		if (!requests.isEmpty()) {
			result.leistungsdaten.addAll(leistungsdatenService.createMultiple(requests));
		}
		return result;
	}

	/**
	 * Prüft, ob die Klassen existieren und zum Schuljahresabschnitt gehören.
	 *
	 * @param idsKlassen               die IDs der Klassen
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn eine Klasse nicht existiert, (BAD_REQUEST) wenn sie zu einem anderen Abschnitt gehört
	 */
	private void validateKlassen(final List<Long> idsKlassen, final long idSchuljahresabschnitt) {
		final List<DTOKlassen> klassen = klassenRepository.findListByIds(idsKlassen);
		final Set<Long> found = new HashSet<>();
		for (final DTOKlassen klasse : klassen) {
			if (klasse.Schuljahresabschnitts_ID != idSchuljahresabschnitt) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die Klasse mit der ID %d gehört nicht zum Schuljahresabschnitt.".formatted(klasse.ID));
			}
			found.add(klasse.ID);
		}
		for (final long idKlasse : idsKlassen) {
			if (!found.contains(idKlasse)) {
				throw new ApiOperationException(Status.NOT_FOUND, "Es konnte keine Klasse mit der ID %d gefunden werden.".formatted(idKlasse));
			}
		}
	}

	/**
	 * Erstellt den Request für die Leistungsdaten eines Faches der Stundentafel in einem Lernabschnitt. Die spezielle
	 * Kursart wird wie beim Zuordnen eines Kurses bestimmt. Das dabei ggf. ermittelte Abiturfach (z. B. 1 bei einem
	 * Leistungskurs) wird nicht übernommen, da es sich bei mehreren Leistungskursen einer Stundentafel nicht eindeutig
	 * ergibt. Ohne allgemeine Kursart bleibt die Kursart leer, die Leistungsdaten erhalten dann die Kursart PUK.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 * @param fach            das Fach der Stundentafel
	 * @param schuljahr       das Schuljahr des Lernabschnitts
	 *
	 * @return der Request
	 */
	private static SchuelerLeistungsdatenCreateRequest createRequest(final DTOSchuelerLernabschnittsdaten lernabschnitt, final DTOStundentafelFaecher fach,
			final int schuljahr) {
		final var request = new SchuelerLeistungsdatenCreateRequest();
		request.lernabschnittID = lernabschnitt.ID;
		request.fachID = fach.Fach_ID;
		request.kursart = (fach.KursartAllg == null) ? null
				: SchuelerLeistungsdatenKursartResolver.resolve(fach.KursartAllg, null, null, schuljahr, lernabschnitt.ASDJahrgang).kursart();
		request.wochenstunden = fach.WochenStd;
		request.lehrerID = fach.Lehrer_ID;
		request.istEpochal = fach.EpochenUnterricht;
		request.gewichtungAllgemeinbildend = fach.Gewichtung;
		return request;
	}

}
