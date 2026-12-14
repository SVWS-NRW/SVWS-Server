package de.svws_nrw.data.schule;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.kataloge.SchulEintrag;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * Diese Klasse testet die Klasse {@link DataSchulen}.
 */
@DisplayName("Diese Klasse testet die Klasse DataSchulen")
@ExtendWith(MockitoExtension.class)
class DataSchulenTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private DataSchulen data;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		lenient().when(conn.getUser()).thenReturn(mock(Benutzer.class));
		lenient().when(conn.getUser().schuleGetSchuljahr()).thenReturn(2012);
	}

	@Test
	@DisplayName("setAttributesNotPatchable: id")
	void setAttributesNotPatchableId() {
		when(this.conn.queryByKey(DTOSchuleNRW.class, 1L)).thenReturn(mock(DTOSchuleNRW.class));

		assertThatException()
				.isThrownBy(() -> this.data.patch(1L, Map.of("id", 1L)))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Folgende Attribute werden für ein Patch nicht zugelassen: id.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("setAttributesRequiredOnCreation: schulnummerStatistik")
	void setAttributesRequiredOnCreationSchulnummerStatistik() {
		assertThatException()
				.isThrownBy(() -> this.data.add(Map.of("schulnummerStatistik", "1234")))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Es werden weitere Attribute (kurzbezeichnung,name) benötigt, damit die Entität erstellt werden kann.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("setAttributesRequiredOnCreation: kurzbezeichnung")
	void setAttributesRequiredOnCreationKurzbezeichnung() {
		assertThatException()
				.isThrownBy(() -> this.data.add(Map.of("kurzbezeichnung", "Lemgo")))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Es werden weitere Attribute (name,schulnummerStatistik) benötigt, damit die Entität erstellt werden kann.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("setAttributesRequiredOnCreation: name")
	void setAttributesRequiredOnCreationName() {
		assertThatException()
				.isThrownBy(() -> this.data.add(Map.of("name", "Mustermann Gymnasium")))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Es werden weitere Attribute (kurzbezeichnung,schulnummerStatistik) benötigt, damit die Entität erstellt werden kann.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("initDTO | Erfolgreiches Update der ID")
	void initDTOSuccess() throws ApiOperationException {
		final var dtoSchuleNRW = new DTOSchuleNRW(1L, "");

		this.data.initDTO(dtoSchuleNRW, 2L, null);

		assertThat(dtoSchuleNRW.ID).isEqualTo(2L);
	}

	@Test
	@DisplayName("getAll")
	void getAllSuccess() {
		final var dtoSchuleNRW1 = new DTOSchuleNRW(1L, "123");
		final var dtoSchuleNRW2 = new DTOSchuleNRW(3L, "456");
		when(this.conn.queryAll(DTOSchuleNRW.class)).thenReturn(List.of(dtoSchuleNRW1, dtoSchuleNRW2));
		@SuppressWarnings("unchecked")
		final TypedQuery<String> mockQuery = mock(TypedQuery.class);
		when(mockQuery.setParameter(eq("schulnummern"), any())).thenReturn(mockQuery);
		when(mockQuery.getResultList()).thenReturn(List.of("123"));
		when(conn.query(anyString(), eq(String.class))).thenReturn(mockQuery);

		final var result = this.data.getAll();

		assertThat(result)
				.hasSize(2)
				.satisfiesExactly(
						f1 -> assertThat(f1)
								.isInstanceOf(SchulEintrag.class)
								.hasFieldOrPropertyWithValue("referenziertInAnderenTabellen", true),
						f2 -> assertThat(f2)
								.isInstanceOf(SchulEintrag.class)
								.hasFieldOrPropertyWithValue("referenziertInAnderenTabellen", false)
				);
	}

	@Test
	@DisplayName("getAll | Datenbank leer")
	void getAllEmpty() {
		when(this.conn.queryAll(DTOSchuleNRW.class)).thenReturn(Collections.emptyList());

		verify(this.conn, never()).query(anyString(), eq(Long.class));
		assertThat(this.data.getAll()).isEmpty();
	}

	@Test
	@DisplayName("getList | Erfolg")
	void getListTest() {
		final var dtoWithKuerzel = new DTOSchuleNRW(1L, "123");
		dtoWithKuerzel.Kuerzel = "abc";
		final var dtoWithoutKuerzel = new DTOSchuleNRW(3L, "456");
		when(this.conn.queryAll(DTOSchuleNRW.class)).thenReturn(List.of(dtoWithKuerzel, dtoWithoutKuerzel));
		@SuppressWarnings("unchecked")
		final TypedQuery<String> mockQuery = mock(TypedQuery.class);
		when(conn.query(anyString(), eq(String.class))).thenReturn(mockQuery);
		when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
		when(mockQuery.getResultList()).thenReturn(Collections.emptyList());

		final var result = this.data.getList();

		assertThat(result).hasSize(1)
				.isInstanceOf(List.class)
				.hasOnlyElementsOfType(SchulEintrag.class);
	}

	@Test
	@DisplayName("getById | Erfolg")
	void getByIdTest() throws ApiOperationException {
		final var dtoSchuleNRW = getDtoSchuleNRW();
		when(this.conn.queryByKey(DTOSchuleNRW.class, dtoSchuleNRW.ID)).thenReturn(dtoSchuleNRW);
		when(this.conn.getUser()).thenReturn(mock(Benutzer.class));

		assertThat(data.getById(dtoSchuleNRW.ID))
				.isInstanceOf(SchulEintrag.class)
				.hasFieldOrPropertyWithValue("id", dtoSchuleNRW.ID);
	}

	@Test
	@DisplayName("getById | Kein Eintrag mit der Id")
	void getByIdNotFound() {
		final Throwable throwable = catchThrowable(() -> data.getById(1L));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Es wurde kein Eintrag im Katalog der Schulen mit der ID 1 gefunden.")
				.hasFieldOrPropertyWithValue("Status", Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getById | ID null")
	void getByIdTestIdNull() {
		final Throwable throwable = catchThrowable(() -> data.getById(null));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Keine ID für die Schule übergeben.")
				.hasFieldOrPropertyWithValue("Status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("getLongId | Erfolg")
	void getLongId() {
		final var dto = getDtoSchuleNRW();

		assertThat(this.data.getLongId(dto)).isEqualTo(1L);
	}

	@Test
	@DisplayName("map | Erfolgreiches mapping")
	void mapSuccess() {
		final var dtoSchuleNRW = getDtoSchuleNRW();
		when(this.conn.getUser()).thenReturn(mock(Benutzer.class));

		assertThat(this.data.map(dtoSchuleNRW))
				.isInstanceOf(SchulEintrag.class)
				.hasFieldOrPropertyWithValue("id", 1L)
				.hasFieldOrPropertyWithValue("schulnummerStatistik", "123456")
				.hasFieldOrPropertyWithValue("idSchulform", 10000L)
				.hasFieldOrPropertyWithValue("strassenname", "RollercoasterRoad")
				.hasFieldOrPropertyWithValue("hausnummer", "42")
				.hasFieldOrPropertyWithValue("zusatzHausnummer", "0")
				.hasFieldOrPropertyWithValue("plz", "10317")
				.hasFieldOrPropertyWithValue("ort", "ein kleiner feiner nicht gemeiner Ort in NRW")
				.hasFieldOrPropertyWithValue("telefon", "01248163264")
				.hasFieldOrPropertyWithValue("fax", "fax??? :D")
				.hasFieldOrPropertyWithValue("email", "wieFaxNurBesser@mail.com")
				.hasFieldOrPropertyWithValue("schulleiter", "Herr Vorragend")
				.hasFieldOrPropertyWithValue("sortierung", 37)
				.hasFieldOrPropertyWithValue("istSichtbar", true);
	}

	@Test
	@DisplayName("map | erfolgreiches mapping, einige Werte bewusst null")
	void mapSomeValuesNull() {
		final var dtoSchuleNRW = new DTOSchuleNRW(1L, "");
		dtoSchuleNRW.SchulformNr = null;
		dtoSchuleNRW.Name = null;
		dtoSchuleNRW.Sortierung = null;
		dtoSchuleNRW.Sichtbar = null;

		assertThat(this.data.map(dtoSchuleNRW))
				.isInstanceOf(SchulEintrag.class)
				.hasFieldOrPropertyWithValue("idSchulform", null)
				.hasFieldOrPropertyWithValue("name", "")
				.hasFieldOrPropertyWithValue("sortierung", 32000)
				.hasFieldOrPropertyWithValue("istSichtbar", false);
	}

	@Test
	@DisplayName("map | SchulformNr unbekannt")
	void mapSchulformNrIsNull() {
		final var dto = new DTOSchuleNRW(1L, "123");
		dto.SchulformNr = "UNGUELTIG";

		final SchulEintrag result = this.data.map(dto);

		assertThat(result)
				.isInstanceOf(SchulEintrag.class)
				.hasFieldOrPropertyWithValue("idSchulform", null);
	}

	private static Stream<Arguments> provideMappingAttributes() {
		return Stream.of(
				arguments("id", 35),
				arguments("schulnummerStatistik", "123456"),
				arguments("kuerzel", "1234567890"),
				arguments("kurzbezeichnung", "eine ganz kurze be"),
				arguments("name", "Telefonmann"),
				arguments("strassenname", "CoasterRollerStr"),
				arguments("hausnummer", "101"),
				arguments("zusatzHausnummer", "a"),
				arguments("plz", "31514"),
				arguments("ort", "Dorf"),
				arguments("telefon", "12345678"),
				arguments("fax", "hmm"),
				arguments("email", "mail@mail.com"),
				arguments("schulleiter", "Herr Lehrer"),
				arguments("sortierung", 101),
				arguments("istSichtbar", true),
				arguments("unknownArgument", "oh oh ! das wollen wir auf keinen Fall!")
		);
	}


	@ParameterizedTest
	@DisplayName("mapAttribute | erfolgreiches mapping")
	@MethodSource("provideMappingAttributes")
	void mapAttributeTest(final String key, final Object value) {
		final var expectedDTO = new DTOSchuleNRW(1L, "123456");

		final var throwable = catchThrowable(() -> this.data.mapAttribute(expectedDTO, key, value, null));

		switch (key) {
			case "id" -> assertThat(throwable)
					.isInstanceOf(ApiOperationException.class)
					.hasMessage("Die ID 35 des Patches ist null oder stimmt nicht mit der ID 1 in der Datenbank überein.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
			case "schulnummerStatistik" -> assertThat(expectedDTO.SchulNr).isEqualTo(value);
			case "kuerzel" -> assertThat(expectedDTO.Kuerzel).isEqualTo(value);
			case "kurzbezeichnung" -> assertThat(expectedDTO.KurzBez).isEqualTo(value);
			case "name" -> assertThat(expectedDTO.Name).isEqualTo(value);
			case "strassenname" -> assertThat(expectedDTO.Strassenname).isEqualTo(value);
			case "hausnummer" -> assertThat(expectedDTO.HausNr).isEqualTo(value);
			case "zusatzHausnummer" -> assertThat(expectedDTO.HausNrZusatz).isEqualTo(value);
			case "plz" -> assertThat(expectedDTO.PLZ).isEqualTo(value);
			case "ort" -> assertThat(expectedDTO.Ort).isEqualTo(value);
			case "telefon" -> assertThat(expectedDTO.Telefon).isEqualTo(value);
			case "fax" -> assertThat(expectedDTO.Fax).isEqualTo(value);
			case "email" -> assertThat(expectedDTO.Email).isEqualTo(value);
			case "schulleiter" -> assertThat(expectedDTO.Schulleiter).isEqualTo(value);
			case "sortierung" -> assertThat(expectedDTO.Sortierung).isEqualTo(value);
			case "istSichtbar" -> assertThat(expectedDTO.Sichtbar).isEqualTo(value);
			default -> assertThat(throwable)
					.isInstanceOf(ApiOperationException.class)
					.hasMessageStartingWith("Die Daten des Patches enthalten das unbekannte Attribut")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		}
	}

	@Test
	@DisplayName("mapAttribute | idSchulform | Erfolg")
	void mapAttributeTest_idSchulform() throws ApiOperationException {
		final var expectedDTO = new DTOSchuleNRW(1L, "123456");
		expectedDTO.SchulNr_SIM = "123456";

		this.data.mapAttribute(expectedDTO, "idSchulform", 10000L, null);

		assertThat(expectedDTO)
				.hasFieldOrPropertyWithValue("SchulformBez", "Realschule")
				.hasFieldOrPropertyWithValue("SchulformKrz", "R")
				.hasFieldOrPropertyWithValue("SchulformNr", "10");
	}

	@Test
	@DisplayName("mapAttribute | wrong idSchulform")
	void mapAttributeTest_WrongIdSchulform() {
		final var expectedDTO = new DTOSchuleNRW(1L, "123456");
		expectedDTO.SchulNr_SIM = "123456";

		final var throwable = catchThrowable(() -> this.data.mapAttribute(expectedDTO, "idSchulform", 1L, null));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("SchulformKatalogEintrag mit der id 1 nicht gefunden")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("mapAttribute | idSchulform null")
	void mapAttributeTest_idSchulformNull() {
		final var expectedDTO = new DTOSchuleNRW(1L, "123456");

		this.data.mapAttribute(expectedDTO, "idSchulform", null, null);

		assertThat(expectedDTO)
				.hasFieldOrPropertyWithValue("SchulformBez", null)
				.hasFieldOrPropertyWithValue("SchulformKrz", null)
				.hasFieldOrPropertyWithValue("SchulformNr", null);
	}

	@Test
	@DisplayName("mapAttribute | updateSchulnummer | interne Schule | Erfolg")
	void mapAttributeTest_interneSchulnummer() {
		final var expectedDTO = new DTOSchuleNRW(1L, "1");

		this.data.mapAttribute(expectedDTO, "schulnummerStatistik", "123456", null);

		assertThat(expectedDTO)
				.hasFieldOrPropertyWithValue("SchulNr", "123456")
				.hasFieldOrPropertyWithValue("SchulNr_SIM", "123456");
	}

	@Test
	@DisplayName("mapAttribute | updateSchulnummer | SVWS-Testschule wie interne Schule | Erfolg")
	void mapAttributeTest_svwsTestschule() {
		final var expectedDTO = new DTOSchuleNRW(1L, "1");

		this.data.mapAttribute(expectedDTO, "schulnummerStatistik", "593001", null);

		assertThat(expectedDTO)
				.hasFieldOrPropertyWithValue("SchulNr", "593001")
				.hasFieldOrPropertyWithValue("SchulNr_SIM", "593001");
	}

	@ParameterizedTest
	@ValueSource(strings = { "593019", "590200", "12345", "1234567", "98765", "9876543" })
	@DisplayName("mapAttribute | updateSchulnummer | keine Schule in NRW und keine externe Schule")
	void mapAttributeTest_keineSchuleNRW(final String schulnummer) {
		final var expectedDTO = new DTOSchuleNRW(1L, "1");

		final var throwable = catchThrowable(() -> this.data.mapAttribute(expectedDTO, "schulnummerStatistik", schulnummer, null));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("map | SVWS-Testschule erhält die Schulform-ID aus dem Schulform-Katalog")
	void mapSvwsTestschuleSchulform() {
		final var dto = new DTOSchuleNRW(1L, "593001");
		dto.SchulNr_SIM = "593001";
		dto.SchulformNr = "02";
		final Benutzer benutzer = mock(Benutzer.class);
		when(benutzer.schuleGetSchuljahr()).thenReturn(2025);
		when(this.conn.getUser()).thenReturn(benutzer);

		assertThat(this.data.map(dto)).hasFieldOrPropertyWithValue("idSchulform", Schulform.G.daten(2025).id);
	}

	@Test
	@DisplayName("mapAttribute | updateSchulnummer | externe Schule | Erfolg")
	void mapAttributeTest_externeSchulnummer() {
		final var expectedDTO = new DTOSchuleNRW(123L, "1");

		this.data.mapAttribute(expectedDTO, "schulnummerStatistik", "987654", null);

		assertThat(expectedDTO)
				.hasFieldOrPropertyWithValue("SchulNr", "200123")
				.hasFieldOrPropertyWithValue("SchulNr_SIM", "987654");
	}

	@Test
	@DisplayName("mapAttribute | updateSchulnummer | falsche Schulnummer")
	void mapAttributeTest_wrongSchulnummer() {
		final var expectedDTO = new DTOSchuleNRW(1L, "1");

		final var throwable = catchThrowable(() -> this.data.mapAttribute(expectedDTO, "schulnummerStatistik", "222333", null));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Die Schulnummer 222333 ist ungültig. Gültige Schulnummern sind die einer Schule in NRW (sechsstellig, beginnend mit der Ziffer 1,"
						+ " oder eine SVWS-Testschule) oder sind sechsstellig und starten mit der Ziffer 9 (extern).")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("mapAttribute | updateSchulnummer | unverändert")
	void mapAttributeTest_schulnummerHasntChanged() throws ApiOperationException {
		final var expectedDTO = new DTOSchuleNRW(1L, "123456");

		this.data.mapAttribute(expectedDTO, "schulnummerStatistik", "123456", null);

		assertThat(expectedDTO).hasFieldOrPropertyWithValue("SchulNr", "123456");
	}


	@Test
	@DisplayName("mapAttribute | kuerzel doppelt vergeben")
	void mapAttributeTest_duplicatedKuerzel() {
		final var schuleABC = new DTOSchuleNRW(1L, "2");
		schuleABC.Kuerzel = "abc";
		when(this.conn.queryAll(DTOSchuleNRW.class))
				.thenReturn(List.of(schuleABC));

		final var throwable = catchThrowable(() -> this.data.mapAttribute(new DTOSchuleNRW(2L, "123"), "kuerzel", "ABC", null));

		assertThat(throwable)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Das Kuerzel ABC ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("Status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("mapAttribute | kuerzel ist null")
	void mapAttributeTest_kuerzelNull() throws ApiOperationException {
		final var schule = new DTOSchuleNRW(1L, "123");
		schule.Kuerzel = "kuerzel";

		this.data.mapAttribute(schule, "kuerzel", null, null);

		assertThat(schule.Kuerzel).isNull();
	}

	@Test
	@DisplayName("mapAttribute | kuerzel ist empty")
	void mapAttributeTest_kuerzelEmpty() throws ApiOperationException {
		final var schule = new DTOSchuleNRW(1L, "123");
		schule.Kuerzel = "kuerzel";

		this.data.mapAttribute(schule, "kuerzel", "", null);

		assertThat(schule.Kuerzel).isNull();
	}

	@Test
	@DisplayName("checkBeforeDeletionWithLongIdOperationResponse | referenziert")
	void checkBeforeDeletionWithLongIdOperationResponseReferenziert() {
		@SuppressWarnings("unchecked")
		final TypedQuery<String> queryMock = mock(TypedQuery.class);
		when(queryMock.setParameter(eq("schulnummern"), any())).thenReturn(queryMock);
		when(queryMock.getResultList()).thenReturn(List.of("123456"));
		when(conn.query(anyString(), eq(String.class))).thenReturn(queryMock);
		final var response = new LongIdOperationResponse();
		response.id = 1L;
		response.success = true;
		final var responses = Map.of(response.id, response);
		final var dto = getDtoSchuleNRW();

		this.data.checkBeforeDeletionWithLongIdOperationResponse(List.of(dto), responses);

		assertThat(responses.get(1L))
				.hasFieldOrPropertyWithValue("success", false)
				.extracting(r -> r.log.getFirst())
				.isEqualTo("Die Schule mit der Kurzbezeichnung Herder Schule ist in der Datenbank referenziert und kann daher nicht gelöscht werden");
	}

	@Test
	@DisplayName("checkBeforeDeletionWithLongIdOperationResponse | nicht referenziert")
	void checkBeforeDeletionWithLongIdOperationResponseNichtReferenziert() {
		@SuppressWarnings("unchecked")
		final TypedQuery<String> queryMock = mock(TypedQuery.class);
		when(queryMock.setParameter(eq("schulnummern"), any())).thenReturn(queryMock);
		when(queryMock.getResultList()).thenReturn(Collections.emptyList());
		when(conn.query(anyString(), eq(String.class))).thenReturn(queryMock);
		final var response = new LongIdOperationResponse();
		response.id = 1L;
		response.success = true;
		final var responses = Map.of(response.id, response);
		final var dto = getDtoSchuleNRW();

		this.data.checkBeforeDeletionWithLongIdOperationResponse(List.of(dto), responses);

		assertThat(responses.get(1L))
				.hasFieldOrPropertyWithValue("success", true);
		assertThat(responses.get(1L).log).isEmpty();
	}

	private static DTOSchuleNRW getDtoSchuleNRW() {
		final var dtoSchuleNRW = new DTOSchuleNRW(1L, "123");
		dtoSchuleNRW.SchulNr = "123456";
		dtoSchuleNRW.SchulNr_SIM = "123456";
		dtoSchuleNRW.SchulformNr = "10";
		dtoSchuleNRW.Name = "Schöne Schule";
		dtoSchuleNRW.KurzBez = "Herder Schule";
		dtoSchuleNRW.SchulformNr = "10";
		dtoSchuleNRW.Strassenname = "RollercoasterRoad";
		dtoSchuleNRW.HausNr = "42";
		dtoSchuleNRW.HausNrZusatz = "0";
		dtoSchuleNRW.PLZ = "10317";
		dtoSchuleNRW.Ort = "ein kleiner feiner nicht gemeiner Ort in NRW";
		dtoSchuleNRW.Telefon = "01248163264";
		dtoSchuleNRW.Fax = "fax??? :D";
		dtoSchuleNRW.Email = "wieFaxNurBesser@mail.com";
		dtoSchuleNRW.Schulleiter = "Herr Vorragend";
		dtoSchuleNRW.Sortierung = 37;
		dtoSchuleNRW.Sichtbar = true;
		return dtoSchuleNRW;
	}
}
