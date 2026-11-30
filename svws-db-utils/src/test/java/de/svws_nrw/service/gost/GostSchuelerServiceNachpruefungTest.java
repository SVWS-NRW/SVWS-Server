package de.svws_nrw.service.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.gost.GostSchuelerWiederholung;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, wann eine Wiederholung übernommen, verworfen oder bis zum Ergebnis einer Nachprüfung zurückgestellt wird, und welchen
 * Grund ein vorzeitiger Abschluss meldet.
 * Beispiel ist ein Schüler der EF im Abiturjahrgang 2029, der nicht versetzt ist und die EF im Jahrgang 2030 ab dem Schuljahr 2027 wiederholt.
 */
@DisplayName("Tests für den Stand des Wechsels bei einer Nachprüfung")
class GostSchuelerServiceNachpruefungTest {

	@BeforeAll
	static void setUp() {
		ASDCoreTypeUtils.initAll();
	}

	private static GostSchuelerWiederholung erzeugeWiederholung(final int abiturjahrLernabschnitt) {
		final GostSchuelerWiederholung wiederholung = new GostSchuelerWiederholung();
		wiederholung.idSchueler = 1;
		wiederholung.abiturjahr = 2030;
		wiederholung.gostHalbjahr = GostHalbjahr.EF1.id;
		wiederholung.abiturjahrLernabschnitt = abiturjahrLernabschnitt;
		return wiederholung;
	}

	private static Schuljahresabschnitt erzeugeAbschnitt(final int schuljahr, final int abschnitt) {
		final Schuljahresabschnitt result = new Schuljahresabschnitt();
		result.schuljahr = schuljahr;
		result.abschnitt = abschnitt;
		return result;
	}

	@Test
	@DisplayName("Offen ist eine Nachprüfung beim Vermerk NP ohne Note, auch wenn das Fach noch fehlt")
	void testNachpruefungOffen() {
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", null)).isTrue();
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "")).isTrue();
	}

	@Test
	@DisplayName("Eine bessere Note als 5 bei weiter gesetztem Vermerk NP zählt noch als offen")
	void testNachpruefungBestandenOhneNeuenVermerk() {
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "4")).isTrue();
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "3+")).isTrue();
	}

	@Test
	@DisplayName("Mit Note 5 oder 6 oder ohne den Vermerk NP ist keine Nachprüfung offen")
	void testNachpruefungNichtOffen() {
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "5")).isFalse();
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "5-")).isFalse();
		assertThat(GostSchuelerService.istNachpruefungOffen("NP", "6")).isFalse();
		assertThat(GostSchuelerService.istNachpruefungOffen("V", null)).isFalse();
		assertThat(GostSchuelerService.istNachpruefungOffen("N", null)).isFalse();
		assertThat(GostSchuelerService.istNachpruefungOffen(null, null)).isFalse();
	}

	@Test
	@DisplayName("Bei offener Nachprüfung wird weder übernommen noch verworfen")
	void testNachpruefungOffenWartet() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), true, false, false);
		assertThat(wiederholung.wechselFaellig).isTrue();
		assertThat(wiederholung.nachpruefungOffen).isTrue();
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	@Test
	@DisplayName("Ohne offene Nachprüfung und mit Lernabschnitt im neuen Jahrgang ist der Wechsel vollzogen")
	void testNichtVersetztVollzogen() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, false, false);
		assertThat(wiederholung.wechselVollzogen).isTrue();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	@Test
	@DisplayName("Steht der Schüler im Lernabschnitt des Einstiegs im bisherigen Jahrgang, entfällt die Wiederholung")
	void testVersetztEntfaellt() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, false, false);
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isTrue();
	}

	@Test
	@DisplayName("Hat der Versetzungslauf den Schüler noch nicht erfasst, entfällt die Wiederholung nicht")
	void testSchuelerNochImAltenAbschnitt() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2026, 2), false, false, false);
		assertThat(wiederholung.wechselFaellig).isTrue();
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	@Test
	@DisplayName("Die Vermerke V, VN, VV und VP bedeuten eine Versetzung, N, NP und FR nicht")
	void testIstVersetzt() {
		assertThat(GostSchuelerService.istVersetzt("V")).isTrue();
		assertThat(GostSchuelerService.istVersetzt("VN")).isTrue();
		assertThat(GostSchuelerService.istVersetzt("VV")).isTrue();
		assertThat(GostSchuelerService.istVersetzt("VP")).isTrue();
		assertThat(GostSchuelerService.istVersetzt("N")).isFalse();
		assertThat(GostSchuelerService.istVersetzt("NP")).isFalse();
		assertThat(GostSchuelerService.istVersetzt("FR")).isFalse();
		assertThat(GostSchuelerService.istVersetzt(null)).isFalse();
	}

	@Test
	@DisplayName("Versetzt, aber noch im Lernabschnitt des neuen Jahrgangs: Die Daten widersprechen sich, es wird nicht übernommen")
	void testVersetztNochImNeuenJahrgang() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, true, false);
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	@Test
	@DisplayName("Versetzt und im Lernabschnitt des bisherigen Jahrgangs: Die Wiederholung entfällt")
	void testVersetztImBisherigenJahrgang() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, true, false);
		assertThat(wiederholung.wechselEntfaellt).isTrue();
	}

	@Test
	@DisplayName("Nach dem Einstiegshalbjahr hält eine offene Nachprüfung den Wechsel nicht mehr auf")
	void testNachpruefungNurImEinstiegshalbjahr() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 2), erzeugeAbschnitt(2027, 2), true, false, false);
		assertThat(wiederholung.nachpruefungOffen).isFalse();
		assertThat(wiederholung.wechselVollzogen).isTrue();
	}

	@Test
	@DisplayName("Vor dem Einstiegshalbjahr der Schule ist nichts fällig, auch nicht bei gesetztem Vermerk NP")
	void testVorDemEinstieg() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2026, 2), erzeugeAbschnitt(2026, 2), true, false, false);
		assertThat(wiederholung.wechselFaellig).isFalse();
		assertThat(wiederholung.nachpruefungOffen).isFalse();
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	@Test
	@DisplayName("Abschluss, Abgang und Ehemalige bedeuten, dass der Schüler die Schule verlassen hat, aktiv nicht")
	void testIstAbgegangen() {
		assertThat(GostSchuelerService.istAbgegangen(8)).isTrue();
		assertThat(GostSchuelerService.istAbgegangen(9)).isTrue();
		assertThat(GostSchuelerService.istAbgegangen(10)).isTrue();
		assertThat(GostSchuelerService.istAbgegangen(2)).isFalse();
		assertThat(GostSchuelerService.istAbgegangen(-1)).isFalse();
	}

	@Test
	@DisplayName("Ein Abgänger ohne Lernabschnitt im neuen Jahrgang lässt die Wiederholung entfallen, auch ohne Lernabschnitt des Einstiegs")
	void testAbgaengerEntfaellt() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2026, 2), false, false, true);
		assertThat(wiederholung.wechselEntfaellt).isTrue();
		assertThat(wiederholung.wechselVollzogen).isFalse();
	}

	@Test
	@DisplayName("Ein Abgänger mit offener Nachprüfung lässt die Wiederholung ebenfalls entfallen")
	void testAbgaengerMitOffenerNachpruefung() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2026, 2), true, false, true);
		assertThat(wiederholung.nachpruefungOffen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isTrue();
	}

	@Test
	@DisplayName("Ein Abgänger lässt die Wiederholung auch vor dem Einstiegshalbjahr entfallen")
	void testAbgaengerVorDemEinstieg() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2026, 2), erzeugeAbschnitt(2026, 2), false, false, true);
		assertThat(wiederholung.wechselFaellig).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isTrue();
	}

	@Test
	@DisplayName("Gehört der Lernabschnitt eines Abgängers schon zum neuen Jahrgang, gilt der Wechsel als vollzogen")
	void testAbgaengerImNeuenJahrgang() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, false, true);
		assertThat(wiederholung.wechselEntfaellt).isFalse();
		assertThat(wiederholung.wechselVollzogen).isTrue();
	}

	@Test
	@DisplayName("Abschluss bei Widerspruch zwischen Vermerk und Lernabschnitt: 409 mit Hinweis auf den Widerspruch")
	void testAusgangWiderspruch() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, true, false);
		assertThatThrownBy(() -> GostSchuelerService.pruefeAusgangWiederholung(wiederholung))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.CONFLICT))
				.hasMessageContaining("Versetzungsvermerk");
	}

	@Test
	@DisplayName("Abschluss, bevor der Schüler im neuen Jahrgang steht: 409 mit Hinweis auf den neuen Jahrgang")
	void testAusgangNochNichtAngekommen() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2026, 2), false, false, false);
		assertThatThrownBy(() -> GostSchuelerService.pruefeAusgangWiederholung(wiederholung))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.CONFLICT))
				.hasMessageContaining("angekommen");
	}

	@Test
	@DisplayName("Abschluss bei offener Nachprüfung: 409 mit Hinweis auf die Nachprüfung")
	void testAusgangNachpruefungOffen() {
		final GostSchuelerWiederholung wiederholung = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(wiederholung, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), true, false, false);
		assertThatThrownBy(() -> GostSchuelerService.pruefeAusgangWiederholung(wiederholung))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.CONFLICT))
				.hasMessageContaining("Nachprüfung");
	}

	@Test
	@DisplayName("Abschluss bei vollzogenem oder entfallenem Wechsel ist möglich")
	void testAusgangFeststehend() {
		final GostSchuelerWiederholung vollzogen = erzeugeWiederholung(2030);
		GostSchuelerService.bestimmeStandWechsel(vollzogen, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, false, false);
		assertThatCode(() -> GostSchuelerService.pruefeAusgangWiederholung(vollzogen)).doesNotThrowAnyException();
		final GostSchuelerWiederholung entfaellt = erzeugeWiederholung(2029);
		GostSchuelerService.bestimmeStandWechsel(entfaellt, erzeugeAbschnitt(2027, 1), erzeugeAbschnitt(2027, 1), false, true, false);
		assertThatCode(() -> GostSchuelerService.pruefeAusgangWiederholung(entfaellt)).doesNotThrowAnyException();
	}

}
