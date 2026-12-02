package de.svws_nrw.db.dto.current.schild.schueler;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultMinusConverter;
import de.svws_nrw.db.converter.current.DatumConverter;


import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import de.svws_nrw.csv.converter.current.BooleanPlusMinusDefaultMinusConverterSerializer;
import de.svws_nrw.csv.converter.current.BooleanPlusMinusDefaultMinusConverterDeserializer;
import de.svws_nrw.csv.converter.current.DatumConverterSerializer;
import de.svws_nrw.csv.converter.current.DatumConverterDeserializer;

/**
 * Diese Klasse dient als DTO für die Datenbanktabelle SchuelerFoerderempfehlungen.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "SchuelerFoerderempfehlungen")
@JsonPropertyOrder({"guid", "idLernabschnitt", "datumAngelegt", "idKlasse", "idLehrer", "datumAenderungSchild", "datumAenderungSchildWeb", "diagnoseKompetenzenInhaltlichProzessbezogen", "diagnoseKompetenzenMethodisch", "diagnoseLernUndArbeitsverhalten", "massnahmeKompetenzenInhaltlichProzessbezogen", "massnahmeKompetenzenMethodische", "massnahmeLernArbeitsverhalten", "verantwortlichkeitEltern", "verantwortlichkeitSchueler", "datumUmsetzungVon", "datumUmsetzungBis", "datumUeberpruefung", "datumNaechstesBeratungsgespraech", "eingabeFertig", "faecher", "abgeschlossen"})
public final class DTOSchuelerFoerderempfehlung {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOSchuelerFoerderempfehlung e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.guid = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.guid IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.guid IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes guid */
	public static final String QUERY_BY_GUID = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.guid = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes guid */
	public static final String QUERY_LIST_BY_GUID = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.guid IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idLernabschnitt */
	public static final String QUERY_BY_IDLERNABSCHNITT = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idLernabschnitt = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idLernabschnitt */
	public static final String QUERY_LIST_BY_IDLERNABSCHNITT = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idLernabschnitt IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumAngelegt */
	public static final String QUERY_BY_DATUMANGELEGT = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAngelegt = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumAngelegt */
	public static final String QUERY_LIST_BY_DATUMANGELEGT = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAngelegt IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idKlasse */
	public static final String QUERY_BY_IDKLASSE = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idKlasse = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idKlasse */
	public static final String QUERY_LIST_BY_IDKLASSE = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idKlasse IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idLehrer */
	public static final String QUERY_BY_IDLEHRER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idLehrer = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idLehrer */
	public static final String QUERY_LIST_BY_IDLEHRER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.idLehrer IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumAenderungSchild */
	public static final String QUERY_BY_DATUMAENDERUNGSCHILD = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAenderungSchild = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumAenderungSchild */
	public static final String QUERY_LIST_BY_DATUMAENDERUNGSCHILD = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAenderungSchild IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumAenderungSchildWeb */
	public static final String QUERY_BY_DATUMAENDERUNGSCHILDWEB = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAenderungSchildWeb = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumAenderungSchildWeb */
	public static final String QUERY_LIST_BY_DATUMAENDERUNGSCHILDWEB = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumAenderungSchildWeb IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes diagnoseKompetenzenInhaltlichProzessbezogen */
	public static final String QUERY_BY_DIAGNOSEKOMPETENZENINHALTLICHPROZESSBEZOGEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseKompetenzenInhaltlichProzessbezogen = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes diagnoseKompetenzenInhaltlichProzessbezogen */
	public static final String QUERY_LIST_BY_DIAGNOSEKOMPETENZENINHALTLICHPROZESSBEZOGEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseKompetenzenInhaltlichProzessbezogen IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes diagnoseKompetenzenMethodisch */
	public static final String QUERY_BY_DIAGNOSEKOMPETENZENMETHODISCH = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseKompetenzenMethodisch = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes diagnoseKompetenzenMethodisch */
	public static final String QUERY_LIST_BY_DIAGNOSEKOMPETENZENMETHODISCH = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseKompetenzenMethodisch IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes diagnoseLernUndArbeitsverhalten */
	public static final String QUERY_BY_DIAGNOSELERNUNDARBEITSVERHALTEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseLernUndArbeitsverhalten = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes diagnoseLernUndArbeitsverhalten */
	public static final String QUERY_LIST_BY_DIAGNOSELERNUNDARBEITSVERHALTEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.diagnoseLernUndArbeitsverhalten IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes massnahmeKompetenzenInhaltlichProzessbezogen */
	public static final String QUERY_BY_MASSNAHMEKOMPETENZENINHALTLICHPROZESSBEZOGEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeKompetenzenInhaltlichProzessbezogen = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes massnahmeKompetenzenInhaltlichProzessbezogen */
	public static final String QUERY_LIST_BY_MASSNAHMEKOMPETENZENINHALTLICHPROZESSBEZOGEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeKompetenzenInhaltlichProzessbezogen IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes massnahmeKompetenzenMethodische */
	public static final String QUERY_BY_MASSNAHMEKOMPETENZENMETHODISCHE = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeKompetenzenMethodische = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes massnahmeKompetenzenMethodische */
	public static final String QUERY_LIST_BY_MASSNAHMEKOMPETENZENMETHODISCHE = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeKompetenzenMethodische IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes massnahmeLernArbeitsverhalten */
	public static final String QUERY_BY_MASSNAHMELERNARBEITSVERHALTEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeLernArbeitsverhalten = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes massnahmeLernArbeitsverhalten */
	public static final String QUERY_LIST_BY_MASSNAHMELERNARBEITSVERHALTEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.massnahmeLernArbeitsverhalten IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes verantwortlichkeitEltern */
	public static final String QUERY_BY_VERANTWORTLICHKEITELTERN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.verantwortlichkeitEltern = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes verantwortlichkeitEltern */
	public static final String QUERY_LIST_BY_VERANTWORTLICHKEITELTERN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.verantwortlichkeitEltern IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes verantwortlichkeitSchueler */
	public static final String QUERY_BY_VERANTWORTLICHKEITSCHUELER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.verantwortlichkeitSchueler = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes verantwortlichkeitSchueler */
	public static final String QUERY_LIST_BY_VERANTWORTLICHKEITSCHUELER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.verantwortlichkeitSchueler IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumUmsetzungVon */
	public static final String QUERY_BY_DATUMUMSETZUNGVON = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUmsetzungVon = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumUmsetzungVon */
	public static final String QUERY_LIST_BY_DATUMUMSETZUNGVON = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUmsetzungVon IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumUmsetzungBis */
	public static final String QUERY_BY_DATUMUMSETZUNGBIS = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUmsetzungBis = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumUmsetzungBis */
	public static final String QUERY_LIST_BY_DATUMUMSETZUNGBIS = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUmsetzungBis IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumUeberpruefung */
	public static final String QUERY_BY_DATUMUEBERPRUEFUNG = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUeberpruefung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumUeberpruefung */
	public static final String QUERY_LIST_BY_DATUMUEBERPRUEFUNG = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumUeberpruefung IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes datumNaechstesBeratungsgespraech */
	public static final String QUERY_BY_DATUMNAECHSTESBERATUNGSGESPRAECH = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumNaechstesBeratungsgespraech = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes datumNaechstesBeratungsgespraech */
	public static final String QUERY_LIST_BY_DATUMNAECHSTESBERATUNGSGESPRAECH = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.datumNaechstesBeratungsgespraech IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes eingabeFertig */
	public static final String QUERY_BY_EINGABEFERTIG = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.eingabeFertig = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes eingabeFertig */
	public static final String QUERY_LIST_BY_EINGABEFERTIG = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.eingabeFertig IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes faecher */
	public static final String QUERY_BY_FAECHER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.faecher = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes faecher */
	public static final String QUERY_LIST_BY_FAECHER = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.faecher IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes abgeschlossen */
	public static final String QUERY_BY_ABGESCHLOSSEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.abgeschlossen = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes abgeschlossen */
	public static final String QUERY_LIST_BY_ABGESCHLOSSEN = "SELECT e FROM DTOSchuelerFoerderempfehlung e WHERE e.abgeschlossen IN ?1";

	/** GU_ID der Förderempfehlung (wird genutzt für Import Export) */
	@Id
	@Column(name = "GU_ID")
	@JsonProperty
	public String guid;

	/** ID der zugehörigen Schülerlernabschnittsdaten */
	@Column(name = "Abschnitt_ID")
	@JsonProperty
	public Long idLernabschnitt;

	/** Anlegedatum der Förderempfehlung */
	@Column(name = "DatumAngelegt")
	@JsonProperty
	@Convert(converter = DatumConverter.class)
	@JsonSerialize(using = DatumConverterSerializer.class)
	@JsonDeserialize(using = DatumConverterDeserializer.class)
	public String datumAngelegt;

	/** Klassen-ID der Förderempfehlung */
	@Column(name = "Klassen_ID")
	@JsonProperty
	public Long idKlasse;

	/** LehrerID der Förderempfehlung */
	@Column(name = "Lehrer_ID")
	@JsonProperty
	public Long idLehrer;

	/** Änderungsdatum in Schild-NRW der Förderempfehlung */
	@Column(name = "DatumAenderungSchild")
	@JsonProperty
	public String datumAenderungSchild;

	/** Änderungsdatum in SchildWeb der Förderempfehlung */
	@Column(name = "DatumAenderungSchildWeb")
	@JsonProperty
	public String datumAenderungSchildWeb;

	/** Inhalt Prozessbezogene Kompetenzen der Förderempfehlung */
	@Column(name = "Inhaltl_Prozessbez_Komp")
	@JsonProperty
	public String diagnoseKompetenzenInhaltlichProzessbezogen;

	/** Inhalte methodische Kompetenzen der Förderempfehlung */
	@Column(name = "Methodische_Komp")
	@JsonProperty
	public String diagnoseKompetenzenMethodisch;

	/** Inhalt Lern und Arbeitsverhalten der Förderempfehlung */
	@Column(name = "Lern_Arbeitsverhalten")
	@JsonProperty
	public String diagnoseLernUndArbeitsverhalten;

	/** Inhalt Maßnahmen Prozessbezogenen Kompetenzen der Förderempfehlung */
	@Column(name = "Massn_Inhaltl_Prozessbez_Komp")
	@JsonProperty
	public String massnahmeKompetenzenInhaltlichProzessbezogen;

	/** Inhalt Maßnahmen methodische Kompetenzen der Förderempfehlung */
	@Column(name = "Massn_Methodische_Komp")
	@JsonProperty
	public String massnahmeKompetenzenMethodische;

	/** Inhalt Maßnahmen Lern und Arbeitsverhalten der Förderempfehlung */
	@Column(name = "Massn_Lern_Arbeitsverhalten")
	@JsonProperty
	public String massnahmeLernArbeitsverhalten;

	/** Inhalt Verantwortlichkeit der Eltern der Förderempfehlung */
	@Column(name = "Verantwortlichkeit_Eltern")
	@JsonProperty
	public String verantwortlichkeitEltern;

	/** Inhalt Verantwortlichkeit des Schülers der Förderempfehlung */
	@Column(name = "Verantwortlichkeit_Schueler")
	@JsonProperty
	public String verantwortlichkeitSchueler;

	/** Zeitrahmen Datum von der Förderempfehlung */
	@Column(name = "Zeitrahmen_von_Datum")
	@JsonProperty
	@Convert(converter = DatumConverter.class)
	@JsonSerialize(using = DatumConverterSerializer.class)
	@JsonDeserialize(using = DatumConverterDeserializer.class)
	public String datumUmsetzungVon;

	/** Zeitrahmen Datum bis der Förderempfehlung */
	@Column(name = "Zeitrahmen_bis_Datum")
	@JsonProperty
	@Convert(converter = DatumConverter.class)
	@JsonSerialize(using = DatumConverterSerializer.class)
	@JsonDeserialize(using = DatumConverterDeserializer.class)
	public String datumUmsetzungBis;

	/** Datum der Überprüfung der Förderempfehlung */
	@Column(name = "Ueberpruefung_Datum")
	@JsonProperty
	@Convert(converter = DatumConverter.class)
	@JsonSerialize(using = DatumConverterSerializer.class)
	@JsonDeserialize(using = DatumConverterDeserializer.class)
	public String datumUeberpruefung;

	/** Datum nächstes Beratungsgespräch der Förderempfehlung */
	@Column(name = "Naechstes_Beratungsgespraech")
	@JsonProperty
	@Convert(converter = DatumConverter.class)
	@JsonSerialize(using = DatumConverterSerializer.class)
	@JsonDeserialize(using = DatumConverterDeserializer.class)
	public String datumNaechstesBeratungsgespraech;

	/** Eingabe abgeschlossen Ja Nein  der Förderempfehlung */
	@Column(name = "EingabeFertig")
	@JsonProperty
	@Convert(converter = BooleanPlusMinusDefaultMinusConverter.class)
	@JsonSerialize(using = BooleanPlusMinusDefaultMinusConverterSerializer.class)
	@JsonDeserialize(using = BooleanPlusMinusDefaultMinusConverterDeserializer.class)
	public Boolean eingabeFertig;

	/** Fächer der Förderempfehlung im Kürzel komma getrennt */
	@Column(name = "Faecher")
	@JsonProperty
	public String faecher;

	/** Datum Abgeschlossen der Förderempfehlung */
	@Column(name = "Abgeschlossen")
	@JsonProperty
	@Convert(converter = BooleanPlusMinusDefaultMinusConverter.class)
	@JsonSerialize(using = BooleanPlusMinusDefaultMinusConverterSerializer.class)
	@JsonDeserialize(using = BooleanPlusMinusDefaultMinusConverterDeserializer.class)
	public Boolean abgeschlossen;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuelerFoerderempfehlung ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOSchuelerFoerderempfehlung() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuelerFoerderempfehlung ohne eine Initialisierung der Attribute.
	 * @param guid   der Wert für das Attribut guid
	 * @param datumAngelegt   der Wert für das Attribut datumAngelegt
	 */
	public DTOSchuelerFoerderempfehlung(final String guid, final String datumAngelegt) {
		if (guid == null) {
			throw new NullPointerException("guid must not be null");
		}
		this.guid = guid;
		if (datumAngelegt == null) {
			throw new NullPointerException("datumAngelegt must not be null");
		}
		this.datumAngelegt = datumAngelegt;
	}


	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		DTOSchuelerFoerderempfehlung other = (DTOSchuelerFoerderempfehlung) obj;
		if (guid == null) {
			if (other.guid != null) {
				return false;
			}
		} else if (!guid.equals(other.guid)) {
			return false;
		}
		return true;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((guid == null) ? 0 : guid.hashCode());
		return result;
	}


	/**
	 * Konvertiert das Objekt in einen String. Dieser kann z.B. für Debug-Ausgaben genutzt werden.
	 *
	 * @return die String-Repräsentation des Objektes
	 */
	@Override
	public String toString() {
		return "DTOSchuelerFoerderempfehlung(guid=" + this.guid + ", idLernabschnitt=" + this.idLernabschnitt + ", datumAngelegt=" + this.datumAngelegt + ", idKlasse=" + this.idKlasse + ", idLehrer=" + this.idLehrer + ", datumAenderungSchild=" + this.datumAenderungSchild + ", datumAenderungSchildWeb=" + this.datumAenderungSchildWeb + ", diagnoseKompetenzenInhaltlichProzessbezogen=" + this.diagnoseKompetenzenInhaltlichProzessbezogen + ", diagnoseKompetenzenMethodisch=" + this.diagnoseKompetenzenMethodisch + ", diagnoseLernUndArbeitsverhalten=" + this.diagnoseLernUndArbeitsverhalten + ", massnahmeKompetenzenInhaltlichProzessbezogen=" + this.massnahmeKompetenzenInhaltlichProzessbezogen + ", massnahmeKompetenzenMethodische=" + this.massnahmeKompetenzenMethodische + ", massnahmeLernArbeitsverhalten=" + this.massnahmeLernArbeitsverhalten + ", verantwortlichkeitEltern=" + this.verantwortlichkeitEltern + ", verantwortlichkeitSchueler=" + this.verantwortlichkeitSchueler + ", datumUmsetzungVon=" + this.datumUmsetzungVon + ", datumUmsetzungBis=" + this.datumUmsetzungBis + ", datumUeberpruefung=" + this.datumUeberpruefung + ", datumNaechstesBeratungsgespraech=" + this.datumNaechstesBeratungsgespraech + ", eingabeFertig=" + this.eingabeFertig + ", faecher=" + this.faecher + ", abgeschlossen=" + this.abgeschlossen + ")";
	}

}
