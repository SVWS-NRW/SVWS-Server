import { JavaEnum } from '../../../java/lang/JavaEnum';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';

export class FilterLogic extends JavaEnum<FilterLogic> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<FilterLogic> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, FilterLogic> = new Map<string, FilterLogic>();

	/**
	 * Alle Bedingungen und Untergruppen müssen erfüllt sein
	 */
	public static readonly AND: FilterLogic = new FilterLogic("AND", 0, "and");

	/**
	 * Mindestens eine Bedingung oder Untergruppe muss erfüllt sein
	 */
	public static readonly OR: FilterLogic = new FilterLogic("OR", 1, "or");

	/**
	 * Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	private readonly key: string;

	/**
	 * Erzeugt eine neue Verknüpfung für die Aufzählung.
	 *
	 * @param key Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	private constructor(name: string, ordinal: number, key: string) {
		super(name, ordinal);
		FilterLogic.all_values_by_ordinal.push(this);
		FilterLogic.all_values_by_name.set(name, this);
		this.key = key;
	}

	/**
	 * Liefert den Schlüssel zurück.
	 *
	 * @return Schlüssel
	 */
	public getKey(): string {
		return this.key;
	}

	/**
	 * Liefert die Verknüpfung zu dem übergebenen Schlüssel zurück. Der Vergleich erfolgt ohne Beachtung der Groß- und Kleinschreibung.
	 *
	 * @param key der Schlüssel der Verknüpfung
	 *
	 * @return die Verknüpfung oder {@code null}, wenn es zu dem Schlüssel keine Verknüpfung gibt
	 */
	public static getByKey(key: string | null): FilterLogic | null {
		for (const logic of this.values()) {
			if (JavaString.equalsIgnoreCase(logic.key, key)) {
				return logic;
			}
		}
		return null;
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<FilterLogic> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): FilterLogic | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.types.filter.FilterLogic';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.types.filter.FilterLogic', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<FilterLogic>('de.svws_nrw.core.types.filter.FilterLogic');

}

export function cast_de_svws_nrw_core_types_filter_FilterLogic(obj: unknown): FilterLogic {
	return obj as FilterLogic;
}
