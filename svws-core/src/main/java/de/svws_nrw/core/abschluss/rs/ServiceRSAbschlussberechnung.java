package de.svws_nrw.core.abschluss.rs;

import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln;
import de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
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
		// leer
	}


	@Override
	protected String getHinweisBildungsgang(final @NotNull AbschlussFaecher input) {
		return "H".equals(input.schulgliederung)
				? "Die Abschlussberechnung wird für den Bildungsgang der Hauptschule an der Realschule aktuell nicht unterstützt." : null;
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

		if (msa.erworben) {
			final @NotNull ServiceRSBerechtigungMSAQ serviceMSAQ = new ServiceRSBerechtigungMSAQ();
			final @NotNull AbschlussErgebnis msaq = serviceMSAQ.berechne(input);
			log.append(serviceMSAQ.getLog());
			setAbschluss10(input, result, msaq.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msaq);
			return;
		}

		// Ohne MSA hängt das Ergebnis vom EESA ab, der nur mit den Lernbereichsnoten festgestellt werden kann (VV 41.1.3)
		if (istJahresende && !Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, new Logger())) {
			logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da der MSA nicht erreicht ist und der EESA nicht festgestellt werden kann.");
			result.istBerechnet = false;
			return;
		}

		ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msa);
		if (eesa.erworben) {
			setAbschluss10(input, result, SchulabschlussAllgemeinbildend.HA10);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			return;
		}
		if (result.daten.npFaecher.isEmpty()) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, eesa);
		}
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(
				result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG, input.schuljahr);
		setAbschluss10(input, result, null);
	}


	/**
	 * Die Versetzungsanforderungen der Realschule (§ 26 APO-S I) entsprechen den Anforderungen für den MSA (§ 42 Abs. 1 APO-S I).
	 */
	@Override
	protected boolean hatVersetzungsanforderungen10(final @NotNull Abschlussberechnung result) {
		final SchulabschlussAllgemeinbildend abschluss = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(result.daten.idAbschluss);
		return (abschluss == SchulabschlussAllgemeinbildend.MSA) || (abschluss == SchulabschlussAllgemeinbildend.MSA_Q);
	}

}
