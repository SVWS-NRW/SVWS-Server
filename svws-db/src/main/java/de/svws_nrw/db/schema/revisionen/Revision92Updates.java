package de.svws_nrw.db.schema.revisionen;

import java.util.List;

import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaRevisionUpdateSQL;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse enthält die SQL-Befehle für Revisions-Updates
 * auf Revision 92. In den Spalten mit einem ASD-Jahrgang wird für die Berufspraxisstufe
 * das Kürzel (BV, BT) durch den Schlüssel aus dem Schlüsselverzeichnis (85, 86) ersetzt.
 */
public final class Revision92Updates extends SchemaRevisionUpdateSQL {

	/** Die Kürzel der Berufspraxisstufe jeweils mit dem zugehörigen Schlüssel */
	private static final String[][] KUERZEL_SCHLUESSEL = { { "BV", "85" }, { "BT", "86" } };

	/**
	 * Erzeugt eine Instanz für die Revisions-Updates
	 * für Revision 92.
	 */
	public Revision92Updates() {
		super(SchemaRevisionen.REV_92);
		final List<SchemaTabelleSpalte> spalten = List.of(
				Schema.tab_EigeneSchule_Jahrgaenge.col_ASDJahrgang,
				Schema.tab_Kurse.col_ASDJahrgang,
				Schema.tab_Schueler.col_LSJahrgang,
				Schema.tab_Schueler.col_Entlassjahrgang,
				Schema.tab_SchuelerAbgaenge.col_LSBeginnJahrgang,
				Schema.tab_SchuelerAbgaenge.col_LSJahrgang,
				Schema.tab_SchuelerKAoADaten.col_Jahrgang,
				Schema.tab_SchuelerLeistungsdaten.col_AbschlussJahrgang,
				Schema.tab_SchuelerLernabschnittsdaten.col_ASDJahrgang,
				Schema.tab_SchuelerSprachenfolge.col_ASDJahrgangVon,
				Schema.tab_SchuelerSprachenfolge.col_ASDJahrgangBis,
				Schema.tab_SchuelerSprachpruefungen.col_ASDJahrgang,
				Schema.tab_Stundentafel.col_ASDJahrgang);
		for (final String[] e : KUERZEL_SCHLUESSEL) {
			for (final SchemaTabelleSpalte spalte : spalten) {
				final SchemaTabelle tabelle = spalte.tabelle();
				add("%s: Ersetze in der Spalte %s den ASD-Jahrgang '%s' durch den Schlüssel '%s'".formatted(tabelle.name(), spalte.name(), e[0],
						e[1]),
						"UPDATE %1$s SET %2$s = '%4$s' WHERE %2$s = '%3$s'".formatted(tabelle.name(), spalte.name(), e[0], e[1]),
						tabelle);
			}
			add("%s: Ersetze in der Spalte %s den ASD-Jahrgang '%s' durch den Schlüssel '%s'".formatted(Schema.tab_Klassen.name(),
					Schema.tab_Klassen.col_ASDKlasse.name(), e[0], e[1]),
					"UPDATE %1$s SET %2$s = CONCAT('%4$s', SUBSTRING(%2$s, 3)) WHERE %2$s LIKE '%3$s%%'".formatted(Schema.tab_Klassen.name(),
							Schema.tab_Klassen.col_ASDKlasse.name(), e[0], e[1]),
					Schema.tab_Klassen);
		}
	}

}
