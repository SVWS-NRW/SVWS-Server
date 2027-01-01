package de.svws_nrw.service.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link AbschlussService}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den AbschlussService")
class AbschlussServiceTest {

	private static final long ID_LERNABSCHNITT = 100;
	private static final long ID_ABSCHNITT = 12;
	private static final long ID_KLASSE = 10;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private EigeneSchuleRepository schuleRepository;

	@Mock
	private SchuelerLernabschnittRepository schuelerLernabschnittRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	private DTOEigeneSchule schule;

	private int schuljahr = 2026;

	private AbschlussService service;

	private DTOSchuelerLernabschnittsdaten lernabschnitt;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(any(Supplier.class)))
				.thenAnswer(invocation -> invocation.<Supplier<?>>getArgument(0).get());
		service = new AbschlussService(schuljahresabschnitteRepository, schuleRepository, schuelerLernabschnittRepository, benutzerKompetenzService);

		schule = new DTOEigeneSchule(1L, 0L, 0L, false, 0L, false, false, 0L, 0L);
		schule.SchulformKuerzel = "GE";
		lenient().when(schuleRepository.getFirst()).thenReturn(schule);
		lenient().when(schuljahresabschnitteRepository.getById(ID_ABSCHNITT)).thenAnswer(invocation -> new DTOSchuljahresabschnitte(ID_ABSCHNITT, schuljahr, 2));
		lernabschnitt = new DTOSchuelerLernabschnittsdaten(ID_LERNABSCHNITT, 1L, ID_ABSCHNITT, false, false, 0L);
		lernabschnitt.ASDJahrgang = "10";
		lernabschnitt.Klassen_ID = ID_KLASSE;
		when(schuelerLernabschnittRepository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(lernabschnitt));
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private static AbschlussPatchRequest createPatch() {
		final var patch = new AbschlussPatchRequest();
		patch.idAbschlussart = JsonNullable.of(1L);
		return patch;
	}

	@Test
	@DisplayName("patch | prüft die Kompetenz für die Klasse des Lernabschnittes und speichert die Änderung")
	void patch_checksKompetenzAndSaves() {
		final var result = service.patch(ID_LERNABSCHNITT, createPatch());

		assertThat(result.idAbschlussart).isEqualTo(1L);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
		verify(schuelerLernabschnittRepository).update(lernabschnitt);
		verify(schuleRepository, times(1)).getFirst();
		verify(schuljahresabschnitteRepository, times(1)).getById(ID_ABSCHNITT);
	}

	@Test
	@DisplayName("patch | ohne Kompetenz für die Klasse des Lernabschnittes wird nichts geändert")
	void patch_ohneKompetenz() {
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
		final var patch = createPatch();

		assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patch)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.FORBIDDEN);
		assertThat(lernabschnitt.AbschlussArt).isNull();
		verify(schuelerLernabschnittRepository, never()).update(lernabschnitt);
	}

	private static long id(final SchulabschlussAllgemeinbildend abschluss) {
		return abschluss.daten(2026).id;
	}

	private static long id(final Versetzungsvermerk vermerk) {
		return vermerk.daten(2026).id;
	}

	@Test
	@DisplayName("getByIdLernabschnitt | Gesamtschule: Schüler, Versetzungsvermerk und Nachprüfungsfächer werden ergänzt")
	void getByIdLernabschnitt_gesamtschule() {
		lernabschnitt.PruefOrdnung = "GE/APO-SI20/5-10";
		lernabschnitt.Abschluss = "GE/APO-SI20/MSA";
		lernabschnitt.VersetzungKrz = "A";
		lernabschnitt.MoeglNPFaecher = "BI, KU";

		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

		assertThat(result.idSchueler).isEqualTo(1L);
		assertThat(result.pruefungsordnung).isEqualTo("APO-SI20");
		assertThat(result.idAbschluss).isEqualTo(id(SchulabschlussAllgemeinbildend.MSA));
		assertThat(result.idVersetzungsvermerk).isEqualTo(id(Versetzungsvermerk.ABSCHLUSS));
		assertThat(result.npFaecher).containsExactly("BI", "KU");
	}

	@Test
	@DisplayName("getByIdLernabschnitt | Realschule: auch in Jahrgängen ohne Abschluss")
	void getByIdLernabschnitt_realschule() {
		schule.SchulformKuerzel = "R";
		lernabschnitt.ASDJahrgang = "07";
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		lernabschnitt.AbschlussArt = 0;
		lernabschnitt.VersetzungKrz = "V";

		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

		assertThat(result.pruefungsordnung).isEqualTo("APO-SI05");
		assertThat(result.idAbschluss).isNull();
		assertThat(result.idAbschlussart).isZero();
		assertThat(result.idVersetzungsvermerk).isEqualTo(id(Versetzungsvermerk.VERSETZT));
		assertThat(result.npFaecher).isEmpty();
	}

	@ParameterizedTest
	@DisplayName("getByIdLernabschnitt | auch ältere Kürzel werden den Abschlüssen zugeordnet")
	@CsvSource({ "HA, HA9", "HA10, HA10", "FOR, MSA", "FORQ-E, MSA_Q", "FORQ-Q, MSA_Q1", "ESA, HA9", "MSAQ-Q, MSA_Q1" })
	void getByIdLernabschnitt_aeltereKuerzel(final String kuerzel, final SchulabschlussAllgemeinbildend abschluss) {
		for (final String schulform : List.of("R", "GE")) {
			schule.SchulformKuerzel = schulform;
			lernabschnitt.PruefOrdnung = schulform + "/APO-SI05/5-10";
			lernabschnitt.Abschluss = schulform + "/APO-SI05/" + kuerzel;
			lernabschnitt.PrognoseAbschluss = lernabschnitt.Abschluss;

			final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

			assertThat(result.idAbschluss).isEqualTo(id(abschluss));
			assertThat(result.idAbschlussQuartalsprognose).isEqualTo(id(abschluss));
			assertThat(result.kuerzelAbschlussNichtZugeordnet).isNull();
		}
	}

	@ParameterizedTest
	@DisplayName("getByIdLernabschnitt | eine Angabe, die keinem Abschluss zugeordnet werden kann, ist erkennbar")
	@CsvSource({ "R/APO-SI05/5-10, R/APO-SI05/AGZ_FSL", "AOSF-SI05, AOSF-SI05/HA" })
	void getByIdLernabschnitt_nichtZugeordnet(final String pruefungsordnung, final String abschluss) {
		schule.SchulformKuerzel = "R";
		lernabschnitt.PruefOrdnung = pruefungsordnung;
		lernabschnitt.Abschluss = abschluss;

		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

		assertThat(result.idAbschluss).isNull();
		assertThat(result.kuerzelAbschlussNichtZugeordnet).isEqualTo(abschluss);

		lernabschnitt.Abschluss = "";
		assertThat(service.getByIdLernabschnitt(ID_LERNABSCHNITT).kuerzelAbschlussNichtZugeordnet).isNull();
	}

	@ParameterizedTest
	@DisplayName("patch | Realschule: nur Abschlüsse, die in dem Jahrgang erworben werden können")
	@CsvSource({ "08, HA9, false", "09, HA9, true", "09, HA10, false", "09, MSA, false", "10, HA9, true", "10, MSA_Q1, false", "10, FHR_S, false" })
	void patch_realschuleJahrgang(final String jahrgang, final SchulabschlussAllgemeinbildend abschluss, final boolean istGueltig) {
		schule.SchulformKuerzel = "R";
		lernabschnitt.ASDJahrgang = jahrgang;
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		final var patch = new AbschlussPatchRequest();
		patch.idAbschluss = JsonNullable.of(id(abschluss));

		if (istGueltig) {
			assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isEqualTo(id(abschluss));
		} else {
			assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(abschluss)));
			assertPatchUngueltig(p -> p.idAbschlussQuartalsprognose = JsonNullable.of(id(abschluss)));
		}
	}

	@Test
	@DisplayName("patch | Realschule: ein bereits eingetragener Abschluss bleibt in jedem Jahrgang gültig und kann entfernt werden")
	void patch_realschuleJahrgangVorhanden() {
		schule.SchulformKuerzel = "R";
		lernabschnitt.ASDJahrgang = "08";
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		lernabschnitt.Abschluss = "R/APO-SI05/MSA";
		final var patch = new AbschlussPatchRequest();
		patch.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.MSA));
		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isEqualTo(id(SchulabschlussAllgemeinbildend.MSA));

		patch.idAbschluss = JsonNullable.of(null);
		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isNull();
		assertThat(lernabschnitt.Abschluss).isNull();
	}

	@Test
	@DisplayName("patch | Realschule: alle Abschlüsse werden gespeichert und wieder gelesen")
	void patch_realschuleAbschluesse() {
		schule.SchulformKuerzel = "R";
		final var patch = new AbschlussPatchRequest();
		patch.pruefungsordnung = JsonNullable.of("APO-SI05");
		patch.idVersetzungsvermerk = JsonNullable.of(id(Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG));
		patch.npFaecher = JsonNullable.of(List.of("INFO", "BIO"));
		for (final var abschluss : List.of(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10,
				SchulabschlussAllgemeinbildend.MSA, SchulabschlussAllgemeinbildend.MSA_Q)) {
			patch.idAbschluss = JsonNullable.of(id(abschluss));
			assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isEqualTo(id(abschluss));
			assertThat(lernabschnitt.Abschluss).startsWith("R/APO-SI05/");
		}
		assertThat(lernabschnitt.PruefOrdnung).isEqualTo("R/APO-SI05/5-10");
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("NP");
		assertThat(lernabschnitt.MoeglNPFaecher).isEqualTo("INFO,BIO");
	}

	@ParameterizedTest
	@DisplayName("getByIdLernabschnitt | Hauptschule: auch ältere Kürzel werden den Abschlüssen zugeordnet")
	@CsvSource(nullValues = "-", value = { "5-9, V9(10A)_ESA, HA9A", "5-9, V9(10A), HA9A", "5-9, V9(10B)_ESA, HA9", "5-9, V9(10B), HA9", "5-9, HA, HA9",
			"10A, OA10A_ESA, HA9A", "10A, OA10A, HA9A", "10A, SI_EESA, HA10", "10A, SI, HA10", "10A, OA10A_OA, -", "10B, OA10B, HA9", "10B, EESA, HA10",
			"10B, HA10, HA10", "10B, MSA, MSA", "10B, FOR, MSA", "10B, MSAQ-E, MSA_Q", "10B, FORQ-E, MSA_Q", "10B, AGZ_FSL, -" })
	void getByIdLernabschnitt_hauptschule(final String pruefungsordnung, final String kuerzel, final SchulabschlussAllgemeinbildend abschluss) {
		schule.SchulformKuerzel = "H";
		lernabschnitt.PruefOrdnung = "H/APO-SI05/" + pruefungsordnung;
		lernabschnitt.Abschluss = "H/APO-SI05/" + kuerzel;

		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

		assertThat(result.pruefungsordnung).isEqualTo("APO-SI05");
		assertThat(result.idAbschluss).isEqualTo((abschluss == null) ? null : id(abschluss));
		assertThat(result.kuerzelAbschlussNichtZugeordnet).isEqualTo((abschluss == null) ? lernabschnitt.Abschluss : null);
	}

	@ParameterizedTest
	@DisplayName("patch | Hauptschule: der Abschluss wird passend zum Jahrgang und zum Typ der Klasse 10 gespeichert und wieder gelesen")
	@CsvSource(nullValues = "-", value = { "09, -, HA9A, 5-9, V9(10A)_ESA", "09, -, HA9, 5-9, V9(10B)_ESA", "10, 10A, HA9A, 10A, OA10A_ESA",
			"10, 10A, HA10, 10A, SI_EESA", "10, 10B, HA9, 10B, OA10B", "10, 10B, HA10, 10B, EESA", "10, 10B, MSA, 10B, MSA", "10, 10B, MSA_Q, 10B, MSAQ-E" })
	void patch_hauptschuleAbschluesse(final String jahrgang, final String bisher, final SchulabschlussAllgemeinbildend abschluss, final String pruefungsordnung,
			final String kuerzel) {
		schule.SchulformKuerzel = "H";
		lernabschnitt.ASDJahrgang = jahrgang;
		lernabschnitt.PruefOrdnung = (bisher == null) ? null : ("H/APO-SI05/" + bisher);
		final var patch = new AbschlussPatchRequest();
		patch.pruefungsordnung = JsonNullable.of("APO-SI05");
		patch.idAbschluss = JsonNullable.of(id(abschluss));

		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isEqualTo(id(abschluss));
		assertThat(lernabschnitt.PruefOrdnung).isEqualTo("H/APO-SI05/" + pruefungsordnung);
		assertThat(lernabschnitt.Abschluss).isEqualTo("H/APO-SI05/" + kuerzel);

		patch.idAbschluss = JsonNullable.of(null);
		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isNull();
		assertThat(lernabschnitt.Abschluss).isNull();
	}

	@Test
	@DisplayName("patch | Hauptschule: Abschlüsse, die im Jahrgang oder Typ nicht erworben werden können, und ein fehlender Typ führen zu BAD_REQUEST")
	void patch_hauptschuleUngueltig() {
		schule.SchulformKuerzel = "H";
		assertPatchUngueltig(p -> p.pruefungsordnung = JsonNullable.of("APO-SI05"));
		lernabschnitt.PruefOrdnung = "H/APO-SI05/5-9";
		assertPatchUngueltig(p -> p.pruefungsordnung = JsonNullable.of("APO-SI05"));
		lernabschnitt.PruefOrdnung = "H/APO-SI05/10A";
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.MSA)));
		lernabschnitt.ASDJahrgang = "09";
		lernabschnitt.PruefOrdnung = "H/APO-SI05/5-9";
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.HA10)));
	}

	@ParameterizedTest
	@DisplayName("patch | Hauptschule: ohne den Typ der Klasse 10 kann kein Abschluss gesetzt werden, auch wenn die Prüfungsordnung nicht angegeben ist")
	@EnumSource(value = SchulabschlussAllgemeinbildend.class, names = { "HA9A", "HA9", "HA10", "MSA", "MSA_Q" })
	void patch_hauptschuleOhneTyp(final SchulabschlussAllgemeinbildend abschluss) {
		schule.SchulformKuerzel = "H";
		lernabschnitt.PruefOrdnung = "H/APO-SI05/5-9";

		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(abschluss)));
		assertPatchUngueltig(p -> p.idAbschlussQuartalsprognose = JsonNullable.of(id(abschluss)));
		assertThat(lernabschnitt.Abschluss).isNull();
		assertThat(lernabschnitt.PrognoseAbschluss).isNull();
	}

	@Test
	@DisplayName("patch | Hauptschule: ohne den Typ der Klasse 10 kann ein eingetragener Abschluss unverändert angegeben und entfernt werden")
	void patch_hauptschuleOhneTypBisherigerAbschluss() {
		schule.SchulformKuerzel = "H";
		lernabschnitt.PruefOrdnung = "H/APO-SI05/5-9";
		lernabschnitt.Abschluss = "H/APO-SI05/MSA";
		final var patch = new AbschlussPatchRequest();
		patch.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.MSA));

		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isEqualTo(id(SchulabschlussAllgemeinbildend.MSA));
		patch.idAbschluss = JsonNullable.of(null);
		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isNull();
		assertThat(lernabschnitt.Abschluss).isNull();
	}

	@ParameterizedTest
	@DisplayName("getByIdLernabschnitt | Gymnasium: auch ältere Kürzel werden den Abschlüssen zugeordnet")
	@CsvSource(nullValues = "-", value = { "09, ESA, HA9", "09, ESA_OV, HA9A", "09, HA, HA9", "09, HA_OV, HA9A", "10, EESA, HA10", "10, HA10, HA10",
			"10, MSA, MSA", "10, FOR, MSA", "10, MSAQ-E, MSA_Q", "10, FORQ-E, MSA_Q", "10, MSAQ-Q, MSA_Q1", "10, FORQ-Q, MSA_Q1", "09, VSZ9, -" })
	void getByIdLernabschnitt_gymnasium(final String jahrgang, final String kuerzel, final SchulabschlussAllgemeinbildend abschluss) {
		schule.SchulformKuerzel = "GY";
		lernabschnitt.ASDJahrgang = jahrgang;
		lernabschnitt.PruefOrdnung = "GY/APO-SI05/5-10";
		lernabschnitt.Abschluss = "GY/APO-SI05/" + kuerzel;

		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);

		assertThat(result.pruefungsordnung).isEqualTo("APO-SI05");
		assertThat(result.idAbschluss).isEqualTo((abschluss == null) ? null : id(abschluss));
		assertThat(result.kuerzelAbschlussNichtZugeordnet).isEqualTo((abschluss == null) ? lernabschnitt.Abschluss : null);
	}

	@ParameterizedTest
	@DisplayName("patch | Gymnasium: der ESA wird mit dem Kürzel gespeichert, welches dem Abschluss fest zugeordnet ist, unabhängig vom Versetzungsvermerk")
	@CsvSource(value = { "09, HA9, ESA", "09, HA9A, ESA_OV", "10, HA9, ESA" })
	void patch_gymnasiumESA(final String jahrgang, final SchulabschlussAllgemeinbildend abschluss, final String kuerzel) {
		schule.SchulformKuerzel = "GY";
		lernabschnitt.ASDJahrgang = jahrgang;
		final var patchAbschluss = new AbschlussPatchRequest();
		patchAbschluss.pruefungsordnung = JsonNullable.of("APO-SI05");
		patchAbschluss.idAbschluss = JsonNullable.of(id(abschluss));
		patchAbschluss.idAbschlussQuartalsprognose = JsonNullable.of(id(abschluss));
		final var result = service.patch(ID_LERNABSCHNITT, patchAbschluss);
		assertThat(result.idAbschluss).isEqualTo(id(abschluss));
		assertThat(result.idAbschlussQuartalsprognose).isEqualTo(id(abschluss));
		assertThat(lernabschnitt.PruefOrdnung).isEqualTo("GY/APO-SI05/5-10");
		assertThat(lernabschnitt.PrognoseAbschluss).isEqualTo("GY/APO-SI05/" + kuerzel);

		for (final var vermerk : List.of(Versetzungsvermerk.VERSETZT, Versetzungsvermerk.NICHT_VERSETZT)) {
			final var patchVermerk = new AbschlussPatchRequest();
			patchVermerk.idVersetzungsvermerk = JsonNullable.of(id(vermerk));
			assertThat(service.patch(ID_LERNABSCHNITT, patchVermerk).idAbschluss).isEqualTo(id(abschluss));
			assertThat(lernabschnitt.Abschluss).isEqualTo("GY/APO-SI05/" + kuerzel);
		}
	}

	@Test
	@DisplayName("Gymnasium: die Oberstufe und Abschlüsse, die im Jahrgang nicht erworben werden können, führen zu BAD_REQUEST")
	void gymnasiumUngueltig() {
		schule.SchulformKuerzel = "GY";
		lernabschnitt.ASDJahrgang = "09";
		lernabschnitt.PruefOrdnung = "GY/APO-SI05/5-10";
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.MSA)));
		lernabschnitt.ASDJahrgang = "10";
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.HA9A)));
		lernabschnitt.ASDJahrgang = "EF";
		assertPatchUngueltig(p -> p.pruefungsordnung = JsonNullable.of("APO-SI05"));
		assertThatThrownBy(() -> service.getByIdLernabschnitt(ID_LERNABSCHNITT)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | null entfernt Abschluss, Versetzungsvermerk und Nachprüfungsfächer")
	void patch_null() {
		schule.SchulformKuerzel = "R";
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		lernabschnitt.Abschluss = "R/APO-SI05/MSA";
		lernabschnitt.VersetzungKrz = "A";
		lernabschnitt.MoeglNPFaecher = "BIO";
		final var patch = new AbschlussPatchRequest();
		patch.idAbschluss = JsonNullable.of(null);
		patch.idVersetzungsvermerk = JsonNullable.of(null);
		patch.npFaecher = JsonNullable.of(null);

		service.patch(ID_LERNABSCHNITT, patch);

		assertThat(lernabschnitt.Abschluss).isNull();
		assertThat(lernabschnitt.VersetzungKrz).isNull();
		assertThat(lernabschnitt.MoeglNPFaecher).isNull();
	}

	private void assertPatchUngueltig(final Consumer<AbschlussPatchRequest> angabe) {
		final var patch = new AbschlussPatchRequest();
		angabe.accept(patch);
		assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patch)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Realschule: ungültige Angaben führen zu BAD_REQUEST")
	void patch_realschuleUngueltig() {
		schule.SchulformKuerzel = "R";
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.MSA)));
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		assertPatchUngueltig(p -> p.pruefungsordnung = JsonNullable.of("APO-SI20"));
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.FHR)));
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(999999L));
		assertPatchUngueltig(p -> p.idAbschlussBerufsbildend = JsonNullable.of(1L));
		assertPatchUngueltig(p -> p.idVersetzungsvermerk = JsonNullable.of(999999L));
		assertPatchUngueltig(p -> p.npFaecher = JsonNullable.of(Arrays.asList("BI", null)));
		assertPatchUngueltig(p -> p.npFaecher = JsonNullable.of(List.of("BI,KU")));
		verify(schuelerLernabschnittRepository, never()).update(lernabschnitt);
	}

	@Test
	@DisplayName("patch | Realschule: die ID eines Abschlusses aus einem anderen Schuljahr führt zu BAD_REQUEST")
	void patch_realschuleAbschlussAnderesSchuljahr() {
		schule.SchulformKuerzel = "R";
		lernabschnitt.PruefOrdnung = "R/APO-SI05/5-10";
		lernabschnitt.Abschluss = "R/APO-SI05/ESA";
		final long idAlt = SchulabschlussAllgemeinbildend.HA9.daten(2009).id;
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(idAlt));
		assertPatchUngueltig(p -> p.idAbschlussQuartalsprognose = JsonNullable.of(idAlt));
		schuljahr = 2009;
		assertPatchUngueltig(p -> p.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.HA9)));
		assertThat(lernabschnitt.Abschluss).isEqualTo("R/APO-SI05/ESA");
	}

	@Test
	@DisplayName("getByIdLernabschnitt und patch | ein Abschluss, den es in dem Schuljahr noch nicht gab, führt nicht zu einem Fehler")
	void abschlussVorGueltigkeit() {
		schuljahr = 2009;
		lernabschnitt.PruefOrdnung = "GE/APO-SI05/5-10";
		lernabschnitt.Abschluss = "GE/APO-SI05/MSAQ-Q";
		assertThat(service.getByIdLernabschnitt(ID_LERNABSCHNITT).idAbschluss).isNull();

		final var patch = new AbschlussPatchRequest();
		patch.idAbschluss = JsonNullable.of(id(SchulabschlussAllgemeinbildend.HA9));
		assertThat(service.patch(ID_LERNABSCHNITT, patch).idAbschluss).isNull();
	}

	@ParameterizedTest(name = "Prognose {0}: Katalog des Schuljahres {1}")
	@CsvSource({ "false, 2021", "true, 2022" })
	@DisplayName("patch und getByIdLernabschnitt | Gesamtschule, Klasse 9: nur bei einer Prognose gilt der Katalog des folgenden Schuljahres")
	void patch_gesamtschuleKlasse9(final boolean istPrognose, final int schuljahrAbschluss) {
		schuljahr = 2021;
		lernabschnitt.ASDJahrgang = "09";
		lernabschnitt.PruefOrdnung = "GE/APO-SI20/5-10";
		final long idAbschluss = SchulabschlussAllgemeinbildend.HA9.daten(schuljahrAbschluss).id;
		final var patch = new AbschlussPatchRequest();
		patch.istAbschlussPrognose = JsonNullable.of(istPrognose);
		patch.idAbschluss = JsonNullable.of(idAbschluss);
		patch.idAbschlussQuartalsprognose = JsonNullable.of(idAbschluss);

		service.patch(ID_LERNABSCHNITT, patch);

		assertThat(lernabschnitt.Abschluss).isEqualTo("GE/APO-SI20/ESA");
		final var result = service.getByIdLernabschnitt(ID_LERNABSCHNITT);
		assertThat(result.idAbschluss).isEqualTo(idAbschluss);
		assertThat(result.idAbschlussQuartalsprognose).isEqualTo(idAbschluss);
	}

	@Test
	@DisplayName("patch | Gesamtschule: Versetzungsvermerk und Nachprüfungsfächer werden gespeichert und mit null wieder entfernt")
	void patch_gesamtschuleVersetzung() {
		final var patch = new AbschlussPatchRequest();
		patch.idVersetzungsvermerk = JsonNullable.of(id(Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG));
		patch.npFaecher = JsonNullable.of(List.of("INFO", "BIO"));

		final var result = service.patch(ID_LERNABSCHNITT, patch);

		assertThat(result.idVersetzungsvermerk).isEqualTo(id(Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG));
		assertThat(result.npFaecher).containsExactly("INFO", "BIO");
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("NP");
		assertThat(lernabschnitt.MoeglNPFaecher).isEqualTo("INFO,BIO");

		patch.idVersetzungsvermerk = JsonNullable.of(null);
		patch.npFaecher = JsonNullable.of(null);
		service.patch(ID_LERNABSCHNITT, patch);

		assertThat(lernabschnitt.VersetzungKrz).isNull();
		assertThat(lernabschnitt.MoeglNPFaecher).isNull();
	}

}
