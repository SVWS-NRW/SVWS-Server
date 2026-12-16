package de.svws_nrw.service.schule.katalog.floskel;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import de.svws_nrw.core.data.schule.Floskel;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelMapper;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelRepository;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import jakarta.ws.rs.core.Response;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FloskelServiceTest {

	private static final long ID_FLOSKEL = 10L;
	private static final long ID_OTHER_FLOSKEL = 11L;
	private static final long ID_UNKNOWN = 99L;
	private static final long ID_FLOSKELGRUPPE = 1L;
	private static final long ID_FACH = 8L;
	private static final String KUERZEL = "#103";

	@Mock
	private FloskelRepository repository;

	@Mock
	private FloskelJahrgangRepository floskelJahrgangRepository;

	@Mock
	private FloskelJahrgangZuordnungService zuordnungService;

	@Mock
	private FloskelgruppeRepository floskelgruppeRepository;

	@Mock
	private FachRepository fachRepository;

	@Mock
	private FloskelMapper mapper;

	private FloskelService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOFloskeln entity;
	private Floskel apiModel;

	@BeforeEach
	void setUp() {
		entity = new DTOFloskeln(ID_FLOSKEL, KUERZEL, "Text");
		apiModel = createApiModel(ID_FLOSKEL);

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new FloskelService(repository, floskelJahrgangRepository, zuordnungService, floskelgruppeRepository, fachRepository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static Floskel createApiModel(final long id) {
		final var floskel = new Floskel();
		floskel.id = id;
		return floskel;
	}

	private static FloskelCreateRequest createRequest(final Long idFloskelgruppe, final Long idFach, final List<Long> idsJahrgaenge) {
		final var dto = new FloskelCreateRequest();
		dto.kuerzel = KUERZEL;
		dto.text = "Text";
		dto.idFloskelgruppe = idFloskelgruppe;
		dto.idFach = idFach;
		dto.idsJahrgaenge = idsJahrgaenge;
		return dto;
	}

	private static DTOFloskelnJahrgaenge zuordnung(final long id, final long idJahrgang) {
		return new DTOFloskelnJahrgaenge(id, ID_FLOSKEL, idJahrgang);
	}

	private void givenFloskelgruppeExists() {
		final var floskelgruppe = new DTOFloskelgruppen(ID_FLOSKELGRUPPE, "ALLG", "Allgemeine Floskeln");
		when(floskelgruppeRepository.findById(ID_FLOSKELGRUPPE)).thenReturn(Optional.of(floskelgruppe));
	}

	private void givenFachExists() {
		final var fach = mock(DTOFach.class);
		when(fachRepository.findById(ID_FACH)).thenReturn(Optional.of(fach));
	}

	private static void assertApiOperationException(final ThrowingCallable call, final String message, final Response.Status status) {
		assertThatThrownBy(call)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage(message)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("getAll | leere Liste")
		void getAll_empty() {
			when(floskelJahrgangRepository.getAll()).thenReturn(List.of());
			when(repository.getAll()).thenReturn(List.of());

			assertThat(service.getAll()).isEmpty();
		}

		@Test
		@DisplayName("getAll | sortiert nach ID und ordnet die Jahrgänge zu")
		void getAll() {
			final var otherEntity = new DTOFloskeln(ID_OTHER_FLOSKEL, "#104", "Text");
			final var otherApiModel = createApiModel(ID_OTHER_FLOSKEL);
			when(floskelJahrgangRepository.getAll()).thenReturn(List.of(zuordnung(100L, 5L), zuordnung(101L, 6L)));
			when(repository.getAll()).thenReturn(List.of(otherEntity, entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);
			when(mapper.toApi(otherEntity)).thenReturn(otherApiModel);

			assertThat(service.getAll())
					.extracting(f -> f.id, f -> f.idsJahrgaenge)
					.containsExactly(
							tuple(ID_FLOSKEL, List.of(5L, 6L)),
							tuple(ID_OTHER_FLOSKEL, List.of()));
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("create | legt zuerst die Floskel und dann die Zuordnungen an")
		void create() {
			final var dto = createRequest(ID_FLOSKELGRUPPE, ID_FACH, List.of(5L, 6L));
			givenFloskelgruppeExists();
			givenFachExists();
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(dto))
					.isSameAs(apiModel)
					.extracting(f -> f.idsJahrgaenge)
					.isEqualTo(List.of(5L, 6L));

			final var captor = ArgumentCaptor.forClass(FloskelJahrgangZuordnungCreateRequest.class);
			final var order = inOrder(repository, zuordnungService);
			order.verify(repository).create(entity);
			order.verify(repository).flush();
			order.verify(zuordnungService, times(2)).create(captor.capture());
			assertThat(captor.getAllValues())
					.extracting(r -> r.idFloskel, r -> r.idJahrgang)
					.containsExactly(tuple(ID_FLOSKEL, 5L), tuple(ID_FLOSKEL, 6L));
		}

		@Test
		@DisplayName("create | ohne Floskelgruppe, Fach und Jahrgänge")
		void create_withoutOptionalValues() {
			final var dto = createRequest(null, null, List.of());
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(dto)).isSameAs(apiModel);

			verifyNoInteractions(floskelgruppeRepository, fachRepository, zuordnungService);
		}

		@Test
		@DisplayName("create | BAD_REQUEST bei vergebenem Kürzel")
		void create_kuerzelExists() {
			final var dto = createRequest(null, null, List.of());
			when(repository.kuerzelIsAlreadyUsedCreate(KUERZEL)).thenReturn(true);

			assertApiOperationException(() -> service.create(dto), "Das Kürzel #103 wird bereits verwendet.", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOFloskeln.class));
		}

		@Test
		@DisplayName("create | NOT_FOUND bei unbekannter Floskelgruppe")
		void create_floskelgruppeNotFound() {
			final var dto = createRequest(ID_UNKNOWN, null, List.of());
			when(floskelgruppeRepository.findById(ID_UNKNOWN)).thenReturn(Optional.empty());

			assertApiOperationException(() -> service.create(dto), "Keine Floskelgruppe mit der ID 99 vorhanden.", Response.Status.NOT_FOUND);

			verify(repository, never()).create(any(DTOFloskeln.class));
		}

		@Test
		@DisplayName("create | NOT_FOUND bei unbekanntem Fach")
		void create_fachNotFound() {
			final var dto = createRequest(null, ID_UNKNOWN, List.of());
			when(fachRepository.findById(ID_UNKNOWN)).thenReturn(Optional.empty());

			assertApiOperationException(() -> service.create(dto), "Kein Fach mit der ID 99 gefunden.", Response.Status.NOT_FOUND);

			verify(repository, never()).create(any(DTOFloskeln.class));
		}

		@Test
		@DisplayName("create | BAD_REQUEST bei doppelten Jahrgängen")
		void create_duplicateJahrgaenge() {
			final var dto = createRequest(null, null, List.of(5L, 5L));

			assertApiOperationException(() -> service.create(dto), "Die Liste der neuen JahrgangIDs darf keine Duplikate enthalten.",
					Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOFloskeln.class));
			verifyNoInteractions(zuordnungService);
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekannter ID")
		void patch_unknownId() {
			final var dto = new FloskelPatchRequest();
			when(repository.findById(ID_UNKNOWN)).thenReturn(Optional.empty());

			assertApiOperationException(() -> service.patch(ID_UNKNOWN, dto), "Es wurde keine Floskel mit der ID 99 gefunden.",
					Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper, zuordnungService);
		}

		@Test
		@DisplayName("patch | leerer Patch prüft nichts und lässt die Zuordnungen unverändert")
		void patch_empty() {
			final var dto = new FloskelPatchRequest();
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(floskelJahrgangRepository.getListByIdFloskel(ID_FLOSKEL)).thenReturn(List.of(zuordnung(100L, 5L)));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto))
					.isSameAs(apiModel)
					.extracting(f -> f.idsJahrgaenge)
					.isEqualTo(List.of(5L));

			verify(mapper).patch(dto, entity);
			verify(repository, never()).kuerzelIsAlreadyUsedPatch(any(), anyLong());
			verifyNoInteractions(floskelgruppeRepository, fachRepository, zuordnungService);
		}

		@Test
		@DisplayName("patch | prüft alle gesendeten Felder")
		void patch_validatesSentFields() {
			final var dto = new FloskelPatchRequest();
			dto.kuerzel = JsonNullable.of(KUERZEL);
			dto.idFloskelgruppe = JsonNullable.of(ID_FLOSKELGRUPPE);
			dto.idFach = JsonNullable.of(ID_FACH);
			givenFloskelgruppeExists();
			givenFachExists();
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto)).isSameAs(apiModel);

			verify(repository).kuerzelIsAlreadyUsedPatch(KUERZEL, ID_FLOSKEL);
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | null entfernt das Fach ohne Prüfung")
		void patch_clearsFach() {
			final var dto = new FloskelPatchRequest();
			dto.idFach = JsonNullable.of(null);
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto)).isSameAs(apiModel);

			verify(mapper).patch(dto, entity);
			verifyNoInteractions(fachRepository);
		}

		@Test
		@DisplayName("patch | BAD_REQUEST bei vergebenem Kürzel")
		void patch_kuerzelExists() {
			final var dto = new FloskelPatchRequest();
			dto.kuerzel = JsonNullable.of(KUERZEL);
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(repository.kuerzelIsAlreadyUsedPatch(KUERZEL, ID_FLOSKEL)).thenReturn(true);

			assertApiOperationException(() -> service.patch(ID_FLOSKEL, dto), "Das Kürzel #103 wird bereits verwendet.", Response.Status.BAD_REQUEST);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekannter Floskelgruppe")
		void patch_floskelgruppeNotFound() {
			final var dto = new FloskelPatchRequest();
			dto.idFloskelgruppe = JsonNullable.of(ID_UNKNOWN);
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(floskelgruppeRepository.findById(ID_UNKNOWN)).thenReturn(Optional.empty());

			assertApiOperationException(() -> service.patch(ID_FLOSKEL, dto), "Keine Floskelgruppe mit der ID 99 vorhanden.",
					Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekanntem Fach")
		void patch_fachNotFound() {
			final var dto = new FloskelPatchRequest();
			dto.idFach = JsonNullable.of(ID_UNKNOWN);
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(fachRepository.findById(ID_UNKNOWN)).thenReturn(Optional.empty());

			assertApiOperationException(() -> service.patch(ID_FLOSKEL, dto), "Kein Fach mit der ID 99 gefunden.", Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | BAD_REQUEST bei doppelten Jahrgängen")
		void patch_duplicateJahrgaenge() {
			final var dto = new FloskelPatchRequest();
			dto.idsJahrgaenge = JsonNullable.of(List.of(5L, 5L));
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));

			assertApiOperationException(() -> service.patch(ID_FLOSKEL, dto), "Die Liste der neuen JahrgangIDs darf keine Duplikate enthalten.",
					Response.Status.BAD_REQUEST);

			verifyNoInteractions(mapper, zuordnungService);
		}

		@Test
		@DisplayName("patch | löscht entfallene und legt neue Zuordnungen an")
		void patch_jahrgaengeDeleteAndAdd() {
			final var dto = new FloskelPatchRequest();
			dto.idsJahrgaenge = JsonNullable.of(List.of(6L, 7L));
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(floskelJahrgangRepository.getListByIdFloskel(ID_FLOSKEL)).thenReturn(
					List.of(zuordnung(100L, 5L), zuordnung(101L, 6L)),
					List.of(zuordnung(101L, 6L), zuordnung(102L, 7L)));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto).idsJahrgaenge).containsExactly(6L, 7L);

			final var captor = ArgumentCaptor.forClass(FloskelJahrgangZuordnungCreateRequest.class);
			verify(zuordnungService).delete(List.of(100L));
			verify(zuordnungService).create(captor.capture());
			assertThat(captor.getValue())
					.extracting(r -> r.idFloskel, r -> r.idJahrgang)
					.containsExactly(ID_FLOSKEL, 7L);
		}

		@Test
		@DisplayName("patch | unveränderte Jahrgänge werden weder gelöscht noch angelegt")
		void patch_jahrgaengeUnchanged() {
			final var dto = new FloskelPatchRequest();
			dto.idsJahrgaenge = JsonNullable.of(List.of(5L));
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(floskelJahrgangRepository.getListByIdFloskel(ID_FLOSKEL)).thenReturn(List.of(zuordnung(100L, 5L)));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto).idsJahrgaenge).containsExactly(5L);

			verifyNoInteractions(zuordnungService);
		}

		@Test
		@DisplayName("patch | leere Liste löscht alle Zuordnungen")
		void patch_jahrgaengeEmpty() {
			final var dto = new FloskelPatchRequest();
			dto.idsJahrgaenge = JsonNullable.of(List.of());
			when(repository.findById(ID_FLOSKEL)).thenReturn(Optional.of(entity));
			when(floskelJahrgangRepository.getListByIdFloskel(ID_FLOSKEL)).thenReturn(
					List.of(zuordnung(100L, 5L), zuordnung(101L, 6L)),
					List.of());
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID_FLOSKEL, dto).idsJahrgaenge).isEmpty();

			verify(zuordnungService).delete(List.of(100L, 101L));
			verify(zuordnungService, never()).create(any());
		}

	}

	@Nested
	@DisplayName("delete")
	class Delete {

		@Test
		@DisplayName("delete | löscht gefundene Floskeln und meldet unbekannte IDs als Fehler")
		void delete() {
			final var ids = List.of(ID_FLOSKEL, ID_UNKNOWN);
			final var found = List.of(entity);
			when(repository.findListByIds(ids)).thenReturn(found);
			when(repository.delete(found)).thenReturn(found);

			assertThat(service.delete(ids))
					.extracting(r -> r.id, r -> r.success)
					.containsExactly(tuple(ID_FLOSKEL, true), tuple(ID_UNKNOWN, false));
		}

		@Test
		@DisplayName("delete | BAD_REQUEST ohne IDs")
		void delete_withoutIds() {
			assertApiOperationException(() -> service.delete(null),
					"Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.", Response.Status.BAD_REQUEST);

			verifyNoInteractions(repository);
		}

	}

}
