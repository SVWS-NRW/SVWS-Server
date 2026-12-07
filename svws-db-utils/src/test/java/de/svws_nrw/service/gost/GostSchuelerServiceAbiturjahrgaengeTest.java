package de.svws_nrw.service.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.gost.DTOGostSchuelerWiederholung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.gost.GostJahrgangsdatenRepository;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.gost.GostSchuelerRepository;
import de.svws_nrw.repo.gost.GostSchuelerWiederholungFachwahlenRepository;
import de.svws_nrw.repo.gost.GostSchuelerWiederholungRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, zu welchen Abiturjahrgängen ein Schüler gehört. Die Schule und alle Schüler stehen im Abschnitt 2026/27.1.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Tests für die Abiturjahrgänge der Schüler")
class GostSchuelerServiceAbiturjahrgaengeTest {

	private static final long ID_ABSCHNITT = 20L;
	private static final long ID_JAHRGANG_10 = 10L;
	private static final long ID_JAHRGANG_EF = 11L;
	private static final long ID_JAHRGANG_Q1 = 12L;
	private static final int STATUS_AKTIV = 2;
	private static final int STATUS_ABGANG = 9;

	private static final long ID_EF = 1L;
	private static final long ID_WECHSELT = 2L;
	private static final long ID_GEWECHSELT = 3L;
	private static final long ID_ENTFALLEN = 4L;
	private static final long ID_OHNE_LERNABSCHNITT = 5L;
	private static final long ID_OHNE_JAHRGANG = 6L;
	private static final long ID_UNBEKANNT = 99L;

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private Benutzer benutzer;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository schuelerLernabschnittRepository;

	@Mock
	private GostSchuelerRepository gostSchuelerRepository;

	@Mock
	private GostSchuelerFachbelegungenRepository gostSchuelerFachbelegungenRepository;

	@Mock
	private GostSchuelerWiederholungRepository gostSchuelerWiederholungRepository;

	@Mock
	private GostSchuelerWiederholungFachwahlenRepository gostSchuelerWiederholungFachwahlenRepository;

	@Mock
	private GostJahrgangsdatenRepository gostJahrgangsdatenRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private final Map<Long, DTOSchueler> schueler = new HashMap<>();
	private final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = new HashMap<>();
	private final Map<Long, DTOJahrgang> jahrgaenge = new HashMap<>();
	private final Map<Long, DTOGostSchuelerWiederholung> wiederholungen = new HashMap<>();

	private GostSchuelerService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = 2026;
		abschnitt.abschnitt = 1;
		when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.GY);
		when(benutzer.schuleGetSchuljahresabschnitt()).thenReturn(abschnitt);
		when(benutzer.schuleGetAbschnittById(ID_ABSCHNITT)).thenReturn(abschnitt);

		addJahrgang(ID_JAHRGANG_10, null);
		addJahrgang(ID_JAHRGANG_EF, "EF");
		addJahrgang(ID_JAHRGANG_Q1, "Q1");
		addSchueler(ID_EF, STATUS_AKTIV, ID_JAHRGANG_EF);
		addSchueler(ID_WECHSELT, STATUS_AKTIV, ID_JAHRGANG_Q1);
		addSchueler(ID_GEWECHSELT, STATUS_AKTIV, ID_JAHRGANG_EF);
		addSchueler(ID_ENTFALLEN, STATUS_ABGANG, ID_JAHRGANG_Q1);
		addSchueler(ID_OHNE_LERNABSCHNITT, STATUS_AKTIV, ID_JAHRGANG_EF);
		lernabschnitte.remove(ID_OHNE_LERNABSCHNITT);
		addSchueler(ID_OHNE_JAHRGANG, STATUS_AKTIV, ID_JAHRGANG_10);
		wiederholungen.put(ID_WECHSELT, new DTOGostSchuelerWiederholung(ID_WECHSELT, 2029, GostHalbjahr.Q12));
		wiederholungen.put(ID_GEWECHSELT, new DTOGostSchuelerWiederholung(ID_GEWECHSELT, 2029, GostHalbjahr.EF1));
		wiederholungen.put(ID_ENTFALLEN, new DTOGostSchuelerWiederholung(ID_ENTFALLEN, 2029, GostHalbjahr.Q12));

		when(schuelerRepository.findById(anyLong())).thenAnswer(i -> Optional.ofNullable(schueler.get(i.<Long>getArgument(0))));
		when(schuelerRepository.findMapByIds(anyCollection())).thenAnswer(i -> filter(schueler, i.getArgument(0)));
		when(schuelerLernabschnittRepository.findAktuellBySchuelerID(anyLong()))
				.thenAnswer(i -> Optional.ofNullable(lernabschnitte.get(i.<Long>getArgument(0))));
		when(schuelerLernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenAnswer(i -> filter(lernabschnitte, i.getArgument(0)));
		when(jahrgangRepository.findById(anyLong())).thenAnswer(i -> Optional.ofNullable(jahrgaenge.get(i.<Long>getArgument(0))));
		when(jahrgangRepository.findMapByIds(anyCollection())).thenAnswer(i -> filter(jahrgaenge, i.getArgument(0)));
		when(gostSchuelerWiederholungRepository.findMapByIds(anyCollection())).thenAnswer(i -> filter(wiederholungen, i.getArgument(0)));

		service = new GostSchuelerService(benutzerRepository, jahrgangRepository, schuelerRepository, schuelerLernabschnittRepository, gostSchuelerRepository,
				gostSchuelerFachbelegungenRepository, gostSchuelerWiederholungRepository, gostSchuelerWiederholungFachwahlenRepository,
				gostJahrgangsdatenRepository, benutzerKompetenzService, false);
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private void addJahrgang(final long id, final String asdJahrgang) {
		final var result = new DTOJahrgang(id);
		result.ASDJahrgang = asdJahrgang;
		jahrgaenge.put(id, result);
	}

	private void addSchueler(final long id, final int idStatus, final long idJahrgang) {
		final var dto = new DTOSchueler(id, "GU" + id, idStatus, false);
		dto.Schuljahresabschnitts_ID = ID_ABSCHNITT;
		schueler.put(id, dto);
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(100L + id, id, ID_ABSCHNITT, false, false, 0L);
		lernabschnitt.Jahrgang_ID = idJahrgang;
		lernabschnitte.put(id, lernabschnitt);
	}

	private static <T> Map<Long, T> filter(final Map<Long, T> map, final Collection<Long> ids) {
		return ids.stream().distinct().filter(map::containsKey).collect(Collectors.toMap(id -> id, map::get));
	}

	@Test
	@DisplayName("Ohne Wiederholung zählt nur der Jahrgang laut Lernabschnitt")
	void ohneWiederholung() {
		assertThat(service.getAbiturjahrgaenge(ID_EF)).containsExactly(2029);
	}

	@Test
	@DisplayName("Vor dem Wechsel zählen der Jahrgang laut Lernabschnitt und der Jahrgang der Wiederholung")
	void mitWiederholung() {
		assertThat(service.getAbiturjahrgaenge(ID_WECHSELT)).containsExactly(2028, 2029);
	}

	@Test
	@DisplayName("Nach dem Wechsel ist der Jahrgang nur einmal enthalten")
	void nachWechsel() {
		assertThat(service.getAbiturjahrgaenge(ID_GEWECHSELT)).containsExactly(2029);
	}

	@Test
	@DisplayName("Eine entfallene Wiederholung zählt nicht")
	void entfalleneWiederholung() {
		assertThat(service.getAbiturjahrgaenge(ID_ENTFALLEN)).containsExactly(2028);
	}

	@Test
	@DisplayName("Ohne Lernabschnitt oder Statistik-Jahrgang ist die Liste leer")
	void keinJahrgang() {
		assertThat(service.getAbiturjahrgaenge(ID_OHNE_LERNABSCHNITT)).isEmpty();
		assertThat(service.getAbiturjahrgaenge(ID_OHNE_JAHRGANG)).isEmpty();
	}

	@Test
	@DisplayName("Wirft 404, wenn der Schüler nicht existiert")
	void schuelerFehlt() {
		assertThatThrownBy(() -> service.getAbiturjahrgaenge(ID_UNBEKANNT))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getMapAbiturjahrgaenge | Bestimmt die Jahrgänge aller vorhandenen Schüler mit gemeinsamen Abfragen")
	void mehrere() {
		final var ids = List.of(ID_EF, ID_WECHSELT, ID_ENTFALLEN, ID_OHNE_LERNABSCHNITT, ID_UNBEKANNT);

		assertThat(service.getMapAbiturjahrgaenge(ids)).containsExactlyInAnyOrderEntriesOf(Map.of(
				ID_EF, List.of(2029),
				ID_WECHSELT, List.of(2028, 2029),
				ID_ENTFALLEN, List.of(2028),
				ID_OHNE_LERNABSCHNITT, List.of()));
		verify(schuelerLernabschnittRepository, times(1)).getMapAktuelleBySchuelerIDs(ids);
		verify(schuelerLernabschnittRepository, never()).findAktuellBySchuelerID(ID_EF);
		verify(schuelerRepository, never()).findById(anyLong());
	}

}
