package de.svws_nrw.mapper.schulwechsel.erfolgreiche_bewerbung;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.mapping.XSchuleAnschriftData;
import de.svws_nrw.mapping.XSchuleSchuelerData;
import de.svws_nrw.service.schueler.create.SchuelerCreateRequest;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenPatchRequest;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.NeuaufnahmeTarget;

/**
 * Tests für den {@link SchulwechselSchuelerRequestAssembler}.
 */
@DisplayName("SchulwechselSchuelerRequestAssembler")
class SchulwechselSchuelerRequestAssemblerTest {

	private static final NeuaufnahmeTarget TARGET = new NeuaufnahmeTarget(42L, 2026, 7L);

	private static XSchuleSchuelerData data(final String vorname, final String alleVornamen, final String rufname, final String geburtsort,
			final String strasse, final String hausnummer) {
		return new XSchuleSchuelerData("Mustermann", vorname, alleVornamen, rufname, 3, "2015-08-17", geburtsort,
				new XSchuleAnschriftData(strasse, hausnummer, "50667", "Köln"));
	}

	private static XSchuleSchuelerData dataWithAnschrift(final String geburtsort, final String strasse, final String hausnummer) {
		return data("Anna", "Anna", null, geburtsort, strasse, hausnummer);
	}

	@Test
	@DisplayName("toCreateRequest: übernimmt alle Felder, Klasse und Religion bleiben null")
	void toCreateRequest_example() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna", null, "Geburtsort", "Weg", "1"), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.nachname, x -> x.vorname, x -> x.alleVornamen, x -> x.geschlecht, x -> x.geburtsdatum, x -> x.status, x -> x.idSchuljahresabschnitt, x -> x.idJahrgang, x -> x.idKlasse, x -> x.idReligion, x -> x.anmeldedatum, x -> x.aufnahmedatum, x -> x.beginnBildungsgang, x -> x.dauerBildungsgang, x -> x.idGrundschuleEinschulungsart)
				.containsExactly("Mustermann", "Anna", null, 3, "2015-08-17", 6, 42L, 7L, null, null, null, null, null, null, null);
	}

	@Test
	@DisplayName("toCreateRequest: ohne Jahrgang bleibt idJahrgang null")
	void toCreateRequest_withoutJahrgang() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna", null, null, null, null),
				new NeuaufnahmeTarget(42L, 2026, null), 6);

		assertThat(request)
				.extracting(x -> x.idJahrgang, x -> x.idSchuljahresabschnitt)
				.containsExactly(null, 42L);
	}

	@Test
	@DisplayName("toCreateRequest: der Rufname wird als Vorname übernommen")
	void toCreateRequest_withRufname_usesRufnameAsVorname() {
		final SchuelerCreateRequest withRufname = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna Maria", "Maria", null, null, null), TARGET, 6);
		assertThat(withRufname)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Maria", "Anna Maria");

		final SchuelerCreateRequest withoutRufname = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna Maria", null, null, null, null), TARGET, 6);
		assertThat(withoutRufname)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Anna", "Anna Maria");
	}

	@Test
	@DisplayName("toCreateRequest: bei nur einem Vornamen bleibt alleVornamen null")
	void toCreateRequest_singleVorname_alleVornamenNull() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Lena", "Lena", null, null, null, null), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Lena", null);
	}

	@Test
	@DisplayName("toCreateRequest: bei mehreren Vornamen wird alleVornamen gesetzt")
	void toCreateRequest_multipleVornamen_alleVornamenSet() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna Maria", null, null, null, null), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Anna", "Anna Maria");
	}

	@Test
	@DisplayName("toCreateRequest: Rufname aus mehreren Vornamen, alleVornamen wird gesetzt")
	void toCreateRequest_rufnameOfMultipleVornamen_alleVornamenSet() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna Maria", "Maria", null, null, null), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Maria", "Anna Maria");
	}

	@Test
	@DisplayName("toCreateRequest: Rufname gleich dem einzigen Vornamen, alleVornamen bleibt null")
	void toCreateRequest_rufnameEqualsOnlyVorname_alleVornamenNull() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Maria", "Maria", "Maria", null, null, null), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Maria", null);
	}

	@Test
	@DisplayName("toCreateRequest: Rufname nicht Teil der Vornamen, alleVornamen bleibt erhalten")
	void toCreateRequest_rufnameNotPartOfNames_alleVornamenKept() {
		final SchuelerCreateRequest request = SchulwechselSchuelerRequestAssembler.toCreateRequest(data("Anna", "Anna", "Maria", null, null, null), TARGET, 6);

		assertThat(request)
				.extracting(x -> x.vorname, x -> x.alleVornamen)
				.containsExactly("Maria", "Anna");
	}

	@Test
	@DisplayName("toPatchRequest: Straße, Hausnummer, Zusatz, Geburtsort und Wohnort werden übernommen")
	void toPatchRequest_example() {
		final Optional<SchuelerStammdatenPatchRequest> result =
				SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift("Geburtsort", "Friedhofstraße", "0b"), 4711L);

		assertThat(result).isPresent();
		final SchuelerStammdatenPatchRequest request = result.get();
		assertThat(request)
				.extracting(x -> x.strassenname, x -> x.hausnummer, x -> x.hausnummerZusatz, x -> x.geburtsort, x -> x.wohnortID)
				.containsExactly(JsonNullable.of("Friedhofstraße"), JsonNullable.of("0"), JsonNullable.of("b"), JsonNullable.of("Geburtsort"), JsonNullable.of(4711L));
	}

	@Test
	@DisplayName("toPatchRequest: Hausnummernbereich wird in Straße und Hausnummer aufgeteilt")
	void toPatchRequest_hausnummerRange() {
		final Optional<SchuelerStammdatenPatchRequest> result = SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift(null, "Weg", "12-14"), null);

		assertThat(result).isPresent();
		final SchuelerStammdatenPatchRequest request = result.get();
		assertThat(request)
				.extracting(x -> x.strassenname, x -> x.hausnummer, x -> x.hausnummerZusatz)
				.containsExactly(JsonNullable.of("Weg"), JsonNullable.of("12-14"), JsonNullable.undefined());
	}

	@Test
	@DisplayName("toPatchRequest: ein beim Kürzen auf 55 Zeichen entstandenes Leerzeichen am Ende wird entfernt")
	void toPatchRequest_longStrassenname_noTrailingWhitespace() {
		final String firstWord = "a".repeat(54);
		final String strasse = firstWord + " Straße";

		final Optional<SchuelerStammdatenPatchRequest> result = SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift(null, strasse, null), null);

		assertThat(result).get()
				.extracting(r -> r.strassenname, r -> r.hausnummer, r -> r.hausnummerZusatz)
				.containsExactly(JsonNullable.of(firstWord), JsonNullable.undefined(), JsonNullable.undefined());
	}

	@Test
	@DisplayName("toPatchRequest: ohne Hausnummer wird nur die Straße gesetzt")
	void toPatchRequest_withoutHausnummer() {
		final Optional<SchuelerStammdatenPatchRequest> result = SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift(null, "Friedhofstraße", null), null);

		assertThat(result).get()
				.extracting(r -> r.strassenname, r -> r.hausnummer, r -> r.hausnummerZusatz, r -> r.geburtsort, r -> r.wohnortID)
				.containsExactly(JsonNullable.of("Friedhofstraße"), JsonNullable.undefined(), JsonNullable.undefined(),
						JsonNullable.undefined(), JsonNullable.undefined());
	}

	@Test
	@DisplayName("toPatchRequest: ohne Straße bleiben die Straßenfelder undefined, auch wenn eine Hausnummer vorliegt")
	void toPatchRequest_withoutStrasse() {
		final Optional<SchuelerStammdatenPatchRequest> result = SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift("Geburtsort", null, "5"), null);

		assertThat(result).get()
				.extracting(r -> r.strassenname, r -> r.hausnummer, r -> r.hausnummerZusatz, r -> r.geburtsort)
				.containsExactly(JsonNullable.undefined(), JsonNullable.undefined(), JsonNullable.undefined(), JsonNullable.of("Geburtsort"));
	}

	@Test
	@DisplayName("toPatchRequest: ohne Wohnort bleibt wohnortID undefined")
	void toPatchRequest_withoutWohnort() {
		final Optional<SchuelerStammdatenPatchRequest> result = SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift("Geburtsort", "Weg", "1"), null);

		assertThat(result).get()
				.extracting(r -> r.wohnortID, r -> r.strassenname, r -> r.hausnummer)
				.containsExactly(JsonNullable.undefined(), JsonNullable.of("Weg"), JsonNullable.of("1"));
	}

	@Test
	@DisplayName("toPatchRequest: ohne Geburtsort, Straße und Wohnort ist das Ergebnis leer")
	void toPatchRequest_nothingToSet_returnsEmpty() {
		assertThat(SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift(null, null, null), null)).isEmpty();
	}

	@Test
	@DisplayName("toPatchRequest: Straße und Hausnummer werden neu aufgeteilt")
	void toPatchRequest_splitsStrasseAndHausnummer() {
		final Optional<SchuelerStammdatenPatchRequest> result =
				SchulwechselSchuelerRequestAssembler.toPatchRequest(dataWithAnschrift("Köln", "Friedhofstraße", "0b"), null);

		assertThat(result).isPresent();
		final SchuelerStammdatenPatchRequest request = result.get();
		assertThat(request)
				.extracting(x -> x.geburtsort, x -> x.strassenname, x -> x.hausnummer, x -> x.hausnummerZusatz)
				.containsExactly(JsonNullable.of("Köln"), JsonNullable.of("Friedhofstraße"), JsonNullable.of("0"), JsonNullable.of("b"));
	}

}
