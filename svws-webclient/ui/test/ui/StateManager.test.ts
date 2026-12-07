import { describe, expect, it } from "vitest";

import { StateManager } from "@ui/ui/StateManager";

interface TestState {
	zaehler: number;
	liste: string[];
	map: Map<string, number>;
}

/** StateManager mit Factory für den Default-State */
class FactoryManager extends StateManager<TestState> {

	public constructor() {
		super(() => ({ zaehler: 0, liste: [], map: new Map() }));
	}

	public get aktuellerState(): TestState {
		return this.state;
	}

	/** Simuliert Update des Defaults, z.B. nach dem Laden von Daten (siehe `init()` in den *StateImpl-Klassen) */
	public patchDefault(patch: Partial<TestState>): void {
		this.setPatchedDefaultState(patch);
	}

	public patch(patch: Partial<TestState>): void {
		this.setPatchedState(patch);
	}

	/** Mutiert den aktuellen State in place, ohne eine neue Referenz zu erzeugen */
	public patchInPlace(patch: Partial<TestState>): void {
		this.setPatchedState(patch, false);
	}
}

describe("StateManager", () => {

	it("verwendet als initialen State das Ergebnis der Factory und nicht die Factory selbst", () => {
		const manager = new FactoryManager();
		expect(typeof manager.aktuellerState).toBe("object");
		expect(manager.aktuellerState.zaehler).toBe(0);
		expect(manager.aktuellerState.map.size).toBe(0);
	});

	it("erzeugt bei jedem Zurücksetzen neue Collections", () => {
		const manager = new FactoryManager();
		const vorher = manager.aktuellerState.map;
		manager.reset();
		expect(manager.aktuellerState.map).not.toBe(vorher);
		expect(manager.aktuellerState.map.size).toBe(0);
	});

	it("verändert den Default nicht, wenn eine Collection des aktuellen States in place mutiert wird", () => {
		const manager = new FactoryManager();
		// wie init(): Default mit Patch setzen, danach die Map des aktuellen States befüllen
		manager.patchDefault({ zaehler: 1 });
		manager.aktuellerState.map.set("a", 1);
		manager.aktuellerState.liste.push("a");

		manager.reset();

		expect(manager.aktuellerState.zaehler).toBe(0);
		expect(manager.aktuellerState.map.size).toBe(0);
		expect(manager.aktuellerState.liste).toHaveLength(0);
	});

	it("verändert den Default nicht, wenn der Start-State in place gepatcht wird", () => {
		const manager = new FactoryManager();
		// ohne reset() oder setPatchedDefaultState ist der aktuelle State noch der Start-State aus der Factory
		manager.patchInPlace({ zaehler: 7 });
		manager.aktuellerState.liste.push("a");

		manager.reset();

		expect(manager.aktuellerState.zaehler).toBe(0);
		expect(manager.aktuellerState.liste).toHaveLength(0);
	});

	it("setzt bei setPatchedDefaultState nur die gepatchten Felder, der Rest kommt frisch aus der Factory", () => {
		const manager = new FactoryManager();
		manager.patch({ liste: ["x"] });
		manager.patchDefault({ zaehler: 5 });
		expect(manager.aktuellerState.zaehler).toBe(5);
		expect(manager.aktuellerState.liste).toHaveLength(0);
	});

	it("lässt zwei Instanzen keine Collections teilen", () => {
		const a = new FactoryManager();
		const b = new FactoryManager();
		a.aktuellerState.map.set("a", 1);
		expect(b.aktuellerState.map.size).toBe(0);
	});
});
