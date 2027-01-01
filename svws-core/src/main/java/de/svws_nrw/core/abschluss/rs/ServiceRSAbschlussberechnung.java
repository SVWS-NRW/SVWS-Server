package de.svws_nrw.core.abschluss.rs;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln;
import de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service führt die gesamte Versetzungs- und Abschlussberechnung eines Jahrgangs an der Realschule durch und fasst die
 * Ergebnisse der einzelnen Prüfungen zusammen:
 *
 * In den Klassen 6 bis 8 wird die Versetzung geprüft, in der Klasse 9 zusätzlich der Erste Schulabschluss und in der Klasse 10 der
 * Erweiterte Erste Schulabschluss, der Mittlere Schulabschluss und die Berechtigung zum Besuch der gymnasialen Oberstufe.
 */
public final class ServiceRSAbschlussberechnung extends ServiceSek1Abschlussberechnung {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSAbschlussberechnung() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}


	/**
	 * Für den Hauptschulbildungsgang gelten eigene Regeln, siehe {@link ServiceRSAbschlussberechnungHauptschulbildungsgang}.
	 */
	@Override
	public @NotNull Abschlussberechnung berechne(final @NotNull AbschlussFaecher input, final boolean mahnungen, final int anzahlAbschnitte) {
		return RSAbschlussManager.istHauptschulbildungsgang(input.schulgliederung)
				? new ServiceRSAbschlussberechnungHauptschulbildungsgang().berechne(input, mahnungen, anzahlAbschnitte)
				: super.berechne(input, mahnungen, anzahlAbschnitte);
	}


	@Override
	protected String getHinweisBildungsgang(final @NotNull AbschlussFaecher input) {
		return null;
	}


	@Override
	protected boolean istVersetzungBerechenbar(final @NotNull AbschlussFaecher input) {
		return ServiceRSVersetzung.istBerechenbar(input, logger);
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneVersetzung(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		final @NotNull ServiceRSVersetzung service = new ServiceRSVersetzung();
		final @NotNull AbschlussErgebnis ergebnis = service.berechne(input, mahnungen);
		log.append(service.getLog());
		return ergebnis;
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneESA(final @NotNull AbschlussFaecher input) {
		final @NotNull ServiceRSAbschlussESA service = new ServiceRSAbschlussESA();
		final @NotNull AbschlussErgebnis ergebnis = service.berechne(input);
		log.append(service.getLog());
		return ergebnis;
	}


	@Override
	protected void berechneAbschluesse10(final @NotNull AbschlussFaecher input, final boolean istJahresende,
			final @NotNull Abschlussberechnung result) {
		if (!RSAbschlussManager.pruefeFaecher(input, logger)) {
			return;
		}
		result.istBerechnet = true;

		final @NotNull ServiceRSAbschlussEESA serviceEESA = new ServiceRSAbschlussEESA();
		final @NotNull AbschlussErgebnis eesa = serviceEESA.berechne(input);
		log.append(serviceEESA.getLog());
		final @NotNull ServiceRSAbschlussMSA serviceMSA = new ServiceRSAbschlussMSA();
		final @NotNull AbschlussErgebnis msa = serviceMSA.berechne(input);
		log.append(serviceMSA.getLog());

		AbschlussErgebnis msaq = null;
		if (msa.erworben) {
			final @NotNull ServiceRSBerechtigungMSAQ serviceMSAQ = new ServiceRSBerechtigungMSAQ();
			msaq = serviceMSAQ.berechne(input);
			log.append(serviceMSAQ.getLog());
		}
		// Der EESA kann nur mit den Lernbereichsnoten festgestellt werden (VV 41.1.3)
		final boolean istEESAFeststellbar = Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger());
		setErgebnis10(input, istJahresende, istEESAFeststellbar, eesa, msa, msaq, result);
	}


	/**
	 * Die Versetzungsanforderungen der Realschule (§ 26 APO-S I) entsprechen den Anforderungen für den MSA (§ 42 Abs. 1 APO-S I).
	 */
	@Override
	protected boolean hatVersetzungsanforderungen10(final @NotNull AbschlussFaecher input, final @NotNull Abschlussberechnung result) {
		final SchulabschlussAllgemeinbildend abschluss = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(result.daten.idAbschluss);
		return (abschluss == SchulabschlussAllgemeinbildend.MSA) || (abschluss == SchulabschlussAllgemeinbildend.MSA_Q);
	}

}
