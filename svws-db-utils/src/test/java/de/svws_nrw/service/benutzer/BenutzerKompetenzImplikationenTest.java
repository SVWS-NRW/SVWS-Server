package de.svws_nrw.service.benutzer;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BenutzerKompetenzImplikationen")
class BenutzerKompetenzImplikationenTest {

	private static final long ANSEHEN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;
	private static final long AENDERN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN.daten.id;
	private static final long LOESCHEN = BenutzerKompetenz.SCHUELER_LOESCHEN.daten.id;
	private static final long LEISTUNGSDATEN_ANSEHEN = BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN.daten.id;
	private static final long UNBEKANNT = 999_999L;
	private static final List<Long> ANSEHEN_MIT_ABHAENGIGEN = List.of(
			ANSEHEN,
			AENDERN,
			LOESCHEN,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN.daten.id,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN.daten.id,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN.daten.id);

	@Nested
	@DisplayName("withPrerequisites")
	class WithPrerequisites {

		@ParameterizedTest
		@EnumSource(value = BenutzerKompetenz.class, names = { "SCHUELER_INDIVIDUALDATEN_AENDERN", "SCHUELER_LOESCHEN",
				"SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN", "SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN",
				"SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN" })
		@DisplayName("Ändern- und Löschen-Rechte der Schüler-Individualdaten setzen Ansehen voraus")
		void withPrerequisites_schuelerIndividualdatenAendernOderLoeschen_addsAnsehen(final BenutzerKompetenz kompetenz) {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of(kompetenz.daten.id));

			assertThat(result).containsExactly(ANSEHEN, kompetenz.daten.id);
		}

		@Test
		@DisplayName("Ansehen hat keine Voraussetzungen")
		void withPrerequisites_ansehen_returnsAnsehenOnly() {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of(ANSEHEN));

			assertThat(result).containsExactly(ANSEHEN);
		}

		@Test
		@DisplayName("Kompetenzen ohne Regel bleiben unverändert")
		void withPrerequisites_kompetenzWithoutRule_returnsInputOnly() {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of(LEISTUNGSDATEN_ANSEHEN));

			assertThat(result).containsExactly(LEISTUNGSDATEN_ANSEHEN);
		}

		@Test
		@DisplayName("Gemischte Eingabe mit Duplikaten wird sortiert und ohne Duplikate geliefert")
		void withPrerequisites_mixedInputWithDuplicates_returnsSortedDistinct() {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of(LOESCHEN, AENDERN, ANSEHEN, AENDERN));

			assertThat(result).containsExactly(ANSEHEN, AENDERN, LOESCHEN);
		}

		@Test
		@DisplayName("Leere Eingabe liefert eine leere Liste")
		void withPrerequisites_emptyInput_returnsEmptyList() {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of());

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Unbekannte Kompetenz-IDs werden ohne Ergänzung durchgereicht")
		void withPrerequisites_unknownId_returnsInputOnly() {
			final var result = BenutzerKompetenzImplikationen.withPrerequisites(List.of(UNBEKANNT));

			assertThat(result).containsExactly(UNBEKANNT);
		}

	}

	@Nested
	@DisplayName("withDependents")
	class WithDependents {

		@Test
		@DisplayName("Ansehen der Schüler-Individualdaten zieht alle Ändern- und Löschen-Rechte nach sich")
		void withDependents_ansehen_addsAllDependentKompetenzen() {
			final var result = BenutzerKompetenzImplikationen.withDependents(List.of(ANSEHEN));

			assertThat(result).isEqualTo(ANSEHEN_MIT_ABHAENGIGEN);
		}

		@Test
		@DisplayName("Von Ändern hängen keine Kompetenzen ab")
		void withDependents_aendern_returnsAendernOnly() {
			final var result = BenutzerKompetenzImplikationen.withDependents(List.of(AENDERN));

			assertThat(result).containsExactly(AENDERN);
		}

		@Test
		@DisplayName("Leere Eingabe liefert eine leere Liste")
		void withDependents_emptyInput_returnsEmptyList() {
			final var result = BenutzerKompetenzImplikationen.withDependents(List.of());

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Unbekannte Kompetenz-IDs werden ohne Ergänzung durchgereicht")
		void withDependents_unknownId_returnsInputOnly() {
			final var result = BenutzerKompetenzImplikationen.withDependents(List.of(UNBEKANNT));

			assertThat(result).containsExactly(UNBEKANNT);
		}

	}

}
