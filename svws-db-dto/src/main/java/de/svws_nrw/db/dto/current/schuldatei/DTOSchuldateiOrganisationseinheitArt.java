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
 * Diese Klasse dient als DTO für die Datenbanktabelle Schuldatei_Organisationseinheiten_Arten.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Schuldatei_Organisationseinheiten_Arten")
@JsonPropertyOrder({"art", "bezeichnung"})
public final class DTOSchuldateiOrganisationseinheitArt {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.art = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.art IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.art IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes art */
	public static final String QUERY_BY_ART = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.art = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes art */
	public static final String QUERY_LIST_BY_ART = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.art IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes bezeichnung */
	public static final String QUERY_BY_BEZEICHNUNG = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.bezeichnung = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes bezeichnung */
	public static final String QUERY_LIST_BY_BEZEICHNUNG = "SELECT e FROM DTOSchuldateiOrganisationseinheitArt e WHERE e.bezeichnung IN ?1";

	/** Der Code der Art der Organisationseinheit in der Schuldatei (z.B. 1 für Schule, 2 für Schulträger, 3 für Schulaufsichtsbehörde) */
	@Id
	@Column(name = "art")
	@JsonProperty
	public long art;

	/** Die Bezeichnung der Art der Organisationseinheit */
	@Column(name = "bezeichnung")
	@JsonProperty
	public String bezeichnung;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiOrganisationseinheitArt ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOSchuldateiOrganisationseinheitArt() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiOrganisationseinheitArt ohne eine Initialisierung der Attribute.
	 * @param art   der Wert für das Attribut art
	 * @param bezeichnung   der Wert für das Attribut bezeichnung
	 */
	public DTOSchuldateiOrganisationseinheitArt(final long art, final String bezeichnung) {
		this.art = art;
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
		DTOSchuldateiOrganisationseinheitArt other = (DTOSchuldateiOrganisationseinheitArt) obj;
		return art == other.art;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Long.hashCode(art);
		return result;
	}


	/**
	 * Konvertiert das Objekt in einen String. Dieser kann z.B. für Debug-Ausgaben genutzt werden.
	 *
	 * @return die String-Repräsentation des Objektes
	 */
	@Override
	public String toString() {
		return "DTOSchuldateiOrganisationseinheitArt(art=" + this.art + ", bezeichnung=" + this.bezeichnung + ")";
	}

}
