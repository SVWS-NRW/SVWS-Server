import { beforeAll, describe, expect, test, vi } from "vitest";

import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerPersonalabschnittsdatenModelProxy } from "~/components/lehrer/personaldaten/modelproxy/LehrerPersonalabschnittsdatenModelProxy";

vi.mock("~/states/AbschnittStateImpl", () => ({ abschnittStateImpl: { auswahl: { id: 1, schuljahr: 2020 } } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2020 } }));

describe("LehrerPersonalabschnittsdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function createModel(daten: Partial<LehrerPersonalabschnittsdaten>): LehrerPersonalabschnittsdatenModelProxy {
		const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
		const kontext = new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		const abschnittsdaten = Object.assign(new LehrerPersonalabschnittsdaten(), { id: 1, idLehrer: 1, idSchuljahresabschnitt: 1 }, daten);
		const stammdaten = Object.assign(new LehrerStammdaten(), { id: 1, nachname: "Mustermann", vorname: "Max" });
		return new LehrerPersonalabschnittsdatenModelProxy(() => abschnittsdaten, () => kontext, () => stammdaten);
	}

	test("ohne Rechtsverhältnis erscheint nur die ASD-Meldung LPPR00, das Speichern bleibt blockiert", () => {
		const model = createModel({ idRechtsverhaeltnis: null });
		expect([...model.getFehler("idRechtsverhaeltnis")].map(f => f.getFehlermeldung())).toEqual(["Lehrer Rechtsverhältnis: Das Feld darf nicht leer sein."]);
		expect(model.getBlockierendeFehler("idRechtsverhaeltnis").isEmpty()).toBe(false);
	});

});
