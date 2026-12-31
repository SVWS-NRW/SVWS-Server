import { describe, expect, test, vi } from "vitest";
import { nextTick } from "vue";

import { ModelProxy } from "@ui/model/ModelProxy";

import type { GenericAuswahlHost, GenericAuswahlSelectCallback } from "~/states/GenericAuswahlState";
import { GenericDatenStateImpl } from "~/states/GenericDatenStateImpl";

interface Eintrag { id: number; kuerzel: string }
interface Daten { id: number; kuerzel: string; name: string }

/** Eine Auswahl mit zwei Einträgen */
class TestAuswahl implements GenericAuswahlHost<Eintrag> {
	public readonly eintraege = new Map<number, Eintrag>([[1, { id: 1, kuerzel: "A" }], [2, { id: 2, kuerzel: "B" }]]);
	private readonly _callbacks = new Set<GenericAuswahlSelectCallback>();
	public onSelect(callback: GenericAuswahlSelectCallback): () => void {
		this._callbacks.add(callback);
		return () => this._callbacks.delete(callback);
	}
	public getEntry(id: number): Eintrag | null {
		return this.eintraege.get(id) ?? null;
	}
	public updateEntry(id: number, update: (eintrag: Eintrag) => void): void {
		const eintrag = this.eintraege.get(id);
		if (eintrag === undefined) {
			throw new Error(`Der Eintrag ${id} fehlt`);
		}
		update(eintrag);
	}
	public async select(id: number): Promise<void> {
		const applies = await Promise.all([...this._callbacks].map(callback => callback(id)));
		applies.forEach(apply => apply());
	}
}

/** Ein Daten-State, bei dem die Antwort des Servers auf den Patch mit {@link respond} ausgelöst wird */
class TestDatenState extends GenericDatenStateImpl<Eintrag, Daten> {
	private readonly _offen: Array<{ resolve: () => void, reject: (e: Error) => void }> = [];
	public readonly patches: Array<{ id: number, data: Partial<Daten> }> = [];
	public constructor(auswahl: GenericAuswahlHost<Eintrag>) {
		super(daten => daten.id, auswahl);
	}
	public ladeDaten(id: number): Promise<Daten> {
		const eintrag = this.getEintragOrException(id);
		return Promise.resolve({ id, kuerzel: eintrag.kuerzel, name: `Name ${eintrag.kuerzel}` });
	}
	protected async doPatch(data: Partial<Daten>, id: number): Promise<boolean> {
		this.patches.push({ id, data });
		await new Promise<void>((resolve, reject) => this._offen.push({ resolve, reject }));
		return true;
	}
	protected override uebernehmeInEintrag(eintrag: Eintrag, daten: Daten): void {
		eintrag.kuerzel = daten.kuerzel;
	}
	public respond(): void {
		this._offen.shift()?.resolve();
	}
	public fail(): void {
		this._offen.shift()?.reject(new Error("Fehler vom Server"));
	}
}

async function createState(): Promise<{ auswahl: TestAuswahl, state: TestDatenState }> {
	const auswahl = new TestAuswahl();
	const state = new TestDatenState(auswahl);
	await auswahl.select(1);
	return { auswahl, state };
}

describe("GenericDatenStateImpl.patch", () => {

	test("ohne Wechsel der Auswahl werden die Daten und der Eintrag der Liste angepasst", async () => {
		const { auswahl, state } = await createState();
		const daten = state.daten;
		const patch = state.patch({ kuerzel: "A2" });
		state.respond();

		expect(await patch).toBe(true);
		expect(state.daten).toBe(daten);
		expect(state.daten?.kuerzel).toBe("A2");
		expect(auswahl.eintraege.get(1)?.kuerzel).toBe("A2");
	});

	test("nach einem Wechsel der Auswahl bleibt der neue Eintrag gewählt und nur die Liste wird angepasst", async () => {
		const { auswahl, state } = await createState();
		const patch = state.patch({ kuerzel: "A2" });
		await auswahl.select(2);
		state.respond();

		expect(await patch).toBe(false);
		expect(state.daten).toEqual({ id: 2, kuerzel: "B", name: "Name B" });
		expect(state.vorherige?.id).toBe(1);
		expect(auswahl.eintraege.get(1)?.kuerzel).toBe("A2");
		expect(auswahl.eintraege.get(2)?.kuerzel).toBe("B");
	});

	test("nach einem Wechsel hin und zurück werden die neu geladenen Daten angepasst", async () => {
		const { auswahl, state } = await createState();
		const patch = state.patch({ kuerzel: "A2" });
		await auswahl.select(2);
		await auswahl.select(1);
		const daten = state.daten;
		state.respond();

		expect(await patch).toBe(true);
		expect(state.daten).toBe(daten);
		expect(state.daten?.kuerzel).toBe("A2");
	});

	test("nach dem Verlassen der Ansicht bleibt der State leer", async () => {
		const { state } = await createState();
		const patch = state.patch({ kuerzel: "A2" });
		state.reset();
		state.respond();

		expect(await patch).toBe(false);
		expect(state.daten).toBeNull();
	});

	test("ist der Eintrag nach dem Wechsel nicht mehr in der Liste, so geschieht nichts", async () => {
		const { auswahl, state } = await createState();
		const patch = state.patch({ kuerzel: "A2" });
		await auswahl.select(2);
		auswahl.eintraege.delete(1);
		state.respond();

		expect(await patch).toBe(false);
		expect(state.id).toBe(2);
	});

	test("bei zwei Patches zu verschiedenen Einträgen werden beide übernommen, auch bei vertauschten Antworten", async () => {
		const { auswahl, state } = await createState();
		const patch1 = state.patch({ kuerzel: "A2" });
		await auswahl.select(2);
		const patch2 = state.patch({ kuerzel: "B2" });
		state.respond();
		await patch1;
		state.respond();
		await patch2;

		expect(state.patches.map(p => p.id)).toEqual([1, 2]);
		expect(state.daten).toEqual({ id: 2, kuerzel: "B2", name: "Name B" });
		expect([...auswahl.eintraege.values()].map(e => e.kuerzel)).toEqual(["A2", "B2"]);
	});

	test("lehnt der Server den Patch nach dem Wechsel ab, so bleiben die Daten und die Liste unverändert", async () => {
		const { auswahl, state } = await createState();
		const patch = state.patch({ kuerzel: "A2" });
		await auswahl.select(2);
		state.fail();

		await expect(patch).rejects.toThrow("Fehler vom Server");
		expect(state.id).toBe(2);
		expect(auswahl.eintraege.get(1)?.kuerzel).toBe("A");
	});

	test("eine blockierte Eingabe wird nach dem Wechsel nicht auf den neuen Eintrag übertragen", async () => {
		const { auswahl, state } = await createState();
		const model = new ModelProxy<Daten>({
			data: () => state.datenOrException(),
			patch: async data => await state.patch(data),
			listOfAutopatchProps: ["kuerzel", "name"],
		});
		vi.spyOn(model, "isValidForPatch").mockImplementation(prop => prop !== "kuerzel");
		await model.applyToPending({ kuerzel: "ungültig" }, "kuerzel");
		const patch = model.applyToPending({ name: "neu" }, "name");
		await auswahl.select(2);
		await nextTick();
		state.respond();
		await patch;
		await nextTick();

		expect(state.patches).toEqual([{ id: 1, data: { name: "neu" } }]);
		expect(model.pending).toEqual({});
		expect(model.proxy.kuerzel).toBe("B");
	});

});
