package de.svws_nrw.service.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;

/**
 * Tests für die Bestimmung des Hauptstandortes aus den Adressen einer Organisationseinheit.
 */
@DisplayName("Teste die Bestimmung des Hauptstandortes einer Organisationseinheit")
class SchuldateiOrganisationseinheitUtilsTest {

	private static SchuldateiOrganisationseinheitAdresse adresse(final int id, final String hauptstandort, final String bis) {
		final SchuldateiOrganisationseinheitAdresse a = new SchuldateiOrganisationseinheitAdresse();
		a.id = id;
		a.hauptstandortadresse = hauptstandort;
		a.gueltigbis = bis;
		return a;
	}

	@Test
	@DisplayName("Der Hauptstandort ist die gekennzeichnete Adresse, deren Gültigkeit am längsten währt")
	void testLongestValidity() {
		final var kurz = adresse(1, "1", "31.07.2020");
		final var lang = adresse(2, "1", "31.12.9999");
		final var teil = adresse(3, "0", "31.12.9999");

		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(kurz, lang, teil))).isSameAs(lang);
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(lang, kurz, teil))).isSameAs(lang);
	}

	@Test
	@DisplayName("Enden mehrere gekennzeichnete Adressen am selben Tag, gibt es keinen Hauptstandort, auch bei offenem Ende (null, leer)")
	void testAmbiguous() {
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(adresse(1, "1", "31.12.9999"), adresse(2, "1", "31.12.9999")))).isNull();
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(adresse(1, "1", null), adresse(2, "1", null)))).isNull();
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(adresse(1, "1", ""), adresse(2, "1", null)))).isNull();
	}

	@Test
	@DisplayName("Ein offenes Ende gilt als längste Gültigkeit")
	void testOpenEnd() {
		final var offen = adresse(1, "1", null);
		final var befristet = adresse(2, "1", "31.12.2099");

		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(befristet, offen))).isSameAs(offen);
	}

	@Test
	@DisplayName("Ohne gekennzeichnete Adresse oder bei einem fehlerhaften Datum gibt es keinen Hauptstandort")
	void testNone() {
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(adresse(1, "0", "31.12.9999")))).isNull();
		assertThat(SchuldateiOrganisationseinheitUtils.findHauptstandort(List.of(adresse(1, "1", "31.12.9999"), adresse(2, "1", "kaputt")))).isNull();
	}

}
