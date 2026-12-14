package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultMinusConverter;
import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle K_Kindergarten.
 */
public class Tabelle_K_Kindergarten extends SchemaTabelle {

	/** Die Definition der Tabellenspalte ID */
	public final SchemaTabelleSpalte col_ID = add("ID", SchemaDatentypen.BIGINT, true)
			.setJavaName("id")
			.setNotNull()
			.setJavaComment("ID des Kindergartens");

	/** Die Definition der Tabellenspalte Bezeichnung */
	public final SchemaTabelleSpalte col_Bezeichnung = add("Bezeichnung", SchemaDatentypen.VARCHAR, false).setDatenlaenge(100)
			.setJavaName("bezeichnung")
			.setJavaComment("Bezeichnung des Kindergartens");

	/** Die Definition der Tabellenspalte PLZ */
	public final SchemaTabelleSpalte col_PLZ = add("PLZ", SchemaDatentypen.VARCHAR, false).setDatenlaenge(10)
			.setJavaName("plz")
			.setJavaComment("PLZ  des Kindergartens");

	/** Die Definition der Tabellenspalte Ort */
	public final SchemaTabelleSpalte col_Ort = add("Ort", SchemaDatentypen.VARCHAR, false).setDatenlaenge(30)
			.setJavaName("ort")
			.setJavaComment("Ort des Kindergartens");

	/** Die Definition der Tabellenspalte Strasse */
	public final SchemaTabelleSpalte col_Strasse = add("Strasse", SchemaDatentypen.VARCHAR, false).setDatenlaenge(55)
			.setVeraltet(SchemaRevisionen.REV_1)
			.setJavaComment("Straße des Kindergartens");

	/** Die Definition der Tabellenspalte Strassenname */
	public final SchemaTabelleSpalte col_Strassenname = add("Strassenname", SchemaDatentypen.VARCHAR, false).setDatenlaenge(55)
			.setJavaName("strassenname")
			.setJavaComment("Strassenname des Kindergartens");

	/** Die Definition der Tabellenspalte HausNr */
	public final SchemaTabelleSpalte col_HausNr = add("HausNr", SchemaDatentypen.VARCHAR, false).setDatenlaenge(10)
			.setJavaName("hausNr")
			.setJavaComment("Hausnummer des Kindergarten");

	/** Die Definition der Tabellenspalte HausNrZusatz */
	public final SchemaTabelleSpalte col_HausNrZusatz = add("HausNrZusatz", SchemaDatentypen.VARCHAR, false).setDatenlaenge(30)
			.setJavaName("hausNrZusatz")
			.setJavaComment("Hausnumemrzusatz des Kindergartens");

	/** Die Definition der Tabellenspalte Tel */
	public final SchemaTabelleSpalte col_Tel = add("Tel", SchemaDatentypen.VARCHAR, false).setDatenlaenge(20)
			.setJavaName("tel")
			.setJavaComment("Telefonnummer des Kindergartens");

	/** Die Definition der Tabellenspalte Email */
	public final SchemaTabelleSpalte col_Email = add("Email", SchemaDatentypen.VARCHAR, false).setDatenlaenge(40)
			.setJavaName("email")
			.setJavaComment("E-Mail-Adresse des Kindergartens");

	/** Die Definition der Tabellenspalte Bemerkung */
	public final SchemaTabelleSpalte col_Bemerkung = add("Bemerkung", SchemaDatentypen.VARCHAR, false).setDatenlaenge(50)
			.setJavaName("bemerkung")
			.setJavaComment("Bemerkung zum Kindergarten");

	/** Die Definition der Tabellenspalte Sichtbar */
	public final SchemaTabelleSpalte col_Sichtbar = add("Sichtbar", SchemaDatentypen.VARCHAR, false).setDatenlaenge(1)
			.setJavaName("istSichtbar")
			.setDefault("-")
			.setConverter(BooleanPlusMinusDefaultMinusConverter.class)
			.setJavaComment("Sichbarkeit des Kindergartens");

	/** Die Definition der Tabellenspalte Sortierung */
	public final SchemaTabelleSpalte col_Sortierung = add("Sortierung", SchemaDatentypen.INT, false)
			.setJavaName("sortierung")
			.setJavaComment("Sortierung des Kindergartens");

	/** Die Definition der Tabellenspalte SchulnrEigner */
	public final SchemaTabelleSpalte col_SchulnrEigner = add("SchulnrEigner", SchemaDatentypen.INT, false)
			.setVeraltet(SchemaRevisionen.REV_1)
			.setJavaComment("Die Schulnummer zu welcher der Datensatz gehört – wird benötigt, wenn mehrere Schulen in einem Schema der Datenbank"
					+ " gespeichert werden");


	/**
	 * Erstellt die Schema-Defintion für die Tabelle K_Kindergarten.
	 */
	public Tabelle_K_Kindergarten() {
		super("K_Kindergarten", SchemaRevisionen.REV_0);
		setMigrate(true);
		setImportExport(true);
		setPKAutoIncrement();
		setJavaSubPackage("schild.grundschule");
		setJavaClassName("DTOKindergarten");
		setJavaComment("Liste aller Kindergärten für den Reiter Individualdaten II");
	}

}
