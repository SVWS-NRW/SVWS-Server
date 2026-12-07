package de.svws_nrw.mapper.schueler.sprachenfolge;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeCreateRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgePatchRequest;

/**
 * MapStruct-Mapper für die Sprachenfolge eines Schülers: mappt das Datenbank-DTO in das Core-DTO {@link Sprachbelegung} und
 * überträgt geprüfte Daten auf Datenbank-DTOs. Der Mapper prüft nichts, die Prüfung gegen die Kataloge übernimmt der Service
 * mit dem SchuelerSprachenfolgeValidator. Das Referenzniveau wird unverändert übernommen.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchuelerSprachenfolgeMapper {

	/** Die Instanz des Mappers. */
	SchuelerSprachenfolgeMapper INSTANCE = Mappers.getMapper(SchuelerSprachenfolgeMapper.class);

	/**
	 * Mappt ein {@link DTOSchuelerSprachenfolge} in das Core-DTO {@link Sprachbelegung}. Nicht gesetzte Wahrheitswerte werden
	 * als {@code false} abgebildet.
	 *
	 * @param entity   die Sprachbelegung aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	@Mapping(target = "id", source = "ID")
	@Mapping(target = "sprache", source = "Sprache")
	@Mapping(target = "istNachweis", source = "IstNachweis")
	@Mapping(target = "reihenfolge", source = "ReihenfolgeNr")
	@Mapping(target = "belegungVonJahrgang", source = "ASDJahrgangVon")
	@Mapping(target = "belegungVonAbschnitt", source = "AbschnittVon")
	@Mapping(target = "belegungBisJahrgang", source = "ASDJahrgangBis")
	@Mapping(target = "belegungBisAbschnitt", source = "AbschnittBis")
	@Mapping(target = "referenzniveau", source = "Referenzniveau")
	@Mapping(target = "hatKleinesLatinum", source = "KleinesLatinumErreicht")
	@Mapping(target = "hatLatinum", source = "LatinumErreicht")
	@Mapping(target = "hatGraecum", source = "GraecumErreicht")
	@Mapping(target = "hatHebraicum", source = "HebraicumErreicht")
	Sprachbelegung toApi(DTOSchuelerSprachenfolge entity);

	/**
	 * Überträgt einen Create-Request in das Core-DTO {@link Sprachbelegung}. Die ID bleibt ungesetzt.
	 *
	 * @param request   der Create-Request
	 *
	 * @return das Core-DTO mit den Werten des Requests
	 */
	@Mapping(target = "id", ignore = true)
	Sprachbelegung toApi(SchuelerSprachenfolgeCreateRequest request);

	/**
	 * Wendet die gesetzten Felder eines Patch-Requests auf das Core-DTO an. Nicht gesetzte Felder (undefined) bleiben
	 * unverändert, ein gesetztes {@code null} leert das Feld.
	 *
	 * @param request   der Patch-Request mit den zu ändernden Feldern
	 * @param daten     das zu aktualisierende Core-DTO
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "sprache", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patchDaten(SchuelerSprachenfolgePatchRequest request, @MappingTarget Sprachbelegung daten);

	/**
	 * Überträgt die geprüften Daten vollständig auf das Datenbank-DTO. ID, Schüler-ID und Sprache bleiben unverändert.
	 *
	 * @param daten    die geprüften Daten der Sprachbelegung
	 * @param entity   das zu aktualisierende Datenbank-DTO
	 */
	@Mapping(target = "ID", ignore = true)
	@Mapping(target = "Schueler_ID", ignore = true)
	@Mapping(target = "Sprache", ignore = true)
	@Mapping(target = "IstNachweis", source = "istNachweis")
	@Mapping(target = "ReihenfolgeNr", source = "reihenfolge")
	@Mapping(target = "ASDJahrgangVon", source = "belegungVonJahrgang")
	@Mapping(target = "AbschnittVon", source = "belegungVonAbschnitt")
	@Mapping(target = "ASDJahrgangBis", source = "belegungBisJahrgang")
	@Mapping(target = "AbschnittBis", source = "belegungBisAbschnitt")
	@Mapping(target = "Referenzniveau", source = "referenzniveau")
	@Mapping(target = "KleinesLatinumErreicht", source = "hatKleinesLatinum")
	@Mapping(target = "LatinumErreicht", source = "hatLatinum")
	@Mapping(target = "GraecumErreicht", source = "hatGraecum")
	@Mapping(target = "HebraicumErreicht", source = "hatHebraicum")
	void update(Sprachbelegung daten, @MappingTarget DTOSchuelerSprachenfolge entity);

}
