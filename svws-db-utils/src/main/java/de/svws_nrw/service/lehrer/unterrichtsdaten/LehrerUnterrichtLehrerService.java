package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursLehrer;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.kurse.KurslehrerRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service trägt eine Lehrkraft aus einem Unterricht aus oder ersetzt sie durch eine andere Lehrkraft. Die Leistungsdaten und
 * der Kurs bleiben dabei bestehen. Bei Klassenunterricht werden die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse
 * (Lernabschnitte mit der Wechselnummer 0) geändert, in denen die Lehrkraft Fachlehrer bzw. Zusatzkraft ist. Bei Kursunterricht wird die
 * Kursleitung bzw. die weitere Lehrkraft im Kurs ersetzt und in den Leistungsdaten des Kurses der Fachlehrer bzw. die Zusatzkraft, wo
 * sie die bisherige Lehrkraft ist. Ohne Kursleitung sind ihre Wochenstunden im Kurs 0, beim Nachtragen werden sie aus dem Kurs übernommen,
 * sofern noch keine eingetragen sind. Wird eine Zusatzkraft ausgetragen, so werden auch ihre Wochenstunden in den Leistungsdaten auf 0
 * gesetzt. Alle Änderungen erfolgen in einer Transaktion.
 */
public final class LehrerUnterrichtLehrerService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final KurseRepository kurseRepository;
	private final KurslehrerRepository kurslehrerRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param lehrerRepository                  das Repository für die Lehrer
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param kurseRepository                   das Repository für die Kurse
	 * @param kurslehrerRepository              das Repository für die weiteren Lehrkräfte der Kurse
	 * @param benutzerKompetenzService          der Service für die Prüfung der Kompetenzen des Benutzers
	 */
	public LehrerUnterrichtLehrerService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository, final LehrerRepository lehrerRepository,
			final SchuelerLernabschnittRepository lernabschnittRepository, final SchuelerLeistungsdatenRepository leistungsdatenRepository,
			final KurseRepository kurseRepository, final KurslehrerRepository kurslehrerRepository, final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.lehrerRepository = lehrerRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.kurseRepository = kurseRepository;
		this.kurslehrerRepository = kurslehrerRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Trägt die Lehrkraft aus dem Unterricht aus oder ersetzt sie durch die neue Lehrkraft. Ist keine bisherige Lehrkraft angegeben,
	 * so wird die neue Lehrkraft dort als Fachlehrer bzw. Kursleitung nachgetragen, wo noch keine eingetragen ist.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Austragen bzw. Ersetzen
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten, (NOT_FOUND) wenn der Schuljahresabschnitt, eine Lehrkraft oder
	 *                                 der Kurs nicht existiert oder die Lehrkraft nicht in dem Unterricht eingetragen ist, (CONFLICT) wenn
	 *                                 die neue Lehrkraft bereits in dem Unterricht eingetragen ist, (FORBIDDEN) bei fehlenden Kompetenzen
	 */
	public void patch(final long idSchuljahresabschnitt, final LehrerUnterrichtLehrerRequest daten) {
		validate(daten);
		TransactionSupport.transactional(() -> {
			schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
							"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
			checkLehrer(daten);
			if (daten.idKurs == null) {
				patchKlassenunterricht(idSchuljahresabschnitt, daten);
			} else {
				patchKursunterricht(idSchuljahresabschnitt, daten);
			}
		});
	}

	/**
	 * Prüft die Daten auf Vollständigkeit.
	 *
	 * @param daten   die Daten zum Austragen bzw. Ersetzen
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten
	 */
	private static void validate(final LehrerUnterrichtLehrerRequest daten) {
		if (daten == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es wurden keine Daten zum Austragen bzw. Ersetzen der Lehrkraft übergeben.");
		}
		if (Objects.equals(daten.idLehrerNeu, daten.idLehrer)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die neue Lehrkraft muss sich von der bisherigen Lehrkraft unterscheiden.");
		}
		if ((daten.idLehrer == null) && daten.istZusatzkraft) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Eine Lehrkraft kann nur als Fachlehrer bzw. Kursleitung nachgetragen werden.");
		}
		if ((daten.idKurs == null) && ((daten.idKlasse == null) || (daten.idFach < 0))) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für Klassenunterricht müssen eine Klasse und ein Fach angegeben werden.");
		}
	}

	/**
	 * Prüft, ob die bisherige und ggf. die neue Lehrkraft existieren.
	 *
	 * @param daten   die Daten zum Austragen bzw. Ersetzen
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn eine der Lehrkräfte nicht existiert
	 */
	private void checkLehrer(final LehrerUnterrichtLehrerRequest daten) {
		final List<Long> ids = Stream.of(daten.idLehrer, daten.idLehrerNeu).filter(Objects::nonNull).toList();
		final Set<Long> vorhanden = lehrerRepository.existsByIds(ids);
		for (final long id : ids) {
			if (!vorhanden.contains(id)) {
				throw new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Lehrer mit der ID %d gefunden werden.".formatted(id));
			}
		}
	}

	/**
	 * Trägt die Lehrkraft aus dem Klassenunterricht aus bzw. ersetzt sie.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Austragen bzw. Ersetzen
	 */
	private void patchKlassenunterricht(final long idSchuljahresabschnitt, final LehrerUnterrichtLehrerRequest daten) {
		final List<DTOSchuelerLeistungsdaten> leistungen = LehrerUnterrichtKlassenunterricht.getLeistungsdaten(lernabschnittRepository, leistungsdatenRepository,
				idSchuljahresabschnitt, daten.idKlasse, daten.idFach, daten.kursart, daten.idLehrer, daten.istZusatzkraft);
		if (leistungen.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Lehrkraft ist in dem Klassenunterricht nicht eingetragen.");
		}
		checkKonflikt(leistungen, daten);
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(daten.idKlasse);
		patchLeistungsdaten(leistungen, daten);
	}

	/**
	 * Passt die Wochenstunden der Kursleitung an, bevor diese geändert wird. Wird die Kursleitung ersetzt, so bleiben sie erhalten.
	 *
	 * @param kurs          der Kurs mit der bisherigen Kursleitung
	 * @param idLehrerNeu   die ID der neuen Kursleitung oder null zum Austragen
	 */
	private static void updateWochenstundenKursleitung(final DTOKurs kurs, final Long idLehrerNeu) {
		if (idLehrerNeu == null) {
			kurs.WochenstdKL = 0.0;
		} else if ((kurs.Lehrer_ID == null) && (kurs.WochenStd != null) && ((kurs.WochenstdKL == null) || (kurs.WochenstdKL == 0))) {
			kurs.WochenstdKL = kurs.WochenStd.doubleValue();
		}
	}

	/**
	 * Trägt die Lehrkraft aus dem Kursunterricht aus bzw. ersetzt sie: als Kursleitung bzw. weitere Lehrkraft im Kurs und in den
	 * Leistungsdaten des Kurses. Ist sie nur in den Leistungsdaten eingetragen, so wird der Kurs nicht geändert.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Austragen bzw. Ersetzen
	 */
	private void patchKursunterricht(final long idSchuljahresabschnitt, final LehrerUnterrichtLehrerRequest daten) {
		final DTOKurs kurs = kurseRepository.findById(daten.idKurs)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Es konnte kein Kurs mit der ID %d gefunden werden.".formatted(daten.idKurs)));
		if (kurs.Schuljahresabschnitts_ID != idSchuljahresabschnitt) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Kurs mit der ID %d gehört nicht zum Schuljahresabschnitt.".formatted(daten.idKurs));
		}
		final List<DTOKursLehrer> weitereLehrkraefte = kurslehrerRepository.getListByIdKurs(kurs.ID);
		final boolean istKursleitung = !daten.istZusatzkraft && Objects.equals(kurs.Lehrer_ID, daten.idLehrer);
		final DTOKursLehrer weitereLehrkraft = !daten.istZusatzkraft ? null
				: weitereLehrkraefte.stream().filter(kl -> kl.Lehrer_ID == daten.idLehrer).findFirst().orElse(null);
		final List<DTOSchuelerLeistungsdaten> leistungen = leistungsdatenRepository.findListByKurs(kurs.ID).stream()
				.filter(ld -> LehrerUnterrichtKlassenunterricht.isAssigned(ld, daten.idLehrer, daten.istZusatzkraft))
				.toList();
		if (!istKursleitung && (weitereLehrkraft == null) && leistungen.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Lehrkraft ist in dem Kursunterricht nicht eingetragen.");
		}

		// Prüfe, ob die neue Lehrkraft bereits im Kurs eingetragen ist
		final boolean changesKurs = istKursleitung || (weitereLehrkraft != null);
		if (changesKurs && (daten.idLehrerNeu != null) && (Objects.equals(kurs.Lehrer_ID, daten.idLehrerNeu)
				|| weitereLehrkraefte.stream().anyMatch(kl -> kl.Lehrer_ID == daten.idLehrerNeu))) {
			throw new ApiOperationException(Status.CONFLICT, "Die neue Lehrkraft ist bereits als Kursleitung oder weitere Lehrkraft im Kurs eingetragen.");
		}
		checkKonflikt(leistungen, daten);

		// Prüfe die Kompetenzen
		if (changesKurs && !benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)) {
			throw new ApiOperationException(Status.FORBIDDEN, "Der Benutzer hat keine Kompetenz zum Ändern der Kurse.");
		}
		if (!leistungen.isEmpty()) {
			final Set<Long> idsKlassen = new TreeSet<>();
			for (final DTOSchuelerLernabschnittsdaten la : lernabschnittRepository.findListByIds(leistungen.stream().map(ld -> ld.Abschnitt_ID).distinct().toList())) {
				if (la.Klassen_ID != null) {
					idsKlassen.add(la.Klassen_ID);
				}
			}
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen.toArray(new Long[0]));
		}

		// Ändere den Kurs und die Leistungsdaten
		if (istKursleitung) {
			updateWochenstundenKursleitung(kurs, daten.idLehrerNeu);
			kurs.Lehrer_ID = daten.idLehrerNeu;
			kurseRepository.update(kurs);
		}
		if (weitereLehrkraft != null) {
			kurslehrerRepository.delete(weitereLehrkraft);
			if (daten.idLehrerNeu != null) {
				final DTOKursLehrer neu = new DTOKursLehrer(kurs.ID, daten.idLehrerNeu);
				neu.Anteil = weitereLehrkraft.Anteil;
				kurslehrerRepository.create(neu);
			}
		}
		if (!leistungen.isEmpty()) {
			patchLeistungsdaten(leistungen, daten);
		}
	}

	/**
	 * Prüft, ob die neue Lehrkraft in den Leistungsdaten bereits in der jeweils anderen Rolle eingetragen ist: als Fachlehrer, wenn
	 * sie Zusatzkraft werden soll, bzw. als Zusatzkraft, wenn sie Fachlehrer werden soll.
	 *
	 * @param leistungen   die zu ändernden Leistungsdaten
	 * @param daten        die Daten zum Austragen bzw. Ersetzen
	 *
	 * @throws ApiOperationException   (CONFLICT) wenn die neue Lehrkraft bereits eingetragen ist
	 */
	private static void checkKonflikt(final List<DTOSchuelerLeistungsdaten> leistungen, final LehrerUnterrichtLehrerRequest daten) {
		if ((daten.idLehrerNeu != null) && leistungen.stream().anyMatch(ld -> LehrerUnterrichtKlassenunterricht.isAssigned(ld, daten.idLehrerNeu, !daten.istZusatzkraft))) {
			throw new ApiOperationException(Status.CONFLICT, "Die neue Lehrkraft ist in den Leistungsdaten bereits als %s eingetragen."
					.formatted(daten.istZusatzkraft ? "Fachlehrer" : "Zusatzkraft"));
		}
	}

	/**
	 * Ersetzt die Lehrkraft in den Leistungsdaten als Fachlehrer bzw. Zusatzkraft. Wird eine Zusatzkraft ausgetragen, so werden
	 * auch ihre Wochenstunden auf 0 gesetzt.
	 *
	 * @param leistungen   die Leistungsdaten, in denen die Lehrkraft eingetragen ist
	 * @param daten        die Daten zum Austragen bzw. Ersetzen
	 */
	private void patchLeistungsdaten(final List<DTOSchuelerLeistungsdaten> leistungen, final LehrerUnterrichtLehrerRequest daten) {
		for (final DTOSchuelerLeistungsdaten ld : leistungen) {
			if (!daten.istZusatzkraft) {
				ld.Fachlehrer_ID = daten.idLehrerNeu;
			} else {
				ld.Zusatzkraft_ID = daten.idLehrerNeu;
				if (daten.idLehrerNeu == null) {
					ld.WochenstdZusatzkraft = 0;
				}
			}
		}
		leistungsdatenRepository.update(new ArrayList<>(leistungen));
	}

}
