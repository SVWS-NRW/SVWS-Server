import { describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { ArrayList } from "@core/java/util/ArrayList";

import { FachModelProxy } from "~/components/schule/kataloge/faecher/modelproxy/FachModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2025,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("FachModelProxy", () => {

	function createFach(id: number, kuerzel: string, bezeichnung: string): FachDaten {
		return Object.assign(new FachDaten(), { id, kuerzel, bezeichnung, kuerzelStatistik: "D", sortierung: 1 });
	}

	describe("Bezeichnung", () => {

		test("eine Bezeichnung, die bereits bei einem anderen Fach verwendet wird, ist zulässig", () => {
			const fach = createFach(1, "D", "Deutsch");
			const alleFaecher = [fach, createFach(2, "D2", "Deutsch")];
			const model = new FachModelProxy(() => fach, () => alleFaecher, 2025);
			expect(model.getFehler("bezeichnung").isEmpty()).toBe(true);
		});

		test("eine leere Bezeichnung wird weiterhin abgelehnt", () => {
			const fach = createFach(1, "D", "");
			const model = new FachModelProxy(() => fach, () => [fach], 2025);
			expect(model.getFehler("bezeichnung").isEmpty()).toBe(false);
		});

	});

});
