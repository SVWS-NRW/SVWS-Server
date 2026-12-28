package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenKursartResolver;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service ändert die Kursart eines Klassenunterrichts, d.h. der Leistungsdaten ohne Kurs mit gleichem Fach, gleicher Kursart und
 * gleichem Fachlehrer der Schüler einer Klasse (Lernabschnitte mit der Wechselnummer 0). Bereits erfasste Noten bleiben erhalten. Schüler,
 * die das Fach in anderen Leistungsdaten bereits mit der neuen Kursart belegt haben, werden nach den Regeln für das Anlegen von Unterricht
 * übersprungen und behalten die bisherige Kursart. In der gymnasialen Oberstufe hängt das Abiturfach an der Kursart, dort kann sie hier
 * nicht geändert werden. Alle Änderungen erfolgen in einer Transaktion.
 */
public final class LehrerUnterrichtKursartService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final EigeneSchuleRepository eigeneSchuleRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param eigeneSchuleRepository            das Repository für die eigene Schule
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param benutzerKompetenzService          der Service für die Prüfung der Kompetenzen des Benutzers
	 */
	public LehrerUnterrichtKursartService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final EigeneSchuleRepository eigeneSchuleRepository, final SchuelerLernabschnittRepository lernabschnittRepository,
			final SchuelerLeistungsdatenRepository leistungsdatenRepository, final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.eigeneSchuleRepository = eigeneSchuleRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Ändert die Kursart des Klassenunterrichts oder prüft nur, bei welchen Schülern sie geändert würde.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Ändern der Kursart
	 * @param checkOnly                true, wenn nur geprüft und nichts geändert werden soll
	 *
	 * @return das Ergebnis mit den geänderten und den übersprungenen Schülern
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten, einer nicht zulässigen Kursart oder einem Unterricht in der
	 *                                 gymnasialen Oberstufe, (NOT_FOUND) wenn der Schuljahresabschnitt oder der Unterricht nicht existiert,
	 *                                 (FORBIDDEN) bei fehlenden Kompetenzen
	 */
	public LehrerUnterrichtKursartResponse patch(final long idSchuljahresabschnitt, final LehrerUnterrichtKursartRequest daten, final boolean checkOnly) {
		validate(daten);
		return TransactionSupport.transactional(() -> {
			final DTOSchuljahresabschnitte abschnitt = schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND,
							"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
			final ZulaessigeKursart kursart = getKursart(daten.kursartNeu, abschnitt.Jahr);

			// Bestimme alle Leistungsdaten der Schüler der Klasse, da auch der übrige Unterricht im Fach zu prüfen ist
			final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = new HashMap<>();
			for (final DTOSchuelerLernabschnittsdaten la : LehrerUnterrichtKlassenunterricht.getLernabschnitte(lernabschnittRepository, idSchuljahresabschnitt,
					daten.idKlasse)) {
				lernabschnitte.put(la.ID, la);
			}
			final List<DTOSchuelerLeistungsdaten> alle = lernabschnitte.isEmpty() ? List.of()
					: leistungsdatenRepository.findListByLernabschnitt(lernabschnitte.keySet());
			final List<DTOSchuelerLeistungsdaten> leistungen = alle.stream()
					.filter(ld -> LehrerUnterrichtKlassenunterricht.isKlassenunterricht(ld, daten.idFach, daten.kursart)
							&& LehrerUnterrichtKlassenunterricht.isAssigned(ld, daten.idLehrer, false))
					.toList();
			if (leistungen.isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Der Klassenunterricht konnte nicht gefunden werden.");
			}
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(daten.idKlasse);
			if (leistungen.stream().anyMatch(ld -> LehrerUnterrichtCreateService.istGymOb(lernabschnitte.get(ld.Abschnitt_ID)))) {
				throw new ApiOperationException(Status.BAD_REQUEST, "In der gymnasialen Oberstufe kann die Kursart hier nicht geändert werden, da das Abiturfach von ihr abhängt.");
			}

			// Ändere die Kursart, sofern das Fach nicht bereits mit der neuen Kursart belegt ist
			final LehrerUnterrichtKursartResponse ergebnis = new LehrerUnterrichtKursartResponse();
			final List<DTOSchuelerLeistungsdaten> geaendert = new ArrayList<>();
			for (final DTOSchuelerLeistungsdaten ld : leistungen) {
				final DTOSchuelerLernabschnittsdaten la = lernabschnitte.get(ld.Abschnitt_ID);
				if (alle.stream().anyMatch(andere -> (andere.ID != ld.ID) && (andere.Abschnitt_ID == la.ID) && (andere.Fach_ID == daten.idFach)
						&& LehrerUnterrichtCreateService.istBelegt(andere, la, daten.kursartNeu, abschnitt.Jahr))) {
					ergebnis.idsSchuelerFachBelegt.add(la.Schueler_ID);
				} else {
					ergebnis.idsSchuelerGeaendert.add(la.Schueler_ID);
					geaendert.add(ld);
				}
			}
			if (!checkOnly && !geaendert.isEmpty()) {
				geaendert.forEach(ld -> SchuelerLeistungsdatenKursartResolver.assignKursart(ld, kursart, abschnitt.Jahr));
				leistungsdatenRepository.update(geaendert);
			}
			return ergebnis;
		});
	}

	/**
	 * Prüft die Daten auf Vollständigkeit.
	 *
	 * @param daten   die Daten zum Ändern der Kursart
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) bei ungültigen Daten
	 */
	private static void validate(final LehrerUnterrichtKursartRequest daten) {
		if (daten == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es wurden keine Daten zum Ändern der Kursart übergeben.");
		}
		if ((daten.idKlasse < 0) || (daten.idFach < 0)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für Klassenunterricht müssen eine Klasse und ein Fach angegeben werden.");
		}
		if ((daten.kursartNeu == null) || daten.kursartNeu.isBlank()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es wurde keine neue Kursart angegeben.");
		}
		if (Objects.equals(daten.kursartNeu, daten.kursart)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die neue Kursart muss sich von der bisherigen Kursart unterscheiden.");
		}
	}

	/**
	 * Bestimmt die Kursart und prüft, ob sie im Schuljahr gültig und an der Schulform der Schule zulässig ist.
	 *
	 * @param kuerzel     das Kürzel der Kursart
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Kursart
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Kursart nicht zulässig ist
	 */
	private ZulaessigeKursart getKursart(final String kuerzel, final int schuljahr) {
		final ZulaessigeKursart kursart = ZulaessigeKursart.data().getWertByKuerzel(kuerzel);
		final Schulform schulform = eigeneSchuleRepository.getSchulform();
		if ((kursart == null) || (kursart.daten(schuljahr) == null) || (schulform == null) || !kursart.hatSchulform(schuljahr, schulform)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Kursart %s ist im Schuljahr %d/%02d an der Schulform %s nicht zulässig."
					.formatted(kuerzel, schuljahr, (schuljahr + 1) % 100, (schulform == null) ? "-" : schulform.name()));
		}
		return kursart;
	}

}
