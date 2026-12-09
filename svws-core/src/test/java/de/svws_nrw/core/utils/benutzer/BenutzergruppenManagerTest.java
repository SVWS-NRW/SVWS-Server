package de.svws_nrw.core.utils.benutzer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.data.benutzer.BenutzergruppeDaten;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;

@DisplayName("BenutzergruppenManager")
class BenutzergruppenManagerTest {

	private static final long ID_GRUPPE = 3L;
	private static final long ANSEHEN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;
	private static final long AENDERN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN.daten.id;
	private static final long UNBEKANNTE_KOMPETENZ = 999_999L;

	@Nested
	@DisplayName("addKompetenzenIfMissing")
	class AddKompetenzenIfMissing {

		@Test
		@DisplayName("Nicht zugeordnete Kompetenzen werden hinzugefügt")
		void addKompetenzenIfMissing_notAssigned_addsKompetenzen() {
			final var manager = createManager(List.of(), false);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN, AENDERN));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN, AENDERN);
		}

		@Test
		@DisplayName("Bereits zugeordnete Kompetenzen und unbekannte IDs werden übersprungen")
		void addKompetenzenIfMissing_assignedOrUnknown_skipsKompetenzen() {
			final var manager = createManager(List.of(ANSEHEN), false);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN, UNBEKANNTE_KOMPETENZ));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN);
		}

		@Test
		@DisplayName("Bei einer Admin-Gruppe werden die Kompetenzen trotzdem zugeordnet")
		void addKompetenzenIfMissing_admin_addsKompetenzen() {
			final var manager = createManager(List.of(), true);

			manager.addKompetenzenIfMissing(List.of(ANSEHEN));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN);
		}

	}

	@Nested
	@DisplayName("removeKompetenzenIfPresent")
	class RemoveKompetenzenIfPresent {

		@Test
		@DisplayName("Zugeordnete Kompetenzen werden entfernt")
		void removeKompetenzenIfPresent_assigned_removesKompetenzen() {
			final var manager = createManager(List.of(ANSEHEN, AENDERN), false);

			manager.removeKompetenzenIfPresent(List.of(ANSEHEN, AENDERN));

			assertThat(manager.daten().kompetenzen).isEmpty();
		}

		@Test
		@DisplayName("Nicht zugeordnete Kompetenzen und unbekannte IDs werden übersprungen")
		void removeKompetenzenIfPresent_notAssignedOrUnknown_skipsKompetenzen() {
			final var manager = createManager(List.of(ANSEHEN), false);

			manager.removeKompetenzenIfPresent(List.of(AENDERN, UNBEKANNTE_KOMPETENZ));

			assertThat(manager.daten().kompetenzen).containsExactly(ANSEHEN);
		}

	}

	private static BenutzergruppenManager createManager(final List<Long> kompetenzen, final boolean istAdmin) {
		final var daten = new BenutzergruppeDaten();
		daten.id = ID_GRUPPE;
		daten.bezeichnung = "Sekretariat";
		daten.istAdmin = istAdmin;
		daten.kompetenzen.addAll(kompetenzen);
		return new BenutzergruppenManager(daten);
	}

}
