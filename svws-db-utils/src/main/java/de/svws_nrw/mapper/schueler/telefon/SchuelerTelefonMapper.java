package de.svws_nrw.mapper.schueler.telefon;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;

/**
 * MapStruct-Mapper für die Telefoneinträge eines Schülers: mappt das Datenbank-DTO in das Core-DTO, erstellt neue
 * Datenbank-DTOs und überträgt gepatchte Daten auf bestehende Datenbank-DTOs.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchuelerTelefonMapper {

	/** Die Instanz des Mappers. */
	SchuelerTelefonMapper INSTANCE = Mappers.getMapper(SchuelerTelefonMapper.class);

	/**
	 * Mappt ein {@link DTOSchuelerTelefon} in das Core-DTO {@link SchuelerTelefon}. Die Werte werden unverändert aus der
	 * Datenbank übernommen.
	 *
	 * @param entity   der Telefoneintrag aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	SchuelerTelefon toApi(DTOSchuelerTelefon entity);

	/**
	 * Erstellt ein neues {@link DTOSchuelerTelefon} aus einem geprüften Create-Request. Die ID wird beim Speichern im Repository
	 * vergeben.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      der Create-Request
	 *
	 * @return die neue Entität
	 */
	@Mapping(target = "id", ignore = true)
	DTOSchuelerTelefon toDomain(long idSchueler, SchuelerTelefonCreateRequest request);

	/**
	 * Wendet die gesetzten Felder eines Patch-Requests auf einen bestehenden Telefoneintrag an. Nicht gesetzte Felder (undefined)
	 * bleiben unverändert. Die ID und die ID des Schülers sind nicht patchbar.
	 *
	 * @param request   der Patch-Request mit den zu ändernden Feldern
	 * @param entity    der zu aktualisierende Telefoneintrag
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "idSchueler", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(SchuelerTelefonPatchRequest request, @MappingTarget DTOSchuelerTelefon entity);

}
