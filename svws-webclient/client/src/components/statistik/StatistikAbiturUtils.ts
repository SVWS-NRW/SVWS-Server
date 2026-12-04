import type { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
import type { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";
import { Fach } from "@core/asd/types/fach/Fach";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

/** Die Summen der Abiturienten nach ihrem Status */
export interface AbiturSummen {
	zugelassen: number;
	bestanden: number;
	zurueckgetreten: number;
}

/** Eine Zeile der Matrix mit der Häufigkeit eines Abiturfachs */
export interface AbiturFachZeile {
	kuerzel: string;
	text: string;
	lk: number;
	ab3: number;
	ab4: number;
	ab5: number;
	gesamt: number;
}

/** Die Matrix mit der Häufigkeit der Abiturfächer */
export interface AbiturFaecherMatrix {
	/** Gibt an, ob mindestens ein Schüler ein fünftes Abiturfach hat */
	mitAB5: boolean;
	zeilen: AbiturFachZeile[];
}

/** Die Häufigkeit einer Abiturnote, null steht für Schüler ohne Note */
export interface AbiturNoteHaeufigkeit {
	note: string | null;
	anzahl: number;
}

/**
 * Gibt die Schüler der Statistik zurück, für die Abiturfächer vorliegen.
 *
 * @param statistik   die Statistikdaten
 *
 * @returns die Liste der Abiturienten
 */
export function getAbiturienten(statistik: StatistikGesamt): SchuelerStatistikGesamt[] {
	const result: SchuelerStatistikGesamt[] = [];
	for (const schueler of statistik.schueler) {
		if ((schueler.abitur !== null) && !schueler.abitur.abifach.isEmpty()) {
			result.push(schueler);
		}
	}
	return result;
}

/**
 * Bestimmt die Anzahl der zugelassenen, bestandenen und zurückgetretenen Abiturienten.
 *
 * @param abiturienten   die Abiturienten
 *
 * @returns die Summen
 */
export function getAbiturSummen(abiturienten: SchuelerStatistikGesamt[]): AbiturSummen {
	const summen: AbiturSummen = { zugelassen: 0, bestanden: 0, zurueckgetreten: 0 };
	for (const schueler of abiturienten) {
		if (schueler.abitur === null) {
			continue;
		}
		if (schueler.abitur.istZugelassen) {
			summen.zugelassen++;
		}
		if (schueler.abitur.hatBestanden) {
			summen.bestanden++;
		}
		if (schueler.abitur.istZurueckgetreten) {
			summen.zurueckgetreten++;
		}
	}
	return summen;
}

/**
 * Bestimmt die Häufigkeit der Abiturfächer. Die ersten beiden Abiturfächer sind die Leistungskurse,
 * die weiteren die Abiturfächer 3 bis 5. Die Fächer sind nach dem Core-Type Fach sortiert,
 * diesem unbekannte Kürzel stehen am Ende. Die Fachbezeichnung ist die des Schuljahres der Statistik.
 *
 * @param abiturienten   die Abiturienten
 * @param schuljahr      das Schuljahr der Statistik
 *
 * @returns die Matrix der Abiturfächer
 */
export function getAbiturFaecherMatrix(abiturienten: SchuelerStatistikGesamt[], schuljahr: number): AbiturFaecherMatrix {
	const mapZeilen = new Map<string, AbiturFachZeile>();
	let mitAB5 = false;
	for (const schueler of abiturienten) {
		if (schueler.abitur === null) {
			continue;
		}
		for (let i = 0; i < schueler.abitur.abifach.size(); i++) {
			const kuerzel = schueler.abitur.abifach.get(i);
			let zeile = mapZeilen.get(kuerzel);
			if (zeile === undefined) {
				const fach = Fach.data().getWertByKuerzel(kuerzel);
				const text = (fach === null) ? "unbekanntes Fach" : (fach.daten(schuljahr)?.text ?? fach.historie().getLast().text);
				zeile = { kuerzel, text, lk: 0, ab3: 0, ab4: 0, ab5: 0, gesamt: 0 };
				mapZeilen.set(kuerzel, zeile);
			}
			if (i < 2) {
				zeile.lk++;
			} else if (i === 2) {
				zeile.ab3++;
			} else if (i === 3) {
				zeile.ab4++;
			} else {
				zeile.ab5++;
				mitAB5 = true;
			}
			zeile.gesamt++;
		}
	}
	const zeilen = [...mapZeilen.values()].sort((a, b) => {
		const fachA = Fach.data().getWertByKuerzel(a.kuerzel);
		const fachB = Fach.data().getWertByKuerzel(b.kuerzel);
		if ((fachA !== null) && (fachB !== null)) {
			return fachA.ordinal() - fachB.ordinal();
		}
		if ((fachA === null) && (fachB === null)) {
			return a.kuerzel.localeCompare(b.kuerzel, "de-DE");
		}
		return (fachA === null) ? 1 : -1;
	});
	return { mitAB5, zeilen };
}

/**
 * Gibt die Abiturnote des Schülers zurück. Eine leere Note wird wie eine fehlende Note behandelt.
 *
 * @param schueler   der Schüler
 *
 * @returns die Abiturnote oder null, wenn keine Note vorliegt
 */
export function getAbiturNote(schueler: SchuelerStatistikGesamt): string | null {
	const note = schueler.abitur?.note ?? null;
	return ((note === null) || (note.trim() === "")) ? null : note;
}

/**
 * Bestimmt die Häufigkeit der vorkommenden Abiturnoten, aufsteigend sortiert. Schüler ohne Note
 * werden in einem Eintrag mit der Note null am Ende gezählt.
 *
 * @param abiturienten   die Abiturienten
 *
 * @returns die Liste der Noten mit ihrer Häufigkeit
 */
export function getAbiturNotenHaeufigkeit(abiturienten: SchuelerStatistikGesamt[]): AbiturNoteHaeufigkeit[] {
	const mapNoten = new Map<string, number>();
	let ohneNote = 0;
	for (const schueler of abiturienten) {
		const note = getAbiturNote(schueler);
		if (note === null) {
			ohneNote++;
		} else {
			mapNoten.set(note, (mapNoten.get(note) ?? 0) + 1);
		}
	}
	const result: AbiturNoteHaeufigkeit[] = [...mapNoten.entries()]
		.map(([note, anzahl]) => ({ note, anzahl }))
		.sort((a, b) => Number.parseFloat(a.note.replace(",", ".")) - Number.parseFloat(b.note.replace(",", ".")));
	if (ohneNote > 0) {
		result.push({ note: null, anzahl: ohneNote });
	}
	return result;
}

/**
 * Sortiert die Abiturienten nach Nachname und Vorname. Schüler ohne Eintrag in der Schülerliste stehen am Ende.
 *
 * @param abiturienten   die Abiturienten
 * @param mapSchueler    die Einträge der Schülerliste zu den Schüler-IDs
 *
 * @returns die sortierte Liste
 */
export function sortAbiturienten(abiturienten: SchuelerStatistikGesamt[], mapSchueler: Map<number, SchuelerListeEintrag>): SchuelerStatistikGesamt[] {
	return [...abiturienten].sort((a, b) => {
		const schuelerA = mapSchueler.get(a.id);
		const schuelerB = mapSchueler.get(b.id);
		if ((schuelerA === undefined) || (schuelerB === undefined)) {
			return (schuelerA === undefined) ? ((schuelerB === undefined) ? (a.id - b.id) : 1) : -1;
		}
		const cmp = schuelerA.nachname.localeCompare(schuelerB.nachname, "de-DE");
		return (cmp !== 0) ? cmp : schuelerA.vorname.localeCompare(schuelerB.vorname, "de-DE");
	});
}
