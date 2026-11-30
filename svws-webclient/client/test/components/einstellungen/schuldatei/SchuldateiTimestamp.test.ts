import { describe, expect, test } from "vitest";

import { formatLocal, parseUtcTimestamp, toUtcTimestamp } from "~/components/einstellungen/schuldatei/SchuldateiTimestamp";

describe("Tests für die Zeitstempel der Schuldatei", () => {

	test("parseUtcTimestamp | liest den UTC-Zeitstempel des Servers", () => {
		const date = parseUtcTimestamp("2026-11-26 19:36:29.123");
		expect(date?.toISOString()).toBe("2026-11-26T19:36:29.123Z");
	});

	test("parseUtcTimestamp | liest auch den Trenner T und fehlende Millisekunden", () => {
		expect(parseUtcTimestamp("2026-11-26T19:36:29")?.toISOString()).toBe("2026-11-26T19:36:29.000Z");
	});

	test("parseUtcTimestamp | liefert für leere oder ungültige Werte null", () => {
		expect(parseUtcTimestamp("")).toBeNull();
		expect(parseUtcTimestamp("gestern")).toBeNull();
	});

	test("toUtcTimestamp | formatiert im Format des Servers", () => {
		expect(toUtcTimestamp(new Date("2026-11-26T19:36:29.123Z"))).toBe("2026-11-26 19:36:29.123");
		expect(toUtcTimestamp(new Date("2026-01-02T03:04:05.000Z"))).toBe("2026-01-02 03:04:05.000");
	});

	test("toUtcTimestamp | liest zurück, was parseUtcTimestamp liest", () => {
		const text = "2026-11-26 19:36:29.123";
		expect(toUtcTimestamp(parseUtcTimestamp(text)!)).toBe(text);
	});

	test("formatLocal | gibt für einen leeren oder ungültigen Zeitstempel einen Strich zurück", () => {
		expect(formatLocal("")).toBe("–");
		expect(formatLocal("gestern")).toBe("–");
	});

	test("formatLocal | gibt einen gültigen Zeitstempel in der lokalen Zeit zurück", () => {
		expect(formatLocal("2026-11-26 19:36:29.000")).toMatch(/2026/);
	});

});
