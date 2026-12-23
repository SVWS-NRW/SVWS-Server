import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { ArrayList } from "@core/java/util/ArrayList";

import { JahrgangModelProxy } from "~/components/schule/kataloge/jahrgaenge/modelproxy/JahrgangModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("JahrgangModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("ein im Schuljahr gültiger ASD-Jahrgang erzeugt keinen Fehler", () => {
		const model = createModel(Jahrgaenge.JAHRGANG_05.daten(2020)?.id ?? -1);
		expect(model.getFehler("idJahrgangStatistik").isEmpty()).toBe(true);
	});

	test("ein im Schuljahr noch nicht gültiger ASD-Jahrgang wird mit IJJA02 als nicht blockierender Fehler gemeldet", () => {
		const model = createModel(Jahrgaenge.JAHRGANG_05.daten(2023)?.id ?? -1);
		const fehler = [...model.getFehler("idJahrgangStatistik")];
		expect(fehler.map(f => f.getFehlercode())).toEqual(["IJJA02"]);
		expect(fehler.every(f => !f.isBlocking())).toBe(true);
	});

	test("ohne ASD-Kürzel erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", () => {
		const model = createModel(null);
		expect([...model.getFehler("idJahrgangStatistik")].map(f => f.getFehlermeldung())).toEqual(["Jahrgang ASD-Kürzel: Kein Wert vorhanden."]);
		expect(model.getBlockierendeFehler("idJahrgangStatistik").isEmpty()).toBe(false);
	});

	function createModel(idJahrgangStatistik: number | null): JahrgangModelProxy {
		const jahrgang = Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "05", kurzbezeichnung: "05", bezeichnung: "Jahrgang 5", idJahrgangStatistik, sortierung: 32000, anzahlRestabschnitte: 0, istSichtbar: true });
		return new JahrgangModelProxy(() => jahrgang, () => []);
	}

});
