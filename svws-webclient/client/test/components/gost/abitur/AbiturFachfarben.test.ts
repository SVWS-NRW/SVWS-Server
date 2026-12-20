import { mount, type VueWrapper } from "@vue/test-utils";
import { beforeAll, describe, expect, test, vi } from "vitest";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { AbiturdatenManager } from "@core/core/abschluss/gost/AbiturdatenManager";
import { GostBelegpruefungsArt } from "@core/core/abschluss/gost/GostBelegpruefungsArt";
import { Abiturdaten } from "@core/core/data/gost/Abiturdaten";
import { AbiturFachbelegung } from "@core/core/data/gost/AbiturFachbelegung";
import { GostFach } from "@core/core/data/gost/GostFach";
import { GostJahrgangsdaten } from "@core/core/data/gost/GostJahrgangsdaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { GostFaecherManager } from "@core/core/utils/gost/GostFaecherManager";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashMap } from "@core/java/util/HashMap";

import GostAbiturNoteneingabe from "~/components/gost/abitur/GostAbiturNoteneingabe.vue";
import SchuelerAbiturPruefungsuebersichtTabelle from "~/components/schueler/abitur/SchuelerAbiturPruefungsuebersichtTabelle.vue";

const student = vi.hoisted(() => ({ id: 1, nachname: "Muster", vorname: "Max" }));

vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({
	useSchuelerAuswahlState: () => ({ selected: student }),
}));

vi.mock("@ui/states/ServerState", () => ({
	useServerState: () => ({ hasDev: false }),
}));

const kuerzelList = ["MU", "IN", "VO"];

/**
 * Erzeugt Abiturdaten, in denen Musik sowie instrumental- und vokalpraktischer Kurs als Abiturfächer gesetzt sind. Das ist ab dem
 * Abitur 2030 regulär nicht möglich, kann aber in uneinheitlichen Daten vorkommen.
 */
function createManager(abiturjahr: number): AbiturdatenManager {
	const abiturdaten = new Abiturdaten();
	abiturdaten.schuelerID = student.id;
	abiturdaten.abiturjahr = abiturjahr;
	abiturdaten.schuljahrAbitur = abiturjahr - 1;
	abiturdaten.block1Zulassung = true;
	const faecherManager = new GostFaecherManager(abiturjahr - 1);
	for (const [index, kuerzel] of kuerzelList.entries()) {
		const fach = new GostFach();
		fach.id = index + 1;
		fach.kuerzel = kuerzel;
		fach.kuerzelAnzeige = kuerzel;
		fach.bezeichnung = kuerzel;
		faecherManager.add(fach);
		const belegung = new AbiturFachbelegung();
		belegung.fachID = fach.id;
		belegung.letzteKursart = "GK";
		belegung.abiturFach = index + 3;
		abiturdaten.fachbelegungen.add(belegung);
	}
	const jahrgangsdaten = new GostJahrgangsdaten();
	jahrgangsdaten.abiturjahr = abiturjahr;
	return new AbiturdatenManager(abiturdaten, jahrgangsdaten, faecherManager, GostBelegpruefungsArt.GESAMT);
}

function mountPruefungsuebersicht(manager: AbiturdatenManager): VueWrapper {
	return mount(SchuelerAbiturPruefungsuebersichtTabelle, { props: { manager: () => manager, updateAbiturpruefungsdaten: async () => {} } });
}

function mountNoteneingabe(manager: AbiturdatenManager): VueWrapper {
	const schueler = new SchuelerListeEintrag();
	schueler.id = student.id;
	schueler.nachname = student.nachname;
	schueler.vorname = student.vorname;
	const schuelerListe = new ArrayList<SchuelerListeEintrag>();
	schuelerListe.add(schueler);
	const managerMap = new HashMap<number, AbiturdatenManager>();
	managerMap.put(student.id, manager);
	return mount(GostAbiturNoteneingabe, {
		props: { schuelerListe, mapLehrer: new HashMap<number, LehrerListeEintrag>(), mapKurse: new HashMap<number, KursDaten>(), managerMap: () => managerMap, updateAbiturpruefungsdaten: async () => {} },
	});
}

function getFachfarben(wrapper: VueWrapper): Map<string, string> {
	const result = new Map<string, string>();
	for (const cell of wrapper.findAll<HTMLElement>("tbody td:nth-child(2)")) {
		result.set(cell.text(), cell.element.style.backgroundColor);
	}
	return result;
}

beforeAll(() => {
	new JsonCoreTypeReaderStatic().readAll();
});

describe.each([
	{ ansicht: "SchuelerAbiturPruefungsuebersichtTabelle", mountView: mountPruefungsuebersicht },
	{ ansicht: "GostAbiturNoteneingabe", mountView: mountNoteneingabe },
])("Fachfarben in $ansicht", ({ mountView }) => {

	test("Vor dem Abitur 2030 haben instrumental- und vokalpraktische Kurse die Farbe der Fachgruppe Musik", () => {
		const colors = getFachfarben(mountView(createManager(2029)));

		expect(colors.get("MU")).toMatch(/^rgb/);
		expect(colors.get("IN")).toBe(colors.get("MU"));
		expect(colors.get("VO")).toBe(colors.get("MU"));
	});

	test("Ab dem Abitur 2030 werden instrumental- und vokalpraktische Kurse grau dargestellt", () => {
		const colors = getFachfarben(mountView(createManager(2030)));

		expect(colors.get("IN")).toBe("rgb(220, 220, 220)");
		expect(colors.get("VO")).toBe("rgb(220, 220, 220)");
		expect(colors.get("MU")).toMatch(/^rgb/);
		expect(colors.get("MU")).not.toBe(colors.get("VO"));
	});

});
