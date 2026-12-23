import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { FoerderschwerpunktEintrag } from "@core/core/data/schule/FoerderschwerpunktEintrag";
import { ArrayList } from "@core/java/util/ArrayList";
import type { FoerderschwerpunkteListeManager } from "@ui/ui/manager/kataloge/FoerderschwerpunkteListeManager";

import { FoerderschwerpunkteModelProxy } from "~/components/schule/kataloge/foerderschwerpunkte/modelproxy/FoerderschwerpunkteModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("FoerderschwerpunkteModelProxy", () => {

	const manager = { liste: { list: () => [] } } as unknown as FoerderschwerpunkteListeManager;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("ein Kürzel, das im Schuljahr nicht gültig ist, wird mit IFA02 gemeldet", () => {
		expect(getAsdFehlercodes("PE")).toEqual(["IFA02"]);
	});

	test("ein im Schuljahr gültiges Kürzel erzeugt keinen ASD-Fehler", () => {
		expect(getAsdFehlercodes("LB")).toEqual([]);
	});

	test("ein unbekanntes Kürzel wird mit IFA00 gemeldet", () => {
		expect(getAsdFehlercodes("UNBEKANNT")).toEqual(["IFA00"]);
	});

	test("ohne ASD-Kürzel erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", () => {
		const model = createModel("");
		expect([...model.getFehler("kuerzelStatistik")].map(f => f.getFehlermeldung())).toEqual(["Förderschwerpunkt: Kein Wert vorhanden."]);
		expect(model.getBlockierendeFehler("kuerzelStatistik").isEmpty()).toBe(false);
	});

	function createModel(kuerzelStatistik: string): FoerderschwerpunkteModelProxy {
		const eintrag = Object.assign(new FoerderschwerpunktEintrag(), { id: 1, bezeichnung: "Förderschwerpunkt", kuerzelStatistik, sortierung: 32000, istSichtbar: true });
		return new FoerderschwerpunkteModelProxy(() => eintrag, () => manager);
	}

	function getAsdFehlercodes(kuerzelStatistik: string): string[] {
		const model = createModel(kuerzelStatistik);
		return [...model.getFehler("kuerzelStatistik")]
			.filter(f => !f.isBlocking())
			.map(f => f.getFehlercode());
	}

});
