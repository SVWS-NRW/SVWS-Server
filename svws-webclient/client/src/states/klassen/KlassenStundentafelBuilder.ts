import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";

import type { KlassenKursunterrichtRow, KlassenUnterrichtRow, KlassenUnterrichtSchueler } from "./KlassenUnterrichtsdatenState";

/** Ein Unterricht der Klasse, der als Fach in eine neue Stundentafel übernommen werden kann */
export interface KlassenStundentafelEintrag {
	/** Der eindeutige Schlüssel des Eintrags */
	key: string;
	/** Die ID des Faches */
	idFach: number;
	/** Das Kürzel der allgemeinen Kursart oder null */
	kursartAllg: string | null;
	/** Die Wochenstunden */
	wochenstunden: number;
	/** Die ID der Lehrkraft oder null, falls keine oder keine eindeutige Lehrkraft eingetragen ist */
	idLehrer: number | null;
	/** Gibt an, ob das Fach epochal unterrichtet wird */
	istEpochal: boolean;
	/** Die Gewichtung für den allgemeinbildenden Teil */
	gewichtungAllgemeinbildend: number;
	/** Die zugehörigen Kurse, leer beim Klassenunterricht */
	kurse: KursDaten[];
	/** Die IDs der Schüler der Klasse mit diesem Unterricht */
	idsSchueler: Set<number>;
	/** Gibt an, ob der Eintrag zu Beginn ausgewählt ist */
	istVorausgewaehlt: boolean;
}

/**
 * Ermittelt aus dem Unterricht einer Klasse die Einträge für eine neue Stundentafel. Die E- und G-Zeilen eines Faches werden zu einem
 * Eintrag mit der Kursart DK zusammengefasst, da eine Stundentafel jedes Fach nur einmal enthält.
 */
export class KlassenStundentafelBuilder {

	/** Die Kursarten der Fachleistungsdifferenzierung. E und G werden auch als allgemeine Kursarten verwendet */
	private static readonly KURSARTEN_LEISTUNGSDIFFERENZIERUNG = new Set<string | null>(["E", "G", "DK"]);

	/** Die Zeilen des Klassenunterrichts */
	private readonly klassenunterricht: KlassenUnterrichtRow[];

	/** Die Zeilen des Kursunterrichts */
	private readonly kursunterricht: KlassenKursunterrichtRow[];

	/**
	 * Erzeugt einen neuen Builder.
	 *
	 * @param klassenunterricht   die Zeilen des Klassenunterrichts
	 * @param kursunterricht      die Zeilen des Kursunterrichts
	 */
	public constructor(klassenunterricht: KlassenUnterrichtRow[], kursunterricht: KlassenKursunterrichtRow[]) {
		this.klassenunterricht = klassenunterricht;
		this.kursunterricht = kursunterricht;
	}

	/**
	 * Erstellt die Einträge. Vorausgewählt ist je Fach der Klassenunterricht mit den meisten Schülern.
	 *
	 * @returns die Einträge, sortiert nach dem Fach und darin der Klassenunterricht vor den Kursen
	 */
	public build(): KlassenStundentafelEintrag[] {
		const klassenunterricht = KlassenStundentafelBuilder.mergeLeistungsdifferenzierung(this.klassenunterricht.map(row => KlassenStundentafelBuilder.createByKlassenunterricht(row)));
		const kursunterricht = KlassenStundentafelBuilder.mergeLeistungsdifferenzierung(this.kursunterricht.map(row => KlassenStundentafelBuilder.createByKurs(row)));
		const vorauswahl = new Map<number, KlassenStundentafelEintrag>();
		for (const eintrag of klassenunterricht) {
			const bisher = vorauswahl.get(eintrag.idFach);
			if ((bisher === undefined) || (eintrag.idsSchueler.size > bisher.idsSchueler.size)) {
				vorauswahl.set(eintrag.idFach, eintrag);
			}
		}
		vorauswahl.forEach(eintrag => eintrag.istVorausgewaehlt = true);
		// Die Sortierung ist stabil, daher bleibt innerhalb eines Faches der Klassenunterricht vor den Kursen
		return [...klassenunterricht, ...kursunterricht].sort((a, b) => KlassenStundentafelBuilder.compareFach(a.idFach, b.idFach));
	}

	/**
	 * Vergleicht zwei Fächer nach ihrer Sortierung im Katalog.
	 *
	 * @param idA   die ID des ersten Faches
	 * @param idB   die ID des zweiten Faches
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareFach(idA: number, idB: number): number {
		const faecher = useFaecherState().faecher.byId;
		const [a, b] = [faecher.get(idA), faecher.get(idB)];
		let cmp = (a?.sortierung ?? 0) - (b?.sortierung ?? 0);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = (a?.kuerzel ?? "").localeCompare(b?.kuerzel ?? "", "de-DE");
		return (cmp === 0) ? (idA - idB) : cmp;
	}

	/**
	 * Erstellt den Eintrag zu einer Zeile des Klassenunterrichts. Die speziellen Kursarten E und G bleiben erhalten, auch wenn als allgemeine
	 * Kursart DK gespeichert ist.
	 *
	 * @param row   die Zeile
	 *
	 * @returns der Eintrag
	 */
	private static createByKlassenunterricht(row: KlassenUnterrichtRow): KlassenStundentafelEintrag {
		const leistungen = KlassenStundentafelBuilder.getLeistungen(row.schueler);
		const kursartAllg = ((row.kursart === "E") || (row.kursart === "G")) ? row.kursart
			: KlassenStundentafelBuilder.getMostFrequent(leistungen.map(ld => ld.kursartAllg), null);
		return {
			key: ["KLASSE", row.idFach, row.kursart ?? "", row.idLehrer ?? ""].join("|"),
			idFach: row.idFach,
			kursartAllg: (kursartAllg === "") ? null : kursartAllg,
			wochenstunden: row.wochenstunden,
			idLehrer: row.idLehrer,
			istEpochal: KlassenStundentafelBuilder.getMostFrequent(leistungen.map(ld => ld.istEpochal), false),
			gewichtungAllgemeinbildend: KlassenStundentafelBuilder.getMostFrequent(leistungen.map(ld => ld.gewichtungAllgemeinbildend), 1),
			kurse: [],
			idsSchueler: new Set(row.schueler.map(s => s.schueler.id)),
			istVorausgewaehlt: false,
		};
	}

	/**
	 * Erstellt den Eintrag zu einem Kurs.
	 *
	 * @param row   die Zeile des Kursunterrichts
	 *
	 * @returns der Eintrag
	 */
	private static createByKurs(row: KlassenKursunterrichtRow): KlassenStundentafelEintrag {
		const { kurs } = row;
		return {
			key: `KURS|${kurs.id}`,
			idFach: kurs.idFach,
			kursartAllg: (kurs.kursartAllg === "") ? null : kurs.kursartAllg,
			wochenstunden: Math.max(kurs.wochenstunden, 0),
			idLehrer: kurs.idLehrer,
			istEpochal: kurs.istEpochalunterricht,
			gewichtungAllgemeinbildend: KlassenStundentafelBuilder.getMostFrequent(
				KlassenStundentafelBuilder.getLeistungen(row.schueler).map(ld => ld.gewichtungAllgemeinbildend), 1),
			kurse: [kurs],
			idsSchueler: new Set(row.schueler.map(s => s.schueler.id)),
			istVorausgewaehlt: false,
		};
	}

	/**
	 * Fasst die Einträge eines Faches mit den Kursarten E, G und DK zusammen, wenn sowohl E als auch G vorkommt. Die übrigen Angaben stammen
	 * aus dem Eintrag mit den meisten Schülern, die Lehrkraft entfällt, wenn sie nicht eindeutig ist.
	 *
	 * @param eintraege   die Einträge des Klassen- oder des Kursunterrichts
	 *
	 * @returns die Einträge, in denen E und G zusammengefasst sind
	 */
	private static mergeLeistungsdifferenzierung(eintraege: KlassenStundentafelEintrag[]): KlassenStundentafelEintrag[] {
		const result: KlassenStundentafelEintrag[] = [];
		const zusammengefasst = new Set<number>();
		for (const eintrag of eintraege) {
			const gruppe = eintraege.filter(e => (e.idFach === eintrag.idFach) && KlassenStundentafelBuilder.KURSARTEN_LEISTUNGSDIFFERENZIERUNG.has(e.kursartAllg));
			if (!gruppe.includes(eintrag) || !gruppe.some(e => e.kursartAllg === "E") || !gruppe.some(e => e.kursartAllg === "G")) {
				result.push(eintrag);
				continue;
			}
			if (zusammengefasst.has(eintrag.idFach)) {
				continue;
			}
			zusammengefasst.add(eintrag.idFach);
			const [groesster] = [...gruppe].sort((a, b) => b.idsSchueler.size - a.idsSchueler.size);
			result.push({
				...groesster,
				key: gruppe.map(e => e.key).join("+"),
				kursartAllg: "DK",
				wochenstunden: Math.max(...gruppe.map(e => e.wochenstunden)),
				idLehrer: gruppe.every(e => e.idLehrer === groesster.idLehrer) ? groesster.idLehrer : null,
				kurse: gruppe.flatMap(e => e.kurse),
				idsSchueler: new Set(gruppe.flatMap(e => [...e.idsSchueler])),
			});
		}
		return result;
	}

	private static getLeistungen(schueler: KlassenUnterrichtSchueler[]): KlassenUnterrichtLeistungsdaten[] {
		return schueler.map(s => s.leistungsdaten).filter(ld => ld !== null);
	}

	/**
	 * Gibt den häufigsten Wert zurück, da die Angaben je Schüler gespeichert sind und voneinander abweichen können.
	 *
	 * @param werte      die Werte
	 * @param standard   der Wert, falls keine Werte vorhanden sind
	 *
	 * @returns der häufigste Wert, bei gleicher Häufigkeit der erste
	 */
	private static getMostFrequent<T>(werte: T[], standard: T): T {
		const anzahlen = new Map<T, number>();
		werte.forEach(wert => anzahlen.set(wert, (anzahlen.get(wert) ?? 0) + 1));
		let result = standard;
		let anzahl = 0;
		for (const [wert, n] of anzahlen) {
			if (n > anzahl) {
				[result, anzahl] = [wert, n];
			}
		}
		return result;
	}

}
