package de.svws_nrw.core.abschluss.gy;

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
 * Dieser Service führt die gesamte Versetzungs- und Abschlussberechnung eines Jahrgangs der Sekundarstufe I am Gymnasium mit neunjährigem
 * Bildungsgang durch und fasst die Ergebnisse der einzelnen Prüfungen zusammen:
 *
 * In den Klassen 6 bis 8 wird die Versetzung geprüft, in der Klasse 9 zusätzlich der Erste Schulabschluss. In der Klasse 10 werden die
 * Versetzung in die Einführungsphase, der Erweiterte Erste und der Mittlere Schulabschluss geprüft. Sind auch die Voraussetzungen für eine
 * Zulassung zur Qualifikationsphase erfüllt, so ergibt sich dies nur aus dem Protokoll, da darüber die Versetzungskonferenz beschließt.
 */
public final class ServiceGYAbschlussberechnung extends ServiceSek1Abschlussberechnung {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceGYAbschlussberechnung() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}


	@Override
	protected String getHinweisBildungsgang(final @NotNull AbschlussFaecher input) {
		return "GY8".equals(input.schulgliederung)
				? "Die Abschlussberechnung wird für das Gymnasium mit achtjährigem Bildungsgang (GY8) nicht unterstützt." : null;
	}


	@Override
	protected boolean istVersetzungBerechenbar(final @NotNull AbschlussFaecher input) {
		return ServiceGYVersetzung.istBerechenbar(input, logger);
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneVersetzung(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		final @NotNull ServiceGYVersetzung service = new ServiceGYVersetzung();
		final @NotNull AbschlussErgebnis ergebnis = service.berechne(input, mahnungen);
		log.append(service.getLog());
		return ergebnis;
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneESA(final @NotNull AbschlussFaecher input) {
		final @NotNull ServiceGYAbschlussESA service = new ServiceGYAbschlussESA();
		final @NotNull AbschlussErgebnis ergebnis = service.berechne(input);
		log.append(service.getLog());
		return ergebnis;
	}


	@Override
	protected void berechneAbschluesse10(final @NotNull AbschlussFaecher input, final boolean istJahresende,
			final @NotNull Abschlussberechnung result) {
		if (!GYAbschlussManager.pruefeFaecher(input, logger)) {
			return;
		}
		// Fehlende Mahnungen haben hier keinen Einfluss, da mit der Versetzung eine Berechtigung verbunden ist (§ 7 Abs. 4 Satz 3 APO-S I)
		final @NotNull AbschlussErgebnis versetzung = berechneVersetzung(input, true);
		final @NotNull ServiceGYAbschlussEESA serviceEESA = new ServiceGYAbschlussEESA();
		final @NotNull AbschlussErgebnis eesa = serviceEESA.berechne(input);
		log.append(serviceEESA.getLog());
		final @NotNull ServiceGYAbschlussMSA serviceMSA = new ServiceGYAbschlussMSA();
		final @NotNull AbschlussErgebnis msa = serviceMSA.berechne(input);
		log.append(serviceMSA.getLog());

		// Der EESA kann nur mit den Lernbereichsnoten festgestellt werden (VV 41.1.3)
		if (istJahresende && !msa.erworben
				&& !Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger())) {
			logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da der MSA nicht erreicht ist und der EESA nicht festgestellt werden kann.");
			return;
		}
		result.istBerechnet = true;
		if (versetzung.erworben) {
			final @NotNull ServiceGYZulassungQ1 serviceQ1 = new ServiceGYZulassungQ1();
			serviceQ1.berechne(input);
			log.append(serviceQ1.getLog());
		}
		setErgebnis10MitVersetzung(input, versetzung, eesa, msa, result);
	}


	/**
	 * Fasst die Ergebnisse der einzelnen Prüfungen in der Klasse 10 zusammen. Eine Nachprüfung kann zunächst der Versetzung dienen, ansonsten
	 * dem MSA bzw. dem EESA.
	 *
	 * @param input        die Abschlussinformationen
	 * @param versetzung   das Ergebnis für die Versetzung in die Einführungsphase
	 * @param eesa         das Ergebnis für den EESA
	 * @param msa          das Ergebnis für den MSA
	 * @param result       das Gesamtergebnis
	 */
	private void setErgebnis10MitVersetzung(final @NotNull AbschlussFaecher input, final @NotNull AbschlussErgebnis versetzung,
			final @NotNull AbschlussErgebnis eesa, final @NotNull AbschlussErgebnis msa, final @NotNull Abschlussberechnung result) {
		ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, versetzung);
		if (!versetzung.erworben && !msa.erworben && result.daten.npFaecher.isEmpty()) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msa);
			if (!eesa.erworben && result.daten.npFaecher.isEmpty()) {
				ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, eesa);
			}
		}
		if (msa.erworben) {
			setAbschluss10(input, result, versetzung.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
		} else {
			setAbschluss10(input, result, eesa.erworben ? SchulabschlussAllgemeinbildend.HA10 : null);
		}
		@NotNull Versetzungsvermerk vermerk = Versetzungsvermerk.VERSETZT;
		if (!versetzung.erworben) {
			vermerk = result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG;
		}
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(vermerk, input.schuljahr);
	}


	@Override
	protected boolean hatVersetzungsanforderungen10(final @NotNull AbschlussFaecher input, final @NotNull Abschlussberechnung result) {
		return ServiceGYVersetzung.hatAnforderungen10(input);
	}

}
