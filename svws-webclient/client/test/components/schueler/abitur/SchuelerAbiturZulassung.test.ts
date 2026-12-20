import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import type { AbiturdatenManager } from "@core/core/abschluss/gost/AbiturdatenManager";
import { GostBelegpruefungErgebnis } from "@core/core/abschluss/gost/GostBelegpruefungErgebnis";
import { ArrayList } from "@core/java/util/ArrayList";

import SchuelerAbiturZulassung from "~/components/schueler/abitur/SchuelerAbiturZulassung.vue";

const serverState = vi.hoisted(() => ({ hasDev: false }));

vi.mock("@ui/states/ServerState", () => ({
	useServerState: () => serverState,
}));

const hinweise = ["Erster Hinweis", "  Zweiter Hinweis"];

function erzeugeManager(): AbiturdatenManager {
	const log = new ArrayList<string>();
	for (const hinweis of hinweise) {
		log.add(hinweis);
	}
	return {
		daten: () => ({ schuelerID: 1 }),
		istBewertet: () => true,
		getErgebnisMarkierpruefung: () => ({ erfolgreich: false, log }),
	} as unknown as AbiturdatenManager;
}

function getHinweisbloecke(hatAbiturdaten: boolean, hasDev: boolean): string[][] {
	serverState.hasDev = hasDev;
	const manager = erzeugeManager();
	const wrapper = mount(SchuelerAbiturZulassung, {
		props: {
			managerLaufbahnplanung: () => manager,
			managerAbitur: () => hatAbiturdaten ? manager : null,
			ergebnisBelegpruefung: () => new GostBelegpruefungErgebnis(),
			copyAbiturdatenAusLeistungsdaten: async () => {},
			updateAbiturpruefungsdaten: async () => {},
		},
		global: { stubs: { SchuelerAbiturZulassungTabelle: true, SvwsUiButton: true } },
	});
	return wrapper.findAll("div.font-bold").filter(titel => titel.text() === "Hinweise:")
		.map(titel => [...titel.element.parentElement!.children].slice(1).map(zeile => zeile.textContent));
}

describe("SchuelerAbiturZulassung", () => {

	test.each([
		{ ansicht: "Vorschau aus den Leistungsdaten", hatAbiturdaten: false, hasDev: false, anzahl: 1 },
		{ ansicht: "Abiturbereich", hatAbiturdaten: true, hasDev: false, anzahl: 1 },
		{ ansicht: "Abiturbereich mit Vergleich im dev-Mode", hatAbiturdaten: true, hasDev: true, anzahl: 2 },
	])("$ansicht: Jeder Hinweis steht in einer eigenen Zeile", ({ hatAbiturdaten, hasDev, anzahl }) => {
		expect(getHinweisbloecke(hatAbiturdaten, hasDev)).toEqual(new Array(anzahl).fill(hinweise));
	});

});
