package de.svws_nrw.service.schule.schuldatei;

/**
 * Die Verweise einer Organisationseinheit der Schuldatei auf andere Organisationseinheiten. Ein Verweis ist die Schulnummer der
 * Organisationseinheit, auf die verwiesen wird, oder null, wenn es keinen Verweis gibt.
 *
 * @param untereSchulaufsicht   die Schulnummer der zuständigen Schulaufsichtsbehörde
 * @param obereSchulaufsicht    die Schulnummer der oberen Schulaufsichtsbehörde (Bezirksregierung)
 * @param schultraeger          die Schulnummer des Schulträgers
 */
public record SchuldateiVerweise(String untereSchulaufsicht, String obereSchulaufsicht, String schultraeger) {

}
