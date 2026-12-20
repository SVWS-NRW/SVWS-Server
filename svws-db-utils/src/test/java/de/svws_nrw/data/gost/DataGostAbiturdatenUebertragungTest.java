package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.gost.AbiturFachbelegung;
import de.svws_nrw.core.data.gost.AbiturFachbelegungHalbjahr;
import de.svws_nrw.core.data.gost.Abiturdaten;
import de.svws_nrw.core.data.gost.GostFach;
import de.svws_nrw.core.data.gost.GostJahrgangsdaten;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.core.utils.gost.GostFaecherManager;
import de.svws_nrw.data.faecher.DBUtilsFaecherGost;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.gost.GostAbiturdatenService;
import de.svws_nrw.service.gost.GostServiceFactory;
import de.svws_nrw.service.gost.GostServiceFactoryBuilder;

/**
 * Prüft, welche Fächer aus den Leistungsdaten in den Abiturbereich übertragen werden.
 */
@DisplayName("Tests für die Übertragung der Leistungsdaten in den Abiturbereich")
class DataGostAbiturdatenUebertragungTest {

	private static final long ID_SCHUELER = 1L;

	private final List<GostFach> faecher = new ArrayList<>();

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@ParameterizedTest(name = "Abitur {0}: {1}")
	@DisplayName("Instrumental- und vokalpraktische Kurse werden ab dem Abitur 2030 nicht mehr übertragen")
	@CsvSource({ "2029, MU;IN;VO;VX", "2030, MU;VX", "2031, MU;VX" })
	void testUebertrageneFaecher(final int abiturjahr, final String erwartet) throws ApiOperationException {
		final Abiturdaten abidaten = new Abiturdaten();
		abidaten.schuelerID = ID_SCHUELER;
		abidaten.abiturjahr = abiturjahr;
		abidaten.schuljahrAbitur = abiturjahr - 1;
		Arrays.fill(abidaten.bewertetesHalbjahr, true);
		abidaten.fachbelegungen.add(erzeugeBelegung(1, "MU", GostKursart.GK));
		abidaten.fachbelegungen.add(erzeugeBelegung(2, "IN", GostKursart.GK));
		abidaten.fachbelegungen.add(erzeugeBelegung(3, "VO", GostKursart.GK));
		abidaten.fachbelegungen.add(erzeugeBelegung(4, "VX", GostKursart.VTF));

		assertThat(uebertrage(abidaten)).containsExactly(erwartet.split(";"));
	}

	private AbiturFachbelegung erzeugeBelegung(final long idFach, final String kuerzel, final GostKursart kursart) {
		final GostFach fach = new GostFach();
		fach.id = idFach;
		fach.kuerzel = kuerzel;
		fach.kuerzelAnzeige = kuerzel;
		fach.bezeichnung = kuerzel;
		faecher.add(fach);

		final AbiturFachbelegung belegung = new AbiturFachbelegung();
		belegung.fachID = idFach;
		belegung.letzteKursart = kursart.kuerzel;
		for (final GostHalbjahr halbjahr : List.of(GostHalbjahr.Q11, GostHalbjahr.Q12)) {
			final AbiturFachbelegungHalbjahr belegungHalbjahr = new AbiturFachbelegungHalbjahr();
			belegungHalbjahr.halbjahrKuerzel = halbjahr.kuerzel;
			belegungHalbjahr.kursartKuerzel = kursart.kuerzel;
			belegungHalbjahr.wochenstunden = 3;
			belegungHalbjahr.notenkuerzel = "2";
			belegung.belegungen[halbjahr.id] = belegungHalbjahr;
		}
		return belegung;
	}

	/**
	 * Führt die Übertragung durch und bestimmt die Kürzel der gespeicherten Abiturfächer.
	 *
	 * @param abidaten   die Abiturdaten aus den Leistungsdaten
	 *
	 * @return die Kürzel der gespeicherten Abiturfächer
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	private List<String> uebertrage(final Abiturdaten abidaten) throws ApiOperationException {
		final DBEntityManager conn = mock(DBEntityManager.class);
		final Benutzer benutzer = mock(Benutzer.class);
		final GostAbiturdatenService service = mock(GostAbiturdatenService.class);
		final GostServiceFactory factory = mock(GostServiceFactory.class);
		when(conn.getUser()).thenReturn(benutzer);
		when(conn.queryList(anyString(), any(), any())).thenReturn(List.of());
		when(benutzer.schuleGetAbschnittBySchuljahrUndHalbjahr(anyInt(), anyInt())).thenReturn(new Schuljahresabschnitt());
		when(factory.fuerAktuellePlanung()).thenReturn(factory);
		when(factory.getGostAbiturdatenService()).thenReturn(service);
		when(service.get(ID_SCHUELER)).thenReturn(abidaten);
		final GostJahrgangsdaten jahrgangsdaten = new GostJahrgangsdaten();
		jahrgangsdaten.abiturjahr = abidaten.abiturjahr;
		final GostFaecherManager faecherManager = new GostFaecherManager(abidaten.schuljahrAbitur, faecher);

		try (MockedStatic<GostServiceFactoryBuilder> factoryBuilder = mockStatic(GostServiceFactoryBuilder.class);
				MockedStatic<DBUtilsFaecherGost> utilsFaecher = mockStatic(DBUtilsFaecherGost.class);
				MockedStatic<DataGostJahrgangsdaten> dataJahrgangsdaten = mockStatic(DataGostJahrgangsdaten.class)) {
			factoryBuilder.when(GostServiceFactoryBuilder::getGostServiceFactory).thenReturn(factory);
			utilsFaecher.when(() -> DBUtilsFaecherGost.getFaecherManager(abidaten.schuljahrAbitur, conn, abidaten.abiturjahr)).thenReturn(faecherManager);
			dataJahrgangsdaten.when(() -> DataGostJahrgangsdaten.getJahrgangsdaten(conn, abidaten.abiturjahr)).thenReturn(jahrgangsdaten);
			new DataGostAbiturdaten(conn, null).copyAbiturdatenAusLeistungsdaten(ID_SCHUELER);
		}

		final ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(conn, atLeastOnce()).transactionPersist(captor.capture());
		return captor.getAllValues().stream().filter(DTOSchuelerAbiturFach.class::isInstance).map(dto -> ((DTOSchuelerAbiturFach) dto).FachKuerzel).toList();
	}

}
