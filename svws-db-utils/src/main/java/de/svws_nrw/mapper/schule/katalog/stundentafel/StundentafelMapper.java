package de.svws_nrw.mapper.schule.katalog.stundentafel;

import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelPatchRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen den Datenbank-DTOs {@link DTOStundentafel} und {@link DTOStundentafelFaecher}, den Core-DTOs
 * {@link Stundentafel} und {@link StundentafelFach} sowie den Requests.
 */
@Mapper
public interface StundentafelMapper {

	/** Instanz des Mappers */
	StundentafelMapper INSTANCE = Mappers.getMapper(StundentafelMapper.class);

	/** Die Sortierung, wenn in der Datenbank keine eingetragen ist. */
	String DEFAULT_SORTIERUNG = "32000";

	/**
	 * Mappt eine {@link DTOStundentafel}-Entity ohne ihre Fächer auf das API-Modell {@link Stundentafel}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "id", source = "ID")
	@Mapping(target = "idJahrgang", source = "Jahrgang_ID")
	@Mapping(target = "idSchulgliederung", ignore = true)
	@Mapping(target = "bezeichnung", source = "Bezeichnung", defaultValue = "")
	@Mapping(target = "idFachklasse", source = "Fachklasse_ID")
	@Mapping(target = "istSichtbar", source = "Sichtbar", defaultValue = "true")
	@Mapping(target = "sortierung", source = "Sortierung", defaultValue = DEFAULT_SORTIERUNG)
	@Mapping(target = "faecher", ignore = true)
	Stundentafel toApi(DTOStundentafel entity);

	/**
	 * Mappt eine {@link DTOStundentafelFaecher}-Entity auf das API-Modell {@link StundentafelFach}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "id", source = "ID")
	@Mapping(target = "idStundentafel", source = "Stundentafel_ID")
	@Mapping(target = "idFach", source = "Fach_ID")
	@Mapping(target = "kursartAllg", source = "KursartAllg")
	@Mapping(target = "wochenstunden", source = "WochenStd", defaultValue = "0")
	@Mapping(target = "idLehrer", source = "Lehrer_ID")
	@Mapping(target = "istEpochal", source = "EpochenUnterricht", defaultValue = "false")
	@Mapping(target = "gewichtungAllgemeinbildend", source = "Gewichtung", defaultValue = "1")
	@Mapping(target = "istSichtbar", source = "Sichtbar", defaultValue = "true")
	@Mapping(target = "sortierung", source = "Sortierung", defaultValue = DEFAULT_SORTIERUNG)
	StundentafelFach toApi(DTOStundentafelFaecher entity);

	/**
	 * Erstellt aus einem {@link StundentafelCreateRequest} eine neue {@link DTOStundentafel}-Entity ohne ID. Bei einer
	 * Stundentafel eines Jahrgangs werden ASD-Jahrgang und Schulgliederung aus dem Jahrgang übernommen, bei einer
	 * allgemeinen Stundentafel wird die angegebene Schulgliederung gesetzt.
	 *
	 * @param request    der Request
	 * @param jahrgang   der Jahrgang der Stundentafel oder null bei einer allgemeinen Stundentafel
	 * @param sgl        das Kürzel der Schulgliederung einer allgemeinen Stundentafel oder null
	 *
	 * @return die neue Entity
	 */
	default DTOStundentafel toDomain(final StundentafelCreateRequest request, final DTOJahrgang jahrgang, final String sgl) {
		final DTOStundentafel entity = new DTOStundentafel(-1, request.bezeichnung);
		if (jahrgang != null) {
			entity.Jahrgang_ID = jahrgang.ID;
			applyJahrgang(entity, jahrgang);
		} else {
			entity.SGL = sgl;
		}
		entity.Fachklasse_ID = request.idFachklasse;
		entity.Sichtbar = (request.istSichtbar == null) || request.istSichtbar;
		entity.Sortierung = (request.sortierung == null) ? Integer.valueOf(DEFAULT_SORTIERUNG) : request.sortierung;
		return entity;
	}

	/**
	 * Übernimmt ASD-Jahrgang und Schulgliederung des Jahrgangs in die Stundentafel.
	 *
	 * @param entity     die Stundentafel
	 * @param jahrgang   der Jahrgang
	 */
	default void applyJahrgang(final DTOStundentafel entity, final DTOJahrgang jahrgang) {
		entity.ASDJahrgang = jahrgang.ASDJahrgang;
		entity.SGL = jahrgang.GliederungKuerzel;
	}

	/**
	 * Wendet die im {@link StundentafelPatchRequest} gesetzten Felder auf die Entity an.
	 *
	 * @param request   der Request
	 * @param entity    die zu ändernde Entity
	 */
	default void patch(final StundentafelPatchRequest request, final DTOStundentafel entity) {
		if (request.bezeichnung.isPresent()) {
			entity.Bezeichnung = request.bezeichnung.get();
		}
		if (request.idFachklasse.isPresent()) {
			entity.Fachklasse_ID = request.idFachklasse.get();
		}
		if (request.istSichtbar.isPresent()) {
			entity.Sichtbar = request.istSichtbar.get();
		}
		if (request.sortierung.isPresent()) {
			entity.Sortierung = request.sortierung.get();
		}
	}

	/**
	 * Erstellt aus einem {@link StundentafelFachCreateRequest} eine neue {@link DTOStundentafelFaecher}-Entity ohne ID.
	 *
	 * @param request          der Request
	 * @param idStundentafel   die ID der Stundentafel, zu der das Fach gehört
	 *
	 * @return die neue Entity
	 */
	default DTOStundentafelFaecher toDomain(final StundentafelFachCreateRequest request, final long idStundentafel) {
		final DTOStundentafelFaecher entity = new DTOStundentafelFaecher(-1, idStundentafel, request.idFach);
		entity.KursartAllg = request.kursartAllg;
		entity.WochenStd = (request.wochenstunden == null) ? 0 : request.wochenstunden;
		entity.Lehrer_ID = request.idLehrer;
		entity.EpochenUnterricht = (request.istEpochal != null) && request.istEpochal;
		entity.Gewichtung = (request.gewichtungAllgemeinbildend == null) ? 1 : request.gewichtungAllgemeinbildend;
		entity.Sichtbar = (request.istSichtbar == null) || request.istSichtbar;
		entity.Sortierung = (request.sortierung == null) ? Integer.valueOf(DEFAULT_SORTIERUNG) : request.sortierung;
		return entity;
	}

	/**
	 * Wendet die im {@link StundentafelFachPatchRequest} gesetzten Felder auf die Entity an.
	 *
	 * @param request   der Request
	 * @param entity    die zu ändernde Entity
	 */
	default void patch(final StundentafelFachPatchRequest request, final DTOStundentafelFaecher entity) {
		if (request.idFach.isPresent()) {
			entity.Fach_ID = request.idFach.get();
		}
		if (request.kursartAllg.isPresent()) {
			entity.KursartAllg = request.kursartAllg.get();
		}
		if (request.wochenstunden.isPresent()) {
			entity.WochenStd = request.wochenstunden.get();
		}
		if (request.idLehrer.isPresent()) {
			entity.Lehrer_ID = request.idLehrer.get();
		}
		if (request.istEpochal.isPresent()) {
			entity.EpochenUnterricht = request.istEpochal.get();
		}
		if (request.gewichtungAllgemeinbildend.isPresent()) {
			entity.Gewichtung = request.gewichtungAllgemeinbildend.get();
		}
		if (request.istSichtbar.isPresent()) {
			entity.Sichtbar = request.istSichtbar.get();
		}
		if (request.sortierung.isPresent()) {
			entity.Sortierung = request.sortierung.get();
		}
	}

}
