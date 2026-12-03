import { JavaEnum } from '../../../java/lang/JavaEnum';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';

export class FilterLogicalOperator extends JavaEnum<FilterLogicalOperator> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<FilterLogicalOperator> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, FilterLogicalOperator> = new Map<string, FilterLogicalOperator>();

	/**
	 * Alle Bedingungen und Untergruppen müssen erfüllt sein
	 */
	public static readonly AND: FilterLogicalOperator = new FilterLogicalOperator("AND", 0, "and");

	/**
	 * Mindestens eine Bedingung oder Untergruppe muss erfüllt sein
	 */
	public static readonly OR: FilterLogicalOperator = new FilterLogicalOperator("OR", 1, "or");

	private readonly key: string;

	/**
	 * Erzeugt eine neue Verknüpfung für die Aufzählung.
	 *
	 * @param key Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	private constructor(name: string, ordinal: number, key: string) {
		super(name, ordinal);
		FilterLogicalOperator.all_values_by_ordinal.push(this);
		FilterLogicalOperator.all_values_by_name.set(name, this);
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
	public static getByKey(key: string | null): FilterLogicalOperator | null {
		for (const operator of this.values()) {
			if (JavaString.equalsIgnoreCase(operator.key, key)) {
				return operator;
			}
		}
		return null;
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<FilterLogicalOperator> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): FilterLogicalOperator | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.types.filter.FilterLogicalOperator';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.types.filter.FilterLogicalOperator', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<FilterLogicalOperator>('de.svws_nrw.core.types.filter.FilterLogicalOperator');

}

export function cast_de_svws_nrw_core_types_filter_FilterLogicalOperator(obj: unknown): FilterLogicalOperator {
	return obj as FilterLogicalOperator;
}
