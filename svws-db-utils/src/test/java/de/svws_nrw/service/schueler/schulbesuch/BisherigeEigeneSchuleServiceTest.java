package de.svws_nrw.service.schueler.schulbesuch;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchSchule;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.data.schule.DataSchulen;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerAbgaenge;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.schulbesuch.SchuelerBisherigeSchuleMapper;
import de.svws_nrw.repo.schueler.schulbesuch.SchuelerBisherigeSchuleRepository;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BisherigeEigeneSchuleServiceTest {

	@Mock
	private SchuelerBisherigeSchuleRepository repository;

	@Mock
	private SchuelerBisherigeSchuleMapper mapper;

	@Mock
	private DataSchulen dataSchulen;

	@Mock
	private EntlassgrundService entlassgrundService;

	private SchuelerBisherigeSchuleService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	// Testdaten
	private DTOSchuleNRW schule;
	private DTOEntlassarten entlassgrund;

	@BeforeEach
	void setUp() {
		schule = new DTOSchuleNRW(10L, "123456");
		entlassgrund = new DTOEntlassarten(20L, "Abschluss");

		service = new SchuelerBisherigeSchuleService(repository, mapper, dataSchulen, entlassgrundService);
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	// -------------------------------------------------------------------------
	// getAllByIdSchueler
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAllByIdSchueler | Erfolg")
	void getAllByIdSchueler_success() {
		final var idSchueler = 1L;
		final var entity = new DTOSchuelerAbgaenge(1L, idSchueler);
		entity.schulnummer = schule.SchulNr;
		entity.bezeichnungEntlassgrund = entlassgrund.bezeichnung;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(dataSchulen.getAllEntities()).thenReturn(List.of(schule));
		when(entlassgrundService.getIdsByBezeichnung()).thenReturn(Map.of(entlassgrund.bezeichnung, entlassgrund.id));
		when(repository.getAllByIdSchueler(idSchueler)).thenReturn(List.of(entity));
		when(mapper.toApi(entity, entlassgrund.id, schule.ID)).thenReturn(apiModel);

		final var result = service.getAllByIdSchueler(idSchueler);

		assertThat(result)
				.isNotNull()
				.hasSize(1)
				.containsExactly(apiModel);

		verify(repository, times(1)).getAllByIdSchueler(idSchueler);
		verify(mapper, times(1)).toApi(entity, entlassgrund.id, schule.ID);
	}

	@Test
	@DisplayName("getMapByIdsSchueler | Ordnet die Schulen den Schülern zu und lädt die Kataloge nur einmal")
	void getMapByIdsSchueler_success() {
		final var entity1 = new DTOSchuelerAbgaenge(1L, 5L);
		entity1.schulnummer = schule.SchulNr;
		final var entity2 = new DTOSchuelerAbgaenge(2L, 6L);
		final var apiModel1 = mock(SchuelerSchulbesuchSchule.class);
		final var apiModel2 = mock(SchuelerSchulbesuchSchule.class);
		final var ids = List.of(5L, 6L, 7L);
		when(dataSchulen.getAllEntities()).thenReturn(List.of(schule));
		when(entlassgrundService.getIdsByBezeichnung()).thenReturn(Map.of());
		when(repository.getAllByIdsSchueler(ids)).thenReturn(List.of(entity1, entity2));
		when(mapper.toApi(entity1, null, schule.ID)).thenReturn(apiModel1);
		when(mapper.toApi(entity2, null, null)).thenReturn(apiModel2);

		assertThat(service.getMapByIdsSchueler(ids))
				.containsOnlyKeys(5L, 6L)
				.containsEntry(5L, List.of(apiModel1))
				.containsEntry(6L, List.of(apiModel2));
		verify(dataSchulen, times(1)).getAllEntities();
	}

	@Test
	@DisplayName("createMultiple | Erfolg")
	void createMultiple_success() {
		final var dto1 = new SchuelerBisherigeSchuleCreateRequest();
		dto1.idSchule = schule.ID;
		final var dto2 = new SchuelerBisherigeSchuleCreateRequest();
		dto2.idSchule = schule.ID;
		final var entity1 = new DTOSchuelerAbgaenge(1L, 5L);
		final var entity2 = new DTOSchuelerAbgaenge(2L, 6L);
		final var apiModel1 = mock(SchuelerSchulbesuchSchule.class);
		final var apiModel2 = mock(SchuelerSchulbesuchSchule.class);
		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(mapper.toDomain(dto1, null, schule.SchulNr)).thenReturn(entity1);
		when(mapper.toDomain(dto2, null, schule.SchulNr)).thenReturn(entity2);
		when(repository.create(List.of(entity1, entity2))).thenReturn(List.of(entity1, entity2));
		when(mapper.toApi(entity1, null, schule.ID)).thenReturn(apiModel1);
		when(mapper.toApi(entity2, null, schule.ID)).thenReturn(apiModel2);

		assertThat(service.createMultiple(List.of(dto1, dto2))).containsExactly(apiModel1, apiModel2);
	}

	@Test
	@DisplayName("createMultiple | Ist ein Eintrag ungültig, wird keiner erstellt")
	void createMultiple_invalid() {
		final var dto1 = new SchuelerBisherigeSchuleCreateRequest();
		dto1.idSchule = schule.ID;
		final var dto2 = new SchuelerBisherigeSchuleCreateRequest();
		dto2.idSchule = schule.ID;
		dto2.datumVon = "2024-08-01";
		dto2.datumBis = "2023-08-01";
		final var dtos = List.of(dto1, dto2);
		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(mapper.toDomain(dto1, null, schule.SchulNr)).thenReturn(new DTOSchuelerAbgaenge(1L, 5L));

		assertThatThrownBy(() -> service.createMultiple(dtos)).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(repository);
	}

	@Test
	@DisplayName("getAllByIdSchueler | Leere Liste")
	void getAllByIdSchueler_emptyList() {
		final var idSchueler = 99L;

		when(dataSchulen.getAllEntities()).thenReturn(List.of());
		when(entlassgrundService.getIdsByBezeichnung()).thenReturn(Map.of());
		when(repository.getAllByIdSchueler(idSchueler)).thenReturn(List.of());

		final var result = service.getAllByIdSchueler(idSchueler);

		assertThat(result).isNotNull().isEmpty();
		verify(repository, times(1)).getAllByIdSchueler(idSchueler);
	}

	@Test
	@DisplayName("getAllByIdSchueler | Schule und Entlassgrund unbekannt → IDs sind null")
	void getAllByIdSchueler_unknownSchuleAndEntlassgrund_idsAreNull() {
		final var idSchueler = 1L;
		final var entity = new DTOSchuelerAbgaenge(1L, idSchueler);
		entity.schulnummer = "999999";          // nicht im Katalog
		entity.bezeichnungEntlassgrund = "Unbekannt"; // nicht im Katalog

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(dataSchulen.getAllEntities()).thenReturn(List.of(schule));
		when(entlassgrundService.getIdsByBezeichnung()).thenReturn(Map.of(entlassgrund.bezeichnung, entlassgrund.id));
		when(repository.getAllByIdSchueler(idSchueler)).thenReturn(List.of(entity));
		when(mapper.toApi(entity, null, null)).thenReturn(apiModel);

		final var result = service.getAllByIdSchueler(idSchueler);

		assertThat(result).containsExactly(apiModel);
		verify(mapper, times(1)).toApi(entity, null, null);
	}

	@Test
	@DisplayName("getAllByIdSchueler | Schule und Entlassgrund null → IDs sind null")
	void getAllByIdSchueler_nullSchuleAndEntlassgrund_idsAreNull() {
		final var idSchueler = 1L;
		final var entity = new DTOSchuelerAbgaenge(1L, idSchueler);
		entity.schulnummer = null;
		entity.bezeichnungEntlassgrund = null;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(dataSchulen.getAllEntities()).thenReturn(List.of(schule));
		when(entlassgrundService.getIdsByBezeichnung()).thenReturn(Map.of(entlassgrund.bezeichnung, entlassgrund.id));
		when(repository.getAllByIdSchueler(idSchueler)).thenReturn(List.of(entity));
		when(mapper.toApi(entity, null, null)).thenReturn(apiModel);

		final var result = service.getAllByIdSchueler(idSchueler);

		assertThat(result).containsExactly(apiModel);
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create_success() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = schule.ID;
		dto.idEntlassgrund = entlassgrund.id;
		dto.datumVon = "2020-09-01";
		dto.datumBis = "2023-06-30";

		final var entity = new DTOSchuelerAbgaenge(1L, 42L);
		entity.schulnummer = schule.SchulNr;
		entity.bezeichnungEntlassgrund = entlassgrund.bezeichnung;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(entlassgrundService.getBezeichnungById(entlassgrund.id)).thenReturn(entlassgrund.bezeichnung);
		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(mapper.toDomain(dto, entlassgrund.bezeichnung, schule.SchulNr)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity, entlassgrund.id, schule.ID)).thenReturn(apiModel);

		final var result = service.create(dto);

		assertThat(result).isNotNull().isEqualTo(apiModel);
		verify(repository, times(1)).create(entity);
	}

	@Test
	@DisplayName("create | Erfolg ohne Entlassgrund")
	void create_successWithoutEntlassgrund() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = schule.ID;
		dto.idEntlassgrund = null;
		dto.datumVon = null;
		dto.datumBis = null;

		final var entity = new DTOSchuelerAbgaenge(1L, 42L);
		entity.schulnummer = schule.SchulNr;
		entity.bezeichnungEntlassgrund = null;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(mapper.toDomain(dto, null, schule.SchulNr)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity, null, schule.ID)).thenReturn(apiModel);

		final var result = service.create(dto);

		assertThat(result).isEqualTo(apiModel);
	}

	@Test
	@DisplayName("create | idSchule null → BAD_REQUEST")
	void create_idSchuleNull_throwsBadRequest() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = null;
		dto.idEntlassgrund = null;

		assertThatThrownBy(() -> service.create(dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("idSchule ist ein Pflichtfeld")
				.extracting("status")
				.isEqualTo(Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | idSchule nicht gefunden → NOT_FOUND")
	void create_idSchuleNotFound_throwsNotFound() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = 999L;
		dto.idEntlassgrund = null;

		when(dataSchulen.getEntityById(999L))
				.thenThrow(new ApiOperationException(Response.Status.NOT_FOUND, "999"));

		assertThatThrownBy(() -> service.create(dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("999")
				.extracting("status")
				.isEqualTo(Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("create | idEntlassgrund nicht gefunden → NOT_FOUND")
	void create_idEntlassgrundNotFound_throwsNotFound() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = schule.ID;
		dto.idEntlassgrund = 999L;

		when(entlassgrundService.getBezeichnungById(999L))
				.thenThrow(new ApiOperationException(Response.Status.NOT_FOUND, "999"));

		assertThatThrownBy(() -> service.create(dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("999")
				.extracting("status")
				.isEqualTo(Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("create | datumBis vor datumVon → BAD_REQUEST")
	void create_datumBisBeforeDatumVon_throwsBadRequest() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = schule.ID;
		dto.idEntlassgrund = null;
		dto.datumVon = "2023-06-01";
		dto.datumBis = "2022-01-01";

		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);

		assertThatThrownBy(() -> service.create(dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("Enddatum")
				.extracting("status")
				.isEqualTo(Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | datumVon gleich datumBis → gültig")
	void create_datumVonEqualsDatumBis_success() {
		final var dto = new SchuelerBisherigeSchuleCreateRequest();
		dto.idSchule = schule.ID;
		dto.idEntlassgrund = null;
		dto.datumVon = "2023-06-01";
		dto.datumBis = "2023-06-01";

		final var entity = new DTOSchuelerAbgaenge(1L, 42L);
		entity.schulnummer = schule.SchulNr;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(mapper.toDomain(dto, null, schule.SchulNr)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity, null, schule.ID)).thenReturn(apiModel);

		assertThat(service.create(dto)).isEqualTo(apiModel);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg – alle Felder gesetzt")
	void patch_success_allFieldsSet() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.of(schule.ID);
		dto.idEntlassgrund = JsonNullable.of(entlassgrund.id);
		dto.datumVon = JsonNullable.of("2020-09-01");
		dto.datumBis = JsonNullable.of("2023-06-30");

		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;
		entity.bezeichnungEntlassgrund = entlassgrund.bezeichnung;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(repository.getById(id)).thenReturn(entity);
		when(dataSchulen.getEntityById(schule.ID)).thenReturn(schule);
		when(entlassgrundService.getBezeichnungById(entlassgrund.id)).thenReturn(entlassgrund.bezeichnung);
		when(mapper.toApi(entity, entlassgrund.id, schule.ID)).thenReturn(apiModel);

		final var result = service.patch(id, dto);

		assertThat(result).isNotNull().isEqualTo(apiModel);
		verify(repository, times(1)).getById(id);
		verify(mapper, times(1)).patch(dto, entity);
	}

	@Test
	@DisplayName("patch | Erfolg – keine optionalen Felder gesetzt")
	void patch_success_noOptionalFieldsSet() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.undefined();
		dto.idEntlassgrund = JsonNullable.undefined();
		dto.datumVon = JsonNullable.undefined();
		dto.datumBis = JsonNullable.undefined();

		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;
		entity.bezeichnungEntlassgrund = entlassgrund.bezeichnung;
		entity.datumVon = "2020-09-01";
		entity.datumBis = "2023-06-30";

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(repository.getById(id)).thenReturn(entity);
		when(dataSchulen.getEntityBySchulnummer(schule.SchulNr)).thenReturn(schule);
		when(entlassgrundService.getIdByBezeichnung(entlassgrund.bezeichnung)).thenReturn(entlassgrund.id);
		when(mapper.toApi(entity, entlassgrund.id, schule.ID)).thenReturn(apiModel);

		final var result = service.patch(id, dto);

		assertThat(result).isEqualTo(apiModel);
	}

	@Test
	@DisplayName("patch | Erfolg – ohne gespeicherten Entlassgrund")
	void patch_success_ohneEntlassgrund() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.datumVon = JsonNullable.of("2020-09-01");

		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;

		final var apiModel = mock(SchuelerSchulbesuchSchule.class);

		when(repository.getById(id)).thenReturn(entity);
		when(dataSchulen.getEntityBySchulnummer(schule.SchulNr)).thenReturn(schule);
		when(mapper.toApi(entity, null, schule.ID)).thenReturn(apiModel);

		assertThat(service.patch(id, dto)).isEqualTo(apiModel);
		verifyNoInteractions(entlassgrundService);
	}

	@Test
	@DisplayName("patch | idSchule nicht gefunden → NOT_FOUND")
	void patch_idSchuleNotFound_throwsNotFound() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.of(999L);
		dto.idEntlassgrund = JsonNullable.undefined();
		dto.datumVon = JsonNullable.undefined();
		dto.datumBis = JsonNullable.undefined();

		final var entity = new DTOSchuelerAbgaenge(id, 42L);

		when(repository.getById(id)).thenReturn(entity);
		when(dataSchulen.getEntityById(999L))
				.thenThrow(new ApiOperationException(Response.Status.NOT_FOUND, "999"));

		assertThatThrownBy(() -> service.patch(id, dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("999")
				.extracting("status")
				.isEqualTo(Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("patch | idSchule null → BAD_REQUEST")
	void patch_idSchuleNull_throwsBadRequest() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.of(null);
		dto.idEntlassgrund = JsonNullable.undefined();
		dto.datumVon = JsonNullable.undefined();
		dto.datumBis = JsonNullable.undefined();

		final var entity = new DTOSchuelerAbgaenge(id, 42L);

		when(repository.getById(id)).thenReturn(entity);

		assertThatThrownBy(() -> service.patch(id, dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("idSchule ist ein Pflichtfeld")
				.extracting("status")
				.isEqualTo(Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | idEntlassgrund nicht gefunden → NOT_FOUND")
	void patch_idEntlassgrundNotFound_throwsNotFound() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.undefined();
		dto.idEntlassgrund = JsonNullable.of(999L);
		dto.datumVon = JsonNullable.undefined();
		dto.datumBis = JsonNullable.undefined();

		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;

		when(repository.getById(id)).thenReturn(entity);
		when(entlassgrundService.getBezeichnungById(999L))
				.thenThrow(new ApiOperationException(Response.Status.NOT_FOUND, "999"));

		assertThatThrownBy(() -> service.patch(id, dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("999")
				.extracting("status")
				.isEqualTo(Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("patch | datumBis vor datumVon (dto-Werte) → BAD_REQUEST")
	void patch_datumBisBeforeDatumVon_fromDto_throwsBadRequest() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.undefined();
		dto.idEntlassgrund = JsonNullable.undefined();
		dto.datumVon = JsonNullable.of("2023-06-01");
		dto.datumBis = JsonNullable.of("2022-01-01");
		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;
		when(repository.getById(id)).thenReturn(entity);

		assertThatThrownBy(() -> service.patch(id, dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("Enddatum")
				.extracting("status")
				.isEqualTo(Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | datumBis vor datumVon (Entity-Fallback) → BAD_REQUEST")
	void patch_datumBisBeforeDatumVon_fromEntityFallback_throwsBadRequest() {
		final var id = 1L;
		final var dto = new SchuelerBisherigeSchulePatchRequest();
		dto.idSchule = JsonNullable.undefined();
		dto.idEntlassgrund = JsonNullable.undefined();
		dto.datumVon = JsonNullable.undefined();
		dto.datumBis = JsonNullable.of("2019-01-01"); // vor entity.datumVon
		final var entity = new DTOSchuelerAbgaenge(id, 42L);
		entity.schulnummer = schule.SchulNr;
		entity.datumVon = "2020-09-01";
		entity.datumBis = null;
		when(repository.getById(id)).thenReturn(entity);



		assertThatThrownBy(() -> service.patch(id, dto))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("Enddatum")
				.extracting("status")
				.isEqualTo(Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// delete
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("delete | Erfolg mit mehreren IDs")
	void delete_success() {
		final var ids = List.of(1L, 2L, 3L);
		final var entity1 = new DTOSchuelerAbgaenge(1L, 42L);
		final var entity2 = new DTOSchuelerAbgaenge(2L, 42L);
		final var entity3 = new DTOSchuelerAbgaenge(3L, 42L);
		final var entities = List.of(entity1, entity2, entity3);
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = service.delete(ids);

		assertThat(result)
				.isNotNull()
				.hasSize(3)
				.allSatisfy(response -> assertThat(response.success).isTrue())
				.extracting("id", Long.class)
				.containsExactly(1L, 2L, 3L);

		verify(repository, times(1)).findListByIds(ids);
		verify(repository, times(1)).delete(entities);
	}

	@Test
	@DisplayName("delete | Leere Liste")
	void delete_emptyList() {
		final var ids = List.<Long>of();
		when(repository.findListByIds(ids)).thenReturn(List.of());

		final var result = service.delete(ids);

		assertThat(result).isNotNull().isEmpty();
		verify(repository, times(1)).findListByIds(ids);
	}

	@Test
	@DisplayName("delete | Ergebnis ist nach ID sortiert")
	void delete_resultIsSortedById() {
		final var ids = List.of(3L, 1L, 2L);
		final var entity1 = new DTOSchuelerAbgaenge(3L, 42L);
		final var entity2 = new DTOSchuelerAbgaenge(1L, 42L);
		final var entity3 = new DTOSchuelerAbgaenge(2L, 42L);
		final var entities = List.of(entity1, entity2, entity3);
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = service.delete(ids);

		assertThat(result)
				.extracting("id", Long.class)
				.containsExactly(1L, 2L, 3L);
	}
}
