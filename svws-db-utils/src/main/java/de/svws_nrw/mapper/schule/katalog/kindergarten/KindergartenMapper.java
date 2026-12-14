package de.svws_nrw.mapper.schule.katalog.kindergarten;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.core.data.schule.Kindergarten;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenCreateRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenPatchRequest;

/**
 * Der Mapper zwischen dem Core-DTO {@link Kindergarten}, der Entity {@link DTOKindergarten} und den Requests.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface KindergartenMapper {

	/** Instanz des Mappers */
	KindergartenMapper INSTANCE = Mappers.getMapper(KindergartenMapper.class);

	/** Die Sortierung, wenn in der Datenbank keine eingetragen ist. */
	String DEFAULT_SORTIERUNG = "32000";

	/**
	 * Mappt eine {@link DTOKindergarten}-Entity auf das API-Modell {@link Kindergarten}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	@Mapping(target = "bezeichnung", source = "bezeichnung", defaultValue = "")
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = DEFAULT_SORTIERUNG)
	Kindergarten toApi(DTOKindergarten entity);

	/**
	 * Mappt einen {@link KindergartenCreateRequest} auf eine neue {@link DTOKindergarten}-Entity.
	 *
	 * @param dto der Request
	 *
	 * @return die neue Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	DTOKindergarten toDomain(KindergartenCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link KindergartenPatchRequest} auf eine bestehende {@link DTOKindergarten}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto    der Request mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende Entity
	 */
	@Mapping(target = "id", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(KindergartenPatchRequest dto, @MappingTarget DTOKindergarten entity);

}
