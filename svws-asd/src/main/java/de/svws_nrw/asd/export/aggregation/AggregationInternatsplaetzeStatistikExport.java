package de.svws_nrw.asd.export.aggregation;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.StatistikExport;
import de.svws_nrw.asd.types.schule.InternatArt;

/*
 * AggregationInternatsplaetzeStatistikExport.java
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
 * Die Klasse AggregationInternatsplaetzeStatistikExport ist eine Klasse im Paket de.svws_nrw.asd.export.aggregation des Projekts SVWS-Server.
 *
 * @since 2026
 * @version 1.00 - 15.12.2026
 * @author Mahmoud Guedda (guedd01)
 *
 */
public class AggregationInternatsplaetzeStatistikExport {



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
	public AggregationInternatsplaetzeStatistikExport(final StatistikGesamt statistikGesamt, final StatistikExport statistikExport) {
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

		erstellenInternatsplaetzeStatistikExport();

		return true;
	}




	/**
	 * Erstellen der InternatsplaetzeStatistikExport-Daten
	 */
	private void erstellenInternatsplaetzeStatistikExport() {
		statistikExport.internatsplaetzeStatistikExport.internatsart =
				AggregationUtils.ersetzeNullDurchLeer(InternatArt.data().getSchluesselByIDOrNull(statistikGesamt.zusatzerhebungen.idInternatArt));

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeJungen =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeJungenMoeglich, 0);

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeJungenBelegt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeJungenBelegt, 0);

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeMaedchen =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeMaedchenMoeglich, 0);

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeMaedchenBelegt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeMaedchenBelegt, 0);

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeGeschlechtsneutral =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeNeutralMoeglich, 0);

		statistikExport.internatsplaetzeStatistikExport.internatsplaetzeGeschlechtsneutralBelegt =
				AggregationUtils.getValueOrDefault(statistikGesamt.zusatzerhebungen.anzahlInternatplaetzeNeutralBelegt, 0);


	}




}
