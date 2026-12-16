import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import type { Component } from "vue";

import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";
import SvwsUiSelect from "@ui/ui/controls/SvwsUiSelect.vue";

import SchuelerSprachbelegung from "~/components/schueler/sprachen/SchuelerSprachbelegung.vue";
import SchuelerSprachpruefungFeststellungspruefung from "~/components/schueler/sprachen/SchuelerSprachpruefungFeststellungspruefung.vue";
import SchuelerSprachpruefungHerkunftssprachlich from "~/components/schueler/sprachen/SchuelerSprachpruefungHerkunftssprachlich.vue";
import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerSprachenState } from "~/states/schueler/SchuelerSprachenState";

const SCHULJAHR = 2025;

/** Die ID des schuleigenen Jahrgangs des ausgewählten Schülers, er verweist auf die Berufspraxisstufe (Statistik-Jahrgang 85) */
const ID_JAHRGANG_BV = 7;

const context = vi.hoisted(() => ({
	schulform: null as unknown,
	sprachen: null as unknown,
	jahrgaengeById: new Map<number, unknown>(),
}));

vi.mock("~/router/Api", () => ({ api: { server: {}, schema: "test" } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: context.schulform }) }));
vi.mock("@ui/states/ServerState", () => ({ useServerState: () => ({ hasDev: false }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: context.jahrgaengeById } }) }));
vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({
	useSchuelerAuswahlState: () => ({
		selected: { id: 42, idJahrgang: ID_JAHRGANG_BV, idSchulgliederung: -1 },
		schuljahresabschnitt: { schuljahr: SCHULJAHR },
		sprachen: context.sprachen,
	}),
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

/** Die Komponenten mit dem Namen der Methode zum Hinzufügen und dem Attribut, das mit dem Jahrgang des Schülers vorbelegt wird */
const components: [string, Component, string, string][] = [
	["Sprachbelegung", SchuelerSprachbelegung, "addSprachbelegung", "belegungVonJahrgang"],
	["herkunftssprachliche Prüfung", SchuelerSprachpruefungHerkunftssprachlich, "addSprachpruefung", "jahrgang"],
	["Feststellungsprüfung", SchuelerSprachpruefungFeststellungspruefung, "addSprachpruefung", "jahrgang"],
];

describe("Vorbelegung des Jahrgangs beim Hinzufügen von Sprachbelegungen und Sprachprüfungen", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.sprachen = new SchuelerSprachenState(auswahl);
		context.jahrgaengeById.clear();
		context.jahrgaengeById.set(ID_JAHRGANG_BV, Object.assign(new JahrgangsDaten(), {
			id: ID_JAHRGANG_BV, kuerzel: "BV", idJahrgangStatistik: Jahrgaenge.BERUFSPRAXISSTUFE_VOLLZEIT.daten(SCHULJAHR)!.id,
		}));
	});

	/** Fügt über die Auswahl „Hinzufügen...“ die erste angebotene Sprache hinzu und gibt die übergebenen Daten zurück */
	async function add(component: Component, addMethod: string): Promise<Record<string, unknown>> {
		const addFn = vi.fn().mockResolvedValue(null);
		const wrapper = mount(component, {
			props: {
				sprachbelegungen: () => new ArrayList(), sprachpruefungen: () => new ArrayList(), patchSprachbelegung: vi.fn(),
				patchSprachpruefung: vi.fn(), removeSprachbelegungen: vi.fn(), removeSprachpruefungen: vi.fn(), readonly: false, [addMethod]: addFn,
			},
		});
		const select = wrapper.findAllComponents(SvwsUiSelect)[0];
		select.vm.$emit("update:modelValue", (select.props() as { items: string[] }).items[0]);
		await flushPromises();
		expect(addFn).toHaveBeenCalledOnce();
		return addFn.mock.calls[0][0] as Record<string, unknown>;
	}

	test.each(components)("%s: an der Förderschule wird der Schlüssel des Statistik-Jahrgangs übernommen, in der Berufspraxisstufe 85",
		async (_name, component, addMethod, attribute) => {
			context.schulform = Schulform.S;
			expect((await add(component, addMethod))[attribute]).toBe("85");
		});

	test.each(components)("%s: am Berufskolleg wird kein Jahrgang vorbelegt", async (_name, component, addMethod, attribute) => {
		context.schulform = Schulform.BK;
		expect((await add(component, addMethod))[attribute]).toBeUndefined();
	});

});
