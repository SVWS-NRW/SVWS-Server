package de.svws_nrw.schulen.v1.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitErreichbarkeit;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse dient dem Verwalten einer Adresse einer Organisationseinheit
 * aus der Schuldatei.
 */
public class SchuldateiOrganisationseinheitAdressManager {

	/** Die Referenz auf den Manager der Organisationseinheit */
	private final @NotNull SchuldateiOrganisationseinheitManager _managerOrganisationseinheit;

	/** Das Datenobjekt für die Adresse aus der Organisationseinheit */
	private final @NotNull SchuldateiOrganisationseinheitAdresse _adresse;

	/** Die Erreichbarkeiten nach Kanal in einer Map https://www.xrepository.de/details/urn:de:xoev:codeliste:erreichbarkeit */
	private final @NotNull Map<String, List<String>> _mapErreichbarkeitenByKanal = new HashMap<>();

	/** Die Art der Adresse */
	private final @NotNull String _artDerAdresse;

	/** Gibt an, ob es sich um den Hauptstandort der Organisationseinheit handelt oder nicht */
	private final boolean _istHauptstandort;


	/**
	 * Erstellt einen neuen Manager und initialisiert diesen mit der übergebenen Adresse und
	 * dem zugehörigen Manager für die Organisationseinheit.
	 * Die Adresse wird hier nicht validiert, siehe {@link SchuldateiOrganisationseinheitValidator}.
	 *
	 * @param managerOrganisationseinheit   der Manager für die Organisationseinheit
	 * @param adresse                       die Adresse der Organisationseinheit
	 * @param erreichbarkeiten				die Erreichbarkeiten der Organisationseinheit
	 */
	public SchuldateiOrganisationseinheitAdressManager(final @NotNull SchuldateiOrganisationseinheitManager managerOrganisationseinheit,
			final @NotNull SchuldateiOrganisationseinheitAdresse adresse,
			final @NotNull List<SchuldateiOrganisationseinheitErreichbarkeit> erreichbarkeiten) {
		this._managerOrganisationseinheit = managerOrganisationseinheit;
		this._adresse = adresse;

		// Bestimme die Art der Adresse (bzw. adresstypid). Die Validierung der Adresse erfolgt über den Validator der Organisationseinheit.
		this._artDerAdresse = (_adresse.adresstypeid == null) ? "" : ("" + _adresse.adresstypeid);

		// Ermittle, ob es sich um einen Hauptstandort handelt oder nicht
		this._istHauptstandort = "1".equals(adresse.hauptstandortadresse);

		// Ermittle die Erreichbarkeiten zu dieser Adresse und speichere sie typbezogen in der Map
		for (final @NotNull SchuldateiOrganisationseinheitErreichbarkeit erreichbarkeit : erreichbarkeiten) {
			if (((erreichbarkeit.liegenschaft != 0) && (erreichbarkeit.liegenschaft != adresse.liegenschaft)) || (erreichbarkeit.codekey == null)) { // Erreichbarkeit gehört nicht zur Adresse (codekey != null wegen Transpiler)
				continue;
			}
			// Ein fehlerhaftes Datum verhindert hier nicht den Manager. Die Erreichbarkeit wird dann nicht zugeordnet, der Fehler wird vom Validator gemeldet.
			boolean ueberlappung = false;
			try {
				ueberlappung = SchuldateiUtils.pruefeUeberlappung(erreichbarkeit, adresse);
			} catch (final IllegalArgumentException e) {
				ueberlappung = false;
			}
			if (ueberlappung) { // Überlappung zeitlich vorhanden
				final List<String> listErreichbarkeit =
						_mapErreichbarkeitenByKanal.computeIfAbsent(erreichbarkeit.codekey, (final @NotNull String k) -> new ArrayList<String>());
				if (listErreichbarkeit != null) {
					listErreichbarkeit.add(erreichbarkeit.codewert);
				}
			}
		}
	}


	/**
	 * Gibt die ID der Adresse zurück.
	 *
	 * @return die ID der Adresse
	 */
	public int getID() {
		return this._adresse.id;
	}


	/**
	 * Gibt die Schulnummer der Organisationseinheit zurück, zu der die Adresse gehört.
	 *
	 * @return die Schulnummer der Organisationseinheit
	 */
	public @NotNull String getSchulnummer() {
		return this._adresse.schulnummer;
	}


	/**
	 * Gibt die Nummer der Liegenschaft der Organisationseinheit zurück, zu der die Adresse gehört.
	 *
	 * @return die Nummer der Liegenschaft der Organisationseinheit
	 */
	public int getLiegenschaftnummer() {
		return this._adresse.liegenschaft;
	}


	/**
	 * Gibt die Straße zurück.
	 *
	 * @return die Straße
	 */
	public @NotNull String getStrasse() {
		return this._adresse.strasse;
	}


	/**
	 * Gibt die Postleitzahl zurück.
	 *
	 * @return die Postleitzahl
	 */
	public @NotNull String getPostleitzahl() {
		return this._adresse.postleitzahl;
	}


	/**
	 * Gibt den Ort zurück.
	 *
	 * @return der Ort
	 */
	public @NotNull String getOrt() {
		return this._adresse.ort;
	}


	/**
	 * Gibt den Regionalschlüssel zurück.
	 *
	 * @return der Regionalschlüssel
	 */
	public @NotNull String getRegionalschluessel() {
		return this._adresse.regionalschluessel;
	}


	/**
	 * Gibt die Qualität der Verortung (siehe zugehöriger Katalog) zurück.
	 *
	 * @return die Qualität der Verortung
	 */
	public long getQualitaetVerortung() {
		return this._adresse.qualitaetverortung;
	}


	/**
	 * Gibt den Koordinatenrechtswert zurück.
	 *
	 * @return der Koordinatenrechtswert
	 */
	public long getKoordinatenrechtswert() {
		return this._adresse.koordinaterechtswert;
	}


	/**
	 * Gibt den Koordinatenhochwert zurück.
	 *
	 * @return der Koordinatenhochwert
	 */
	public long getKoordinatenhochwert() {
		return this._adresse.koordinatehochwert;
	}


	/**
	 * Gibt die Art der Adresse (siehe zugehöriger Katalog) zurück.
	 *
	 * @return die Art der Adresse
	 */
	public @NotNull String getArtDerAdresse() {
		return this._artDerAdresse;
	}


	/**
	 * Gibt das Standortkennzeichen des Teilstandorts zurück.
	 *
	 * @return das Standortkennzeichen des Teilstandorts
	 */
	public @NotNull String getStandortkennzeichen() {
		return this._adresse.standortkennzeichen;
	}


	/**
	 * Gibt das Adresskennzeichen zurück.
	 *
	 * @return das Adresskennzeichen
	 */
	public @NotNull String getAdresskennzeichen() {
		return this._adresse.adresskennzeichen;
	}


	/**
	 * Gibt die Information zur Hauptstandortadresse (siehe zugehöriger Katalog)
	 * zurück.
	 *
	 * @return die Information zur Hauptstandortadresse
	 */
	public @NotNull String getHauptstandortadresse() {
		return this._adresse.hauptstandortadresse;
	}


	/**
	 * Gibt zurück, ob es sich um den Hauptstandort handelt.
	 *
	 * @return true, wenn es sich um den Hauptstandort handelt, und ansonsten false
	 */
	public boolean istHauptstandort() {
		return this._istHauptstandort;
	}


	/**
	 * Gibt das Datum zurück, ab dem diese Adresse gültig ist.
	 *
	 * @return das Datum, ab dem diese Adresse gültig ist.
	 */
	public String getGueltigAb() {
		return this._adresse.gueltigab;
	}


	/**
	 * Gibt das Datum zurück, bis zu welchem diese Adresse gültig ist.
	 *
	 * @return das Datum, bis zu welchem diese Adresse gültig ist.
	 */
	public String getGueltigBis() {
		return this._adresse.gueltigbis;
	}


	/**
	 * Gibt die Liste der Erreichbarkeiten für den gegebenen Codekey zurück
	 * Kanäle sind: https://www.xrepository.de/details/urn:de:xoev:codeliste:erreichbarkeit
	 *   01: Email
	 *   02: Festnetznummer
	 *   03: Mobilnummer
	 *   04: Faxnummer
	 *   05: Instant Messanger
	 *   06: Pager
	 *   07: Sonstiges
	 *   08: De-Mail
	 *   09: Web
	 *
	 * @param codekey   der Kanal der Erreichbarkeit
	 *
	 * @return die Liste mit den Einträgen für den angegebenen codekey (Kanal)
	 */
	public synchronized @NotNull List<String> getErreichbarkeitenAufKanal(final @NotNull String codekey) {
		List<String> listErreichbarkeiten = this._mapErreichbarkeitenByKanal.get(codekey);
		if (listErreichbarkeiten == null) {
			listErreichbarkeiten = new ArrayList<>();
			this._mapErreichbarkeitenByKanal.put(codekey, listErreichbarkeiten);
		}
		return listErreichbarkeiten;
	}


	/**
	 * Gibt die Festnetznummern zu dieser Adresse zurück
	 *
	 * @return die Liste der entsprechenden Festnetznummern
	 */
	public @NotNull List<String> getFestnetznummern() {
		return this.getErreichbarkeitenAufKanal("02");
	}


	/**
	 * Gibt die Mobilnummern zu dieser Adresse zurück
	 *
	 * @return die Liste der entsprechenden Mobilnummern
	 */
	public @NotNull List<String> getMobilnummern() {
		return this.getErreichbarkeitenAufKanal("03");
	}


	/**
	 * Gibt die Faxnummern zu dieser Adresse zurück
	 *
	 * @return die Liste der entsprechenden Faxnummern
	 */
	public @NotNull List<String> getFaxnummern() {
		return this.getErreichbarkeitenAufKanal("04");
	}


	/**
	 * Gibt die Emailadressen zu dieser Adresse zurück
	 *
	 * @return die Liste der entsprechenden Emailadressen
	 */
	public @NotNull List<String> getEmailadressen() {
		return this.getErreichbarkeitenAufKanal("01");
	}


	/**
	 * Gibt die Webadressen zu dieser Adresse zurück
	 *
	 * @return die Liste der entsprechenden Webadressen
	 */
	public @NotNull List<String> getWebadressen() {
		return this.getErreichbarkeitenAufKanal("09");
	}

}
