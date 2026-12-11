package de.svws_nrw.asd.export.aggregation;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.StatistikExport;

/*
 * AggregationStatistikExport.java
 *
 * Copyright (c) 2026 Projekt SVWS-Server - Schulverwaltungsserver
 *
 * Landesbetrieb Information und Technik Nordrhein-Westfalen (IT.NRW)
 * Alle Rechte vorbehalten.
 *
 * Versionshistorie
 * @version 1.00 - 11.03.2026 - Daniel Knittel (knitt01) - erste Version
 * @version 1.00 - 11.03.2026 - Mahmoud Guedda (guedd01) - erste Version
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
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleAllgemeinbildendInsgesamt);

		statistikExport.klinikschuleStatistikExport.allgemeinbildendSchwerstbehindert =
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleAllgemeinbildendSchwerstbehinderte);

		statistikExport.klinikschuleStatistikExport.berufsbildendTeilzeitInsgesamt =
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendTeilzeitInsgesamt);

		statistikExport.klinikschuleStatistikExport.berufsbildendTeilzeitSchwerstbehindert =
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendTeilzeitSchwerstbehinderte);

		statistikExport.klinikschuleStatistikExport.berufsbildendVollzeitInsgesamt =
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendVollzeitInsgesamt);

		statistikExport.klinikschuleStatistikExport.berufsbildendVollzeitSchwerstbehindert =
				AggregationUtils.getDoubleOrZero(statistikGesamt.zusatzerhebungen.durchschnittKlinikschuleBerufsbildendVollzeitSchwerstbehinderte);

	}




}
