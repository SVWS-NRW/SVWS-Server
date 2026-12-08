import { beforeAll, describe, expect, test, vi } from "vitest";
import { ref } from "vue";

import { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { GenericAuswahlGruppenprozessHost } from "~/states/GenericAuswahlState";
import { SchuelerStammdatenBereich } from "~/states/schueler/SchuelerStammdatenBereich";

vi.mock("~/router/Api", () => ({
	api: {
		server: {
			getSchuelerStammdatenMultiple: vi.fn(async (ids: List<number>) => ArrayList.of(...[...ids].map(id => Object.assign(new SchuelerStammdaten(), { id })))),
		},
		schema: "test",
		status: { start: vi.fn(), stop: vi.fn() },
	},
}));

vi.mock("~/states/SchuleStateImpl", () => ({
	schuleStateImpl: { schuljahr: 2020 },
}));

const jahr = new Date().getFullYear();
const MIN = jahr + 1 - 100;
const MAX = jahr + 1;

describe("SchuelerStammdatenBereich", () => {

	/** Meldet einen Bereich für die Schüler mit den IDs 1 und 2 an */
	async function registered(): Promise<SchuelerStammdatenBereich> {
		const host: GenericAuswahlGruppenprozessHost<any> = {
			getEntry: id => ({ id, nachname: "Nachname" + id, vorname: "Vorname" + id }),
			getMultiSelection: () => ArrayList.of(1, 2),
			commit: vi.fn(),
		};
		const bereich = new SchuelerStammdatenBereich();
		await bereich.anmelden(host, host.getMultiSelection());
		return bereich;
	}

	test.each(["aufnahmedatum", "religionabmeldung", "religionanmeldung"] as const)("%s: eine gelöschte Eingabe nimmt die Änderung zurück, das bewusste Leeren bleibt ausstehend", async attr => {
		const { model } = await registered();
		model[attr].value = "2021-08-01";
		expect(model.pending).toEqual({ [attr]: "2021-08-01" });
		model[attr].value = "";
		expect(model.hasPending).toBe(false);
		model.setPending(attr, null);
		model[attr].value = null;
		expect(model.pending).toEqual({ [attr]: null });
	});

	describe("Validierung des Zuzugsjahres", () => {

		test("ein gültiges Zuzugsjahr wird als ausstehende Änderung gesetzt, das Speichern bleibt möglich", async () => {
			const bereich = await registered();
			bereich.model.zuzugsjahr.value = 2015;
			expect(bereich.model.pending.zuzugsjahr).toBe(2015);
			expect(bereich.model.getFehler("zuzugsjahr").isEmpty()).toBe(true);
			expect(bereich.isPatchAllowed).toBe(true);
		});

		test.each([MIN, MAX])("die Grenze %i ist gültig", async grenze => {
			const bereich = await registered();
			bereich.model.zuzugsjahr.value = grenze;
			expect(bereich.isPatchAllowed).toBe(true);
		});

		test.each([
			[MIN - 1, `Der Wert muss mindestens ${MIN} sein.`],
			[MAX + 1, `Der Wert darf höchstens ${MAX} sein.`],
		])("das ungültige Zuzugsjahr %i bleibt ausstehend, zeigt den Fehler am Feld und sperrt das Speichern mit Hinweis", async (ungueltig, meldung) => {
			const bereich = await registered();
			bereich.model.zuzugsjahr.value = ungueltig;
			expect(bereich.model.pending.zuzugsjahr).toBe(ungueltig);
			expect([...bereich.model.getFehler("zuzugsjahr")].map(f => f.getFehlermeldung())).toEqual([meldung]);
			expect(bereich.isPatchAllowed).toBe(false);
			expect(bereich.patchHinweise).toEqual([`Zuzugsjahr: ${meldung}`]);
		});

		test("ein gültiges Zuzugsjahr hebt die Sperre wieder auf", async () => {
			const bereich = await registered();
			bereich.model.zuzugsjahr.value = MAX + 1;
			bereich.model.zuzugsjahr.value = 2015;
			expect(bereich.isPatchAllowed).toBe(true);
		});

		test("eine gelöschte Eingabe nimmt die Änderung zurück und hebt die Sperre auf, das bewusste Leeren bleibt ausstehend", async () => {
			const bereich = await registered();
			const { model } = bereich;
			model.zuzugsjahr.value = MAX + 1;
			model.zuzugsjahr.value = null;
			expect(model.hasPending).toBe(false);
			expect(bereich.isPatchAllowed).toBe(true);
			model.setPending("zuzugsjahr", null);
			model.zuzugsjahr.value = null;
			expect(model.pending).toEqual({ zuzugsjahr: null });
		});

		test("das Entfernen der ausstehenden Änderung (z.B. über den Gruppenprozess-Wrapper) hebt die Sperre auf", async () => {
			const bereich = await registered();
			bereich.model.zuzugsjahr.value = MAX + 1;
			bereich.model.removePending("zuzugsjahr");
			expect(bereich.isPatchAllowed).toBe(true);
		});

		test("die betroffenen Schüler werden mit Nachname und Vorname bezeichnet", async () => {
			const bereich = await registered();
			expect(bereich.model.bezeichnung(1)).toBe("Nachname1, Vorname1");
		});

	});

	describe("resetMigrationshintergrund", () => {

		test("verwirft die ausstehenden Änderungen aller Felder zum Migrationshintergrund und damit auch die Fehler des Zuzugsjahres", async () => {
			const bereich = await registered();
			bereich.model.setPending("idGeburtsland", 5);
			bereich.model.setPending("idVerkehrspracheFamilie", 6);
			bereich.model.setPending("idGeburtslandMutter", 7);
			bereich.model.setPending("idGeburtslandVater", 8);
			bereich.model.zuzugsjahr.value = MAX + 1;
			bereich.resetMigrationshintergrund();
			expect(bereich.model.pending).toEqual({});
			expect(bereich.isPatchAllowed).toBe(true);
		});

		test("lässt ausstehende Änderungen anderer Felder unberührt", () => {
			const bereich = new SchuelerStammdatenBereich();
			bereich.model.setPending("istVolljaehrig", true);
			bereich.model.setPending("idGeburtsland", 5);
			bereich.resetMigrationshintergrund();
			expect(bereich.model.pending).toEqual({ istVolljaehrig: true });
		});

	});

	describe("Bindungen nach dem Abmelden", () => {

		beforeAll(() => {
			new JsonCoreTypeReaderStatic().readAll();
		});

		/** Die Mehrfachauswahl ist reaktiv wie im Auswahl-State, damit die Bindungen des Proxys bei einer Änderung neu berechnet werden */
		const auswahl = ref([1, 2]);
		const host: GenericAuswahlGruppenprozessHost<any> = {
			getEntry: id => ({ id, status: 2 }),
			getMultiSelection: () => ArrayList.of(...auswahl.value),
			commit: vi.fn(),
		};

		test("alleExtern eines nicht angemeldeten Bereiches wirft keinen Fehler", () => {
			const bereich = new SchuelerStammdatenBereich();
			expect(() => bereich.model.alleExtern.value).not.toThrow();
		});

		test("alleExtern wirft nach dem Abmelden keinen Fehler, z.B. beim Verlassen der Gruppenprozesse (Auswahl aufheben)", async () => {
			const bereich = new SchuelerStammdatenBereich();
			await bereich.anmelden(host, host.getMultiSelection());
			expect(() => bereich.model.alleExtern.value).not.toThrow();
			bereich.abmelden();
			auswahl.value = []; // Der Auswahl-State hebt die Mehrfachauswahl nach dem Verlassen der Gruppenprozesse auf
			expect(() => bereich.model.alleExtern.value).not.toThrow();
		});

	});

});
