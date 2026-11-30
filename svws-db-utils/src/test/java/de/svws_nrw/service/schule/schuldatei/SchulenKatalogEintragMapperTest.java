package de.svws_nrw.service.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.data.schule.DataKatalogSchulen;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;

/**
 * Tests für das Erstellen eines Eintrags des Schulen-Kataloges aus einer Organisationseinheit der Schuldatei.
 */
@DisplayName("Teste das Erstellen der Einträge des Schulen-Kataloges aus der Schuldatei")
class SchulenKatalogEintragMapperTest {

	/** Das Schuljahr, für das die Einträge des Kataloges bestimmt werden */
	private static final int SCHULJAHR = 2025;

	/** Die Organisationseinheiten der Schulen (Art 1) aus den Ressourcen je Schulnummer */
	private static Map<String, SchuldateiOrganisationseinheit> schulen;

	/** Der Katalog der Schulen aus der CSV-Datei (Schulverzeichnis, ein älterer Auszug) */
	private static Map<String, SchulenKatalogEintrag> csv;

	@BeforeAll
	static void load() throws IOException {
		schulen = new LinkedHashMap<>();
		for (final String oeJson : SchuldateiResources.readOrganisationseinheiten(1L)) {
			final SchuldateiOrganisationseinheit oe = SchuldateiReader.createObjectMapper().readValue(oeJson, SchuldateiOrganisationseinheit.class);
			schulen.put(oe.schulnummer, oe);
		}
		csv = new LinkedHashMap<>();
		DataKatalogSchulen.getKatalog().forEach(e -> csv.put(e.SchulNr, e));
	}

	private static SchulenKatalogEintrag map(final String schulnummer) {
		return SchulenKatalogEintragMapper.map(schulen.get(schulnummer), SCHULJAHR);
	}

	@Test
	@DisplayName("Die Schule 100000 wird mit Adresse, Schulform, Träger und Erreichbarkeiten übernommen")
	void testSchule100000() {
		final SchulenKatalogEintrag e = map("100000");

		assertThat(e.SchulNr).isEqualTo("100000");
		assertThat(e.ABez1).isEqualTo("Studienkolleg des Ökumenischen");
		assertThat(e.ABez3).isEqualTo("Studierende");
		assertThat(e.PLZ).isEqualTo("44799");
		assertThat(e.Ort).isEqualTo("Bochum");
		assertThat(e.Strasse).isEqualTo("Girondelle 80");
		assertThat(e.RegSchl).isEqualTo("911000");
		assertThat(e.KoRe).isEqualTo(378180.0);
		assertThat(e.KoHo).isEqualTo(5701853.0);
		assertThat(e.SF).isEqualTo("25");
		assertThat(e.Schulart).isEqualTo("K");
		assertThat(e.OeffPri).isEqualTo("2");
		assertThat(e.KurzBez).isEqualTo("Bochum, WBK KOL Studienkolleg");
		assertThat(e.SchBetrSchl).isEqualTo(6);
		assertThat(e.ArtDerTraegerschaft).isEqualTo("44");
		assertThat(e.SchultraegerNr).isEqualTo("10100");
		assertThat(e.Schulgliederung).isEqualTo("K02");
		assertThat(e.Telefon).isEqualTo("9388231");
		assertThat(e.TelVorw).isEqualTo("0234");
		assertThat(e.Email).isEqualTo("100000@schule.nrw.de");
		assertThat(e.URL).isEqualTo("https://www.studienkolleg-bochum.de");
	}

	@Test
	@DisplayName("Felder ohne Quelle in der Schuldatei sind null")
	void testFieldsWithoutSource() {
		final SchulenKatalogEintrag e = map("100000");

		assertThat(e.ModemVorw).isNull();
		assertThat(e.Modem).isNull();
		assertThat(e.Fachberater).isNull();
		assertThat(e.FachberHauptamtl).isNull();
		assertThat(e.TelNrDBSalt).isNull();
		assertThat(e.SMail).isNull();
		assertThat(e.RP).isNull();
		assertThat(e.CD).isNull();
		assertThat(e.SchBetrSchlDatum).isNull();
		assertThat(e.Bemerkung).isNull();
		assertThat(e.gueltigVon).isNull();
		assertThat(e.gueltigBis).isNull();
	}

	@Test
	@DisplayName("Kennzeichen ohne Merkmal in der Schuldatei haben wie in der CSV-Datei den Wert 0")
	void testFlagsDefault() {
		final SchulenKatalogEintrag e = map("100000");

		assertThat(e.Ganztagsbetrieb).isEqualTo("0");
		assertThat(e.Verbund).isEqualTo("0");
		assertThat(e.Bus).isEqualTo("0");
		assertThat(e.OGTS).isEqualTo("0");
		assertThat(e.SELB).isEqualTo("0");
		assertThat(e.SportImAbi).isEqualTo("0");
		assertThat(e.Tal).isEqualTo("0");
		assertThat(e.KonKop).isEqualTo("0");
		assertThat(e.Internat).isEqualTo("0");
		assertThat(e.Stift).isEqualTo(0);
		assertThat(e.InternatPlaetze).isEqualTo(0);
	}

	/**
	 * Bestimmt den Anteil der Schulen der CSV-Datei, bei denen der Wert eines Feldes mit dem Wert aus der Schuldatei übereinstimmt.
	 * Die CSV-Datei ist ein älterer Auszug, daher werden Abweichungen durch zwischenzeitliche Änderungen toleriert.
	 *
	 * @param getter   liefert den Wert eines Feldes
	 *
	 * @return der Anteil der übereinstimmenden Werte
	 */
	private static double agreement(final Function<SchulenKatalogEintrag, Object> getter) {
		int total = 0;
		int equal = 0;
		for (final SchulenKatalogEintrag old : csv.values()) {
			if (!schulen.containsKey(old.SchulNr)) {
				continue;
			}
			total++;
			if (Objects.equals(normalize(getter.apply(old)), normalize(getter.apply(map(old.SchulNr))))) {
				equal++;
			}
		}
		return (double) equal / total;
	}

	private static Object normalize(final Object value) {
		if (value instanceof final String s) {
			final String trimmed = s.trim();
			return trimmed.isEmpty() ? null : trimmed;
		}
		return value;
	}

	@Test
	@DisplayName("Die Felder stimmen für mindestens 95 % der Schulen der CSV-Datei mit der Schuldatei überein")
	void testAgreementWithCsv() {
		final Map<String, Function<SchulenKatalogEintrag, Object>> fields = new LinkedHashMap<>();
		fields.put("ABez1", e -> e.ABez1);
		fields.put("ABez2", e -> e.ABez2);
		fields.put("ABez3", e -> e.ABez3);
		fields.put("PLZ", e -> e.PLZ);
		fields.put("Ort", e -> e.Ort);
		fields.put("Strasse", e -> e.Strasse);
		fields.put("KoRe", e -> e.KoRe);
		fields.put("KoHo", e -> e.KoHo);
		fields.put("TelVorw", e -> e.TelVorw);
		fields.put("Telefon", e -> e.Telefon);
		fields.put("FaxVorw", e -> e.FaxVorw);
		fields.put("Fax", e -> e.Fax);
		fields.put("SF", e -> e.SF);
		fields.put("OeffPri", e -> e.OeffPri);
		fields.put("KurzBez", e -> e.KurzBez);
		fields.put("SchBetrSchl", e -> e.SchBetrSchl);
		fields.put("ArtDerTraegerschaft", e -> e.ArtDerTraegerschaft);
		fields.put("SchultraegerNr", e -> e.SchultraegerNr);
		fields.put("Schulgliederung", e -> e.Schulgliederung);
		fields.put("Schulart", e -> e.Schulart);
		fields.put("Ganztagsbetrieb", e -> e.Ganztagsbetrieb);
		fields.put("FSP", e -> e.FSP);
		fields.put("Verbund", e -> e.Verbund);
		fields.put("Bus", e -> e.Bus);
		fields.put("Email", e -> e.Email);
		fields.put("URL", e -> e.URL);
		fields.put("Stift", e -> e.Stift);
		fields.put("OGTS", e -> e.OGTS);
		fields.put("SELB", e -> e.SELB);
		fields.put("Internat", e -> e.Internat);
		fields.put("SportImAbi", e -> e.SportImAbi);
		fields.put("KonKop", e -> e.KonKop);
		for (final Map.Entry<String, Function<SchulenKatalogEintrag, Object>> field : fields.entrySet()) {
			assertThat(agreement(field.getValue())).as("Übereinstimmung des Feldes %s", field.getKey()).isGreaterThanOrEqualTo(0.95);
		}
	}

	@Test
	@DisplayName("Die Schulform ist wie in der CSV-Datei die Schulform der Schulstatistik (SchulformASD), z.B. 83 für eine Klinikschule")
	void testSchulformSchulstatistik() {
		assertThat(map("100057").SF).isEqualTo("83");
	}

	@Test
	@DisplayName("Die Schulform stimmt für nahezu alle Schulen der CSV-Datei überein, nicht nur für den größten Teil")
	void testSchulformAgreementWithCsv() {
		assertThat(agreement(e -> e.SF)).isGreaterThanOrEqualTo(0.99);
	}

	@Test
	@DisplayName("Der Regionalschlüssel stimmt ohne das führende Länderkennzeichen mit der CSV-Datei überein")
	void testRegSchl() {
		assertThat(agreement(e -> e.RegSchl)).isGreaterThanOrEqualTo(0.95);
	}

	@Test
	@DisplayName("Eine Schule ohne gültige Adresse im Schuljahr wird ohne Adressangaben übernommen")
	void testWithoutAddress() {
		final SchuldateiOrganisationseinheit oe = schulen.get("100000");
		final SchulenKatalogEintrag e = SchulenKatalogEintragMapper.map(oe, 1950);

		assertThat(e.SchulNr).isEqualTo("100000");
		assertThat(e.PLZ).isNull();
		assertThat(e.Ort).isNull();
		assertThat(e.KoRe).isEqualTo(0.0);
		assertThat(e.SF).isNull();
	}

	@Test
	@DisplayName("Aufgelöste Schulen sind im Schuljahr nicht aktiv, noch bestehende und künftig aufgelöste Schulen schon")
	void testIsActive() {
		final List<SchuldateiOrganisationseinheit> all = List.copyOf(schulen.values());
		final long active = all.stream().filter(oe -> SchulenKatalogEintragMapper.isActive(oe, SCHULJAHR)).count();

		assertThat(active).isBetween(5400L, 5500L);
		assertThat(SchulenKatalogEintragMapper.isActive(schulen.get("100000"), SCHULJAHR)).isTrue();
		assertThat(all.stream().filter(oe -> oe.aufloesung.endsWith("2019")).allMatch(oe -> !SchulenKatalogEintragMapper.isActive(oe, SCHULJAHR))).isTrue();
		assertThat(all.stream().filter(oe -> !oe.aufloesung.endsWith("9999") && !oe.aufloesung.endsWith("2019") && oe.aufloesung.compareTo("") != 0)
				.anyMatch(oe -> SchulenKatalogEintragMapper.isActive(oe, SCHULJAHR))).as("Schulen mit einer Auflösung nach dem Schuljahr").isTrue();
	}

	@Test
	@DisplayName("Eine Schule ohne Errichtungsdatum gilt als schon immer errichtet, ohne Auflösungsdatum als nicht aufgelöst")
	void testOffeneGrenzenDerSchule() {
		final SchuldateiOrganisationseinheit oe = new SchuldateiOrganisationseinheit();
		for (final String leer : new String[] { null, "", " " }) {
			oe.errichtung = leer;
			oe.aufloesung = leer;
			assertThat(SchulenKatalogEintragMapper.isActive(oe, SCHULJAHR)).as("Wert '" + leer + "'").isTrue();
		}
		oe.errichtung = "";
		oe.aufloesung = "31.07." + SCHULJAHR;
		assertThat(SchulenKatalogEintragMapper.isActive(oe, SCHULJAHR)).isFalse();
	}

}
