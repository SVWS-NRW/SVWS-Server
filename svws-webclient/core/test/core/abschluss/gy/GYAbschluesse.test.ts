import { readdirSync, readFileSync } from "node:fs";
import { resolve } from "node:path";
import { beforeAll, describe, expect, test } from "vitest";

import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { GYAbschlussManager } from "@core/core/abschluss/gy/GYAbschlussManager";
import { ServiceGYAbschlussberechnung } from "@core/core/abschluss/gy/ServiceGYAbschlussberechnung";
import { ServiceGYAbschlussEESA } from "@core/core/abschluss/gy/ServiceGYAbschlussEESA";
import { ServiceGYAbschlussESA } from "@core/core/abschluss/gy/ServiceGYAbschlussESA";
import { ServiceGYAbschlussMSA } from "@core/core/abschluss/gy/ServiceGYAbschlussMSA";
import { ServiceGYVersetzung } from "@core/core/abschluss/gy/ServiceGYVersetzung";
import { ServiceGYZulassungQ1 } from "@core/core/abschluss/gy/ServiceGYZulassungQ1";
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
	Versetzung: (input, mahnungen) => new ServiceGYVersetzung().berechne(input, mahnungen),
	ESA: input => new ServiceGYAbschlussESA().berechne(input),
	EESA: input => new ServiceGYAbschlussEESA().berechne(input),
	MSA: input => new ServiceGYAbschlussMSA().berechne(input),
	Q1: input => new ServiceGYZulassungQ1().berechne(input),
};

const testDir = resolve(import.meta.dirname, "../../../../../../svws-core/src/test/resources/de/svws_nrw/core/abschluss/gy");

/** Alle Prüfungen der Testfall-Dateien, zu denen ein Ergebnis angegeben ist */
const testfaelle = readdirSync(testDir).filter(file => file.startsWith("gyabschlusstest_")).flatMap(file => {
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

/** Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 F7:4:2" mit der Position in der Sprachenfolge oder der Kursart */
function createInput(jahrgang: string, noten: string): AbschlussFaecher {
	const input = Object.assign(new AbschlussFaecher(), { idSchueler: 4711, schuljahr: 2026, abschnitt: 2, jahrgang });
	for (const eintrag of noten.split(" ")) {
		const [kuerzel, note, angabe = ""] = eintrag.split(":");
		const istPosition = /^\d$/.test(angabe);
		input.faecher.add(Object.assign(new AbschlussFach(), {
			kuerzel,
			note: Number(note),
			istFremdsprache: /^(E|SR|[A-Z][5-9])$/.test(kuerzel),
			positionSprachenfolge: istPosition ? Number(angabe) : null,
			kursart: istPosition ? "" : angabe,
		}));
	}
	GYAbschlussManager.setPositionenFremdsprachen(input.faecher);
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
		const faecher = AbschlussFaecher.transpilerFromJSON(input);
		GYAbschlussManager.setPositionenFremdsprachen(faecher.faecher);
		const ergebnis = pruefungen[pruefung](faecher, mahnungen);
		expect(ergebnis.erworben).toBe(erwartet.erworben);
		expect(ergebnis.abschluss).toBe(erwartet.abschluss ?? null);
		expect(sorted(ergebnis.npFaecher)).toEqual(sorted(erwartet.npFaecher ?? null));
	});

});

describe("Gesamtberechnung", () => {

	test.each([
		["06", "D:4 M:3 E:5 BI:4", "V", null, 0, []],
		["08", "D:3 M:3 E:3 F7:5 BI:5", "NP", null, 0, ["F7", "BI"]],
		["09", "D:3 M:3 E:3 F7:3 S9:5 BI:5", "V", "HA9", 1, []],
		["09", "D:3 M:3 E:5 F7:5 BI:3", "NP", "HA9A", 1, ["E", "F7"]],
		["10", "D:2 M:2 E:2 F7:2 BI:2 GE:2", "V", "MSA_Q", 1, []],
		["10", "D:4 M:4 F5:5:1 E:3:2 BI:4", "V", "MSA_Q", 1, []],
		["10", "D:3 M:2 E:3 F7:5 BI:5", "NP", "MSA", 1, ["F7", "BI"]],
		["10", "D:3 M:3 E:3 F7:3 SR:3:FS3", "V", "MSA_Q", 1, []],
		["10", "D:5 M:4 E:4 F7:4 BI:3 LBNW:3 LBAL:3", "N", "HA10", 1, []],
	])("Jahrgang %s mit %s", (jahrgang, noten, vermerk, abschluss, abschlussart, npFaecher) => {
		const { istBerechnet, daten } = new ServiceGYAbschlussberechnung().berechne(createInput(jahrgang, noten), true, 2);
		expect(istBerechnet).toBe(true);
		expect(Versetzungsvermerk.data().getEintragByID(daten.idVersetzungsvermerk!)?.kuerzel).toBe(vermerk);
		expect((daten.idAbschluss === null) ? null : SchulabschlussAllgemeinbildend.data().getWertByID(daten.idAbschluss).name()).toBe(abschluss);
		expect(daten.idAbschlussart).toBe(abschlussart);
		expect([...daten.npFaecher]).toEqual(npFaecher);
	});

	test.each([
		["10", "D:3 M:3 E:3", "die zweite Fremdsprache"],
		["07", "D:3 M:3 E:3", "die zweite Fremdsprache"],
		["10", "D:3 M:3 E:3:2 S9:3", "die erste Fremdsprache"],
		["10", "D:3 M:3 E:3 L7:3:FS3", "Das Fach L7 hat die Kursart FS3"],
		["10", "D:3 M:3 E:3 F7:3 L7:3", "Sprachenfolge ist unklar: F7, L7"],
	])("Jahrgang %s mit %s: ohne eindeutige erste und zweite Fremdsprache ist keine Berechnung möglich", (jahrgang, noten, meldung) => {
		const { istBerechnet, log } = new ServiceGYAbschlussberechnung().berechne(createInput(jahrgang, noten), true, 2);
		expect(istBerechnet).toBe(false);
		expect([...log].join("\n")).toContain(meldung);
	});

});
