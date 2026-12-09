package de.svws_nrw.mapping;

/**
 * Die Wohnanschrift eines Schülers, die aus einem XSchule-Dokument vom Typ schueler.wechsel.0001 übernommen wird.
 * Nicht vorhandene Angaben sind {@code null}. Die Textangaben sind normalisiert und nie leer, siehe
 * {@link XSchuleSchuelerData}.
 *
 * @param strasse      die Straße, kann {@code null} sein
 * @param hausnummer   die Hausnummer, kann {@code null} sein
 * @param postleitzahl die Postleitzahl, kann {@code null} sein
 * @param ortsname     der Ort, kann {@code null} sein
 */
public record XSchuleAnschriftData(String strasse, String hausnummer, String postleitzahl, String ortsname) {

}
