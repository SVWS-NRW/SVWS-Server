package de.svws_nrw.mapper.schule.katalog.entlassgrund;

import de.svws_nrw.core.data.kataloge.KatalogEntlassgrund;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundCreateRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOEntlassarten}, dem Core-DTO {@link KatalogEntlassgrund}
 * und den Requests zum Erstellen und Ändern von Entlassgründen.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface EntlassgrundMapper {

	/** Instanz des Mappers */
	EntlassgrundMapper INSTANCE = Mappers.getMapper(EntlassgrundMapper.class);

	/**
	 * Mappt eine {@link DTOEntlassarten}-Entity auf das API-Modell {@link KatalogEntlassgrund}
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "bezeichnung", defaultValue = "")
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	KatalogEntlassgrund toApi(DTOEntlassarten entity);

	/**
	 * Mappt einen {@link EntlassgrundCreateRequest} auf eine neue {@link DTOEntlassarten}-Entity.
	 *
	 * @param dto der {@link EntlassgrundCreateRequest}
	 *
	 * @return die neue {@link DTOEntlassarten}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	DTOEntlassarten toDomain(EntlassgrundCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link EntlassgrundPatchRequest} auf eine bestehende {@link DTOEntlassarten}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto    der {@link EntlassgrundPatchRequest} mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende {@link DTOEntlassarten}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "bezeichnung", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(EntlassgrundPatchRequest dto, @MappingTarget DTOEntlassarten entity);

}
