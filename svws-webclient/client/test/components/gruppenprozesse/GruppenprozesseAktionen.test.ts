import { mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
import type { GruppenprozessPendingSummary } from "~/states/GenericGruppenprozessState";

const gruppenprozesse = {
	hasPending: true,
	isPatchAllowed: true,
	patchHinweise: [] as string[],
	pendingSummary: [] as GruppenprozessPendingSummary[],
	clearPending: vi.fn(),
	patchMultiple: vi.fn(async () => true),
};

function mountView() {
	return mount(GruppenprozesseAktionen, {
		props: { gruppenprozesse: gruppenprozesse as any },
		global: { stubs: { teleport: true } },
	});
}

/** Öffnet den Tooltip des Buttons (0: Speichern, 1: Zurücksetzen) und liefert die Zeilen seines Inhalts */
async function getTooltipLines(wrapper: ReturnType<typeof mountView>, index: number): Promise<string[]> {
	await wrapper.findAll(".tooltip-trigger")[index].trigger("mouseenter");
	return wrapper.findAll(".tooltip-content div").map(div => div.text());
}

/**
 * Prüft den Tooltip der Buttons Speichern und Zurücksetzen der Gruppenprozesse: Er listet die ausstehenden Änderungen
 * je Bereich auf, mit höchstens fünf Zeilen je Bereich.
 */
describe("GruppenprozesseAktionen", () => {

	beforeEach(() => {
		gruppenprozesse.isPatchAllowed = true;
		gruppenprozesse.patchHinweise = [];
		gruppenprozesse.pendingSummary = [
			{ label: "Kursdaten", entries: ["Fach: M", "Ist sichtbar: Nein"] },
			{ label: "Klassenleitung", entries: ["Klassenleitung hinzufügen: ABC"] },
		];
	});

	test("Speichern nennt die Änderungen, die übernommen werden, je Bereich", async () => {
		expect(await getTooltipLines(mountView(), 0)).toEqual(
			["Änderungen übernehmen:", "Kursdaten", "Fach: M", "Ist sichtbar: Nein", "Klassenleitung", "Klassenleitung hinzufügen: ABC"]);
	});

	test("Zurücksetzen nennt die Änderungen, die verworfen werden, je Bereich", async () => {
		expect(await getTooltipLines(mountView(), 1)).toEqual(
			["Änderungen verwerfen:", "Kursdaten", "Fach: M", "Ist sichtbar: Nein", "Klassenleitung", "Klassenleitung hinzufügen: ABC"]);
	});

	test("ist das Speichern gesperrt, so folgen die ausstehenden Änderungen den Hinweisen", async () => {
		gruppenprozesse.isPatchAllowed = false;
		gruppenprozesse.patchHinweise = ["Fach: Die Eingabe ist erforderlich."];
		gruppenprozesse.pendingSummary = [{ label: "Kursdaten", entries: ["Fach: Keine Daten"] }];
		expect(await getTooltipLines(mountView(), 0)).toEqual(
			["Speichern nicht möglich:", "Fach: Die Eingabe ist erforderlich.", "Ausstehende Änderungen:", "Kursdaten", "Fach: Keine Daten"]);
	});

	test("je Bereich werden höchstens fünf Änderungen genannt, die übrigen gezählt", async () => {
		gruppenprozesse.pendingSummary = [{ label: "Stammdaten", entries: ["A: 1", "B: 2", "C: 3", "D: 4", "E: 5", "F: 6", "G: 7"] }];
		expect(await getTooltipLines(mountView(), 1)).toEqual(
			["Änderungen verwerfen:", "Stammdaten", "A: 1", "B: 2", "C: 3", "D: 4", "E: 5", "… und 2 weitere"]);
	});

});
