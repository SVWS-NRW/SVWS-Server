package de.svws_nrw.service.uv.schueler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.core.data.uv.UvKlasse;
import de.svws_nrw.core.data.uv.UvKlasseAnlageRequest;
import de.svws_nrw.core.data.uv.UvPlanungsabschnitt;
import de.svws_nrw.core.data.uv.UvPlanungsabschnittsdatenBundle;
import de.svws_nrw.core.data.uv.UvSchuelergruppe;
import de.svws_nrw.core.data.uv.UvSchuelergruppeSchueler;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchuelerPK;
import de.svws_nrw.db.dto.current.uv.DTOUvSchuelergruppeSchuelerPK;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.uv.schueler.UvPlanungsabschnittSchuelerRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.uv.UvUnterrichtsstrukturService;
import de.svws_nrw.service.uv.klassen.UvKlasseService;
import de.svws_nrw.service.uv.planungsabschnitte.UvPlanungsabschnittService;
import jakarta.servlet.http.HttpServletRequest;

/** Prüft die Synchronisierung der Schülerzuordnung und der zugehörigen Gruppen im selben Auftrag. */
@ExtendWith(MockitoExtension.class)
class UvPlanungsabschnittSchuelerSyncServiceTest {

	@Mock private HttpServletRequest http;
	@Mock private DBEntityManager conn;
	@Mock private SchuljahresabschnittService schuljahresabschnittService;
	@Mock private JahrgangRepository jahrgangRepository;
	@Mock private KlassenRepository klassenRepository;
	@Mock private UvPlanungsabschnittSchuelerRepository schuelerRepository;
	@Mock private UvPlanungsabschnittService planungsabschnittService;
	@Mock private UvPlanungsabschnittSchuelerService planungsabschnittSchuelerService;
	@Mock private UvKlasseService klassenService;
	@Mock private UvUnterrichtsstrukturService unterrichtsstrukturService;
	@Mock private UvSchuelergruppeService gruppenService;
	@Mock private UvSchuelergruppeSchuelerService schuelergruppeSchuelerService;
	@InjectMocks private UvPlanungsabschnittSchuelerSyncService schuelerSyncService;

	private final UvSchuelerSyncRequest auftrag = new UvSchuelerSyncRequest();
	private final UvPlanungsabschnittSchuelerPatchRequest patch = new UvPlanungsabschnittSchuelerPatchRequest();

	@BeforeEach
	void setup() {
		ResteasyContext.pushContext(HttpServletRequest.class, http);
		when(http.getAttribute("connection")).thenReturn(conn);
		final var plan = new UvPlanungsabschnitt();
		plan.id = 1;
		plan.schuljahr = 2027;
		when(planungsabschnittService.get(1L)).thenReturn(plan);
		final var zuordnung = new DTOUvPlanungsabschnittSchueler(1L, 2L, 3L);
		zuordnung.Klasse_ID = 4L;
		when(schuelerRepository.getListByPlanungsabschnitt(1L)).thenReturn(List.of(zuordnung));
		patch.idPlanungsabschnitt = 1L;
		patch.idSchueler = 2L;
	}

	@AfterEach
	void cleanup() {
		ResteasyContext.clearContextData();
	}

	private void aenderungVorbereiten() {
		auftrag.aenderungen.add(patch);
		when(schuelerRepository.getSchuelerByIds(anyCollection())).thenReturn(List.of(new DTOSchueler(2L, "test", 2, false)));
		when(jahrgangRepository.findMapByIds(anyCollection())).thenReturn(Map.of(3L, new DTOJahrgang(3L)));
	}

	@Test
	void gleichzeitigesAendernUndLoeschenWirdAbgelehnt() {
		auftrag.aenderungen.add(patch);
		auftrag.idsZuEntfernen.add(2L);
		assertThrows(ApiOperationException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));
		verifyNoInteractions(planungsabschnittSchuelerService, unterrichtsstrukturService, schuelergruppeSchuelerService);
		verify(conn).transactionRollbackOrThrow();
	}

	@Test
	void loeschenEntferntAuchGruppenzuordnungen() {
		auftrag.idsZuEntfernen.add(2L);
		when(schuelergruppeSchuelerService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppenzuordnung(5L), gruppenzuordnung(6L)));
		schuelerSyncService.synchronisiereSchueler(1L, auftrag);
		verify(schuelergruppeSchuelerService).deleteMultiple(List.of(new DTOUvSchuelergruppeSchuelerPK(5L, 2L), new DTOUvSchuelergruppeSchuelerPK(6L, 2L)));
		verify(planungsabschnittSchuelerService).deleteMultiple(List.of(new DTOUvPlanungsabschnittSchuelerPK(1L, 2L)));
	}

	@Test
	void explizitLeereKlasseErhaeltAndereGruppen() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(null);
		final var klasse = new UvKlasse();
		klasse.id = 4L;
		klasse.idSchuelergruppe = 5L;
		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse));
		when(schuelergruppeSchuelerService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppenzuordnung(5L), gruppenzuordnung(6L)));
		final var ergebnis = schuelerSyncService.synchronisiereSchueler(1L, auftrag);
		verify(schuelergruppeSchuelerService).deleteMultiple(List.of(new DTOUvSchuelergruppeSchuelerPK(5L, 2L)));
		assertEquals(List.of(gruppenzuordnung(6L)), ergebnis.schuelergruppenschueler);
		assertNull(patch.idKlasse.get());
		verify(planungsabschnittSchuelerService).patchMultiple(argThat(daten -> daten.iterator().next().idKlasse.equals(JsonNullable.of(null))));
	}

	@Test
	void fehlendeKlassenreferenzVerhindertSpeichern() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(-2L);
		assertThrows(ApiOperationException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));
		verifyNoInteractions(planungsabschnittSchuelerService, unterrichtsstrukturService, schuelergruppeSchuelerService);
	}

	private void klassenentwurfVorbereiten() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(-2L);
		final var entwurf = new UvSchuelerSyncKlassenanlage();
		entwurf.id = -2L;
		entwurf.idSchuljahresabschnitt = 7L;
		entwurf.kuerzel = "05a";
		entwurf.idsJahrgaengeErlaubt.add(3L);
		auftrag.neueKlassen.add(entwurf);
	}

	private UvKlasse neueKlasseVorbereiten() {
		klassenentwurfVorbereiten();
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.schuljahr = 2027;
		when(schuljahresabschnittService.getById(7L)).thenReturn(abschnitt);
		final var angelegt = new UvPlanungsabschnittsdatenBundle();
		final var klasse = new UvKlasse();
		klasse.id = 8L;
		klasse.idSchuljahresabschnitt = 7L;
		klasse.kuerzel = "05a";
		klasse.idSchuelergruppe = 9L;
		angelegt.klassen.add(klasse);
		when(unterrichtsstrukturService.createKlassenMitSchuelergruppen(anyCollection())).thenReturn(angelegt);
		return klasse;
	}

	@Test
	void zweiterTeilimportKannDieKlasseDesErstenJahrgangsVerwenden() {
		final var klasse = neueKlasseVorbereiten();
		auftrag.neueKlassen.getFirst().idsJahrgaengeErlaubt.add(4L);
		when(jahrgangRepository.findMapByIds(anyCollection())).thenReturn(Map.of(3L, new DTOJahrgang(3L), 4L, new DTOJahrgang(4L)));
		final var gruppe = new UvSchuelergruppe();
		gruppe.id = klasse.idSchuelergruppe;
		when(unterrichtsstrukturService.createKlassenMitSchuelergruppen(anyCollection())).thenAnswer(invocation -> {
			final Collection<UvKlasseAnlageRequest> anlagen = invocation.getArgument(0);
			gruppe.idsJahrgaengeErlaubt.addAll(anlagen.iterator().next().schuelergruppe.idsJahrgaengeErlaubt);
			final var ergebnis = new UvPlanungsabschnittsdatenBundle();
			ergebnis.klassen.add(klasse);
			ergebnis.schuelergruppen.add(gruppe);
			return ergebnis;
		});

		schuelerSyncService.synchronisiereSchueler(1L, auftrag);
		assertEquals(List.of(3L, 4L), gruppe.idsJahrgaengeErlaubt);

		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse));
		when(gruppenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppe));
		when(schuelerRepository.getSchuelerByIds(anyCollection())).thenReturn(List.of(new DTOSchueler(10L, "Test", 2, false)));
		final var zweiterImport = new UvSchuelerSyncRequest();
		final var anlage = new UvPlanungsabschnittSchuelerCreateRequest();
		anlage.idPlanungsabschnitt = 1L;
		anlage.idSchueler = 10L;
		anlage.idJahrgang = 4L;
		anlage.idKlasse = klasse.id;
		zweiterImport.anlagen.add(anlage);
		schuelerSyncService.synchronisiereSchueler(1L, zweiterImport);

		verify(unterrichtsstrukturService).createKlassenMitSchuelergruppen(anyCollection());
		verify(planungsabschnittSchuelerService).createMultiple(argThat(daten -> !daten.isEmpty() && daten.iterator().next().idKlasse.equals(klasse.id)));
	}

	@Test
	void unbekannterJahrgangAusDerVorschauVerhindertKlassenanlage() {
		klassenentwurfVorbereiten();
		auftrag.neueKlassen.getFirst().idsJahrgaengeErlaubt.add(99L);
		assertThrows(ApiOperationException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));
		verifyNoInteractions(unterrichtsstrukturService);
	}

	@Test
	void gemeinsameNeueKlasseErhaeltEineReferenzUndUnveraenderteEingaben() {
		final var klasse = neueKlasseVorbereiten();
		final var anlage = new UvPlanungsabschnittSchuelerCreateRequest();
		anlage.idPlanungsabschnitt = 1L;
		anlage.idSchueler = 10L;
		anlage.idJahrgang = 3L;
		anlage.idKlasse = -2L;
		auftrag.anlagen.add(anlage);
		when(schuelerRepository.getSchuelerByIds(anyCollection())).thenReturn(List.of(
				new DTOSchueler(2L, "Test", 2, false), new DTOSchueler(10L, "Test", 2, false)));

		final var ergebnis = schuelerSyncService.synchronisiereSchueler(1L, auftrag);

		assertEquals(-2L, patch.idKlasse.get());
		assertEquals(-2L, anlage.idKlasse);
		assertEquals(List.of(klasse), ergebnis.klassen);
		verify(unterrichtsstrukturService).createKlassenMitSchuelergruppen(argThat(daten -> daten.size() == 1));
		verify(planungsabschnittSchuelerService).createMultiple(argThat(daten -> daten.iterator().next().idKlasse.equals(8L)));
		verify(planungsabschnittSchuelerService).patchMultiple(argThat(daten -> daten.iterator().next().idKlasse.equals(JsonNullable.of(8L))));
		verify(schuelergruppeSchuelerService).createMultiple(argThat(daten -> (daten.size() == 2) && daten.stream().allMatch(m -> m.idSchuelergruppe.equals(9L))));
	}

	@Test
	void vorlageErgaenztStammdatenDerNeuenKlasse() {
		neueKlasseVorbereiten();
		auftrag.neueKlassen.getFirst().idVorlagenklasse = 12L;
		final var vorlage = new DTOKlassen(12L, 7L, "05a", false, false);
		vorlage.Bezeichnung = "Klasse 5a";
		vorlage.OrgFormKrz = "A";
		when(klassenRepository.findMapByIds(anyCollection())).thenReturn(Map.of(12L, vorlage));

		schuelerSyncService.synchronisiereSchueler(1L, auftrag);

		verify(unterrichtsstrukturService).createKlassenMitSchuelergruppen(argThat(daten -> {
			final var request = daten.iterator().next();
			return "Klasse 5a".equals(request.klasse.bezeichnung) && "A".equals(request.klasse.orgFormKrz)
					&& "a".equals(request.klasse.parallelitaet) && request.schuelergruppe.idsJahrgaengeErlaubt.equals(List.of(3L));
		}));
	}

	@Test
	void spaeterFehlerLoestRollbackAusUndErhaeltTemporaereReferenz() {
		neueKlasseVorbereiten();
		when(schuelergruppeSchuelerService.createMultiple(anyCollection())).thenThrow(new IllegalStateException("Fehler beim Speichern"));

		assertThrows(IllegalStateException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));

		verify(unterrichtsstrukturService).createKlassenMitSchuelergruppen(anyCollection());
		verify(planungsabschnittSchuelerService).patchMultiple(anyCollection());
		verify(conn).transactionRollbackOrThrow();
		verify(conn, never()).transactionCommitOrThrow();
		assertEquals(-2L, patch.idKlasse.get());
	}

	private static UvKlasse klasse(final long id, final long idGruppe, final String kuerzel) {
		final var klasse = new UvKlasse();
		klasse.id = id;
		klasse.idSchuelergruppe = idGruppe;
		klasse.idSchuljahresabschnitt = 7L;
		klasse.kuerzel = kuerzel;
		return klasse;
	}

	private void zielgruppeVorbereiten(final long idGruppe, final long idJahrgang) {
		final var gruppe = new UvSchuelergruppe();
		gruppe.id = idGruppe;
		gruppe.idsJahrgaengeErlaubt.add(idJahrgang);
		when(gruppenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppe));
	}

	@Test
	void klassenwechselErhaeltKursgruppenzuordnung() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(8L);
		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse(4, 5, "05a"), klasse(8, 9, "05b")));
		zielgruppeVorbereiten(9, 3);
		when(schuelergruppeSchuelerService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppenzuordnung(5), gruppenzuordnung(6)));

		final var ergebnis = schuelerSyncService.synchronisiereSchueler(1L, auftrag);

		verify(schuelergruppeSchuelerService).deleteMultiple(List.of(new DTOUvSchuelergruppeSchuelerPK(5L, 2L)));
		verify(schuelergruppeSchuelerService).createMultiple(argThat(daten -> (daten.size() == 1) && daten.iterator().next().idSchuelergruppe.equals(9L)));
		assertEquals(List.of(gruppenzuordnung(6)), ergebnis.schuelergruppenschueler);
	}

	@Test
	void jahrgangswechselLaesstFehlendesKlassenfeldUndGruppenzuordnungUnveraendert() {
		aenderungVorbereiten();
		patch.idJahrgang = JsonNullable.of(11L);
		when(jahrgangRepository.findMapByIds(anyCollection())).thenReturn(Map.of(11L, new DTOJahrgang(11L)));
		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse(4, 5, "05a")));
		zielgruppeVorbereiten(5, 11);
		when(schuelergruppeSchuelerService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(gruppenzuordnung(5)));

		final var ergebnis = schuelerSyncService.synchronisiereSchueler(1L, auftrag);

		verify(planungsabschnittSchuelerService).patchMultiple(argThat(daten -> !daten.iterator().next().idKlasse.isPresent()));
		verify(schuelergruppeSchuelerService, never()).deleteMultiple(anyCollection());
		assertEquals(List.of(gruppenzuordnung(5)), ergebnis.schuelergruppenschueler);
	}

	@Test
	void unzulaessigerJahrgangDerZielklasseVerhindertSpeichern() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(8L);
		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse(8, 9, "05b")));
		zielgruppeVorbereiten(9, 11);

		assertThrows(ApiOperationException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));
		verifyNoInteractions(planungsabschnittSchuelerService, unterrichtsstrukturService, schuelergruppeSchuelerService);
	}

	@Test
	void vorhandenesKuerzelMitAndererSchreibweiseVerhindertNeuanlage() {
		aenderungVorbereiten();
		patch.idKlasse = JsonNullable.of(-2L);
		final var entwurf = new UvSchuelerSyncKlassenanlage();
		entwurf.id = -2L;
		entwurf.idSchuljahresabschnitt = 7L;
		entwurf.kuerzel = "05A";
		auftrag.neueKlassen.add(entwurf);
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.schuljahr = 2027;
		when(schuljahresabschnittService.getById(7L)).thenReturn(abschnitt);
		when(klassenService.getListByPlanungsabschnitt(1L)).thenReturn(List.of(klasse(4, 5, "05a")));

		assertThrows(ApiOperationException.class, () -> schuelerSyncService.synchronisiereSchueler(1L, auftrag));
		verifyNoInteractions(planungsabschnittSchuelerService, unterrichtsstrukturService, schuelergruppeSchuelerService);
	}

	private static UvSchuelergruppeSchueler gruppenzuordnung(final long idGruppe) {
		final var eintrag = new UvSchuelergruppeSchueler();
		eintrag.idPlanungsabschnitt = 1L;
		eintrag.idSchuelergruppe = idGruppe;
		eintrag.idSchueler = 2L;
		return eintrag;
	}
}
