package de.svws_nrw.core.utils.unterricht;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.fach.FachDaten;
import de.svws_nrw.core.data.jahrgang.JahrgangsDaten;

/**
 * Testet die Hilfsmethoden für den Klassen- und Kursunterricht in {@link UnterrichtUtils}.
 */
@DisplayName("UnterrichtUtils")
class UnterrichtUtilsTest {

	private static final int SCHULJAHR = 2025;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private static Schueler createSchueler(final long id, final String nachname, final String vorname) {
		final Schueler schueler = new Schueler();
		schueler.id = id;
		schueler.nachname = nachname;
		schueler.vorname = vorname;
		return schueler;
	}

	private static JahrgangsDaten createJahrgang(final long id, final int sortierung, final Jahrgaenge statistikJahrgang) {
		final JahrgangsDaten jahrgang = new JahrgangsDaten();
		jahrgang.id = id;
		jahrgang.sortierung = sortierung;
		jahrgang.idJahrgangStatistik = (statistikJahrgang == null) ? null : statistikJahrgang.daten(SCHULJAHR).id;
		return jahrgang;
	}

	private static KursDaten createKurs(final long id, final int sortierung, final String kuerzel, final Long... idsJahrgaenge) {
		final KursDaten kurs = new KursDaten();
		kurs.id = id;
		kurs.sortierung = sortierung;
		kurs.kuerzel = kuerzel;
		kurs.idJahrgaenge.addAll(List.of(idsJahrgaenge));
		return kurs;
	}

	private static FachDaten createFach(final long id, final String kuerzelStatistik, final boolean istSichtbar, final int sortierung) {
		final FachDaten fach = new FachDaten();
		fach.id = id;
		fach.kuerzelStatistik = kuerzelStatistik;
		fach.istSichtbar = istSichtbar;
		fach.sortierung = sortierung;
		return fach;
	}

	@Test
	@DisplayName("comparatorSchueler | nach Nachname, Vorname und ID")
	void testComparatorSchueler() {
		final List<Schueler> schueler = new ArrayList<>(List.of(createSchueler(4, "Weber", "Anna"), createSchueler(3, "Abel", "Ben"),
				createSchueler(2, "Abel", "Anna"), createSchueler(1, "Abel", "Ben")));
		schueler.sort(UnterrichtUtils.comparatorSchueler);
		assertThat(schueler).extracting(s -> s.id).containsExactly(2L, 1L, 3L, 4L);
	}

	@Test
	@DisplayName("createComparatorKurse | nach Jahrgang, Sortierung, Kürzel und ID, ohne eindeutigen oder bekannten Jahrgang am Ende")
	void testCreateComparatorKurse() {
		final List<JahrgangsDaten> jahrgaenge = List.of(createJahrgang(1, 2, null), createJahrgang(2, 1, null));
		final List<KursDaten> kurse = new ArrayList<>(List.of(createKurs(1, 1, "A", 1L, 2L), createKurs(2, 2, "A"), createKurs(3, 3, "A", 9L),
				createKurs(4, 5, "B", 1L), createKurs(6, 5, "A", 1L), createKurs(5, 5, "A", 1L), createKurs(7, 9, "Z", 2L)));
		kurse.sort(UnterrichtUtils.createComparatorKurse(jahrgaenge));
		assertThat(kurse).extracting(k -> k.id).containsExactly(7L, 5L, 6L, 4L, 1L, 2L, 3L);
	}

	@Test
	@DisplayName("getFaecherUnterricht | nur sichtbare, an der Schulform zulässige Fächer nach ihrer Sortierung")
	void testGetFaecherUnterricht() {
		final List<FachDaten> faecher = List.of(createFach(1, "M", true, 2), createFach(2, "D", true, 1), createFach(3, "E", false, 3),
				createFach(4, "XYZ", true, 4), createFach(5, "SU", true, 0));
		assertThat(UnterrichtUtils.getFaecherUnterricht(faecher, SCHULJAHR, Schulform.GY)).extracting(f -> f.id).containsExactly(2L, 1L);
		assertThat(UnterrichtUtils.getFaecherUnterricht(faecher, SCHULJAHR, Schulform.G)).extracting(f -> f.id).contains(5L);
	}

	@Test
	@DisplayName("isOberstufe | nach dem Statistik-Jahrgang, ohne Angabe false")
	void testIsOberstufe() {
		assertThat(UnterrichtUtils.isOberstufe(createJahrgang(1, 1, Jahrgaenge.EF))).isTrue();
		assertThat(UnterrichtUtils.isOberstufe(createJahrgang(1, 1, Jahrgaenge.JAHRGANG_05))).isFalse();
		assertThat(UnterrichtUtils.isOberstufe(createJahrgang(1, 1, null))).isFalse();
		assertThat(UnterrichtUtils.isOberstufe(null)).isFalse();
	}

	@Test
	@DisplayName("getKursartenKlassenunterricht | in der Oberstufe nur deren Kursarten, sonst ohne diese")
	void testGetKursartenKlassenunterricht() {
		assertThat(UnterrichtUtils.getKursartenKlassenunterricht(createJahrgang(1, 1, Jahrgaenge.JAHRGANG_05), SCHULJAHR, Schulform.GY))
				.contains(ZulaessigeKursart.PUK).doesNotContain(ZulaessigeKursart.GKM);
		assertThat(UnterrichtUtils.getKursartenKlassenunterricht(createJahrgang(1, 1, Jahrgaenge.EF), SCHULJAHR, Schulform.GY))
				.contains(ZulaessigeKursart.GKM).doesNotContain(ZulaessigeKursart.PUK);
	}

	@Test
	@DisplayName("getKursartenKlassenunterricht | an Berufskollegs auch ohne Jahrgang mit den Kursarten der Oberstufe")
	void testGetKursartenKlassenunterrichtBerufskolleg() {
		assertThat(UnterrichtUtils.getKursartenKlassenunterricht(null, SCHULJAHR, Schulform.BK))
				.isEqualTo(ZulaessigeKursart.getListBySchuljahrAndSchulform(SCHULJAHR, Schulform.BK)).contains(ZulaessigeKursart.GKM);
	}

	@Test
	@DisplayName("getKursartStandard | PUK, in der Oberstufe keine")
	void testGetKursartStandard() {
		assertThat(UnterrichtUtils.getKursartStandard(createJahrgang(1, 1, Jahrgaenge.JAHRGANG_05), SCHULJAHR, Schulform.GY)).isEqualTo(ZulaessigeKursart.PUK);
		assertThat(UnterrichtUtils.getKursartStandard(createJahrgang(1, 1, Jahrgaenge.EF), SCHULJAHR, Schulform.GY)).isNull();
	}

	@ParameterizedTest
	@EnumSource(SchuelerStatus.class)
	@DisplayName("needsUnterricht und getHinweisStatus | nur Aktive und Externe benötigen Unterricht, bei den übrigen wird der Status genannt")
	void testStatus(final SchuelerStatus status) {
		final var eintrag = status.daten(SCHULJAHR);
		final boolean erwartet = (status == SchuelerStatus.AKTIV) || (status == SchuelerStatus.EXTERN);
		assertThat(UnterrichtUtils.needsUnterricht(eintrag.id)).isEqualTo(erwartet);
		assertThat(UnterrichtUtils.getHinweisStatus(eintrag.id, SCHULJAHR)).isEqualTo(erwartet ? null : eintrag.text);
	}

	@Test
	@DisplayName("needsUnterricht und getHinweisStatus | unbekannter Status")
	void testStatusUnbekannt() {
		assertThat(UnterrichtUtils.needsUnterricht(-1)).isFalse();
		assertThat(UnterrichtUtils.getHinweisStatus(-1, SCHULJAHR)).isEqualTo("Unbekannter Status");
	}

}
