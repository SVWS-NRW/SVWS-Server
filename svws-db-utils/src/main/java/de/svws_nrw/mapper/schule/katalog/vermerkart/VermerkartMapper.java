package de.svws_nrw.mapper.schule.katalog.vermerkart;

import de.svws_nrw.core.data.schule.VermerkartEintrag;
import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOVermerkArt}, dem Core-DTO {@link VermerkartEintrag}
 * und den Requests zum Erstellen und Ändern von Vermerkarten.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface VermerkartMapper {

	/** Instanz des Mappers */
	VermerkartMapper INSTANCE = Mappers.getMapper(VermerkartMapper.class);

	/**
	 * Mappt eine {@link DTOVermerkArt}-Entity auf das API-Modell {@link VermerkartEintrag}.
	 * Eine fehlende Sortierung wird auf 32000 gesetzt.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "sortierung", source = "sortierung", defaultValue = "32000")
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	VermerkartEintrag toApi(DTOVermerkArt entity);

	/**
	 * Mappt einen {@link VermerkartCreateRequest} auf eine neue {@link DTOVermerkArt}-Entity.
	 *
	 * @param dto der {@link VermerkartCreateRequest}
	 *
	 * @return die neue {@link DTOVermerkArt}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	DTOVermerkArt toDomain(VermerkartCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link VermerkartPatchRequest} auf eine bestehende {@link DTOVermerkArt}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto    der {@link VermerkartPatchRequest} mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende {@link DTOVermerkArt}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(VermerkartPatchRequest dto, @MappingTarget DTOVermerkArt entity);

}
