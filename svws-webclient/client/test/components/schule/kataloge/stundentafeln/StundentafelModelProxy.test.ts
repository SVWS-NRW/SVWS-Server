import { flushPromises } from "@vue/test-utils";
import { beforeAll, describe, expect, test, vi } from "vitest";

import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";

import { StundentafelModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelModelProxy";

function createStundentafel(id: number, bezeichnung: string, idJahrgang: number | null): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung, idJahrgang, sortierung: 10 });
}

/**
 * Prüft die Validierung und das automatische Speichern beim ModelProxy einer Stundentafel.
 */
describe("StundentafelModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("eine gültige Bezeichnung und Sortierung erzeugen keine Fehler", () => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel]);

		expect(model.hatFehler()).toBe(false);
	});

	test.each([
		["", "leer"],
		[" Tafel", "mit Leerzeichen am Anfang"],
		["Tafel ", "mit Leerzeichen am Ende"],
		["x".repeat(51), "mit mehr als 50 Zeichen"],
	])("die Bezeichnung %j (%s) blockiert das Speichern", (bezeichnung) => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel]);
		model.proxy.bezeichnung = bezeichnung;

		expect(model.isValidForPatch("bezeichnung")).toBe(false);
	});

	test("eine Bezeichnung mit 50 Zeichen ist zulässig", () => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel]);
		model.proxy.bezeichnung = "x".repeat(50);

		expect(model.getFehler("bezeichnung").isEmpty()).toBe(true);
	});

	test("eine doppelte Bezeichnung unter den Stundentafeln des Jahrgangs und den allgemeinen ist nur ein Hinweis, auch bei anderer Groß-/Kleinschreibung", () => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const allgemein = createStundentafel(2, "Allgemein", null);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, allgemein]);
		model.proxy.bezeichnung = "allgemein";

		const fehler = [...model.getFehler("bezeichnung")];
		expect(fehler.map(f => f.getFehlerart())).toEqual([ValidatorFehlerart.HINWEIS]);
		expect(fehler[0].getFehlermeldung()).toContain("gleichen Bezeichnung");
		expect(model.isValidForPatch("bezeichnung")).toBe(true);
	});

	test("eine gleiche Bezeichnung bei der Stundentafel eines anderen Jahrgangs erzeugt keinen Hinweis", () => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, createStundentafel(2, "Tafel", 6)]);

		expect(model.getFehler("bezeichnung").isEmpty()).toBe(true);
	});

	test("eine jahrgangsübergreifende Stundentafel wird mit den Stundentafeln aller Jahrgänge verglichen", () => {
		const stundentafel = createStundentafel(1, "Tafel", null);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, createStundentafel(2, "Tafel", 6)]);

		expect([...model.getFehler("bezeichnung")].map(f => f.getFehlerart())).toEqual([ValidatorFehlerart.HINWEIS]);
	});

	test("die eigene Stundentafel zählt nicht als doppelte Bezeichnung", () => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, createStundentafel(2, "Andere", 5)]);

		expect(model.getFehler("bezeichnung").isEmpty()).toBe(true);
	});

	test.each([[-1], [null]])("die Sortierung %j blockiert das Speichern", (sortierung) => {
		const stundentafel = createStundentafel(1, "Tafel", 5);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel]);
		(model.proxy as unknown as Record<string, unknown>).sortierung = sortierung;

		expect(model.isValidForPatch("sortierung")).toBe(false);
	});

	test("Sichtbar, Schulgliederung und Fachklasse werden sofort gespeichert, die Bezeichnung erst beim Patch", async () => {
		const stundentafel = createStundentafel(1, "Tafel", null);
		const patch = vi.fn((_: Partial<Stundentafel>) => Promise.resolve(true));
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel], patch);

		model.proxy.istSichtbar = false;
		await flushPromises();
		model.proxy.idSchulgliederung = 3;
		await flushPromises();
		model.proxy.idFachklasse = 7;
		await flushPromises();
		model.proxy.bezeichnung = "Neu";
		await flushPromises();
		expect(patch.mock.calls.map(c => c[0])).toEqual([{ istSichtbar: false }, { idSchulgliederung: 3 }, { idFachklasse: 7 }]);

		await model.patch();
		expect(patch).toHaveBeenLastCalledWith({ bezeichnung: "Neu" });
	});

	test.each([
		["verschiedene Fachklassen", { idJahrgang: 5, idFachklasse: 7 }, { idJahrgang: 5, idFachklasse: 8 }, false],
		["gleiche Fachklasse", { idJahrgang: 5, idFachklasse: 7 }, { idJahrgang: 5, idFachklasse: 7 }, true],
		["nur eine mit Fachklasse", { idJahrgang: 5, idFachklasse: 7 }, { idJahrgang: 5, idFachklasse: null }, true],
		["jahrgangsübergreifend, verschiedene Schulgliederungen", { idJahrgang: null, idSchulgliederung: 1 }, { idJahrgang: null, idSchulgliederung: 2 }, false],
		["jahrgangsübergreifend, nur eine mit Schulgliederung", { idJahrgang: null, idSchulgliederung: 1 }, { idJahrgang: null, idSchulgliederung: null }, true],
		["nur eine jahrgangsübergreifend mit Schulgliederung", { idJahrgang: null, idSchulgliederung: 1 }, { idJahrgang: 5, idSchulgliederung: null }, true],
		["jahrgangsübergreifend, gleiche Schulgliederung mit anderer ID je Schuljahr", { idJahrgang: null, idSchulgliederung: 1012001 }, { idJahrgang: null, idSchulgliederung: 1012002 }, true],
		["jahrgangsübergreifend, unbekannte und keine Schulgliederung", { idJahrgang: null, idSchulgliederung: -1 }, { idJahrgang: null, idSchulgliederung: null }, false],
		["jahrgangsübergreifend, keine und unbekannte Schulgliederung", { idJahrgang: null, idSchulgliederung: null }, { idJahrgang: null, idSchulgliederung: -1 }, false],
		["jahrgangsübergreifend, beide mit unbekannter Schulgliederung", { idJahrgang: null, idSchulgliederung: -1 }, { idJahrgang: null, idSchulgliederung: -1 }, false],
		["nur eine jahrgangsübergreifend mit unbekannter Schulgliederung", { idJahrgang: 5, idSchulgliederung: null }, { idJahrgang: null, idSchulgliederung: -1 }, false],
	])("eine gleiche Bezeichnung bei Stundentafeln, die zusammen zur Auswahl stehen können, erzeugt einen Hinweis: %s", (_, a, b, hasHinweis) => {
		const stundentafel = Object.assign(createStundentafel(1, "Tafel", null), a);
		const andere = Object.assign(createStundentafel(2, "Tafel", null), b);
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, andere]);

		expect(!model.getFehler("bezeichnung").isEmpty()).toBe(hasHinweis);
	});

	test("nach der Wahl einer anderen Fachklasse wird der Hinweis zur Bezeichnung neu bestimmt", () => {
		const stundentafel = Object.assign(createStundentafel(1, "Tafel", 5), { idFachklasse: 7 });
		const andere = Object.assign(createStundentafel(2, "Tafel", 5), { idFachklasse: 7 });
		const model = new StundentafelModelProxy(() => stundentafel, () => [stundentafel, andere]);
		expect(model.getFehler("bezeichnung").isEmpty()).toBe(false);

		model.proxy.idFachklasse = 8;
		expect(model.getFehler("bezeichnung").isEmpty()).toBe(true);
	});

});
