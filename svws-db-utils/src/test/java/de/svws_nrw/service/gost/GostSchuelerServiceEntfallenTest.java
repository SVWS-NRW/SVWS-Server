package de.svws_nrw.service.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.gost.GostSchuelerGKLWahl;
import de.svws_nrw.core.data.gost.GostSchuelerWiederholung;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.gost.DTOGostSchueler;
import de.svws_nrw.db.dto.current.gost.DTOGostSchuelerWiederholung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.gost.GostJahrgangsdatenRepository;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.gost.GostSchuelerRepository;
import de.svws_nrw.repo.gost.GostSchuelerWiederholungFachwahlenRepository;
import de.svws_nrw.repo.gost.GostSchuelerWiederholungRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;

/**
 * Prüft, dass eine entfallene Wiederholung sofort als nicht vorhanden gilt, auch für die GKL-Wahlen, während eine wartende oder
 * vollzogene erhalten bleibt.
 * Beispiel ist ein Schüler der EF im Abiturjahrgang 2029 mit einer Wiederholung in der EF.1 des Jahrgangs 2030. Die Schule steht
 * nach dem Versetzungslauf im Abschnitt 2027/28.1.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für entfallene Wiederholungen")
class GostSchuelerServiceEntfallenTest {

	private static final long ID_SCHUELER = 1L;
	private static final long ID_JAHRGANG = 5L;
	private static final long ID_ABSCHNITT_VORHER = 19L;
	private static final long ID_ABSCHNITT_EINSTIEG = 20L;
	private static final long ID_VORGABE_BISHER = 100L;
	private static final long ID_VORGABE_WIEDERHOLUNG = 200L;

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private Benutzer benutzer;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository schuelerLernabschnittRepository;

	@Mock
	private GostSchuelerRepository gostSchuelerRepository;

	@Mock
	private GostSchuelerFachbelegungenRepository gostSchuelerFachbelegungenRepository;

	@Mock
	private GostSchuelerWiederholungRepository gostSchuelerWiederholungRepository;

	@Mock
	private GostSchuelerWiederholungFachwahlenRepository gostSchuelerWiederholungFachwahlenRepository;

	@Mock
	private GostJahrgangsdatenRepository gostJahrgangsdatenRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	@BeforeAll
	static void setUp() {
		ASDCoreTypeUtils.initAll();
	}

	private static Schuljahresabschnitt erzeugeAbschnitt(final long id, final int schuljahr, final int abschnitt) {
		final Schuljahresabschnitt result = new Schuljahresabschnitt();
		result.id = id;
		result.schuljahr = schuljahr;
		result.abschnitt = abschnitt;
		return result;
	}

	/**
	 * Stellt die Daten nach dem Versetzungslauf bereit.
	 *
	 * @param stufeNeu        die Stufe des Lernabschnitts im Abschnitt 2027/28.1
	 * @param vermerk         der Versetzungsvermerk im Abschnitt 2026/27.2
	 * @param noteNachpruefung   die Note der Nachprüfung im Abschnitt 2026/27.2 oder null
	 *
	 * @return der Service
	 */
	private GostSchuelerService erzeugeService(final String stufeNeu, final String vermerk, final String noteNachpruefung) {
		return erzeugeService(stufeNeu, vermerk, noteNachpruefung, 2, ID_ABSCHNITT_EINSTIEG);
	}

	/**
	 * Stellt die Daten nach dem Versetzungslauf bereit, mit Status und aktuellem Abschnitt des Schülers.
	 *
	 * @param stufeNeu           die Stufe des aktuellen Lernabschnitts
	 * @param vermerk            der Versetzungsvermerk im Abschnitt 2026/27.2
	 * @param noteNachpruefung   die Note der Nachprüfung im Abschnitt 2026/27.2 oder null
	 * @param idStatus           die ID des Schülerstatus
	 * @param idAbschnitt        die ID des Schuljahresabschnitts, in dem der Schüler steht
	 *
	 * @return der Service
	 */
	private GostSchuelerService erzeugeService(final String stufeNeu, final String vermerk, final String noteNachpruefung, final int idStatus,
			final long idAbschnitt) {
		final Schuljahresabschnitt einstieg = erzeugeAbschnitt(ID_ABSCHNITT_EINSTIEG, 2027, 1);
		final Schuljahresabschnitt vorEinstieg = erzeugeAbschnitt(ID_ABSCHNITT_VORHER, 2026, 2);
		when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		when(benutzer.schuleGetSchuljahresabschnitt()).thenReturn(einstieg);
		when(benutzer.schuleGetAbschnittById(idAbschnitt)).thenReturn((idAbschnitt == ID_ABSCHNITT_EINSTIEG) ? einstieg : vorEinstieg);
		when(benutzer.schuleGetAbschnittBySchuljahrUndHalbjahr(2026, 2)).thenReturn(vorEinstieg);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.GY);

		final DTOGostSchuelerWiederholung dtoWiederholung = new DTOGostSchuelerWiederholung(ID_SCHUELER, 2030, GostHalbjahr.EF1);
		dtoWiederholung.GKL_EF_AF1_Klausurvorgabe_ID = ID_VORGABE_WIEDERHOLUNG;
		when(gostSchuelerWiederholungRepository.findMapByIds(anyCollection())).thenReturn(Map.of(ID_SCHUELER, dtoWiederholung));
		final DTOSchueler schueler = new DTOSchueler(ID_SCHUELER, "GU", idStatus, false);
		schueler.Schuljahresabschnitts_ID = idAbschnitt;
		when(schuelerRepository.findMapByIds(anyCollection())).thenReturn(Map.of(ID_SCHUELER, schueler));

		final DTOSchuelerLernabschnittsdaten aktuell = new DTOSchuelerLernabschnittsdaten(101L, ID_SCHUELER, idAbschnitt, false, false, 0L);
		aktuell.Jahrgang_ID = ID_JAHRGANG;
		aktuell.WechselNr = 0;
		when(schuelerLernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER)).thenReturn(Optional.of(aktuell));
		final DTOJahrgang jahrgang = new DTOJahrgang(ID_JAHRGANG);
		jahrgang.ASDJahrgang = stufeNeu;
		when(jahrgangRepository.findById(ID_JAHRGANG)).thenReturn(Optional.of(jahrgang));

		final DTOSchuelerLernabschnittsdaten vorher = new DTOSchuelerLernabschnittsdaten(100L, ID_SCHUELER, ID_ABSCHNITT_VORHER, false, false, 0L);
		vorher.WechselNr = 0;
		vorher.VersetzungKrz = vermerk;
		vorher.NPV_NoteKrz = noteNachpruefung;
		when(schuelerLernabschnittRepository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT_VORHER)).thenReturn(List.of(vorher));

		return new GostSchuelerService(benutzerRepository, jahrgangRepository, schuelerRepository, schuelerLernabschnittRepository, gostSchuelerRepository,
				gostSchuelerFachbelegungenRepository, gostSchuelerWiederholungRepository, gostSchuelerWiederholungFachwahlenRepository,
				gostJahrgangsdatenRepository, benutzerKompetenzService, false);
	}

	@Test
	@DisplayName("Nach bestandener Nachprüfung gilt die Wiederholung sofort als nicht vorhanden")
	void testBestandenEntfaellt() {
		final GostSchuelerService service = erzeugeService("Q1", "V", "4");
		assertThat(service.getMapWiederholungen(List.of(ID_SCHUELER))).isEmpty();
	}

	@Test
	@DisplayName("Bei offener Nachprüfung bleibt die Wiederholung bestehen und wartet")
	void testNachpruefungOffenBleibt() {
		final GostSchuelerService service = erzeugeService("EF", "NP", null);
		final GostSchuelerWiederholung wiederholung = service.getMapWiederholungen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wiederholung).isNotNull();
		assertThat(wiederholung.nachpruefungOffen).isTrue();
		assertThat(wiederholung.wechselVollzogen).isFalse();
	}

	@Test
	@DisplayName("Ohne Versetzung bleibt die Wiederholung bestehen, der Wechsel ist vollzogen")
	void testNichtVersetztBleibt() {
		final GostSchuelerService service = erzeugeService("EF", "N", null);
		final GostSchuelerWiederholung wiederholung = service.getMapWiederholungen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wiederholung).isNotNull();
		assertThat(wiederholung.wechselVollzogen).isTrue();
	}

	@Test
	@DisplayName("Versetzt, aber noch in der EF: Die Wiederholung bleibt bestehen und wird nicht übernommen")
	void testVersetztNochInDerEF() {
		final GostSchuelerService service = erzeugeService("EF", "V", "4");
		final GostSchuelerWiederholung wiederholung = service.getMapWiederholungen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wiederholung).isNotNull();
		assertThat(wiederholung.wechselVollzogen).isFalse();
	}

	@Test
	@DisplayName("Ein Abgänger, den der Versetzungslauf nicht mehr erfasst, lässt die Wiederholung entfallen")
	void testAbgaengerEntfaellt() {
		final GostSchuelerService service = erzeugeService("EF", "N", null, 9, ID_ABSCHNITT_VORHER);
		assertThat(service.getMapWiederholungen(List.of(ID_SCHUELER))).isEmpty();
	}

	@Test
	@DisplayName("Ein aktiver Schüler, den der Versetzungslauf noch nicht erfasst hat, behält die Wiederholung")
	void testNichtErfasstBleibt() {
		final GostSchuelerService service = erzeugeService("EF", "N", null, 2, ID_ABSCHNITT_VORHER);
		final GostSchuelerWiederholung wiederholung = service.getMapWiederholungen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wiederholung).isNotNull();
		assertThat(wiederholung.wechselVollzogen).isFalse();
		assertThat(wiederholung.wechselEntfaellt).isFalse();
	}

	/**
	 * Stellt die GKL-Wahlen der Schülerdaten der Oberstufe bereit, die sich von denen der Wiederholung unterscheiden.
	 */
	private void erzeugeGostSchueler() {
		final DTOGostSchueler gostSchueler = new DTOGostSchueler(ID_SCHUELER, false);
		gostSchueler.GKL_EF_AF1_Klausurvorgabe_ID = ID_VORGABE_BISHER;
		when(gostSchuelerRepository.findMapByIds(anyCollection())).thenReturn(Map.of(ID_SCHUELER, gostSchueler));
	}

	@Test
	@DisplayName("Nach bestandener Nachprüfung gelten die GKL-Wahlen der bisherigen Planung, auch wenn die Wiederholung noch gespeichert ist")
	void testGklNachBestandenerNachpruefung() {
		final GostSchuelerService service = erzeugeService("Q1", "V", "4");
		erzeugeGostSchueler();
		final GostSchuelerGKLWahl wahl = service.getMapGKLWahlen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wahl.idKlausurvorgabeEF_Sprachen).isEqualTo(ID_VORGABE_BISHER);
	}

	@Test
	@DisplayName("Bei offener Nachprüfung gelten die GKL-Wahlen der Wiederholung")
	void testGklBeiOffenerNachpruefung() {
		final GostSchuelerService service = erzeugeService("EF", "NP", null);
		erzeugeGostSchueler();
		final GostSchuelerGKLWahl wahl = service.getMapGKLWahlen(List.of(ID_SCHUELER)).get(ID_SCHUELER);
		assertThat(wahl.idKlausurvorgabeEF_Sprachen).isEqualTo(ID_VORGABE_WIEDERHOLUNG);
	}

}
