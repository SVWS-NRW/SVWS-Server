import { handleRequest, privilegedApiServer } from '@testUtils/APIUtils';
import { describe, expect, test } from 'vitest';

import { ArrayList } from '@core/java/util/ArrayList';

const allowDestructiveTests = process.env.MODE === 'allowDestructiveTests';

describe("APIKlassen Tests", () => {
	describe.each([{ schema: "GymAbi01" }])('gegen %s', ({ schema }) => {
		const api = privilegedApiServer;

		test('GET: Alle Klassen zum Schuljahresabschnitt 1', async () => {
			const result = await handleRequest(api, api.getListKlassenDatenBySchuljahresabschnitt, schema, 1);
			expect(result.content).toBeTruthy();
			expect(result.content?.size()).toMatchSnapshot();
		});

		test('GET: Alle Klassen zu einem Schuljahresabschnitt, der nicht existiert', async () => {
			const result = await handleRequest(api, api.getListKlassenDatenBySchuljahresabschnitt, schema, 0);
			expect(result.content).toMatchSnapshot();
		});

		test('GET: Klasse', async () => {
			const result = await handleRequest(api, api.getKlasse, schema, 13);
			expect(result.content).toMatchSnapshot();
		});

		test('GET: Klasse, die nicht existiert', async () => {
			const result = await handleRequest(api, api.getKlasse, schema, 99999);
			expect(result.error?.message).toMatchSnapshot();
			expect(result.response?.status).toMatchSnapshot();
		});

		test('GET: Unterricht einer Klasse mit den Schülern, Leistungsdaten und Kursen', async () => {
			const klasse = await api.getKlasse(schema, 348);
			const result = await api.getKlassenUnterrichtsdaten(schema, 348);
			expect(result.idKlasse).toBe(348);
			expect(result.idSchuljahresabschnitt).toBe(klasse.idSchuljahresabschnitt);
			const idsSchueler = new Set([...result.schueler].map(s => s.id));
			expect(idsSchueler).toEqual(new Set([...klasse.schueler].map(s => s.id)));
			expect([...result.leistungsdaten].every(ld => idsSchueler.has(ld.idSchueler))).toBe(true);
			const idsKurse = new Set([...result.leistungsdaten].map(ld => ld.idKurs).filter(id => id !== null));
			expect(new Set([...result.kurse].map(k => k.id))).toEqual(idsKurse);
		});

		test('GET: Unterricht einer Klasse, die nicht existiert', async () => {
			await expect(api.getKlassenUnterrichtsdaten(schema, 99999)).rejects.toHaveProperty("status", 404);
		});

		test('GET: Alle Katalog Klassenarten', async () => {
			const result = await handleRequest(api, api.getKatalogKlassenarten, schema);
			expect(result.content).toMatchSnapshot();
		});

		test.runIf(allowDestructiveTests)('POST: Neue Klasse (nur Plichtfelder)', async () => {
			const result = await handleRequest(api, api.addKlasse, { idSchuljahresabschnitt: 2, idJahrgang: 4, kuerzel: '123abc' }, schema);
			expect(result.content).toMatchSnapshot({
				id: expect.any(Number),
			});
		});

		test.runIf(allowDestructiveTests)('PATCH: Alle erlaubten Attribute einer Klasse', async () => {
			const result = await handleRequest(api, api.patchKlasse, {
				kuerzel: '06dNeu',
				idJahrgang: 2,
				parallelitaet: 'K',
				sortierung: 999,
				istSichtbar: false,
				teilstandort: 'A',
				beschreibung: 'Test Test',
				idVorgaengerklasse: 81,
				idFolgeklasse: 95,
				idAllgemeinbildendOrganisationsform: 3002000,
				idSchulgliederung: 60001000,
				idKlassenart: 6000,
				noteneingabeGesperrt: true,
				verwendungAnkreuzkompetenzen: true,
				beginnSommersemester: true,
			},
			schema, 3);

			const klasse = await handleRequest(api, api.getKlasse, schema, 3);
			expect(result.content).toEqual(klasse.content);
			expect(klasse.content).toMatchSnapshot();
		});

		test.runIf(allowDestructiveTests)('DELETE: Mehrere Klassen mit unterschiedlichen Löschergebnissen', async () => {
			const klassenIdsToDelete = new ArrayList<number>();
			klassenIdsToDelete.add(2); // Klasse kann erfolgreich gelöscht werden
			klassenIdsToDelete.add(348); // Klasse kann nicht erfolgreich gelöscht werden, weil noch Schüler verknüpft sind
			klassenIdsToDelete.add(9999); // Klasse kann nicht erfolgreich gelöscht werden, weil sie nicht existiert

			const result = await handleRequest(api, api.deleteKlassen, klassenIdsToDelete, schema);
			expect(result.content).toMatchSnapshot();

			expect((await handleRequest(api, api.getKlasse, schema, 2)).response?.status).toEqual(404);
			expect((await handleRequest(api, api.getKlasse, schema, 348)).content).toBeDefined();
		});
	});
});
