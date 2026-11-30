package de.svws_nrw.schulen.v1.webservice;

import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiState;

/**
 * Das Ergebnis eines erfolgreichen Abrufs der Schuldatei vom Webservice. Die Daten wurden auf Kompatibilität
 * zu den Datentypen des Moduls geprüft. Die abgerufenen JSON-Texte sind enthalten, damit sie z.B. unverändert
 * als lokale Version abgelegt werden können.
 *
 * @param jsonKonten    der abgerufene JSON-Text mit den Konten (Organisationseinheiten)
 * @param jsonKatalog   der abgerufene JSON-Text mit den Katalogen
 * @param schuldatei    die eingelesene Schuldatei
 * @param kataloge      die eingelesenen Kataloge
 * @param state         der Datenstand des Abrufs (Abrufzeitpunkt und Hashwerte der beiden JSON-Texte)
 */
public record SchuldateiFetchResult(String jsonKonten, String jsonKatalog, Schuldatei schuldatei, SchuldateiKataloge kataloge, SchuldateiState state) {
}
