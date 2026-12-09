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
 * Diese Klasse dient als DTO für die Datenbanktabelle Katalog_Floskeln_Jahrgaenge.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Katalog_Floskeln_Jahrgaenge")
@JsonPropertyOrder({"id", "idFloskel", "idJahrgang"})
public final class DTOFloskelnJahrgaenge {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOFloskelnJahrgaenge e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.id IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes id */
	public static final String QUERY_BY_ID = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.id = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes id */
	public static final String QUERY_LIST_BY_ID = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.id IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idFloskel */
	public static final String QUERY_BY_IDFLOSKEL = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.idFloskel = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idFloskel */
	public static final String QUERY_LIST_BY_IDFLOSKEL = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.idFloskel IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes idJahrgang */
	public static final String QUERY_BY_IDJAHRGANG = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.idJahrgang = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes idJahrgang */
	public static final String QUERY_LIST_BY_IDJAHRGANG = "SELECT e FROM DTOFloskelnJahrgaenge e WHERE e.idJahrgang IN ?1";

	/** ID der Floskel-Jahrgangszuordnung (generiert) */
	@Id
	@Column(name = "ID")
	@JsonProperty
	public long id;

	/** Die ID der Floskel */
	@Column(name = "Floskel_ID")
	@JsonProperty
	public long idFloskel;

	/** Die ID des Jahrgangs */
	@Column(name = "Jahrgang_ID")
	@JsonProperty
	public long idJahrgang;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskelnJahrgaenge ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOFloskelnJahrgaenge() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOFloskelnJahrgaenge ohne eine Initialisierung der Attribute.
	 * @param id   der Wert für das Attribut id
	 * @param idFloskel   der Wert für das Attribut idFloskel
	 * @param idJahrgang   der Wert für das Attribut idJahrgang
	 */
	public DTOFloskelnJahrgaenge(final long id, final long idFloskel, final long idJahrgang) {
		this.id = id;
		this.idFloskel = idFloskel;
		this.idJahrgang = idJahrgang;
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
		DTOFloskelnJahrgaenge other = (DTOFloskelnJahrgaenge) obj;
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
		return "DTOFloskelnJahrgaenge(id=" + this.id + ", idFloskel=" + this.idFloskel + ", idJahrgang=" + this.idJahrgang + ")";
	}

}
