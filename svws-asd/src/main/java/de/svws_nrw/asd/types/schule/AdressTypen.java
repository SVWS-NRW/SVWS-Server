package de.svws_nrw.asd.types.schule;

import de.svws_nrw.asd.data.schule.AdressTypenKatalogEintrag;
import de.svws_nrw.asd.types.CoreType;
import de.svws_nrw.asd.utils.CoreTypeDataManager;
import jakarta.validation.constraints.NotNull;

/**
 * Der Core-Type für den Katalog der möglichen Adressarten
 */
public enum AdressTypen implements @NotNull CoreType<AdressTypenKatalogEintrag, AdressTypen> {

	/** Schulbetrieb */
	SCHULBETRIEB,

	/** Verwaltungssitz ohne Schulbetrieb */
	VERWALTUNGSSITZ_OHNE_SCHULBETRIEB,

	/** sonstige Adresse */
	SONSTIGE_ADRESSE,

	/** außerschulischer Lernort */
	AUSSERSCHULISCHER_LERNORT;


	/**
	 * Initialisiert den Core-Type mit dem angegebenen Manager.
	 *
	 * @param manager   der Manager für die Daten des Core-Types
	 */
	public static void init(final @NotNull CoreTypeDataManager<AdressTypenKatalogEintrag, AdressTypen> manager) {
		CoreTypeDataManager.putManager(AdressTypen.class, manager);
	}


	/**
	 * Gibt den Daten-Manager für den Zugriff auf die Core-Type-Daten zurück, sofern dieser initialisiert wurde.
	 *
	 * @return der Daten-Manager
	 */
	public static @NotNull CoreTypeDataManager<AdressTypenKatalogEintrag, AdressTypen> data() {
		return CoreTypeDataManager.getManager(AdressTypen.class);
	}

}
