package de.svws_nrw.mapping;

/**
 * Die Schülerdaten, die aus einem XSchule-Dokument vom Typ schueler.wechsel.0001 übernommen werden.
 * Nicht vorhandene optionale Angaben (Rufname, Geburtsort, Anschrift) sind {@code null}.
 * <p>
 * Alle Textangaben sind normalisiert: Sie sind von führenden und abschließenden Leerzeichen befreit, liegen in der
 * Unicode-Normalform NFC vor und sind nie leer. Eine fehlende oder leere Angabe ist {@code null}, bei den Pflichtangaben
 * Nachname und Vornamen wird stattdessen eine {@link XSchuleMappingException} geworfen. Die Normalisierung geschieht
 * ausschließlich im {@link XSchuleMapper}, Verwender müssen sie nicht wiederholen.
 *
 * @param nachname     der Familienname
 * @param vorname      der erste Teil von {@code alleVornamen}
 * @param alleVornamen alle Vornamen, mit je einem Leerzeichen zwischen den Namensteilen
 * @param rufname      der Rufname aus dem Dokument, kann {@code null} sein
 * @param geschlecht   die Statistik-ID des Geschlechts
 * @param geburtsdatum das vollständige Geburtsdatum im Format YYYY-MM-DD
 * @param geburtsort   der Geburtsort, kann {@code null} sein
 * @param anschrift    die Wohnanschrift, {@code null} wenn das Dokument keine Anschrift mit Straße enthält
 */
public record XSchuleSchuelerData(String nachname, String vorname, String alleVornamen, String rufname, int geschlecht,
		String geburtsdatum, String geburtsort, XSchuleAnschriftData anschrift) {

}
