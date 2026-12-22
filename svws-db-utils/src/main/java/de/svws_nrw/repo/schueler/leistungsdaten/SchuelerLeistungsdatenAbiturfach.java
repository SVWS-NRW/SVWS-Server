package de.svws_nrw.repo.schueler.leistungsdaten;

/**
 * Das Abiturfach von Leistungsdaten mit dem Jahrgang ihres Lernabschnitts.
 *
 * @param id           die ID der Leistungsdaten
 * @param abiturfach   das Abiturfach oder null
 * @param jahrgang     der Statistik-Jahrgang des Lernabschnitts oder null
 */
public record SchuelerLeistungsdatenAbiturfach(long id, String abiturfach, String jahrgang) { }
