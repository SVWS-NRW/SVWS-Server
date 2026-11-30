package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle Schuldatei_State.
 */
public class Tabelle_Schuldatei_State extends SchemaTabelle {

	/** Die Definition der Tabellenspalte ID */
	public final SchemaTabelleSpalte col_ID = add("ID", SchemaDatentypen.BIGINT, true)
			.setNotNull()
			.setJavaComment("Die ID des Datensatzes. Es gibt höchstens einen Datensatz je Schema, die ID ist immer 1.");

	/** Die Definition der Tabellenspalte timestamp */
	public final SchemaTabelleSpalte col_timestamp = add("timestamp", SchemaDatentypen.DATETIME, false)
			.setDatenlaenge(3)
			.setNotNull()
			.setJavaComment("Der Zeitstempel (UTC) des Abrufs der Dateien beim Webservice.");

	/** Die Definition der Tabellenspalte hashSchuldatei */
	public final SchemaTabelleSpalte col_hashSchuldatei = add("hashSchuldatei", SchemaDatentypen.VARCHAR, false)
			.setNotNull()
			.setDatenlaenge(64)
			.setJavaComment("Der SHA-256-Hashwert (Hex-Schreibweise) des vom Webservice abgerufenen JSON-Textes der Schuldatei (die Organisationseinheiten stehen in der Tabelle Schuldatei_Organisationseinheiten)");

	/** Die Definition der Tabellenspalte hashSchuldateiKataloge */
	public final SchemaTabelleSpalte col_hashSchuldateiKataloge = add("hashSchuldateiKataloge", SchemaDatentypen.VARCHAR, false)
			.setNotNull()
			.setDatenlaenge(64)
			.setJavaComment("Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei");

	/** Die Definition der Tabellenspalte schuldateiKataloge */
	public final SchemaTabelleSpalte col_schuldateiKataloge = add("schuldateiKataloge", SchemaDatentypen.TEXT, false)
			.setNotNull()
			.setJavaComment("Der abgerufene JSON-Text der Kataloge der Schuldatei (Export katalog des Webservices)");


	/**
	 * Erstellt die Schema-Defintion für die Tabelle Schuldatei_State.
	 */
	public Tabelle_Schuldatei_State() {
		super("Schuldatei_State", SchemaRevisionen.REV_90);
		setMigrate(false);
		setImportExport(true);
		setJavaSubPackage("schuldatei");
		setJavaClassName("DTOSchuldateiState");
		setJavaComment("Tabelle mit dem von der Schule abgerufenen Stand der Schuldatei (Abrufzeitpunkt, Hashwerte und Kataloge). Sie ersetzt für die Schule die mit dem Server ausgelieferten Dateien.");
	}

}
