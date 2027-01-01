package de.svws_nrw.core.abschluss.rs;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussberechnung;
import de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln;
import de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service führt die gesamte Versetzungs- und Abschlussberechnung eines Jahrgangs im Hauptschulbildungsgang an der Realschule durch.
 * Dieser kann ab der Klasse 7 eingerichtet sein (§ 16 APO-S I):
 * <ul>
 *   <li>In den Klassen 7 bis 9 gelten die Versetzungsanforderungen der Hauptschule (§ 16 Abs. 2).</li>
 *   <li>Am Ende der Klasse 9 wird mit der Versetzung der Erste Schulabschluss erworben. Sind dabei die Voraussetzungen für die Klasse 10 Typ B
 *       erfüllt, so erfolgt der Übergang in die Klasse 10 im Bildungsgang der Realschule (§ 16 Abs. 4).</li>
 *   <li>In der Klasse 10 wird der Erweiterte Erste Schulabschluss geprüft (§ 16 Abs. 5), für den an der Realschule die Lernbereiche
 *       Naturwissenschaften und Gesellschaftslehre maßgeblich sind (VV 41.1.3).</li>
 * </ul>
 * Der Erste Schulabschluss wird wie im Bildungsgang der Realschule immer als {@link SchulabschlussAllgemeinbildend#HA9} angegeben, da die
 * Prüfungsordnung der Realschule nur eine Angabe dafür vorsieht.
 */
public final class ServiceRSAbschlussberechnungHauptschulbildungsgang extends ServiceSek1Abschlussberechnung {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSAbschlussberechnungHauptschulbildungsgang() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}


	@Override
	protected String getHinweisBildungsgang(final @NotNull AbschlussFaecher input) {
		return ("05".equals(input.jahrgang) || "06".equals(input.jahrgang))
				? "Der Hauptschulbildungsgang an der Realschule beginnt erst mit der Klasse 7 (§ 16 Abs. 1 APO-S I)." : null;
	}


	@Override
	protected boolean istVersetzungBerechenbar(final @NotNull AbschlussFaecher input) {
		return ServiceHSVersetzung.istBerechenbar(input, logger);
	}


	@Override
	protected @NotNull AbschlussErgebnis berechneVersetzung(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		final @NotNull AbschlussErgebnis ergebnis = ServiceHSAbschlussberechnung.berechneVersetzungHauptschule(input, mahnungen, log);
		if (!"09".equals(input.jahrgang) || !ergebnis.erworben) {
			return ergebnis;
		}
		final boolean istUebergangRealschule = SchulabschlussAllgemeinbildend.HA9.name().equals(ergebnis.abschluss);
		logger.logLn(LogLevel.INFO, istUebergangRealschule
				? " => Übergang in die Klasse 10 im Bildungsgang der Realschule: APO-S I § 16 (4)"
				: " => Übergang in die Klasse 10 im Hauptschulbildungsgang: APO-S I § 16 (4)");
		ergebnis.abschluss = SchulabschlussAllgemeinbildend.HA9.name();
		return ergebnis;
	}


	/**
	 * Im Hauptschulbildungsgang wird der ESA nur mit der Versetzung erworben (§ 16 Abs. 4 und § 40 Abs. 2 APO-S I).
	 */
	@Override
	protected @NotNull AbschlussErgebnis berechneESA(final @NotNull AbschlussFaecher input) {
		return AbschlussManager.getErgebnis(null, false);
	}


	@Override
	protected void berechneAbschluesse10(final @NotNull AbschlussFaecher input, final boolean istJahresende,
			final @NotNull Abschlussberechnung result) {
		if (!RSAbschlussManager.pruefeFaecher(input, logger)) {
			return;
		}
		result.istBerechnet = true;
		final @NotNull ServiceRSAbschlussEESA service = new ServiceRSAbschlussEESA();
		final @NotNull AbschlussErgebnis eesa = service.berechne(input);
		log.append(service.getLog());
		final boolean istFeststellbar = Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger());
		setErgebnis10(input, istJahresende, istFeststellbar, eesa, null, null, result);
	}


	@Override
	protected boolean hatVersetzungsanforderungen10(final @NotNull AbschlussFaecher input, final @NotNull Abschlussberechnung result) {
		return ServiceHSVersetzung.hatAnforderungenESA(input.faecher);
	}

}
