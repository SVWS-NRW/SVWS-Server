package de.svws_nrw.mapper.schule.katalog.floskel;

import de.svws_nrw.core.data.schule.Floskel;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.floskel.FloskelCreateRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOFloskeln}, dem Core-DTO {@link Floskel}
 * und den Requests zum Erstellen und Ändern von Floskeln.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface FloskelMapper {

	/** Instanz des Mappers */
	FloskelMapper INSTANCE = Mappers.getMapper(FloskelMapper.class);

	/** Sortierung für Floskeln ohne eigene Angabe. */
	String DEFAULT_SORTIERUNG = "32000";

	/**
	 * Mappt eine {@link DTOFloskeln}-Entity auf das API-Modell {@link Floskel}.
	 * Die Jahrgänge werden vom Service ergänzt.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO ohne Jahrgänge
	 */
	@Mapping(target = "idsJahrgaenge", ignore = true)
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = DEFAULT_SORTIERUNG)
	Floskel toApi(DTOFloskeln entity);

	/**
	 * Mappt einen {@link FloskelCreateRequest} auf eine neue {@link DTOFloskeln}-Entity.
	 *
	 * @param dto der Request
	 *
	 * @return die neue Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istSichtbar", constant = "true")
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = DEFAULT_SORTIERUNG)
	DTOFloskeln toDomain(FloskelCreateRequest dto);

	/**
	 * Wendet die im {@link FloskelPatchRequest} gesetzten Felder auf eine bestehende Entity an.
	 * Ein gesetztes {@code null} bei Fach oder Niveau entfernt den Wert.
	 *
	 * @param dto    der Request mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istSichtbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(FloskelPatchRequest dto, @MappingTarget DTOFloskeln entity);

}
