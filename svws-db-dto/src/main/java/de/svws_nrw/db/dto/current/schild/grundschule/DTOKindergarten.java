package de.svws_nrw.db.dto.current.schild.grundschule;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultMinusConverter;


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

/**
 * Diese Klasse dient als DTO für die Datenbanktabelle K_Kindergarten.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "K_Kindergarten")
@JsonPropertyOrder({"id", "bezeichnung", "plz", "ort", "strassenname", "hausNr", "hausNrZusatz", "tel", "email", "bemerkung", "istSichtbar", "sortierung"})
public final class DTOKindergarten {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOKindergarten e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOKindergarten e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOKindergarten e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOKindergarten e WHERE e.id IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes id */
	public static final String QUERY_BY_ID = "SELECT e FROM DTOKindergarten e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes id */
	public static final String QUERY_LIST_BY_ID = "SELECT e FROM DTOKindergarten e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes bezeichnung */
	public static final String QUERY_BY_BEZEICHNUNG = "SELECT e FROM DTOKindergarten e WHERE e.bezeichnung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes bezeichnung */
	public static final String QUERY_LIST_BY_BEZEICHNUNG = "SELECT e FROM DTOKindergarten e WHERE e.bezeichnung IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes plz */
	public static final String QUERY_BY_PLZ = "SELECT e FROM DTOKindergarten e WHERE e.plz = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes plz */
	public static final String QUERY_LIST_BY_PLZ = "SELECT e FROM DTOKindergarten e WHERE e.plz IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes ort */
	public static final String QUERY_BY_ORT = "SELECT e FROM DTOKindergarten e WHERE e.ort = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes ort */
	public static final String QUERY_LIST_BY_ORT = "SELECT e FROM DTOKindergarten e WHERE e.ort IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes strassenname */
	public static final String QUERY_BY_STRASSENNAME = "SELECT e FROM DTOKindergarten e WHERE e.strassenname = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes strassenname */
	public static final String QUERY_LIST_BY_STRASSENNAME = "SELECT e FROM DTOKindergarten e WHERE e.strassenname IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes hausNr */
	public static final String QUERY_BY_HAUSNR = "SELECT e FROM DTOKindergarten e WHERE e.hausNr = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes hausNr */
	public static final String QUERY_LIST_BY_HAUSNR = "SELECT e FROM DTOKindergarten e WHERE e.hausNr IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes hausNrZusatz */
	public static final String QUERY_BY_HAUSNRZUSATZ = "SELECT e FROM DTOKindergarten e WHERE e.hausNrZusatz = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes hausNrZusatz */
	public static final String QUERY_LIST_BY_HAUSNRZUSATZ = "SELECT e FROM DTOKindergarten e WHERE e.hausNrZusatz IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes tel */
	public static final String QUERY_BY_TEL = "SELECT e FROM DTOKindergarten e WHERE e.tel = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes tel */
	public static final String QUERY_LIST_BY_TEL = "SELECT e FROM DTOKindergarten e WHERE e.tel IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes email */
	public static final String QUERY_BY_EMAIL = "SELECT e FROM DTOKindergarten e WHERE e.email = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes email */
	public static final String QUERY_LIST_BY_EMAIL = "SELECT e FROM DTOKindergarten e WHERE e.email IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes bemerkung */
	public static final String QUERY_BY_BEMERKUNG = "SELECT e FROM DTOKindergarten e WHERE e.bemerkung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes bemerkung */
	public static final String QUERY_LIST_BY_BEMERKUNG = "SELECT e FROM DTOKindergarten e WHERE e.bemerkung IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes istSichtbar */
	public static final String QUERY_BY_ISTSICHTBAR = "SELECT e FROM DTOKindergarten e WHERE e.istSichtbar = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes istSichtbar */
	public static final String QUERY_LIST_BY_ISTSICHTBAR = "SELECT e FROM DTOKindergarten e WHERE e.istSichtbar IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes sortierung */
	public static final String QUERY_BY_SORTIERUNG = "SELECT e FROM DTOKindergarten e WHERE e.sortierung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes sortierung */
	public static final String QUERY_LIST_BY_SORTIERUNG = "SELECT e FROM DTOKindergarten e WHERE e.sortierung IN ?1";

	/** ID des Kindergartens */
	@Id
	@Column(name = "ID")
	@JsonProperty
	public long id;

	/** Bezeichnung des Kindergartens */
	@Column(name = "Bezeichnung")
	@JsonProperty
	public String bezeichnung;

	/** PLZ  des Kindergartens */
	@Column(name = "PLZ")
	@JsonProperty
	public String plz;

	/** Ort des Kindergartens */
	@Column(name = "Ort")
	@JsonProperty
	public String ort;

	/** Strassenname des Kindergartens */
	@Column(name = "Strassenname")
	@JsonProperty
	public String strassenname;

	/** Hausnummer des Kindergarten */
	@Column(name = "HausNr")
	@JsonProperty
	public String hausNr;

	/** Hausnumemrzusatz des Kindergartens */
	@Column(name = "HausNrZusatz")
	@JsonProperty
	public String hausNrZusatz;

	/** Telefonnummer des Kindergartens */
	@Column(name = "Tel")
	@JsonProperty
	public String tel;

	/** E-Mail-Adresse des Kindergartens */
	@Column(name = "Email")
	@JsonProperty
	public String email;

	/** Bemerkung zum Kindergarten */
	@Column(name = "Bemerkung")
	@JsonProperty
	public String bemerkung;

	/** Sichbarkeit des Kindergartens */
	@Column(name = "Sichtbar")
	@JsonProperty
	@Convert(converter = BooleanPlusMinusDefaultMinusConverter.class)
	@JsonSerialize(using = BooleanPlusMinusDefaultMinusConverterSerializer.class)
	@JsonDeserialize(using = BooleanPlusMinusDefaultMinusConverterDeserializer.class)
	public Boolean istSichtbar;

	/** Sortierung des Kindergartens */
	@Column(name = "Sortierung")
	@JsonProperty
	public Integer sortierung;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOKindergarten ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOKindergarten() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOKindergarten ohne eine Initialisierung der Attribute.
	 * @param id   der Wert für das Attribut id
	 */
	public DTOKindergarten(final long id) {
		this.id = id;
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
		DTOKindergarten other = (DTOKindergarten) obj;
		return id == other.id;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Long.hashCode(id);
		return result;
	}


	/**
	 * Konvertiert das Objekt in einen String. Dieser kann z.B. für Debug-Ausgaben genutzt werden.
	 *
	 * @return die String-Repräsentation des Objektes
	 */
	@Override
	public String toString() {
		return "DTOKindergarten(id=" + this.id + ", bezeichnung=" + this.bezeichnung + ", plz=" + this.plz + ", ort=" + this.ort + ", strassenname=" + this.strassenname + ", hausNr=" + this.hausNr + ", hausNrZusatz=" + this.hausNrZusatz + ", tel=" + this.tel + ", email=" + this.email + ", bemerkung=" + this.bemerkung + ", istSichtbar=" + this.istSichtbar + ", sortierung=" + this.sortierung + ")";
	}

}
