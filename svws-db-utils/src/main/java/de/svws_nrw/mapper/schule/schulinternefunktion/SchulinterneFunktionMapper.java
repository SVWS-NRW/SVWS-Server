package de.svws_nrw.mapper.schule.schulinternefunktion;

import de.svws_nrw.core.data.schule.SchulinterneFunktion;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionCreateRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOSchulinterneFunktion}, dem Core-DTO {@link SchulinterneFunktion} und den Requests.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchulinterneFunktionMapper {

	/** Instanz des Mappers. */
	SchulinterneFunktionMapper INSTANCE = Mappers.getMapper(SchulinterneFunktionMapper.class);

	/** Die Sortierung, wenn in der Datenbank keine eingetragen ist. */
	String DEFAULT_SORTIERUNG = "32000";

	/**
	 * Mappt eine {@link DTOSchulinterneFunktion}-Entity auf das API-Modell {@link SchulinterneFunktion}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	@Mapping(target = "bezeichnung", source = "bezeichnung", defaultValue = "")
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = DEFAULT_SORTIERUNG)
	SchulinterneFunktion toApi(DTOSchulinterneFunktion entity);

	/**
	 * Mappt einen {@link SchulinterneFunktionCreateRequest} auf eine neue {@link DTOSchulinterneFunktion}-Entity.
	 *
	 * @param dto der Request
	 *
	 * @return die neue Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	DTOSchulinterneFunktion toDomain(SchulinterneFunktionCreateRequest dto);

	/**
	 * Wendet die Änderung aus einem {@link SchulinterneFunktionPatchRequest} auf eine bestehende
	 * {@link DTOSchulinterneFunktion}-Entity an. Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto    der Request mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende Entity
	 */
	@Mapping(target = "id", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(SchulinterneFunktionPatchRequest dto, @MappingTarget DTOSchulinterneFunktion entity);

}
