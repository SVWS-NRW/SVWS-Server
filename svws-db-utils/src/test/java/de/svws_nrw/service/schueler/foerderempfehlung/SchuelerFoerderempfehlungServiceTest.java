package de.svws_nrw.service.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.foerderempfehlung.SchuelerFoerderempfehlungMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.foerderempfehlung.SchuelerFoerderempfehlungRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerFoerderempfehlungService}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchuelerFoerderempfehlungService")
class SchuelerFoerderempfehlungServiceTest {

	private static final String GUID = "guid-1";
	private static final String GUID_2 = "guid-2";
	private static final long ID_LERNABSCHNITT = 7L;
	private static final long ID_LEHRER = 5L;

	@Mock
	private SchuelerFoerderempfehlungRepository repository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	private SchuelerFoerderempfehlungService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	@BeforeEach
	void setUp() {
		service = new SchuelerFoerderempfehlungService(repository, lernabschnittRepository, lehrerRepository, SchuelerFoerderempfehlungMapper.INSTANCE);
		transactionSupportMock = mockStatic(TransactionSupport.class, withSettings().lenient());
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private static DTOSchuelerFoerderempfehlung createEntity(final String guid) {
		final var entity = new DTOSchuelerFoerderempfehlung(guid, "2026-11-26");
		entity.idLernabschnitt = ID_LERNABSCHNITT;
		entity.idLehrer = ID_LEHRER;
		entity.faecher = "D,M";
		return entity;
	}

	private static SchuelerFoerderempfehlungCreateRequest createRequest() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();
		request.idLernabschnitt = ID_LERNABSCHNITT;
		request.idLehrer = ID_LEHRER;
		request.datumAngelegt = "2026-11-26";
		request.faecher = "D,M";
		return request;
	}

	@Nested
	@DisplayName("getListByLernabschnitt")
	class GetListByLernabschnitt {

		@Test
		@DisplayName("Liefert die Förderempfehlungen des Lernabschnitts")
		void getListByLernabschnitt_success() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(true);
			when(repository.findListByLernabschnitt(ID_LERNABSCHNITT)).thenReturn(List.of(createEntity(GUID), createEntity(GUID_2)));

			final var result = service.getListByLernabschnitt(ID_LERNABSCHNITT);

			assertThat(result)
					.extracting(f -> f.guid)
					.containsExactly(GUID, GUID_2);
		}

		@Test
		@DisplayName("Liefert eine leere Liste, wenn der Lernabschnitt keine Förderempfehlungen hat")
		void getListByLernabschnitt_leer() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(true);
			when(repository.findListByLernabschnitt(ID_LERNABSCHNITT)).thenReturn(List.of());

			assertThat(service.getListByLernabschnitt(ID_LERNABSCHNITT)).isEmpty();
		}

		@Test
		@DisplayName("Wirft 404, wenn der Lernabschnitt nicht existiert")
		void getListByLernabschnitt_lernabschnittFehlt() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(false);

			assertThatThrownBy(() -> service.getListByLernabschnitt(ID_LERNABSCHNITT))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND)
					.hasMessageContaining(String.valueOf(ID_LERNABSCHNITT));
			verifyNoInteractions(repository);
		}

	}

	@Nested
	@DisplayName("getByGuid")
	class GetByGuid {

		@Test
		@DisplayName("Liefert die Förderempfehlung mit der GUID")
		void getByGuid_success() {
			when(repository.findById(GUID)).thenReturn(Optional.of(createEntity(GUID)));

			assertThat(service.getByGuid(GUID))
					.hasFieldOrPropertyWithValue("guid", GUID)
					.hasFieldOrPropertyWithValue("idLernabschnitt", ID_LERNABSCHNITT);
		}

		@Test
		@DisplayName("Wirft 404, wenn keine Förderempfehlung mit der GUID existiert")
		void getByGuid_nichtGefunden() {
			when(repository.findById(GUID)).thenReturn(Optional.empty());

			assertThatThrownBy(() -> service.getByGuid(GUID))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND)
					.hasMessageContaining(GUID);
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("Legt die Förderempfehlung mit neu erzeugter GUID an")
		void create_success() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(true);
			when(lehrerRepository.existsById(ID_LEHRER)).thenReturn(true);
			when(repository.create(any(DTOSchuelerFoerderempfehlung.class))).thenAnswer(invocation -> invocation.getArgument(0));

			final var result = service.create(createRequest());

			assertThat(result)
					.hasFieldOrPropertyWithValue("idLernabschnitt", ID_LERNABSCHNITT)
					.hasFieldOrPropertyWithValue("idLehrer", ID_LEHRER)
					.hasFieldOrPropertyWithValue("faecher", "D,M");
			assertThat(UUID.fromString(result.guid)).isNotNull();
		}

		@Test
		@DisplayName("Legt die Förderempfehlung ohne Lehrer an, ohne den Lehrer zu prüfen")
		void create_ohneLehrer() {
			final var request = createRequest();
			request.idLehrer = null;
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(true);
			when(repository.create(any(DTOSchuelerFoerderempfehlung.class))).thenAnswer(invocation -> invocation.getArgument(0));

			assertThat(service.create(request)).hasFieldOrPropertyWithValue("idLehrer", null);
			verifyNoInteractions(lehrerRepository);
		}

		@Test
		@DisplayName("Wirft 400, wenn der Lernabschnitt nicht existiert")
		void create_lernabschnittFehlt() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(false);
			final var request = createRequest();

			assertThatThrownBy(() -> service.create(request))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
					.hasMessageContaining(String.valueOf(ID_LERNABSCHNITT));
			verify(repository, never()).create(any(DTOSchuelerFoerderempfehlung.class));
		}

		@Test
		@DisplayName("Wirft 400, wenn der Lehrer nicht existiert")
		void create_lehrerFehlt() {
			when(lernabschnittRepository.existsById(ID_LERNABSCHNITT)).thenReturn(true);
			when(lehrerRepository.existsById(ID_LEHRER)).thenReturn(false);
			final var request = createRequest();

			assertThatThrownBy(() -> service.create(request))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
					.hasMessageContaining(String.valueOf(ID_LEHRER));
			verify(repository, never()).create(any(DTOSchuelerFoerderempfehlung.class));
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Übernimmt die gesetzten Felder und prüft einen neuen Lehrer")
		void patch_success() {
			final var entity = createEntity(GUID);
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.idLehrer = JsonNullable.of(9L);
			request.faecher = JsonNullable.of("E");
			when(repository.findById(GUID)).thenReturn(Optional.of(entity));
			when(lehrerRepository.existsById(9L)).thenReturn(true);

			final var result = service.patch(GUID, request);

			assertThat(result)
					.hasFieldOrPropertyWithValue("idLehrer", 9L)
					.hasFieldOrPropertyWithValue("faecher", "E");
			assertThat(entity)
					.hasFieldOrPropertyWithValue("idLehrer", 9L)
					.hasFieldOrPropertyWithValue("faecher", "E");
		}

		@Test
		@DisplayName("Entfernt den Lehrer bei null, ohne ihn zu prüfen")
		void patch_lehrerEntfernen() {
			final var entity = createEntity(GUID);
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.idLehrer = JsonNullable.of(null);
			when(repository.findById(GUID)).thenReturn(Optional.of(entity));

			service.patch(GUID, request);

			assertThat(entity.idLehrer).isNull();
			verifyNoInteractions(lehrerRepository);
		}

		@Test
		@DisplayName("Prüft keinen Lehrer, wenn der Lehrer nicht im Patch enthalten ist")
		void patch_ohneLehrer() {
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.abgeschlossen = JsonNullable.of(true);
			when(repository.findById(GUID)).thenReturn(Optional.of(createEntity(GUID)));

			assertThat(service.patch(GUID, request)).hasFieldOrPropertyWithValue("abgeschlossen", true);
			verifyNoInteractions(lehrerRepository);
		}

		@Test
		@DisplayName("Wirft 404, wenn keine Förderempfehlung mit der GUID existiert")
		void patch_nichtGefunden() {
			when(repository.findById(GUID)).thenReturn(Optional.empty());
			final var request = new SchuelerFoerderempfehlungPatchRequest();

			assertThatThrownBy(() -> service.patch(GUID, request))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND)
					.hasMessageContaining(GUID);
		}

		@Test
		@DisplayName("Wirft 400 und ändert nichts, wenn der neue Lehrer nicht existiert")
		void patch_lehrerFehlt() {
			final var entity = createEntity(GUID);
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.idLehrer = JsonNullable.of(9L);
			request.faecher = JsonNullable.of("E");
			when(repository.findById(GUID)).thenReturn(Optional.of(entity));
			when(lehrerRepository.existsById(anyLong())).thenReturn(false);

			assertThatThrownBy(() -> service.patch(GUID, request))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
					.hasMessageContaining("9");
			assertThat(entity)
					.hasFieldOrPropertyWithValue("idLehrer", ID_LEHRER)
					.hasFieldOrPropertyWithValue("faecher", "D,M");
		}

	}

	@Nested
	@DisplayName("deleteMultiple")
	class DeleteMultiple {

		@Test
		@DisplayName("Löscht vorhandene und meldet nicht gefundene GUIDs, aufsteigend nach GUID sortiert und mit der GUID als ID")
		void deleteMultiple_gemischt() {
			final var entity = createEntity(GUID);
			final var guids = List.of(GUID_2, GUID);
			when(repository.findListByIds(guids)).thenReturn(List.of(entity));
			when(repository.delete(List.of(entity))).thenReturn(List.of(entity));

			final var result = service.deleteMultiple(guids);

			assertThat(result).satisfiesExactly(
					r -> assertThat(r)
							.returns(GUID, o -> o.id)
							.returns(true, o -> o.success)
							.returns(List.of(), o -> o.log),
					r -> assertThat(r)
							.returns(GUID_2, o -> o.id)
							.returns(false, o -> o.success)
							.returns(List.of("Förderempfehlung mit ID guid-2 wurde nicht gefunden."), o -> o.log));
		}

		@Test
		@DisplayName("Verarbeitet mehrfach übergebene GUIDs nur einmal")
		void deleteMultiple_doppelteGuids() {
			final var entity = createEntity(GUID);
			when(repository.findListByIds(List.of(GUID))).thenReturn(List.of(entity));
			when(repository.delete(List.of(entity))).thenReturn(List.of(entity));

			final var result = service.deleteMultiple(List.of(GUID, GUID));

			assertThat(result).singleElement()
					.returns(GUID, r -> r.id)
					.returns(true, r -> r.success);
			verify(repository).findListByIds(List.of(GUID));
		}

		@Test
		@DisplayName("Lädt alle Förderempfehlungen mit einer Abfrage und löscht sie gesammelt")
		void deleteMultiple_eineAbfrage() {
			final var guids = List.of(GUID, GUID_2);
			final var entities = List.of(createEntity(GUID), createEntity(GUID_2));
			when(repository.findListByIds(guids)).thenReturn(entities);
			when(repository.delete(entities)).thenReturn(entities);

			final var result = service.deleteMultiple(guids);

			assertThat(result).hasSize(2).allSatisfy(r -> assertThat(r.success).isTrue());
			verify(repository, times(1)).findListByIds(anyCollection());
			verify(repository, times(1)).delete(entities);
			verify(repository, never()).findById(any());
		}

		@Test
		@DisplayName("Liefert eine leere Liste bei einer leeren Eingabe")
		void deleteMultiple_leer() {
			assertThat(service.deleteMultiple(List.of())).isEmpty();
			verifyNoInteractions(repository);
		}

		@Test
		@DisplayName("Wirft 400 bei null")
		void deleteMultiple_null() {
			assertThatThrownBy(() -> service.deleteMultiple(null))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
			verifyNoInteractions(repository);
		}

		@Test
		@DisplayName("Wirft 400, wenn die Liste null-Werte enthält")
		void deleteMultiple_nullWert() {
			final var guids = Arrays.asList(GUID, null);

			assertThatThrownBy(() -> service.deleteMultiple(guids))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
			verifyNoInteractions(repository);
		}

	}

}
