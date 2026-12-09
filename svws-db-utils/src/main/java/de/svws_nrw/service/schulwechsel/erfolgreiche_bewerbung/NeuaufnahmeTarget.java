package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

/**
 * Das Ziel einer Neuaufnahme: der Schuljahresabschnitt, in dem der Schüler angelegt wird, und der Jahrgang,
 * dem er zugeordnet wird.
 *
 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts, in dem der Schüler angelegt wird
 * @param schuljahr                das Schuljahr des Schuljahresabschnitts
 * @param idJahrgang               die ID des Jahrgangs der Schule, dem der Schüler zugeordnet wird,
 *                                 oder {@code null}, wenn kein Jahrgang ermittelt werden konnte
 */
public record NeuaufnahmeTarget(long idSchuljahresabschnitt, int schuljahr, Long idJahrgang) {
}
