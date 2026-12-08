import { beforeAll, describe, expect, test } from "vitest";
import { nextTick, ref } from "vue";

import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { CoreTypeSchulformSelectFilter } from "@ui/ui/controls/select/filter/CoreTypeSchulformSelectFilter";
import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";

describe("CoreTypeSchulformSelectFilter", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	/** Bestimmt die Kürzel der angebotenen Optionen */
	function getKuerzel(manager: CoreTypeSelectManager<any, any>): string[] {
		return [...manager.filteredOptions].map(eintrag => eintrag.kuerzel).sort();
	}

	test.each([
		[AllgemeinbildendOrganisationsformen.class, Schulform.GY, 2025, "12"],
		[AllgemeinbildendOrganisationsformen.class, Schulform.G, 2025, "124"],
		[AllgemeinbildendOrganisationsformen.class, Schulform.S, 2025, "*1234"],
		[AllgemeinbildendOrganisationsformen.class, Schulform.R, 2021, "123"],
		[AllgemeinbildendOrganisationsformen.class, Schulform.R, 2025, "12"],
		[BerufskollegOrganisationsformen.class, Schulform.BK, 2025, "ABCDEFGHIKLMOPTUV"],
		[WeiterbildungskollegOrganisationsformen.class, Schulform.WB, 2025, "TV"],
	])("Organisationsformen: nur die bei der Schulform im Schuljahr zulässigen (%#)", (clazz: any, schulform, schuljahr, expected) => {
		const manager = new CoreTypeSelectManager<any, any>({ clazz, schuljahr, schulformen: schulform, filters: [new CoreTypeSchulformSelectFilter("schulform", () => schulform)] });
		expect(getKuerzel(manager).join("")).toBe(expected);
	});

	test.each([2018, 2021, 2025])("Schulgliederungen und Klassenarten entsprechen bei allen Schulformen den Listen des Core-Types: %i", schuljahr => {
		for (const schulform of Schulform.values()) {
			const options = { schuljahr, schulformen: schulform, filters: [new CoreTypeSchulformSelectFilter("schulform", () => schulform)] };
			expect(getKuerzel(new CoreTypeSelectManager({ clazz: Schulgliederung.class, ...options })))
				.toEqual([...Schulgliederung.getBySchuljahrAndSchulform(schuljahr, schulform)].map(wert => wert.daten(schuljahr)?.kuerzel).sort());
			expect(getKuerzel(new CoreTypeSelectManager({ clazz: Klassenart.class, ...options })))
				.toEqual([...Klassenart.getBySchuljahrAndSchulform(schuljahr, schulform)].map(wert => wert.daten(schuljahr)?.kuerzel).sort());
		}
	});

	test("der Filter wird bei einem Wechsel des Schuljahres erneut angewendet", async () => {
		const schuljahr = ref(2021);
		const manager = new CoreTypeSelectManager({ clazz: AllgemeinbildendOrganisationsformen.class, schuljahr, schulformen: Schulform.R,
			filters: [new CoreTypeSchulformSelectFilter("schulform", () => Schulform.R)] });
		expect(getKuerzel(manager)).toEqual(["1", "2", "3"]);
		schuljahr.value = 2025;
		await nextTick();
		expect(getKuerzel(manager)).toEqual(["1", "2"]);
	});

});
