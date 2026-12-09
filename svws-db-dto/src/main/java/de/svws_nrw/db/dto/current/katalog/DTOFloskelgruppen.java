package de.svws_nrw.db.dto.current.katalog;

import de.svws_nrw.db.DBEntityManager;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
/**
 * Diese Klasse dient als DTO für die Datenbanktabelle Katalog_Floskeln_Gruppen.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Katalog_Floskeln_Gruppen")
@JsonPropertyOrder({"id", "kuerzel", "idFloskelgruppenart", "bezeichnung", "farbe"})
public final class DTOFloskelgruppen {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOFloskelgruppen e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOFloskelgruppen e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOFloskelgruppen e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOFloskelgruppen e WHERE e.id IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes id */
	public static final String QUERY_BY_ID = "SELECT e FROM DTOFloskelgruppen e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes id */
	public static final String QUERY_LIST_BY_ID = "SELECT e FROM DTOFloskelgruppen e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes kuerzel */
	public static final String QUERY_BY_KUERZEL = "SELECT e FROM DTOFloskelgruppen e WHERE e.kuerzel = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes kuerzel */
	public static final String QUERY_LIST_BY_KUERZEL = "SELECT e FROM DTOFloskelgruppen e WHERE e.kuerzel IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idFloskelgruppenart */
	public static final String QUERY_BY_IDFLOSKELGRUPPENART = "SELECT e FROM DTOFloskelgruppen e WHERE e.idFloskelgruppenart = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idFloskelgruppenart */
	public static final String QUERY_LIST_BY_IDFLOSKELGRUPPENART = "SELECT e FROM DTOFloskelgruppen e WHERE e.idFloskelgruppenart IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes bezeichnung */
	public static final String QUERY_BY_BEZEICHNUNG = "SELECT e FROM DTOFloskelgruppen e WHERE e.bezeichnung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes bezeichnung */
	public static final String QUERY_LIST_BY_BEZEICHNUNG = "SELECT e FROM DTOFloskelgruppen e WHERE e.bezeichnung IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes farbe */
	public static final String QUERY_BY_FARBE = "SELECT e FROM DTOFloskelgruppen e WHERE e.farbe = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes farbe */
	public static final String QUERY_LIST_BY_FARBE = "SELECT e FROM DTOFloskelgruppen e WHERE e.farbe IN ?1";

	/** ID der Floskelgruppe (generiert) */
	@Id
	@Column(name = "ID")
	@JsonProperty
	public long id;

	/** Das Kürzel der Floskelgruppe */
	@Column(name = "Kuerzel")
	@JsonProperty
	public String kuerzel;

	/** Die übergeordnete Hauptgruppe, welche spezifiziert zu welchem Bemerkungskatalog die Floskeln der Floskelgruppe gehören. (siehe Core-Type) */
	@Column(name = "Hauptgruppe_ID")
	@JsonProperty
	public Long idFloskelgruppenart;

	/** Die Bezeichnung der Floskelgruppe */
	@Column(name = "Bezeichnung")
	@JsonProperty
	public String bezeichnung;

	/** Die Farbe für die Floskelgruppe */
	@Column(name = "Farbe")
	@JsonProperty
	public Integer farbe;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskelgruppen ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOFloskelgruppen() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskelgruppen ohne eine Initialisierung der Attribute.
	 * @param id   der Wert für das Attribut id
	 * @param kuerzel   der Wert für das Attribut kuerzel
	 * @param bezeichnung   der Wert für das Attribut bezeichnung
	 */
	public DTOFloskelgruppen(final long id, final String kuerzel, final String bezeichnung) {
		this.id = id;
		if (kuerzel == null) {
			throw new NullPointerException("kuerzel must not be null");
		}
		this.kuerzel = kuerzel;
		if (bezeichnung == null) {
			throw new NullPointerException("bezeichnung must not be null");
		}
		this.bezeichnung = bezeichnung;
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
		DTOFloskelgruppen other = (DTOFloskelgruppen) obj;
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
		return "DTOFloskelgruppen(id=" + this.id + ", kuerzel=" + this.kuerzel + ", idFloskelgruppenart=" + this.idFloskelgruppenart + ", bezeichnung=" + this.bezeichnung + ", farbe=" + this.farbe + ")";
	}

}
