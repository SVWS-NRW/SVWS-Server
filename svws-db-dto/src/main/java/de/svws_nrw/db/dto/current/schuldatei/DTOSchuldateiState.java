package de.svws_nrw.db.dto.current.schuldatei;

import de.svws_nrw.db.DBEntityManager;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
/**
 * Diese Klasse dient als DTO für die Datenbanktabelle Schuldatei_State.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Schuldatei_State")
@JsonPropertyOrder({"ID", "timestamp", "hashSchuldatei", "hashSchuldateiKataloge", "schuldateiKataloge"})
public final class DTOSchuldateiState {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOSchuldateiState e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOSchuldateiState e WHERE e.ID = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOSchuldateiState e WHERE e.ID IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOSchuldateiState e WHERE e.ID IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes ID */
	public static final String QUERY_BY_ID = "SELECT e FROM DTOSchuldateiState e WHERE e.ID = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes ID */
	public static final String QUERY_LIST_BY_ID = "SELECT e FROM DTOSchuldateiState e WHERE e.ID IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes timestamp */
	public static final String QUERY_BY_TIMESTAMP = "SELECT e FROM DTOSchuldateiState e WHERE e.timestamp = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes timestamp */
	public static final String QUERY_LIST_BY_TIMESTAMP = "SELECT e FROM DTOSchuldateiState e WHERE e.timestamp IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes hashSchuldatei */
	public static final String QUERY_BY_HASHSCHULDATEI = "SELECT e FROM DTOSchuldateiState e WHERE e.hashSchuldatei = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes hashSchuldatei */
	public static final String QUERY_LIST_BY_HASHSCHULDATEI = "SELECT e FROM DTOSchuldateiState e WHERE e.hashSchuldatei IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes hashSchuldateiKataloge */
	public static final String QUERY_BY_HASHSCHULDATEIKATALOGE = "SELECT e FROM DTOSchuldateiState e WHERE e.hashSchuldateiKataloge = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes hashSchuldateiKataloge */
	public static final String QUERY_LIST_BY_HASHSCHULDATEIKATALOGE = "SELECT e FROM DTOSchuldateiState e WHERE e.hashSchuldateiKataloge IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes schuldateiKataloge */
	public static final String QUERY_BY_SCHULDATEIKATALOGE = "SELECT e FROM DTOSchuldateiState e WHERE e.schuldateiKataloge = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes schuldateiKataloge */
	public static final String QUERY_LIST_BY_SCHULDATEIKATALOGE = "SELECT e FROM DTOSchuldateiState e WHERE e.schuldateiKataloge IN ?1";

	/** Die ID des Datensatzes. Es gibt höchstens einen Datensatz je Schema, die ID ist immer 1. */
	@Id
	@Column(name = "ID")
	@JsonProperty
	public long ID;

	/** Der Zeitstempel (UTC) des Abrufs der Dateien beim Webservice. */
	@Column(name = "timestamp")
	@JsonProperty
	public String timestamp;

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des vom Webservice abgerufenen JSON-Textes der Schuldatei (die Organisationseinheiten stehen in der Tabelle Schuldatei_Organisationseinheiten) */
	@Column(name = "hashSchuldatei")
	@JsonProperty
	public String hashSchuldatei;

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei */
	@Column(name = "hashSchuldateiKataloge")
	@JsonProperty
	public String hashSchuldateiKataloge;

	/** Der abgerufene JSON-Text der Kataloge der Schuldatei (Export katalog des Webservices) */
	@Column(name = "schuldateiKataloge")
	@JsonProperty
	public String schuldateiKataloge;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiState ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOSchuldateiState() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiState ohne eine Initialisierung der Attribute.
	 * @param ID   der Wert für das Attribut ID
	 * @param timestamp   der Wert für das Attribut timestamp
	 * @param hashSchuldatei   der Wert für das Attribut hashSchuldatei
	 * @param hashSchuldateiKataloge   der Wert für das Attribut hashSchuldateiKataloge
	 * @param schuldateiKataloge   der Wert für das Attribut schuldateiKataloge
	 */
	public DTOSchuldateiState(final long ID, final String timestamp, final String hashSchuldatei, final String hashSchuldateiKataloge, final String schuldateiKataloge) {
		this.ID = ID;
		if (timestamp == null) {
			throw new NullPointerException("timestamp must not be null");
		}
		this.timestamp = timestamp;
		if (hashSchuldatei == null) {
			throw new NullPointerException("hashSchuldatei must not be null");
		}
		this.hashSchuldatei = hashSchuldatei;
		if (hashSchuldateiKataloge == null) {
			throw new NullPointerException("hashSchuldateiKataloge must not be null");
		}
		this.hashSchuldateiKataloge = hashSchuldateiKataloge;
		if (schuldateiKataloge == null) {
			throw new NullPointerException("schuldateiKataloge must not be null");
		}
		this.schuldateiKataloge = schuldateiKataloge;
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
		DTOSchuldateiState other = (DTOSchuldateiState) obj;
		return ID == other.ID;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Long.hashCode(ID);
		return result;
	}


	/**
	 * Konvertiert das Objekt in einen String. Dieser kann z.B. für Debug-Ausgaben genutzt werden.
	 *
	 * @return die String-Repräsentation des Objektes
	 */
	@Override
	public String toString() {
		return "DTOSchuldateiState(ID=" + this.ID + ", timestamp=" + this.timestamp + ", hashSchuldatei=" + this.hashSchuldatei + ", hashSchuldateiKataloge=" + this.hashSchuldateiKataloge + ", schuldateiKataloge=" + this.schuldateiKataloge + ")";
	}

}
