import { describe, expect, test } from "vitest";

import { ValidatorDateFormat } from "@ui/validation/common/ValidatorDateFormat";

describe("ValidatorDateFormat", () => {

	test.each([null, undefined, ""])("der leere Wert %o ist zulässig", (data) => {
		expect(getErrorMessages(data)).toEqual([]);
	});

	test.each(["2010-06-15", "2024-02-29", "2999-12-31"])("das Datum %s ist zulässig", (data) => {
		expect(getErrorMessages(data)).toEqual([]);
	});

	test.each(["abc", "15.06.2010", "2010-06", "2010-xx-15"])("%s entspricht nicht dem ISO-Format", (data) => {
		expect(getErrorMessages(data)).toEqual(["Das Datum ist ungültig."]);
	});

	test.each(["2010-02-30", "2023-02-29", "2010-13-01", "2010-04-31"])("das Datum %s existiert nicht", (data) => {
		expect(getErrorMessages(data)).toEqual(["Das Datum ist ungültig."]);
	});

	/** Führt den Validator aus und liefert die Fehlermeldungen */
	function getErrorMessages(data: string | null | undefined): (string | null)[] {
		const validator = new ValidatorDateFormat(() => data);
		validator.run();
		return [...validator.getFehler()].map(error => error.getFehlermeldung());
	}

});
