package de.svws_nrw.core.types.reporting.reportvorlagekonfiguration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.svws_nrw.core.data.reporting.ReportingEMailDaten;
import de.svws_nrw.core.data.reporting.ReportingParameter;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.reporting.ReportingAusgabeformat;
import de.svws_nrw.core.types.reporting.ReportingEMailEmpfaengerTyp;
import de.svws_nrw.core.types.reporting.ReportingFilterVerknuepfung;
import de.svws_nrw.core.types.reporting.ReportingReportvorlageParameterTyp;
import de.svws_nrw.core.types.reporting.ReportingUIKomponentenTyp;
import de.svws_nrw.core.utils.reporting.ReportingFilterDefinitionFactory;
import de.svws_nrw.core.utils.reporting.ReportingReportvorlageUtils;
import de.svws_nrw.core.utils.reporting.ReportingSortierungDefinitionFactory;
import jakarta.validation.constraints.NotNull;

// SONARQUBE WARNUNG: Es sollen Konstanten für wiederkehrende Strings definiert werden. Das ist hier bei betroffenen Elementen nicht zielführend.
@SuppressWarnings("java:S1192")
public final class ReportingReportvorlageKonfigurationSchueler {

	private ReportingReportvorlageKonfigurationSchueler() {
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVGostAbiturApoAnlage12A4".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGostAbiturApoAnlage12A4() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()), List.of(
				ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Unterschriftenoptionen", "", true, 1, Arrays.asList(
						ReportingReportvorlageUtils.erzeugeVorlageParameter("mitPersoenlichenUnterschriften",
								"mit persönlichen Unterschriften gemäß Datenbestand",
								ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("mitZweiterBeratungslehrerUnterschrift",
								"mit Unterschrift 2. Beratungslehrkraft statt Schulträger",
								ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textZAAVorsitzUnterschrift", "Unterschrift ZAA-Vorsitz",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textZAAVorsitzUnterschriftBezeichnung", "Bezeichnung ZAA-Vorsitz",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschrift", "Unterschrift Schulleitung",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschriftBezeichnung", "Bezeichnung Schulleitung",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchultraegerUnterschrift", "Unterschrift Schulträger",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchultraegerUnterschriftBezeichnung", "Bezeichnung Schulträger",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textBeratungslehrerUnterschrift", "Unterschrift Beratungslehrer",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textBeratungslehrerUnterschriftBezeichnung", "Bezeichnung Beratungslehrer",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1)
				))),
				new ReportingEMailDaten(),
				new ArrayList<>(), new ArrayList<>(), true, true, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVGostAbiturApoAnlage12A3".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGostAbiturApoAnlage12A3() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()), List.of(
				ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Unterschriftenoptionen", "", true, 1, Arrays.asList(
						ReportingReportvorlageUtils.erzeugeVorlageParameter("mitPersoenlichenUnterschriften",
								"mit persönlichen Unterschriften gemäß Datenbestand",
								ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("mitZweiterBeratungslehrerUnterschrift",
								"mit Unterschrift 2. Beratungslehrkraft statt Schulträger",
								ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textZAAVorsitzUnterschrift", "Unterschrift ZAA-Vorsitz",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textZAAVorsitzUnterschriftBezeichnung", "Bezeichnung ZAA-Vorsitz",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschrift", "Unterschrift Schulleitung",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschriftBezeichnung", "Bezeichnung Schulleitung",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchultraegerUnterschrift", "Unterschrift Schulträger",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchultraegerUnterschriftBezeichnung", "Bezeichnung Schulträger",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textBeratungslehrerUnterschrift", "Unterschrift Beratungslehrer",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
						ReportingReportvorlageUtils.erzeugeVorlageParameter("textBeratungslehrerUnterschriftBezeichnung", "Bezeichnung Beratungslehrer",
								ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1)
				))),
				new ReportingEMailDaten(),
				new ArrayList<>(), new ArrayList<>(), true, true);
	}

	/**
	 * Erstellt die Reportparameter für die Vorlage "SchuelerVGrundschulzeugnisKlasse4".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGrundschulzeugnisKlasse4() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(
				List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()),
				List.of(ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 3,
						Arrays.asList(
								ReportingReportvorlageUtils.erzeugeOptionsParameter("textausrichtung", "Textausrichtung", "blocksatz", Arrays.asList(
										ReportingReportvorlageUtils.erzeugeOption("links", "Texte linksbündig"),
										ReportingReportvorlageUtils.erzeugeOption("blocksatz", "Texte im Blocksatz")), true, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchullogo", "mit Schullogo",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchultraegerlogo", "mit Schulträgerlogo",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitBildZeugniskopf", "mit Bild-Zeugniskopf",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTextZeugniskopf", "mit Text-Zeugniskopf",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitPersoenlichenUnterschriften", "mit persönlichen Unterschriften gemäß Datenbestand",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitZweiterKlassenlehrerUnterschrift", "mit Unterschrift 2. Klassenlehrer",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								// Je Person eine Spalte: oben die Unterschriften, darunter die Bezeichnungen. Das hält den Dialog kurz.
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschrift", "Unterschrift Schulleitung",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer1Unterschrift", "Unterschrift 1. Klassenlehrer",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer2Unterschrift", "Unterschrift 2. Klassenlehrer",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschriftBezeichnung", "Bezeichnung Schulleitung",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer1UnterschriftBezeichnung", "Bezeichnung 1. Klassenlehrer",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer2UnterschriftBezeichnung", "Bezeichnung 2. Klassenlehrer",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1)
								)),
						ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Termine",
								"Die ausgewählten Termine werden auf dem Zeugnis genannt, sofern sie eingetragen sind.", true, 2,
								Arrays.asList(
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTerminElternsprechtag", "mit Elternsprechtag",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("terminElternsprechtag", "Elternsprechtag",
												ReportingReportvorlageParameterTyp.DATUM, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTerminWiederbeginnUnterricht", "mit Wiederbeginn des Unterrichts",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("terminWiederbeginnUnterricht", "Wiederbeginn des Unterrichts",
												ReportingReportvorlageParameterTyp.DATUM_UHRZEIT, "", true, ReportingUIKomponentenTyp.INPUT, 1)
								))),
				new ReportingEMailDaten(),
				new ArrayList<>(),
				List.of(ReportingReportvorlageUtils.erzeugeLeistungsdatenZeugnisfilterGruppe(), ReportingReportvorlageUtils.erzeugeSchuelerStatusfilterGruppe()),
				true, true, true);
	}

	/**
	 * Erstellt die Reportparameter für die Vorlage "SchuelerVGrundschulzeugnisKlasse1Bis3".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGrundschulzeugnisKlasse1Bis3() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(
				List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()),
				List.of(ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
								"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 3,
								Arrays.asList(
										ReportingReportvorlageUtils.erzeugeOptionsParameter("noten", "Noten", "keine", Arrays.asList(
												ReportingReportvorlageUtils.erzeugeOption("keine", "keine Noten"),
												ReportingReportvorlageUtils.erzeugeOption("beimFach", "Noten beim Fach"),
												ReportingReportvorlageUtils.erzeugeOption("alsBlock", "Noten als Block")), true, 3),
										ReportingReportvorlageUtils.erzeugeOptionsParameter("fachbemerkungen", "Fachbemerkungen", "mitUmbruch", Arrays.asList(
												ReportingReportvorlageUtils.erzeugeOption("keine", "keine Fachbemerkungen"),
												ReportingReportvorlageUtils.erzeugeOption("mitUmbruch", "Fachbemerkungen mit Textumbruch"),
												ReportingReportvorlageUtils.erzeugeOption("ohneUmbruch", "Fachbemerkungen ohne Textumbruch")), true, 3),
										ReportingReportvorlageUtils.erzeugeOptionsParameter("ankreuzkompetenzen", "Ankreuzkompetenzen", "keine", Arrays.asList(
												ReportingReportvorlageUtils.erzeugeOption("keine", "keine Ankreuzkompetenzen"),
												ReportingReportvorlageUtils.erzeugeOption("mitUmbruch", "Ankreuzkompetenzen mit Umbruch"),
												ReportingReportvorlageUtils.erzeugeOption("ohneUmbruch", "Ankreuzkompetenzen ohne Umbruch")), true, 3),
										ReportingReportvorlageUtils.erzeugeOptionsParameter("textausrichtung", "Textausrichtung", "blocksatz", Arrays.asList(
												ReportingReportvorlageUtils.erzeugeOption("links", "Texte linksbündig"),
												ReportingReportvorlageUtils.erzeugeOption("blocksatz", "Texte im Blocksatz")), true, 3),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchullogo", "mit Schullogo",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchultraegerlogo", "mit Schulträgerlogo",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitBildZeugniskopf", "mit Bild-Zeugniskopf",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTextZeugniskopf", "mit Text-Zeugniskopf",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitPersoenlichenUnterschriften", "mit persönlichen Unterschriften gemäß Datenbestand",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitZweiterKlassenlehrerUnterschrift", "mit Unterschrift 2. Klassenlehrer",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
										// Je Person eine Spalte: oben die Unterschriften, darunter die Bezeichnungen. Das hält den Dialog kurz.
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschrift", "Unterschrift Schulleitung",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer1Unterschrift", "Unterschrift 1. Klassenlehrer",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer2Unterschrift", "Unterschrift 2. Klassenlehrer",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textSchulleitungUnterschriftBezeichnung", "Bezeichnung Schulleitung",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer1UnterschriftBezeichnung", "Bezeichnung 1. Klassenlehrer",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("textKlassenlehrer2UnterschriftBezeichnung", "Bezeichnung 2. Klassenlehrer",
												ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 1)
								)),
						ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Termine",
								"Die ausgewählten Termine werden auf dem Zeugnis genannt, sofern sie eingetragen sind.", true, 2,
								Arrays.asList(
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTerminElternsprechtag", "mit Elternsprechtag",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("terminElternsprechtag", "Elternsprechtag",
												ReportingReportvorlageParameterTyp.DATUM, "", true, ReportingUIKomponentenTyp.INPUT, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("mitTerminWiederbeginnUnterricht", "mit Wiederbeginn des Unterrichts",
												ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
										ReportingReportvorlageUtils.erzeugeVorlageParameter("terminWiederbeginnUnterricht", "Wiederbeginn des Unterrichts",
												ReportingReportvorlageParameterTyp.DATUM_UHRZEIT, "", true, ReportingUIKomponentenTyp.INPUT, 1)
								))),
				new ReportingEMailDaten(),
				new ArrayList<>(),
				List.of(ReportingReportvorlageUtils.erzeugeLeistungsdatenZeugnisfilterGruppe(),
						ReportingReportvorlageUtils.erzeugeAnkreuzkompetenzZeugnisfilterGruppe(), ReportingReportvorlageUtils.erzeugeSchuelerStatusfilterGruppe()),
				true, true, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVGostLaufbahnplanungErgebnisuebersicht".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGostLaufbahnplanungErgebnisuebersicht() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()), List.of(
				ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 1,
						Arrays.asList(
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitFehlernKommentaren", "mit Fehlern/Kommentaren",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitHinweisen", "mit Hinweisen", ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								// Die Laufbahnplanung und die Laufbahnen-Liste übergeben den Abiturjahrgang ihrer Ansicht, damit Wiederholer passend gedruckt werden
								ReportingReportvorlageUtils.erzeugeVorlageParameter("abiturjahrgangPlanung", "Abiturjahrgang der gedruckten Laufbahnplanung",
										ReportingReportvorlageParameterTyp.INTEGER,
										"", false, ReportingUIKomponentenTyp.NUMBERPICKER, 1)
						))),
				new ReportingEMailDaten(),
				new ArrayList<>(), new ArrayList<>(), true, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVGostLaufbahnplanungWahlbogen".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVGostLaufbahnplanungWahlbogen() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(
				List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId(), ReportingAusgabeformat.EMAIL.getId()),
				List.of(ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 1,
						List.of(
								ReportingReportvorlageUtils.erzeugeVorlageParameter("nurBelegteFaecher", "nur belegte Fächer",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								// Die Laufbahnplanung und die Laufbahnen-Liste übergeben den Abiturjahrgang ihrer Ansicht, damit Wiederholer passend gedruckt werden
								ReportingReportvorlageUtils.erzeugeVorlageParameter("abiturjahrgangPlanung", "Abiturjahrgang der gedruckten Laufbahnplanung",
										ReportingReportvorlageParameterTyp.INTEGER,
										"", false, ReportingUIKomponentenTyp.NUMBERPICKER, 1)
						))),
				ReportingReportvorlageUtils.erzeugeEmailParameter(
						ReportingEMailEmpfaengerTyp.SCHUELER,
						true,
						false,
						"Persönlicher Wahlbogen zur Laufbahnplanung in der GOSt",
						"Im Anhang dieser automatisch generierten E-Mail befindet sich dein persönlicher Wahlbogen zur Laufbahnplanung in der gymnasialen Oberstufe."),
				new ArrayList<>(), new ArrayList<>(), true, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVSchulbescheinigung".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVSchulbescheinigung() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()), List.of(
				ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 3,
						Arrays.asList(
								ReportingReportvorlageUtils.erzeugeVorlageParameter("fuerErzieher", "für Erzieher", ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchullogo", "mit Schullogo", ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + true,
										true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitBildBriefkopf", "mit Bild im Briefkopf",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("keineAnschrift", "ohne Anschrift",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("keinInfoblock", "ohne Infoblock",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("keinUnterzeichner", "ohne Angabe zum Unterzeichner",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitDigitaleSignatur", "mit digitaler Signatur",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1,
										ServerMode.DEV, List.of(BenutzerKompetenz.IT_NRW_DIGITALER_SCHULSTEMPEL)),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("qrCodeBreite", "QR-Code-Breite (mm)",
										ReportingReportvorlageParameterTyp.INTEGER,
										"" + 40, false, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("qrCodeHoehe", "QR-Code-Höhe (mm)",
										ReportingReportvorlageParameterTyp.INTEGER,
										"" + 40, false, ReportingUIKomponentenTyp.INPUT, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("versandinformationen", "Versandinformationen",
										ReportingReportvorlageParameterTyp.STRING, "", true, ReportingUIKomponentenTyp.INPUT, 3)
						))),
				new ReportingEMailDaten(),
				new ArrayList<>(), new ArrayList<>(), true, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage "SchuelerVListeKontaktdatenerzieher".
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVListeKontaktdatenerzieher() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()), List.of(
				ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 3,
						Arrays.asList(
								ReportingReportvorlageUtils.erzeugeVorlageParameter("ueberschrift", "Überschrift (Standard: Schülerliste)",
										ReportingReportvorlageParameterTyp.STRING,
										"Schülerliste", true, ReportingUIKomponentenTyp.INPUT, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("bemerkung", "Bemerkung",
										ReportingReportvorlageParameterTyp.STRING,
										"", true, ReportingUIKomponentenTyp.INPUT, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerKlasse", "mit Klasse",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitFoto", "mit Foto",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerAlleVornamen", "mit allen Vornamen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerGeschlecht", "mit Geschlecht",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerGebDat", "mit Geburtsdatum",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerStaat", "mit Staatsangehörigkeit",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerAnschrift", "mit Anschrift",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerTelefonPrivat", "mit Telefon (privat)",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerEmailSchule", "mit E-Mail (Schule)",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSchuelerEmailPrivat", "mit E-Mail (privat)",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitSpalteSchuelerTelefonKontakte", "mit Telefonkontakten",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 3),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitErzieher", "mit Erziehern", ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false,
										true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitErzieherAnschrift", "mit Erzieher-Anschrift",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitErzieherEmailPrivat", "mit Erzieher-E-Mail",
										ReportingReportvorlageParameterTyp.BOOLEAN,
										"" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1)
						))),
				new ReportingEMailDaten(),
				List.of(ReportingReportvorlageUtils.erzeugeSortierungDefinitionGruppe("Schülersortierung", "ReportingSchueler", true,
						ReportingSortierungDefinitionFactory.definitionen(
								ReportingSortierungDefinitionFactory.standard("Sortierung nach Name und Vorname (Standard)", "ReportingSchueler"),
								ReportingSortierungDefinitionFactory.definition("Sortierung nach Klasse, Name, Vorname", "ReportingSchueler", false,
										List.of("auswahlLernabschnitt.klasse.sortierungEintrag", "auswahlLernabschnitt.klasse.kuerzel", "nachname", "vorname",
												"vornamen")))
				)),
				new ArrayList<>(), false, true);
	}

	/**
	 * Erstellt die Reportparamater für die Vorlage SchuelerVLeistungsuebersichtDetailliert.
	 *
	 * @return Ein ReportingParameter-Objekt mit den entsprechenden Parametern
	 */
	public static @NotNull ReportingParameter getSchuelerVLeistungsuebersichtDetailliert() {
		return ReportingReportvorlageUtils.erzeugeReportingParameter(List.of(ReportingAusgabeformat.HTML.getId(), ReportingAusgabeformat.PDF.getId()),
				List.of(ReportingReportvorlageUtils.erzeugeReportingvorlageParameterGruppe("Inhaltsoptionen",
						"Die folgenden Optionen definieren in Teilen die Inhalte sowie deren Darstellung in der zu erzeugenden Ausgabedatei.", true, 2,
						Arrays.asList(
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitIndividuellerKursart", "mit individueller Kursart",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitPunktenStattNoten", "Punkte statt Noten ausgeben",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitGesamtfehlstunden", "mit Gesamtfehlstunden",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + true, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitFachbezogenenFehlstunden", "mit fachbezogenen Fehlstunden",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitFachbezogenenBemerkungen", "mit fachbezogenen Bemerkungen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitAnkreuzkompetenzen", "mit Ankreuzkompetenzen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitFoerderschwerpunkt", "mit Angaben zum Förderschwerpunkt",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitLernentwicklung", "mit Angabe zur Lernentwicklung",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitASVBemerkung", "mit ASV-Bemerkungen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitAUEBemerkung", "mit AUE-Bemerkungen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitZeugnisbemerkung", "mit Zeugnisbemerkungen",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitVersetzungAbschluss", "mit Versetzung und Abschluss",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitVersetzungsentscheidung", "mit Text zur Versetzungsentscheidung",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 1),
								ReportingReportvorlageUtils.erzeugeVorlageParameter("mitUebergangsempfehlung", "mit Übergangsempfehlung",
										ReportingReportvorlageParameterTyp.BOOLEAN, "" + false, true, ReportingUIKomponentenTyp.CHECKBOX, 2)))),
				new ReportingEMailDaten(),
				List.of(ReportingReportvorlageUtils.erzeugeSortierungDefinitionGruppe("Schülersortierung", "ReportingSchueler", true,
						ReportingSortierungDefinitionFactory.definitionen(
								ReportingSortierungDefinitionFactory.standard("Sortierung nach Name und Vorname (Standard)", "ReportingSchueler"),
								ReportingSortierungDefinitionFactory.definition("Sortierung nach Klasse, Name, Vorname", "ReportingSchueler", false,
										List.of("auswahlLernabschnitt.klasse.sortierungEintrag", "auswahlLernabschnitt.klasse.kuerzel", "nachname", "vorname",
												"vornamen"))
				)), ReportingReportvorlageUtils.erzeugeSortierungDefinitionGruppe("Leistungsdatensortierung", "ReportingSchuelerLeistungsdaten", true,
						ReportingSortierungDefinitionFactory.definitionen(
								ReportingSortierungDefinitionFactory.standard("Gemäß Fächersortierung", "ReportingSchuelerLeistungsdaten"),
								ReportingSortierungDefinitionFactory.definition("Gemäß GOSt-Fach-Sortierung", "ReportingSchuelerLeistungsdaten", false,
										List.of("fach.gostSortierung")),
								ReportingSortierungDefinitionFactory.definition("Gemäß Fachkürzeln", "ReportingSchuelerLeistungsdaten", false,
										List.of("fach.kuerzel")))
				)),
				List.of(ReportingReportvorlageUtils.erzeugeFilterDefinitionGruppe("Leistungsdatenfilter", "ReportingSchuelerLeistungsdaten", true, true,
						ReportingFilterVerknuepfung.AND,
						ReportingFilterDefinitionFactory.definitionen(
								ReportingFilterDefinitionFactory.definition("Nur zeugnisrelevante Einträge", "ReportingSchuelerLeistungsdaten",
										ReportingFilterDefinitionFactory.and(ReportingFilterDefinitionFactory.eq("aufZeugnis", "true"))),
								ReportingFilterDefinitionFactory.definition(
										"Nur Einträge mit prüfungsordnungsrelevanten Fächern", "ReportingSchuelerLeistungsdaten",
										ReportingFilterDefinitionFactory.and(ReportingFilterDefinitionFactory.eq("fach.istPruefungsordnungsRelevant", "true"))))
				), ReportingReportvorlageUtils.erzeugeSchuelerStatusfilterGruppe()), true, true);
	}
}
