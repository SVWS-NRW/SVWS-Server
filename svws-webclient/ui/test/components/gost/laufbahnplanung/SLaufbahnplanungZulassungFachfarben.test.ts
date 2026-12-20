import { mount, type VueWrapper } from "@vue/test-utils";
import { beforeAll, describe, expect, test } from "vitest";

import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { AbiturdatenManager } from "@core/core/abschluss/gost/AbiturdatenManager";
import { GostBelegpruefungsArt } from "@core/core/abschluss/gost/GostBelegpruefungsArt";
import { Abiturdaten } from "@core/core/data/gost/Abiturdaten";
import { AbiturFachbelegung } from "@core/core/data/gost/AbiturFachbelegung";
import { AbiturFachbelegungHalbjahr } from "@core/core/data/gost/AbiturFachbelegungHalbjahr";
import { GostFach } from "@core/core/data/gost/GostFach";
import { GostJahrgangsdaten } from "@core/core/data/gost/GostJahrgangsdaten";
import { GostHalbjahr } from "@core/core/types/gost/GostHalbjahr";
import { GostFaecherManager } from "@core/core/utils/gost/GostFaecherManager";
import SchuelerAbiturZulassungTabelle from "@ui/components/gost/laufbahnplanung/SchuelerAbiturZulassungTabelle.vue";
import SLaufbahnplanungZulassungSimulationNoten from "@ui/components/gost/laufbahnplanung/SLaufbahnplanungZulassungSimulationNoten.vue";

const kuerzel = ["MU", "IN", "VO"];

function erzeugeManager(abiturjahr: number): AbiturdatenManager {
	const abiturdaten = new Abiturdaten();
	abiturdaten.abiturjahr = abiturjahr;
	abiturdaten.schuljahrAbitur = abiturjahr - 1;
	const faecherManager = new GostFaecherManager(abiturjahr - 1);
	for (const [index, k] of kuerzel.entries()) {
		const fach = new GostFach();
		fach.id = index + 1;
		fach.kuerzel = k;
		fach.kuerzelAnzeige = k;
		fach.bezeichnung = k;
		faecherManager.add(fach);
		const belegung = new AbiturFachbelegung();
		belegung.fachID = fach.id;
		belegung.letzteKursart = "GK";
		const belegungHalbjahr = new AbiturFachbelegungHalbjahr();
		belegungHalbjahr.halbjahrKuerzel = GostHalbjahr.Q11.kuerzel;
		belegungHalbjahr.kursartKuerzel = "GK";
		belegungHalbjahr.notenkuerzel = "2";
		belegung.belegungen[GostHalbjahr.Q11.id] = belegungHalbjahr;
		abiturdaten.fachbelegungen.add(belegung);
	}
	const jahrgangsdaten = new GostJahrgangsdaten();
	jahrgangsdaten.abiturjahr = abiturjahr;
	return new AbiturdatenManager(abiturdaten, jahrgangsdaten, faecherManager, GostBelegpruefungsArt.GESAMT);
}

function mountZulassung(manager: AbiturdatenManager) {
	return mount(SchuelerAbiturZulassungTabelle, { props: { manager: () => manager, updateAbiturpruefungsdaten: null } });
}

function mountSimulationNoten(manager: AbiturdatenManager) {
	return mount(SLaufbahnplanungZulassungSimulationNoten, {
		props: { eingabe: () => manager.daten(), faecher: () => manager.faecher(), istGesperrt: () => true, setNote: () => {} },
	});
}

function getFachfarben(wrapper: VueWrapper): Map<string, string> {
	const farben = new Map<string, string>();
	for (const zelle of wrapper.findAll<HTMLElement>("tbody td:first-child")) {
		farben.set(zelle.text(), zelle.element.style.backgroundColor);
	}
	return farben;
}

beforeAll(() => {
	new JsonCoreTypeReaderStatic().readAll();
});

describe.each([
	{ ansicht: "SchuelerAbiturZulassungTabelle", mounten: mountZulassung },
	{ ansicht: "SLaufbahnplanungZulassungSimulationNoten", mounten: mountSimulationNoten },
])("Fachfarben in $ansicht", ({ mounten }) => {

	test("Vor dem Abitur 2030 haben instrumental- und vokalpraktische Kurse die Farbe der Fachgruppe Musik", () => {
		const farben = getFachfarben(mounten(erzeugeManager(2029)));

		expect(farben.get("MU")).toMatch(/^rgb/);
		expect(farben.get("IN")).toBe(farben.get("MU"));
		expect(farben.get("VO")).toBe(farben.get("MU"));
	});

	test("Ab dem Abitur 2030 werden instrumental- und vokalpraktische Kurse grau dargestellt", () => {
		const farben = getFachfarben(mounten(erzeugeManager(2030)));

		expect(farben.get("IN")).toBe("rgb(220, 220, 220)");
		expect(farben.get("VO")).toBe("rgb(220, 220, 220)");
		expect(farben.get("MU")).toMatch(/^rgb/);
		expect(farben.get("MU")).not.toBe(farben.get("VO"));
	});

});
