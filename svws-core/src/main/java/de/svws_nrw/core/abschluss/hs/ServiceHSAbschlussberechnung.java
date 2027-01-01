package de.svws_nrw.core.abschluss.hs;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service führt die gesamte Versetzungs- und Abschlussberechnung eines Jahrgangs an der Hauptschule durch und fasst die
 * Ergebnisse der einzelnen Prüfungen zusammen:
 *
 * In den Klassen 6 bis 8 wird die Versetzung geprüft, in der Klasse 9 die Versetzung in die Klassen 10 Typ A und Typ B. In der Klasse 10
 * Typ A wird der Erweiterte Erste Schulabschluss geprüft, in der Klasse 10 Typ B zusätzlich der Mittlere Schulabschluss und die Berechtigung
 * zum Besuch der gymnasialen Oberstufe.
 */
public final class ServiceHSAbschlussberechnung extends ServiceSek1Abschlussberechnung {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceHSAbschlussberechnung() {
		super(SchulabschlussAllgemeinbildend.HA9A);
	}


	@Override
	protected String getHinweisBildungsgang(final @NotNull AbschlussFaecher input) {
		return null;
	}


	@Override
	protected boolean istVersetzungBerechenbar(final @NotNull AbschlussFaecher input) {
		return ServiceHSVersetzung.istBerechenbar(input, logger);
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneVersetzung(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		return berechneVersetzungHauptschule(input, mahnungen, log);
	}


	/**
	 * Berechnet die Versetzung nach den Regeln der Hauptschule. Am Ende der Klasse 9 wird neben der Versetzung in die Klasse 10 Typ A auch die
	 * Berechtigung zum Besuch der Klasse 10 Typ B geprüft. Wird diese nur mit einer Nachprüfung erreicht, so enthält das Ergebnis die dafür
	 * möglichen Nachprüfungsfächer.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können
	 * @param log         das Log, an welches die Logs der einzelnen Prüfungen angehängt werden
	 *
	 * @return das Ergebnis
	 */
	public static @NotNull AbschlussErgebnis berechneVersetzungHauptschule(final @NotNull AbschlussFaecher input, final boolean mahnungen,
			final @NotNull LogConsumerList log) {
		final @NotNull ServiceHSVersetzung service = new ServiceHSVersetzung();
		final @NotNull AbschlussErgebnis ergebnis = service.berechne(input, mahnungen);
		log.append(service.getLog());
		if (!"09".equals(input.jahrgang)) {
			return ergebnis;
		}
		final @NotNull ServiceHSVersetzung10B service10B = new ServiceHSVersetzung10B();
		final @NotNull AbschlussErgebnis ergebnis10B = service10B.berechne(input);
		log.append(service10B.getLog());
		if (ergebnis10B.erworben) {
			return ergebnis10B;
		}
		if (ergebnis.erworben) {
			ergebnis.npFaecher = ergebnis10B.npFaecher;
		}
		return ergebnis;
	}


	/**
	 * An der Hauptschule wird der ESA nur mit der Versetzung erworben (§ 40 Abs. 2 APO-S I).
	 */
	@Override
	protected @NotNull AbschlussErgebnis berechneESA(final @NotNull AbschlussFaecher input) {
		return AbschlussManager.getErgebnis(null, false);
	}


	@Override
	protected void berechneAbschluesse10(final @NotNull AbschlussFaecher input, final boolean istJahresende,
			final @NotNull Abschlussberechnung result) {
		final boolean istTypB = HSAbschlussManager.TYP_B.equals(input.typKlasse10);
		if (!istTypB && !HSAbschlussManager.TYP_A.equals(input.typKlasse10)) {
			logger.logLn(LogLevel.INFO, " => Fehler: Es ist nicht angegeben, ob es sich um eine Klasse 10 Typ A oder Typ B handelt. "
					+ "Dies wird anhand der Prüfungsordnung in dem Lernabschnitt bestimmt.");
			return;
		}
		if (!HSAbschlussManager.pruefeFaecher(input, logger)) {
			return;
		}
		result.istBerechnet = true;

		final @NotNull ServiceHSAbschlussEESA serviceEESA = new ServiceHSAbschlussEESA();
		final @NotNull AbschlussErgebnis eesa = serviceEESA.berechne(input);
		log.append(serviceEESA.getLog());

		AbschlussErgebnis msa = null;
		AbschlussErgebnis msaq = null;
		if (istTypB) {
			final @NotNull ServiceHSAbschlussMSA serviceMSA = new ServiceHSAbschlussMSA();
			msa = serviceMSA.berechne(input);
			log.append(serviceMSA.getLog());
			if (msa.erworben) {
				final @NotNull ServiceHSBerechtigungMSAQ serviceMSAQ = new ServiceHSBerechtigungMSAQ();
				msaq = serviceMSAQ.berechne(input);
				log.append(serviceMSAQ.getLog());
			}
		}
		setErgebnis10(input, istJahresende, ServiceHSAbschlussEESA.istFeststellbar(input, new Logger()), eesa, msa, msaq, result);
	}


	@Override
	protected boolean hatVersetzungsanforderungen10(final @NotNull AbschlussFaecher input, final @NotNull Abschlussberechnung result) {
		return ServiceHSVersetzung.hatAnforderungenESA(input.faecher);
	}

}
