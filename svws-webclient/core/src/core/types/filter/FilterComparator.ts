import { JavaEnum } from '../../../java/lang/JavaEnum';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';

export class FilterComparator extends JavaEnum<FilterComparator> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<FilterComparator> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, FilterComparator> = new Map<string, FilterComparator>();

	/**
	 * Der Wert ist gleich dem angegebenen Wert
	 */
	public static readonly EQUALS: FilterComparator = new FilterComparator("EQUALS", 0, "equals");

	/**
	 * Der Wert ist ungleich dem angegebenen Wert
	 */
	public static readonly NOT_EQUALS: FilterComparator = new FilterComparator("NOT_EQUALS", 1, "not_equals");

	/**
	 * Der Wert ist in der Liste der angegebenen Werte enthalten
	 */
	public static readonly IN: FilterComparator = new FilterComparator("IN", 2, "in");

	/**
	 * Der Wert ist nicht in der Liste der angegebenen Werte enthalten
	 */
	public static readonly NOT_IN: FilterComparator = new FilterComparator("NOT_IN", 3, "not_in");

	/**
	 * Der Wert ist kleiner als der angegebene Wert
	 */
	public static readonly LESS_THAN: FilterComparator = new FilterComparator("LESS_THAN", 4, "less_than");

	/**
	 * Der Wert ist größer als der angegebene Wert
	 */
	public static readonly GREATER_THAN: FilterComparator = new FilterComparator("GREATER_THAN", 5, "greater_than");

	/**
	 * Der Wert liegt zwischen den beiden angegebenen Werten, wobei die Grenzen eingeschlossen sind
	 */
	public static readonly BETWEEN: FilterComparator = new FilterComparator("BETWEEN", 6, "between");

	/**
	 * Es ist kein Wert vorhanden
	 */
	public static readonly IS_NULL: FilterComparator = new FilterComparator("IS_NULL", 7, "is_null");

	/**
	 * Es ist ein Wert vorhanden
	 */
	public static readonly IS_NOT_NULL: FilterComparator = new FilterComparator("IS_NOT_NULL", 8, "is_not_null");

	/**
	 * Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	private readonly key: string;

	/**
	 * Erzeugt einen neuen Vergleichsoperator für die Aufzählung.
	 *
	 * @param key Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	private constructor(name: string, ordinal: number, key: string) {
		super(name, ordinal);
		FilterComparator.all_values_by_ordinal.push(this);
		FilterComparator.all_values_by_name.set(name, this);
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
	 * Liefert den Vergleichsoperator zu dem übergebenen Schlüssel zurück. Der Vergleich erfolgt ohne Beachtung der Groß- und Kleinschreibung.
	 *
	 * @param key der Schlüssel des Vergleichsoperators
	 *
	 * @return der Vergleichsoperator oder {@code null}, wenn es zu dem Schlüssel keinen Vergleichsoperator gibt
	 */
	public static getByKey(key: string | null): FilterComparator | null {
		for (const comparator of this.values()) {
			if (JavaString.equalsIgnoreCase(comparator.key, key)) {
				return comparator;
			}
		}
		return null;
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<FilterComparator> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): FilterComparator | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.types.filter.FilterComparator';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.types.filter.FilterComparator', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<FilterComparator>('de.svws_nrw.core.types.filter.FilterComparator');

}

export function cast_de_svws_nrw_core_types_filter_FilterComparator(obj: unknown): FilterComparator {
	return obj as FilterComparator;
}
