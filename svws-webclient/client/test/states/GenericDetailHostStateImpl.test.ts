import { describe, expect, test } from "vitest";

import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { GenericAuswahlHost, GenericAuswahlSelectCallback } from "~/states/GenericAuswahlState";
import { GenericDetailHostStateImpl } from "~/states/GenericDetailHostStateImpl";
import { GenericDetailListStateImpl } from "~/states/GenericDetailListStateImpl";

interface Eintrag { id: number }
interface Detail { id: number; idAuswahl: number; text: string }

/** Eine Auswahl, die die angehängten Callbacks sammelt und einen Wechsel der Auswahl wie der Auswahl-State ausführt */
class TestAuswahl implements GenericAuswahlHost<Eintrag> {
	public readonly callbacks = new Set<GenericAuswahlSelectCallback>();
	public onSelect(callback: GenericAuswahlSelectCallback): () => void {
		this.callbacks.add(callback);
		return () => this.callbacks.delete(callback);
	}
	public getEntry(id: number): Eintrag | null {
		return { id };
	}
	public updateEntry(): void {
		// nichts zu tun
	}
	public async select(id: number | null): Promise<void> {
		const applies = await Promise.all([...this.callbacks].map(callback => callback(id)));
		applies.forEach(apply => apply());
	}
}

/** Eine Detail-Liste, die zu jeder Auswahl zwei Einträge liefert und die Ladevorgänge zählt */
class TestDetails extends GenericDetailListStateImpl<Detail> {
	public geladen: number[] = [];
	public fehler = false;
	public constructor() {
		super(d => d.id);
	}
	protected async loadEntries(idAuswahl: number): Promise<List<Detail>> {
		if (this.fehler) {
			throw new Error("Laden fehlgeschlagen");
		}
		this.geladen.push(idAuswahl);
		return ArrayList.of({ id: 1, idAuswahl, text: "a" }, { id: 2, idAuswahl, text: "b" });
	}
}

class TestHost extends GenericDetailHostStateImpl<Eintrag> {
	public readonly details = new TestDetails();
	public readonly weitere = new TestDetails();
	public erlaubt = true;
	public constructor(auswahl: GenericAuswahlHost<Eintrag>) {
		super(auswahl);
		this.registerChild(this.details);
		this.registerChild(this.weitere);
	}
	protected override hasPermission(): boolean {
		return this.erlaubt;
	}
}

describe("Tests für GenericDetailHostStateImpl", () => {

	test("Ohne Aktivierung | Der Rahmen hängt sich nicht an die Auswahl und lädt nichts", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		expect(auswahl.callbacks.size).toBe(0);
		await auswahl.select(1);
		expect(host.hasDaten).toBe(false);
		expect(host.details.geladen).toEqual([]);
		expect(host.details.entries.isEmpty()).toBe(true);
	});

	test("Aktivierung | Lädt alle Detail-States zu der ID und hängt sich an die Auswahl", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		expect(host.id).toBe(5);
		expect(host.isActive).toBe(true);
		expect(host.details.entries.size()).toBe(2);
		expect(host.details.entries.get(0).idAuswahl).toBe(5);
		expect(host.weitere.entries.get(0).idAuswahl).toBe(5);
		expect(auswahl.callbacks.size).toBe(1);
	});

	test("Wechsel der Auswahl | Lädt die Detail-States zu der neuen Auswahl nach", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		await auswahl.select(6);
		expect(host.id).toBe(6);
		expect(host.details.entries.get(0).idAuswahl).toBe(6);
		expect(host.weitere.entries.get(0).idAuswahl).toBe(6);
		expect(host.details.geladen).toEqual([5, 6]);
	});

	test("Auswahl entfernt | Setzt die Detail-States zurück", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		await auswahl.select(null);
		expect(host.hasDaten).toBe(false);
		expect(host.details.entries.isEmpty()).toBe(true);
	});

	test("Deaktivierung | Verwirft die Daten, setzt die Detail-States zurück und folgt der Auswahl nicht mehr", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		host.deactivate();
		expect(host.hasDaten).toBe(false);
		expect(host.isActive).toBe(false);
		expect(host.details.entries.isEmpty()).toBe(true);
		expect(host.weitere.entries.isEmpty()).toBe(true);
		await auswahl.select(6);
		expect(host.details.geladen).toEqual([5]);
	});

	test("Ohne Berechtigung | Die Aktivierung lädt nichts und der Rahmen bleibt inaktiv", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		host.erlaubt = false;
		await host.activate(5);
		expect(host.isActive).toBe(false);
		expect(host.hasDaten).toBe(false);
		expect(host.details.geladen).toEqual([]);
	});

	test("Laden scheitert | Der Zustand bleibt unverändert und der Rahmen folgt der Auswahl nicht", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		host.deactivate();
		host.weitere.fehler = true;
		await expect(host.activate(6)).rejects.toThrow();
		expect(host.hasDaten).toBe(false);
		expect(host.details.entries.isEmpty()).toBe(true);
		expect(host.isActive).toBe(false);
	});

	test("Wechsel scheitert | Keiner der Detail-States übernimmt Daten der neuen Auswahl", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		host.weitere.fehler = true;
		await expect(auswahl.select(6)).rejects.toThrow();
		expect(host.id).toBe(5);
		expect(host.details.entries.get(0).idAuswahl).toBe(5);
	});

	test("Zurücksetzen | Verwirft die Daten, bleibt aber an die Auswahl angehängt", async () => {
		const auswahl = new TestAuswahl();
		const host = new TestHost(auswahl);
		await host.activate(5);
		host.reset();
		expect(host.hasDaten).toBe(false);
		expect(() => host.idOrException()).toThrow();
		expect(host.details.entries.isEmpty()).toBe(true);
		expect(host.isActive).toBe(true);
		await auswahl.select(6);
		expect(host.idOrException()).toBe(6);
	});


});
