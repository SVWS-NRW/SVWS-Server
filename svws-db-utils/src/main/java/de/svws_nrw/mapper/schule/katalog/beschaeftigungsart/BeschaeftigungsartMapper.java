package de.svws_nrw.mapper.schule.katalog.beschaeftigungsart;

import de.svws_nrw.core.data.schule.Beschaeftigungsart;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartCreateRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper für die Konvertierung zwischen der Datenbank-Entität {@link DTOBeschaeftigungsart}, dem API-Modell
 * {@link Beschaeftigungsart} und den Requests zum Anlegen und Ändern einer Beschäftigungsart.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface BeschaeftigungsartMapper {

	/** Instanz des Mappers */
	BeschaeftigungsartMapper INSTANCE = Mappers.getMapper(BeschaeftigungsartMapper.class);

	/**
	 * Mappt eine {@link DTOBeschaeftigungsart}-Entity auf das API-Modell {@link Beschaeftigungsart}
	 *
	 * @param entity die Quell-Entity
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	Beschaeftigungsart toApi(DTOBeschaeftigungsart entity);

	/**
	 * Mappt einen {@link BeschaeftigungsartCreateRequest} auf eine neue {@link DTOBeschaeftigungsart}-Entity
	 *
	 * @param dto der {@link BeschaeftigungsartCreateRequest}
	 *
	 * @return die neue {@link DTOBeschaeftigungsart}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	DTOBeschaeftigungsart toDomain(BeschaeftigungsartCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link BeschaeftigungsartPatchRequest} auf eine bestehende {@link DTOBeschaeftigungsart}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined); werden aktualisiert.
	 *
	 * @param dto der {@link BeschaeftigungsartPatchRequest} mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende {@link DTOBeschaeftigungsart}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(BeschaeftigungsartPatchRequest dto, @MappingTarget DTOBeschaeftigungsart entity);

}

