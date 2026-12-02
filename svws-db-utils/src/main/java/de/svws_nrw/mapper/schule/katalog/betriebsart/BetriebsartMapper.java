package de.svws_nrw.mapper.schule.katalog.betriebsart;

import de.svws_nrw.core.data.schule.Betriebsart;
import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOBetriebsart}, dem Core-DTO {@link Betriebsart}
 * und den Requests zum Erstellen und Ändern von Betriebsarten.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface BetriebsartMapper {

	/** Instanz des Mappers */
	BetriebsartMapper INSTANCE = Mappers.getMapper(BetriebsartMapper.class);

	/**
	 * Mappt eine {@link DTOBetriebsart}-Entity auf das API-Modell {@link Betriebsart}
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	Betriebsart toApi(DTOBetriebsart entity);

	/**
	 * Mappt einen {@link BetriebsartCreateRequest} auf eine neue {@link DTOBetriebsart}-Entity.
	 *
	 * @param dto der {@link BetriebsartCreateRequest}
	 *
	 * @return die neue {@link DTOBetriebsart}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	DTOBetriebsart toDomain(BetriebsartCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link BetriebsartPatchRequest} auf eine bestehende {@link DTOBetriebsart}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert.
	 *
	 * @param dto      der {@link BetriebsartPatchRequest} mit den zu ändernden Feldern
	 * @param entity  die zu aktualisierende {@link DTOBetriebsart}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "istAenderbar", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(BetriebsartPatchRequest dto, @MappingTarget DTOBetriebsart entity);
}
