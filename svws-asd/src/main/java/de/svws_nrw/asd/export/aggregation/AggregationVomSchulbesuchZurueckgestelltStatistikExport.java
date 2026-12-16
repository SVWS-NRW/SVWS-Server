package de.svws_nrw.asd.export.aggregation;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.StatistikExport;

/*
 * AggregationVomSchulbesuchZurueckgestelltStatistikExport.java
 *
 * Copyright (c) 2026 Projekt SVWS-Server - Schulverwaltungsserver
 *
 * Landesbetrieb Information und Technik Nordrhein-Westfalen (IT.NRW)
 * Alle Rechte vorbehalten.
 *
 * Versionshistorie
 * @version 1.00 - 15.12.2026 - Mahmoud Guedda (guedd01) - erste Version
 */

/**
 * Die Klasse AggregationVomSchulbesuchZurueckgestelltStatistikExport ist eine Klasse im Paket de.svws_nrw.asd.export.aggregation des Projekts SVWS-Server.
 *
 * @since 2026
 * @version 1.00 - 15.12.2026
 * @author Mahmoud Guedda (guedd01)
 *
 */
public class AggregationVomSchulbesuchZurueckgestelltStatistikExport {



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
	public AggregationVomSchulbesuchZurueckgestelltStatistikExport(final StatistikGesamt statistikGesamt, final StatistikExport statistikExport) {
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

		erstellenVomSchulbesuchZurueckgestelltStatistikExport();

		return true;
	}




	/**
	 * Erstellen der VomSchulbesuchZurueckgestelltStatistikExport-Daten
	 */
	private void erstellenVomSchulbesuchZurueckgestelltStatistikExport() {
		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.schulanmeldungen =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlSchulanmeldungen, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckstellungsverfahren =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungsverfahren, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckgestelltInsgesamtZusammen =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenInsgesamt, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckgestelltInsgesamtWeiblich =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenWeiblich, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckgestelltAuslaenderZusammen =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenAuslaenderZusammen, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckgestelltAuslaenderWeiblich =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenAuslaenderWeiblich, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckstellungenInsgesamtQuartal1 =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenInsgesamtQuartal1, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckstellungenInsgesamtQuartal2 =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenInsgesamtQuartal2, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckstellungenInsgesamtQuartal3 =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenInsgesamtQuartal3, 0);

		statistikExport.vomSchulbesuchZurueckgestelltStatistikExport.zurueckstellungenInsgesamtQuartal4 =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlZurueckstellungenInsgesamtQuartal4, 0);


	}




}
