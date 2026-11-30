package de.svws_nrw.module.reporting.types.schueler.gost;

import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.module.reporting.types.ReportingBaseType;

/**
 * Basis-Klasse im Rahmen des Reportings für die Wiederholung zweier GOSt-Halbjahre im folgenden Abiturjahrgang. Vorlagen können damit
 * Wiederholer kennzeichnen, etwa mit den beiden Abiturjahrgängen. Nach dem vollzogenen Wechsel gilt die Laufbahn wie jede andere, dann
 * liefert der Schüler kein Objekt dieser Klasse mehr.
 */
public class ReportingSchuelerGostWiederholung extends ReportingBaseType {

	/** Der bisherige Abiturjahrgang, ein Jahr vor dem der Wiederholung. */
	protected Integer abiturjahrgangBisher;

	/** Der Abiturjahrgang der Wiederholung. */
	protected int abiturjahrgangNeu;

	/** Das Halbjahr, mit dem der Schüler im neuen Abiturjahrgang einsteigt. */
	protected GostHalbjahr einstiegshalbjahr;

	/** Gibt an, ob die Schule das Einstiegshalbjahr erreicht hat, der Lernabschnitt aber nicht zum neuen Abiturjahrgang passt. Bei offener
	 * Nachprüfung ist das false, weil das Ergebnis noch aussteht. */
	protected boolean wechselNichtVollzogen;


	/**
	 * Erstellt ein neues Reporting-Objekt auf Basis dieser Klasse.
	 *
	 * @param abiturjahrgangBisher    der bisherige Abiturjahrgang, ein Jahr vor dem der Wiederholung
	 * @param abiturjahrgangNeu       der Abiturjahrgang der Wiederholung
	 * @param einstiegshalbjahr       das Halbjahr, mit dem der Schüler im neuen Abiturjahrgang einsteigt
	 * @param wechselNichtVollzogen   true, wenn die Schule das Einstiegshalbjahr erreicht hat, der Lernabschnitt aber nicht passt und keine
	 *                                Nachprüfung offen ist
	 */
	public ReportingSchuelerGostWiederholung(final Integer abiturjahrgangBisher, final int abiturjahrgangNeu, final GostHalbjahr einstiegshalbjahr,
			final boolean wechselNichtVollzogen) {
		this.abiturjahrgangBisher = abiturjahrgangBisher;
		this.abiturjahrgangNeu = abiturjahrgangNeu;
		this.einstiegshalbjahr = einstiegshalbjahr;
		this.wechselNichtVollzogen = wechselNichtVollzogen;
	}


	// ##### Getter #####

	/**
	 * Der bisherige Abiturjahrgang, ein Jahr vor dem der Wiederholung.
	 *
	 * @return Inhalt des Feldes abiturjahrgangBisher
	 */
	public Integer abiturjahrgangBisher() {
		return abiturjahrgangBisher;
	}

	/**
	 * Der Abiturjahrgang der Wiederholung.
	 *
	 * @return Inhalt des Feldes abiturjahrgangNeu
	 */
	public int abiturjahrgangNeu() {
		return abiturjahrgangNeu;
	}

	/**
	 * Das Halbjahr, mit dem der Schüler im neuen Abiturjahrgang einsteigt.
	 *
	 * @return Inhalt des Feldes einstiegshalbjahr
	 */
	public GostHalbjahr einstiegshalbjahr() {
		return einstiegshalbjahr;
	}

	/**
	 * Gibt an, ob die Schule das Einstiegshalbjahr erreicht hat, der Lernabschnitt aber nicht zum neuen Abiturjahrgang passt. Bei offener
	 * Nachprüfung ist das false, weil das Ergebnis noch aussteht.
	 *
	 * @return Inhalt des Feldes wechselNichtVollzogen
	 */
	public boolean wechselNichtVollzogen() {
		return wechselNichtVollzogen;
	}

}
