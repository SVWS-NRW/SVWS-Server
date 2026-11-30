import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";

import { Schuldatei } from "@core/schulen/v1/data/Schuldatei";
import { SchuldateiKataloge } from "@core/schulen/v1/data/SchuldateiKataloge";
import { SchuldateiManager } from "@core/schulen/v1/utils/SchuldateiManager";
import { SchuldateiUtils } from "@core/schulen/v1/utils/SchuldateiUtils";

const dataDir = resolve(import.meta.dirname, "../../../../../svws-schulen/src/main/resources/de/svws_nrw/schulen/v1/data");

/** Liest die ersten Schulen (Art 1) aus den mitgelieferten Einzeldateien der Schuldatei */
function readSchulen(anzahl: number): Array<Record<string, any>> {
	const nummern = readFileSync(resolve(dataDir, "verweise.csv"), "utf-8").split("\n").slice(1).filter(l => l.trim().length > 0)
		.map(l => l.split(";")).filter(p => p[1] === "1").slice(0, anzahl).map(p => p[0]);
	return nummern.map(nr => JSON.parse(readFileSync(resolve(dataDir, "oe", nr + ".json"), "utf-8")) as Record<string, any>);
}

describe("SchuldateiUtils (transpiliert)", () => {

	it("schuljahrAusDatum | das Schuljahr beginnt am 1. August", () => {
		expect(SchuldateiUtils.schuljahrAusDatum("01.08.2025")).toBe(2025);
		expect(SchuldateiUtils.schuljahrAusDatum("31.12.2025")).toBe(2025);
		expect(SchuldateiUtils.schuljahrAusDatum("31.07.2025")).toBe(2024);
		expect(SchuldateiUtils.schuljahrAusDatum("01.01.2025")).toBe(2024);
	});

	it("schuljahrAusDatum | zerlegt das Datum ohne regulären Ausdruck und lehnt fehlerhafte Angaben ab", () => {
		for (const datum of ["kaputt", "", "1.2", "01.08", "01.08.2025.1", "00.08.2025", "32.08.2025", "01.00.2025", "01.13.2025", "aa.bb.cccc", "01-08-2025"]) {
			expect(() => SchuldateiUtils.schuljahrAusDatum(datum), `Datum '${datum}'`).toThrow();
		}
	});

	it("schuljahrAusGueltigAb und schuljahrAusGueltigBis | null und leere Texte sind offene Grenzen", () => {
		expect(SchuldateiUtils.schuljahrAusGueltigAb(null)).toBe(SchuldateiUtils._immerGueltigAb);
		expect(SchuldateiUtils.schuljahrAusGueltigAb("")).toBe(SchuldateiUtils._immerGueltigAb);
		expect(SchuldateiUtils.schuljahrAusGueltigAb("  ")).toBe(SchuldateiUtils._immerGueltigAb);
		expect(SchuldateiUtils.schuljahrAusGueltigAb("01.08.2025")).toBe(2025);
		expect(SchuldateiUtils.schuljahrAusGueltigBis(null)).toBe(SchuldateiUtils._immerGueltigBis);
		expect(SchuldateiUtils.schuljahrAusGueltigBis("")).toBe(SchuldateiUtils._immerGueltigBis);
		expect(SchuldateiUtils.schuljahrAusGueltigBis("31.07.2025")).toBe(2024);
		expect(() => SchuldateiUtils.schuljahrAusGueltigAb("kaputt")).toThrow();
		expect(() => SchuldateiUtils.schuljahrAusGueltigBis("kaputt")).toThrow();
	});

	it("schuljahrGueltigAb und schuljahrGueltigBis | sind null-sicher, ein Wechsel im Schuljahr gilt erst ab dem nächsten", () => {
		expect(SchuldateiUtils.schuljahrGueltigAb(null)).toBe(SchuldateiUtils._immerGueltigAb);
		expect(SchuldateiUtils.schuljahrGueltigAb("")).toBe(SchuldateiUtils._immerGueltigAb);
		expect(SchuldateiUtils.schuljahrGueltigAb("01.08.2025")).toBe(2025);
		expect(SchuldateiUtils.schuljahrGueltigAb("02.08.2025")).toBe(2026);
		expect(SchuldateiUtils.schuljahrGueltigBis(null)).toBe(SchuldateiUtils._immerGueltigBis);
		expect(SchuldateiUtils.schuljahrGueltigBis("31.07.2025")).toBe(2024);
	});

	it("compare und splitDate | zwei leere Werte sind gleich, fehlerhafte Datumswerte wie in Java ein Fehler", () => {
		expect(SchuldateiUtils.compare(null, null)).toBe(0);
		expect(SchuldateiUtils.compare("", " ")).toBe(0);
		expect(SchuldateiUtils.compare("", "01.01.2000")).toBe(1);
		for (const datum of ["01.08.2025x", "01.08.2025 00:00", " 01.08.2025", "01. 8.2025", "+1.08.2025", "01.08.-2025", "01.08.12345678901"]) {
			expect(() => SchuldateiUtils.schuljahrAusDatum(datum), datum).toThrow();
		}
	});

	it("compareBeginn und istEndeVorBeginn | ein leerer Beginn gilt als frühestes Datum, ein leeres Ende als nicht eingeschränkt", () => {
		expect(SchuldateiUtils.compareBeginn(null, "")).toBe(0);
		expect(SchuldateiUtils.compareBeginn("", "01.01.2000")).toBeLessThan(0);
		expect(SchuldateiUtils.compareBeginn("01.01.2000", null)).toBeGreaterThan(0);
		expect(SchuldateiUtils.istEndeVorBeginn(null, "01.01.2000")).toBe(false);
		expect(SchuldateiUtils.istEndeVorBeginn("01.01.2000", "")).toBe(false);
		expect(SchuldateiUtils.istEndeVorBeginn("31.12.1999", "01.01.2000")).toBe(true);
	});

});

describe("SchuldateiManager (transpiliert)", () => {

	it("Ein fehlerhaftes Datum in einer Organisationseinheit ist ein Befund dieser Organisationseinheit und verhindert weder den Aufbau noch die Validierung der übrigen", () => {
		const schulen = readSchulen(3);
		schulen[0].adressen[0].gueltigbis = "kaputt-adresse";
		schulen[1].grunddaten.schulform.find((sf: { schulformcode: string }) => sf.schulformcode === "SchulformASD").gueltigbis = "kaputt-schulform";
		const kataloge = SchuldateiKataloge.transpilerFromJSON(readFileSync(resolve(dataDir, "SchuldateiKataloge.json"), "utf-8"));
		const schuldatei = Schuldatei.transpilerFromJSON(JSON.stringify({ organisationseinheit: schulen }));

		const manager = new SchuldateiManager(schuldatei, kataloge);
		const issues = Array.from(manager.getValidationIssues());

		expect(issues.some(i => (i.schulnummer === schulen[0].schulnummer) && i.message.includes("kaputt-adresse"))).toBe(true);
		expect(issues.some(i => (i.schulnummer === schulen[1].schulnummer) && i.message.includes("kaputt-schulform"))).toBe(true);
		expect(issues.some(i => (i.schulnummer === schulen[2].schulnummer) && i.message.includes("kaputt"))).toBe(false);
		expect(manager.getOrganisationsheinheitManager(schulen[2].schulnummer)).not.toBeNull();
	});

});
