import { JavaObject } from '../../../../java/lang/JavaObject';
import { JavaInteger } from '../../../../java/lang/JavaInteger';
import { IllegalStateException } from '../../../../java/lang/IllegalStateException';
import { StundentafelFach } from '../../../../core/data/jahrgang/StundentafelFach';
import { JavaLong } from '../../../../java/lang/JavaLong';
import { ArrayList } from '../../../../java/util/ArrayList';
import type { List } from '../../../../java/util/List';
import { Class } from '../../../../java/lang/Class';
import type { Comparator } from '../../../../java/util/Comparator';
import { Stundentafel } from '../../../../core/data/jahrgang/Stundentafel';

export class StundentafelUtils extends JavaObject {

	/**
	 * Ein Default-Comparator für den Vergleich von Stundentafeln nach der Sortierung und der ID.
	 */
	public static readonly comparator: Comparator<Stundentafel> = { compare: (a: Stundentafel, b: Stundentafel) => {
		const cmp: number = JavaInteger.compare(a.sortierung, b.sortierung);
		return (cmp === 0) ? JavaLong.compare(a.id, b.id) : cmp;
	} };

	/**
	 * Ein Default-Comparator für den Vergleich der Fächer einer Stundentafel nach der Sortierung und der ID.
	 */
	public static readonly comparatorFach: Comparator<StundentafelFach> = { compare: (a: StundentafelFach, b: StundentafelFach) => {
		const cmp: number = JavaInteger.compare(a.sortierung, b.sortierung);
		return (cmp === 0) ? JavaLong.compare(a.id, b.id) : cmp;
	} };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Gibt den Anzeigetext der Stundentafel zurück, bei allgemeinen Stundentafeln ohne Jahrgang mit dem Zusatz „(allgemein)“.
	 *
	 * @param stundentafel   die Stundentafel
	 *
	 * @return der Anzeigetext
	 */
	public static getText(stundentafel: Stundentafel): string {
		return (stundentafel.idJahrgang === null) ? (stundentafel.bezeichnung + " (allgemein)") : stundentafel.bezeichnung;
	}

	/**
	 * Gibt die sichtbaren Stundentafeln zurück, die zu dem Jahrgang, der Schulgliederung und der Fachklasse passen: zuerst die
	 * Stundentafeln des Jahrgangs, danach die allgemeinen Stundentafeln ohne Jahrgang, jeweils sortiert. Eine Stundentafel des
	 * Jahrgangs passt, wenn ihre Fachklasse leer ist oder übereinstimmt. Eine allgemeine Stundentafel passt, wenn Schulgliederung
	 * und Fachklasse jeweils leer sind oder übereinstimmen.
	 *
	 * @param stundentafeln       die Stundentafeln, aus denen ausgewählt wird
	 * @param idJahrgang          die ID des Jahrgangs oder null
	 * @param idSchulgliederung   die ID der Schulgliederung oder null
	 * @param idFachklasse        die ID der Fachklasse oder null
	 *
	 * @return die passenden Stundentafeln
	 */
	public static getMatchingStundentafeln(stundentafeln: List<Stundentafel>, idJahrgang: number | null, idSchulgliederung: number | null, idFachklasse: number | null): List<Stundentafel> {
		const ofJahrgang: List<Stundentafel> = new ArrayList<Stundentafel>();
		const allgemein: List<Stundentafel> = new ArrayList<Stundentafel>();
		for (const stundentafel of stundentafeln) {
			if (!stundentafel.istSichtbar || !StundentafelUtils.isEmptyOrEqual(stundentafel.idFachklasse, idFachklasse)) {
				continue;
			}
			if (stundentafel.idJahrgang === null) {
				if (StundentafelUtils.isEmptyOrEqual(stundentafel.idSchulgliederung, idSchulgliederung)) {
					allgemein.add(stundentafel);
				}
			} else
				if ((idJahrgang !== null) && JavaObject.equalsTranspiler(stundentafel.idJahrgang, (idJahrgang))) {
					ofJahrgang.add(stundentafel);
				}
		}
		ofJahrgang.sort(StundentafelUtils.comparator);
		allgemein.sort(StundentafelUtils.comparator);
		ofJahrgang.addAll(allgemein);
		return ofJahrgang;
	}

	/**
	 * Gibt die sichtbaren Fächer der Stundentafel sortiert zurück, d.h. die Fächer, die bei einer Zuweisung übernommen werden.
	 *
	 * @param stundentafel   die Stundentafel
	 *
	 * @return die sichtbaren Fächer
	 */
	public static getVisibleFaecher(stundentafel: Stundentafel): List<StundentafelFach> {
		const result: List<StundentafelFach> = new ArrayList<StundentafelFach>();
		for (const fach of stundentafel.faecher) {
			if (fach.istSichtbar) {
				result.add(fach);
			}
		}
		result.sort(StundentafelUtils.comparatorFach);
		return result;
	}

	/**
	 * Prüft, ob der Wert leer ist oder mit der ID übereinstimmt.
	 *
	 * @param value   der Wert der Stundentafel
	 * @param id      die ID, mit der verglichen wird
	 *
	 * @return true, wenn der Wert leer ist oder übereinstimmt
	 */
	private static isEmptyOrEqual(value: number | null, id: number | null): boolean {
		return (value === null) || JavaObject.equalsTranspiler(value, (id));
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.kataloge.jahrgaenge.StundentafelUtils';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.kataloge.jahrgaenge.StundentafelUtils'].includes(name);
	}

	public static readonly class = new Class<StundentafelUtils>('de.svws_nrw.core.utils.kataloge.jahrgaenge.StundentafelUtils');

}

export function cast_de_svws_nrw_core_utils_kataloge_jahrgaenge_StundentafelUtils(obj: unknown): StundentafelUtils {
	return obj as StundentafelUtils;
}
