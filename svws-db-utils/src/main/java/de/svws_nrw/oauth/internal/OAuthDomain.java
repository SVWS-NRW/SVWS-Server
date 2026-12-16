package de.svws_nrw.oauth.internal;

import java.util.Arrays;
import java.util.Optional;

/**
 * Die Domänen, für die OAuth-Credentials hinterlegt werden können.
 */
public enum OAuthDomain {
	/** Web Noten Manager */
	WENOM("WENOM"),

	/** Schnittstelle schulbewerbung.de */
	SCHULBEWERBUNG("SCHULBEWERBUNG"),

	/**
	 * IT.NRW
	 */
	IT_NRW("IT_NRW");

	/**
	 * Der Bestandteil der Associated Data (AAD), an den das verschlüsselte Client-Secret der Domäne gebunden ist.
	 * Der Wert geht beim Verschlüsseln in den Authentifizierungs-Tag ein und ist deshalb Teil der gespeicherten
	 * Chiffrate. Er darf nach dem Anlegen einer Domäne nicht mehr geändert werden, auch nicht beim Umbenennen der
	 * Enum-Konstante: Alle bereits gespeicherten Client-Secrets der Domäne ließen sich sonst nicht mehr entschlüsseln
	 * und müssten neu hinterlegt werden. Der Wert muss zudem eindeutig unter allen Domänen sein.
	 */
	private final String aad;


	OAuthDomain(final String aad) {
		this.aad = aad;
	}


	/**
	 * Gibt den unveränderlichen Bestandteil der Associated Data (AAD) zurück, an den das verschlüsselte
	 * Client-Secret der Domäne gebunden ist.
	 *
	 * @return der AAD-Bestandteil der Domäne
	 */
	public String getAAD() {
		return aad;
	}


	/**
	 * Ermittelt die Domäne zum übergebenen Namen.
	 *
	 * @param name   der Name der Domäne
	 *
	 * @return die zugehörige {@link OAuthDomain} oder ein leeres {@link Optional}, falls keine Domäne mit dem Namen existiert
	 */
	public static Optional<OAuthDomain> fromName(final String name) {
		return Arrays.stream(values())
				.filter(domain -> domain.name().equals(name))
				.findFirst();
	}

}
