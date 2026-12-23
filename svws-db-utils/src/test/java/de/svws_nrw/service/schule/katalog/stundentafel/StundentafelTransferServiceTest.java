package de.svws_nrw.service.schule.katalog.stundentafel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StundentafelTransferService")
class StundentafelTransferServiceTest {

	private static final long ID_ABSCHNITT = 3;
	private static final long ID_STUNDENTAFEL = 10;
	private static final long ID_KLASSE = 40;
	private static final long FACH_D = 100;
	private static final long FACH_M = 101;
	private static final long FACH_KU = 102;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private StundentafelRepository stundentafelRepository;

	@Mock
	private StundentafelFachRepository stundentafelFachRepository;

	@Mock
	private KlassenRepository klassenRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private SchuelerLeistungsdatenService leistungsdatenService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private StundentafelTransferService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new StundentafelTransferService(schuljahresabschnitteRepository, stundentafelRepository, stundentafelFachRepository,
				klassenRepository, lernabschnittRepository, leistungsdatenRepository, leistungsdatenService, benutzerKompetenzService);
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static StundentafelTransferRequest request(final Long... idsKlassen) {
		final var request = new StundentafelTransferRequest();
		request.idStundentafel = ID_STUNDENTAFEL;
		request.idsKlassen = new ArrayList<>(List.of(idsKlassen));
		return request;
	}

	private static DTOStundentafelFaecher createFach(final long id, final long idFach, final int sortierung, final boolean sichtbar) {
		final var f = new DTOStundentafelFaecher(id, ID_STUNDENTAFEL, idFach);
		f.Sortierung = sortierung;
		f.Sichtbar = sichtbar;
		f.KursartAllg = "PUK";
		f.WochenStd = 4;
		f.Lehrer_ID = 7L;
		f.EpochenUnterricht = true;
		f.Gewichtung = 2;
		return f;
	}

	private static DTOSchuelerLernabschnittsdaten createLernabschnitt(final long id, final long idSchueler, final int wechselNr) {
		final var la = new DTOSchuelerLernabschnittsdaten(id, idSchueler, ID_ABSCHNITT, false, false, 0);
		la.Klassen_ID = ID_KLASSE;
		la.WechselNr = wechselNr;
		return la;
	}

	private void stubBasics() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(klassenRepository.findListByIds(List.of(ID_KLASSE)))
				.thenReturn(List.of(new DTOKlassen(ID_KLASSE, ID_ABSCHNITT, "5a", false, false)));
	}

	private static void assertApiError(final Runnable call, final Status status) {
		assertThatThrownBy(call::run)
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
	}

	@Test
	@DisplayName("überträgt die sichtbaren Fächer und überspringt bereits vorhandene Fächer je Schüler")
	void transfersFaecher() {
		stubBasics();
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL)))
				.thenReturn(List.of(createFach(2, FACH_M, 2, true), createFach(1, FACH_D, 1, true), createFach(3, FACH_KU, 3, false)));
		// Schüler 501 hat Deutsch schon, Schüler 502 hat noch nichts
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT))
				.thenReturn(List.of(createLernabschnitt(51, 501, 0), createLernabschnitt(52, 502, 0)));
		when(leistungsdatenRepository.findListByLernabschnitt(any())).thenReturn(List.of(new DTOSchuelerLeistungsdaten(900, 51, FACH_D)));
		when(leistungsdatenService.createMultiple(any())).thenAnswer(i -> i.<List<?>>getArgument(0).stream().map(r -> new SchuelerLeistungsdaten()).toList());

		final StundentafelTransferResponse result = service.transfer(ID_ABSCHNITT, request(ID_KLASSE));

		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<SchuelerLeistungsdatenCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenService).createMultiple(captor.capture());
		final List<SchuelerLeistungsdatenCreateRequest> requests = captor.getValue();
		assertThat(requests).extracting(r -> r.lernabschnittID + ":" + r.fachID)
				.containsExactly("51:" + FACH_M, "52:" + FACH_D, "52:" + FACH_M);
		final SchuelerLeistungsdatenCreateRequest r = requests.get(0);
		assertThat(r.kursart).isEqualTo("PUK");
		assertThat(r.wochenstunden).isEqualTo(4);
		assertThat(r.lehrerID).isEqualTo(7L);
		assertThat(r.istEpochal).isTrue();
		assertThat(r.gewichtungAllgemeinbildend).isEqualTo(2);
		assertThat(r.kursID).isNull();
		assertThat(result.idsSchueler).containsExactly(501L, 502L);
		assertThat(result.idsSchuelerFachVorhanden).containsExactly(501L);
		assertThat(result.leistungsdaten).hasSize(3);
	}

	@Test
	@DisplayName("lädt die Lernabschnitte aller Klassen im Schuljahresabschnitt ohne Schüler mit Löschvermerk mit einer Abfrage")
	void lernabschnitteAllerKlassen() {
		final long idKlasse2 = 41;
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(klassenRepository.findListByIds(List.of(ID_KLASSE, idKlasse2))).thenReturn(List.of(new DTOKlassen(ID_KLASSE, ID_ABSCHNITT, "5a", false, false),
				new DTOKlassen(idKlasse2, ID_ABSCHNITT, "5b", false, false)));
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL))).thenReturn(List.of(createFach(1, FACH_D, 1, true)));
		final DTOSchuelerLernabschnittsdaten la2 = createLernabschnitt(52, 502, 0);
		la2.Klassen_ID = idKlasse2;
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE, idKlasse2), ID_ABSCHNITT))
				.thenReturn(List.of(la2, createLernabschnitt(51, 501, 0)));
		when(leistungsdatenService.createMultiple(any())).thenAnswer(i -> i.<List<?>>getArgument(0).stream().map(r -> new SchuelerLeistungsdaten()).toList());

		final StundentafelTransferResponse result = service.transfer(ID_ABSCHNITT, request(ID_KLASSE, idKlasse2));

		verify(lernabschnittRepository).findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE, idKlasse2), ID_ABSCHNITT);
		verify(lernabschnittRepository, never()).findListAktuellByKlassen(any());
		verify(lernabschnittRepository, never()).findListByKlasseAndSchuljahresabschnitt(anyLong(), anyLong());
		assertThat(result.idsSchueler).containsExactly(501L, 502L);
	}

	@ParameterizedTest(name = "{0} im Jahrgang {1} ergibt {2}")
	@CsvSource({ "GK, EF, GKM", "GK, Q1, GKM", "LK, Q1, LK1", "E, 08, E", "G, 08, G", "DK, 08, G", "PUK, 05, PUK", "PJK, Q1, PJK", ", 05," })
	@DisplayName("bestimmt die spezielle Kursart aus der allgemeinen Kursart wie beim Zuordnen eines Kurses, ohne ein Abiturfach zu setzen")
	void transfersKursart(final String kursartAllg, final String jahrgang, final String kursart) {
		stubBasics();
		final DTOStundentafelFaecher fach = createFach(1, FACH_D, 1, true);
		fach.KursartAllg = kursartAllg;
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL))).thenReturn(List.of(fach));
		final DTOSchuelerLernabschnittsdaten la = createLernabschnitt(51, 501, 0);
		la.ASDJahrgang = jahrgang;
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of(la));
		when(leistungsdatenService.createMultiple(any())).thenAnswer(i -> i.<List<?>>getArgument(0).stream().map(r -> new SchuelerLeistungsdaten()).toList());

		service.transfer(ID_ABSCHNITT, request(ID_KLASSE));

		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<SchuelerLeistungsdatenCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenService).createMultiple(captor.capture());
		assertThat(captor.getValue()).singleElement().satisfies(r -> {
			assertThat(r.kursart).isEqualTo(kursart);
			assertThat(r.abifach).isNull();
		});
	}

	@Test
	@DisplayName("legt nichts an, wenn alle Fächer bereits vorhanden sind")
	void nothingToCreate() {
		stubBasics();
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL))).thenReturn(List.of(createFach(1, FACH_D, 1, true)));
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of(createLernabschnitt(51, 501, 0)));
		when(leistungsdatenRepository.findListByLernabschnitt(any())).thenReturn(List.of(new DTOSchuelerLeistungsdaten(900, 51, FACH_D)));

		final StundentafelTransferResponse result = service.transfer(ID_ABSCHNITT, request(ID_KLASSE));

		verify(leistungsdatenService, never()).createMultiple(any());
		assertThat(result.idsSchuelerFachVorhanden).containsExactly(501L);
		assertThat(result.leistungsdaten).isEmpty();
	}

	@Test
	@DisplayName("ohne Kompetenz für eine Klasse liefert FORBIDDEN vor jedem Datenbankzugriff, auch wenn nichts anzulegen wäre")
	void forbiddenKlasse() {
		doThrow(new ApiOperationException(Status.FORBIDDEN)).when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);

		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.FORBIDDEN);

		verifyNoInteractions(schuljahresabschnitteRepository, stundentafelRepository, stundentafelFachRepository, klassenRepository,
				lernabschnittRepository, leistungsdatenRepository, leistungsdatenService);
	}

	@Test
	@DisplayName("Lernabschnitt: ohne Kompetenz für die Klasse des Lernabschnitts liefert FORBIDDEN, bevor die Fächer gelesen werden")
	void transferToLernabschnitt_forbiddenKlasse() {
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(lernabschnittRepository.findById(53L)).thenReturn(Optional.of(createLernabschnitt(53, 501, 0)));
		doThrow(new ApiOperationException(Status.FORBIDDEN)).when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);

		assertApiError(() -> service.transferToLernabschnitt(ID_STUNDENTAFEL, 53), Status.FORBIDDEN);

		verifyNoInteractions(schuljahresabschnitteRepository, stundentafelFachRepository, leistungsdatenRepository, leistungsdatenService);
	}

	@Test
	@DisplayName("ein sichtbares Fach mit zu vielen Wochenstunden liefert BAD_REQUEST, bevor Lernabschnitte gelesen oder Leistungsdaten angelegt werden")
	void wochenstundenAusserhalbDesWertebereichs() {
		stubBasics();
		final DTOStundentafelFaecher fach = createFach(1, FACH_D, 1, true);
		fach.WochenStd = 1000;
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL))).thenReturn(List.of(fach));

		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.BAD_REQUEST);

		verifyNoInteractions(lernabschnittRepository, leistungsdatenService);
	}

	@Test
	@DisplayName("Lernabschnitt: ein sichtbares Fach mit zu hoher Gewichtung liefert BAD_REQUEST, ein unsichtbares wird nicht geprüft")
	void transferToLernabschnitt_gewichtungAusserhalbDesWertebereichs() {
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(lernabschnittRepository.findById(53L)).thenReturn(Optional.of(createLernabschnitt(53, 501, 0)));
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		final DTOStundentafelFaecher unsichtbar = createFach(2, FACH_M, 2, false);
		unsichtbar.WochenStd = 1000;
		final DTOStundentafelFaecher fach = createFach(1, FACH_D, 1, true);
		fach.Gewichtung = 10;
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL))).thenReturn(List.of(fach, unsichtbar));

		assertThatThrownBy(() -> service.transferToLernabschnitt(ID_STUNDENTAFEL, 53))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
					assertThat(e.getMessage()).contains("Gewichtung").contains("ID 1 ").doesNotContain("ID 2 ");
				});
		verifyNoInteractions(leistungsdatenRepository, leistungsdatenService);
	}

	@Test
	@DisplayName("ohne Klassen liefert BAD_REQUEST")
	void withoutKlassen() {
		assertApiError(() -> service.transfer(ID_ABSCHNITT, request()), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("unbekannter Schuljahresabschnitt liefert NOT_FOUND")
	void unknownAbschnitt() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.empty());
		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("unbekannte Stundentafel liefert NOT_FOUND")
	void unknownStundentafel() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.empty());
		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("unbekannte Klasse liefert NOT_FOUND")
	void unknownKlasse() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(klassenRepository.findListByIds(List.of(ID_KLASSE))).thenReturn(List.of());
		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Klasse aus einem anderen Schuljahresabschnitt liefert BAD_REQUEST")
	void klasseOfOtherAbschnitt() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(klassenRepository.findListByIds(List.of(ID_KLASSE))).thenReturn(List.of(new DTOKlassen(ID_KLASSE, 99, "5a", false, false)));
		assertApiError(() -> service.transfer(ID_ABSCHNITT, request(ID_KLASSE)), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Lernabschnitt: überträgt die sichtbaren Fächer auch bei Wechselnummer ungleich 0 und überspringt vorhandene Fächer")
	void transferToLernabschnitt() {
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(lernabschnittRepository.findById(53L)).thenReturn(Optional.of(createLernabschnitt(53, 503, 1)));
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2026, 1)));
		when(stundentafelFachRepository.findListByStundentafeln(List.of(ID_STUNDENTAFEL)))
				.thenReturn(List.of(createFach(2, FACH_M, 2, true), createFach(1, FACH_D, 1, true), createFach(3, FACH_KU, 3, false)));
		when(leistungsdatenRepository.findListByLernabschnitt(List.of(53L))).thenReturn(List.of(new DTOSchuelerLeistungsdaten(900, 53, FACH_D)));
		when(leistungsdatenService.createMultiple(any())).thenAnswer(i -> i.<List<?>>getArgument(0).stream().map(r -> new SchuelerLeistungsdaten()).toList());

		final StundentafelTransferResponse result = service.transferToLernabschnitt(ID_STUNDENTAFEL, 53);

		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<SchuelerLeistungsdatenCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenService).createMultiple(captor.capture());
		assertThat(captor.getValue()).extracting(r -> r.lernabschnittID + ":" + r.fachID).containsExactly("53:" + FACH_M);
		assertThat(result.idsSchueler).containsExactly(503L);
		assertThat(result.idsSchuelerFachVorhanden).containsExactly(503L);
		assertThat(result.leistungsdaten).hasSize(1);
	}

	@Test
	@DisplayName("Lernabschnitt: unbekannte Stundentafel liefert NOT_FOUND")
	void transferToLernabschnitt_unknownStundentafel() {
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.empty());
		assertApiError(() -> service.transferToLernabschnitt(ID_STUNDENTAFEL, 53), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Lernabschnitt: unbekannter Lernabschnitt liefert NOT_FOUND")
	void transferToLernabschnitt_unknownLernabschnitt() {
		when(stundentafelRepository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(new DTOStundentafel(ID_STUNDENTAFEL, "Tafel")));
		when(lernabschnittRepository.findById(53L)).thenReturn(Optional.empty());
		assertApiError(() -> service.transferToLernabschnitt(ID_STUNDENTAFEL, 53), Status.NOT_FOUND);
		verify(leistungsdatenService, never()).createMultiple(any());
	}

}
