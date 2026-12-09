package de.svws_nrw.mapper.schule.katalog.floskel;

import de.svws_nrw.core.data.schule.FloskelJahrgangZuordnung;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.service.schule.katalog.floskel.FloskelJahrgangZuordnungCreateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * Mapper zwischen dem Datenbank-DTO {@link DTOFloskelnJahrgaenge}, dem Core-DTO {@link FloskelJahrgangZuordnung}
 * und dem Request zum Erstellen einer Zuordnung.
 */
@Mapper
public interface FloskelJahrgangZuordnungMapper {

	/** Instanz des Mappers */
	FloskelJahrgangZuordnungMapper INSTANCE = Mappers.getMapper(FloskelJahrgangZuordnungMapper.class);

	/**
	 * Mappt eine {@link DTOFloskelnJahrgaenge}-Entity auf das API-Modell {@link FloskelJahrgangZuordnung}.
	 *
	 * @param entity die Quell-Entity
	 *
	 * @return das befüllte Core-DTO
	 */
	FloskelJahrgangZuordnung toApi(DTOFloskelnJahrgaenge entity);

	/**
	 * Mappt einen {@link FloskelJahrgangZuordnungCreateRequest} auf eine neue {@link DTOFloskelnJahrgaenge}-Entity.
	 *
	 * @param dto der Request
	 *
	 * @return die neue Entity ohne ID
	 */
	@Mapping(target = "id", ignore = true)
	DTOFloskelnJahrgaenge toDomain(FloskelJahrgangZuordnungCreateRequest dto);

}
