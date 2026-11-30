package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.asd.adt.Pair;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaFremdschluesselAktionen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleFremdschluessel;
import de.svws_nrw.db.schema.SchemaTabelleIndex;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle Schuldatei_Organisationseinheiten.
 */
public class Tabelle_Schuldatei_Organisationseinheiten extends SchemaTabelle {

	/** Die Definition der Tabellenspalte schulnummer */
	public final SchemaTabelleSpalte col_schulnummer = add("schulnummer", SchemaDatentypen.VARCHAR, true)
			.setNotNull()
			.setDatenlaenge(6)
			.setJavaComment("Die Schulnummer der Organisationseinheit in der Schuldatei");

	/** Die Definition der Tabellenspalte art */
	public final SchemaTabelleSpalte col_art = add("art", SchemaDatentypen.BIGINT, false)
			.setNotNull()
			.setJavaComment("Die Art der Organisationseinheit (z.B. 1 für Schule, 2 für Schulträger, 3 für Schulaufsichtsbehörde)");

	/** Die Definition der Tabellenspalte schulnummerSchulaufsicht */
	public final SchemaTabelleSpalte col_schulnummerSchulaufsicht = add("schulnummerSchulaufsicht", SchemaDatentypen.VARCHAR, false)
			.setDatenlaenge(6)
			.setJavaComment("Die Schulnummer der Organisationseinheit der zuständigen Schulaufsichtsbehörde (untere Schulaufsicht), oder null");

	/** Die Definition der Tabellenspalte schulnummerObereSchulaufsicht */
	public final SchemaTabelleSpalte col_schulnummerObereSchulaufsicht = add("schulnummerObereSchulaufsicht", SchemaDatentypen.VARCHAR, false)
			.setDatenlaenge(6)
			.setJavaComment("Die Schulnummer der Organisationseinheit der oberen Schulaufsichtsbehörde, oder null");

	/** Die Definition der Tabellenspalte schulnummerTraeger */
	public final SchemaTabelleSpalte col_schulnummerTraeger = add("schulnummerTraeger", SchemaDatentypen.VARCHAR, false)
			.setDatenlaenge(6)
			.setJavaComment("Die Schulnummer der Organisationseinheit des Trägers der Schule, oder null");

	/** Die Definition der Tabellenspalte json */
	public final SchemaTabelleSpalte col_json = add("json", SchemaDatentypen.TEXT, false)
			.setNotNull()
			.setJavaComment("Der JSON-Text der Organisationseinheit (ein Eintrag der Liste organisationseinheit im Export konten des Webservices)");


	/** Die Definition des Fremdschlüssels Schuldatei_Organisationseinheiten_Art_FK */
	public final SchemaTabelleFremdschluessel fk_Schuldatei_Organisationseinheiten_Art_FK = addForeignKey(
			"Schuldatei_Organisationseinheiten_Art_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.RESTRICT,
			new Pair<>(col_art, Schema.tab_Schuldatei_Organisationseinheiten_Arten.col_art)
	);

	/** Die Definition des Non-Unique-Index Schuldatei_Organisationseinheiten_IDX_Schulaufsicht */
	public final SchemaTabelleIndex index_Schuldatei_Organisationseinheiten_IDX_Schulaufsicht = addIndex("Schuldatei_Organisationseinheiten_IDX_Schulaufsicht",
			col_schulnummerSchulaufsicht);

	/** Die Definition des Non-Unique-Index Schuldatei_Organisationseinheiten_IDX_Traeger */
	public final SchemaTabelleIndex index_Schuldatei_Organisationseinheiten_IDX_Traeger = addIndex("Schuldatei_Organisationseinheiten_IDX_Traeger",
			col_schulnummerTraeger);


	/**
	 * Erstellt die Schema-Defintion für die Tabelle Schuldatei_Organisationseinheiten.
	 */
	public Tabelle_Schuldatei_Organisationseinheiten() {
		super("Schuldatei_Organisationseinheiten", SchemaRevisionen.REV_90);
		setMigrate(false);
		setImportExport(true);
		setJavaSubPackage("schuldatei");
		setJavaClassName("DTOSchuldateiOrganisationseinheit");
		setJavaComment("Tabelle mit den Organisationseinheiten des von der Schule abgerufenen Stands der Schuldatei. Jede Organisationseinheit ist als eigener JSON-Text abgelegt, "
				+ "damit Abfragen zu einer Schulnummer ohne das Lesen der gesamten Schuldatei möglich sind. Die Art und die Verweise auf Schulaufsicht und Träger stehen zusätzlich in eigenen Spalten.");
	}

}
