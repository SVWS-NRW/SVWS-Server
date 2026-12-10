import { privilegedApiServer } from "@testUtils/APIUtils";
import { describe, expect, test } from "vitest";

import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { ArrayList } from "@core/java/util/ArrayList";

const allowDestructiveTests = process.env.MODE === 'allowDestructiveTests';

describe("Lehrer Unterrichte Tests ", () => {
	describe.each([{ schema: "GymAbi01" }])('gegen %s', ({ schema }) => {
		const api = privilegedApiServer;

		test("getLehrerUnterrichtsdaten", async () => {
			const result = await api.getLehrerUnterrichtsdaten(schema, 76, 13);
			expect(result.idSchuljahresabschnitt).toBe(13);
			expect(result.idsLehrer.toArray()).toEqual([76]);
			const idsLernabschnitte = new Set<number>();
			for (const la of result.lernabschnitte) {
				idsLernabschnitte.add(la.id);
			}
			for (const ld of result.leistungsdaten) {
				expect(idsLernabschnitte.has(ld.lernabschnittID)).toBe(true);
			}
		});

		test("getLehrerUnterrichtsdatenMultiple: doppelte IDs werden einmal berücksichtigt", async () => {
			const einzeln = await api.getLehrerUnterrichtsdaten(schema, 76, 13);
			const ids = new ArrayList<number>();
			ids.add(76);
			ids.add(76);
			const result = await api.getLehrerUnterrichtsdatenMultiple(ids, schema, 13);
			expect(result.idsLehrer.toArray()).toEqual([76]);
			expect(result.klassen.size()).toBe(einzeln.klassen.size());
			expect(result.kurse.size()).toBe(einzeln.kurse.size());
			expect(result.leistungsdaten.size()).toBe(einzeln.leistungsdaten.size());
		});

		test("checkLehrerUnterricht: ohne Schüler wird nichts angelegt", async () => {
			const daten = new LehrerUnterrichtCreateRequest();
			daten.idLehrer = 76;
			daten.idFach = 1;
			const result = await api.checkLehrerUnterricht(daten, schema, 13);
			expect(result.idsSchuelerAnzulegen.size()).toBe(0);
			expect(result.leistungsdaten.size()).toBe(0);
		});

		test("checkLehrerUnterricht: unbekannter Schuljahresabschnitt liefert 404", async () => {
			const daten = new LehrerUnterrichtCreateRequest();
			daten.idLehrer = 76;
			daten.idFach = 1;
			await expect(api.checkLehrerUnterricht(daten, schema, 99999)).rejects.toHaveProperty("status", 404);
		});

		test("getLehrerUnterrichtsdatenAlle", async () => {
			const einzeln = await api.getLehrerUnterrichtsdaten(schema, 76, 13);
			const result = await api.getLehrerUnterrichtsdatenAlle(schema, 13);
			expect(result.kurse.size()).toBeGreaterThan(0);
			expect(result.kurse.size()).toBeGreaterThanOrEqual(einzeln.kurse.size());
			expect(result.leistungsdaten.size()).toBeGreaterThanOrEqual(einzeln.leistungsdaten.size());
		});

		test("getLehrerUnterrichtsdaten: unbekannter Lehrer oder Schuljahresabschnitt liefert 404", async () => {
			await expect(api.getLehrerUnterrichtsdaten(schema, 99999, 13)).rejects.toHaveProperty("status", 404);
			await expect(api.getLehrerUnterrichtsdatenAlle(schema, 99999)).rejects.toHaveProperty("status", 404);
		});

		test.runIf(allowDestructiveTests)("addLehrerUnterricht: legt Klassenunterricht für mehrere Schüler in einer Transaktion an", async () => {
			const daten = new LehrerUnterrichtCreateRequest();
			daten.idLehrer = 76;
			daten.idFach = 193;
			daten.kursart = "PUK";
			daten.wochenstunden = 2;
			daten.idsSchueler.add(1087);
			daten.idsSchueler.add(1091);
			const result = await api.addLehrerUnterricht(daten, schema, 13);
			expect(result.idsSchuelerAnzulegen.toArray()).toEqual([1087, 1091]);
			expect(result.leistungsdaten.size()).toBe(2);
			expect(result.leistungsdaten.get(0).id).not.toBe(result.leistungsdaten.get(1).id);
		});

	});

});
