package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.asd.adt.Pair;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultMinusConverter;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultPlusConverter;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaFremdschluesselAktionen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleFremdschluessel;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;
import de.svws_nrw.db.schema.SchemaTabelleUniqueIndex;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle Stundentafel_Faecher.
 */
public class Tabelle_Stundentafel_Faecher extends SchemaTabelle {

	/** Die Definition der Tabellenspalte ID */
	public final SchemaTabelleSpalte col_ID = add("ID", SchemaDatentypen.BIGINT, true)
			.setNotNull()
			.setJavaComment("ID des Facheintrags für die Stundentafel");

	/** Die Definition der Tabellenspalte Stundentafel_ID */
	public final SchemaTabelleSpalte col_Stundentafel_ID = add("Stundentafel_ID", SchemaDatentypen.BIGINT, false)
			.setNotNull()
			.setJavaComment("ID der zugehörigen Stundentafel");

	/** Die Definition der Tabellenspalte Fach_ID */
	public final SchemaTabelleSpalte col_Fach_ID = add("Fach_ID", SchemaDatentypen.BIGINT, false)
			.setNotNull()
			.setJavaComment("FachID das in der Stundentafel ist");

	/** Die Definition der Tabellenspalte KursartAllg */
	public final SchemaTabelleSpalte col_KursartAllg = add("KursartAllg", SchemaDatentypen.VARCHAR, false).setDatenlaenge(10)
			.setJavaComment("Kursart des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte WochenStd */
	public final SchemaTabelleSpalte col_WochenStd = add("WochenStd", SchemaDatentypen.SMALLINT, false)
			.setJavaComment("Wochenstunde des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte Lehrer_ID */
	public final SchemaTabelleSpalte col_Lehrer_ID = add("Lehrer_ID", SchemaDatentypen.BIGINT, false)
			.setJavaComment("Lehrer-ID des unterrichtenden Lehrers für das Fach der Stundentafel");

	/** Die Definition der Tabellenspalte EpochenUnterricht */
	public final SchemaTabelleSpalte col_EpochenUnterricht = add("EpochenUnterricht", SchemaDatentypen.VARCHAR, false).setDatenlaenge(1)
			.setDefault("-")
			.setConverter(BooleanPlusMinusDefaultMinusConverter.class)
			.setJavaComment("Merkmal Epochenunterricht des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte Sortierung */
	public final SchemaTabelleSpalte col_Sortierung = add("Sortierung", SchemaDatentypen.INT, false)
			.setDefault("32000")
			.setJavaComment("Sortierung des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte Sichtbar */
	public final SchemaTabelleSpalte col_Sichtbar = add("Sichtbar", SchemaDatentypen.VARCHAR, false).setDatenlaenge(1)
			.setDefault("+")
			.setConverter(BooleanPlusMinusDefaultPlusConverter.class)
			.setJavaComment("Sichtbarkeit des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte Gewichtung */
	public final SchemaTabelleSpalte col_Gewichtung = add("Gewichtung", SchemaDatentypen.INT, false)
			.setDefault("1")
			.setJavaComment("??? entweder BB auch oder weg ??? Gewichtung allgemeinbidend BK  des Faches in der Stundentafel");

	/** Die Definition der Tabellenspalte SchulnrEigner */
	public final SchemaTabelleSpalte col_SchulnrEigner = add("SchulnrEigner", SchemaDatentypen.INT, false)
			.setVeraltet(SchemaRevisionen.REV_1)
			.setJavaComment("DEPRECATED: Die Schulnummer zu welcher der Datensatz gehört – wird benötigt, wenn mehrere Schulen in einem Schema der Datenbank"
					+ " gespeichert werden");

	/** Die Definition der Tabellenspalte LehrerKrz */
	public final SchemaTabelleSpalte col_LehrerKrz = add("LehrerKrz", SchemaDatentypen.VARCHAR, false).setDatenlaenge(10)
			.setVeraltet(SchemaRevisionen.REV_1)
			.setJavaComment("DEPRECATED: LehrerKRZ des Faches in der Stundetafel");


	/** Die Definition des Fremdschlüssels StundentafelFaecher_Faecher_FK */
	public final SchemaTabelleFremdschluessel fk_StundentafelFaecher_Faecher_FK = addForeignKey(
			"StundentafelFaecher_Faecher_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.CASCADE,
			new Pair<>(col_Fach_ID, Schema.tab_EigeneSchule_Faecher.col_ID)
	);

	/** Die Definition des Fremdschlüssels StundentafelFaecher_Stdtafel_FK */
	public final SchemaTabelleFremdschluessel fk_StundentafelFaecher_Stdtafel_FK = addForeignKey(
			"StundentafelFaecher_Stdtafel_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.CASCADE,
			new Pair<>(col_Stundentafel_ID, Schema.tab_Stundentafel.col_ID)
	);


	/** Die Definition des Fremdschlüssels StundentafelFaecher_Lehrer_FK */
	public final SchemaTabelleFremdschluessel fk_StundentafelFaecher_Lehrer_FK = addForeignKey(
			"StundentafelFaecher_Lehrer_FK",
			/* OnUpdate: */ SchemaFremdschluesselAktionen.CASCADE,
			/* OnDelete: */ SchemaFremdschluesselAktionen.SET_NULL,
			new Pair<>(col_Lehrer_ID, Schema.tab_K_Lehrer.col_ID)
	).setRevision(SchemaRevisionen.REV_94);


	/** Die Definition des Unique-Index Stundentafel_Faecher_UC1 */
	public final SchemaTabelleUniqueIndex unique_Stundentafel_Faecher_UC1 = addUniqueIndex("Stundentafel_Faecher_UC1",
			col_Fach_ID,
			col_Stundentafel_ID
	);


	/**
	 * Erstellt die Schema-Defintion für die Tabelle Stundentafel_Faecher.
	 */
	public Tabelle_Stundentafel_Faecher() {
		super("Stundentafel_Faecher", SchemaRevisionen.REV_0);
		setMigrate(true);
		setImportExport(true);
		setPKAutoIncrement();
		setJavaSubPackage("schild.schule");
		setJavaClassName("DTOStundentafelFaecher");
		setJavaComment("Fächereinträge zu den Stundentafeln");
	}

}
