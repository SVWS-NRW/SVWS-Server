import { readdirSync, readFileSync } from "node:fs";
import { resolve } from "node:path";
import { beforeAll, describe, expect, test } from "vitest";

import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ServiceHSAbschlussberechnung } from "@core/core/abschluss/hs/ServiceHSAbschlussberechnung";
import { ServiceHSAbschlussEESA } from "@core/core/abschluss/hs/ServiceHSAbschlussEESA";
import { ServiceHSAbschlussMSA } from "@core/core/abschluss/hs/ServiceHSAbschlussMSA";
import { ServiceHSBerechtigungMSAQ } from "@core/core/abschluss/hs/ServiceHSBerechtigungMSAQ";
import { ServiceHSVersetzung } from "@core/core/abschluss/hs/ServiceHSVersetzung";
import { ServiceHSVersetzung10B } from "@core/core/abschluss/hs/ServiceHSVersetzung10B";
import type { AbschlussErgebnis } from "@core/core/data/abschluss/AbschlussErgebnis";
import { AbschlussFach } from "@core/core/data/abschluss/AbschlussFach";
import { AbschlussFaecher } from "@core/core/data/abschluss/AbschlussFaecher";

/** Das erwartete Ergebnis einer Prüfung */
interface ErwartetesErgebnis {
	erworben: boolean;
	abschluss: string | null;
	npFaecher: string[] | null;
}

/** Die einzelnen Prüfungen, zugeordnet zu ihrer Bezeichnung in den Testfällen */
const pruefungen: Record<string, (input: AbschlussFaecher, mahnungen: boolean) => AbschlussErgebnis> = {
	Versetzung: (input, mahnungen) => new ServiceHSVersetzung().berechne(input, mahnungen),
	Versetzung10B: input => new ServiceHSVersetzung10B().berechne(input),
	EESA: input => new ServiceHSAbschlussEESA().berechne(input),
	MSA: input => new ServiceHSAbschlussMSA().berechne(input),
	MSA_Q: input => new ServiceHSBerechtigungMSAQ().berechne(input),
};

const testDir = resolve(import.meta.dirname, "../../../../../../svws-core/src/test/resources/de/svws_nrw/core/abschluss/hs");

/** Alle Prüfungen der Testfall-Dateien, zu denen ein Ergebnis angegeben ist */
const testfaelle = readdirSync(testDir).filter(file => file.startsWith("hsabschlusstest_")).flatMap(file => {
	const testfall = JSON.parse(readFileSync(resolve(testDir, file), "utf8"));
	return Object.keys(pruefungen)
		.filter(pruefung => (testfall[pruefung] ?? null) !== null)
		.map(pruefung => ({
			file,
			pruefung,
			input: JSON.stringify(testfall.input),
			mahnungen: (testfall.mahnungenBeruecksichtigen ?? true) as boolean,
			erwartet: testfall[pruefung] as ErwartetesErgebnis,
		}));
});

/** Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 M:4:E_H" */
function createInput(jahrgang: string, typKlasse10: string | null, noten: string): AbschlussFaecher {
	const input = Object.assign(new AbschlussFaecher(), { idSchueler: 4711, schuljahr: 2026, abschnitt: 2, jahrgang, typKlasse10 });
	for (const eintrag of noten.split(" ")) {
		const [kuerzel, note, kursart = null] = eintrag.split(":");
		input.faecher.add(Object.assign(new AbschlussFach(), { kuerzel, note: Number(note), kursart }));
	}
	return input;
}

function sorted(faecher: Iterable<string> | null): string[] | null {
	return (faecher === null) ? null : [...faecher].sort((a, b) => a.localeCompare(b));
}

beforeAll(() => {
	new JsonCoreTypeReaderStatic().readAll();
});

describe("Notenbilder der Testfall-Dateien", () => {

	test("Es sind Testfälle vorhanden", () => {
		expect(testfaelle.length).toBeGreaterThan(0);
	});

	test.each(testfaelle)("$file | $pruefung", ({ pruefung, input, mahnungen, erwartet }) => {
		const ergebnis = pruefungen[pruefung](AbschlussFaecher.transpilerFromJSON(input), mahnungen);
		expect(ergebnis.erworben).toBe(erwartet.erworben);
		expect(ergebnis.abschluss).toBe(erwartet.abschluss ?? null);
		expect(sorted(ergebnis.npFaecher)).toEqual(sorted(erwartet.npFaecher ?? null));
	});

});

describe("Gesamtberechnung", () => {

	test.each([
		["06", null, "D:5 M:4 E:4 BI:3", "V", null, 0, []],
		["07", null, "D:5 M:4 E:5 BI:4", "NP", null, 0, ["D", "E"]],
		["09", null, "D:4 M:4 E:4 BI:4", "V", "HA9A", 1, []],
		["09", null, "D:3 M:3:E_H E:3 BI:2 GE:2", "V", "HA9", 1, []],
		["09", null, "D:3 M:3:E_H E:3 BI:2 GE:2 KU:5", "V", "HA9A", 1, ["KU"]],
		["10", "A", "D:4 M:4 E:4 LBNW:4 LBAL:4", "A", "HA10", 1, []],
		["10", "B", "D:2 M:3 E:3 BI:3", "A", "MSA_Q", 1, []],
		["10", "B", "D:6 M:4 E:4 BI:4", "N", null, 2, []],
	])("Jahrgang %s Typ %s mit %s", (jahrgang, typ, noten, vermerk, abschluss, abschlussart, npFaecher) => {
		const { istBerechnet, daten } = new ServiceHSAbschlussberechnung().berechne(createInput(jahrgang, typ, noten), true, 2);
		expect(istBerechnet).toBe(true);
		expect(Versetzungsvermerk.data().getEintragByID(daten.idVersetzungsvermerk!)?.kuerzel).toBe(vermerk);
		expect((daten.idAbschluss === null) ? null : SchulabschlussAllgemeinbildend.data().getWertByID(daten.idAbschluss).name()).toBe(abschluss);
		expect(daten.idAbschlussart).toBe(abschlussart);
		expect([...daten.npFaecher]).toEqual(npFaecher);
	});

	test.each([
		["D:2 M:2 E:2 GE:3 BI:3", true],
		["D:2 M:2:G_H E:2:G_H GE:3 BI:3", false],
		["D:4 M:4 E:4 GE:4 BI:4", false],
	])("Hinweis bei fehlender Angabe von Grund- und Erweiterungskursen mit %s: %s", (noten, hatHinweis) => {
		const { log } = new ServiceHSAbschlussberechnung().berechne(createInput("09", null, noten), true, 2);
		expect([...log].join("\n").includes("weder ein Grundkurs (G_H) noch ein Erweiterungskurs (E_H)")).toBe(hatHinweis);
	});

	test("Ohne den Typ der Klasse 10 ist keine Berechnung möglich", () => {
		const { istBerechnet, log } = new ServiceHSAbschlussberechnung().berechne(createInput("10", null, "D:3 M:3 E:3"), true, 2);
		expect(istBerechnet).toBe(false);
		expect([...log].join("\n")).toContain("Typ A oder Typ B");
	});

});
