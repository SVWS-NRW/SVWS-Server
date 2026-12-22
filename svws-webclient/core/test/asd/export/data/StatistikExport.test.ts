import { describe, expect, it } from "vitest";

import { LehrerStatistikExport } from "@core/asd/export/data/LehrerStatistikExport";
import { StatistikExport } from "@core/asd/export/data/StatistikExport";

describe("StatistikExport", () => {

	it("wird ohne Verlust in JSON umgewandelt und zurückgelesen", () => {
		const export1 = new StatistikExport();
		export1.schuleStatistikExport.schulNr = 123456;
		export1.schuleStatistikExport.schulform = "GY";
		const lehrer = new LehrerStatistikExport();
		lehrer.kuerzel = "ABC";
		lehrer.nachname = "Mustermann";
		export1.lehrerStatistikExport.add(lehrer);

		const json = StatistikExport.transpilerToJSON(export1);
		const export2 = StatistikExport.transpilerFromJSON(json);

		expect(export2.schuleStatistikExport.schulNr).toBe(123456);
		expect(export2.schuleStatistikExport.schulform).toBe("GY");
		expect(export2.lehrerStatistikExport.size()).toBe(1);
		expect(export2.lehrerStatistikExport.get(0).kuerzel).toBe("ABC");
		expect(export2.lehrerStatistikExport.get(0).nachname).toBe("Mustermann");
		expect(StatistikExport.transpilerToJSON(export2)).toBe(json);
	});

});
