package de.svws_nrw.mapper.schule.katalog.floskelgruppe;

import de.svws_nrw.core.data.schule.Floskelgruppe;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeCreateRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppePatchRequest;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOFloskelgruppen}, dem Core-DTO {@link Floskelgruppe}
 * und den Requests zum Erstellen und Ändern von Floskelgruppen.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface FloskelgruppeMapper {

	/** Instanz des Mappers */
	FloskelgruppeMapper INSTANCE = Mappers.getMapper(FloskelgruppeMapper.class);

	/**
	 * Mappt eine {@link DTOFloskelgruppen}-Entity auf das API-Modell {@link Floskelgruppe}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	@Mapping(target = "referenziertInAnderenTabellen", ignore = true)
	Floskelgruppe toApi(DTOFloskelgruppen entity);

	/**
	 * Mappt einen {@link FloskelgruppeCreateRequest} auf eine neue {@link DTOFloskelgruppen}-Entity.
	 *
	 * @param dto der {@link FloskelgruppeCreateRequest}
	 *
	 * @return die neue {@link DTOFloskelgruppen}-Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "farbe", ignore = true)
	DTOFloskelgruppen toDomain(FloskelgruppeCreateRequest dto);

	/**
	 * Wendet die Änderungen aus einem {@link FloskelgruppePatchRequest} auf eine bestehende {@link DTOFloskelgruppen}-Entity an.
	 * Nur Felder, die im Request definiert sind (nicht undefined), werden aktualisiert. Die Floskelgruppenart kann mit {@code null} entfernt werden.
	 *
	 * @param dto    der {@link FloskelgruppePatchRequest} mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende {@link DTOFloskelgruppen}-Entity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "farbe", ignore = true)
	@Mapping(target = "idFloskelgruppenart", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(FloskelgruppePatchRequest dto, @MappingTarget DTOFloskelgruppen entity);

	/**
	 * Übernimmt die Floskelgruppenart aus dem {@link FloskelgruppePatchRequest}, wenn sie dort gesetzt ist.
	 * Ein gesetztes {@code null} entfernt die Zuordnung, ein nicht gesetztes Feld lässt sie unverändert.
	 *
	 * @param dto    der {@link FloskelgruppePatchRequest} mit den zu ändernden Feldern
	 * @param entity die zu aktualisierende {@link DTOFloskelgruppen}-Entity
	 */
	@AfterMapping
	default void patchIdFloskelgruppenart(final FloskelgruppePatchRequest dto, @MappingTarget final DTOFloskelgruppen entity) {
		if ((dto != null) && dto.idFloskelgruppenart.isPresent()) {
			entity.idFloskelgruppenart = dto.idFloskelgruppenart.get();
		}
	}

}
