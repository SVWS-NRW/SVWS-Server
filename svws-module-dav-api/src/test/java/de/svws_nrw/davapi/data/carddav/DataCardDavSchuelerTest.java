package de.svws_nrw.davapi.data.carddav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;

/**
 * Tests für die Klasse {@link DataCardDavSchueler}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DataCardDavSchueler")
class DataCardDavSchuelerTest {

	private static final long ID_SCHULJAHRESABSCHNITT = 7L;
	private static final long ID_SCHUELER_1 = 42L;
	private static final long ID_SCHUELER_2 = 43L;
	private static final List<Long> IDS_SCHUELER = List.of(ID_SCHUELER_1, ID_SCHUELER_2);
	private static final long ID_TELEFONART_SICHTBAR = 1L;
	private static final long ID_TELEFONART_UNSICHTBAR = 2L;
	private static final long ID_TELEFONART_UNBEKANNT = 99L;
	private static final String BEZEICHNUNG_SICHTBAR = "Mobil";

	@Mock
	private DBEntityManager conn;

	@Mock
	private Benutzer user;

	private DataCardDavSchueler dataManager;

	@BeforeEach
	void setUp() {
		final var schuljahresabschnitt = new Schuljahresabschnitt();
		schuljahresabschnitt.id = ID_SCHULJAHRESABSCHNITT;
		schuljahresabschnitt.schuljahr = 2026;
		schuljahresabschnitt.abschnitt = 1;
		when(conn.getUser()).thenReturn(user);
		when(user.schuleGetAbschnittById(ID_SCHULJAHRESABSCHNITT)).thenReturn(schuljahresabschnitt);
		dataManager = new DataCardDavSchueler(conn, ID_SCHULJAHRESABSCHNITT);
	}

	@Nested
	@DisplayName("getMapTelefonnummernBySchuelerId")
	class GetMapTelefonnummernBySchuelerId {

		@BeforeEach
		void setUpTelefonarten() {
			final var sichtbar = createTelefonart(ID_TELEFONART_SICHTBAR, BEZEICHNUNG_SICHTBAR, true);
			final var unsichtbar = createTelefonart(ID_TELEFONART_UNSICHTBAR, "Fax", false);
			when(conn.queryAll(DTOTelefonArt.class)).thenReturn(List.of(sichtbar, unsichtbar));
		}

		@Test
		@DisplayName("Ordnet die sichtbaren Telefonnummern den Schülern zu und übernimmt die Bezeichnung der Telefonart als Typ")
		void getMapTelefonnummernBySchuelerId_visibleEntries_groupsBySchueler() {
			final var eintrag1 = createTelefoneintrag(1L, ID_SCHUELER_1, "0201 111");
			final var eintrag2 = createTelefoneintrag(2L, ID_SCHUELER_1, "0201 222");
			final var eintrag3 = createTelefoneintrag(3L, ID_SCHUELER_2, "0201 333");
			mockTelefoneintraege(List.of(eintrag1, eintrag2, eintrag3));

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER))
					.containsOnlyKeys(ID_SCHUELER_1, ID_SCHUELER_2)
					.hasEntrySatisfying(ID_SCHUELER_1, nummern -> assertThat(nummern)
							.extracting(t -> t.number, t -> t.type)
							.containsExactly(tuple("0201 111", BEZEICHNUNG_SICHTBAR), tuple("0201 222", BEZEICHNUNG_SICHTBAR)))
					.hasEntrySatisfying(ID_SCHUELER_2, nummern -> assertThat(nummern)
							.extracting(t -> t.number, t -> t.type)
							.containsExactly(tuple("0201 333", BEZEICHNUNG_SICHTBAR)));
		}

		@Test
		@DisplayName("Lässt gesperrte Telefoneinträge weg")
		void getMapTelefonnummernBySchuelerId_gesperrt_isExcluded() {
			final var eintrag = createTelefoneintrag(1L, ID_SCHUELER_1, "0201 111");
			eintrag.istGesperrt = true;
			mockTelefoneintraege(List.of(eintrag));

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("Lässt Telefoneinträge ohne Telefonnummer weg")
		void getMapTelefonnummernBySchuelerId_telefonnummerNull_isExcluded() {
			final var eintrag = createTelefoneintrag(1L, ID_SCHUELER_1, null);
			mockTelefoneintraege(List.of(eintrag));

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("Lässt Telefoneinträge mit unbekannter Telefonart weg")
		void getMapTelefonnummernBySchuelerId_telefonartUnknown_isExcluded() {
			final var eintrag = createTelefoneintrag(1L, ID_SCHUELER_1, "0201 111");
			eintrag.idTelefonArt = ID_TELEFONART_UNBEKANNT;
			mockTelefoneintraege(List.of(eintrag));

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("Lässt Telefoneinträge mit nicht sichtbarer Telefonart weg")
		void getMapTelefonnummernBySchuelerId_telefonartNotVisible_isExcluded() {
			final var eintrag = createTelefoneintrag(1L, ID_SCHUELER_1, "0201 111");
			eintrag.idTelefonArt = ID_TELEFONART_UNSICHTBAR;
			mockTelefoneintraege(List.of(eintrag));

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("Liefert eine leere Map, wenn keine Telefoneinträge vorhanden sind")
		void getMapTelefonnummernBySchuelerId_noEntries_returnsEmptyMap() {
			mockTelefoneintraege(List.of());

			assertThat(dataManager.getMapTelefonnummernBySchuelerId(IDS_SCHUELER)).isEmpty();
		}

	}

	private void mockTelefoneintraege(final List<DTOSchuelerTelefon> eintraege) {
		when(conn.queryList(DTOSchuelerTelefon.QUERY_LIST_BY_IDSCHUELER, DTOSchuelerTelefon.class, IDS_SCHUELER)).thenReturn(eintraege);
	}

	private static DTOTelefonArt createTelefonart(final long id, final String bezeichnung, final boolean sichtbar) {
		final var telefonart = new DTOTelefonArt(id, bezeichnung);
		telefonart.istSichtbar = sichtbar;
		return telefonart;
	}

	private static DTOSchuelerTelefon createTelefoneintrag(final long id, final long idSchueler, final String telefonnummer) {
		final var eintrag = new DTOSchuelerTelefon(id, idSchueler);
		eintrag.idTelefonArt = ID_TELEFONART_SICHTBAR;
		eintrag.telefonnummer = telefonnummer;
		eintrag.istGesperrt = false;
		return eintrag;
	}

}
