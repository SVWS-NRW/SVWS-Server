package de.svws_nrw.db.dto.current.katalog;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.converter.current.BooleanPlusMinusDefaultPlusConverter;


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
import de.svws_nrw.csv.converter.current.BooleanPlusMinusDefaultPlusConverterSerializer;
import de.svws_nrw.csv.converter.current.BooleanPlusMinusDefaultPlusConverterDeserializer;

/**
 * Diese Klasse dient als DTO für die Datenbanktabelle Katalog_Floskeln.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Katalog_Floskeln")
@JsonPropertyOrder({"id", "kuerzel", "text", "idFloskelgruppe", "idFach", "niveau", "sortierung", "istSichtbar"})
public final class DTOFloskeln {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOFloskeln e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOFloskeln e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOFloskeln e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOFloskeln e WHERE e.id IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes id */
	public static final String QUERY_BY_ID = "SELECT e FROM DTOFloskeln e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes id */
	public static final String QUERY_LIST_BY_ID = "SELECT e FROM DTOFloskeln e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes kuerzel */
	public static final String QUERY_BY_KUERZEL = "SELECT e FROM DTOFloskeln e WHERE e.kuerzel = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes kuerzel */
	public static final String QUERY_LIST_BY_KUERZEL = "SELECT e FROM DTOFloskeln e WHERE e.kuerzel IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes text */
	public static final String QUERY_BY_TEXT = "SELECT e FROM DTOFloskeln e WHERE e.text = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes text */
	public static final String QUERY_LIST_BY_TEXT = "SELECT e FROM DTOFloskeln e WHERE e.text IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idFloskelgruppe */
	public static final String QUERY_BY_IDFLOSKELGRUPPE = "SELECT e FROM DTOFloskeln e WHERE e.idFloskelgruppe = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idFloskelgruppe */
	public static final String QUERY_LIST_BY_IDFLOSKELGRUPPE = "SELECT e FROM DTOFloskeln e WHERE e.idFloskelgruppe IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idFach */
	public static final String QUERY_BY_IDFACH = "SELECT e FROM DTOFloskeln e WHERE e.idFach = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idFach */
	public static final String QUERY_LIST_BY_IDFACH = "SELECT e FROM DTOFloskeln e WHERE e.idFach IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes niveau */
	public static final String QUERY_BY_NIVEAU = "SELECT e FROM DTOFloskeln e WHERE e.niveau = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes niveau */
	public static final String QUERY_LIST_BY_NIVEAU = "SELECT e FROM DTOFloskeln e WHERE e.niveau IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes sortierung */
	public static final String QUERY_BY_SORTIERUNG = "SELECT e FROM DTOFloskeln e WHERE e.sortierung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes sortierung */
	public static final String QUERY_LIST_BY_SORTIERUNG = "SELECT e FROM DTOFloskeln e WHERE e.sortierung IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes istSichtbar */
	public static final String QUERY_BY_ISTSICHTBAR = "SELECT e FROM DTOFloskeln e WHERE e.istSichtbar = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes istSichtbar */
	public static final String QUERY_LIST_BY_ISTSICHTBAR = "SELECT e FROM DTOFloskeln e WHERE e.istSichtbar IN ?1";

	/** ID der Floskel (generiert) */
	@Id
	@Column(name = "ID")
	@JsonProperty
	public long id;

	/** Kürzel für die Floskel */
	@Column(name = "Kuerzel")
	@JsonProperty
	public String kuerzel;

	/** Text der Floskel */
	@Column(name = "Text")
	@JsonProperty
	public String text;

	/** Die ID der Floskelgruppe, welcher die Floskel zugeordnet ist */
	@Column(name = "Gruppe_ID")
	@JsonProperty
	public Long idFloskelgruppe;

	/** Die ID des Faches bei Floskeln für fachbezogene Bemerkungen, sonst null */
	@Column(name = "Fach_ID")
	@JsonProperty
	public Long idFach;

	/** Die ID des Niveaus bei Floskeln für fachbezogene Bemerkungen, sonst null */
	@Column(name = "Niveau")
	@JsonProperty
	public Integer niveau;

	/** Sortierung der Floskel */
	@Column(name = "Sortierung")
	@JsonProperty
	public Integer sortierung;

	/** Sichbarkeit der Floskel */
	@Column(name = "Sichtbar")
	@JsonProperty
	@Convert(converter = BooleanPlusMinusDefaultPlusConverter.class)
	@JsonSerialize(using = BooleanPlusMinusDefaultPlusConverterSerializer.class)
	@JsonDeserialize(using = BooleanPlusMinusDefaultPlusConverterDeserializer.class)
	public Boolean istSichtbar;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskeln ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOFloskeln() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskeln ohne eine Initialisierung der Attribute.
	 * @param id   der Wert für das Attribut id
	 * @param kuerzel   der Wert für das Attribut kuerzel
	 * @param text   der Wert für das Attribut text
	 */
	public DTOFloskeln(final long id, final String kuerzel, final String text) {
		this.id = id;
		if (kuerzel == null) {
			throw new NullPointerException("kuerzel must not be null");
		}
		this.kuerzel = kuerzel;
		if (text == null) {
			throw new NullPointerException("text must not be null");
		}
		this.text = text;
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
		DTOFloskeln other = (DTOFloskeln) obj;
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
		return "DTOFloskeln(id=" + this.id + ", kuerzel=" + this.kuerzel + ", text=" + this.text + ", idFloskelgruppe=" + this.idFloskelgruppe + ", idFach=" + this.idFach + ", niveau=" + this.niveau + ", sortierung=" + this.sortierung + ", istSichtbar=" + this.istSichtbar + ")";
	}

}
