import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";

import { KlassenDatenModelProxy } from "~/components/klassen/KlassenDatenModelProxy";

vi.mock("~/states/klassen/KlassenAuswahlState", () => {
	const jahrgaenge = [{ id: 5, kuerzel: "05" }, { id: 6, kuerzel: "06" }, { id: 7, kuerzel: "E3" }];
	return { useKlassenAuswahlState: () => ({ jahrgaenge: { list: () => jahrgaenge, get: (id: number) => jahrgaenge.find(jahrgang => jahrgang.id === id) ?? null } }) };
});
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({}) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2025 } }) }));

describe("KlassenDatenModelProxy", () => {

	const patch = vi.fn();
	let model: KlassenDatenModelProxy;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.resetAllMocks();
		const klasse = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", parallelitaet: "A", idJahrgang: 5, idFachklasse: 100 });
		model = new KlassenDatenModelProxy(() => klasse, () => [], ["parallelitaet", "idJahrgang", "idFachklasse", "istReformpaedagogik"], patch);
	});

	test("die Auswahl --- entfernt die Parallelität", () => {
		patch.mockResolvedValue(true);
		model.parallelitaet.value = "---";
		expect(patch).toHaveBeenCalledExactlyOnceWith({ parallelitaet: null });
		expect(model.parallelitaet.value).toBe("---");
		model.parallelitaet.value = "B";
		expect(patch).toHaveBeenLastCalledWith({ parallelitaet: "B" });
	});

	test("eine abgelehnte Übernahme in die Lernabschnitte wird zurückgenommen, andere ausstehende Änderungen bleiben", async () => {
		patch.mockResolvedValue(false);
		model.proxy.beschreibung = "Neu";
		model.proxy.idJahrgang = 6;
		await vi.waitFor(() => expect(model.proxy.idJahrgang).toBe(5));
		model.proxy.idFachklasse = null;
		await vi.waitFor(() => expect(model.proxy.idFachklasse).toBe(100));
		model.proxy.istReformpaedagogik = true;
		await vi.waitFor(() => expect(model.proxy.istReformpaedagogik).toBe(false));
		expect(model.pending).toEqual({ beschreibung: "Neu" });
	});

	test("ohne Jahrgang ist die Klasse jahrgangsübergreifend, dies steht auch zur Auswahl", () => {
		patch.mockResolvedValue(true);
		const jahrgangsuebergreifend = model.jahrgaenge.value.getFirst();
		expect([...model.jahrgaenge.value].map(jahrgang => jahrgang.kuerzel)).toEqual([null, "05", "06"]);
		expect(model.jahrgang.value?.id).toBe(5);
		model.jahrgang.value = jahrgangsuebergreifend;
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idJahrgang: null });
		expect(model.jahrgang.value).toBe(jahrgangsuebergreifend);
	});

	test("die Werte der Kataloge sind Einträge, ohne gültige ID ist nichts ausgewählt", () => {
		expect(model.schulgliederung.value).toBeNull();
		expect(model.klassenart.value).toBeNull();
		expect(model.teilstandort.value).toBeNull();
		const eintrag = AllgemeinbildendOrganisationsformen.GANZTAG.daten(2025);
		model.organisationsformAllgemeinbildend.value = eintrag;
		expect(model.proxy.idAllgemeinbildendOrganisationsform).toBe(eintrag?.id);
		expect(model.organisationsformAllgemeinbildend.value).toBe(eintrag);
	});

});
