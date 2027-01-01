import { readdirSync, readFileSync } from "node:fs";
import { resolve } from "node:path";
import { beforeAll, describe, expect, test } from "vitest";

import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ServiceRSAbschlussberechnung } from "@core/core/abschluss/rs/ServiceRSAbschlussberechnung";
import { ServiceRSAbschlussEESA } from "@core/core/abschluss/rs/ServiceRSAbschlussEESA";
import { ServiceRSAbschlussESA } from "@core/core/abschluss/rs/ServiceRSAbschlussESA";
import { ServiceRSAbschlussMSA } from "@core/core/abschluss/rs/ServiceRSAbschlussMSA";
import { ServiceRSBerechtigungMSAQ } from "@core/core/abschluss/rs/ServiceRSBerechtigungMSAQ";
import { ServiceRSVersetzung } from "@core/core/abschluss/rs/ServiceRSVersetzung";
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
	Versetzung: (input, mahnungen) => new ServiceRSVersetzung().berechne(input, mahnungen),
	ESA: input => new ServiceRSAbschlussESA().berechne(input),
	EESA: input => new ServiceRSAbschlussEESA().berechne(input),
	MSA: input => new ServiceRSAbschlussMSA().berechne(input),
	MSA_Q: input => new ServiceRSBerechtigungMSAQ().berechne(input),
};

const testDir = resolve(import.meta.dirname, "../../../../../../svws-core/src/test/resources/de/svws_nrw/core/abschluss/rs");

/** Alle Prüfungen der Testfall-Dateien, zu denen ein Ergebnis angegeben ist */
const testfaelle = readdirSync(testDir).filter(file => file.startsWith("rsabschlusstest_")).flatMap(file => {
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

/** Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 M:4" */
function createInput(jahrgang: string, noten: string): AbschlussFaecher {
	const input = Object.assign(new AbschlussFaecher(), { idSchueler: 4711, schuljahr: 2026, abschnitt: 2, jahrgang });
	for (const eintrag of noten.split(" ")) {
		const [kuerzel, note] = eintrag.split(":");
		input.faecher.add(Object.assign(new AbschlussFach(), { kuerzel, note: Number(note) }));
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
		["06", "D:3 M:3 E:3 BI:3", "V", null, 0, []],
		["08", "D:5 M:4 E:4 WP1:4", "NP", null, 0, ["D"]],
		["09", "D:3 M:3 E:3 WP1:3", "V", "HA9", 1, []],
		["10", "D:2 M:3 E:3 WP1:3", "A", "MSA_Q", 1, []],
		["10", "D:4 M:4 E:4 WP1:5 LBNW:4 LBAL:4", "A", "HA10", 1, ["WP1"]],
		["10", "D:6 M:4 E:4 WP1:4 LBNW:4 LBAL:4", "N", null, 2, []],
	])("Jahrgang %s mit %s", (jahrgang, noten, vermerk, abschluss, abschlussart, npFaecher) => {
		const { istBerechnet, daten, log } = new ServiceRSAbschlussberechnung().berechne(createInput(jahrgang, noten), true, 2);
		expect(istBerechnet).toBe(true);
		expect(daten.idVersetzungsvermerk).not.toBeNull();
		expect(Versetzungsvermerk.data().getEintragByID(daten.idVersetzungsvermerk!)?.kuerzel).toBe(vermerk);
		expect((daten.idAbschluss === null) ? null : SchulabschlussAllgemeinbildend.data().getWertByID(daten.idAbschluss).name()).toBe(abschluss);
		expect(daten.idAbschlussart).toBe(abschlussart);
		expect([...daten.npFaecher]).toEqual(npFaecher);
		expect(daten.textErgebnisPruefungsalgorithmus).toBe([...log].join("\n"));
	});

	test("Ein bereits erworbener Abschluss wird in Klasse 10 nicht erneut eingetragen", () => {
		const input = createInput("10", "D:6 M:4 E:4 WP1:4 LBNW:4 LBAL:4");
		input.idAbschlussBisher = SchulabschlussAllgemeinbildend.HA9.daten(input.schuljahr)?.id ?? null;
		const { daten, log } = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		expect(daten.idAbschluss).toBeNull();
		expect(daten.idAbschlussart).toBe(2);
		expect([...log].join("\n")).toContain("Der bereits erworbene ESA bleibt erhalten");
	});

	test("Die Nachprüfungsfächer werden mit den Kürzeln der Schule angegeben", () => {
		const input = createInput("10", "D:4 M:4 E:4 WP1:5 LBNW:4 LBAL:4");
		input.faecher.get(3).kuerzelSchule = "TC";
		expect([...new ServiceRSAbschlussberechnung().berechne(input, true, 2).daten.npFaecher]).toEqual(["TC"]);
	});

	test.each([
		["09", "D:4 M:4 E:4 BI:4", "HA9", "im Hauptschulbildungsgang"],
		["10", "D:3 M:3 E:3 BI:3 LBNW:3 LBAL:3", "HA10", "§ 41 (1)"],
	])("Hauptschulbildungsgang | Klasse %s", (jahrgang, noten, abschluss, meldung) => {
		const input = Object.assign(createInput(jahrgang, noten), { schulgliederung: "H" });
		const { istBerechnet, daten, log } = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		expect(istBerechnet).toBe(true);
		expect(SchulabschlussAllgemeinbildend.data().getWertByID(daten.idAbschluss!).name()).toBe(abschluss);
		expect([...log].join("\n")).toContain(meldung);
	});

	test.each([
		["Hauptschulbildungsgang vor der Klasse 7", "06", { schulgliederung: "H" }],
		["zieldifferenter Unterricht", "09", { istZieldifferent: true }],
	])("Keine Berechnung | %s", (_, jahrgang, angaben) => {
		const input = Object.assign(createInput(jahrgang, "D:3 M:3 E:3 WP1:3"), angaben);
		const { istBerechnet, daten, log } = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		expect(istBerechnet).toBe(false);
		expect(log.size()).toBe(1);
		expect(daten.idAbschluss).toBeNull();
	});

});
