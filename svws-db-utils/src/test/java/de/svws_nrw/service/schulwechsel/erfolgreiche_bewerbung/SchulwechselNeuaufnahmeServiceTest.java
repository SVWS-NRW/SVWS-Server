package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import java.util.List;
import java.util.Optional;

import de.svws_nrw.asd.data.schueler.SchuelerStammdaten;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrt;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapping.XSchuleAnschriftData;
import de.svws_nrw.mapping.XSchuleSchuelerData;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.create.SchuelerCreateRequest;
import de.svws_nrw.service.schueler.create.SchuelerCreateService;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenPatchRequest;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenService;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulwechselNeuaufnahmeServiceTest {

	private static final NeuaufnahmeTarget TARGET = new NeuaufnahmeTarget(77L, 2027, 505L);

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private OrtRepository ortRepository;

	@Mock
	private SchuelerCreateService schuelerCreateService;

	@Mock
	private SchuelerStammdatenService schuelerStammdatenService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	@InjectMocks
	private SchulwechselNeuaufnahmeService service;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	private static XSchuleSchuelerData data(final String vorname, final String alleVornamen, final String rufname) {
		return new XSchuleSchuelerData("Ackermann", vorname, alleVornamen, rufname, 3, "2019-11-17", null, null);
	}

	private static XSchuleSchuelerData dataWithAnschrift(final String geburtsort, final String postleitzahl, final String ortsname) {
		return new XSchuleSchuelerData("Ackermann", "Erika", "Erika", null, 3, "2019-11-17", geburtsort,
				new XSchuleAnschriftData("Musterweg", "4", postleitzahl, ortsname));
	}

	private static SchuelerStammdaten stammdaten(final long id) {
		final SchuelerStammdaten stammdaten = new SchuelerStammdaten();
		stammdaten.id = id;
		return stammdaten;
	}

	private static DTOSchueler existingSchueler() {
		final DTOSchueler schueler = new DTOSchueler(5L, "GU-5", 0, false);
		schueler.Nachname = "Ackermann";
		schueler.Vorname = "Erika";
		schueler.Geburtsdatum = "2019-11-17";
		return schueler;
	}

	private String captureAlleVornamenOfDuplicateCheck(final XSchuleSchuelerData data) {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of(existingSchueler()));
		final ArgumentCaptor<String> alleVornamen = ArgumentCaptor.forClass(String.class);

		assertThatThrownBy(() -> service.create(data, TARGET)).isInstanceOf(ApiOperationException.class);

		verify(schuelerRepository).findByNachnameAndVornamenAndGeburtsdatum(eq("Ackermann"), alleVornamen.capture(), eq("2019-11-17"));
		return alleVornamen.getValue();
	}

	@Test
	@DisplayName("create: legt den Schüler mit Status Neuaufnahme an und ergänzt Straße und Wohnort per Patch")
	void create_success() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		when(ortRepository.findFirstByPlzAndOrtsname("50667", "Köln")).thenReturn(Optional.of(new DTOOrt(4711L, "50667", "Köln")));
		when(schuelerCreateService.create(any())).thenReturn(stammdaten(99L));

		final long id = service.create(dataWithAnschrift("Bonn", "50667", "Köln"), TARGET);

		assertThat(id).isEqualTo(99L);
		final ArgumentCaptor<SchuelerCreateRequest> createRequest = ArgumentCaptor.forClass(SchuelerCreateRequest.class);
		verify(schuelerCreateService).create(createRequest.capture());
		assertThat(createRequest.getValue())
				.extracting(r -> r.status, r -> r.nachname, r -> r.vorname, r -> r.idSchuljahresabschnitt, r -> r.idJahrgang)
				.containsExactly((int) SchuelerStatus.NEUAUFNAHME.daten(2027).id, "Ackermann", "Erika", 77L, 505L);
		final ArgumentCaptor<SchuelerStammdatenPatchRequest> patchRequest = ArgumentCaptor.forClass(SchuelerStammdatenPatchRequest.class);
		verify(schuelerStammdatenService).patch(eq(99L), patchRequest.capture());
		assertThat(patchRequest.getValue())
				.extracting(r -> r.wohnortID.get(), r -> r.geburtsort.get(), r -> r.strassenname.get(), r -> r.hausnummer.get())
				.containsExactly(4711L, "Bonn", "Musterweg", "4");
	}

	@Test
	@DisplayName("create: ohne Treffer im Ort-Katalog wird die Straße gepatcht und der Wohnort nicht gesetzt")
	void create_noOrt_wohnortUndefined() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		when(ortRepository.findFirstByPlzAndOrtsname("50667", "Köln")).thenReturn(Optional.empty());
		when(schuelerCreateService.create(any())).thenReturn(stammdaten(99L));

		final long id = service.create(dataWithAnschrift(null, "50667", "Köln"), TARGET);

		assertThat(id).isEqualTo(99L);
		final ArgumentCaptor<SchuelerStammdatenPatchRequest> patchRequest = ArgumentCaptor.forClass(SchuelerStammdatenPatchRequest.class);
		verify(schuelerStammdatenService).patch(eq(99L), patchRequest.capture());
		assertThat(patchRequest.getValue())
				.extracting(r -> r.strassenname.get(), r -> r.wohnortID.isPresent())
				.containsExactly("Musterweg", false);
	}

	@Test
	@DisplayName("create: ohne Anschrift und Geburtsort gibt es nichts zu patchen und keinen Ort-Zugriff")
	void create_nothingToPatch_noPatchCall() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		when(schuelerCreateService.create(any())).thenReturn(stammdaten(99L));

		final long id = service.create(data("Erika", "Erika", null), TARGET);

		assertThat(id).isEqualTo(99L);
		verify(schuelerStammdatenService, never()).patch(anyLong(), any());
		verifyNoInteractions(ortRepository);
	}

	@Test
	@DisplayName("create: Benutzer mit nur funktionsbezogener Kompetenz erhält FORBIDDEN mit Meldung zur Neuaufnahme, ohne Zugriff auf Daten")
	void create_onlyFunktionsbezogeneKompetenz_throwsForbidden_withoutAnyAccess() {
		final var generic = new ApiOperationException(Status.FORBIDDEN, "Der Benutzer kann keine funktionsbezogene Kompetenz nutzen.");
		doThrow(generic).when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);

		assertThatThrownBy(() -> service.create(data("Erika", "Erika", null), TARGET))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e)
						.extracting(ApiOperationException::getStatus, ApiOperationException::getBody, ApiOperationException::getCause)
						.containsExactly(Status.FORBIDDEN,
								"Schüler aus Bewerbungen werden ohne Klasse angelegt. Dafür ist die Kompetenz zum Ändern der Leistungsdaten aller Schüler nötig.",
								generic));

		verifyNoInteractions(schuelerRepository, ortRepository, schuelerCreateService, schuelerStammdatenService);
	}

	@Test
	@DisplayName("create: die Kompetenz wird ohne Klasse geprüft")
	void create_checksKompetenzWithoutKlasse() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		when(schuelerCreateService.create(any())).thenReturn(stammdaten(99L));

		service.create(data("Erika", "Erika", null), TARGET);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
	}

	@Test
	@DisplayName("create: vorhandener Schüler führt zu CONFLICT nur mit der ID, ohne Anlegen")
	void create_duplicate_throwsConflict_withoutCreate() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of(existingSchueler()));

		assertThatThrownBy(() -> service.create(data("Erika", "Erika", null), TARGET))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e)
							.extracting(ApiOperationException::getStatus, ApiOperationException::getBody)
							.containsExactly(Status.CONFLICT, "Es existiert bereits ein Schüler mit demselben Namen und Geburtsdatum (ID 5).");
					assertThat((String) e.getBody()).doesNotContain("Ackermann", "Erika", "2019-11-17");
				});

		verify(schuelerCreateService, never()).create(any());
		verifyNoInteractions(schuelerStammdatenService, ortRepository);
	}

	@Test
	@DisplayName("create: Duplikatprüfung nutzt die vollständigen Vornamen und nicht den Rufname")
	void create_duplicateCheck_usesAlleVornamenWithoutRufname() {
		assertThat(captureAlleVornamenOfDuplicateCheck(data("Anna", "Anna Maria", "Maria"))).isEqualTo("Anna Maria");
	}

	@Test
	@DisplayName("create: Duplikatprüfung mit nur einem Vornamen nutzt diesen")
	void create_duplicateCheck_singleVorname() {
		assertThat(captureAlleVornamenOfDuplicateCheck(data("Erika", "Erika", null))).isEqualTo("Erika");
	}

	@Test
	@DisplayName("create: Duplikatprüfung nutzt keinen einzelnen Namensteil, damit Geschwister mit gleichem ersten Vornamen keine Dublette sind")
	void create_duplicateCheck_doesNotUseFirstNamePart() {
		assertThat(captureAlleVornamenOfDuplicateCheck(data("Anna", "Anna Sophia", null))).isEqualTo("Anna Sophia");
	}

	@Test
	@DisplayName("create: zu langer Nachname führt zu BAD_REQUEST, ohne Anlegen")
	void create_invalidCreateRequest_throwsBadRequest_withoutCreate() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		final XSchuleSchuelerData data = new XSchuleSchuelerData("A".repeat(121), "Erika", "Erika", null, 3, "2019-11-17",
				null, null);

		assertThatThrownBy(() -> service.create(data, TARGET))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
					assertThat((String) e.getBody()).contains("nachname");
				});

		verify(schuelerCreateService, never()).create(any());
		verifyNoInteractions(schuelerStammdatenService);
	}

	@Test
	@DisplayName("create: zu langer Geburtsort führt zu BAD_REQUEST, bevor der Schüler angelegt wird")
	void create_invalidPatchRequest_throwsBadRequest_withoutCreate() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());

		assertThatThrownBy(() -> service.create(dataWithAnschrift("B".repeat(101), null, null), TARGET))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
					assertThat((String) e.getBody()).contains("geburtsort");
				});

		verify(schuelerCreateService, never()).create(any());
		verifyNoInteractions(schuelerStammdatenService);
	}

	@Test
	@DisplayName("create: Fehler beim Patch wird unverändert an den Aufrufer weitergegeben")
	void create_patchFails_propagatesException() {
		when(schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(any(), any(), any())).thenReturn(List.of());
		when(schuelerCreateService.create(any())).thenReturn(stammdaten(99L));
		final ApiOperationException exception = new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Patch fehlgeschlagen");
		when(schuelerStammdatenService.patch(eq(99L), any())).thenThrow(exception);

		assertThatThrownBy(() -> service.create(dataWithAnschrift(null, null, null), TARGET)).isSameAs(exception);
	}

}
