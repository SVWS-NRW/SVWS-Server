package de.svws_nrw.mapper.schueler.abitur;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import de.svws_nrw.core.data.gost.AbiturKursMarkierung;
import de.svws_nrw.core.data.schueler.SchuelerAbitur;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFach;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFachHalbjahr;
import de.svws_nrw.core.types.gost.AbiturBelegungsart;
import de.svws_nrw.core.types.gost.GostBesondereLernleistung;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.db.converter.current.gost.AbiturKursMarkierungConverter;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.mapper.JsonNullableMapper;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachHalbjahrRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPutRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPutRequest;

/**
 * MapStruct-Mapper für die gespeicherten Abiturdaten eines Schülers. Die Werte werden unverändert übertragen und nicht berechnet.
 */
@Mapper(uses = JsonNullableMapper.class)
public interface SchuelerAbiturMapper {

	/** Die Instanz des Mappers. */
	SchuelerAbiturMapper INSTANCE = Mappers.getMapper(SchuelerAbiturMapper.class);

	/**
	 * Mappt die Abiturdaten eines Schülers und die zugehörigen Fächer in das Core-DTO.
	 *
	 * @param entity    die Abiturdaten aus der Datenbank
	 * @param faecher   die Abiturdaten zu den Fächern aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	@Mapping(source = "entity.Schueler_ID", target = "idSchueler")
	@Mapping(source = "entity.Schuljahresabschnitts_ID", target = "idSchuljahresabschnitt")
	@Mapping(source = "faecher", target = "faecher")
	@Mapping(source = "entity.FehlstundenSumme", target = "fehlstundenSumme")
	@Mapping(source = "entity.FehlstundenSummeUnentschuldigt", target = "fehlstundenSummeUnentschuldigt")
	@Mapping(source = "entity.FacharbeitFach", target = "facharbeitFach")
	@Mapping(source = "entity.FacharbeitNotenpunkte", target = "facharbeitNotenpunkte")
	@Mapping(source = "entity.ProjektkursThema", target = "projektkursThema")
	@Mapping(source = "entity.FremdspracheSekIManuellGeprueft", target = "fremdspracheSekIManuellGeprueft")
	@Mapping(source = "entity.BlockI_AnzahlKurseEingebracht", target = "block1AnzahlKurse")
	@Mapping(source = "entity.BlockI_AnzahlDefiziteEingebracht", target = "block1DefiziteGesamt")
	@Mapping(source = "entity.BlockI_AnzahlDefiziteLK", target = "block1DefiziteLK")
	@Mapping(source = "entity.BlockI_AnzahlDefizite0Punkte", target = "block1Defizite0Punkte")
	@Mapping(source = "entity.BlockI_PunktsummeNormiert", target = "block1PunktSummeNormiert")
	@Mapping(source = "entity.BlockI_NotenpunktdurchschnittEingebrachterKurse", target = "block1NotenpunkteDurchschnitt")
	@Mapping(source = "entity.BlockI_SummeNotenpunkteGK", target = "block1PunktSummeGK")
	@Mapping(source = "entity.BlockI_SummeNotenpunkteLK", target = "block1PunktSummeLK")
	@Mapping(source = "entity.BlockI_HatZulassung", target = "block1Zulassung")
	@Mapping(source = "entity.BesondereLernleistungArt", target = "besondereLernleistungArt")
	@Mapping(source = "entity.BesondereLernleistungNotenpunkte", target = "besondereLernleistungNotenpunkte")
	@Mapping(source = "entity.BesondereLernleistungThema", target = "besondereLernleistungThema")
	@Mapping(source = "entity.Pruefung_Punktsumme", target = "block2PunktSumme")
	@Mapping(source = "entity.Pruefung_AnzahlDefizite", target = "block2DefiziteGesamt")
	@Mapping(source = "entity.Pruefung_AnzahlDefiziteLK", target = "block2DefiziteLK")
	@Mapping(source = "entity.Pruefung_hatBestanden", target = "hatBestanden")
	@Mapping(source = "entity.AbiturNote", target = "note")
	@Mapping(source = "entity.AbiturGesamtPunktzahl", target = "gesamtPunkte")
	@Mapping(source = "entity.VerbesserungAbPunktzahl", target = "verbesserungAbPunktzahl")
	@Mapping(source = "entity.VerbesserungBenoetigePunkte", target = "verbesserungBenoetigtePunkte")
	SchuelerAbitur toApi(DTOSchuelerAbitur entity, List<DTOSchuelerAbiturFach> faecher);

	/**
	 * Mappt die Abiturdaten zu einem Fach in das Core-DTO.
	 *
	 * @param entity   die Abiturdaten zu dem Fach aus der Datenbank
	 *
	 * @return das Core-DTO
	 */
	@Mapping(source = "Fach_ID", target = "idFach")
	@Mapping(source = "entity", target = "halbjahre")
	@Mapping(source = "AbiturFach", target = "abiturFach")
	@Mapping(source = "KursartAllgemein", target = "kursart")
	@Mapping(source = "Kurs_ID", target = "idKurs")
	@Mapping(source = "Fachlehrer_ID", target = "idFachlehrer")
	@Mapping(source = "Facharbeit_Notenpunkte", target = "facharbeitNotenpunkte")
	@Mapping(source = "Facharbeit_MarkiertFuerAbiturBerechnung", target = "facharbeitFuerBerechnung")
	@Mapping(source = "ZulassungPunktsumme", target = "block1PunktSumme")
	@Mapping(source = "ZulassungNotenpunktdurchschnitt", target = "block1NotenpunkteDurchschnitt")
	@Mapping(source = "PruefungNotenpunkte", target = "block2Notenpunkte")
	@Mapping(source = "PruefungPunktsummeZwischenstand", target = "block2PunkteZwischenstand")
	@Mapping(source = "PruefungMuendlichAbweichung", target = "block2MuendlichePruefungAbweichung")
	@Mapping(source = "PruefungMuendlichBestehen", target = "block2MuendlichePruefungBestehen")
	@Mapping(source = "PruefungMuendlichFreiwillig", target = "block2MuendlichePruefungFreiwillig")
	@Mapping(source = "PruefungMuendlichReihenfolge", target = "block2MuendlichePruefungReihenfolge")
	@Mapping(source = "PruefungMuendlichNotenpunkte", target = "block2MuendlichePruefungNotenpunkte")
	@Mapping(source = "PruefungPunktsummeGesamt", target = "block2Punkte")
	SchuelerAbiturFach toApi(DTOSchuelerAbiturFach entity);

	/**
	 * Überträgt die Abiturdaten des Requests vollständig auf die Entität. Nicht gesetzte Werte werden geleert.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	@Mapping(target = "ID", ignore = true)
	@Mapping(target = "Schueler_ID", ignore = true)
	@Mapping(source = "idSchuljahresabschnitt", target = "Schuljahresabschnitts_ID")
	@Mapping(source = "fehlstundenSumme", target = "FehlstundenSumme")
	@Mapping(source = "fehlstundenSummeUnentschuldigt", target = "FehlstundenSummeUnentschuldigt")
	@Mapping(source = "facharbeitFach", target = "FacharbeitFach")
	@Mapping(source = "facharbeitNotenpunkte", target = "FacharbeitNotenpunkte")
	@Mapping(source = "projektkursThema", target = "ProjektkursThema")
	@Mapping(source = "fremdspracheSekIManuellGeprueft", target = "FremdspracheSekIManuellGeprueft")
	@Mapping(source = "block1AnzahlKurse", target = "BlockI_AnzahlKurseEingebracht")
	@Mapping(source = "block1DefiziteGesamt", target = "BlockI_AnzahlDefiziteEingebracht")
	@Mapping(source = "block1DefiziteLK", target = "BlockI_AnzahlDefiziteLK")
	@Mapping(source = "block1Defizite0Punkte", target = "BlockI_AnzahlDefizite0Punkte")
	@Mapping(source = "block1PunktSummeNormiert", target = "BlockI_PunktsummeNormiert")
	@Mapping(source = "block1NotenpunkteDurchschnitt", target = "BlockI_NotenpunktdurchschnittEingebrachterKurse")
	@Mapping(source = "block1PunktSummeGK", target = "BlockI_SummeNotenpunkteGK")
	@Mapping(source = "block1PunktSummeLK", target = "BlockI_SummeNotenpunkteLK")
	@Mapping(source = "block1Zulassung", target = "BlockI_HatZulassung")
	@Mapping(source = "besondereLernleistungArt", target = "BesondereLernleistungArt")
	@Mapping(source = "besondereLernleistungNotenpunkte", target = "BesondereLernleistungNotenpunkte")
	@Mapping(source = "besondereLernleistungThema", target = "BesondereLernleistungThema")
	@Mapping(source = "block2PunktSumme", target = "Pruefung_Punktsumme")
	@Mapping(source = "block2DefiziteGesamt", target = "Pruefung_AnzahlDefizite")
	@Mapping(source = "block2DefiziteLK", target = "Pruefung_AnzahlDefiziteLK")
	@Mapping(source = "hatBestanden", target = "Pruefung_hatBestanden")
	@Mapping(source = "note", target = "AbiturNote")
	@Mapping(source = "gesamtPunkte", target = "AbiturGesamtPunktzahl")
	@Mapping(source = "verbesserungAbPunktzahl", target = "VerbesserungAbPunktzahl")
	@Mapping(source = "verbesserungBenoetigtePunkte", target = "VerbesserungBenoetigePunkte")
	void put(SchuelerAbiturPutRequest request, @MappingTarget DTOSchuelerAbitur entity);

	/**
	 * Überträgt die Abiturdaten zu einem Fach vollständig auf die Entität.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	default void put(final SchuelerAbiturFachPutRequest request, final DTOSchuelerAbiturFach entity) {
		putOhneHalbjahre(request, entity);
		setHalbjahre(request.halbjahre, entity);
	}

	/**
	 * Überträgt die Abiturdaten zu einem Fach ohne die Halbjahre auf die Entität.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	@BeanMapping(ignoreByDefault = true)
	@Mapping(source = "abiturFach", target = "AbiturFach")
	@Mapping(source = "kursart", target = "KursartAllgemein")
	@Mapping(source = "idKurs", target = "Kurs_ID")
	@Mapping(source = "idFachlehrer", target = "Fachlehrer_ID")
	@Mapping(source = "facharbeitNotenpunkte", target = "Facharbeit_Notenpunkte")
	@Mapping(source = "facharbeitFuerBerechnung", target = "Facharbeit_MarkiertFuerAbiturBerechnung")
	@Mapping(source = "block1PunktSumme", target = "ZulassungPunktsumme")
	@Mapping(source = "block1NotenpunkteDurchschnitt", target = "ZulassungNotenpunktdurchschnitt")
	@Mapping(source = "block2Notenpunkte", target = "PruefungNotenpunkte")
	@Mapping(source = "block2PunkteZwischenstand", target = "PruefungPunktsummeZwischenstand")
	@Mapping(source = "block2MuendlichePruefungAbweichung", target = "PruefungMuendlichAbweichung")
	@Mapping(source = "block2MuendlichePruefungBestehen", target = "PruefungMuendlichBestehen")
	@Mapping(source = "block2MuendlichePruefungFreiwillig", target = "PruefungMuendlichFreiwillig")
	@Mapping(source = "block2MuendlichePruefungReihenfolge", target = "PruefungMuendlichReihenfolge")
	@Mapping(source = "block2MuendlichePruefungNotenpunkte", target = "PruefungMuendlichNotenpunkte")
	@Mapping(source = "block2Punkte", target = "PruefungPunktsummeGesamt")
	void putOhneHalbjahre(SchuelerAbiturFachPutRequest request, @MappingTarget DTOSchuelerAbiturFach entity);

	/**
	 * Wendet die gesetzten Attribute des Requests auf die Entität an. Ein gesetztes {@code null} leert den Wert.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	default void patch(final SchuelerAbiturPatchRequest request, final DTOSchuelerAbitur entity) {
		patchEinfacheWerte(request, entity);
		request.besondereLernleistungArt.ifPresent(art -> entity.BesondereLernleistungArt = toBesondereLernleistung(art));
	}

	/**
	 * Wendet die gesetzten Attribute an, deren Werte unverändert gespeichert werden.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	@BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	@Mapping(source = "idSchuljahresabschnitt", target = "Schuljahresabschnitts_ID")
	@Mapping(source = "fehlstundenSumme", target = "FehlstundenSumme")
	@Mapping(source = "fehlstundenSummeUnentschuldigt", target = "FehlstundenSummeUnentschuldigt")
	@Mapping(source = "facharbeitFach", target = "FacharbeitFach")
	@Mapping(source = "facharbeitNotenpunkte", target = "FacharbeitNotenpunkte")
	@Mapping(source = "projektkursThema", target = "ProjektkursThema")
	@Mapping(source = "fremdspracheSekIManuellGeprueft", target = "FremdspracheSekIManuellGeprueft")
	@Mapping(source = "block1AnzahlKurse", target = "BlockI_AnzahlKurseEingebracht")
	@Mapping(source = "block1DefiziteGesamt", target = "BlockI_AnzahlDefiziteEingebracht")
	@Mapping(source = "block1DefiziteLK", target = "BlockI_AnzahlDefiziteLK")
	@Mapping(source = "block1Defizite0Punkte", target = "BlockI_AnzahlDefizite0Punkte")
	@Mapping(source = "block1PunktSummeNormiert", target = "BlockI_PunktsummeNormiert")
	@Mapping(source = "block1NotenpunkteDurchschnitt", target = "BlockI_NotenpunktdurchschnittEingebrachterKurse")
	@Mapping(source = "block1PunktSummeGK", target = "BlockI_SummeNotenpunkteGK")
	@Mapping(source = "block1PunktSummeLK", target = "BlockI_SummeNotenpunkteLK")
	@Mapping(source = "block1Zulassung", target = "BlockI_HatZulassung")
	@Mapping(source = "besondereLernleistungNotenpunkte", target = "BesondereLernleistungNotenpunkte")
	@Mapping(source = "besondereLernleistungThema", target = "BesondereLernleistungThema")
	@Mapping(source = "block2PunktSumme", target = "Pruefung_Punktsumme")
	@Mapping(source = "block2DefiziteGesamt", target = "Pruefung_AnzahlDefizite")
	@Mapping(source = "block2DefiziteLK", target = "Pruefung_AnzahlDefiziteLK")
	@Mapping(source = "hatBestanden", target = "Pruefung_hatBestanden")
	@Mapping(source = "note", target = "AbiturNote")
	@Mapping(source = "gesamtPunkte", target = "AbiturGesamtPunktzahl")
	@Mapping(source = "verbesserungAbPunktzahl", target = "VerbesserungAbPunktzahl")
	@Mapping(source = "verbesserungBenoetigtePunkte", target = "VerbesserungBenoetigePunkte")
	void patchEinfacheWerte(SchuelerAbiturPatchRequest request, @MappingTarget DTOSchuelerAbitur entity);

	/**
	 * Wendet die gesetzten Attribute des Requests auf die Entität an. Ein gesetztes {@code null} leert den Wert.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	default void patch(final SchuelerAbiturFachPatchRequest request, final DTOSchuelerAbiturFach entity) {
		patchEinfacheWerte(request, entity);
		request.kursart.ifPresent(kursart -> entity.KursartAllgemein = toKursart(kursart));
		request.facharbeitNotenpunkte.ifPresent(notenpunkte -> entity.Facharbeit_Notenpunkte = toNotenpunkteText(notenpunkte));
		request.halbjahre.ifPresent(halbjahre -> setHalbjahre(halbjahre, entity));
	}

	/**
	 * Wendet die gesetzten Attribute an, deren Werte unverändert gespeichert werden.
	 *
	 * @param request   der geprüfte Request
	 * @param entity    die Entität
	 */
	@BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	@Mapping(source = "abiturFach", target = "AbiturFach")
	@Mapping(source = "idKurs", target = "Kurs_ID")
	@Mapping(source = "idFachlehrer", target = "Fachlehrer_ID")
	@Mapping(source = "facharbeitFuerBerechnung", target = "Facharbeit_MarkiertFuerAbiturBerechnung")
	@Mapping(source = "block1PunktSumme", target = "ZulassungPunktsumme")
	@Mapping(source = "block1NotenpunkteDurchschnitt", target = "ZulassungNotenpunktdurchschnitt")
	@Mapping(source = "block2Notenpunkte", target = "PruefungNotenpunkte")
	@Mapping(source = "block2PunkteZwischenstand", target = "PruefungPunktsummeZwischenstand")
	@Mapping(source = "block2MuendlichePruefungAbweichung", target = "PruefungMuendlichAbweichung")
	@Mapping(source = "block2MuendlichePruefungBestehen", target = "PruefungMuendlichBestehen")
	@Mapping(source = "block2MuendlichePruefungFreiwillig", target = "PruefungMuendlichFreiwillig")
	@Mapping(source = "block2MuendlichePruefungReihenfolge", target = "PruefungMuendlichReihenfolge")
	@Mapping(source = "block2MuendlichePruefungNotenpunkte", target = "PruefungMuendlichNotenpunkte")
	@Mapping(source = "block2Punkte", target = "PruefungPunktsummeGesamt")
	void patchEinfacheWerte(SchuelerAbiturFachPatchRequest request, @MappingTarget DTOSchuelerAbiturFach entity);

	/**
	 * Setzt die Belegung aller Halbjahre. Halbjahre ohne Eintrag gelten als nicht belegt.
	 *
	 * @param halbjahre   die belegten Halbjahre
	 * @param entity      die Entität
	 */
	default void setHalbjahre(final List<SchuelerAbiturFachHalbjahrRequest> halbjahre, final DTOSchuelerAbiturFach entity) {
		final Map<String, SchuelerAbiturFachHalbjahrRequest> map = halbjahre.stream().collect(Collectors.toMap(h -> h.halbjahr, h -> h));
		final var nichtBelegt = new SchuelerAbiturFachHalbjahrRequest();
		final var ef1 = map.getOrDefault(GostHalbjahr.EF1.kuerzel, nichtBelegt);
		entity.EF_HJ1_BelegungArt = AbiturBelegungsart.fromKuerzel(ef1.belegungsart);
		entity.EF_HJ1_Notenpunkte = toZweistellig(ef1.notenpunkte);
		final var ef2 = map.getOrDefault(GostHalbjahr.EF2.kuerzel, nichtBelegt);
		entity.EF_HJ2_BelegungArt = AbiturBelegungsart.fromKuerzel(ef2.belegungsart);
		entity.EF_HJ2_Notenpunkte = toZweistellig(ef2.notenpunkte);
		final var q11 = map.getOrDefault(GostHalbjahr.Q11.kuerzel, nichtBelegt);
		entity.Q1_HJ1_BelegungArt = AbiturBelegungsart.fromKuerzel(q11.belegungsart);
		entity.Q1_HJ1_Notenpunkte = toZweistellig(q11.notenpunkte);
		entity.Q1_HJ1_Wochenstunden = q11.wochenstunden;
		entity.Q1_HJ1_MarkiertFuerAbiturBerechnung = AbiturKursMarkierungConverter.instance.convertToEntityAttribute(q11.markierung);
		final var q12 = map.getOrDefault(GostHalbjahr.Q12.kuerzel, nichtBelegt);
		entity.Q1_HJ2_BelegungArt = AbiturBelegungsart.fromKuerzel(q12.belegungsart);
		entity.Q1_HJ2_Notenpunkte = toZweistellig(q12.notenpunkte);
		entity.Q1_HJ2_Wochenstunden = q12.wochenstunden;
		entity.Q1_HJ2_MarkiertFuerAbiturBerechnung = AbiturKursMarkierungConverter.instance.convertToEntityAttribute(q12.markierung);
		final var q21 = map.getOrDefault(GostHalbjahr.Q21.kuerzel, nichtBelegt);
		entity.Q2_HJ1_BelegungArt = AbiturBelegungsart.fromKuerzel(q21.belegungsart);
		entity.Q2_HJ1_Notenpunkte = toZweistellig(q21.notenpunkte);
		entity.Q2_HJ1_Wochenstunden = q21.wochenstunden;
		entity.Q2_HJ1_MarkiertFuerAbiturBerechnung = AbiturKursMarkierungConverter.instance.convertToEntityAttribute(q21.markierung);
		final var q22 = map.getOrDefault(GostHalbjahr.Q22.kuerzel, nichtBelegt);
		entity.Q2_HJ2_BelegungArt = AbiturBelegungsart.fromKuerzel(q22.belegungsart);
		entity.Q2_HJ2_Notenpunkte = toZweistellig(q22.notenpunkte);
		entity.Q2_HJ2_Wochenstunden = q22.wochenstunden;
		entity.Q2_HJ2_MarkiertFuerAbiturBerechnung = AbiturKursMarkierungConverter.instance.convertToEntityAttribute(q22.markierung);
	}

	/**
	 * Bestimmt die Kursart zu dem Kürzel.
	 *
	 * @param kuerzel   das Kürzel oder null
	 *
	 * @return die Kursart oder null
	 */
	default GostKursart toKursart(final String kuerzel) {
		return GostKursart.fromKuerzel(kuerzel);
	}

	/**
	 * Bestimmt die Art der besonderen Lernleistung zu dem Kürzel.
	 *
	 * @param kuerzel   das Kürzel oder null
	 *
	 * @return die Art der besonderen Lernleistung, bei null keine
	 */
	default GostBesondereLernleistung toBesondereLernleistung(final String kuerzel) {
		return GostBesondereLernleistung.fromKuerzel(kuerzel);
	}

	/**
	 * Wandelt die Notenpunkte der Facharbeit in den gespeicherten Text um.
	 *
	 * @param notenpunkte   die Notenpunkte oder null
	 *
	 * @return der zweistellige Text oder null
	 */
	default String toNotenpunkteText(final Integer notenpunkte) {
		return (notenpunkte == null) ? null : toZweistellig(notenpunkte.toString());
	}

	private static String toZweistellig(final String notenpunkte) {
		return ((notenpunkte != null) && (notenpunkte.length() == 1)) ? ("0" + notenpunkte) : notenpunkte;
	}

	/**
	 * Bestimmt das Kürzel der Kursart.
	 *
	 * @param kursart   die Kursart oder null
	 *
	 * @return das Kürzel oder null
	 */
	default String toKuerzel(final GostKursart kursart) {
		return (kursart == null) ? null : kursart.kuerzel;
	}

	/**
	 * Bestimmt das Kürzel der Art der besonderen Lernleistung.
	 *
	 * @param art   die Art der besonderen Lernleistung oder null
	 *
	 * @return das Kürzel oder null
	 */
	default String toKuerzel(final GostBesondereLernleistung art) {
		return (art == null) ? null : art.kuerzel;
	}

	/**
	 * Liest die als Text gespeicherten Notenpunkte der Facharbeit.
	 *
	 * @param notenpunkte   der Text oder null
	 *
	 * @return die Notenpunkte oder null, wenn der Text keine Notenpunkte enthält
	 */
	default Integer toNotenpunkte(final String notenpunkte) {
		return ((notenpunkte != null) && notenpunkte.matches("\\d{1,2}")) ? Integer.valueOf(notenpunkte) : null;
	}

	/**
	 * Bestimmt die belegten Halbjahre des Faches.
	 *
	 * @param dto   die Abiturdaten zu dem Fach aus der Datenbank
	 *
	 * @return die belegten Halbjahre in zeitlicher Reihenfolge
	 */
	default List<SchuelerAbiturFachHalbjahr> toHalbjahre(final DTOSchuelerAbiturFach dto) {
		final List<SchuelerAbiturFachHalbjahr> result = new ArrayList<>();
		addHalbjahr(result, dto, GostHalbjahr.EF1, dto.EF_HJ1_BelegungArt, dto.EF_HJ1_Notenpunkte, null, null);
		addHalbjahr(result, dto, GostHalbjahr.EF2, dto.EF_HJ2_BelegungArt, dto.EF_HJ2_Notenpunkte, null, null);
		addHalbjahr(result, dto, GostHalbjahr.Q11, dto.Q1_HJ1_BelegungArt, dto.Q1_HJ1_Notenpunkte, dto.Q1_HJ1_Wochenstunden,
				dto.Q1_HJ1_MarkiertFuerAbiturBerechnung);
		addHalbjahr(result, dto, GostHalbjahr.Q12, dto.Q1_HJ2_BelegungArt, dto.Q1_HJ2_Notenpunkte, dto.Q1_HJ2_Wochenstunden,
				dto.Q1_HJ2_MarkiertFuerAbiturBerechnung);
		addHalbjahr(result, dto, GostHalbjahr.Q21, dto.Q2_HJ1_BelegungArt, dto.Q2_HJ1_Notenpunkte, dto.Q2_HJ1_Wochenstunden,
				dto.Q2_HJ1_MarkiertFuerAbiturBerechnung);
		addHalbjahr(result, dto, GostHalbjahr.Q22, dto.Q2_HJ2_BelegungArt, dto.Q2_HJ2_Notenpunkte, dto.Q2_HJ2_Wochenstunden,
				dto.Q2_HJ2_MarkiertFuerAbiturBerechnung);
		return result;
	}

	private static void addHalbjahr(final List<SchuelerAbiturFachHalbjahr> halbjahre, final DTOSchuelerAbiturFach dto, final GostHalbjahr halbjahr,
			final AbiturBelegungsart belegungsart, final String notenpunkte, final Integer wochenstunden, final AbiturKursMarkierung markierung) {
		if (belegungsart == AbiturBelegungsart.NICHT_BELEGT) {
			return;
		}
		final var result = new SchuelerAbiturFachHalbjahr();
		result.halbjahr = halbjahr.kuerzel;
		// Ältere Daten enthalten bei Leistungskursen die Belegungsart L, die nicht als AbiturBelegungsart definiert ist
		final boolean istSchriftlich = (belegungsart == AbiturBelegungsart.SCHRIFTLICH) || (dto.KursartAllgemein == GostKursart.LK);
		result.belegungsart = istSchriftlich ? AbiturBelegungsart.SCHRIFTLICH.kuerzel : AbiturBelegungsart.MUENDLICH.kuerzel;
		result.notenpunkte = notenpunkte;
		result.wochenstunden = wochenstunden;
		result.markierung = halbjahr.istEinfuehrungsphase() ? null : AbiturKursMarkierungConverter.instance.convertToDatabaseColumn(markierung);
		halbjahre.add(result);
	}

}
