package de.svws_nrw.service.lehrer.stammdaten;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.types.PersonalTyp;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrer;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.lehrer.stammdaten.LehrerStammdatenMapper;
import de.svws_nrw.mapper.schule.schulleitung.SchulleitungMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepository;
import de.svws_nrw.repo.schule.kataloge.ortsteil.OrtsteilRepository;
import de.svws_nrw.repo.schule.schulleitung.SchulleitungRepository;
import de.svws_nrw.service.lehrer.einwilligung.LehrerEinwilligungService;
import de.svws_nrw.service.lehrer.foto.LehrerFotoService;
import de.svws_nrw.service.lehrer.lernplattform.LehrerLernplattformService;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenService;
import jakarta.ws.rs.core.Response;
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
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.jackson.nullable.JsonNullableModule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests für das Patchen der Stammdaten mehrerer Lehrkräfte.
 */
@ExtendWith(MockitoExtension.class)
class LehrerStammdatenPatchMultipleTest {

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private SchulleitungRepository schulleitungRepository;

	@Mock
	private OrtRepository ortRepository;

	@Mock
	private OrtsteilRepository ortsteilRepository;

	@Mock
	private EigeneSchuleRepository eigeneSchuleRepository;

	@Mock
	private LehrerFotoService fotoService;

	@Mock
	private LehrerLernplattformService lernplattformService;

	@Mock
	private LehrerEinwilligungService einwilligungService;

	@Mock
	private LehrerPersonalabschnittsdatenService personalabschnittsdatenService;

	private LehrerStammdatenService service;
	private MockedStatic<TransactionSupport> transactionSupport;
	private DTOLehrer lehrer1;
	private DTOLehrer lehrer2;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		lehrer1 = new DTOLehrer(1L, "MUS", "Mustermann");
		lehrer1.PersonTyp = PersonalTyp.LEHRKRAFT;
		lehrer2 = new DTOLehrer(2L, "BEI", "Beispiel");
		lehrer2.PersonTyp = PersonalTyp.LEHRKRAFT;
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		service = new LehrerStammdatenService(
				new LehrerStammdatenRepositories(lehrerRepository, schulleitungRepository, ortRepository, ortsteilRepository, eigeneSchuleRepository),
				fotoService, lernplattformService, einwilligungService, personalabschnittsdatenService,
				LehrerStammdatenMapper.INSTANCE, SchulleitungMapper.INSTANCE);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static LehrerStammdatenBatchPatchRequest request(final long id) {
		final var request = new LehrerStammdatenBatchPatchRequest();
		request.id = id;
		return request;
	}

	@Test
	@DisplayName("patcht mehrere Lehrkräfte in der Reihenfolge der Requests und lässt nicht gesetzte Felder unverändert")
	void patchMultiple() {
		when(lehrerRepository.findMapByIds(List.of(2L, 1L))).thenReturn(Map.of(1L, lehrer1, 2L, lehrer2));
		final var request1 = request(1L);
		request1.personalTyp = JsonNullable.of("SEKRETARIAT");
		final var request2 = request(2L);
		request2.istSichtbar = JsonNullable.of(false);

		final var result = service.patchMultiple(List.of(request2, request1));

		assertThat(result).extracting("id", "personalTyp", "istSichtbar", "nachname")
				.containsExactly(
						tuple(2L, "LEHRKRAFT", false, "Beispiel"),
						tuple(1L, "SEKRETARIAT", true, "Mustermann"));
	}

	@Test
	@DisplayName("eine leere Liste liefert ein leeres Ergebnis")
	void patchMultipleLeer() {
		assertThat(service.patchMultiple(List.of())).isEmpty();
	}

	@Test
	@DisplayName("fehlt eine Lehrkraft, so wird mit NOT_FOUND und den fehlenden IDs abgebrochen und nichts geändert")
	void patchMultipleNichtGefunden() {
		when(lehrerRepository.findMapByIds(List.of(1L, 99L, 99L))).thenReturn(Map.of(1L, lehrer1));
		final var request1 = request(1L);
		request1.amtsbezeichnung = JsonNullable.of("OStR");
		final var requests = List.of(request1, request(99L), request(99L));

		assertThatThrownBy(() -> service.patchMultiple(requests))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("[99]")
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
		assertThat(lehrer1.Amtsbezeichnung).isNull();
	}

	@Test
	@DisplayName("ein ungültiger Wert bricht ab, bevor eine Lehrkraft geändert wird")
	void patchMultipleUngueltig() {
		when(lehrerRepository.findMapByIds(List.of(1L, 2L))).thenReturn(Map.of(1L, lehrer1, 2L, lehrer2));
		final var request1 = request(1L);
		request1.amtsbezeichnung = JsonNullable.of("OStR");
		final var request2 = request(2L);
		request2.personalTyp = JsonNullable.of("GIBTSNICHT");
		final var requests = List.of(request1, request2);

		assertThatThrownBy(() -> service.patchMultiple(requests))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.CONFLICT);
		assertThat(lehrer1.Amtsbezeichnung).isNull();
	}

	@Test
	@DisplayName("dasselbe neue Kürzel für mehrere Lehrkräfte wird mit BAD_REQUEST abgelehnt")
	void patchMultipleKuerzelDoppelt() {
		when(lehrerRepository.findMapByIds(List.of(1L, 2L))).thenReturn(Map.of(1L, lehrer1, 2L, lehrer2));
		final var request1 = request(1L);
		request1.kuerzel = JsonNullable.of("NEU");
		final var request2 = request(2L);
		request2.kuerzel = JsonNullable.of("NEU");
		final var requests = List.of(request1, request2);

		assertThatThrownBy(() -> service.patchMultiple(requests))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		assertThat(lehrer1.Kuerzel).isEqualTo("MUS");
	}

	@Test
	@DisplayName("ein Foto wird der jeweiligen Lehrkraft zugeordnet")
	void patchMultipleFoto() {
		when(lehrerRepository.findMapByIds(List.of(2L))).thenReturn(Map.of(2L, lehrer2));
		final var request2 = request(2L);
		request2.foto = JsonNullable.of("bild");
		service.patchMultiple(List.of(request2));
		verify(fotoService).upsertOrDelete(2L, "bild");
	}

	@Test
	@DisplayName("der Request liest die ID aus dem JSON, beim einfachen Patch wird sie weiterhin ignoriert")
	void requestMitId() throws Exception {
		final var mapper = new ObjectMapper().registerModule(new JsonNullableModule());
		final var json = "{\"id\": 5, \"kuerzelStatistik\": \"X\", \"leitungsfunktionen\": [], \"titel\": \"Dr.\"}";
		final var request = mapper.readValue(json, LehrerStammdatenBatchPatchRequest.class);
		assertThat(request.id).isEqualTo(5L);
		assertThat(request.titel.get()).isEqualTo("Dr.");
		assertThat(mapper.readValue(json, LehrerStammdatenPatchRequest.class).titel.get()).isEqualTo("Dr.");
	}

}
