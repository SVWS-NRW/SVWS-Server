import { privilegedApiServer } from "@testUtils/APIUtils";
import { describe, expect, test } from "vitest";

import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { LehrerUnterrichtDeleteRequest } from "@core/core/data/lehrer/LehrerUnterrichtDeleteRequest";
import { LehrerUnterrichtKursartRequest } from "@core/core/data/lehrer/LehrerUnterrichtKursartRequest";
import { LehrerUnterrichtLehrerRequest } from "@core/core/data/lehrer/LehrerUnterrichtLehrerRequest";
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

		test("patchLehrerUnterrichtLehrer: ungültige Anfragen werden abgelehnt", async () => {
			const daten = new LehrerUnterrichtLehrerRequest();
			daten.idLehrer = 76;
			daten.idLehrerNeu = 76;
			daten.idKlasse = 1;
			daten.idFach = 1;
			await expect(api.patchLehrerUnterrichtLehrer(daten, schema, 13)).rejects.toHaveProperty("status", 400);
			daten.idLehrerNeu = null;
			await expect(api.patchLehrerUnterrichtLehrer(daten, schema, 99999)).rejects.toHaveProperty("status", 404);
			daten.idLehrer = 99999;
			await expect(api.patchLehrerUnterrichtLehrer(daten, schema, 13)).rejects.toHaveProperty("status", 404);
		});

		test("patchLehrerUnterrichtKursart: ungültige Anfragen werden beim Prüfen und beim Ändern abgelehnt", async () => {
			const daten = new LehrerUnterrichtKursartRequest();
			daten.idLehrer = 76;
			daten.idKlasse = 1;
			daten.idFach = 99999;
			daten.kursart = "PUK";
			daten.kursartNeu = "PUK";
			const expectStatus = async (idSchuljahresabschnitt: number, status: number) => {
				await expect(api.checkLehrerUnterrichtKursart(daten, schema, idSchuljahresabschnitt)).rejects.toHaveProperty("status", status);
				await expect(api.patchLehrerUnterrichtKursart(daten, schema, idSchuljahresabschnitt)).rejects.toHaveProperty("status", status);
			};
			// gleiche Kursart
			await expectStatus(13, 400);
			// unbekannter Schuljahresabschnitt
			daten.kursartNeu = "PUT";
			await expectStatus(99999, 404);
			// unbekannter Unterricht
			await expectStatus(13, 404);
		});

		test("deleteLehrerUnterricht: ungültige Anfragen werden abgelehnt", async () => {
			const daten = new LehrerUnterrichtDeleteRequest();
			daten.idLehrer = 76;
			await expect(api.checkDeleteLehrerUnterricht(daten, schema, 13)).rejects.toHaveProperty("status", 400);
			daten.idKlasse = 1;
			daten.idFach = 1;
			await expect(api.checkDeleteLehrerUnterricht(daten, schema, 99999)).rejects.toHaveProperty("status", 404);
			daten.idLehrer = 99999;
			await expect(api.deleteLehrerUnterricht(daten, schema, 13)).rejects.toHaveProperty("status", 404);
		});

		test.runIf(allowDestructiveTests)("patchLehrerUnterrichtLehrer: ersetzt die Kursleitung samt Fachlehrer und stellt sie wieder her", async () => {
			const alle = await api.getLehrerUnterrichtsdatenAlle(schema, 13);
			const kurs = [...alle.kurse].find(k => k.idLehrer !== null);
			expect(kurs).toBeDefined();
			const idAlt = kurs!.idLehrer!;
			const weitere = new Set([...kurs!.weitereLehrer].map(kl => kl.idLehrer));
			const neu = [...await api.getLehrer(schema)].find(l => (l.id !== idAlt) && !weitere.has(l.id));
			expect(neu).toBeDefined();
			const daten = new LehrerUnterrichtLehrerRequest();
			daten.idLehrer = idAlt;
			daten.idLehrerNeu = neu!.id;
			daten.idKurs = kurs!.id;
			await api.patchLehrerUnterrichtLehrer(daten, schema, 13);
			expect((await api.getKurs(schema, kurs!.id)).idLehrer).toBe(neu!.id);
			// Die bisherige Lehrkraft ist nicht mehr Fachlehrer in den Leistungsdaten des Kurses
			const danach = await api.getLehrerUnterrichtsdaten(schema, idAlt, 13);
			expect([...danach.leistungsdaten].some(ld => (ld.kursID === kurs!.id) && (ld.lehrerID === idAlt))).toBe(false);
			daten.idLehrer = neu!.id;
			daten.idLehrerNeu = idAlt;
			await api.patchLehrerUnterrichtLehrer(daten, schema, 13);
			expect((await api.getKurs(schema, kurs!.id)).idLehrer).toBe(idAlt);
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

		test.runIf(allowDestructiveTests)("deleteLehrerUnterricht: entfernt den zuvor angelegten Klassenunterricht ohne Noten", async () => {
			// Der vorige Test hat für Lehrkraft 76 Klassenunterricht in Fach 193 (PUK) angelegt
			const vorher = await api.getLehrerUnterrichtsdaten(schema, 76, 13);
			const klassen = new Map([...vorher.lernabschnitte].map(la => [la.id, la.klassenID]));
			const leistungen = [...vorher.leistungsdaten].filter(ld => (ld.kursID === null) && (ld.fachID === 193) && (ld.kursart === "PUK") && (ld.lehrerID === 76));
			expect(leistungen.length).toBeGreaterThan(0);
			const idKlasse = klassen.get(leistungen[0].lernabschnittID)!;
			const erwartet = leistungen.filter(ld => klassen.get(ld.lernabschnittID) === idKlasse).map(ld => ld.id).sort((a, b) => a - b);
			const daten = new LehrerUnterrichtDeleteRequest();
			daten.idLehrer = 76;
			daten.idKlasse = idKlasse;
			daten.idFach = 193;
			daten.kursart = "PUK";
			const pruefung = await api.checkDeleteLehrerUnterricht(daten, schema, 13);
			expect(pruefung.idsLeistungsdaten.toArray().sort((a, b) => (a as number) - (b as number))).toEqual(erwartet);
			expect(pruefung.idsSchuelerMitNoten.size()).toBe(0);
			const ergebnis = await api.deleteLehrerUnterricht(daten, schema, 13);
			expect(ergebnis.istKursEntfernt).toBe(false);
			const danach = await api.getLehrerUnterrichtsdaten(schema, 76, 13);
			expect([...danach.leistungsdaten].some(ld => erwartet.includes(ld.id))).toBe(false);
		});

	});

});
