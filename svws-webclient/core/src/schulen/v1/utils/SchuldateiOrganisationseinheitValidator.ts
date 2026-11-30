import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuldateiOrganisationseinheitGrunddaten } from '../../../schulen/v1/data/SchuldateiOrganisationseinheitGrunddaten';
import { SchuldateiKatalogeintrag } from '../../../schulen/v1/data/SchuldateiKatalogeintrag';
import { ArrayList } from '../../../java/util/ArrayList';
import { SchuldateiOrganisationseinheitManager } from '../../../schulen/v1/utils/SchuldateiOrganisationseinheitManager';
import { JavaString } from '../../../java/lang/JavaString';
import { SchuldateiManager } from '../../../schulen/v1/utils/SchuldateiManager';
import { SchuldateiOrganisationseinheit } from '../../../schulen/v1/data/SchuldateiOrganisationseinheit';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException';
import { SchuldateiUtils } from '../../../schulen/v1/utils/SchuldateiUtils';
import { SchuldateiIssue } from '../../../schulen/v1/data/SchuldateiIssue';
import { HashSet } from '../../../java/util/HashSet';

export class SchuldateiOrganisationseinheitValidator extends JavaObject {

	/**
	 * Der Bereich für Befunde zu der Organisationseinheit selbst
	 */
	private static readonly BEREICH_ORGANISATIONSEINHEIT: string = "Organisationseinheit";

	/**
	 * Der Bereich für Befunde zu den Grunddaten
	 */
	private static readonly BEREICH_GRUNDDATEN: string = "Grunddaten";

	/**
	 * Der Bereich für Befunde zu den Schulformen
	 */
	private static readonly BEREICH_SCHULFORM: string = "Schulform";

	/**
	 * Der Bereich für Befunde zu den Adressen
	 */
	private static readonly BEREICH_ADRESSEN: string = "Adressen";

	/**
	 * Der Bereich für Befunde zu den Merkmalen
	 */
	private static readonly BEREICH_MERKMALE: string = "Merkmale";

	/**
	 * Der Bereich für Befunde zu den Erreichbarkeiten
	 */
	private static readonly BEREICH_ERREICHBARKEITEN: string = "Erreichbarkeiten";

	/**
	 * Der Bereich für Befunde zu den Eigenschaften
	 */
	private static readonly BEREICH_EIGENSCHAFTEN: string = "Eigenschaften";

	/**
	 * Der Bereich für Befunde zu den Gliederungen
	 */
	private static readonly BEREICH_GLIEDERUNGEN: string = "Gliederungen";

	/**
	 * Der Bereich für Befunde zu den Referenzen auf andere Organisationseinheiten
	 */
	private static readonly BEREICH_REFERENZEN: string = "Referenzen";

	/**
	 * Der Manager für die Schuldatei und damit für die Kataloge und die anderen Organisationseinheiten
	 */
	private readonly _managerSchuldatei: SchuldateiManager;

	/**
	 * Der Manager für die Organisationseinheit
	 */
	private readonly _manager: SchuldateiOrganisationseinheitManager;

	/**
	 * Die Organisationseinheit, welche validiert wird
	 */
	private readonly _oe: SchuldateiOrganisationseinheit;

	/**
	 * Die bei der Validierung gesammelten Befunde
	 */
	private readonly _issues: List<SchuldateiIssue> = new ArrayList<SchuldateiIssue>();


	/**
	 * Erstellt einen neuen Validator für die übergebene Organisationseinheit.
	 *
	 * @param managerSchuldatei   der Manager für die Schuldatei
	 * @param manager             der Manager für die Organisationseinheit
	 * @param oe                  die Organisationseinheit
	 */
	public constructor(managerSchuldatei: SchuldateiManager, manager: SchuldateiOrganisationseinheitManager, oe: SchuldateiOrganisationseinheit) {
		super();
		this._managerSchuldatei = managerSchuldatei;
		this._manager = manager;
		this._oe = oe;
	}

	/**
	 * Validiert die Organisationseinheit vollständig. Es werden alle Befunde gesammelt und nicht nur der erste.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public validate(): List<SchuldateiIssue> {
		this._issues.clear();
		if ((this._oe.oeart !== null) && (!this._managerSchuldatei.katalogOrganisationseinheitarten.hasEintrag(this._oe.oeart))) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ORGANISATIONSEINHEIT, "Die Art " + this._oe.oeart + " der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
		}
		try {
			this.validateGrunddaten();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, e);
		}
		try {
			this.validateSchulform();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_SCHULFORM, e);
		}
		try {
			this.validateAdressen();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, e);
		}
		try {
			this.validateMerkmale();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_MERKMALE, e);
		}
		try {
			this.validateErreichbarkeiten();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_ERREICHBARKEITEN, e);
		}
		try {
			this.validateEigenschaften();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_EIGENSCHAFTEN, e);
		}
		try {
			this.validateGliederungen();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_GLIEDERUNGEN, e);
		}
		try {
			this.validateReferenzen();
		} catch (e: any) {
			this.addIssueFehlerhafteAngabe(SchuldateiOrganisationseinheitValidator.BEREICH_REFERENZEN, e);
		}
		return new ArrayList<SchuldateiIssue>(this._issues);
	}

	/**
	 * Fügt einen Befund hinzu, dass ein Bereich nicht vollständig geprüft werden konnte, weil eine Angabe (z.B. ein Datum) fehlerhaft ist.
	 *
	 * @param bereich   der Bereich
	 * @param e         die Exception mit der Beschreibung der fehlerhaften Angabe
	 */
	private addIssueFehlerhafteAngabe(bereich: string, e: IllegalArgumentException): void {
		this.addIssue(bereich, "Der Bereich kann nicht vollständig geprüft werden, da eine Angabe fehlerhaft ist: " + e.getMessage());
	}

	/**
	 * Fügt einen Befund zu den Befunden dieser Organisationseinheit hinzu.
	 *
	 * @param bereich   der Bereich
	 * @param message   die Beschreibung
	 */
	private addIssue(bereich: string, message: string): void {
		this._issues.add(new SchuldateiIssue(this._oe.schulnummer, bereich, message));
	}

	/**
	 * Prüft, ob die Schulnummer eines Eintrags zu der Schulnummer der Organisationseinheit passt.
	 *
	 * @param bereich        der Bereich
	 * @param schulnummer    die Schulnummer des Eintrags
	 * @param beschreibung   die Beschreibung des Eintrags für die Meldung, z.B. "bei dem Merkmal mit der ID 4"
	 */
	private checkSchulnummer(bereich: string, schulnummer: string, beschreibung: string): void {
		if (!JavaObject.equalsTranspiler(this._oe.schulnummer, (schulnummer))) {
			this.addIssue(bereich, "Die Schulnummer " + schulnummer + " " + beschreibung + " passt nicht zu der Schulnummer der Organisationseinheit " + this._oe.schulnummer + ".");
		}
	}

	/**
	 * Prüft, ob die Liegenschaftsnummer 0 ist oder bei einer der Adressen existiert.
	 *
	 * @param bereich        der Bereich
	 * @param liegenschaft   die Liegenschaftsnummer
	 * @param beschreibung   die Beschreibung des Eintrags für die Meldung, z.B. "bei dem Merkmal mit der ID 4"
	 */
	private checkLiegenschaft(bereich: string, liegenschaft: number, beschreibung: string): void {
		if ((liegenschaft !== 0) && (!this._manager.existsLiegenschaftInAdressen(liegenschaft))) {
			this.addIssue(bereich, "Für die Liegenschaftsnummer " + liegenschaft + " " + beschreibung + " existiert keine Adresse mit der gleichen Liegenschaftsnummer bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + ".");
		}
	}

	/**
	 * Validiere die Grunddaten der Organisationseinheit
	 */
	private validateGrunddaten(): void {
		const grunddaten: SchuldateiOrganisationseinheitGrunddaten = this._oe.grunddaten;
		const ort: string = "bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer;
		this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, grunddaten.schulnummer, "bei den Grunddaten");
		if (!this._managerSchuldatei.katalogRechtsstatus.hasEintragInZeitraum(grunddaten, grunddaten.rechtsstatus)) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Der Rechtstatus " + grunddaten.rechtsstatus + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}
		if ((!JavaString.isEmpty(grunddaten.artdertraegerschaft)) && (!this._managerSchuldatei.katalogArtDerTraegerschaft.hasEintragInZeitraum(grunddaten, grunddaten.artdertraegerschaft))) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Die Art der Trägerschaft " + grunddaten.artdertraegerschaft + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}
		if (!this._managerSchuldatei.katalogSchulbetriebsschluessel.hasEintragInZeitraum(grunddaten, grunddaten.schulbetriebsschluessel)) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Der Schulbetriebsschlüssel " + grunddaten.schulbetriebsschluessel + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}
		if ((grunddaten.internatsbetrieb !== null) && (!JavaString.isEmpty(grunddaten.internatsbetrieb)) && (!JavaObject.equalsTranspiler(grunddaten.internatsbetrieb, ("0")))) {
			if (!this._managerSchuldatei.katalogHeimInternat.hasEintragInZeitraum(grunddaten, grunddaten.internatsbetrieb)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Der Schlüssel für den Internatsbetrieb " + grunddaten.internatsbetrieb + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			} else
				if (grunddaten.internatsplaetze === 0) {
					this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Die Internatsplätze haben einen Wert von 0 bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " ,obwohl Internatsbetrieb vorliegt.");
				}
		} else
			if (grunddaten.internatsplaetze > 0) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GRUNDDATEN, "Die Internatsplätze haben einen Wert > 0 bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " ,obwohl kein Internatsbetrieb vorliegt.");
			}
	}

	/**
	 * Validiere die Schulformen der Organisationseinheit
	 * Die Schulformcodes "Schulform" und "SchulformASD" müssen immer zusammen auftreten und der
	 * Schlüsselwert des Katalogeintrags von SchulformASD muss dem Wert von Schulform entsprechen!
	 */
	private validateSchulform(): void {
		let isSchulform: boolean = false;
		let isSchulformASD: boolean = false;
		let hatFehler: boolean = false;
		let schulformWert: string = "";
		let schulformAsdWert: string = "";
		let schuljahr: number = SchuldateiUtils._immerGueltigBis;
		for (const schulform of this._oe.grunddaten.schulform) {
			if (JavaObject.equalsTranspiler("Schulform", (schulform.schulformcode))) {
				schulformWert = schulform.schulformwert;
				isSchulform = true;
			} else
				if (JavaObject.equalsTranspiler("SchulformASD", (schulform.schulformcode))) {
					if (!this._managerSchuldatei.katalogSchulformen.hasEintragInZeitraum(schulform, schulform.schulformwert)) {
						this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_SCHULFORM, "Die SchulformASD '" + schulform.schulformwert + "' ist bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " nicht im Katalog enthalten.");
						hatFehler = true;
						continue;
					}
					schulformAsdWert = schulform.schulformwert;
					schuljahr = SchuldateiUtils.schuljahrAusGueltigBis(schulform.gueltigbis);
					isSchulformASD = true;
				} else
					if (JavaObject.equalsTranspiler("Schulart", (schulform.schulformcode))) {
						if (!this._managerSchuldatei.katalogSchularten.hasEintragInZeitraum(schulform, schulform.schulformwert)) {
							this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_SCHULFORM, "Die Schulart '" + schulform.schulformwert + "' ist bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " nicht im Katalog enthalten.");
							hatFehler = true;
						}
					}
		}
		if (hatFehler) {
			return;
		}
		if (!isSchulform || !isSchulformASD) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_SCHULFORM, "Die Schulform ist bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " nicht gesetzt.");
			return;
		}
		const eintrag: SchuldateiKatalogeintrag | null = this._managerSchuldatei.katalogSchulformen.getEintragBySchuljahrAndWert(schuljahr, schulformAsdWert);
		if ((eintrag === null) || (!JavaObject.equalsTranspiler(eintrag.schluessel, (schulformWert)))) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_SCHULFORM, "Die Schulformen Schulform und SchulformASD passen nicht zusammen bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + ".");
		}
	}

	/**
	 * Validiere die Adressen der Organisationseinheit
	 */
	private validateAdressen(): void {
		const ids: HashSet<number> = new HashSet<number>();
		for (const adresse of this._oe.adressen) {
			const beschreibung: string = "bei der Adresse mit der ID " + adresse.id;
			const ort: string = beschreibung + " der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer;
			if (!ids.add(adresse.id)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, "Die Adressen bei der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " haben Duplikate (ID " + adresse.id + ").");
			}
			this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, adresse.schulnummer, beschreibung);
			if (!this._managerSchuldatei.katalogQualitaetenVerortung.hasEintragInZeitraum(adresse, adresse.qualitaetverortung)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, "Der Wert von QualitätVerortung '" + adresse.qualitaetverortung + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
			const artDerAdresse: string = (adresse.adresstypeid === null) ? "" : ("" + adresse.adresstypeid);
			if (!this._managerSchuldatei.katalogAddressarten.hasEintragInZeitraum(adresse, artDerAdresse)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, "Die Art der Adresse '" + artDerAdresse + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
			if (!this._managerSchuldatei.katalogHauptstandort.hasEintragInZeitraum(adresse, adresse.hauptstandortadresse)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ADRESSEN, "Der Wert von Hauptstandortadresse '" + adresse.hauptstandortadresse + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
		}
	}

	/**
	 * Validiere die Merkmale der Organisationseinheit
	 * Validiert werden die
	 *  - Die Schulnummer muss identisch sein mit der Nummer dieser Organisationseinheit
	 *  - Nummer der Liegenschaft :
	 *       == 0  für alle Liegenschaften immer ok
	 *        > 0  die Liegenschaftsnummer muss in den Adressen existieren
	 *  - Das Merkmal muss im Katalog der Merkmale existieren (es darf länger gelten als der Katalogeintrag)
	 *  - Das Attribut muss im Katalog der Attribute existieren
	 *  Die Properties Merkmalgruppe, Attributgruppe und Wert sollen laut Thomas Heyn nicht berücksichtigt werden,
	 *  da die Felder nur zur Differenzierung in der Schulaufsicht benötigt werden.
	 */
	private validateMerkmale(): void {
		for (const merkmal of this._oe.merkmal) {
			const beschreibung: string = "bei dem Merkmal mit der ID " + merkmal.id;
			this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_MERKMALE, merkmal.schulnummer, beschreibung);
			this.checkLiegenschaft(SchuldateiOrganisationseinheitValidator.BEREICH_MERKMALE, merkmal.liegenschaft, beschreibung);
			if (!this._managerSchuldatei.katalogMerkmale.hasEintragInTeilzeitraum(merkmal, merkmal.merkmal)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_MERKMALE, "Das Merkmal " + merkmal.merkmal + " der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if (!this._managerSchuldatei.katalogAttribute.hasEintragInZeitraum(merkmal, merkmal.attribut)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_MERKMALE, "Das Attribut " + merkmal.attribut + " der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}

	/**
	 * Validiere die Erreichbarkeiten der Organisationseinheit
	 * Erreichbarkeiten referenzieren über die Eigenschaft liegenschaft die entsprechende Adresse über die
	 * gleiche Eigenschaft.
	 */
	private validateErreichbarkeiten(): void {
		for (const erreichbarkeit of this._oe.erreichbarkeiten) {
			this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_ERREICHBARKEITEN, erreichbarkeit.schulnummer, "bei der Erreichbarkeit");
			this.checkLiegenschaft(SchuldateiOrganisationseinheitValidator.BEREICH_ERREICHBARKEITEN, erreichbarkeit.liegenschaft, "bei der Erreichbarkeit mit der ID " + erreichbarkeit.id);
			if (!this._managerSchuldatei.katalogErreichbarkeiten.hasEintragInZeitraum(erreichbarkeit, erreichbarkeit.codekey)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ERREICHBARKEITEN, "Der Typ (codekey) der Erreichbarkeit mit der Id " + erreichbarkeit.id + " in der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if (!this._managerSchuldatei.katalogKommunikationsgruppen.hasEintragInZeitraum(erreichbarkeit, erreichbarkeit.kommgruppe)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_ERREICHBARKEITEN, "Die Kommunikationsgruppe >" + erreichbarkeit.kommgruppe + "< der Erreichbarkeit mit der Id " + erreichbarkeit.id + " in der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}

	/**
	 * Validiere die Eigenschaften der Organisationseinheit
	 */
	private validateEigenschaften(): void {
		for (const eigenschaft of this._oe.oeEigenschaften) {
			this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_EIGENSCHAFTEN, eigenschaft.schulnummer, "bei der Eigenschaft");
			if (!this._managerSchuldatei.katalogOrganisationseinheitEigenschaften.hasEintragInZeitraum(eigenschaft, eigenschaft.eigenschaft)) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_EIGENSCHAFTEN, "Die Eigenschaft " + eigenschaft.eigenschaft + " mit der Id " + eigenschaft.id + " in der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}

	/**
	 * Validiere die Gliederungen der Organisationseinheit
	 * (Der Bereich Gliederungen wird in Zukunft wegfallen, da diese Informationen dann unter Merkmale
	 *  eingestellt werden)
	 */
	private validateGliederungen(): void {
		for (const gliederung of this._oe.gliederung) {
			this.checkSchulnummer(SchuldateiOrganisationseinheitValidator.BEREICH_GLIEDERUNGEN, gliederung.schulnummer, "bei der Gliederung");
			if ((!JavaString.isEmpty(gliederung.gliederung)) && (!this._managerSchuldatei.katalogGliederungen.hasEintragInZeitraum(gliederung, gliederung.gliederung))) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GLIEDERUNGEN, "Die Gliederung " + gliederung.gliederung + " mit der Id " + gliederung.id + " in der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if ((!JavaString.isEmpty(gliederung.foerderschwerpunkt)) && (!this._managerSchuldatei.katalogFoerderschwerpunkte.hasEintragInZeitraum(gliederung, gliederung.foerderschwerpunkt))) {
				this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_GLIEDERUNGEN, "Der Förderschwerpunkt " + gliederung.foerderschwerpunkt + " mit der Id " + gliederung.id + " in der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}

	/**
	 * Prüft, ob die Organisationseinheit für die Referenz existiert, sofern eine angegeben ist.
	 *
	 * @param bezeichnung   die Bezeichnung der Referenz für die Meldung, z.B. "Der Schulträger"
	 * @param nummer        die Schulnummer der referenzierten Organisationseinheit
	 */
	private checkReference(bezeichnung: string, nummer: string): void {
		if ((!JavaObject.equalsTranspiler(nummer, ("0"))) && (!JavaString.isEmpty(nummer)) && (this._managerSchuldatei.getOrganisationsheinheitManager(nummer) === null)) {
			this.addIssue(SchuldateiOrganisationseinheitValidator.BEREICH_REFERENZEN, bezeichnung + " " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + this._oe.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
	}

	/**
	 * Validiere die Referenzen auf andere Organisationseinheiten. Folgender Referenzen sind vorhanden und werden geprüft:
	 *  - grunddaten.schultraegernummer
	 *  - grunddaten.obereschulaufsicht
	 *  - grunddaten.untereschulaufsicht
	 *  - grunddaten.zfsl
	 */
	private validateReferenzen(): void {
		const grunddaten: SchuldateiOrganisationseinheitGrunddaten = this._oe.grunddaten;
		this.checkReference("Der Schulträger", grunddaten.schultraegernummer);
		this.checkReference("Die obere Schulaufsicht", grunddaten.obereschulaufsicht);
		this.checkReference("Die untere Schulaufsicht", grunddaten.untereschulaufsicht);
		this.checkReference("Das ZfsL", grunddaten.zfsl);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitValidator';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitValidator'].includes(name);
	}

	public static readonly class = new Class<SchuldateiOrganisationseinheitValidator>('de.svws_nrw.schulen.v1.utils.SchuldateiOrganisationseinheitValidator');

}

export function cast_de_svws_nrw_schulen_v1_utils_SchuldateiOrganisationseinheitValidator(obj: unknown): SchuldateiOrganisationseinheitValidator {
	return obj as SchuldateiOrganisationseinheitValidator;
}
