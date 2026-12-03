import { describe, expect, test } from "vitest";

import { ApiStatusStateImpl } from "@ui/states/ApiStatusStateImpl";

describe("Tests für ApiStatusStateImpl", () => {

	test("Ausgangszustand | Kein API-Aufruf, kein Fehler und kein Vorgang", () => {
		const status = new ApiStatusStateImpl();
		expect(status.pending).toBe(false);
		expect(status.hasError).toBe(false);
		expect(status.error).toBeUndefined();
		expect(status.isOperationPending("a")).toBe(false);
	});

	test("Start und Stop | Setzen und Beenden den laufenden API-Aufruf", () => {
		const status = new ApiStatusStateImpl();
		expect(status.start()).toBe(true);
		expect(status.pending).toBe(true);
		expect(status.stop()).toBe(true);
		expect(status.pending).toBe(false);
	});

	test("Start | Ein zweiter Start wird abgelehnt, solange ein API-Aufruf läuft", () => {
		const status = new ApiStatusStateImpl();
		status.start();
		expect(status.start()).toBe(false);
		expect(status.pending).toBe(true);
	});

	test("Stop | Ohne laufenden API-Aufruf wird nichts geändert", () => {
		const status = new ApiStatusStateImpl();
		expect(status.stop(new Error("Fehler"))).toBe(false);
		expect(status.hasError).toBe(false);
	});

	test("Fehler | Wird beim Stop gemerkt und beim nächsten Start verworfen", () => {
		const status = new ApiStatusStateImpl();
		const fehler = new Error("Fehler");
		status.start();
		status.stop(fehler);
		expect(status.hasError).toBe(true);
		expect(status.error).toBe(fehler);
		status.start();
		expect(status.hasError).toBe(false);
	});

	test("Call | Setzt den API-Status während der Funktion und gibt deren Ergebnis zurück", async () => {
		const status = new ApiStatusStateImpl();
		const ergebnis = await status.call(async () => {
			expect(status.pending).toBe(true);
			return 42;
		});
		expect(ergebnis).toBe(42);
		expect(status.pending).toBe(false);
	});

	test("Call | Beendet den API-Status auch im Fehlerfall und gibt den Fehler weiter", async () => {
		const status = new ApiStatusStateImpl();
		await expect(status.call(async () => {
			throw new Error("Fehler");
		})).rejects.toThrow("Fehler");
		expect(status.pending).toBe(false);
	});

	test("Vorgänge | Laufen unabhängig voneinander und vom Schalter pending", () => {
		const status = new ApiStatusStateImpl();
		expect(status.startOperation("a")).toBe(true);
		expect(status.startOperation("a")).toBe(false);
		expect(status.startOperation("b")).toBe(true);
		expect(status.pending).toBe(false);
		expect(status.start()).toBe(true);
		expect(status.stop()).toBe(true);
		expect(status.isOperationPending("a")).toBe(true);
		expect(status.stopOperation("a")).toBe(true);
		expect(status.stopOperation("a")).toBe(false);
		expect(status.isOperationPending("a")).toBe(false);
		expect(status.isOperationPending("b")).toBe(true);
	});

	test("Reset | Setzt Schalter, Fehler und Vorgänge zurück", () => {
		const status = new ApiStatusStateImpl();
		status.start();
		status.stop(new Error("Fehler"));
		status.start();
		status.startOperation("a");
		status.reset();
		expect(status.pending).toBe(false);
		expect(status.hasError).toBe(false);
		expect(status.isOperationPending("a")).toBe(false);
	});

});
