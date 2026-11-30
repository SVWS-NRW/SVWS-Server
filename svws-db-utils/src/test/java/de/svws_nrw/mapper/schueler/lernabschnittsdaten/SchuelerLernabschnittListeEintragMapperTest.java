package de.svws_nrw.mapper.schueler.lernabschnittsdaten;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;

/**
 * Tests für den {@link SchuelerLernabschnittListeEintragMapper}.
 */
class SchuelerLernabschnittListeEintragMapperTest {

	private static final long ID_LERNABSCHNITT = 10L;
	private static final long ID_SCHUELER = 20L;
	private static final long ID_SCHULJAHRESABSCHNITT = 30L;
	private static final long ID_KLASSE = 40L;
	private static final long ID_JAHRGANG = 50L;

	private final SchuelerLernabschnittListeEintragMapper mapper = SchuelerLernabschnittListeEintragMapper.INSTANCE;

	private static DTOSchuelerLernabschnittsdaten lernabschnitt() {
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(ID_LERNABSCHNITT, ID_SCHUELER, ID_SCHULJAHRESABSCHNITT, false, false, 0L);
		lernabschnitt.WechselNr = 2;
		lernabschnitt.SemesterWertung = false;
		lernabschnitt.Wiederholung = true;
		lernabschnitt.PruefOrdnung = "APO-SI";
		lernabschnitt.Klassen_ID = ID_KLASSE;
		lernabschnitt.Jahrgang_ID = ID_JAHRGANG;
		lernabschnitt.ASDJahrgang = "07";
		return lernabschnitt;
	}

	private static DTOSchuljahresabschnitte schuljahresabschnitt() {
		return new DTOSchuljahresabschnitte(ID_SCHULJAHRESABSCHNITT, 2024, 1);
	}

	private static DTOKlassen klasse() {
		final var klasse = new DTOKlassen(ID_KLASSE, ID_SCHULJAHRESABSCHNITT, "7a", false, false);
		klasse.ASDKlasse = "07A";
		return klasse;
	}

	@Test
	@DisplayName("toApi | Übernimmt alle Felder aus Lernabschnitt, Schuljahresabschnitt und Klasse")
	void toApi_uebernimmtAlleFelder() {
		final var result = mapper.toApi(lernabschnitt(), schuljahresabschnitt(), klasse());

		assertThat(result)
				.hasFieldOrPropertyWithValue("id", ID_LERNABSCHNITT)
				.hasFieldOrPropertyWithValue("schuelerID", ID_SCHUELER)
				.hasFieldOrPropertyWithValue("schuljahresabschnitt", ID_SCHULJAHRESABSCHNITT)
				.hasFieldOrPropertyWithValue("schuljahr", 2024)
				.hasFieldOrPropertyWithValue("abschnitt", 1)
				.hasFieldOrPropertyWithValue("wechselNr", 2)
				.hasFieldOrPropertyWithValue("istGewertet", false)
				.hasFieldOrPropertyWithValue("istWiederholung", true)
				.hasFieldOrPropertyWithValue("pruefungsOrdnung", "APO-SI")
				.hasFieldOrPropertyWithValue("klassenID", ID_KLASSE)
				.hasFieldOrPropertyWithValue("klasse", "7a")
				.hasFieldOrPropertyWithValue("klasseStatistik", "07A")
				.hasFieldOrPropertyWithValue("jahrgangID", ID_JAHRGANG)
				.hasFieldOrPropertyWithValue("jahrgang", "07");
	}

	@Test
	@DisplayName("toApi | Ohne Klasse bleiben die Klassenbezeichnungen leer")
	void toApi_ohneKlasse() {
		final var lernabschnitt = lernabschnitt();
		lernabschnitt.Klassen_ID = null;

		final var result = mapper.toApi(lernabschnitt, schuljahresabschnitt(), null);

		assertThat(result)
				.hasFieldOrPropertyWithValue("klassenID", null)
				.hasFieldOrPropertyWithValue("klasse", "")
				.hasFieldOrPropertyWithValue("klasseStatistik", "");
	}

	@Test
	@DisplayName("toApi | Fehlende Semesterwertung gilt als gewertet, fehlende Wiederholung als keine Wiederholung")
	void toApi_wertungUndWiederholungNull() {
		final var lernabschnitt = lernabschnitt();
		lernabschnitt.SemesterWertung = null;
		lernabschnitt.Wiederholung = null;

		final var result = mapper.toApi(lernabschnitt, schuljahresabschnitt(), klasse());

		assertThat(result)
				.hasFieldOrPropertyWithValue("istGewertet", true)
				.hasFieldOrPropertyWithValue("istWiederholung", false);
	}

	@Test
	@DisplayName("toApi | Fehlende Wechsel-Nr. wird als 0 abgebildet")
	void toApi_wechselNrNull() {
		final var lernabschnitt = lernabschnitt();
		lernabschnitt.WechselNr = null;

		final var result = mapper.toApi(lernabschnitt, schuljahresabschnitt(), klasse());

		assertThat(result).hasFieldOrPropertyWithValue("wechselNr", 0);
	}

	@Test
	@DisplayName("mapIstGewertet | Liefert den gesetzten Wert, ohne Angabe true")
	void mapIstGewertet() {
		assertThat(mapper.mapIstGewertet(null)).isTrue();
		assertThat(mapper.mapIstGewertet(true)).isTrue();
		assertThat(mapper.mapIstGewertet(false)).isFalse();
	}

	@Test
	@DisplayName("mapIstWiederholung | Liefert den gesetzten Wert, ohne Angabe false")
	void mapIstWiederholung() {
		assertThat(mapper.mapIstWiederholung(null)).isFalse();
		assertThat(mapper.mapIstWiederholung(true)).isTrue();
		assertThat(mapper.mapIstWiederholung(false)).isFalse();
	}

}
