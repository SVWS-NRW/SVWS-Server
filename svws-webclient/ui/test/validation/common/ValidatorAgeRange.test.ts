import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";

import { ValidatorAgeRange } from "@ui/validation/common/ValidatorAgeRange";

const MIN_AGE = 3;
const MAX_AGE = 50;

describe("ValidatorAgeRange", () => {

	beforeEach(() => {
		vi.useFakeTimers({ toFake: ["Date"] });
		vi.setSystemTime(new Date(2026, 5, 15));
	});

	afterEach(() => {
		vi.useRealTimers();
	});

	test.each([
		{ geburtsdatum: "2023-06-15", reason: "der 3. Geburtstag ist heute" },
		{ geburtsdatum: "1976-06-15", reason: "der 50. Geburtstag ist heute" },
		{ geburtsdatum: "1975-06-16", reason: "der 51. Geburtstag ist morgen" },
	])("$geburtsdatum ist zulässig, $reason", ({ geburtsdatum }) => {
		expect(getErrorMessages(geburtsdatum)).toEqual([]);
	});

	test.each([
		{ geburtsdatum: "2023-06-16", reason: "der 3. Geburtstag ist morgen", message: "Das Mindestalter ist 3 Jahre." },
		{ geburtsdatum: "2026-06-15", reason: "die Geburt ist heute", message: "Das Mindestalter ist 3 Jahre." },
		{ geburtsdatum: "1975-06-15", reason: "der 51. Geburtstag ist heute", message: "Das Höchstalter ist 50 Jahre." },
		{ geburtsdatum: "2026-06-16", reason: "das Datum ist morgen", message: "Das Datum liegt in der Zukunft." },
	])("$geburtsdatum ist unzulässig, $reason", ({ geburtsdatum, message }) => {
		expect(getErrorMessages(geburtsdatum)).toEqual([message]);
	});

	test.each([null, undefined, "", "abc", "15.06.2010", "2010-02-30"])("beim leeren oder ungültigen Datum %o wird kein Alter geprüft", (geburtsdatum) => {
		expect(getErrorMessages(geburtsdatum)).toEqual([]);
	});

	test("ohne Untergrenze ist jedes Alter bis zur Obergrenze zulässig", () => {
		expect(getErrorMessages("2026-06-15", null, MAX_AGE)).toEqual([]);
		expect(getErrorMessages("1975-06-15", null, MAX_AGE)).toEqual(["Das Höchstalter ist 50 Jahre."]);
	});

	test("ohne Obergrenze ist jedes Alter ab der Untergrenze zulässig", () => {
		expect(getErrorMessages("1900-01-01", MIN_AGE, null)).toEqual([]);
		expect(getErrorMessages("2023-06-16", MIN_AGE, null)).toEqual(["Das Mindestalter ist 3 Jahre."]);
	});

	test("ohne Grenzen ist nur ein Datum in der Zukunft unzulässig", () => {
		expect(getErrorMessages("2026-06-15", null, null)).toEqual([]);
		expect(getErrorMessages("2026-06-16", null, null)).toEqual(["Das Datum liegt in der Zukunft."]);
	});

	/** Führt den Validator aus und liefert die Fehlermeldungen */
	function getErrorMessages(geburtsdatum: string | null | undefined, minAge: number | null = MIN_AGE, maxAge: number | null = MAX_AGE): (string | null)[] {
		const validator = new ValidatorAgeRange(() => geburtsdatum, minAge, maxAge);
		validator.run();
		return [...validator.getFehler()].map(error => error.getFehlermeldung());
	}

});
