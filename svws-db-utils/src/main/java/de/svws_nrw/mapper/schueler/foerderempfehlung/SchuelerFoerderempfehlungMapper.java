package de.svws_nrw.mapper.schueler.foerderempfehlung;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.asd.data.schueler.SchuelerFoerderempfehlung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;

/**
 * MapStruct-Mapper für die Förderempfehlungen eines Schülers: mappt das Datenbank-DTO in das Core-DTO, erstellt neue
 * Datenbank-DTOs und überträgt gepatchte Daten auf bestehende Datenbank-DTOs. Die Spalten für Klasse und Änderungsdaten
 * sind nicht Teil der API und werden weder gelesen noch geschrieben.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchuelerFoerderempfehlungMapper {

	/** Die Instanz des Mappers. */
	SchuelerFoerderempfehlungMapper INSTANCE = Mappers.getMapper(SchuelerFoerderempfehlungMapper.class);

	/**
	 * Mappt ein {@link DTOSchuelerFoerderempfehlung} in das Core-DTO {@link SchuelerFoerderempfehlung}.
	 *
	 * @param entity   die Förderempfehlung aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	SchuelerFoerderempfehlung toApi(DTOSchuelerFoerderempfehlung entity);

	/**
	 * Erstellt ein neues {@link DTOSchuelerFoerderempfehlung} aus einem geprüften Create-Request.
	 *
	 * @param guid      die neu erzeugte GUID der Förderempfehlung
	 * @param request   der Create-Request
	 *
	 * @return die neue Entität
	 */
	@Mapping(target = "idKlasse", ignore = true)
	@Mapping(target = "datumAenderungSchild", ignore = true)
	@Mapping(target = "datumAenderungSchildWeb", ignore = true)
	DTOSchuelerFoerderempfehlung toDomain(String guid, SchuelerFoerderempfehlungCreateRequest request);

	/**
	 * Wendet die gesetzten Felder eines Patch-Requests auf eine bestehende Förderempfehlung an. Nicht gesetzte Felder (undefined)
	 * bleiben unverändert, ein gesetztes {@code null} leert das Feld. GUID, Lernabschnitt und Anlegedatum sind nicht patchbar.
	 *
	 * @param request   der Patch-Request mit den zu ändernden Feldern
	 * @param entity    die zu aktualisierende Förderempfehlung
	 */
	@Mapping(target = "guid", ignore = true)
	@Mapping(target = "idLernabschnitt", ignore = true)
	@Mapping(target = "datumAngelegt", ignore = true)
	@Mapping(target = "idKlasse", ignore = true)
	@Mapping(target = "datumAenderungSchild", ignore = true)
	@Mapping(target = "datumAenderungSchildWeb", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(SchuelerFoerderempfehlungPatchRequest request, @MappingTarget DTOSchuelerFoerderempfehlung entity);

}
