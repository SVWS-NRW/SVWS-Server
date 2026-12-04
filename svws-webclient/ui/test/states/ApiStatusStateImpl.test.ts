import { describe, expect, test } from "vitest";

import { ApiStatusStateImpl } from "@ui/states/ApiStatusStateImpl";

describe("Tests für ApiStatusStateImpl", () => {

	test("Ausgangszustand | Kein API-Aufruf und kein Vorgang", () => {
		const status = new ApiStatusStateImpl();
		expect(status.pending).toBe(false);
		expect(status.isPending("a")).toBe(false);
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
		expect(status.stop()).toBe(false);
		expect(status.pending).toBe(false);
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

	test("Call | Bei einem bereits laufenden API-Aufruf bleibt dieser nach dem Ende der Funktion bestehen", async () => {
		const status = new ApiStatusStateImpl();
		status.start();
		await status.call(async () => {
			expect(status.pending).toBe(true);
		});
		expect(status.pending).toBe(true);
	});

	test("Call | Setzt mit Namen nur den Vorgang während der Funktion, nicht den Schalter pending", async () => {
		const status = new ApiStatusStateImpl();
		await status.call(async () => {
			expect(status.isPending("a")).toBe(true);
			expect(status.pending).toBe(false);
		}, "a");
		expect(status.isPending("a")).toBe(false);
	});

	test("Call | Bei einem bereits laufenden Vorgang bleibt dieser nach dem Ende der Funktion bestehen", async () => {
		const status = new ApiStatusStateImpl();
		status.start("a");
		await status.call(async () => {
			expect(status.isPending("a")).toBe(true);
		}, "a");
		expect(status.isPending("a")).toBe(true);
	});

	test("Vorgänge | Laufen unabhängig voneinander und vom Schalter pending", () => {
		const status = new ApiStatusStateImpl();
		expect(status.start("a")).toBe(true);
		expect(status.start("a")).toBe(false);
		expect(status.start("b")).toBe(true);
		expect(status.pending).toBe(false);
		expect(status.start()).toBe(true);
		expect(status.stop()).toBe(true);
		expect(status.isPending("a")).toBe(true);
		expect(status.stop("a")).toBe(true);
		expect(status.stop("a")).toBe(false);
		expect(status.isPending("a")).toBe(false);
		expect(status.isPending("b")).toBe(true);
	});

	test("Reset | Setzt Schalter und Vorgänge zurück", () => {
		const status = new ApiStatusStateImpl();
		status.start();
		status.start("a");
		status.reset();
		expect(status.pending).toBe(false);
		expect(status.isPending("a")).toBe(false);
	});

});
