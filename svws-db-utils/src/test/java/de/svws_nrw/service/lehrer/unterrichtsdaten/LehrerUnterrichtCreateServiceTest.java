package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link LehrerUnterrichtCreateService}.
 *
 * Szenario im Abschnitt 3: Schüler 1 hat Fach 100 bereits ohne Kurs, Schüler 2 hat Fach 100 nur im Kurs 30, Schüler 3
 * hat keine Leistungsdaten und Schüler 4 hat keinen Lernabschnitt mit Wechselnummer 0. Schüler 5 hat Fach 100 im Kurs 31.
 * Ohne Angabe ist die Kursart PUK und der Jahrgang gehört nicht zur gymnasialen Oberstufe.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtCreateService")
class LehrerUnterrichtCreateServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_LEHRER = 5L;
	private static final long ID_FACH = 100L;
	private static final long ID_KURS = 30L;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private KurseRepository kurseRepository;

	@Mock
	private SchuelerLeistungsdatenService leistungsdatenService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private LehrerUnterrichtCreateService service;

	private final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = new HashMap<>();

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new LehrerUnterrichtCreateService(schuljahresabschnitteRepository, lehrerRepository, lernabschnittRepository, leistungsdatenRepository,
				kurseRepository, leistungsdatenService, benutzerKompetenzService);
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenReturn(Set.of(ID_LEHRER));
		final var kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "D-GK1", ID_FACH);
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(kurs));
		for (final long idSchueler : List.of(1L, 2L, 3L, 5L)) {
			lernabschnitte.put(1000 + idSchueler, new DTOSchuelerLernabschnittsdaten(1000 + idSchueler, idSchueler, ID_ABSCHNITT, false, false, 1L));
		}
		when(lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(anyCollection(), anyLong())).thenReturn(lernabschnitte);
		final var vorhandenOhneKurs = new DTOSchuelerLeistungsdaten(1L, 1001L, ID_FACH);
		final var vorhandenImKurs = new DTOSchuelerLeistungsdaten(2L, 1002L, ID_FACH);
		vorhandenImKurs.Kurs_ID = ID_KURS;
		final var vorhandenImAnderenKurs = new DTOSchuelerLeistungsdaten(5L, 1005L, ID_FACH);
		vorhandenImAnderenKurs.Kurs_ID = ID_KURS + 1;
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenReturn(List.of(vorhandenOhneKurs, vorhandenImKurs, vorhandenImAnderenKurs));
		when(leistungsdatenService.createMultiple(anyList())).thenAnswer(invocation -> {
			final List<SchuelerLeistungsdatenCreateRequest> requests = invocation.getArgument(0);
			return requests.stream().map(r -> {
				final var ld = new SchuelerLeistungsdaten();
				ld.lernabschnittID = r.lernabschnittID;
				return ld;
			}).toList();
		});
	}

	/**
	 * Setzt die allgemeine Kursart des Kurses 30.
	 *
	 * @param kursartAllg   die allgemeine Kursart
	 */
	private void setKursartKurs(final String kursartAllg) {
		final var kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "D-K1", ID_FACH);
		kurs.KursartAllg = kursartAllg;
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(kurs));
	}

	/**
	 * Setzt den Statistik-Jahrgang der Lernabschnitte aller Schüler.
	 *
	 * @param asdJahrgang   das Kürzel des Statistik-Jahrgangs
	 */
	private void setJahrgang(final String asdJahrgang) {
		lernabschnitte.values().forEach(la -> la.ASDJahrgang = asdJahrgang);
	}

	/**
	 * Setzt die Leistungsdaten im Fach 100: Schüler 1 ohne Kurs, Schüler 3 ohne Kurs (Kursart nur, wenn angegeben)
	 * und Schüler 5 im Kurs 31.
	 *
	 * @param kursartSchueler1   die Kursart bei Schüler 1
	 * @param kursartSchueler3   die Kursart bei Schüler 3 oder null, wenn er keine Leistungsdaten hat
	 * @param kursartSchueler5   die allgemeine Kursart im Kurs 31 bei Schüler 5
	 */
	private void setLeistungsdaten(final String kursartSchueler1, final String kursartSchueler3, final String kursartSchueler5) {
		final var ld1 = new DTOSchuelerLeistungsdaten(1L, 1001L, ID_FACH);
		ld1.Kursart = kursartSchueler1;
		final var ld5 = new DTOSchuelerLeistungsdaten(5L, 1005L, ID_FACH);
		ld5.Kurs_ID = ID_KURS + 1;
		ld5.KursartAllg = kursartSchueler5;
		if (kursartSchueler3 == null) {
			when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenReturn(List.of(ld1, ld5));
			return;
		}
		final var ld3 = new DTOSchuelerLeistungsdaten(3L, 1003L, ID_FACH);
		ld3.Kursart = kursartSchueler3;
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenReturn(List.of(ld1, ld3, ld5));
	}

	private static LehrerUnterrichtCreateRequest klassenunterricht() {
		final var daten = new LehrerUnterrichtCreateRequest();
		daten.idLehrer = ID_LEHRER;
		daten.idFach = ID_FACH;
		daten.kursart = "PUK";
		daten.wochenstunden = 3;
		daten.idsSchueler.addAll(List.of(4L, 3L, 2L, 1L, 3L, 5L));
		return daten;
	}

	private static LehrerUnterrichtCreateRequest kursunterricht() {
		final var daten = klassenunterricht();
		daten.idKurs = ID_KURS;
		daten.idFach = -1;
		daten.kursart = null;
		return daten;
	}

	@SuppressWarnings("unchecked")
	private List<SchuelerLeistungsdatenCreateRequest> captureRequests() {
		final ArgumentCaptor<List<SchuelerLeistungsdatenCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenService).createMultiple(captor.capture());
		return captor.getValue();
	}

	private static void assertApiException(final Runnable aufruf, final Response.Status status) {
		assertThatThrownBy(aufruf::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Test
	@DisplayName("Klassenunterricht: Schüler mit dem Fach ohne Kurs mit gleicher Kursart und ohne Lernabschnitt werden übersprungen, das Fach in einem PUK-Kurs ergibt nur einen Hinweis")
	void klassenunterrichtPruefen() {
		final var ergebnis = service.create(ID_ABSCHNITT, klassenunterricht(), true);

		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(2L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(1L);
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(2L, 5L);
		assertThat(ergebnis.idsSchuelerOhneLernabschnitt).containsExactly(4L);
		assertThat(ergebnis.leistungsdaten).isEmpty();
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Klassenunterricht: legt die Leistungsdaten mit Fach, Kursart, Fachlehrer und Wochenstunden in einer Anfrage an")
	void klassenunterrichtAnlegen() {
		final var ergebnis = service.create(ID_ABSCHNITT, klassenunterricht(), false);

		final var requests = captureRequests();
		assertThat(requests).extracting(r -> r.lernabschnittID).containsExactly(1002L, 1003L, 1005L);
		assertThat(requests.get(0))
				.hasFieldOrPropertyWithValue("fachID", ID_FACH)
				.hasFieldOrPropertyWithValue("kursID", null)
				.hasFieldOrPropertyWithValue("kursart", "PUK")
				.hasFieldOrPropertyWithValue("lehrerID", ID_LEHRER)
				.hasFieldOrPropertyWithValue("wochenstunden", 3);
		assertThat(ergebnis.leistungsdaten).extracting(ld -> ld.lernabschnittID).containsExactly(1002L, 1003L, 1005L);
	}

	@Test
	@DisplayName("Klassenunterricht: das Fach ohne Kurs mit anderer Kursart ergibt nur einen Hinweis, mit gleicher allgemeiner Kursart in einem Kurs wird gesperrt")
	void klassenunterrichtAndereKursart() {
		setLeistungsdaten("PUK", "FU", "DK");
		final var daten = klassenunterricht();
		daten.kursart = "FU";

		final var ergebnis = service.create(ID_ABSCHNITT, daten, true);

		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(3L);
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L, 5L);
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();

		daten.kursart = "G";
		final var ergebnisDk = service.create(ID_ABSCHNITT, daten, true);

		assertThat(ergebnisDk.idsSchuelerFachBelegt).containsExactly(5L);
		assertThat(ergebnisDk.idsSchuelerFachBelegtHinweis).containsExactly(1L, 3L);
	}

	@Test
	@DisplayName("Klassenunterricht in der Oberstufe: gleiche allgemeine Kursart ohne Kurs ist vorhanden, eine Laufbahn-Kursart im Kurs sperrt, ZUV ergibt nur einen Hinweis")
	void klassenunterrichtOberstufe() {
		setJahrgang("EF");
		setLeistungsdaten("GKS", "ZUV", "LK");
		final var daten = klassenunterricht();
		daten.kursart = "GKM";

		final var ergebnis = service.create(ID_ABSCHNITT, daten, true);

		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(1L);
		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(5L);
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(3L);
		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(2L, 3L);
	}

	@Test
	@DisplayName("Kursunterricht: Schüler im Kurs werden übersprungen, das Fach ohne allgemeine Kursart (hier PUK) ergibt nur einen Hinweis, das Fach kommt aus dem Kurs")
	void kursunterrichtAnlegen() {
		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), false);

		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(1L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(2L);
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L, 5L);
		final var requests = captureRequests();
		assertThat(requests).extracting(r -> r.lernabschnittID).containsExactly(1001L, 1003L, 1005L);
		assertThat(requests.get(0))
				.hasFieldOrPropertyWithValue("fachID", ID_FACH)
				.hasFieldOrPropertyWithValue("kursID", ID_KURS)
				.hasFieldOrPropertyWithValue("lehrerID", null);
	}

	@Test
	@DisplayName("Kursunterricht in einem DK-Kurs: Die Kursart E oder G wird aus dem Vorjahr übernommen, ohne Vorjahr bestimmt sie der Kurs")
	void kursunterrichtKursartVorjahr() {
		setKursartKurs("DK");
		setLeistungsdaten("PUK", null, "PUK");
		final var kursarten = new HashMap2D<Long, Long, String>();
		kursarten.put(1L, ID_FACH, "E");
		kursarten.put(3L, ID_FACH, "G");
		when(leistungsdatenRepository.getMap2DKursartOfLastAbschnitt(eq(2024), anyCollection(), eq(List.of(ID_FACH)), eq(List.of("E", "G"))))
				.thenReturn(kursarten);

		service.create(ID_ABSCHNITT, kursunterricht(), false);

		assertThat(captureRequests()).extracting(r -> r.lernabschnittID, r -> r.kursart)
				.containsExactly(tuple(1001L, "E"), tuple(1002L, null), tuple(1003L, "G"), tuple(1005L, null));
		verify(leistungsdatenRepository, times(1)).getMap2DKursartOfLastAbschnitt(anyInt(), anyCollection(), anyCollection(), anyCollection());
	}

	@Test
	@DisplayName("Kursunterricht: Das Vorjahr wird beim Prüfen, bei angegebener Kursart und bei anderen Kursen als DK nicht abgefragt")
	void kursunterrichtOhneKursartVorjahr() {
		setKursartKurs("DK");
		service.create(ID_ABSCHNITT, kursunterricht(), true);
		final var daten = kursunterricht();
		daten.kursart = "G";
		service.create(ID_ABSCHNITT, daten, false);
		setKursartKurs("E");
		service.create(ID_ABSCHNITT, kursunterricht(), false);

		verify(leistungsdatenRepository, never()).getMap2DKursartOfLastAbschnitt(anyInt(), anyCollection(), anyCollection(), anyCollection());
	}

	@Test
	@DisplayName("Kursunterricht: Kursarten ohne allgemeine Kursart (z.B. mehrere AGs) dürfen mehrfach vorkommen und ergeben nur einen Hinweis")
	void kursunterrichtOhneAllgemeineKursart() {
		setKursartKurs("AGGT");
		setLeistungsdaten("PUK", "AGGT", "AGGT");

		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), false);

		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(1L, 2L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerVorhanden).isEmpty();
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
		assertThat(captureRequests()).extracting(r -> r.lernabschnittID).containsExactly(1001L, 1002L, 1003L, 1005L);
	}

	@Test
	@DisplayName("Kursunterricht: verglichen wird die allgemeine Kursart, z.B. sind GKS und GK sowie G-Kurs und E-Kurs gleich")
	void kursunterrichtAllgemeineKursart() {
		setKursartKurs("E");
		setLeistungsdaten("G", "PUK", "DK");

		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), true);

		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(1L, 5L);
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(3L);

		setKursartKurs("GK");
		setJahrgang("EF");
		setLeistungsdaten("GKS", null, "GK");

		final var ergebnisGost = service.create(ID_ABSCHNITT, kursunterricht(), true);

		assertThat(ergebnisGost.idsSchuelerFachBelegt).containsExactly(1L, 5L);
		assertThat(ergebnisGost.idsSchuelerFachBelegtHinweis).isEmpty();
	}

	@Test
	@DisplayName("Kursunterricht in der Oberstufe: ein Fach mit Laufbahn-Kursart sperrt einen Kurs mit anderer Laufbahn-Kursart, ZUV ergibt nur einen Hinweis")
	void kursunterrichtOberstufe() {
		setKursartKurs("GK");
		setJahrgang("EF");
		setLeistungsdaten("LK1", "ZUV", "PJK");

		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), true);

		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(1L, 5L);
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(3L);
		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(2L, 3L);
	}

	@Test
	@DisplayName("Kursunterricht in der Oberstufe: ein ZUV-Kurs ergibt bei einem Fach mit Laufbahn-Kursart oder mit ZUV nur einen Hinweis")
	void kursunterrichtOberstufeZuv() {
		setKursartKurs("ZUV");
		setJahrgang("Q1");
		setLeistungsdaten("GKM", "ZUV", "LK");

		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), true);

		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
	}

	@Test
	@DisplayName("Kursunterricht außerhalb der Oberstufe: Laufbahn-Kursarten sperren nur bei gleicher allgemeiner Kursart")
	void kursunterrichtOhneOberstufe() {
		setKursartKurs("GK");
		setJahrgang("10");
		setLeistungsdaten("LK1", null, "GK");

		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), true);

		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L);
		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(5L);
	}

	@Test
	@DisplayName("Kursunterricht für einen noch nicht angelegten Kurs: geprüft wird mit Fach und Kursart aus der Anfrage, vorhanden ist niemand")
	void kursunterrichtNeuerKursPruefen() {
		final var daten = klassenunterricht();
		daten.istKursunterricht = true;
		daten.kursart = "AGGT";

		final var ergebnis = service.create(ID_ABSCHNITT, daten, true);

		assertThat(ergebnis.idsSchuelerVorhanden).isEmpty();
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
		assertThat(ergebnis.idsSchuelerFachBelegtHinweis).containsExactly(1L, 2L, 5L);
		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(1L, 2L, 3L, 5L);
		assertThat(ergebnis.idsSchuelerOhneLernabschnitt).containsExactly(4L);
	}

	@Test
	@DisplayName("Kursunterricht ohne Kurs kann nur geprüft, aber nicht angelegt werden - BAD_REQUEST")
	void kursunterrichtNeuerKursAnlegen() {
		final var daten = klassenunterricht();
		daten.istKursunterricht = true;
		assertApiException(() -> service.create(ID_ABSCHNITT, daten, false), Response.Status.BAD_REQUEST);
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Ohne anzulegende Schüler wird nichts angelegt")
	void nichtsAnzulegen() {
		final var daten = klassenunterricht();
		daten.idsSchueler.clear();
		daten.idsSchueler.addAll(List.of(1L, 4L));

		final var ergebnis = service.create(ID_ABSCHNITT, daten, false);

		assertThat(ergebnis.idsSchuelerAnzulegen).isEmpty();
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	@DisplayName("Ohne Kompetenz für die Klasse eines der Schüler - FORBIDDEN, auch beim Prüfen und wenn nichts anzulegen ist")
	void ohneKompetenz(final boolean checkOnly) {
		lernabschnitte.get(1001L).Klassen_ID = 20L;
		when(lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(anyCollection(), anyLong()))
				.thenReturn(Map.of(1001L, lernabschnitte.get(1001L)));
		doThrow(new ApiOperationException(Response.Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(20L);
		final var daten = klassenunterricht();
		daten.idsSchueler.clear();
		daten.idsSchueler.add(1L);

		assertApiException(() -> service.create(ID_ABSCHNITT, daten, checkOnly), Response.Status.FORBIDDEN);
		verify(leistungsdatenRepository, never()).findListByLernabschnitt(anyCollection());
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Unbekannter Schuljahresabschnitt - NOT_FOUND")
	void abschnittUnbekannt() {
		assertApiException(() -> service.create(99L, klassenunterricht(), false), Response.Status.NOT_FOUND);
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Unbekannte Lehrkraft - NOT_FOUND")
	void lehrerUnbekannt() {
		when(lehrerRepository.existsByIds(anyCollection())).thenReturn(Set.of());
		assertApiException(() -> service.create(ID_ABSCHNITT, klassenunterricht(), false), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Unbekannter Kurs - NOT_FOUND")
	void kursUnbekannt() {
		final var daten = kursunterricht();
		daten.idKurs = 99L;
		when(kurseRepository.findById(99L)).thenReturn(Optional.empty());
		assertApiException(() -> service.create(ID_ABSCHNITT, daten, false), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Kurs aus einem anderen Schuljahresabschnitt - BAD_REQUEST")
	void kursAndererAbschnitt() {
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(new DTOKurs(ID_KURS, 4L, "D-GK1", ID_FACH)));
		assertApiException(() -> service.create(ID_ABSCHNITT, kursunterricht(), false), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Ungültige Anfragen - BAD_REQUEST: keine Daten, keine Schülerliste, kein Fach ohne Kurs, negative oder zu viele Wochenstunden")
	void ungueltig() {
		assertApiException(() -> service.create(ID_ABSCHNITT, null, false), Response.Status.BAD_REQUEST);
		final var ohneListe = klassenunterricht();
		ohneListe.idsSchueler = null;
		assertApiException(() -> service.create(ID_ABSCHNITT, ohneListe, false), Response.Status.BAD_REQUEST);
		final var ohneFach = klassenunterricht();
		ohneFach.idFach = -1;
		assertApiException(() -> service.create(ID_ABSCHNITT, ohneFach, false), Response.Status.BAD_REQUEST);
		final var negativ = klassenunterricht();
		negativ.wochenstunden = -1;
		assertApiException(() -> service.create(ID_ABSCHNITT, negativ, false), Response.Status.BAD_REQUEST);
		final var zuViele = klassenunterricht();
		zuViele.wochenstunden = 1000;
		assertApiException(() -> service.create(ID_ABSCHNITT, zuViele, false), Response.Status.BAD_REQUEST);
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Klassenunterricht ohne Lehrkraft wird ohne Fachlehrer angelegt")
	void klassenunterrichtWithoutLehrer() {
		final var daten = klassenunterricht();
		daten.idLehrer = null;

		service.create(ID_ABSCHNITT, daten, false);

		assertThat(captureRequests()).isNotEmpty().allSatisfy(r -> assertThat(r.lehrerID).isNull());
		verify(lehrerRepository, never()).existsByIds(anyCollection());
	}

}
