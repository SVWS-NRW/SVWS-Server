import { beforeAll, describe, expect, test } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";

import { getKursarten, getKursartenSchulform } from "~/utils/helfer";

describe("getKursartenSchulform", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("liefert nur die an der Schulform zulässigen Kursarten mit den Bezeichnungen aus getKursarten", () => {
		const gy = getKursartenSchulform(2024, Schulform.GY);
		expect(gy.has("GK")).toBe(true);
		expect(gy.has("LK")).toBe(true);
		expect(gy.has("E")).toBe(false);
		expect(gy.get("GK")).toBe(getKursarten(2024).get("GK"));
		expect(getKursartenSchulform(2024, Schulform.GE).has("E")).toBe(true);
	});

	test("berücksichtigt die Gültigkeit im Schuljahr", () => {
		expect(getKursartenSchulform(2024, Schulform.GY).has("DFK")).toBe(true);
		expect(getKursartenSchulform(2026, Schulform.GY).has("DFK")).toBe(false);
	});

	test("liefert ohne Schulform keine Kursarten", () => {
		expect(getKursartenSchulform(2024, null).size).toBe(0);
	});

});
