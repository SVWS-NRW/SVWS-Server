package de.svws_nrw.mapper.schueler.lernabschnittsdaten;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;

/**
 * MapStruct-Mapper für die Erstellung eines {@link SchuelerLernabschnittListeEintrag} aus einem Lernabschnitt
 * ({@link DTOSchuelerLernabschnittsdaten}), dessen Schuljahresabschnitt ({@link DTOSchuljahresabschnitte}) und dessen
 * Klasse ({@link DTOKlassen}). Ist keine Klasse vorhanden, so bleiben die Klassenbezeichnungen leer.
 */
@Mapper
public interface SchuelerLernabschnittListeEintragMapper {

	/** Die Instanz des Mappers. */
	SchuelerLernabschnittListeEintragMapper INSTANCE = Mappers.getMapper(SchuelerLernabschnittListeEintragMapper.class);

	/**
	 * Mappt einen Lernabschnitt zusammen mit seinem Schuljahresabschnitt und seiner Klasse auf einen
	 * {@link SchuelerLernabschnittListeEintrag}.
	 *
	 * @param lernabschnitt          der Lernabschnitt aus der Datenbank
	 * @param schuljahresabschnitt   der Schuljahresabschnitt des Lernabschnitts
	 * @param klasse                 die Klasse des Lernabschnitts oder null
	 *
	 * @return der Listeneintrag
	 */
	@Mapping(target = "id", source = "lernabschnitt.ID")
	@Mapping(target = "schuelerID", source = "lernabschnitt.Schueler_ID")
	@Mapping(target = "schuljahresabschnitt", source = "lernabschnitt.Schuljahresabschnitts_ID")
	@Mapping(target = "schuljahr", source = "schuljahresabschnitt.Jahr")
	@Mapping(target = "abschnitt", source = "schuljahresabschnitt.Abschnitt")
	@Mapping(target = "wechselNr", source = "lernabschnitt.WechselNr")
	@Mapping(target = "istGewertet", source = "lernabschnitt.SemesterWertung", qualifiedByName = "mapIstGewertet")
	@Mapping(target = "istWiederholung", source = "lernabschnitt.Wiederholung", qualifiedByName = "mapIstWiederholung")
	@Mapping(target = "pruefungsOrdnung", source = "lernabschnitt.PruefOrdnung")
	@Mapping(target = "klassenID", source = "lernabschnitt.Klassen_ID")
	@Mapping(target = "klasse", source = "klasse.Klasse")
	@Mapping(target = "klasseStatistik", source = "klasse.ASDKlasse")
	@Mapping(target = "jahrgangID", source = "lernabschnitt.Jahrgang_ID")
	@Mapping(target = "jahrgang", source = "lernabschnitt.ASDJahrgang")
	SchuelerLernabschnittListeEintrag toApi(DTOSchuelerLernabschnittsdaten lernabschnitt, DTOSchuljahresabschnitte schuljahresabschnitt,
			DTOKlassen klasse);

	/**
	 * Ein Lernabschnitt ohne Angabe zur Semesterwertung gilt als gewertet.
	 *
	 * @param semesterWertung   die Angabe zur Semesterwertung oder null
	 *
	 * @return true, wenn der Lernabschnitt gewertet ist
	 */
	@Named("mapIstGewertet")
	default boolean mapIstGewertet(final Boolean semesterWertung) {
		return !Boolean.FALSE.equals(semesterWertung);
	}

	/**
	 * Ein Lernabschnitt ohne Angabe zur Wiederholung gilt nicht als Wiederholung.
	 *
	 * @param wiederholung   die Angabe zur Wiederholung oder null
	 *
	 * @return true, wenn der Lernabschnitt eine Wiederholung ist
	 */
	@Named("mapIstWiederholung")
	default boolean mapIstWiederholung(final Boolean wiederholung) {
		return Boolean.TRUE.equals(wiederholung);
	}

}
