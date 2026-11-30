import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuldateiOrganisationseinheitGrunddaten } from '../../../schulen/v1/data/SchuldateiOrganisationseinheitGrunddaten';
import { SchuldateiOrganisationseinheitEigenschaft } from '../../../schulen/v1/data/SchuldateiOrganisationseinheitEigenschaft';
import { HashMap } from '../../../java/util/HashMap';
import { SchuldateiOrganisationseinheitAdressManager } from '../../../schulen/v1/utils/SchuldateiOrganisationseinheitAdressManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { SchuldateiManager } from '../../../schulen/v1/utils/SchuldateiManager';
import { SchuldateiOrganisationseinheitMerkmal } from '../../../schulen/v1/data/SchuldateiOrganisationseinheitMerkmal';
import { SchuldateiOrganisationseinheit } from '../../../schulen/v1/data/SchuldateiOrganisationseinheit';
import { SchuldateiOrganisationseinheitGliederung } from '../../../schulen/v1/data/SchuldateiOrganisationseinheitGliederung';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { SchuldateiOrganisationseinheitValidator } from '../../../schulen/v1/utils/SchuldateiOrganisationseinheitValidator';
import type { JavaMap } from '../../../java/util/JavaMap';
import { SchuldateiUtils } from '../../../schulen/v1/utils/SchuldateiUtils';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException';
import { SchuldateiIssue } from '../../../schulen/v1/data/SchuldateiIssue';

export class SchuldateiOrganisationseinheitManager extends JavaObject {

	/**
	 * Die Referenz auf den Manager für die Schuldatei
	 */
	private readonly _managerSchuldatei: SchuldateiManager;

	/**
	 * Das Datenobjekt für die Schuldatei
	 */
	private readonly _organisationseinheit: SchuldateiOrganisationseinheit;

	/**
	 * Die Manager für die Adressen anhand ihrer ID
	 */
	private readonly _mapAdressManagerByID: JavaMap<number, SchuldateiOrganisationseinheitAdressManager> = new HashMap<number, SchuldateiOrganisationseinheitAdressManager>();

	/**
	 * Die Befunde der Validierung dieser Organisationseinheit (null, solange noch nicht validiert wurde)
	 */
	private _issues: List<SchuldateiIssue> | null = null;

	/**
	 * Cache: Eine Map der Gliederung anhand des Schuljahres
	 */
	private readonly _mapGliederungenBySchuljahr: JavaMap<number, List<SchuldateiOrganisationseinheitGliederung>> = new HashMap<number, List<SchuldateiOrganisationseinheitGliederung>>();

	/**
	 * Cache: Eine Map der Eigenschaften anhand des Schuljahres
	 */
	private readonly _mapEigenschaftenBySchuljahr: JavaMap<number, List<SchuldateiOrganisationseinheitEigenschaft>> = new HashMap<number, List<SchuldateiOrganisationseinheitEigenschaft>>();

	/**
	 * Cache: Eine Map der Merkmale anhand des Schuljahres
	 */
	private readonly _mapMerkmaleBySchuljahr: JavaMap<number, List<SchuldateiOrganisationseinheitMerkmal>> = new HashMap<number, List<SchuldateiOrganisationseinheitMerkmal>>();

	/**
	 * Cache: Eine Map der Schulform anhand des Schuljahres
	 */
	private readonly _mapSchulformBySchuljahr: JavaMap<number, string> = new HashMap<number, string>();

	/**
	 * Cache: Eine Map der SchulformASD anhand des Schuljahres
	 */
	private readonly _mapSchulformASDBySchuljahr: JavaMap<number, string> = new HashMap<number, string>();

	/**
	 * Cache: Eine Map der Schulart anhand des Schuljahres
	 */
	private readonly _mapSchulartBySchuljahr: JavaMap<number, string> = new HashMap<number, string>();

	/**
	 * Cache: Eine Map der Adress-Manager anhand des Schuljahres
	 */
	private readonly _mapAdressenBySchuljahr: JavaMap<number, List<SchuldateiOrganisationseinheitAdressManager>> = new HashMap<number, List<SchuldateiOrganisationseinheitAdressManager>>();

	/**
	 * Cache: Eine Map des Hauptstandortes anhand des Schuljahres
	 */
	private readonly _mapHauptstandortBySchuljahr: JavaMap<number, SchuldateiOrganisationseinheitAdressManager> = new HashMap<number, SchuldateiOrganisationseinheitAdressManager>();


	/**
	 * Erstellt einen neuen Manager und initialisiert diesen mit der übergebenen Organisationseinheit und
	 * dem zugehörigen Manager für die Schuldatei. Die Organisationseinheit wird dabei nicht validiert, die
	 * Validierung erfolgt erst beim ersten Aufruf von {@link #getIssues()}.
	 *
	 * @param managerSchuldatei      der Manager für die Schuldatei
	 * @param organisationseinheit   die Organisationseinheit aus der Schuldatei
	 */
	public constructor(managerSchuldatei: SchuldateiManager, organisationseinheit: SchuldateiOrganisationseinheit) {
		super();
		this._managerSchuldatei = managerSchuldatei;
		this._organisationseinheit = organisationseinheit;
		for (const adresse of organisationseinheit.adressen) {
			if (!this._mapAdressManagerByID.containsKey(adresse.id)) {
				this._mapAdressManagerByID.put(adresse.id, new SchuldateiOrganisationseinheitAdressManager(this, adresse, organisationseinheit.erreichbarkeiten));
			}
		}
	}

	/**
	 * Gibt die Befunde zurück, die bei der Validierung dieser Organisationseinheit festgestellt wurden.
	 * Die Validierung erfolgt beim ersten Aufruf und umfasst alle Bereiche der Organisationseinheit
	 * sowie die Referenzen auf andere Organisationseinheiten der Schuldatei.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public getIssues(): List<SchuldateiIssue> {
		let result: List<SchuldateiIssue> | null = this._issues;
		if (result === null) {
			result = new SchuldateiOrganisationseinheitValidator(this._managerSchuldatei, this, this._organisationseinheit).validate();
			this._issues = result;
		}
		return result;
	}

	/**
	 * Bestimmt die Informationen zu der Schulform aus den Grunddaten. Diese bestehen aus
	 * drei Werte:
	 * <ol>
	 *   <li>die allgemeine Schulform</li>
	 *   <li>die speziellere Schulform (auch SchulformASD)</li>
	 *   <li>die Schulart, mit weiteren Information zu der Schule</li>
	 * </ol>
	 *
	 * @param schuljahr    das schuljahr
	 * @param oe   die Organisatinseinheit
	 *
	 * @return ein Array mit den drei Werten zur Schulform
	 */
	private static getSchulformInfo(schuljahr: number, oe: SchuldateiOrganisationseinheit): Array<string> {
		const sf: Array<string> = ["", "", ""];
		for (const schulform of oe.grunddaten.schulform) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, schulform)) {
				if (JavaObject.equalsTranspiler("Schulform", (schulform.schulformcode))) {
					sf[0] = schulform.schulformwert;
				} else
					if (JavaObject.equalsTranspiler("SchulformASD", (schulform.schulformcode))) {
						sf[1] = schulform.schulformwert;
					} else
						if (JavaObject.equalsTranspiler("Schulart", (schulform.schulformcode))) {
							sf[2] = schulform.schulformwert;
						}
			}
		}
		return sf;
	}

	/**
	 * Gibt die Schulnummer der Organisationseinheit zurück.
	 *
	 * @return die Schulnummer
	 */
	public getSchulnummer(): string {
		return this._organisationseinheit.schulnummer;
	}

	/**
	 * Gib die Bundeslandkennung (NRW) der Organisationseinheit zurück.
	 *
	 * @return die Bundeslandkennung
	 */
	public getBundeslandkennung(): string | null {
		return this._organisationseinheit.bundeslandkennung;
	}

	/**
	 * Gibt die eindeutige Identifier für das XSCHULE-Format zurück.
	 *
	 * @return der Identifier
	 */
	public getXscid(): string | null {
		return this._organisationseinheit.xscid;
	}

	/**
	 * Gibt die Art der Organisationseinheit aus dem Katalog der Schuldatei zurück.
	 *
	 * @return die Art der Organisationseinheit
	 */
	public getArt(): string | null {
		return this._organisationseinheit.oeart;
	}

	/**
	 * Gibt die Bezeichnung der Art der Organisationseinheit aus dem Katalog der Schuldatei zurück.
	 *
	 * @param	schuljahr	das Schuljahr
	 *
	 * @return die Bezeichnung der Art der Organisationseinheit
	 */
	public getArtBezeichnung(schuljahr: number): string | null {
		return this._managerSchuldatei.katalogOrganisationseinheitarten.getBezeichnung(schuljahr, this._organisationseinheit.oeart);
	}

	/**
	 * Gibt den ersten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public getAmtlicheBezeichnung1(): string {
		return this._organisationseinheit.amtsbez1;
	}

	/**
	 * Gibt den zweiten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public getAmtlicheBezeichnung2(): string {
		return this._organisationseinheit.amtsbez2;
	}

	/**
	 * Gibt den dritten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public getAmtlicheBezeichnung3(): string {
		return this._organisationseinheit.amtsbez3;
	}

	/**
	 * Gibt das Datum der Errichtung der Organisationseinheit zurück.
	 *
	 * @return das Datum der Errichtung der Organisationseinheit
	 */
	public getDatumErrichtung(): string | null {
		return this._organisationseinheit.errichtung;
	}

	/**
	 * Gibt das Datum der Auflösung der Organisationseinheit zurück.
	 *
	 * @return das Datum der Auflösung
	 */
	public getDatumAufloesung(): string | null {
		return this._organisationseinheit.aufloesung;
	}

	/**
	 * Gibt die Grunddaten der Organisationseinheit zurück. Die Schuldatei liefert die Grunddaten
	 * nur für den aktuellen Stand, ohne zeitlichen Verlauf. Die einzelnen Werte (Kurzbezeichnung,
	 * Rechtsstatus, Schulträgernummer, ...) können direkt aus den Grunddaten gelesen werden.
	 *
	 * @return die Grunddaten
	 */
	public getGrunddaten(): SchuldateiOrganisationseinheitGrunddaten {
		return this._organisationseinheit.grunddaten;
	}

	/**
	 * Gibt die Organisationseinheit des Schulträgers dieser Organisationseinheit zurück,
	 * sofern ein Schulträger zugeordnet ist.
	 *
	 * @return die Organisationseinheit des Schulträgers
	 *
	 * @throws IllegalArgumentException wenn für den Schulträger in der Schuldatei keine Daten enthalten sind.
	 */
	public getSchultraeger(): SchuldateiOrganisationseinheitManager {
		const nummer: string = this.getGrunddaten().schultraegernummer;
		const schultraeger: SchuldateiOrganisationseinheitManager | null = this._managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schultraeger === null) {
			throw new IllegalArgumentException("Der Schulträger " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schultraeger;
	}

	/**
	 * Gibt die Organisationseinheit der oberen Schulaufsichtsbehörde dieser Organisationseinheit zurück,
	 * sofern eine obere Schulaufsichtsbehörde zugeordnet ist.
	 *
	 * @return die Organisationseinheit der oberen Schulaufsichtsbehörde
	 *
	 * @throws IllegalArgumentException wenn für obere Schulaufsichtsbehörde in der Schuldatei keine Daten enthalten sind.
	 */
	public getObereSchulaufsicht(): SchuldateiOrganisationseinheitManager {
		const nummer: string = this.getGrunddaten().obereschulaufsicht;
		const schulaufsicht: SchuldateiOrganisationseinheitManager | null = this._managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schulaufsicht === null) {
			throw new IllegalArgumentException("Die obere Schulfaufsicht " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schulaufsicht;
	}

	/**
	 * Gibt die Organisationseinheit der unteren Schulaufsichtsbehörde dieser Organisationseinheit zurück,
	 * sofern eine untere Schulaufsichtsbehörde zugeordnet ist.
	 *
	 * @return die Organisationseinheit der unteren Schulaufsichtsbehörde
	 *
	 * @throws IllegalArgumentException wenn für untere Schulaufsichtsbehörde in der Schuldatei keine Daten enthalten sind.
	 */
	public getUntereSchulaufsicht(): SchuldateiOrganisationseinheitManager {
		const nummer: string = this.getGrunddaten().untereschulaufsicht;
		const schulaufsicht: SchuldateiOrganisationseinheitManager | null = this._managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schulaufsicht === null) {
			throw new IllegalArgumentException("Die untere Schulfaufsicht " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schulaufsicht;
	}

	/**
	 * Gibt die Organisationseinheit des ZfsL dieser Organisationseinheit zurück,
	 * sofern ein ZfsL zugeordnet ist.
	 *
	 * @return die Organisationseinheit des ZfsL
	 *
	 * @throws IllegalArgumentException wenn für das ZfsL in der Schuldatei keine Daten enthalten sind.
	 */
	public getZfsL(): SchuldateiOrganisationseinheitManager {
		const nummer: string = this.getGrunddaten().zfsl;
		const zfsl: SchuldateiOrganisationseinheitManager | null = this._managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (zfsl === null) {
			throw new IllegalArgumentException("Das ZfsL " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return zfsl;
	}

	/**
	 * Gibt die Schulform der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Schulform
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public getSchulform(schuljahr: number): string {
		if (!this._mapSchulformBySchuljahr.containsKey(schuljahr)) {
			const sf: Array<string> = SchuldateiOrganisationseinheitManager.getSchulformInfo(schuljahr, this._organisationseinheit);
			this._mapSchulformBySchuljahr.put(schuljahr, sf[0]);
			this._mapSchulformASDBySchuljahr.put(schuljahr, sf[1]);
			this._mapSchulartBySchuljahr.put(schuljahr, sf[2]);
		}
		const result: string | null = this._mapSchulformBySchuljahr.get(schuljahr);
		if (result === null) {
			throw new IllegalArgumentException("Es konnte keine Schulform für die Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}

	/**
	 * Gibt die SchulformASD der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die SchulformASD
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public getSchulformASD(schuljahr: number): string {
		if (!this._mapSchulformASDBySchuljahr.containsKey(schuljahr)) {
			this.getSchulform(schuljahr);
		}
		const result: string | null = this._mapSchulformASDBySchuljahr.get(schuljahr);
		if (result === null) {
			throw new IllegalArgumentException("Es konnte keine SchulformASD für die Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}

	/**
	 * Gibt die Schulart der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Schulart
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public getSchulart(schuljahr: number): string {
		if (!this._mapSchulartBySchuljahr.containsKey(schuljahr)) {
			this.getSchulform(schuljahr);
		}
		const result: string | null = this._mapSchulartBySchuljahr.get(schuljahr);
		return (result === null) ? "" : result;
	}

	/**
	 * Bestimmt die Liste der Adress-Manager für das Schuljahr anhand der vorhandenen Adress-Einträge und
	 * erzeugt einen Cache für den schnellen Zugriff auf diese Adressen.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Adress-Manager für die Adressen des Schuljahres
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public getAdressManager(schuljahr: number): List<SchuldateiOrganisationseinheitAdressManager> {
		let listManager: List<SchuldateiOrganisationseinheitAdressManager> | null = this._mapAdressenBySchuljahr.get(schuljahr);
		if (listManager !== null) {
			return listManager;
		}
		listManager = new ArrayList();
		for (const eintrag of this._organisationseinheit.adressen) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listManager.add(this._mapAdressManagerByID.get(eintrag.id));
			}
		}
		if (listManager.isEmpty()) {
			throw new IllegalArgumentException("Es konnten keine Adressen für das Schuljahr " + schuljahr + "/" + (schuljahr + 1) + " gefunden werden.");
		}
		this._mapAdressenBySchuljahr.put(schuljahr, listManager);
		let managerHauptstandort: SchuldateiOrganisationseinheitAdressManager | null = null;
		for (const managerOther of listManager) {
			if ((managerOther.istHauptstandort()) && ((managerHauptstandort === null) || SchuldateiUtils.istFrueher(managerHauptstandort.getGueltigBis(), managerOther.getGueltigBis()))) {
				managerHauptstandort = managerOther;
			}
		}
		if (managerHauptstandort !== null) {
			this._mapHauptstandortBySchuljahr.put(schuljahr, managerHauptstandort);
		}
		return listManager;
	}

	/**
	 * Gibt den Adress-Manager für den Hauptstandort der Organisationseinheit in
	 * dem angegebenen Schuljahr zurück.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return der Adress-Manager für den Hauptstandort
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public getHauptstandort(schuljahr: number): SchuldateiOrganisationseinheitAdressManager {
		if (!this._mapHauptstandortBySchuljahr.containsKey(schuljahr)) {
			this.getAdressManager(schuljahr);
		}
		const result: SchuldateiOrganisationseinheitAdressManager | null = this._mapHauptstandortBySchuljahr.get(schuljahr);
		if (result === null) {
			throw new IllegalArgumentException("Es konnte kein Hauptstandort für die Organisationseinheit mit der Schulnummer " + this._organisationseinheit.schulnummer + " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}

	/**
	 * Gibt die Gliederungen der Organisationseinheit in dem angegebenen Schuljahr zurück
	 *
	 * @param schuljahr		das Schuljahr
	 *
	 * @return die Gliederungen im betreffenden Schuljahr
	 */
	public getGliederungen(schuljahr: number): List<SchuldateiOrganisationseinheitGliederung> {
		let listGliederungen: List<SchuldateiOrganisationseinheitGliederung> | null = this._mapGliederungenBySchuljahr.get(schuljahr);
		if (listGliederungen !== null) {
			return listGliederungen;
		}
		listGliederungen = new ArrayList();
		for (const eintrag of this._organisationseinheit.gliederung) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listGliederungen.add(eintrag);
			}
		}
		this._mapGliederungenBySchuljahr.put(schuljahr, listGliederungen);
		return listGliederungen;
	}

	/**
	 * Prüfe ob eine Adresse mit der Liegenschaftsnummer existiert
	 *
	 * @param liegenschaft		die Liegenschaftsnummer
	 *
	 * @return Die Existenz der Liegenschaftsnummer
	 */
	public existsLiegenschaftInAdressen(liegenschaft: number): boolean {
		for (const adresse of this._mapAdressManagerByID.values()) {
			if (adresse.getLiegenschaftnummer() === liegenschaft) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Gibt die Eigenschaften der Organisationseinheit in dem angegebenen Schuljahr zurück
	 *
	 * @param schuljahr		das Schuljahr
	 *
	 * @return die Eigenschaften im betreffenden Schuljahr
	 */
	public getEigenschaften(schuljahr: number): List<SchuldateiOrganisationseinheitEigenschaft> {
		let listEigenschaften: List<SchuldateiOrganisationseinheitEigenschaft> | null = this._mapEigenschaftenBySchuljahr.get(schuljahr);
		if (listEigenschaften !== null) {
			return listEigenschaften;
		}
		listEigenschaften = new ArrayList();
		for (const eintrag of this._organisationseinheit.oeEigenschaften) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listEigenschaften.add(eintrag);
			}
		}
		this._mapEigenschaftenBySchuljahr.put(schuljahr, listEigenschaften);
		return listEigenschaften;
	}

	/**
	 * Prüft, ob die Merkmal/Attributs-Kombination der Organisationseinheit in dem angegebenen Schuljahr gesetzt ist.
	 *
	 * @param merkmal       die Merkmals-ID
	 * @param attribut      die Attributs-ID
	 * @param schuljahr		das Schuljahr
	 *
	 * @return boolean, ob die Kombi im betreffenden Schuljahr vorhanden ist
	 */
	public hatMerkmalAttributInSchuljahr(merkmal: number, attribut: number, schuljahr: number): boolean {
		let listMerkmale: List<SchuldateiOrganisationseinheitMerkmal> | null = this._mapMerkmaleBySchuljahr.get(schuljahr);
		if (listMerkmale === null) {
			listMerkmale = new ArrayList();
			for (const eintrag of this._organisationseinheit.merkmal) {
				if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
					listMerkmale.add(eintrag);
				}
			}
			this._mapMerkmaleBySchuljahr.put(schuljahr, listMerkmale);
		}
		for (const eintrag of listMerkmale) {
			if ((eintrag.merkmal === merkmal) && (eintrag.attribut === attribut)) {
				return true;
			}
		}
		return false;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitManager'].includes(name);
	}

	public static readonly class = new Class<SchuldateiOrganisationseinheitManager>('de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitManager');

}

export function cast_de_svws_nrw_schulen_v1_utils_SchuldateiOrganisationseinheitManager(obj: unknown): SchuldateiOrganisationseinheitManager {
	return obj as SchuldateiOrganisationseinheitManager;
}
