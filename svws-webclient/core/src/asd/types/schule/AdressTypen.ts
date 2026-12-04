import { JavaEnum } from '../../../java/lang/JavaEnum';
import { AdressTypenKatalogEintrag } from '../../../asd/data/schule/AdressTypenKatalogEintrag';
import { CoreTypeDataManager } from '../../../asd/utils/CoreTypeDataManager';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import type { CoreType } from '../../../asd/types/CoreType';
import { de_svws_nrw_asd_types_CoreType_getManager, de_svws_nrw_asd_types_CoreType_daten, de_svws_nrw_asd_types_CoreType_id, de_svws_nrw_asd_types_CoreType_statistikId, de_svws_nrw_asd_types_CoreType_historie } from '../../../asd/types/CoreType';

export class AdressTypen extends JavaEnum<AdressTypen> implements CoreType<AdressTypenKatalogEintrag, AdressTypen> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<AdressTypen> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, AdressTypen> = new Map<string, AdressTypen>();

	/**
	 * Schulbetrieb
	 */
	public static readonly SCHULBETRIEB: AdressTypen = new AdressTypen("SCHULBETRIEB", 0);

	/**
	 * Verwaltungssitz ohne Schulbetrieb
	 */
	public static readonly VERWALTUNGSSITZ_OHNE_SCHULBETRIEB: AdressTypen = new AdressTypen("VERWALTUNGSSITZ_OHNE_SCHULBETRIEB", 1);

	/**
	 * sonstige Adresse
	 */
	public static readonly SONSTIGE_ADRESSE: AdressTypen = new AdressTypen("SONSTIGE_ADRESSE", 2);

	/**
	 * außerschulischer Lernort
	 */
	public static readonly AUSSERSCHULISCHER_LERNORT: AdressTypen = new AdressTypen("AUSSERSCHULISCHER_LERNORT", 3);

	private constructor(name: string, ordinal: number) {
		super(name, ordinal);
		AdressTypen.all_values_by_ordinal.push(this);
		AdressTypen.all_values_by_name.set(name, this);
	}

	/**
	 * Initialisiert den Core-Type mit dem angegebenen Manager.
	 *
	 * @param manager   der Manager für die Daten des Core-Types
	 */
	public static init(manager: CoreTypeDataManager<AdressTypenKatalogEintrag, AdressTypen>): void {
		CoreTypeDataManager.putManager(AdressTypen.class, manager);
	}

	/**
	 * Gibt den Daten-Manager für den Zugriff auf die Core-Type-Daten zurück, sofern dieser initialisiert wurde.
	 *
	 * @return der Daten-Manager
	 */
	public static data(): CoreTypeDataManager<AdressTypenKatalogEintrag, AdressTypen> {
		return CoreTypeDataManager.getManager(AdressTypen.class);
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<AdressTypen> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): AdressTypen | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	public getManager(): CoreTypeDataManager<AdressTypenKatalogEintrag, AdressTypen> {
		return de_svws_nrw_asd_types_CoreType_getManager(this);
	}

	public daten(schuljahr: number): AdressTypenKatalogEintrag | null {
		return de_svws_nrw_asd_types_CoreType_daten(this, schuljahr);
	}

	public id(schuljahr: number): number | null {
		return de_svws_nrw_asd_types_CoreType_id(this, schuljahr);
	}

	public statistikId(): string | null {
		return de_svws_nrw_asd_types_CoreType_statistikId(this);
	}

	public historie(): List<AdressTypenKatalogEintrag> {
		return de_svws_nrw_asd_types_CoreType_historie(this);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.types.schule.AdressTypen';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.types.schule.AdressTypen', 'de.svws_nrw.asd.types.CoreType', 'java.lang.Comparable', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<AdressTypen>('de.svws_nrw.asd.types.schule.AdressTypen');

}

export function cast_de_svws_nrw_asd_types_schule_AdressTypen(obj: unknown): AdressTypen {
	return obj as AdressTypen;
}
