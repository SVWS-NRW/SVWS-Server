import { beforeEach, describe, expect, test } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { ArrayList } from "@core/java/util/ArrayList";

import { KlassenFolgeaenderungenQuery } from "~/states/klassen/KlassenFolgeaenderungenQuery";

/** Erzeugt eine Klasse im Jahrgang 5 mit den angegebenen Schülern */
function klasse(id: number, idsSchueler: number[], werte: Partial<KlassenDaten> = {}): KlassenDaten {
	const schueler = ArrayList.of(...idsSchueler.map(idSchueler => Object.assign(new Schueler(), { id: idSchueler })));
	return Object.assign(new KlassenDaten(), { id, idJahrgang: 5, idFachklasse: null, schueler, ...werte });
}

describe("KlassenFolgeaenderungenQuery", () => {

	let query: KlassenFolgeaenderungenQuery;

	beforeEach(() => {
		query = new KlassenFolgeaenderungenQuery();
	});

	test.each([
		["eine Klasse ohne Schüler", klasse(1, []), { idJahrgang: 6, istReformpaedagogik: true }],
		["unveränderte Werte", klasse(1, [100]), { idJahrgang: 5, idFachklasse: null, istReformpaedagogik: false }],
		["andere Attribute", klasse(1, [100]), { sortierung: 4, parallelitaet: "B", teilstandort: "B" }],
		["jahrgangsübergreifend, die Schüler behalten ihren Jahrgang", klasse(1, [100]), { idJahrgang: null }],
	])("keine Abfrage: %s", async (_, daten, patch) => {
		await expect(query.confirm([daten], patch)).resolves.toBe(true);
		expect(query.info).toBeNull();
	});

	test.each<[string, Partial<KlassenDaten>]>([
		["Jahrgang", { idJahrgang: 6 }],
		["Schulgliederung", { idSchulgliederung: 1 }],
		["Fachklasse", { idFachklasse: 1 }],
		["Klassenart", { idKlassenart: 1 }],
		["Organisationsform", { idAllgemeinbildendOrganisationsform: 1 }],
		["Organisationsform", { idBerufsbildendOrganisationsform: 1 }],
		["Organisationsform", { idWeiterbildungOrganisationsform: 1 }],
		["Reformpädagogik", { istReformpaedagogik: true }],
		["Prüfungsordnung", { pruefungsordnung: "GY/APO-SI05/5-10" }],
	])("Abfrage bei Änderung: %s %o", async (bezeichnung, patch) => {
		const result = query.confirm([klasse(1, [100])], patch);
		expect(query.info).toEqual({ attribute: [bezeichnung], countKlassen: 1, countSchueler: 1 });
		query.reply(true);
		await expect(result).resolves.toBe(true);
		expect(query.info).toBeNull();
	});

	test("die Angaben enthalten nur Klassen mit Schülern und tatsächlicher Änderung", async () => {
		const result = query.confirm([klasse(1, [100, 101]), klasse(2, [102]), klasse(3, []), klasse(4, [103], { idJahrgang: 6 })], { idJahrgang: 6 });
		expect(query.info).toEqual({ attribute: ["Jahrgang"], countKlassen: 2, countSchueler: 3 });
		query.reply(false);
		await expect(result).resolves.toBe(false);
	});

	test("eine neue Abfrage bricht die offene ab", async () => {
		const first = query.confirm([klasse(1, [100])], { idJahrgang: 6 });
		await expect(query.confirm([], {})).resolves.toBe(true);
		await expect(first).resolves.toBe(false);
	});

});
