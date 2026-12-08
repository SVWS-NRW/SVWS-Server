package de.svws_nrw.mapper.schueler.sprachpruefung;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.schueler.Sprachpruefung;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.core.types.fach.Sprachpruefungniveau;
import de.svws_nrw.core.utils.schueler.SprachendatenUtils;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;

/**
 * MapStruct-Mapper für die Sprachprüfungen eines Schülers: mappt das Datenbank-DTO in das Core-DTO {@link Sprachpruefung} und
 * überträgt geprüfte Requests auf Datenbank-DTOs. Der Mapper prüft nichts, die Prüfung gegen die Kataloge übernimmt der Service
 * mit dem SchuelerSprachpruefungValidator. Referenzniveau und Note werden unverändert übernommen.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchuelerSprachpruefungMapper {

	/** Die Instanz des Mappers. */
	SchuelerSprachpruefungMapper INSTANCE = Mappers.getMapper(SchuelerSprachpruefungMapper.class);

	/**
	 * Mappt ein {@link DTOSchuelerSprachpruefungen} in das Core-DTO {@link Sprachpruefung}. Nicht gesetzte Wahrheitswerte werden
	 * als {@code false} abgebildet. Die ersetzte Sprache wird aus dem Sprachkürzel bestimmt, die Zeugnisbezeichnung ohne
	 * eigenen Eintrag aus dem Fach der Sprache.
	 *
	 * @param entity   die Sprachprüfung aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	@Mapping(target = "id", source = "ID")
	@Mapping(target = "sprache", source = "Sprache")
	@Mapping(target = "jahrgang", source = "ASDJahrgang")
	@Mapping(target = "anspruchsniveauId", source = "Anspruchsniveau", qualifiedByName = "mapAnspruchsniveauId")
	@Mapping(target = "pruefungsdatum", source = "Pruefungsdatum")
	@Mapping(target = "ersetzteSprache", source = "Sprache", qualifiedByName = "mapErsetzteSprache")
	@Mapping(target = "istHSUPruefung", source = "IstHSUPruefung")
	@Mapping(target = "istFeststellungspruefung", source = "IstFeststellungspruefung")
	@Mapping(target = "kannErstePflichtfremdspracheErsetzen", source = "KannErstePflichtfremdspracheErsetzen")
	@Mapping(target = "kannZweitePflichtfremdspracheErsetzen", source = "KannZweitePflichtfremdspracheErsetzen")
	@Mapping(target = "kannWahlpflichtfremdspracheErsetzen", source = "KannWahlpflichtfremdspracheErsetzen")
	@Mapping(target = "kannBelegungAlsFortgefuehrteSpracheErlauben", source = "KannBelegungAlsFortgefuehrteSpracheErlauben")
	@Mapping(target = "referenzniveau", source = "Referenzniveau")
	@Mapping(target = "note", source = "NotePruefung")
	@Mapping(target = "zeugnisbezeichnung", source = "entity", qualifiedByName = "mapZeugnisbezeichnung")
	Sprachpruefung toApi(DTOSchuelerSprachpruefungen entity);

	/**
	 * Überträgt einen geprüften Create-Request auf ein neues Datenbank-DTO. ID, Schüler-ID und Sprache werden beim Erzeugen
	 * des Datenbank-DTOs gesetzt. Nicht übergebene Wahrheitswerte werden als {@code false} übernommen.
	 *
	 * @param request   der Create-Request
	 * @param entity    das neue Datenbank-DTO
	 */
	@Mapping(target = "ID", ignore = true)
	@Mapping(target = "Schueler_ID", ignore = true)
	@Mapping(target = "Sprache", ignore = true)
	@Mapping(target = "ASDJahrgang", source = "jahrgang")
	@Mapping(target = "Anspruchsniveau", source = "anspruchsniveauId", qualifiedByName = "mapAnspruchsniveau")
	@Mapping(target = "Pruefungsdatum", source = "pruefungsdatum")
	@Mapping(target = "IstHSUPruefung", source = "istHSUPruefung", defaultValue = "false")
	@Mapping(target = "IstFeststellungspruefung", source = "istFeststellungspruefung", defaultValue = "false")
	@Mapping(target = "KannErstePflichtfremdspracheErsetzen", source = "kannErstePflichtfremdspracheErsetzen", defaultValue = "false")
	@Mapping(target = "KannZweitePflichtfremdspracheErsetzen", source = "kannZweitePflichtfremdspracheErsetzen", defaultValue = "false")
	@Mapping(target = "KannWahlpflichtfremdspracheErsetzen", source = "kannWahlpflichtfremdspracheErsetzen", defaultValue = "false")
	@Mapping(target = "KannBelegungAlsFortgefuehrteSpracheErlauben", source = "kannBelegungAlsFortgefuehrteSpracheErlauben", defaultValue = "false")
	@Mapping(target = "Referenzniveau", source = "referenzniveau")
	@Mapping(target = "NotePruefung", source = "note")
	@Mapping(target = "Zeugnisbezeichnung", source = "zeugnisbezeichnung")
	void applyCreateRequest(SchuelerSprachpruefungCreateRequest request, @MappingTarget DTOSchuelerSprachpruefungen entity);

	/**
	 * Wendet die gesetzten Felder eines geprüften Patch-Requests auf das Datenbank-DTO an. Nicht gesetzte Felder (undefined)
	 * bleiben unverändert, ein gesetztes {@code null} leert das Feld. ID, Schüler-ID und Sprache sind nicht patchbar.
	 *
	 * @param request   der Patch-Request mit den zu ändernden Feldern
	 * @param entity    das zu aktualisierende Datenbank-DTO
	 */
	@Mapping(target = "ID", ignore = true)
	@Mapping(target = "Schueler_ID", ignore = true)
	@Mapping(target = "Sprache", ignore = true)
	@Mapping(target = "ASDJahrgang", source = "jahrgang")
	@Mapping(target = "Anspruchsniveau", source = "anspruchsniveauId", qualifiedByName = "mapAnspruchsniveauPatch")
	@Mapping(target = "Pruefungsdatum", source = "pruefungsdatum")
	@Mapping(target = "IstHSUPruefung", source = "istHSUPruefung")
	@Mapping(target = "IstFeststellungspruefung", source = "istFeststellungspruefung")
	@Mapping(target = "KannErstePflichtfremdspracheErsetzen", source = "kannErstePflichtfremdspracheErsetzen")
	@Mapping(target = "KannZweitePflichtfremdspracheErsetzen", source = "kannZweitePflichtfremdspracheErsetzen")
	@Mapping(target = "KannWahlpflichtfremdspracheErsetzen", source = "kannWahlpflichtfremdspracheErsetzen")
	@Mapping(target = "KannBelegungAlsFortgefuehrteSpracheErlauben", source = "kannBelegungAlsFortgefuehrteSpracheErlauben")
	@Mapping(target = "Referenzniveau", source = "referenzniveau")
	@Mapping(target = "NotePruefung", source = "note")
	@Mapping(target = "Zeugnisbezeichnung", source = "zeugnisbezeichnung")
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void patch(SchuelerSprachpruefungPatchRequest request, @MappingTarget DTOSchuelerSprachpruefungen entity);

	/**
	 * Bestimmt die ID des Anspruchsniveaus.
	 *
	 * @param anspruchsniveau   das Anspruchsniveau oder null
	 *
	 * @return die ID des Anspruchsniveaus oder null
	 */
	@Named("mapAnspruchsniveauId")
	default Integer mapAnspruchsniveauId(final Sprachpruefungniveau anspruchsniveau) {
		return (anspruchsniveau == null) ? null : anspruchsniveau.daten.id;
	}

	/**
	 * Bestimmt das Anspruchsniveau zu der übergebenen ID.
	 *
	 * @param idAnspruchsniveau   die ID des Anspruchsniveaus oder null
	 *
	 * @return das Anspruchsniveau oder null, wenn keine oder eine unbekannte ID übergeben wurde
	 */
	@Named("mapAnspruchsniveau")
	default Sprachpruefungniveau mapAnspruchsniveau(final Integer idAnspruchsniveau) {
		return (idAnspruchsniveau == null) ? null : Sprachpruefungniveau.getByID(idAnspruchsniveau);
	}

	/**
	 * Bestimmt das Anspruchsniveau zu der im Patch übergebenen ID.
	 *
	 * @param idAnspruchsniveau   die ID des Anspruchsniveaus aus dem Patch
	 *
	 * @return das Anspruchsniveau oder null, wenn keine oder eine unbekannte ID übergeben wurde
	 */
	@Named("mapAnspruchsniveauPatch")
	default Sprachpruefungniveau mapAnspruchsniveauPatch(final JsonNullable<Integer> idAnspruchsniveau) {
		return ((idAnspruchsniveau == null) || !idAnspruchsniveau.isPresent()) ? null : mapAnspruchsniveau(idAnspruchsniveau.get());
	}

	/**
	 * Bestimmt bei einer Prüfung im herkunftssprachlichen Unterricht die Sprache, die durch die Prüfung ersetzt wird.
	 *
	 * @param sprache   das Sprachkürzel der Sprachprüfung
	 *
	 * @return das Kürzel der ersetzten Sprache oder null
	 */
	@Named("mapErsetzteSprache")
	default String mapErsetzteSprache(final String sprache) {
		return SprachendatenUtils.getErsetzeSprache(sprache);
	}

	/**
	 * Bestimmt die Zeugnisbezeichnung der Sprachprüfung. Ist eine Zeugnisbezeichnung in der Datenbank hinterlegt, so wird
	 * diese verwendet. Andernfalls wird die Bezeichnung des Faches zur Sprache verwendet, bei einem Fach des
	 * herkunftssprachlichen Unterrichts nur der Teil nach dem Bindestrich. Ist kein Fach zur Sprache bekannt, so ist die
	 * Zeugnisbezeichnung leer.
	 *
	 * @param entity   die Sprachprüfung aus der Datenbank
	 *
	 * @return die Zeugnisbezeichnung
	 */
	@Named("mapZeugnisbezeichnung")
	default String mapZeugnisbezeichnung(final DTOSchuelerSprachpruefungen entity) {
		if (entity.Zeugnisbezeichnung != null) {
			return entity.Zeugnisbezeichnung;
		}
		final var fach = Fach.data().getWertByKuerzel(entity.Sprache);
		if (fach == null) {
			return "";
		}
		final var fachEintrag = fach.historie().getLast();
		return fachEintrag.istHKFS ? removeHkfsPraefix(fachEintrag.text) : fachEintrag.text;
	}

	private static String removeHkfsPraefix(final String text) {
		return text.substring(text.lastIndexOf('-') + 1).trim();
	}

}
