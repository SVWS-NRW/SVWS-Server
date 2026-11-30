package de.svws_nrw.schulen.v1.utils;

import java.io.IOException;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;

/**
 * Diese Hilfsklasse erstellt für die Tests einen {@link SchuldateiManager} mit den vollständigen Daten der mit dem Server ausgelieferten
 * Schuldatei. Der Manager wird nur in Tests verwendet.
 */
final class SchuldateiTestManager {

	/**
	 * Erstellt einen neuen {@link SchuldateiManager} mithilfe der Daten aus den Ressourcen.
	 *
	 * @return der Manager oder im Fehlerfall null
	 */
	static SchuldateiManager createLocal() {
		try {
			final Schuldatei schuldatei = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten());
			final SchuldateiKataloge schuldateiKataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
			return new SchuldateiManager(schuldatei, schuldateiKataloge);
		} catch (@SuppressWarnings("unused") final IOException e) {
			return null;
		}
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiTestManager() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
