import { describe, expect, test, vi } from "vitest";

import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";

import { StundentafelFachModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelFachModelProxy";

function createFach(idFach: number): StundentafelFach {
	return Object.assign(new StundentafelFach(), { id: 11, idFach, kursartAllg: "GK", wochenstunden: 4 });
}

/**
 * Prüft die Validierung und das Speichern beim ModelProxy eines Fachs einer Stundentafel.
 */
describe("StundentafelFachModelProxy", () => {

	test("ein Fach mit den Vorgabewerten erzeugt keine Fehler", () => {
		const fach = createFach(1);
		const model = new StundentafelFachModelProxy(() => fach);

		expect(model.hatFehler()).toBe(false);
	});

	test("ohne Fach ist das Speichern blockiert", () => {
		const fach = new StundentafelFach();
		const model = new StundentafelFachModelProxy(() => fach);

		expect(model.isValidForPatch("idFach")).toBe(false);
		model.proxy.idFach = 2;
		expect(model.isValidForPatch("idFach")).toBe(true);
	});

	test.each([
		["wochenstunden", -1], ["wochenstunden", null], ["wochenstunden", 1000],
		["gewichtungAllgemeinbildend", -1], ["gewichtungAllgemeinbildend", null], ["gewichtungAllgemeinbildend", 10],
		["sortierung", -1], ["sortierung", null],
	] as const)("%s mit dem Wert %j blockiert das Speichern", (prop, value) => {
		const fach = createFach(1);
		const model = new StundentafelFachModelProxy(() => fach);
		(model.proxy as unknown as Record<string, unknown>)[prop] = value;

		expect(model.isValidForPatch(prop)).toBe(false);
	});

	test.each([
		["wochenstunden", 999], ["gewichtungAllgemeinbildend", 9],
	] as const)("%s mit dem Höchstwert %j wie bei den Leistungsdaten ist zulässig", (prop, value) => {
		const fach = createFach(1);
		const model = new StundentafelFachModelProxy(() => fach);
		model.proxy[prop] = value;

		expect(model.isValidForPatch(prop)).toBe(true);
	});

	test("Änderungen werden nicht sofort, sondern erst beim Patch und nur mit den geänderten Werten gespeichert", async () => {
		const fach = createFach(1);
		const patch = vi.fn((_: Partial<StundentafelFach>) => Promise.resolve(true));
		const model = new StundentafelFachModelProxy(() => fach, patch);

		model.proxy.wochenstunden = 3;
		model.proxy.istSichtbar = false;
		model.proxy.kursartAllg = "LK";
		model.proxy.idLehrer = 5;
		expect(patch).not.toHaveBeenCalled();

		await model.patch();
		expect(patch).toHaveBeenCalledWith({ wochenstunden: 3, istSichtbar: false, kursartAllg: "LK", idLehrer: 5 });
		expect(fach.wochenstunden).toBe(4);
	});

});
