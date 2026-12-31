import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Sek1AbschlussFaecherGruppe, cast_de_svws_nrw_core_abschluss_sek1_Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';

export class Sek1AbschlussFaecherGruppen extends JavaObject {

	/**
	 * Fächergruppe 1
	 */
	public readonly fg1: Sek1AbschlussFaecherGruppe;

	/**
	 * Fächergruppe 2 - die übrigen Fächer
	 */
	public readonly fg2: Sek1AbschlussFaecherGruppe;


	/**
	 * Erzeugt die beiden Fächergruppen.
	 *
	 * @param faecher       die Abschlussfächer
	 * @param kuerzelFG1    die Kürzel der Fächer der Fächergruppe 1, alle anderen Fächer gehören zur Fächergruppe 2
	 */
	public constructor(faecher: List<AbschlussFach>, kuerzelFG1: List<string>) {
		super();
		this.fg1 = new Sek1AbschlussFaecherGruppe(faecher, kuerzelFG1, null);
		this.fg2 = new Sek1AbschlussFaecherGruppe(faecher, null, kuerzelFG1);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppen';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppen'].includes(name);
	}

	public static readonly class = new Class<Sek1AbschlussFaecherGruppen>('de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppen');

}

export function cast_de_svws_nrw_core_abschluss_sek1_Sek1AbschlussFaecherGruppen(obj: unknown): Sek1AbschlussFaecherGruppen {
	return obj as Sek1AbschlussFaecherGruppen;
}
