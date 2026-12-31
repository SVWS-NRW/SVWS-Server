import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { StringBuilder } from '../../../java/lang/StringBuilder';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import type { Predicate } from '../../../java/util/function/Predicate';

export class Sek1AbschlussFaecherGruppe extends JavaObject {

	/**
	 * Eine Liste mit allen Fächern dieser Fächergruppe
	 */
	private readonly faecher: List<AbschlussFach> = new ArrayList<AbschlussFach>();


	/**
	 * Erzeugt eine Fächergruppe aus den angegebenen Fächern und den vorgegebenen Kriterien. Die Fächer werden dabei kopiert.
	 *
	 * @param faecherAlle       eine Liste aller vorhandenen Leistungen
	 * @param faecherNutzen     nur die gelisteten Fächer nutzen, null bedeutet grundsätzlich alle Fächer nutzen (außer den gefilterten)
	 * @param faecherFiltern    null bedeutet keinen Filter verwenden, ansonsten werden die gelisteten Fächer gefiltert
	 */
	public constructor(faecherAlle: List<AbschlussFach>, faecherNutzen: List<string> | null, faecherFiltern: List<string> | null) {
		super();
		for (const fach of faecherAlle) {
			if ((faecherFiltern !== null) && faecherFiltern.contains(fach.kuerzel)) {
				continue;
			}
			if ((faecherNutzen !== null) && !faecherNutzen.contains(fach.kuerzel)) {
				continue;
			}
			this.faecher.add(Sek1AbschlussManager.kopiere(fach, fach.note));
		}
	}

	/**
	 * Entfernt alle Fächer aus der Fächergruppe, die dem übergebenen Filter entsprechen.
	 *
	 * @param filter   die Funktion, um die zu entfernenden Fächer zu bestimmen
	 *
	 * @return die Liste der tatsächlich entfernten Fächer
	 */
	public entferneFaecher(filter: Predicate<AbschlussFach>): List<AbschlussFach> {
		const selected: List<AbschlussFach> = this.getFaecher(filter);
		this.faecher.removeAll(selected);
		return selected;
	}

	/**
	 * Bestimmt das erste Fach, welches dem übergebenen Filter entspricht.
	 *
	 * @param filter   die Funktion, die das Kriterium für das gesuchte Fach angibt.
	 *
	 * @return das Fach, sofern eines gefunden wurde, ansonsten null
	 */
	public getFach(filter: Predicate<AbschlussFach>): AbschlussFach | null {
		for (const fach of this.faecher) {
			if (filter.test(fach)) {
				return fach;
			}
		}
		return null;
	}

	/**
	 * Bestimmt alle Fächer, welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return eine Liste der Fächer, die dem Filterkriterium entsprechen
	 */
	public getFaecher(filter: Predicate<AbschlussFach>): List<AbschlussFach> {
		const result: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of this.faecher) {
			if (filter.test(fach)) {
				result.add(fach);
			}
		}
		return result;
	}

	/**
	 * Gibt die Anzahl der Fächer zurück, welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return die Anzahl der Fächer
	 */
	public getFaecherAnzahl(filter: Predicate<AbschlussFach>): number {
		return this.getFaecher(filter).size();
	}

	/**
	 * Erstellt eine Zeichenkette mit einer Komma-separierten Liste der Kürzel aller Fächer,
	 * welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return die Zeichenkette mit einer Komma-separierten Liste der Fächerkürzel
	 */
	public getKuerzelListe(filter: Predicate<AbschlussFach>): string {
		const sb: StringBuilder = new StringBuilder();
		for (const fach of this.getFaecher(filter)) {
			if (!sb.isEmpty()) {
				sb.append(", ");
			}
			sb.append(Sek1AbschlussManager.getKuerzelLog(fach));
		}
		return sb.toString();
	}

	/**
	 * Gibt eine Komma-separierte Liste der Fächer mit ihren Noten aus.
	 */
	public toString(): string {
		const sb: StringBuilder = new StringBuilder();
		for (const fach of this.faecher) {
			if (!sb.isEmpty()) {
				sb.append(", ");
			}
			sb.append(Sek1AbschlussManager.getKuerzelLog(fach) + ": " + fach.note);
		}
		return sb.toString();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppe';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppe'].includes(name);
	}

	public static readonly class = new Class<Sek1AbschlussFaecherGruppe>('de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppe');

}

export function cast_de_svws_nrw_core_abschluss_sek1_Sek1AbschlussFaecherGruppe(obj: unknown): Sek1AbschlussFaecherGruppe {
	return obj as Sek1AbschlussFaecherGruppe;
}
