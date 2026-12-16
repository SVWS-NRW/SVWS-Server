import { beforeAll, describe, expect, test, vi } from "vitest";

import { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { Sprachpruefung } from "@core/asd/data/schueler/Sprachpruefung";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";

import { SchuelerSprachbelegungModelProxy } from "~/components/schueler/sprachen/SchuelerSprachbelegungModelProxy";
import { SchuelerSprachpruefungModelProxy } from "~/components/schueler/sprachen/SchuelerSprachpruefungModelProxy";

describe("Jahrgänge in den ModelProxies der Sprachen", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("die Jahrgänge der Sprachbelegung werden über den ASD-Schlüssel gelesen und geschrieben, auch bei der Berufspraxisstufe", () => {
		const patch = vi.fn().mockResolvedValue(true);
		const daten = Object.assign(new Sprachbelegung(), { sprache: "E", belegungVonJahrgang: "85", belegungBisJahrgang: "85" });
		let model = new SchuelerSprachbelegungModelProxy(() => daten, () => 2025, patch);
		expect(model.belegungVonJahrgang.value).toBe(Jahrgaenge.BERUFSPRAXISSTUFE_VOLLZEIT);
		expect(model.belegungBisJahrgang.value).toBe(Jahrgaenge.BERUFSPRAXISSTUFE_VOLLZEIT);
		model.belegungBisJahrgang.value = Jahrgaenge.BERUFSPRAXISSTUFE_TEILZEIT;
		expect(patch).toHaveBeenLastCalledWith({ belegungBisJahrgang: "86" });
		model = new SchuelerSprachbelegungModelProxy(() => daten, () => 2025, patch);
		model.belegungVonJahrgang.value = Jahrgaenge.BERUFSPRAXISSTUFE_TEILZEIT;
		expect(patch).toHaveBeenLastCalledWith({ belegungVonJahrgang: "86" });
	});

	test("der Jahrgang der Sprachprüfung wird über den ASD-Schlüssel gelesen und geschrieben, auch bei der Berufspraxisstufe", () => {
		const patch = vi.fn().mockResolvedValue(true);
		const daten = Object.assign(new Sprachpruefung(), { sprache: "E", jahrgang: "85" });
		const model = new SchuelerSprachpruefungModelProxy(() => daten, () => 2025, patch);
		expect(model.jahrgang.value).toBe(Jahrgaenge.BERUFSPRAXISSTUFE_VOLLZEIT);
		model.jahrgang.value = Jahrgaenge.BERUFSPRAXISSTUFE_TEILZEIT;
		expect(patch).toHaveBeenLastCalledWith({ jahrgang: "86" });
	});

});
