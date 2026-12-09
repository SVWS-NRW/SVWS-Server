package de.svws_nrw.core.utils.benutzer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.data.benutzer.BenutzerDaten;
import de.svws_nrw.core.data.benutzer.BenutzergruppeDaten;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;

@DisplayName("BenutzerManager")
class BenutzerManagerTest {

	private static final long ID_BENUTZER = 42L;
	private static final long ID_GRUPPE = 3L;
	private static final BenutzerKompetenz ANSEHEN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN;
	private static final BenutzerKompetenz AENDERN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN;
	private static final long UNBEKANNTE_KOMPETENZ = 999_999L;

	@Nested
	@DisplayName("hatKompetenzDirekt")
	class HatKompetenzDirekt {

		@Test
		@DisplayName("Direkt zugeordnete Kompetenz")
		void hatKompetenzDirekt_direct_returnsTrue() {
			final var manager = createManager(List.of(ANSEHEN.daten.id), List.of(), false);

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isTrue();
		}

		@Test
		@DisplayName("Nur über eine Gruppe vererbte Kompetenz")
		void hatKompetenzDirekt_inheritedOnly_returnsFalse() {
			final var manager = createManager(List.of(), List.of(ANSEHEN.daten.id), false);

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isFalse();
		}

		@Test
		@DisplayName("Direkt zugeordnete und zusätzlich vererbte Kompetenz")
		void hatKompetenzDirekt_directAndInherited_returnsTrue() {
			final var manager = createManager(List.of(ANSEHEN.daten.id), List.of(ANSEHEN.daten.id), false);

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isTrue();
		}

		@Test
		@DisplayName("Nicht zugeordnete Kompetenz")
		void hatKompetenzDirekt_notAssigned_returnsFalse() {
			final var manager = createManager(List.of(), List.of(), false);

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isFalse();
		}

		@Test
		@DisplayName("Administrative Rechte führen nicht zu einer direkten Zuordnung")
		void hatKompetenzDirekt_admin_returnsFalse() {
			final var manager = createManager(List.of(), List.of(), true);

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isFalse();
		}

	}

	@Nested
	@DisplayName("addKompetenzenIfMissing")
	class AddKompetenzenIfMissing {

		@Test
		@DisplayName("Nicht direkt zugeordnete Kompetenzen werden direkt hinzugefügt")
		void addKompetenzenIfMissing_notAssigned_addsKompetenzen() {
			final var manager = createManager(List.of(), List.of(), false);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN.daten.id, AENDERN.daten.id));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN.daten.id, AENDERN.daten.id);
		}

		@Test
		@DisplayName("Nur vererbte Kompetenzen werden zusätzlich direkt hinzugefügt")
		void addKompetenzenIfMissing_inheritedOnly_addsKompetenzDirectly() {
			final var manager = createManager(List.of(), List.of(ANSEHEN.daten.id), false);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN.daten.id));

			assertThat(manager.hatKompetenzDirekt(ANSEHEN)).isTrue();
		}

		@Test
		@DisplayName("Bereits direkt zugeordnete Kompetenzen und unbekannte IDs werden übersprungen")
		void addKompetenzenIfMissing_assignedOrUnknown_skipsKompetenzen() {
			final var manager = createManager(List.of(ANSEHEN.daten.id), List.of(), false);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN.daten.id, UNBEKANNTE_KOMPETENZ));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN.daten.id);
		}

	}

	@Nested
	@DisplayName("removeKompetenzenIfPresent")
	class RemoveKompetenzenIfPresent {

		@Test
		@DisplayName("Direkt zugeordnete Kompetenzen werden entfernt")
		void removeKompetenzenIfPresent_assigned_removesKompetenzen() {
			final var manager = createManager(List.of(ANSEHEN.daten.id, AENDERN.daten.id), List.of(), false);

			manager.removeKompetenzenIfPresent(List.of(ANSEHEN.daten.id, AENDERN.daten.id));

			assertThat(manager.daten().kompetenzen).isEmpty();
		}

		@Test
		@DisplayName("Nur vererbte Kompetenzen und unbekannte IDs werden übersprungen")
		void removeKompetenzenIfPresent_inheritedOrUnknown_keepsInheritedKompetenz() {
			final var manager = createManager(List.of(), List.of(ANSEHEN.daten.id), false);

			manager.removeKompetenzenIfPresent(List.of(ANSEHEN.daten.id, UNBEKANNTE_KOMPETENZ));

			assertThat(manager.hatKompetenz(ANSEHEN)).isTrue();
		}

	}

	private static BenutzerManager createManager(final List<Long> kompetenzenDirekt, final List<Long> kompetenzenGruppe, final boolean istAdmin) {
		final var gruppe = new BenutzergruppeDaten();
		gruppe.id = ID_GRUPPE;
		gruppe.bezeichnung = "Sekretariat";
		gruppe.kompetenzen.addAll(kompetenzenGruppe);
		final var daten = new BenutzerDaten();
		daten.id = ID_BENUTZER;
		daten.istAdmin = istAdmin;
		daten.kompetenzen.addAll(kompetenzenDirekt);
		daten.gruppen.add(gruppe);
		return new BenutzerManager(daten);
	}

}
