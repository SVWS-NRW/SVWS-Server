package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle Schuldatei_Organisationseinheiten_Arten.
 */
public class Tabelle_Schuldatei_Organisationseinheiten_Arten extends SchemaTabelle {

	/** Die Definition der Tabellenspalte art */
	public final SchemaTabelleSpalte col_art = add("art", SchemaDatentypen.BIGINT, true)
			.setNotNull()
			.setJavaComment("Der Code der Art der Organisationseinheit in der Schuldatei (z.B. 1 für Schule, 2 für Schulträger, 3 für Schulaufsichtsbehörde)");

	/** Die Definition der Tabellenspalte bezeichnung */
	public final SchemaTabelleSpalte col_bezeichnung = add("bezeichnung", SchemaDatentypen.VARCHAR, false)
			.setNotNull()
			.setDatenlaenge(255)
			.setJavaComment("Die Bezeichnung der Art der Organisationseinheit");


	/**
	 * Erstellt die Schema-Defintion für die Tabelle Schuldatei_Organisationseinheiten_Arten.
	 */
	public Tabelle_Schuldatei_Organisationseinheiten_Arten() {
		super("Schuldatei_Organisationseinheiten_Arten", SchemaRevisionen.REV_90);
		setMigrate(false);
		setImportExport(true);
		setJavaSubPackage("schuldatei");
		setJavaClassName("DTOSchuldateiOrganisationseinheitArt");
		setJavaComment("Tabelle mit den Arten der Organisationseinheiten des von der Schule abgerufenen Standes der Schuldatei (Katalog OrganisationseinheitArt).");
	}

}
