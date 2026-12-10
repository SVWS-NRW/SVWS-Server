import type { CoreTypeData } from "@core/asd/data/CoreTypeData";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import type { Verkehrssprache } from "@core/asd/types/schule/Verkehrssprache";
import type { Erzieherart } from "@core/core/data/erzieher/Erzieherart";
import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { OrtsteilKatalogEintrag } from "@core/core/data/kataloge/OrtsteilKatalogEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { SchulenKatalogEintrag } from "@core/core/data/schule/SchulenKatalogEintrag";


/** Die Sortierfunktion für den Ortskatalog */
export function orte_sort(a: OrtKatalogEintrag, b: OrtKatalogEintrag): number {
	if (a.ortsname === null) {
		return -1;
	}
	if (b.ortsname === null) {
		return 1;
	}
	return a.ortsname.localeCompare(b.ortsname, "de-DE");
}

/** Der Filter für Ortsteile */
export function orte_filter(items: OrtKatalogEintrag[], search: string): OrtKatalogEintrag[] {
	// Teilmatch PLZ
	const plzmatch = /\d+/.exec(search);
	const plz = plzmatch ? plzmatch[0] : "";
	// Teilmatch Ort
	const ortsname = search.replace(/\d+\s*/, "").trim();
	if ((plz.length === 0) && (ortsname.length === 0)) {
		return items;
	}
	if (plz.length === 0) {
		return items.filter((item: OrtKatalogEintrag) => {
			if (item.ortsname !== null) {
				return item.ortsname.toLocaleLowerCase("de-DE").startsWith(ortsname.toLocaleLowerCase("de-DE"));
			}
			return false;
		});
	} else if (ortsname.length === 0) {
		return items.filter(item => {
			if (item.plz !== null) {
				return item.plz.includes(plz);
			}
			return false;
		});
	} else {
		return items.filter(item => {
			if ((item.plz !== null) && (item.ortsname !== null)) {
				return (item.plz.includes(plz) && item.ortsname.toLocaleLowerCase("de-DE").startsWith(ortsname.toLocaleLowerCase("de-DE")));
			}
			return false;
		});
	}
}

/** Filter für Staatsangehörigkeiten */
export function staatsangehoerigkeitKatalogEintragFilter(items: Iterable<Nationalitaeten>, search: string) {
	const list = [];
	for (const i of items) {
		if (i.historie().getLast().staatsangehoerigkeit.toLocaleLowerCase().includes(search.toLocaleLowerCase())
				|| i.historie().getLast().iso3.toLocaleLowerCase().includes(search.toLocaleLowerCase())) {
			list.push(i);
		}
	}
	return list;
}

/** Sortierfunktion für Staatsangehörigkeiten */
export function staatsangehoerigkeitKatalogEintragSort(a: Nationalitaeten, b: Nationalitaeten) {
	const va = a.historie().getLast().staatsangehoerigkeit;
	const vb = b.historie().getLast().staatsangehoerigkeit;
	if ((va.length > 0) && (vb.length > 0)) {
		return va.localeCompare(vb);
	} else if ((va.length > 0) && (vb.length === 0)) {
		return -1;
	} else if ((va.length === 0) && (vb.length === 0)) {
		return 1;
	}
	return 0;
}

/** Filter für Sprachen */
export function verkehrsspracheKatalogEintragFilter(items: Iterable<Verkehrssprache>, search: string) {
	const list = [];
	for (const i of items) {
		if (i.historie().getLast().iso3.toLocaleLowerCase().includes(search.toLocaleLowerCase())
				|| i.historie().getLast().text.toLocaleLowerCase().includes(search.toLocaleLowerCase())) {
			list.push(i);
		}
	}
	return list;
}

/** Sortierfunktion für Sprachen */
export function verkehrsspracheKatalogEintragSort(a: Verkehrssprache, b: Verkehrssprache) {
	return a.historie().getLast().text.localeCompare(b.historie().getLast().text);
}

/** Filter für Länder */
export function nationalitaetenKatalogEintragFilter(items: Iterable<Nationalitaeten>, search: string) {
	const list = [];
	for (const i of items) {
		if (i.historie().getLast().bezeichnung.toLocaleLowerCase().includes(search.toLocaleLowerCase())
				|| i.historie().getLast().iso3.toLocaleLowerCase().includes(search.toLocaleLowerCase())) {
			list.push(i);
		}
	}
	return list;
}

/** Sortierfunktion für Länder */
export function nationalitaetenKatalogEintragSort(a: Nationalitaeten, b: Nationalitaeten) {
	return a.historie().getLast().bezeichnung.localeCompare(b.historie().getLast().bezeichnung);
}

export function ortsteilSort(a: OrtsteilKatalogEintrag, b: OrtsteilKatalogEintrag) {
	if ((a.ortsteil !== null) && (b.ortsteil !== null)) {
		return a.ortsteil.localeCompare(b.ortsteil);
	} else if ((a.ortsteil !== null) && (b.ortsteil === null)) {
		return -1;
	} else if ((a.ortsteil === null) && (b.ortsteil === null)) {
		return 1;
	}
	return 0;
}

export function ortsteilFilter(items: Iterable<OrtsteilKatalogEintrag>, search: string) {
	const o = [];
	for (const i of items) {
		if ((i.ortsteil !== null) && i.ortsteil.includes(search)) {
			o.push(i);
		}
	}
	return o;
}

export function erzieherArtSort(a: Erzieherart, b: Erzieherart) {
	return a.bezeichnung.localeCompare(b.bezeichnung);
}

/** Der Filter für Lehrer mit Kürzelsuche */
export function lehrer_filter(items: Iterable<LehrerListeEintrag>, search: string): LehrerListeEintrag[] {
	const name = search.replace(/\d+\s*/, "").trim();
	if (name.length === 0) {
		return Array.isArray(items) ? items : [...items];
	}
	const list = [];
	for (const i of items) {
		if (i.kuerzel.toLocaleLowerCase("de-DE").startsWith(name.toLocaleLowerCase("de-DE"))
				|| i.nachname.toLocaleLowerCase("de-DE").startsWith(name.toLocaleLowerCase("de-DE"))
				|| i.vorname.toLocaleLowerCase("de-DE").startsWith(name.toLocaleLowerCase("de-DE"))) {
			list.push(i);
		}
	}
	return list;
}

/** Der Filter für SchulenKatalogEinträge */
export function filterSchulenKatalogEintraege(items: SchulenKatalogEintrag[], search: string): SchulenKatalogEintrag[] {
	const searchLower = search.toLocaleLowerCase();
	const list = [];
	for (const i of items) {
		if ((i.SchulNr.includes(searchLower))
				|| ((i.KurzBez !== null) && i.KurzBez.toLowerCase().includes(searchLower))
				|| ((i.ABez1 !== null) && i.ABez1.toLowerCase().includes(searchLower))
				|| ((i.Ort !== null) && i.Ort.toLowerCase().includes(searchLower))) {
			list.push(i);
		}
	}
	return list;
}


/** Filter für CoreType */
export function coreTypeDataFilter(items: CoreTypeData[], search: string): CoreTypeData[] {
	const searchLower = search.trim().toLowerCase();
	return items.filter(item => item.schluessel.toLowerCase().includes(searchLower) || item.text.toLowerCase().includes(searchLower)
			|| item.kuerzel.toLowerCase().includes(searchLower));
}

/**
 * Liefert die zulässigen Kursarten (Kürzel -> Bezeichnung) für ein Schuljahr.
 * Allgemeine Kursarten (z. B. GK) erscheinen einmal, konkrete nur, wenn es keine allgemeine gibt oder bei DK.
 *
 * @param schuljahr das Schuljahr
 *
 * @returns die nach Kürzel sortierte Map der Kursarten
 */
export function getKursarten(schuljahr: number): Map<string, string> {
	const arten = new Map<string, string>();
	for (const art of ZulaessigeKursart.data().getWerteBySchuljahr(schuljahr)) {
		const daten = art.daten(schuljahr);
		if (daten === null) {
			continue;
		}
		if (daten.kuerzel === "PUK") {
			continue;
		}
		// allgemeine Kursart (z. B. "GK") mit allgemeiner Bezeichnung
		if ((daten.kuerzelAllg !== null) && (daten.bezeichnungAllg !== null)) {
			arten.set(daten.kuerzelAllg, daten.bezeichnungAllg);
		}
		// konkrete Kursart: ohne allgemeine Bezeichnung oder bei DK zusätzlich
		if ((daten.kuerzelAllg === null) || (daten.bezeichnungAllg === null) || (daten.kuerzelAllg === "DK")) {
			arten.set(daten.kuerzel, daten.text);
		}
	}
	return new Map([...arten.entries()].sort());
}

/**
 * Liefert die Kursarten (Kürzel -> Bezeichnung) wie {@link getKursarten}, aber nur die, die im Schuljahr an der Schulform
 * zulässig sind. Ein allgemeines Kürzel ist zulässig, wenn es zu mindestens einer zulässigen Kursart gehört. Ohne Schulform
 * ist keine Kursart zulässig.
 *
 * @param schuljahr das Schuljahr
 * @param schulform die Schulform oder null
 *
 * @returns die nach Kürzel sortierte Map der zulässigen Kursarten
 */
export function getKursartenSchulform(schuljahr: number, schulform: Schulform | null): Map<string, string> {
	const zulaessig = new Set<string>();
	if (schulform !== null) {
		for (const kursart of ZulaessigeKursart.getListBySchuljahrAndSchulform(schuljahr, schulform)) {
			const daten = kursart.daten(schuljahr);
			if (daten !== null) {
				zulaessig.add(daten.kuerzel);
				if (daten.kuerzelAllg !== null) {
					zulaessig.add(daten.kuerzelAllg);
				}
			}
		}
	}
	return new Map([...getKursarten(schuljahr).entries()].filter(([kuerzel]) => zulaessig.has(kuerzel)));
}
