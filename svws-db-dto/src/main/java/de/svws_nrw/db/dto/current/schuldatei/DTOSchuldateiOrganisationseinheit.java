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
 * Diese Klasse dient als DTO für die Datenbanktabelle Schuldatei_Organisationseinheiten.
 * Sie wurde automatisch per Skript generiert und sollte nicht verändert werden,
 * da sie aufgrund von Änderungen am DB-Schema ggf. neu generiert und überschrieben wird.
 */
@Entity
@Cacheable(DBEntityManager.use_db_caching)
@Table(name = "Schuldatei_Organisationseinheiten")
@JsonPropertyOrder({"schulnummer", "art", "schulnummerSchulaufsicht", "schulnummerObereSchulaufsicht", "schulnummerTraeger", "json"})
public final class DTOSchuldateiOrganisationseinheit {

	/** Die Datenbankabfrage für alle DTOs */
	public static final String QUERY_ALL = "SELECT e FROM DTOSchuldateiOrganisationseinheit e";

	/** Die Datenbankabfrage für DTOs anhand der Primärschlüsselattribute */
	public static final String QUERY_PK = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummer = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Primärschlüsselattributwerten */
	public static final String QUERY_LIST_PK = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummer IN ?1";

	/** Die Datenbankabfrage für alle DTOs im Rahmen der Migration, wobei die Einträge entfernt werden, die nicht der Primärschlüssel-Constraint entsprechen */
	public static final String QUERY_MIGRATION_ALL = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummer IS NOT NULL";

	/** Die Datenbankabfrage für DTOs anhand des Attributes schulnummer */
	public static final String QUERY_BY_SCHULNUMMER = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummer = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes schulnummer */
	public static final String QUERY_LIST_BY_SCHULNUMMER = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummer IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes art */
	public static final String QUERY_BY_ART = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.art = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes art */
	public static final String QUERY_LIST_BY_ART = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.art IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes schulnummerSchulaufsicht */
	public static final String QUERY_BY_SCHULNUMMERSCHULAUFSICHT = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerSchulaufsicht = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes schulnummerSchulaufsicht */
	public static final String QUERY_LIST_BY_SCHULNUMMERSCHULAUFSICHT = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerSchulaufsicht IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes schulnummerObereSchulaufsicht */
	public static final String QUERY_BY_SCHULNUMMEROBERESCHULAUFSICHT = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerObereSchulaufsicht = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes schulnummerObereSchulaufsicht */
	public static final String QUERY_LIST_BY_SCHULNUMMEROBERESCHULAUFSICHT = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerObereSchulaufsicht IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes schulnummerTraeger */
	public static final String QUERY_BY_SCHULNUMMERTRAEGER = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerTraeger = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes schulnummerTraeger */
	public static final String QUERY_LIST_BY_SCHULNUMMERTRAEGER = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.schulnummerTraeger IN ?1";

	/** Die Datenbankabfrage für DTOs anhand des Attributes json */
	public static final String QUERY_BY_JSON = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.json = ?1";

	/** Die Datenbankabfrage für DTOs anhand einer Liste von Werten des Attributes json */
	public static final String QUERY_LIST_BY_JSON = "SELECT e FROM DTOSchuldateiOrganisationseinheit e WHERE e.json IN ?1";

	/** Die Schulnummer der Organisationseinheit in der Schuldatei */
	@Id
	@Column(name = "schulnummer")
	@JsonProperty
	public String schulnummer;

	/** Die Art der Organisationseinheit (z.B. 1 für Schule, 2 für Schulträger, 3 für Schulaufsichtsbehörde) */
	@Column(name = "art")
	@JsonProperty
	public long art;

	/** Die Schulnummer der Organisationseinheit der zuständigen Schulaufsichtsbehörde (untere Schulaufsicht), oder null */
	@Column(name = "schulnummerSchulaufsicht")
	@JsonProperty
	public String schulnummerSchulaufsicht;

	/** Die Schulnummer der Organisationseinheit der oberen Schulaufsichtsbehörde, oder null */
	@Column(name = "schulnummerObereSchulaufsicht")
	@JsonProperty
	public String schulnummerObereSchulaufsicht;

	/** Die Schulnummer der Organisationseinheit des Trägers der Schule, oder null */
	@Column(name = "schulnummerTraeger")
	@JsonProperty
	public String schulnummerTraeger;

	/** Der JSON-Text der Organisationseinheit (ein Eintrag der Liste organisationseinheit im Export konten des Webservices) */
	@Column(name = "json")
	@JsonProperty
	public String json;

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiOrganisationseinheit ohne eine Initialisierung der Attribute.
	 */
	@SuppressWarnings("unused")
	private DTOSchuldateiOrganisationseinheit() {
	}

	/**
	 * Erstellt ein neues Objekt der Klasse DTOSchuldateiOrganisationseinheit ohne eine Initialisierung der Attribute.
	 * @param schulnummer   der Wert für das Attribut schulnummer
	 * @param art   der Wert für das Attribut art
	 * @param json   der Wert für das Attribut json
	 */
	public DTOSchuldateiOrganisationseinheit(final String schulnummer, final long art, final String json) {
		if (schulnummer == null) {
			throw new NullPointerException("schulnummer must not be null");
		}
		this.schulnummer = schulnummer;
		this.art = art;
		if (json == null) {
			throw new NullPointerException("json must not be null");
		}
		this.json = json;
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
		DTOSchuldateiOrganisationseinheit other = (DTOSchuldateiOrganisationseinheit) obj;
		if (schulnummer == null) {
			if (other.schulnummer != null) {
				return false;
			}
		} else if (!schulnummer.equals(other.schulnummer)) {
			return false;
		}
		return true;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((schulnummer == null) ? 0 : schulnummer.hashCode());
		return result;
	}


	/**
	 * Konvertiert das Objekt in einen String. Dieser kann z.B. für Debug-Ausgaben genutzt werden.
	 *
	 * @return die String-Repräsentation des Objektes
	 */
	@Override
	public String toString() {
		return "DTOSchuldateiOrganisationseinheit(schulnummer=" + this.schulnummer + ", art=" + this.art + ", schulnummerSchulaufsicht=" + this.schulnummerSchulaufsicht + ", schulnummerObereSchulaufsicht=" + this.schulnummerObereSchulaufsicht + ", schulnummerTraeger=" + this.schulnummerTraeger + ", json=" + this.json + ")";
	}

}
