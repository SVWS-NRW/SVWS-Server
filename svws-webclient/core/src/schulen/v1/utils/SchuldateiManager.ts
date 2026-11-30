import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuldateiKataloge } from '../../../schulen/v1/data/SchuldateiKataloge';
import { HashMap } from '../../../java/util/HashMap';
import { ArrayList } from '../../../java/util/ArrayList';
import { SchuldateiOrganisationseinheitManager } from '../../../schulen/v1/utils/SchuldateiOrganisationseinheitManager';
import { SchuldateiKatalogManager } from '../../../schulen/v1/utils/SchuldateiKatalogManager';
import { Schuldatei } from '../../../schulen/v1/data/Schuldatei';
import { SchuldateiOrganisationseinheit } from '../../../schulen/v1/data/SchuldateiOrganisationseinheit';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import type { JavaMap } from '../../../java/util/JavaMap';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException';
import { SchuldateiIssue } from '../../../schulen/v1/data/SchuldateiIssue';
import { HashSet } from '../../../java/util/HashSet';

export class SchuldateiManager extends JavaObject {

	/**
	 * Die Daten der Schuldatei
	 */
	private readonly _schuldatei: Schuldatei;

	/**
	 * Die Kataloge zu der Schuldatei
	 */
	private readonly _kataloge: SchuldateiKataloge;

	/**
	 * Die Kataloge zu der Schuldatei anhand ihrer Namen
	 */
	private readonly _mapKataloge: JavaMap<string, SchuldateiKatalogManager> = new HashMap<string, SchuldateiKatalogManager>();

	/**
	 * Der Katalog der Arten von Adressen
	 */
	public readonly katalogAddressarten: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Arten von Attributen
	 */
	public readonly katalogAttribute: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Schulbetriebsschlüssel (Betriebsschlüssel)
	 */
	public readonly katalogSchulbetriebsschluessel: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Erreichbarkeiten
	 */
	public readonly katalogErreichbarkeiten: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Foerderschwerpunkte
	 */
	public readonly katalogFoerderschwerpunkte: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Gliederung
	 */
	public readonly katalogGliederungen: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Hauptstandortart (Hauptstandortadresse)
	 */
	public readonly katalogHauptstandort: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Art von Heimen/Internaten
	 */
	public readonly katalogHeimInternat: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Kommunikationsgruppen
	 */
	public readonly katalogKommunikationsgruppen: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Liegenschaften
	 */
	public readonly katalogLiegenschaftsarten: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Merkmal
	 */
	public readonly katalogMerkmale: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Eigenschaften von Organisationseinheiten
	 */
	public readonly katalogOrganisationseinheitEigenschaften: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Arten von Organisationseinheiten
	 */
	public readonly katalogOrganisationseinheitarten: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Qualitäten zu den Ortskoordinaten
	 */
	public readonly katalogQualitaetenVerortung: SchuldateiKatalogManager;

	/**
	 * Der Katalog des Rechtstatus von Schulen
	 */
	public readonly katalogRechtsstatus: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Schularten
	 */
	public readonly katalogSchularten: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Schulformen
	 */
	public readonly katalogSchulformen: SchuldateiKatalogManager;

	/**
	 * Der Katalog der Schulträger
	 */
	public readonly katalogArtDerTraegerschaft: SchuldateiKatalogManager;

	/**
	 * Die Befunde, die beim Aufbau der Schuldatei und der Validierung der Kataloge festgestellt wurden (ohne die Befunde der einzelnen Organisationseinheiten)
	 */
	private readonly _issues: List<SchuldateiIssue> = new ArrayList<SchuldateiIssue>();

	/**
	 * Eine Map mit den Managern für alle Organisationseinheiten, welche den Schulnummern ihrer Organisationseinheiten zugeordnet sind
	 */
	private readonly _mapOrganisationseinheitManagerBySchulnummer: JavaMap<string, SchuldateiOrganisationseinheitManager> = new HashMap<string, SchuldateiOrganisationseinheitManager>();


	/**
	 * Erstellt einen neuen Manager und initialisiert diesen mit den übergebenen
	 * Organisationseinheiten der Schuldatei.
	 *
	 * @param schuldatei   die Schuldatei
	 * @param kataloge     die Kataloge zu der Schuldatei
	 */
	public constructor(schuldatei: Schuldatei, kataloge: SchuldateiKataloge) {
		super();
		this._schuldatei = schuldatei;
		this._kataloge = kataloge;
		for (const eintrag of kataloge.katalog) {
			const katalog: SchuldateiKatalogManager | null = this._mapKataloge.computeIfAbsent(eintrag.katalog, { apply: (k: string) => new SchuldateiKatalogManager(k) });
			if (katalog !== null) {
				try {
					katalog.addEintrag(eintrag);
				} catch (e: any) {
					this._issues.add(new SchuldateiIssue("", "Katalog " + eintrag.katalog, "Der Katalogeintrag mit dem Wert '" + eintrag.wert + "' kann nicht verarbeitet werden, da eine Angabe fehlerhaft ist: " + e.getMessage()));
				}
			}
		}
		this.katalogAddressarten = this.getKatalogFromMap("ArtDerAdresse");
		this.katalogAttribute = this.getKatalogFromMap("Attribut");
		this.katalogSchulbetriebsschluessel = this.getKatalogFromMap("Betriebsschluessel");
		this.katalogErreichbarkeiten = this.getKatalogFromMap("Erreichbarkeit");
		this.katalogFoerderschwerpunkte = this.getKatalogFromMap("Foerderschwerpunkt");
		this.katalogGliederungen = this.getKatalogFromMap("Gliederung");
		this.katalogHauptstandort = this.getKatalogFromMap("Hauptstandortadresse");
		this.katalogHeimInternat = this.getKatalogFromMap("HeimInternat");
		this.katalogKommunikationsgruppen = this.getKatalogFromMap("Kommunikationsgruppe");
		this.katalogLiegenschaftsarten = this.getKatalogFromMapOrEmpty("LiegenschaftArt");
		this.katalogMerkmale = this.getKatalogFromMap("Merkmal");
		this.katalogOrganisationseinheitEigenschaften = this.getKatalogFromMap("OE_Eigenschaften");
		this.katalogOrganisationseinheitarten = this.getKatalogFromMap("OrganisationseinheitArt");
		this.katalogQualitaetenVerortung = this.getKatalogFromMap("QualitaetVerortung");
		this.katalogRechtsstatus = this.getKatalogFromMap("Rechtsstatus");
		this.katalogSchularten = this.getKatalogFromMap("Schulart");
		this.katalogSchulformen = this.getKatalogFromMap("Schulform");
		this.katalogArtDerTraegerschaft = this.getKatalogFromMap("Traeger");
		this.validiereKatalog(this.katalogAddressarten);
		this.validiereKatalog(this.katalogAttribute);
		this.validiereKatalog(this.katalogSchulbetriebsschluessel);
		this.validiereKatalog(this.katalogErreichbarkeiten);
		this.validiereKatalog(this.katalogFoerderschwerpunkte);
		this.validiereKatalog(this.katalogGliederungen);
		this.validiereKatalog(this.katalogHauptstandort);
		this.validiereKatalog(this.katalogHeimInternat);
		this.validiereKatalog(this.katalogKommunikationsgruppen);
		this.validiereKatalog(this.katalogLiegenschaftsarten);
		this.validiereKatalog(this.katalogMerkmale);
		this.validiereKatalog(this.katalogOrganisationseinheitEigenschaften);
		this.validiereKatalog(this.katalogOrganisationseinheitarten);
		this.validiereKatalog(this.katalogQualitaetenVerortung);
		this.validiereKatalog(this.katalogRechtsstatus);
		this.validiereKatalog(this.katalogSchularten);
		this.validiereKatalog(this.katalogSchulformen);
		this.validiereKatalog(this.katalogArtDerTraegerschaft);
		for (const organisationseinheit of schuldatei.organisationseinheit) {
			if (this._mapOrganisationseinheitManagerBySchulnummer.containsKey(organisationseinheit.schulnummer)) {
				this._issues.add(new SchuldateiIssue(organisationseinheit.schulnummer, "Organisationseinheit", "Die Liste mit den Organisationseinheiten enthält mindestens einen doppelten Eintrag (Schulnummer " + organisationseinheit.schulnummer + ")"));
				continue;
			}
			try {
				this._mapOrganisationseinheitManagerBySchulnummer.put(organisationseinheit.schulnummer, new SchuldateiOrganisationseinheitManager(this, organisationseinheit));
			} catch (e: any) {
				this._issues.add(new SchuldateiIssue(organisationseinheit.schulnummer, "Organisationseinheit", "Die Organisationseinheit kann nicht verarbeitet werden, da eine Angabe fehlerhaft ist: " + e.getMessage()));
			}
		}
	}

	/**
	 * Ermittelt den Manager für den Katalog mit angegebenen Namen aus der übergebenen Map der Katalog-Manager.
	 *
	 * @param nameKatalog   der Name des Katalogs
	 *
	 * @return der Katalog-Manager
	 *
	 * @throws IllegalArgumentException falls kein Katalog mit dem Namen existiert
	 */
	private getKatalogFromMap(nameKatalog: string): SchuldateiKatalogManager {
		const katalog: SchuldateiKatalogManager | null = this._mapKataloge.get(nameKatalog);
		if (katalog === null) {
			throw new IllegalArgumentException("Die Kataloge enthält keine Einträge für den Katalog mit dem Namen '" + nameKatalog + "'");
		}
		return katalog;
	}

	/**
	 * Ermittelt den Manager für den Katalog mit angegebenen Namen aus der übergebenen Map der Katalog-Manager.
	 * Ist der Katalog nicht vorhanden, so wird ein leerer Katalog-Manager zurückgegeben. Dies ist für Kataloge
	 * gedacht, die der Webservice nicht zwingend liefert (z.B. LiegenschaftArt im aktuellen Export).
	 *
	 * @param nameKatalog   der Name des Katalogs
	 *
	 * @return der Katalog-Manager
	 */
	private getKatalogFromMapOrEmpty(nameKatalog: string): SchuldateiKatalogManager {
		const katalog: SchuldateiKatalogManager | null = this._mapKataloge.get(nameKatalog);
		return (katalog === null) ? new SchuldateiKatalogManager(nameKatalog) : katalog;
	}

	/**
	 * Validiert den übergebenen Katalog und fügt einen festgestellten Befund zu den Befunden hinzu.
	 *
	 * @param katalog   der Katalog-Manager
	 */
	private validiereKatalog(katalog: SchuldateiKatalogManager): void {
		try {
			katalog.validate();
		} catch (e: any) {
			this._issues.add(new SchuldateiIssue("", "Katalog " + katalog.getName(), e.getMessage()));
		}
	}

	/**
	 * Gibt die Befunde zurück, die bei der Validierung der Schuldatei und der Kataloge festgestellt wurden.
	 * Dabei werden auch alle Organisationseinheiten validiert, sofern dies noch nicht erfolgt ist. Ein Befund
	 * bedeutet nicht notwendigerweise einen Fehler in der Schuldatei, sondern kann auch auf eine zu strenge
	 * Prüfung hinweisen. Soll nur eine Organisationseinheit geprüft werden, so ist
	 * {@link SchuldateiOrganisationseinheitManager#getIssues()} zu verwenden.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public getValidationIssues(): List<SchuldateiIssue> {
		const result: List<SchuldateiIssue> = new ArrayList<SchuldateiIssue>(this._issues);
		const bereitsGeprueft: HashSet<string> = new HashSet<string>();
		for (const oe of this._schuldatei.organisationseinheit) {
			if (bereitsGeprueft.add(oe.schulnummer)) {
				const manager: SchuldateiOrganisationseinheitManager | null = this._mapOrganisationseinheitManagerBySchulnummer.get(oe.schulnummer);
				if (manager !== null) {
					result.addAll(manager.getIssues());
				}
			}
		}
		return result;
	}

	/**
	 * Gibt die Liste aller Organisationseinheiten der Schuldatei zurück.
	 *
	 * @return die Liste aller Organisationseinheiten der Schuldatei
	 */
	public getList(): List<SchuldateiOrganisationseinheit> {
		return this._schuldatei.organisationseinheit;
	}

	/**
	 * Gibt den Manager für die Organisationseinheit mit der übergebenen Schulnummer zurück.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return der Manager für die Organisationseinheit
	 */
	public getOrganisationsheinheitManager(schulnummer: string): SchuldateiOrganisationseinheitManager | null {
		return this._mapOrganisationseinheitManagerBySchulnummer.get(schulnummer);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.utils.SchuldateiManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.utils.SchuldateiManager'].includes(name);
	}

	public static readonly class = new Class<SchuldateiManager>('de.svws_nrw.schulen.v1.utils.SchuldateiManager');

}

export function cast_de_svws_nrw_schulen_v1_utils_SchuldateiManager(obj: unknown): SchuldateiManager {
	return obj as SchuldateiManager;
}
