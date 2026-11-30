package de.svws_nrw.service.schule.schuldatei;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * Die Quelle, aus der die Schuldatei für eine Schule gelesen wird. Es gibt zwei Quellen: die mit dem Server ausgelieferten Ressourcen und
 * den von der Schule abgerufenen Stand in der Datenbank. Die Methoden dürfen nur in der Transaktion aufgerufen werden, in der die
 * Quelle bestimmt wurde.
 */
interface SchuldateiSource {

	/**
	 * Liefert den JSON-Text der Konten (Export konten des Webservices).
	 *
	 * @return der JSON-Text der Konten
	 */
	@NotNull String getJsonKonten();

	/**
	 * Liefert den JSON-Text der Kataloge (Export katalog des Webservices).
	 *
	 * @return der JSON-Text der Kataloge
	 */
	@NotNull String getJsonKatalog();

	/**
	 * Liefert den JSON-Text einer Organisationseinheit.
	 *
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 *
	 * @return der JSON-Text oder null, wenn es die Organisationseinheit nicht gibt
	 */
	String findJsonOrganisationseinheit(@NotNull String schulnummer);

	/**
	 * Liefert die Verweise einer Organisationseinheit auf die zuständige Schulaufsicht, die obere Schulaufsicht und den Schulträger.
	 *
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 *
	 * @return die Verweise oder null, wenn es die Organisationseinheit nicht gibt
	 */
	SchuldateiVerweise findVerweise(@NotNull String schulnummer);

	/**
	 * Liefert die JSON-Texte aller Organisationseinheiten einer Art.
	 *
	 * @param art   die Art (z.B. 1 für Schule)
	 *
	 * @return die JSON-Texte der Organisationseinheiten
	 */
	@NotNull List<String> findJsonOrganisationseinheiten(long art);

}
