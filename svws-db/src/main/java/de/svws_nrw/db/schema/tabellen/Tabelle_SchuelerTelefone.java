package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.asd.adt.Pair;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultMinusConverter;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaFremdschluesselAktionen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleFremdschluessel;
import de.svws_nrw.db.schema.SchemaTabelleIndex;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle SchuelerTelefone.
 */
public class Tabelle_SchuelerTelefone extends SchemaTabelle {

	/** Die Definition der Tabellenspalte ID */
	public final SchemaTabelleSpalte col_ID = add("ID", SchemaDatentypen.BIGINT, true)
			.setJavaName("id")
			.setNotNull()
			.setJavaComment("ID des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte Schueler_ID */
	public final SchemaTabelleSpalte col_Schueler_ID = add("Schueler_ID", SchemaDatentypen.BIGINT, false)
			.setJavaName("idSchueler")
			.setNotNull()
			.setJavaComment("SchülerID des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte TelefonArt_ID */
	public final SchemaTabelleSpalte col_TelefonArt_ID = add("TelefonArt_ID", SchemaDatentypen.BIGINT, false)
			.setJavaName("idTelefonArt")
			.setJavaComment("Art des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte Telefonnummer */
	public final SchemaTabelleSpalte col_Telefonnummer = add("Telefonnummer", SchemaDatentypen.VARCHAR, false).setDatenlaenge(20)
			.setJavaName("telefonnummer")
			.setJavaComment("Telefonnummer des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte Bemerkung */
	public final SchemaTabelleSpalte col_Bemerkung = add("Bemerkung", SchemaDatentypen.VARCHAR, false).setDatenlaenge(50)
			.setJavaName("bemerkung")
			.setJavaComment("Bemerkung des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte Sortierung */
	public final SchemaTabelleSpalte col_Sortierung = add("Sortierung", SchemaDatentypen.INT, false)
			.setJavaName("sortierung")
			.setDefault("32000")
			.setJavaComment("Sortierung des Telefonnummerneintrags");

	/** Die Definition der Tabellenspalte SchulnrEigner */
	public final SchemaTabelleSpalte col_SchulnrEigner = add("SchulnrEigner", SchemaDatentypen.INT, false)
			.setVeraltet(SchemaRevisionen.REV_1)
			.setJavaComment("Die Schulnummer zu welcher der Datensatz gehört – wird benötigt, wenn mehrere Schulen in einem Schema der Datenbank"
					+ " gespeichert werden");

	/** Die Definition der Tabellenspalte Gesperrt */
	public final SchemaTabelleSpalte col_Gesperrt = add("Gesperrt", SchemaDatentypen.VARCHAR, false).setDatenlaenge(1)
			.setJavaName("istGesperrt")
			.setDefault("-")
			.setConverter(BooleanPlusMinusDefaultMinusConverter.class)
			.setJavaComment("Sperrung des Telefonnummerneintrags");


	/** Die Definition des Fremdschlüssels SchuelerTelefone_Schueler_FK */
	public final SchemaTabelleFremdschluessel fk_SchuelerTelefone_Schueler_FK = addForeignKey(
			"SchuelerTelefone_Schueler_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.CASCADE,
			new Pair<>(col_Schueler_ID, Schema.tab_Schueler.col_ID)
	);

	/** Die Definition des Fremdschlüssels SchuelerTelefone_Telefonart_FK */
	public final SchemaTabelleFremdschluessel fk_SchuelerTelefone_Telefonart_FK = addForeignKey(
			"SchuelerTelefone_Telefonart_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.SET_NULL,
			new Pair<>(col_TelefonArt_ID, Schema.tab_K_TelefonArt.col_ID)
	).setRevision(SchemaRevisionen.REV_2);


	/** Die Definition des Non-Unique-Index SchuelerTelefone_IDX1 */
	public final SchemaTabelleIndex index_SchuelerTelefone_IDX1 = addIndex("SchuelerTelefone_IDX1",
			col_Schueler_ID
	);


	/**
	 * Erstellt die Schema-Defintion für die Tabelle SchuelerTelefone.
	 */
	public Tabelle_SchuelerTelefone() {
		super("SchuelerTelefone", SchemaRevisionen.REV_0);
		setMigrate(true);
		setImportExport(true);
		setPKAutoIncrement();
		setJavaSubPackage("schild.erzieher");
		setJavaClassName("DTOSchuelerTelefon");
		setJavaComment("Telefonnummern zum Schüler");
	}

}
