package de.svws_nrw.service.schule.katalog.stundentafel;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.stundentafel.StundentafelMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StundentafelService")
class StundentafelServiceTest {

	private static final long ID_JAHRGANG = 5;
	private static final long ID_FACHKLASSE = 7;
	private static final long ID_STUNDENTAFEL = 10;
	private static final long ID_FACH = 20;
	private static final long ID_LEHRER = 30;
	private static final int SCHULJAHR = 2025;
	private static final Schulform SCHULFORM = Schulform.GE;

	@Mock
	private StundentafelRepository repository;

	@Mock
	private StundentafelFachRepository fachRepository;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private FachklasseRepository fachklasseRepository;

	@Mock
	private FachRepository faecherRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	private StundentafelService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new StundentafelService(repository, fachRepository, jahrgangRepository, fachklasseRepository, faecherRepository, lehrerRepository,
				eigeneSchuleService, StundentafelMapper.INSTANCE);
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static DTOJahrgang createJahrgang() {
		final DTOJahrgang j = new DTOJahrgang(ID_JAHRGANG);
		j.ASDJahrgang = "05";
		j.GliederungKuerzel = "R02";
		return j;
	}

	private static DTOStundentafel createStundentafel(final long id, final int sortierung) {
		final DTOStundentafel t = new DTOStundentafel(id, "Tafel " + id);
		t.Jahrgang_ID = ID_JAHRGANG;
		t.Sortierung = sortierung;
		return t;
	}

	private static DTOStundentafel createAllgemeineStundentafel(final long id, final String sgl) {
		final DTOStundentafel t = new DTOStundentafel(id, "Tafel " + id);
		t.SGL = sgl;
		return t;
	}

	private static long idSchulgliederung(final Schulgliederung gliederung) {
		return gliederung.daten(SCHULJAHR).id;
	}

	private void stubSchule() {
		when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
		when(eigeneSchuleService.getSchulform()).thenReturn(SCHULFORM);
	}

	private static DTOStundentafelFaecher createFach(final long id, final long idStundentafel, final long idFach, final int sortierung) {
		final DTOStundentafelFaecher f = new DTOStundentafelFaecher(id, idStundentafel, idFach);
		f.Sortierung = sortierung;
		return f;
	}

	private static void assertApiError(final Runnable call, final Status status) {
		assertThatThrownBy(call::run)
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
	}

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("sortiert Stundentafeln und Fächer nach Sortierung und ID und ordnet die Fächer zu")
		void sortsAndAssignsFaecher() {
			stubSchule();
			when(repository.getAll()).thenReturn(List.of(createStundentafel(12, 2), createStundentafel(11, 1), createStundentafel(10, 1)));
			when(fachRepository.getAll()).thenReturn(List.of(createFach(3, 11, 100, 2), createFach(2, 11, 101, 1), createFach(1, 10, 102, 1)));

			final List<Stundentafel> result = service.getAll();

			assertThat(result).extracting(t -> t.id).containsExactly(10L, 11L, 12L);
			assertThat(result.get(0).faecher).extracting(f -> f.id).containsExactly(1L);
			assertThat(result.get(1).faecher).extracting(f -> f.id).containsExactly(2L, 3L);
			assertThat(result.get(2).faecher).isEmpty();
		}

		@Test
		@DisplayName("liefert allgemeine Stundentafeln ohne Jahrgang, ohne Schulgliederung passen sie zu allen Schulgliederungen")
		void allgemeineStundentafeln() {
			when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			final Schulgliederung gliederung = Schulgliederung.getDefault(SCHULFORM);
			when(repository.getAll()).thenReturn(List.of(createAllgemeineStundentafel(1, null),
					createAllgemeineStundentafel(2, gliederung.daten(SCHULJAHR).kuerzel)));
			when(fachRepository.getAll()).thenReturn(List.of());

			final List<Stundentafel> result = service.getAll();

			assertThat(result).extracting(t -> t.idJahrgang).containsExactly(null, null);
			assertThat(result).extracting(t -> t.idSchulgliederung).containsExactly(null, idSchulgliederung(gliederung));
		}

		@Test
		@DisplayName("eine ausgelaufene Schulgliederung behält die ID ihres letzten Historieneintrags und passt nicht zu allen Schulgliederungen")
		void ausgelaufeneSchulgliederung() {
			when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			final Schulgliederung gliederung = Schulgliederung.data().getWertByKuerzel("GGY");
			when(repository.getAll()).thenReturn(List.of(createAllgemeineStundentafel(1, "GGY")));
			when(fachRepository.getAll()).thenReturn(List.of());

			final List<Stundentafel> result = service.getAll();

			assertThat(gliederung.daten(SCHULJAHR)).isNull();
			assertThat(result.get(0).idSchulgliederung).isEqualTo(gliederung.historie().getLast().id);
		}

		@Test
		@DisplayName("eine unbekannte Schulgliederung wird auf -1 abgebildet und passt nicht zu allen Schulgliederungen")
		void unbekannteSchulgliederung() {
			when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			when(repository.getAll()).thenReturn(List.of(createAllgemeineStundentafel(1, "XYZ")));
			when(fachRepository.getAll()).thenReturn(List.of());

			final List<Stundentafel> result = service.getAll();

			assertThat(result.get(0).idSchulgliederung).isEqualTo(-1L);
		}

		@Test
		@DisplayName("eine Stundentafel eines Jahrgangs ohne Schulgliederung erhält wie der Jahrgang die Standard-Schulgliederung der Schulform")
		void jahrgangOhneSchulgliederung() {
			stubSchule();
			when(repository.getAll()).thenReturn(List.of(createStundentafel(1, 1)));
			when(fachRepository.getAll()).thenReturn(List.of());

			final List<Stundentafel> result = service.getAll();

			assertThat(result.get(0).idSchulgliederung).isEqualTo(idSchulgliederung(Schulgliederung.getDefault(SCHULFORM)));
		}

		@Test
		@DisplayName("bestimmt Schuljahr und Schulform der Schule nur einmal und nicht je Stundentafel")
		void schuleNurEinmal() {
			stubSchule();
			when(repository.getAll()).thenReturn(List.of(createStundentafel(1, 1), createStundentafel(2, 2), createAllgemeineStundentafel(3, "A01")));
			when(fachRepository.getAll()).thenReturn(List.of());

			service.getAll();

			verify(eigeneSchuleService, times(1)).getSchuljahr();
			verify(eigeneSchuleService, times(1)).getSchulform();
		}

	}

	@Nested
	@DisplayName("create mit Fächern")
	class CreateWithFaecher {

		private static StundentafelFachCreateRequest fach(final long idFach, final String kursartAllg, final Long idLehrer, final int sortierung) {
			final var fach = new StundentafelFachCreateRequest();
			fach.idFach = idFach;
			fach.kursartAllg = kursartAllg;
			fach.idLehrer = idLehrer;
			fach.wochenstunden = 4;
			fach.sortierung = sortierung;
			return fach;
		}

		private StundentafelCreateRequest request(final StundentafelFachCreateRequest... faecher) {
			final var request = new StundentafelCreateRequest();
			request.bezeichnung = "Aus Unterricht 05A";
			request.faecher = List.of(faecher);
			return request;
		}

		@BeforeEach
		void setUp() {
			lenient().when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(SCHULFORM);
			lenient().when(faecherRepository.findMapByIds(anyCollection())).thenReturn(Map.of(ID_FACH, new DTOFach(ID_FACH, false), ID_FACH + 1,
					new DTOFach(ID_FACH + 1, false)));
			lenient().when(lehrerRepository.existsByIds(Set.of(ID_LEHRER))).thenReturn(Set.of(ID_LEHRER));
			lenient().when(repository.create(any(DTOStundentafel.class))).thenAnswer(i -> {
				final DTOStundentafel entity = i.getArgument(0);
				entity.ID = ID_STUNDENTAFEL;
				return entity;
			});
			lenient().when(fachRepository.create(ArgumentMatchers.<List<DTOStundentafelFaecher>>any())).thenAnswer(i -> i.getArgument(0));
		}

		private void assertNothingCreated(final StundentafelCreateRequest request) {
			assertApiError(() -> service.create(request), Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOStundentafel.class));
			verify(fachRepository, never()).create(ArgumentMatchers.<List<DTOStundentafelFaecher>>any());
		}

		@Test
		@DisplayName("legt die Fächer zusammen mit der Stundentafel an")
		void creates() {
			final Stundentafel result = service.create(request(fach(ID_FACH, "GK", null, 2), fach(ID_FACH + 1, "E", ID_LEHRER, 1)));

			assertThat(result.faecher).extracting(f -> f.idFach).containsExactly(ID_FACH + 1, ID_FACH);
			assertThat(result.faecher).extracting(f -> f.idStundentafel).containsOnly(ID_STUNDENTAFEL);
			assertThat(result.faecher).extracting(f -> f.kursartAllg).containsExactly("E", "GK");
			assertThat(result.faecher).extracting(f -> f.idLehrer).containsExactly(ID_LEHRER, null);
			verify(faecherRepository, times(1)).findMapByIds(anyCollection());
			verify(lehrerRepository, times(1)).existsByIds(anyCollection());
		}

		@Test
		@DisplayName("ein doppeltes oder unbekanntes Fach, eine ungültige Kursart oder Lehrkraft: BAD_REQUEST, es wird nichts angelegt")
		void invalid() {
			assertNothingCreated(request(fach(ID_FACH, "GK", null, 1), fach(ID_FACH, "LK", null, 2)));
			assertNothingCreated(request(fach(99L, "GK", null, 1)));
			assertNothingCreated(request(fach(ID_FACH, "GKM", null, 1)));
			assertNothingCreated(request(fach(ID_FACH, "GK", 99L, 1)));
		}

		@Test
		@DisplayName("das JSON-Format der Stundentafel des Clients wird akzeptiert, die IDs der Fächer werden ignoriert")
		void json() throws JsonProcessingException {
			final var request = new ObjectMapper().readValue(
					"{\"bezeichnung\":\"A\",\"faecher\":[{\"id\":-1,\"idStundentafel\":-1,\"idFach\":20,\"wochenstunden\":4}]}", StundentafelCreateRequest.class);

			assertThat(request.faecher).hasSize(1);
			assertThat(request.faecher.get(0).idFach).isEqualTo(ID_FACH);
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		private StundentafelCreateRequest request() {
			final var request = new StundentafelCreateRequest();
			request.idJahrgang = ID_JAHRGANG;
			request.bezeichnung = "Stundentafel 5";
			return request;
		}

		@Test
		@DisplayName("übernimmt ASD-Jahrgang und Schulgliederung aus dem Jahrgang")
		void appliesJahrgang() {
			when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			when(jahrgangRepository.findById(ID_JAHRGANG)).thenReturn(Optional.of(createJahrgang()));
			when(repository.create(any(DTOStundentafel.class))).thenAnswer(i -> i.getArgument(0));

			final Stundentafel result = service.create(request());

			verify(repository).create(ArgumentMatchers.<DTOStundentafel>argThat(t -> "05".equals(t.ASDJahrgang) && "R02".equals(t.SGL)
					&& (t.Jahrgang_ID == ID_JAHRGANG) && Boolean.TRUE.equals(t.Sichtbar)));
			assertThat(result.bezeichnung).isEqualTo("Stundentafel 5");
			assertThat(result.idJahrgang).isEqualTo(ID_JAHRGANG);
		}

		@Test
		@DisplayName("eine Schulgliederung bei einer Stundentafel eines Jahrgangs liefert BAD_REQUEST")
		void schulgliederungMitJahrgang() {
			final var request = request();
			request.idSchulgliederung = idSchulgliederung(Schulgliederung.getDefault(SCHULFORM));
			when(jahrgangRepository.findById(ID_JAHRGANG)).thenReturn(Optional.of(createJahrgang()));
			assertApiError(() -> service.create(request), Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOStundentafel.class));
		}

		@Test
		@DisplayName("legt eine allgemeine Stundentafel mit Schulgliederung und Fachklasse, aber ohne ASD-Jahrgang an")
		void allgemein() {
			stubSchule();
			final Schulgliederung gliederung = Schulgliederung.getDefault(SCHULFORM);
			final var request = request();
			request.idJahrgang = null;
			request.idSchulgliederung = idSchulgliederung(gliederung);
			request.idFachklasse = ID_FACHKLASSE;
			when(fachklasseRepository.existsById(ID_FACHKLASSE)).thenReturn(true);
			when(repository.create(any(DTOStundentafel.class))).thenAnswer(i -> i.getArgument(0));

			final Stundentafel result = service.create(request);

			verify(repository).create(ArgumentMatchers.<DTOStundentafel>argThat(t -> (t.Jahrgang_ID == null) && (t.ASDJahrgang == null)
					&& gliederung.daten(SCHULJAHR).kuerzel.equals(t.SGL) && Long.valueOf(ID_FACHKLASSE).equals(t.Fachklasse_ID)));
			verify(jahrgangRepository, never()).findById(any());
			assertThat(result.idJahrgang).isNull();
			assertThat(result.idSchulgliederung).isEqualTo(request.idSchulgliederung);
		}

		@Test
		@DisplayName("legt eine allgemeine Stundentafel ohne Schulgliederung an")
		void allgemeinOhneSchulgliederung() {
			final var request = request();
			request.idJahrgang = null;
			when(repository.create(any(DTOStundentafel.class))).thenAnswer(i -> i.getArgument(0));

			final Stundentafel result = service.create(request);

			verify(repository).create(ArgumentMatchers.<DTOStundentafel>argThat(t -> (t.Jahrgang_ID == null) && (t.SGL == null)));
			assertThat(result.idSchulgliederung).isNull();
		}

		@Test
		@DisplayName("unbekannte Schulgliederung liefert BAD_REQUEST")
		void unknownSchulgliederung() {
			final var request = request();
			request.idJahrgang = null;
			request.idSchulgliederung = 999999L;
			assertApiError(() -> service.create(request), Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOStundentafel.class));
		}

		@Test
		@DisplayName("Schulgliederung einer anderen Schulform liefert BAD_REQUEST")
		void schulgliederungFalscheSchulform() {
			stubSchule();
			final var request = request();
			request.idJahrgang = null;
			request.idSchulgliederung = idSchulgliederung(Schulgliederung.data().getWertByKuerzel("A01"));
			assertApiError(() -> service.create(request), Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOStundentafel.class));
		}

		@Test
		@DisplayName("unbekannter Jahrgang liefert BAD_REQUEST")
		void unknownJahrgang() {
			when(jahrgangRepository.findById(ID_JAHRGANG)).thenReturn(Optional.empty());
			assertApiError(() -> service.create(request()), Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOStundentafel.class));
		}

		@Test
		@DisplayName("unbekannte Fachklasse liefert BAD_REQUEST")
		void unknownFachklasse() {
			final var request = request();
			request.idFachklasse = ID_FACHKLASSE;
			when(jahrgangRepository.findById(ID_JAHRGANG)).thenReturn(Optional.of(createJahrgang()));
			when(fachklasseRepository.existsById(ID_FACHKLASSE)).thenReturn(false);
			assertApiError(() -> service.create(request), Status.BAD_REQUEST);
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("unbekannte Stundentafel liefert NOT_FOUND")
		void unknown() {
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.empty());
			assertApiError(() -> service.patch(ID_STUNDENTAFEL, new StundentafelPatchRequest()), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("ändert nur gesetzte Felder und erlaubt das Entfernen der Fachklasse")
		void changesPresentFields() {
			final DTOStundentafel entity = createStundentafel(ID_STUNDENTAFEL, 3);
			entity.Fachklasse_ID = ID_FACHKLASSE;
			stubSchule();
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(entity));
			when(fachRepository.findListByStundentafeln(any())).thenReturn(List.of());
			final var request = new StundentafelPatchRequest();
			request.bezeichnung = JsonNullable.of("Neu");
			request.idFachklasse = JsonNullable.of(null);

			final Stundentafel result = service.patch(ID_STUNDENTAFEL, request);

			assertThat(entity.Bezeichnung).isEqualTo("Neu");
			assertThat(entity.Fachklasse_ID).isNull();
			assertThat(entity.Sortierung).isEqualTo(3);
			assertThat(result.bezeichnung).isEqualTo("Neu");
			verify(repository).update(entity);
		}

		@Test
		@DisplayName("setzt eine Stundentafel auf nicht sichtbar")
		void changesSichtbar() {
			final DTOStundentafel entity = createStundentafel(ID_STUNDENTAFEL, 3);
			entity.Sichtbar = true;
			stubSchule();
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(entity));
			when(fachRepository.findListByStundentafeln(any())).thenReturn(List.of());
			final var request = new StundentafelPatchRequest();
			request.istSichtbar = JsonNullable.of(false);

			final Stundentafel result = service.patch(ID_STUNDENTAFEL, request);

			assertThat(entity.Sichtbar).isFalse();
			assertThat(result.istSichtbar).isFalse();
			verify(repository).update(entity);
		}

		@Test
		@DisplayName("ändert die Schulgliederung einer allgemeinen Stundentafel und erlaubt deren Entfernen")
		void changesSchulgliederungAllgemein() {
			when(eigeneSchuleService.getSchuljahr()).thenReturn(SCHULJAHR);
			when(eigeneSchuleService.getSchulform()).thenReturn(SCHULFORM);
			final DTOStundentafel entity = createAllgemeineStundentafel(ID_STUNDENTAFEL, null);
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(entity));
			when(fachRepository.findListByStundentafeln(any())).thenReturn(List.of());
			final Schulgliederung gliederung = Schulgliederung.getDefault(SCHULFORM);
			final var request = new StundentafelPatchRequest();
			request.idSchulgliederung = JsonNullable.of(idSchulgliederung(gliederung));

			assertThat(service.patch(ID_STUNDENTAFEL, request).idSchulgliederung).isEqualTo(idSchulgliederung(gliederung));
			assertThat(entity.SGL).isEqualTo(gliederung.daten(SCHULJAHR).kuerzel);

			request.idSchulgliederung = JsonNullable.of(null);
			assertThat(service.patch(ID_STUNDENTAFEL, request).idSchulgliederung).isNull();
			assertThat(entity.SGL).isNull();
		}

		@Test
		@DisplayName("die Schulgliederung einer Stundentafel eines Jahrgangs kann nicht geändert werden")
		void schulgliederungMitJahrgang() {
			final DTOStundentafel entity = createStundentafel(ID_STUNDENTAFEL, 1);
			entity.SGL = "R02";
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(entity));
			final var request = new StundentafelPatchRequest();
			request.idSchulgliederung = JsonNullable.of(null);
			assertApiError(() -> service.patch(ID_STUNDENTAFEL, request), Status.BAD_REQUEST);
			assertThat(entity.SGL).isEqualTo("R02");
			verify(repository, never()).update(any(DTOStundentafel.class));
		}

		@Test
		@DisplayName("unbekannte Fachklasse liefert BAD_REQUEST")
		void unknownFachklasse() {
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(createStundentafel(ID_STUNDENTAFEL, 1)));
			when(fachklasseRepository.existsById(ID_FACHKLASSE)).thenReturn(false);
			final var request = new StundentafelPatchRequest();
			request.idFachklasse = JsonNullable.of(ID_FACHKLASSE);
			assertApiError(() -> service.patch(ID_STUNDENTAFEL, request), Status.BAD_REQUEST);
		}

	}

	@Nested
	@DisplayName("createFach")
	class CreateFach {

		private StundentafelFachCreateRequest request() {
			final var request = new StundentafelFachCreateRequest();
			request.idFach = ID_FACH;
			request.kursartAllg = "GK";
			request.wochenstunden = 4;
			return request;
		}

		private void stubValid() {
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(createStundentafel(ID_STUNDENTAFEL, 1)));
			when(faecherRepository.findById(ID_FACH)).thenReturn(Optional.of(new DTOFach(ID_FACH, false)));
		}

		@Test
		@DisplayName("legt das Fach mit den Werten an")
		void creates() {
			stubValid();
			stubSchule();
			when(fachRepository.create(any(DTOStundentafelFaecher.class))).thenAnswer(i -> i.getArgument(0));

			final StundentafelFach result = service.createFach(ID_STUNDENTAFEL, request());

			assertThat(result.idFach).isEqualTo(ID_FACH);
			assertThat(result.kursartAllg).isEqualTo("GK");
			assertThat(result.wochenstunden).isEqualTo(4);
			assertThat(result.istSichtbar).isTrue();
			assertThat(result.gewichtungAllgemeinbildend).isEqualTo(1);
		}

		@Test
		@DisplayName("unbekannte Stundentafel liefert NOT_FOUND")
		void unknownStundencreateStundentafel() {
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.empty());
			assertApiError(() -> service.createFach(ID_STUNDENTAFEL, request()), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("unbekanntes Fach liefert BAD_REQUEST")
		void unknownFach() {
			when(repository.findById(ID_STUNDENTAFEL)).thenReturn(Optional.of(createStundentafel(ID_STUNDENTAFEL, 1)));
			when(faecherRepository.findById(ID_FACH)).thenReturn(Optional.empty());
			assertApiError(() -> service.createFach(ID_STUNDENTAFEL, request()), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("ein bereits enthaltenes Fach liefert BAD_REQUEST")
		void duplicateFach() {
			stubValid();
			when(fachRepository.existsByStundentafelAndFach(ID_STUNDENTAFEL, ID_FACH)).thenReturn(true);
			assertApiError(() -> service.createFach(ID_STUNDENTAFEL, request()), Status.BAD_REQUEST);
			verify(fachRepository, never()).create(any(DTOStundentafelFaecher.class));
		}

		@ParameterizedTest(name = "{0}")
		@ValueSource(strings = { "GK", "LK", "DK", "E", "G", "PUK" })
		@DisplayName("akzeptiert allgemeine Kursarten und die Kursarten E und G, die auch als allgemeine Kursarten zulässig sind")
		void allgemeineKursart(final String kursartAllg) {
			stubValid();
			stubSchule();
			when(fachRepository.create(any(DTOStundentafelFaecher.class))).thenAnswer(i -> i.getArgument(0));
			final var request = request();
			request.kursartAllg = kursartAllg;

			assertThat(service.createFach(ID_STUNDENTAFEL, request).kursartAllg).isEqualTo(kursartAllg);
		}

		@Test
		@DisplayName("legt das Fach ohne Kursart an")
		void ohneKursart() {
			stubValid();
			when(fachRepository.create(any(DTOStundentafelFaecher.class))).thenAnswer(i -> i.getArgument(0));
			final var request = request();
			request.kursartAllg = null;

			assertThat(service.createFach(ID_STUNDENTAFEL, request).kursartAllg).isNull();
		}

		@ParameterizedTest(name = "{0}")
		@ValueSource(strings = { "XYZ", "AGKWB", "GKM", "LK1" })
		@DisplayName("eine unbekannte, an der Schulform unzulässige oder spezielle Kursart einer allgemeinen Kursart liefert BAD_REQUEST")
		void unzulaessigeKursart(final String kursartAllg) {
			stubValid();
			stubSchule();
			final var request = request();
			request.kursartAllg = kursartAllg;
			assertApiError(() -> service.createFach(ID_STUNDENTAFEL, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("eine unbekannte Lehrkraft liefert BAD_REQUEST")
		void unknownLehrer() {
			stubValid();
			stubSchule();
			final var request = request();
			request.idLehrer = ID_LEHRER;
			when(lehrerRepository.existsById(ID_LEHRER)).thenReturn(false);
			assertApiError(() -> service.createFach(ID_STUNDENTAFEL, request), Status.BAD_REQUEST);
		}

	}

	@Nested
	@DisplayName("patchFach")
	class PatchFach {

		@Test
		@DisplayName("unbekannter Eintrag liefert NOT_FOUND")
		void unknown() {
			when(fachRepository.findById(1L)).thenReturn(Optional.empty());
			assertApiError(() -> service.patchFach(1L, new StundentafelFachPatchRequest()), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Wechsel auf ein bereits enthaltenes Fach liefert BAD_REQUEST")
		void duplicateFach() {
			when(fachRepository.findById(1L)).thenReturn(Optional.of(createFach(1, ID_STUNDENTAFEL, 99, 1)));
			when(faecherRepository.findById(ID_FACH)).thenReturn(Optional.of(new DTOFach(ID_FACH, false)));
			when(fachRepository.existsByStundentafelAndFach(ID_STUNDENTAFEL, ID_FACH)).thenReturn(true);
			final var request = new StundentafelFachPatchRequest();
			request.idFach = JsonNullable.of(ID_FACH);
			assertApiError(() -> service.patchFach(1L, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("ändert Kursart, Wochenstunden und entfernt die Lehrkraft")
		void changes() {
			final DTOStundentafelFaecher entity = createFach(1, ID_STUNDENTAFEL, ID_FACH, 1);
			entity.Lehrer_ID = ID_LEHRER;
			when(fachRepository.findById(1L)).thenReturn(Optional.of(entity));
			stubSchule();
			final var request = new StundentafelFachPatchRequest();
			request.kursartAllg = JsonNullable.of("LK");
			request.wochenstunden = JsonNullable.of(3);
			request.idLehrer = JsonNullable.of(null);

			final StundentafelFach result = service.patchFach(1L, request);

			assertThat(entity.KursartAllg).isEqualTo("LK");
			assertThat(entity.WochenStd).isEqualTo(3);
			assertThat(entity.Lehrer_ID).isNull();
			assertThat(result.wochenstunden).isEqualTo(3);
			assertThat(result.kursartAllg).isEqualTo("LK");
			verify(fachRepository).update(entity);
		}

		@Test
		@DisplayName("eine unbekannte Lehrkraft liefert BAD_REQUEST")
		void unknownLehrer() {
			when(fachRepository.findById(1L)).thenReturn(Optional.of(createFach(1, ID_STUNDENTAFEL, ID_FACH, 1)));
			when(lehrerRepository.existsById(ID_LEHRER)).thenReturn(false);
			final var request = new StundentafelFachPatchRequest();
			request.idLehrer = JsonNullable.of(ID_LEHRER);
			assertApiError(() -> service.patchFach(1L, request), Status.BAD_REQUEST);
			verify(fachRepository, never()).update(any(DTOStundentafelFaecher.class));
		}

		@Test
		@DisplayName("eine unbekannte Kursart liefert BAD_REQUEST")
		void unknownKursart() {
			when(fachRepository.findById(1L)).thenReturn(Optional.of(createFach(1, ID_STUNDENTAFEL, ID_FACH, 1)));
			final var request = new StundentafelFachPatchRequest();
			request.kursartAllg = JsonNullable.of("XYZ");
			stubSchule();
			assertApiError(() -> service.patchFach(1L, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("eine unveränderte, unzulässige Kursart wird nicht geprüft")
		void unveraenderteKursart() {
			final DTOStundentafelFaecher entity = createFach(1, ID_STUNDENTAFEL, ID_FACH, 1);
			entity.KursartAllg = "GKM";
			when(fachRepository.findById(1L)).thenReturn(Optional.of(entity));
			final var request = new StundentafelFachPatchRequest();
			request.kursartAllg = JsonNullable.of("GKM");
			request.wochenstunden = JsonNullable.of(3);

			service.patchFach(1L, request);

			assertThat(entity.WochenStd).isEqualTo(3);
			verify(fachRepository).update(entity);
		}

	}

}
