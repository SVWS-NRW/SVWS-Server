package de.svws_nrw.data.benutzer;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.BiFunction;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;

/**
 * Gemeinsame Testdaten und Mock-Vorbereitungen für die Tests der Kompetenzzuordnung von Benutzern und Benutzergruppen.
 */
final class BenutzerKompetenzTestFixtures {

	/** Die ID der Kompetenz zum Ansehen der Schüler-Individualdaten */
	static final long ANSEHEN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;

	/** Die ID der Kompetenz zum Ändern der Schüler-Individualdaten */
	static final long AENDERN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN.daten.id;

	/** Die ID der Kompetenz zum Löschen von Schülern */
	static final long LOESCHEN = BenutzerKompetenz.SCHUELER_LOESCHEN.daten.id;

	/** Die ID einer Kompetenz ohne Abhängigkeit zum Ansehen der Schüler-Individualdaten */
	static final long ABITURJAHRGAENGE_VERWALTEN = BenutzerKompetenz.OBERSTUFE_ABITURJAHRGAENGE_VERWALTEN.daten.id;

	/** Eine ID, zu der keine Kompetenz existiert */
	static final long UNBEKANNTE_KOMPETENZ = 999_999L;

	/** Die ID der Kompetenz zum Ansehen der Schüler-Individualdaten und die IDs aller Kompetenzen, die sie implizit voraussetzen */
	static final List<Long> ANSEHEN_MIT_ABHAENGIGEN = List.of(
			ANSEHEN,
			AENDERN,
			LOESCHEN,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN.daten.id,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN.daten.id,
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN.daten.id);

	private static final long ID_SCHULJAHRESABSCHNITT = 7L;
	private static final int SCHULJAHR = 2025;

	private BenutzerKompetenzTestFixtures() {
		throw new IllegalStateException("Utility-Klasse darf nicht instanziiert werden.");
	}

	/**
	 * Hinterlegt im Mock der Datenbank-Verbindung die eigene Schule mit der Schulform und einen gültigen Schuljahresabschnitt.
	 *
	 * @param conn         der Mock der Datenbank-Verbindung
	 * @param schulform    die Schulform der Schule
	 */
	static void givenSchulform(final DBEntityManager conn, final Schulform schulform) {
		final var schule = new DTOEigeneSchule(1L, 1L, 3L, false, 1L, false, false, 1L, 0L);
		schule.SchulformNr = schulform.daten(SCHULJAHR).schluessel;
		schule.Schuljahresabschnitts_ID = ID_SCHULJAHRESABSCHNITT;
		when(conn.querySingle(DTOEigeneSchule.class)).thenReturn(schule);
		final var abschnitt = new DTOSchuljahresabschnitte(ID_SCHULJAHRESABSCHNITT, SCHULJAHR, 1);
		lenient().when(conn.queryByKey(DTOSchuljahresabschnitte.class, ID_SCHULJAHRESABSCHNITT)).thenReturn(abschnitt);
	}

	/**
	 * Hinterlegt im Mock der Datenbank-Verbindung die bereits gespeicherten Kompetenzzuordnungen.
	 *
	 * @param <T>              der Typ des Datenbank-DTOs für die Zuordnung einer Kompetenz
	 * @param conn             der Mock der Datenbank-Verbindung
	 * @param dtoClass         die Klasse des Datenbank-DTOs
	 * @param dtoFactory       erzeugt das DTO aus der ID des Inhabers und der ID der Kompetenz
	 * @param id               die ID des Benutzers bzw. der Benutzergruppe
	 * @param idsKompetenzen   die IDs der gespeicherten Kompetenzen
	 */
	static <T> void givenStoredKompetenzen(final DBEntityManager conn, final Class<T> dtoClass, final BiFunction<Long, Long, T> dtoFactory,
			final long id, final long... idsKompetenzen) {
		for (final long idKompetenz : idsKompetenzen) {
			final var dto = dtoFactory.apply(id, idKompetenz);
			lenient().when(conn.queryByKey(dtoClass, id, idKompetenz)).thenReturn(dto);
		}
	}

}
