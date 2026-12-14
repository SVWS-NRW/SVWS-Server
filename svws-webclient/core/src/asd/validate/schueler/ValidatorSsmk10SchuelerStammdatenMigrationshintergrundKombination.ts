import { NationalitaetenKatalogEintrag } from '../../../asd/data/schule/NationalitaetenKatalogEintrag';
import { Nationalitaeten } from '../../../asd/types/schule/Nationalitaeten';
import { Verkehrssprache } from '../../../asd/types/schule/Verkehrssprache';
import { VerkehrsspracheKatalogEintrag } from '../../../asd/data/schule/VerkehrsspracheKatalogEintrag';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination extends Validator {

	/**
	 * Geburtsland
	 */
	private readonly _idGeburtsland: Supplier<number | null>;

	/**
	 * geburtslandMutter
	 */
	private readonly _idGeburtslandMutter: Supplier<number | null>;

	/**
	 * geburtslandVater
	 */
	private readonly _idGeburtslandVater: Supplier<number | null>;

	/**
	 * verkehrssprache
	 */
	private readonly _idVerkehrsspracheFamilie: Supplier<number | null>;

	/**
	 * hat Migrationshintergrund
	 */
	private readonly _hatMigrationshintergrund: Supplier<boolean | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGeburtsland             die ID des Geburtslandes
	 * @param idGeburtslandMutter       die ID des Geburtslandes der Mutter
	 * @param idGeburtslandVater        die ID des Geburtslandes des Vaters
	 * @param idVerkehrsspracheFamilie  die Verkehrssprache der Familie
	 * @param hatMigrationshintergrund  Gibt an, ob ein Migrationshintergrund vorhanden ist
	 * @param kontext                   der Kontext des Validators
	 */
	public constructor(idGeburtsland: Supplier<number | null>, idGeburtslandMutter: Supplier<number | null>, idGeburtslandVater: Supplier<number | null>, idVerkehrsspracheFamilie: Supplier<number | null>, hatMigrationshintergrund: Supplier<boolean | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idGeburtsland = idGeburtsland;
		this._idGeburtslandMutter = idGeburtslandMutter;
		this._idGeburtslandVater = idGeburtslandVater;
		this._idVerkehrsspracheFamilie = idVerkehrsspracheFamilie;
		this._hatMigrationshintergrund = hatMigrationshintergrund;
	}

	protected pruefe(): boolean {
		const hatMigrationshintergrundZwisch: boolean | null = this._hatMigrationshintergrund.get();
		const hatMigrationshintergrund: boolean = hatMigrationshintergrundZwisch === null ? false : hatMigrationshintergrundZwisch;
		let geburtsland: string;
		let nationalitaetEintrag: NationalitaetenKatalogEintrag | null = Nationalitaeten.data().getEintragByID(this._idGeburtsland.get());
		if (nationalitaetEintrag !== null) {
			geburtsland = nationalitaetEintrag.kuerzel;
		} else {
			geburtsland = "DEU";
		}
		let geburtslandMutter: string;
		nationalitaetEintrag = Nationalitaeten.data().getEintragByID(this._idGeburtslandMutter.get());
		if (nationalitaetEintrag !== null) {
			geburtslandMutter = nationalitaetEintrag.kuerzel;
		} else {
			geburtslandMutter = "DEU";
		}
		let geburtslandVater: string;
		nationalitaetEintrag = Nationalitaeten.data().getEintragByID(this._idGeburtslandVater.get());
		if (nationalitaetEintrag !== null) {
			geburtslandVater = nationalitaetEintrag.kuerzel;
		} else {
			geburtslandVater = "DEU";
		}
		let verkehrsspracheFamilie: string;
		let verkehrsspracheEintrag: VerkehrsspracheKatalogEintrag | null = Verkehrssprache.data().getEintragByID(this._idVerkehrsspracheFamilie.get());
		if (verkehrsspracheEintrag !== null) {
			verkehrsspracheFamilie = verkehrsspracheEintrag.kuerzel;
		} else {
			verkehrsspracheFamilie = "de";
		}
		if (hatMigrationshintergrund) {
			if (JavaString.equalsIgnoreCase("DEU", geburtsland) && JavaString.equalsIgnoreCase("DEU", geburtslandMutter) && JavaString.equalsIgnoreCase("DEU", geburtslandVater) && JavaString.equalsIgnoreCase("de", verkehrsspracheFamilie)) {
				this.addFehler(0, "Migrationshintergrund des Schülers: Wenn ein Migrationshintergrund vorhanden ist, dürfen die Felder 'Geburtsland', 'Geburtsland Mutter', 'Geburtsland Vater' und 'Verkehrssprache' nicht allesamt mit Deutschland bzw. Deutsch belegt sein.");
				return false;
			}
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schueler.ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination>('de.svws_nrw.asd.validate.schueler.ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination(obj: unknown): ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination {
	return obj as ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination;
}
