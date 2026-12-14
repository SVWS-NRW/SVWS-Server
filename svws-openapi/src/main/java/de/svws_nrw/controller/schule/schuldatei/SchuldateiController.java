package de.svws_nrw.controller.schule.schuldatei;

import java.io.InputStream;

import jakarta.ws.rs.core.Response;

/**
 * Das Interface für den Controller des Zugriffs einer Schule auf die abgerufene Schuldatei.
 */
public interface SchuldateiController {

	/**
	 * Liefert den Datenstand der Schuldatei, der für die Schule gilt. Ein veralteter Stand der Schule wird dabei aus der Datenbank entfernt.
	 *
	 * @return Response mit der Beschreibung des Datenstandes als Body
	 */
	Response getInfo();

	/**
	 * Liefert die Organisationseinheit zu einer Schulnummer aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit als Body
	 */
	Response getOrganisationseinheit(String schulnummer);

	/**
	 * Liefert die Organisationseinheit einer Schule aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit der Schule als Body
	 */
	Response getSchule(String schulnummer);

	/**
	 * Liefert die Organisationseinheit des Schulträgers einer Schule aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit des Schulträgers als Body
	 */
	Response getSchultraeger(String schulnummer);

	/**
	 * Liefert die Organisationseinheit der zuständigen Schulaufsicht einer Schule aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit der zuständigen Schulaufsicht als Body
	 */
	Response getSchulaufsicht(String schulnummer);

	/**
	 * Liefert die Organisationseinheit der zuständigen Bezirksregierung als obere Schulaufsicht einer Schule aus der Schuldatei,
	 * welche für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit der Bezirksregierung als Body
	 */
	Response getBezirksregierung(String schulnummer);

	/**
	 * Liefert die Organisationseinheit des Ministeriums als oberste Schulaufsichtsbehörde aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @return Response mit dem JSON-Text der Organisationseinheit des Ministeriums als Body
	 */
	Response getMinisterium();

	/**
	 * Liefert den JSON-Text der Konten der Schuldatei, welche für die Schule gilt.
	 *
	 * @return Response mit dem JSON-Text der Konten als Body
	 */
	Response getKonten();

	/**
	 * Liefert den JSON-Text der Kataloge der Schuldatei, welche für die Schule gilt.
	 *
	 * @return Response mit dem JSON-Text der Kataloge als Body
	 */
	Response getKatalog();

	/**
	 * Liefert die Teilstandorte einer Schule, welche in dem Schuljahr des Schuljahresabschnitts gültig sind.
	 *
	 * @param schulnummer              die Schulnummer der Schule
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return Response mit der Liste der Teilstandorte als Body
	 */
	Response getTeilstandorte(String schulnummer, long idSchuljahresabschnitt);

	/**
	 * Liefert den Schulen-Katalog, der aus der Schuldatei der Schule erstellt wird. Kann er nicht erstellt werden, wird der Katalog aus der
	 * CSV-Datei (Schulverzeichnis) geliefert.
	 *
	 * @return Response mit der Liste der Einträge des Schulen-Kataloges als Body
	 */
	Response getSchulenKatalog();

	/**
	 * Ruft die Schuldatei beim Webservice ab und speichert sie als Stand der Schule.
	 *
	 * @param force   true, wenn die Mindestwartezeit seit dem letzten Abruf bewusst umgangen werden soll
	 *
	 * @return Response mit der Beschreibung des neuen Datenstandes als Body
	 */
	Response fetch(boolean force);

	/**
	 * Speichert die hochgeladenen Dateien als Stand der Schule.
	 *
	 * @param is   der Framed Octet-Stream mit den Metadaten (Abrufzeitpunkt, Länge der Konten) und den Binärdaten
	 *             (JSON-Text der Konten gefolgt vom JSON-Text der Kataloge)
	 *
	 * @return Response mit der Beschreibung des neuen Datenstandes als Body
	 */
	Response upload(InputStream is);

	/**
	 * Entfernt den Stand der Schule, sodass wieder die mit dem Server ausgelieferte Schuldatei gilt.
	 *
	 * @return Response mit der Beschreibung des dann geltenden Datenstandes als Body
	 */
	Response reset();

}
