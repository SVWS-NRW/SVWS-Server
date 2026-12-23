package de.svws_nrw.asd.export.aggregation;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.StatistikExport;

/*
 * AggregationKlinikschuleStatistikExport.java
 *
 * Copyright (c) 2026 Projekt SVWS-Server - Schulverwaltungsserver
 *
 * Landesbetrieb Information und Technik Nordrhein-Westfalen (IT.NRW)
 * Alle Rechte vorbehalten.
 *
 * Versionshistorie
 * @version 1.00 - 10.12.2026 - Mahmoud Guedda (guedd01) - erste Version
 */

/**
 * Die Klasse AggregationKlinikschuleStatistikExport ist eine Klasse im Paket de.svws_nrw.asd.export.aggregation des Projekts SVWS-Server.
 *
 * @since 2026
 * @version 1.00 - 10.12.2026
 * @author Mahmoud Guedda (guedd01)
 *
 */
public class AggregationKlinikschuleStatistikExport {



	/**
	 * Die für den Export vorgesehenen Statistikdaten mit den Aggregaten.
	 */
	private final StatistikExport statistikExport;

	/**
	 * Die gesamten Statistikdaten der Schule, welche von einer Schule bei der Erfassung der amtlichen Schulstatistik übertragen werden.
	 */
	private final StatistikGesamt statistikGesamt;




	/**
	 * Konstruktor
	 * @param statistikGesamt
	 * @param statistikExport
	 */
	public AggregationKlinikschuleStatistikExport(final StatistikGesamt statistikGesamt, final StatistikExport statistikExport) {
		this.statistikGesamt = statistikGesamt;
		this.statistikExport = statistikExport;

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

		erstellenKlinikschuleStatistikExport();

		return true;
	}




	/**
	 * Erstellen der KlinikschuleStatistikExport-Daten
	 */
	private void erstellenKlinikschuleStatistikExport() {
		statistikExport.klinikschuleStatistikExport.allgemeinbildendInsgesamt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleAllgemeinbildendInsgesamt, 0.0);

		statistikExport.klinikschuleStatistikExport.allgemeinbildendSchwerstbehindert =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleAllgemeinbildendSchwerstbehinderte, 0.0);

		statistikExport.klinikschuleStatistikExport.berufsbildendTeilzeitInsgesamt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendTeilzeitInsgesamt, 0.0);

		statistikExport.klinikschuleStatistikExport.berufsbildendTeilzeitSchwerstbehindert =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendTeilzeitSchwerstbehinderte, 0.0);

		statistikExport.klinikschuleStatistikExport.berufsbildendVollzeitInsgesamt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendVollzeitInsgesamt, 0.0);

		statistikExport.klinikschuleStatistikExport.berufsbildendVollzeitSchwerstbehindert =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendVollzeitSchwerstbehinderte, 0.0);

	}




}
