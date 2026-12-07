package de.svws_nrw.service.schueler;

import java.util.Collection;

import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;

/**
 * Ein Service für die Prüfung, ob der Benutzer die Leistungsdaten von Schülern ändern darf. Geprüft wird über die Klasse des
 * aktuellen Lernabschnitts des Schülers. Hat ein Schüler keinen aktuellen Lernabschnitt, wird ohne Klasse geprüft. Besitzt der
 * Benutzer dann nur die funktionsbezogene Kompetenz, wird der Zugriff mit dem Status FORBIDDEN abgelehnt.
 */
public final class SchuelerKlassenKompetenzService {

	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service für die Prüfung der Kompetenz über die Klasse des Schülers.
	 *
	 * @param lernabschnittRepository    das Repository für die Lernabschnitte der Schüler
	 * @param benutzerKompetenzService   der Service für die Prüfung der Kompetenzen des Benutzers
	 */
	public SchuelerKlassenKompetenzService(final SchuelerLernabschnittRepository lernabschnittRepository,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.lernabschnittRepository = lernabschnittRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Prüft, ob der Benutzer die Leistungsdaten des Schülers ändern darf.
	 *
	 * @param idSchueler   die ID des Schülers
	 */
	public void validateKompetenzLeistungsdatenAendern(final long idSchueler) {
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(findIdKlasseAktuell(idSchueler));
	}

	/**
	 * Prüft, ob der Benutzer die Leistungsdaten aller übergebenen Schüler ändern darf. Die Klasse wird je Schüler nur einmal
	 * bestimmt.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 */
	public void validateKompetenzLeistungsdatenAendern(final Collection<Long> idsSchueler) {
		final var idsKlassen = idsSchueler.stream()
				.distinct()
				.map(this::findIdKlasseAktuell)
				.toArray(Long[]::new);
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen);
	}

	private Long findIdKlasseAktuell(final long idSchueler) {
		return lernabschnittRepository.findAktuellBySchuelerID(idSchueler)
				.map(lernabschnitt -> lernabschnitt.Klassen_ID)
				.orElse(null);
	}

}
