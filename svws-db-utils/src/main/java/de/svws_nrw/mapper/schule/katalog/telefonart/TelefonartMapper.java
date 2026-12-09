package de.svws_nrw.mapper.schule.katalog.telefonart;

import de.svws_nrw.core.data.schule.Telefonart;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartCreateRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOTelefonArt}, dem Core-DTO {@link Telefonart} und den Requests.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface TelefonartMapper {

	/** Instanz des Mappers */
	TelefonartMapper INSTANCE = Mappers.getMapper(TelefonartMapper.class);

	/** Die Sortierung, wenn in der Datenbank keine eingetragen ist. */
	String DEFAULT_SORTIERUNG = "32000";

	/**
	 * Mappt eine {@link DTOTelefonArt}-Entity auf das API-Modell {@link Telefonart}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	@Mapping(target = "bezeichnung", source = "bezeichnung", defaultValue = "")
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = DEFAULT_SORTIERUNG)
	Telefonart toApi(DTOTelefonArt entity);

	/**
	 * Mappt einen {@link TelefonartCreateRequest} auf eine neue {@link DTOTelefonArt}-Entity.
	 *
	 * @param dto der Request
	 *
	 * @return die neue Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	DTOTelefonArt toDomain(TelefonartCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link TelefonartPatchRequest} auf eine bestehende {@link DTOTelefonArt}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto    der Request mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(TelefonartPatchRequest dto, @MappingTarget DTOTelefonArt entity);

}
