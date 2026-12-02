import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination extends Validator {

	/**
	 * Geburtsland
	 */
	private readonly idGeburtsland: Supplier<number | null>;

	/**
	 * geburtslandMutter
	 */
	private readonly idGeburtslandMutter: Supplier<number | null>;

	/**
	 * geburtslandVater
	 */
	private readonly idGeburtslandVater: Supplier<number | null>;

	/**
	 * verkehrssprache
	 */
	private readonly idVerkehrsspracheFamilie: Supplier<number | null>;

	/**
	 * hat Migrationshintergrund
	 */
	private readonly hatMigrationshintergrund: Supplier<boolean | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGeburtsland               die idGeburtsland
	 * @param idGeburtslandMutter         die idGeburtslandM der Mutter
	 * @param idGeburtslandVater          die idGeburtslandM des Vaters
	 * @param idVerkehrsspracheFamilie    die idVerkehrssprache der Familie
	 * @param hatMigrationshintergrund    Migrationshintergrund vorhanden
	 * @param kontext                     der Kontext des Validators
	 */
	public constructor(idGeburtsland: Supplier<number | null>, idGeburtslandMutter: Supplier<number | null>, idGeburtslandVater: Supplier<number | null>, idVerkehrsspracheFamilie: Supplier<number | null>, hatMigrationshintergrund: Supplier<boolean | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.idGeburtsland = idGeburtsland;
		this.idGeburtslandMutter = idGeburtslandMutter;
		this.idGeburtslandVater = idGeburtslandVater;
		this.idVerkehrsspracheFamilie = idVerkehrsspracheFamilie;
		this.hatMigrationshintergrund = hatMigrationshintergrund;
	}

	protected pruefe(): boolean {
		const hatMigrationshintergrundZwisch: boolean | null = this.hatMigrationshintergrund.get();
		const hatMigrationshintergrundBoolean: boolean = hatMigrationshintergrundZwisch === null ? false : hatMigrationshintergrundZwisch;
		if (hatMigrationshintergrundBoolean && this.idGeburtsland.get() === null && this.idGeburtslandMutter.get() === null && this.idGeburtslandVater.get() === null && this.idVerkehrsspracheFamilie.get() === null) {
			this.addFehler(0, "Migrationshintergrund des Schülers: Wenn ein Migrationshintergrund vorhanden ist, dürfen die Felder 'Geburtsland', 'Geburtsland Mutter', 'Geburtsland Vater' und 'Verkehrssprache' nicht allesamt leer sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination>('de.svws_nrw.asd.validate.schueler.ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(obj: unknown): ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination {
	return obj as ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination;
}
