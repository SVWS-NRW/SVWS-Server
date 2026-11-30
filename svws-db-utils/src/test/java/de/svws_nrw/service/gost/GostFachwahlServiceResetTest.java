package de.svws_nrw.service.gost;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.gost.DTOGostJahrgangsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.gost.GostJahrgangFachbelegungenRepository;
import de.svws_nrw.repo.gost.GostJahrgangsdatenRepository;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.gost.GostSchuelerRepository;
import de.svws_nrw.repo.gost.klausuren.GostKlausurenVorgabeRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;

/**
 * Prüft, dass das Zurücksetzen der Fachwahlen eines Abiturjahrgangs die Wiederholungen der Schüler vorher abschließt. Sonst schriebe
 * die Umleitung der Planung bei einer entfallenen, noch gespeicherten Wiederholung in deren Tabellen statt in die gültige Planung.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Tests für das Zurücksetzen der Fachwahlen eines Abiturjahrgangs")
class GostFachwahlServiceResetTest {

	private static final long ID_SCHUELER = 1L;
	private static final int ABITURJAHR = 2029;

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository schuelerLernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private FachRepository fachRepository;

	@Mock
	private GostSchuelerRepository gostSchuelerRepository;

	@Mock
	private GostSchuelerFachbelegungenRepository gostSchuelerFachbelegungenRepository;

	@Mock
	private GostJahrgangsdatenRepository gostJahrgangsdatenRepository;

	@Mock
	private GostJahrgangFachbelegungenRepository gostJahrgangFachbelegungenRepository;

	@Mock
	private GostKlausurenVorgabeRepository gostKlausurenVorgabeRepository;

	@Mock
	private GostAbiturdatenService gostAbiturdatenService;

	@Mock
	private GostSchuelerService gostSchuelerService;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	@BeforeEach
	void setUp() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.any(Runnable.class)))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});
		final Benutzer benutzer = mock(Benutzer.class);
		when(benutzer.schuleHatGymOb()).thenReturn(true);
		when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		when(gostJahrgangsdatenRepository.findById(ABITURJAHR)).thenReturn(Optional.of(mock(DTOGostJahrgangsdaten.class)));
		when(gostSchuelerService.getByAbiturjahrgang(ABITURJAHR)).thenReturn(List.of(new DTOSchueler(ID_SCHUELER, "GU", 2, false)));
		when(gostSchuelerService.getMapWiederholungen(ArgumentMatchers.anyCollection())).thenReturn(Map.of());
		when(gostJahrgangFachbelegungenRepository.getMap2DByAbiturjahrgangAndFachID(List.of(ABITURJAHR))).thenReturn(new HashMap2D<>());
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	@Test
	@DisplayName("resetAbiturjahrgang: Die Wiederholungen werden abgeschlossen, bevor die Fachwahlen gelöscht werden")
	void testWiederholungenVorDemZuruecksetzenAbschliessen() {
		final GostFachwahlService service = new GostFachwahlService(benutzerRepository, schuelerRepository, schuelerLernabschnittRepository,
				schuelerLeistungsdatenRepository, jahrgangRepository, fachRepository, gostSchuelerRepository, gostSchuelerFachbelegungenRepository,
				gostJahrgangsdatenRepository, gostJahrgangFachbelegungenRepository, gostKlausurenVorgabeRepository, gostAbiturdatenService,
				gostSchuelerService);

		service.resetAbiturjahrgang(ABITURJAHR);

		final InOrder reihenfolge = inOrder(gostSchuelerService, gostSchuelerFachbelegungenRepository);
		reihenfolge.verify(gostSchuelerService).uebernehmeWiederholungen(List.of(ID_SCHUELER));
		reihenfolge.verify(gostSchuelerFachbelegungenRepository).deleteMultipleBySchuelerID(List.of(ID_SCHUELER));
	}

}
