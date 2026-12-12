package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service entfernt einen Unterricht einer Lehrkraft komplett. Bei Klassenunterricht des Fachlehrers werden die Leistungsdaten
 * ohne Kurs in Fach und Kursart der Schüler der Klasse entfernt, in denen die Lehrkraft Fachlehrer ist. Bei Kursunterricht der
 * Kursleitung werden die Leistungsdaten aller Schüler des Kurses und danach der Kurs entfernt. Sind bei Schülern in diesen
 * Leistungsdaten bereits Daten erfasst (Note, Quartalsnote, Note des Berufsabschlusses, benotete Teilleistungen, fachbezogene
 * Bemerkungen, Mahnung oder Fehlstunden), so wird nichts entfernt. Alle Änderungen erfolgen in einer Transaktion.
 */
public final class LehrerUnterrichtDeleteService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final KurseRepository kurseRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param lehrerRepository                  das Repository für die Lehrer
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param kurseRepository                   das Repository für die Kurse
	 * @param benutzerKompetenzService          der Service für die Prüfung der Kompetenzen des Benutzers
	 */
	public LehrerUnterrichtDeleteService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository, final LehrerRepository lehrerRepository,
			final SchuelerLernabschnittRepository lernabschnittRepository, final SchuelerLeistungsdatenRepository leistungsdatenRepository,
			final KurseRepository kurseRepository, final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.lehrerRepository = lehrerRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.kurseRepository = kurseRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Entfernt den Unterricht oder prüft nur, welche Leistungsdaten entfernt würden und bei welchen Schülern bereits Daten erfasst sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 * @param checkOnly                true, wenn nur geprüft und nichts entfernt werden soll
	 *
	 * @return das Ergebnis mit den Leistungsdaten des Unterrichts und den Schülern mit erfassten Daten
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten, (NOT_FOUND) wenn der Schuljahresabschnitt, die Lehrkraft
	 *                                 oder der Kurs nicht existiert oder die Lehrkraft nicht Fachlehrer bzw. Kursleitung des Unterrichts
	 *                                 ist, (CONFLICT) wenn bei Schülern bereits Daten erfasst sind, (FORBIDDEN) bei fehlenden Kompetenzen
	 */
	public LehrerUnterrichtDeleteResponse delete(final long idSchuljahresabschnitt, final LehrerUnterrichtDeleteRequest daten, final boolean checkOnly) {
		validate(daten);
		return TransactionSupport.transactional(() -> {
			schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
							"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
			if (lehrerRepository.existsByIds(List.of(daten.idLehrer)).isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Lehrer mit der ID %d gefunden werden.".formatted(daten.idLehrer));
			}
			final DTOKurs kurs = (daten.idKurs == null) ? null : getKursOfKursleitung(daten, idSchuljahresabschnitt);
			final List<DTOSchuelerLeistungsdaten> leistungen = (kurs == null) ? getLeistungenKlassenunterricht(daten, idSchuljahresabschnitt)
					: leistungsdatenRepository.findListByKurs(kurs.ID);

			// Prüfe die Kompetenzen
			if ((kurs != null) && !benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)) {
				throw new ApiOperationException(Status.FORBIDDEN, "Der Benutzer hat keine Kompetenz zum Ändern der Kurse.");
			}
			final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = leistungen.isEmpty() ? Map.of()
					: lernabschnittRepository.findListByIds(leistungen.stream().map(ld -> ld.Abschnitt_ID).distinct().toList()).stream()
							.collect(Collectors.toMap(la -> la.ID, Function.identity()));
			if (!leistungen.isEmpty()) {
				final Set<Long> idsKlassen = new TreeSet<>();
				for (final DTOSchuelerLernabschnittsdaten la : lernabschnitte.values()) {
					if (la.Klassen_ID != null) {
						idsKlassen.add(la.Klassen_ID);
					}
				}
				benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen.toArray(new Long[0]));
			}

			// Bestimme das Ergebnis und entferne ggf. den Unterricht
			final LehrerUnterrichtDeleteResponse ergebnis = new LehrerUnterrichtDeleteResponse();
			leistungen.forEach(ld -> ergebnis.idsLeistungsdaten.add(ld.ID));
			ergebnis.idsSchuelerMitNoten.addAll(getSchuelerWithRecordedData(leistungen, lernabschnitte));
			ergebnis.istKursEntfernt = (kurs != null);
			if (checkOnly) {
				return ergebnis;
			}
			if (!ergebnis.idsSchuelerMitNoten.isEmpty()) {
				throw new ApiOperationException(Status.CONFLICT, "Der Unterricht kann nicht entfernt werden, da bei %d Schülern bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst sind."
						.formatted(ergebnis.idsSchuelerMitNoten.size()));
			}
			if (!leistungen.isEmpty()) {
				leistungsdatenRepository.delete(new ArrayList<>(leistungen));
			}
			if (kurs != null) {
				kurseRepository.delete(kurs);
			}
			return ergebnis;
		});
	}

	/**
	 * Prüft die Daten auf Vollständigkeit.
	 *
	 * @param daten   die Daten des Unterrichts
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten
	 */
	private static void validate(final LehrerUnterrichtDeleteRequest daten) {
		if (daten == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es wurden keine Daten des zu entfernenden Unterrichts übergeben.");
		}
		if ((daten.idKurs == null) && ((daten.idKlasse == null) || (daten.idFach < 0))) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für Klassenunterricht müssen eine Klasse und ein Fach angegeben werden.");
		}
	}

	/**
	 * Bestimmt den Kurs und prüft, ob er zum Schuljahresabschnitt gehört und die Lehrkraft seine Kursleitung ist.
	 *
	 * @param daten                    die Daten des Unterrichts
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return der Kurs
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn der Kurs nicht existiert oder die Lehrkraft nicht seine Kursleitung ist,
	 *                                 (BAD_REQUEST) wenn er zu einem anderen Abschnitt gehört
	 */
	private DTOKurs getKursOfKursleitung(final LehrerUnterrichtDeleteRequest daten, final long idSchuljahresabschnitt) {
		final DTOKurs kurs = kurseRepository.findById(daten.idKurs)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Kurs mit der ID %d gefunden werden.".formatted(daten.idKurs)));
		if (kurs.Schuljahresabschnitts_ID != idSchuljahresabschnitt) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Kurs mit der ID %d gehört nicht zum Schuljahresabschnitt.".formatted(daten.idKurs));
		}
		if ((kurs.Lehrer_ID == null) || (kurs.Lehrer_ID != daten.idLehrer)) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Lehrkraft ist nicht die Kursleitung des Kurses.");
		}
		return kurs;
	}

	/**
	 * Bestimmt die Leistungsdaten des Klassenunterrichts, in denen die Lehrkraft Fachlehrer ist.
	 *
	 * @param daten                    die Daten des Unterrichts
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Leistungsdaten
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn die Lehrkraft nicht Fachlehrer des Klassenunterrichts ist
	 */
	private List<DTOSchuelerLeistungsdaten> getLeistungenKlassenunterricht(final LehrerUnterrichtDeleteRequest daten, final long idSchuljahresabschnitt) {
		final List<DTOSchuelerLeistungsdaten> leistungen = LehrerUnterrichtKlassenunterricht.getLeistungsdaten(lernabschnittRepository,
				leistungsdatenRepository, idSchuljahresabschnitt, daten.idKlasse, daten.idFach, daten.kursart, daten.idLehrer, false);
		if (leistungen.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Lehrkraft ist nicht Fachlehrer des Klassenunterrichts.");
		}
		return leistungen;
	}

	/**
	 * Bestimmt die Schüler, bei denen in den Leistungsdaten bereits Daten erfasst sind: eine Note, eine Quartalsnote, eine Note des
	 * Berufsabschlusses, benotete Teilleistungen, fachbezogene Bemerkungen, eine Mahnung oder Fehlstunden. Teilleistungen ohne Note
	 * zählen nicht, sie werden beim Entfernen mit gelöscht. Fehlstunden mit 0 zählen wie fehlende Einträge nicht.
	 *
	 * @param leistungen       die Leistungsdaten
	 * @param lernabschnitte   die Lernabschnitte der Leistungsdaten, zugeordnet zu ihrer ID
	 *
	 * @return die IDs der Schüler, aufsteigend sortiert
	 */
	private Set<Long> getSchuelerWithRecordedData(final List<DTOSchuelerLeistungsdaten> leistungen, final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		final Set<Long> idsSchueler = new TreeSet<>();
		if (leistungen.isEmpty()) {
			return idsSchueler;
		}
		final Set<Long> idsMitTeilleistungsnoten =
				new HashSet<>(leistungsdatenRepository.findIdsWithTeilleistungsnoten(leistungen.stream().map(ld -> ld.ID).toList()));
		for (final DTOSchuelerLeistungsdaten ld : leistungen) {
			final DTOSchuelerLernabschnittsdaten la = lernabschnitte.get(ld.Abschnitt_ID);
			if ((la != null) && (hasValue(ld.NotenKrz) || hasValue(ld.NotenKrzQuartal) || hasValue(ld.NoteAbschlussBA) || idsMitTeilleistungsnoten.contains(ld.ID)
					|| hasValue(ld.Lernentw) || Boolean.TRUE.equals(ld.Warnung) || hasValue(ld.Warndatum) || hasValue(ld.FehlStd) || hasValue(ld.uFehlStd))) {
				idsSchueler.add(la.Schueler_ID);
			}
		}
		return idsSchueler;
	}

	private static boolean hasValue(final String text) {
		return (text != null) && !text.isBlank();
	}

	private static boolean hasValue(final Integer anzahl) {
		return (anzahl != null) && (anzahl != 0);
	}

}
