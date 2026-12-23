package de.svws_nrw.asd.export.aggregation;

import java.util.Arrays;
import java.util.Objects;

import de.svws_nrw.asd.data.statistik.AbiturStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuelerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.AbiturpruefungsergebnisseStatistikExport;
import de.svws_nrw.asd.export.data.StatistikExport;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.types.schule.Nationalitaeten;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;

/*
 * AggregationAbiturPruefungsergbnisseStatistikExport.java
 *
 * Copyright (c) 2026 Projekt SVWS-Server - Schulverwaltungsserver
 *
 * Landesbetrieb Information und Technik Nordrhein-Westfalen (IT.NRW)
 * Alle Rechte vorbehalten.
 *
 * Versionshistorie
 * @version 1.00 - 16.12.2026 - Mahmoud Guedda (guedd01) - erste Version
 */

/**
 * Die Klasse AggregationAbiturPruefungsergbnisseStatistikExport ist eine Klasse im Paket de.svws_nrw.asd.export.aggregation des Projekts SVWS-Server.
 *
 * @since 2026
 * @version 1.00 - 16.12.2026
 * @author Mahmoud Guedda (guedd01)
 *
 */
public class AggregationAbiturPruefungsergbnisseStatistikExport {



	/**
	 * Die für den Export vorgesehenen Statistikdaten mit den Aggregaten.
	 */
	private final StatistikExport statistikExport;

	/**
	 * Die gesamten Statistikdaten der Schule, welche von einer Schule bei der Erfassung der amtlichen Schulstatistik übertragen werden.
	 */
	private final StatistikGesamt statistikGesamt;

	/**
	 * Die Schulform der Schule als Enum {@link Schulform}.
	 */
	private final Schulform schulform;


	/**
	 * Das Schuljahr.
	 */
	private final int aktuellesSchuljahr;



	/**
	 * Konstruktor
	 * @param statistikGesamt
	 * @param statistikExport
	 * @param aktuellesSchuljahr
	 */
	public AggregationAbiturPruefungsergbnisseStatistikExport(final StatistikGesamt statistikGesamt, final StatistikExport statistikExport,
			final int aktuellesSchuljahr) {
		this.statistikGesamt = statistikGesamt;
		this.statistikExport = statistikExport;
		this.aktuellesSchuljahr = aktuellesSchuljahr;
		schulform = Schulform.data().getWertByBezeichner(statistikGesamt.schule.schulform);

	}


	/**
	 * Führt die Aggregation der {@link StatistikGesamt}-Daten der Schule in das {@link StatistikExport}-Datenobjekt aus. <br>
	 * Fehlermeldungen zu gegebenenfalls aufgetretenen Fehlern werden in die Liste {@link #fehlermeldungen} geschrieben.
	 *
	 * @return - Ausführung erfolgreich und ohne schwere Fehler
	 */
	public boolean run() {

		if (statistikGesamt == null) {
			return false;
		}

		erstellenAggregationAbiturPruefungsergbnisseStatistikExport();

		return true;
	}




	/**
	 * Erstellt die AbiturPruefungsergbnisseStatistikExport-Daten.
	 * Für jeden Schüler mit dem Status ABSCHLUSS oder ABGANG,
	 * für den Abiturdaten vorliegen, wird ein eigener Exportdatensatz
	 * mit einer fortlaufenden Nummer erzeugt.
	 */
	private void erstellenAggregationAbiturPruefungsergbnisseStatistikExport() {

		final String[] schulformen = { "GY", "GE", "FW", "HI", "WB", "BK", "SB", "SG" };

		if (Arrays.asList(schulformen).contains(schulform.name())) {

			int laufendeNummer = 1;
			for (final var schueler : statistikGesamt.schueler) {

				final SchuelerStatus status =
						SchuelerStatus.data().getWertByIDOrNull((long) schueler.status);

				if (((status != SchuelerStatus.ABSCHLUSS) && (status != SchuelerStatus.ABGANG))
						|| (schueler.abitur == null)) {
					continue;
				}

				final AbiturpruefungsergebnisseStatistikExport abiturExport =
						new AbiturpruefungsergebnisseStatistikExport();

				abiturExport.laufendeNummer = String.format("%05d", laufendeNummer++);
				abiturExport.jahrgang = "";
				abiturExport.bildungsgangkennzeichen = ermittlenBildungsgangkennzeichen(schueler);
				abiturExport.schulgliederung = ermittlenSchulgliederung(schueler);

				// TODO: Fachklassen sind noch nicht in StatistikGesamt enthalten.
				abiturExport.fachklasse = ermittlenFachklasse(schueler);

				abiturExport.abgangsart = ermittlenAbgangsart(schueler);

				abiturExport.geburtsjahr = schueler.geburtsdatum == null
						? "" : schueler.geburtsdatum.substring(0, 4);

				abiturExport.geschlecht = String.valueOf(schueler.geschlecht);

				abiturExport.abiturfach1 = ermittlenAbiturfach(schueler, 0);
				abiturExport.abiturfach2 = ermittlenAbiturfach(schueler, 1);
				abiturExport.abiturfach3 = ermittlenAbiturfach(schueler, 2);
				abiturExport.abiturfach4 = ermittlenAbiturfach(schueler, 3);

				abiturExport.abiturnote = schueler.abitur.note;
				abiturExport.nationalitaet = ermittlenNationalitaet(schueler);
				abiturExport.abiturstatus = ermittlenAbiturstatus(schueler);

				statistikExport.abiturpruefungsergebnisseStatistikExport.add(abiturExport);
			}
		}
	}

	/**
	 * Ermittelt das Bildungsgangkennzeichen des Schülers
	 * anhand der Schulform und der Schulgliederung.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return das Bildungsgangkennzeichen oder ein Leerstring
	 */
	private String ermittlenBildungsgangkennzeichen(final SchuelerStatistikGesamt schueler) {
		if (!"WB".equals(schulform.name())) {
			return "";
		}

		final Schulgliederung schulgliederung = Schulgliederung.data()
				.getWertByIDOrNull(schueler.lernabschnitte.getLast().idSchulgliederung);

		if (schulgliederung == null) {
			return "";
		}

		return switch (schulgliederung.name()) {
			case "G02" -> "G";
			case "K02" -> "K";
			default -> "";
		};
	}


	/**
	 * Ermittelt den Schlüssel der Schulgliederung des Schülers
	 * unter Berücksichtigung der Schulform.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return der Schlüssel der Schulgliederung oder ein Leerstring
	 */
	private String ermittlenSchulgliederung(final SchuelerStatistikGesamt schueler) {
		final Schulgliederung schulgliederung = Schulgliederung.data()
				.getWertByIDOrNull(schueler.lernabschnitte.getLast().idSchulgliederung);
		final String schluessel =
				AggregationUtils.ersetzeNullDurchLeer(Schulgliederung.data().getSchluesselByIDOrNull(schueler.lernabschnitte.getLast().idSchulgliederung));

		return switch (schulform.name()) {
			case "GY" -> (schulgliederung != null)
					&& "GY8".equals(schulgliederung.name()) ? "G8" : "G9";

			case "GE" -> "G9";

			case "BK", "SB" -> schluessel;

			default -> "";
		};
	}

	/**
	 * Ermittelt die Abgangsart des Schülers für die Schulformen BK und SB.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return die Abgangsart oder ein Leerstring
	 */
	private String ermittlenAbgangsart(final SchuelerStatistikGesamt schueler) {
		return switch (schulform.name()) {
			case "BK", "SB" -> schueler.schluesselAbschlussartBerufsbildendDieseSchule + schueler.schluesselAbschlussartAllgemeinbildendDieseSchule;
			default -> "";
		};
	}

	/**
	 * Ermittelt die Fachklasse des Schülers für die Schulformen BK und SB.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return die Fachklasse oder ein Leerstring
	 */
	private String ermittlenFachklasse(final SchuelerStatistikGesamt schueler) {
		return switch (schulform.name()) {
			case "BK", "SB" -> ""; // TODO: Fachklassen sind noch nicht in StatistikGesamt enthalten.
			default -> "";
		};
	}




	/**
	 * Ermittelt das Abiturfach an der angegebenen Position
	 * für die Schulformen GY, GE, WB und SG.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 * @param index die Position des Abiturfachs in der Liste
	 *
	 * @return das Abiturfach oder ein Leerstring
	 */
	private String ermittlenAbiturfach(final SchuelerStatistikGesamt schueler, final int index) {
		final String[] schulformen = { "GY", "GE", "WB", "SG" };

		if (!Arrays.asList(schulformen).contains(schulform.name())) {
			return "";
		}

		if ((schueler.abitur.abifach == null)
				|| (index < 0)
				|| (index >= schueler.abitur.abifach.size())) {
			return "";
		}

		return Objects.toString(schueler.abitur.abifach.get(index), "");
	}


	/**
	 * Ermittelt den Abiturstatus des Schülers anhand der Angaben
	 * zur Zulassung, zum Bestehen und zum freiwilligen Rücktritt
	 * von der Abiturprüfung.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return der Schlüssel des Abiturstatus oder ein Leerstring
	 */
	private static String ermittlenAbiturstatus(final SchuelerStatistikGesamt schueler) {
		final AbiturStatistikGesamt abitur = schueler.abitur;

		if (!abitur.istZugelassen) {
			return "3";
		}

		if (abitur.hatBestanden) {
			return "1";
		}

		return abitur.istZurueckgetreten ? "4" : "2";
	}

	/**
	 * Ermittelt den Nationalitätenschlüssel des Schülers.
	 * Besitzt der Schüler die deutsche Staatsangehörigkeit,
	 * wird ein Leerstring zurückgegeben.
	 *
	 * @param schueler der zu berücksichtigende Schüler
	 *
	 * @return der Nationalitätenschlüssel oder ein Leerstring
	 */
	private String ermittlenNationalitaet(final SchuelerStatistikGesamt schueler) {
		final long gueltigeIdStaatsangehoerigkeit =
				AggregationUtils.ermittleStaatsangehoerigkeit(
						schueler.idStaatsangehoerigkeit,
						schueler.idStaatsangehoerigkeit2,
						aktuellesSchuljahr);

		final Nationalitaeten nationalitaet = Nationalitaeten.data()
				.getWertByIDOrNull(gueltigeIdStaatsangehoerigkeit);

		if ((nationalitaet == null) || (nationalitaet == Nationalitaeten.getDEU())) {
			return "";
		}

		return nationalitaet.daten(aktuellesSchuljahr).schluessel;
	}


}
