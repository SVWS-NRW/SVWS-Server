package de.svws_nrw.db.schema.revisionen;

import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaRevisionUpdateSQL;
import de.svws_nrw.db.schema.SchemaRevisionen;

/**
 * Diese Klasse enthält die SQL-Befehle für Revisions-Updates
 * auf Revision 94. Leere Schulgliederungen der Stundentafeln werden auf NULL gesetzt. Stundentafeln ohne gültige Jahrgangs-ID werden über ihren ASD-Jahrgang und
 * ihre Schulgliederung einem Jahrgang zugeordnet, sofern genau ein Jahrgang beides hat. Eine fehlende
 * Schulgliederung steht dabei wie beim Jahrgang für die Standard-Gliederung der Schulform der Schule,
 * hat die Schulform keine, so passt sie nur zu einer ebenfalls fehlenden Schulgliederung. Stundentafeln ohne
 * Schulgliederung werden ersatzweise allein über einen eindeutigen ASD-Jahrgang zugeordnet. Ansonsten
 * werden Jahrgangs-ID und ASD-Jahrgang auf NULL gesetzt, die Stundentafeln gelten damit als
 * allgemeine Stundentafeln ohne Jahrgang und behalten ihre Schulgliederung. Ungültige Fachklassen- und Lehrer-IDs werden auf NULL
 * gesetzt und ASD-Jahrgang und Schulgliederung der Stundentafeln eines Jahrgangs an diesen
 * angeglichen. Die Fremdschlüssel werden anschließend vom DBUpdater angelegt.
 */
public final class Revision94Updates extends SchemaRevisionUpdateSQL {

	/**
	 * Erzeugt eine Instanz für die Revisions-Updates
	 * für Revision 94.
	 */
	public Revision94Updates() {
		super(SchemaRevisionen.REV_94);

		// Eine leere Schulgliederung bedeutet wie NULL, dass die Stundentafel nicht auf eine Gliederung eingeschränkt ist. Sie wird vorab
		// auf NULL gesetzt, damit die folgenden Schritte und der Server sie einheitlich behandeln.
		add("Setze leere Schulgliederungen der Stundentafeln auf NULL",
				"""
				UPDATE Stundentafel
				SET SGL = NULL
				WHERE SGL = ''
				""",
				Schema.tab_Stundentafel);

		// Stundentafeln ohne gültige Jahrgangs-ID erhalten den Jahrgang, wenn genau ein Jahrgang ihren ASD-Jahrgang und ihre Schulgliederung
		// hat. Eine fehlende Schulgliederung steht bei Jahrgang und Stundentafel für die Standard-Gliederung '***' der Schulform, sofern
		// die Schulform der Schule eine hat (vgl. Schulgliederung.getDefault), ansonsten passt sie nur zu einer fehlenden Schulgliederung.
		// Die Schulgliederung wird immer verglichen, damit z. B. am Berufskolleg die Gliederung einer Stundentafel nicht verloren geht.
		add("Ordne Stundentafeln ohne gültigen Jahrgang über ASD-Jahrgang und Schulgliederung einem Jahrgang zu, sofern dieser eindeutig ist",
				"""
				UPDATE Stundentafel
				SET Jahrgang_ID = (
					SELECT MIN(j.ID) FROM EigeneSchule_Jahrgaenge j
					WHERE j.ASDJahrgang = Stundentafel.ASDJahrgang
						AND COALESCE(j.SGL, CASE WHEN (SELECT MIN(SchulformKrz) FROM EigeneSchule)
							IN ('GY','SK','GM','G','S','PS','V','FW','H','R','GE','SR','SG') THEN '***' END, '')
							= COALESCE(Stundentafel.SGL, CASE WHEN (SELECT MIN(SchulformKrz) FROM EigeneSchule)
							IN ('GY','SK','GM','G','S','PS','V','FW','H','R','GE','SR','SG') THEN '***' END, '')
				)
				WHERE (Jahrgang_ID IS NULL OR Jahrgang_ID NOT IN (SELECT ID FROM EigeneSchule_Jahrgaenge))
					AND ASDJahrgang IS NOT NULL
					AND (
						SELECT COUNT(*) FROM EigeneSchule_Jahrgaenge j
						WHERE j.ASDJahrgang = Stundentafel.ASDJahrgang
							AND COALESCE(j.SGL, CASE WHEN (SELECT MIN(SchulformKrz) FROM EigeneSchule)
								IN ('GY','SK','GM','G','S','PS','V','FW','H','R','GE','SR','SG') THEN '***' END, '')
								= COALESCE(Stundentafel.SGL, CASE WHEN (SELECT MIN(SchulformKrz) FROM EigeneSchule)
								IN ('GY','SK','GM','G','S','PS','V','FW','H','R','GE','SR','SG') THEN '***' END, '')
					) = 1
				""",
				Schema.tab_Stundentafel);

		// Stundentafeln ohne gültige Jahrgangs-ID und ohne Schulgliederung schränken die Gliederung nicht ein. Sie erhalten den Jahrgang,
		// wenn genau ein Jahrgang ihren ASD-Jahrgang hat, unabhängig von dessen Schulgliederung (z. B. GY9). Ihre Schulgliederung wird
		// danach wie bei allen Stundentafeln eines Jahrgangs an den Jahrgang angeglichen.
		add("Ordne Stundentafeln ohne gültigen Jahrgang und ohne Schulgliederung über den ASD-Jahrgang einem Jahrgang zu, sofern dieser eindeutig ist",
				"""
				UPDATE Stundentafel
				SET Jahrgang_ID = (SELECT MIN(j.ID) FROM EigeneSchule_Jahrgaenge j WHERE j.ASDJahrgang = Stundentafel.ASDJahrgang)
				WHERE (Jahrgang_ID IS NULL OR Jahrgang_ID NOT IN (SELECT ID FROM EigeneSchule_Jahrgaenge))
					AND ASDJahrgang IS NOT NULL
					AND SGL IS NULL
					AND (SELECT COUNT(*) FROM EigeneSchule_Jahrgaenge j WHERE j.ASDJahrgang = Stundentafel.ASDJahrgang) = 1
				""",
				Schema.tab_Stundentafel);

		// Alle übrigen Stundentafeln ohne gültigen Jahrgang werden zu allgemeinen Stundentafeln ohne Jahrgang und ASD-Jahrgang, ihre Schulgliederung bleibt erhalten
		add("Setze die Jahrgangs-ID und den ASD-Jahrgang der übrigen Stundentafeln ohne gültigen Jahrgang auf NULL",
				"""
				UPDATE Stundentafel SET Jahrgang_ID = NULL, ASDJahrgang = NULL
				WHERE Jahrgang_ID IS NULL OR Jahrgang_ID NOT IN (SELECT ID FROM EigeneSchule_Jahrgaenge)
				""",
				Schema.tab_Stundentafel);

		// Vorbereitung des Fremdschlüssels auf die Fachklassen
		add("Setze ungültige Fachklassen-IDs der Stundentafeln auf NULL",
				"""
				UPDATE Stundentafel SET Fachklasse_ID = NULL
				WHERE Fachklasse_ID IS NOT NULL AND Fachklasse_ID NOT IN (SELECT ID FROM EigeneSchule_Fachklassen)
				""",
				Schema.tab_Stundentafel);

		// Vorbereitung des Fremdschlüssels auf die Lehrkräfte
		add("Setze ungültige Lehrer-IDs der Fächer der Stundentafeln auf NULL",
				"""
				UPDATE Stundentafel_Faecher SET Lehrer_ID = NULL
				WHERE Lehrer_ID IS NOT NULL AND Lehrer_ID NOT IN (SELECT ID FROM K_Lehrer)
				""",
				Schema.tab_Stundentafel_Faecher);

		// ASD-Jahrgang und Schulgliederung einer Stundentafel eines Jahrgangs ergeben sich aus dem Jahrgang
		add("Gleiche den ASD-Jahrgang und die Schulgliederung der Stundentafeln eines Jahrgangs an diesen an",
				"""
				UPDATE Stundentafel
				SET ASDJahrgang = (SELECT j.ASDJahrgang FROM EigeneSchule_Jahrgaenge j WHERE j.ID = Stundentafel.Jahrgang_ID),
					SGL = (SELECT j.SGL FROM EigeneSchule_Jahrgaenge j WHERE j.ID = Stundentafel.Jahrgang_ID)
				WHERE Jahrgang_ID IS NOT NULL
				""",
				Schema.tab_Stundentafel);
	}

}
