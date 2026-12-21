import { backendURL, privilegedApiServer } from "@testUtils/APIUtils";
import { afterAll, beforeAll, describe, expect, test } from "vitest";

import { ApiServer } from "@core/api/ApiServer";
import type { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { BenutzerAllgemeinCredentials } from "@core/core/data/benutzer/BenutzerAllgemeinCredentials";
import { ArrayList } from "@core/java/util/ArrayList";

describe("Schueler Tests ", () => {
	describe.each([{ schema: "GymAbi01" }])('gegen %s', ({ schema }) => {
		const api = privilegedApiServer;

		test("getSchuelerErzieher", async () => {
			const result = await api.getSchuelerErzieher(schema, 1199);
			expect(result).toMatchSnapshot();
		});

		test("getSchuelerSchulbesuch", async () => {
			const result = await api.getSchuelerSchulbesuch(schema, 1199);
			expect(result).toMatchSnapshot();
		});

		test("addSchuelerLeistungsdatenMultiple: eine leere Liste legt nichts an", async () => {
			const result = await api.addSchuelerLeistungsdatenMultiple(new ArrayList<Partial<SchuelerLeistungsdaten>>(), schema);
			expect(result.size()).toBe(0);
		});

		test("addSchuelerLeistungsdatenMultiple: ein Eintrag ohne Fach wird mit 400 abgelehnt", async () => {
			const daten = new ArrayList<Partial<SchuelerLeistungsdaten>>();
			daten.add({ lernabschnittID: 1 });
			await expect(api.addSchuelerLeistungsdatenMultiple(daten, schema)).rejects.toHaveProperty("status", 400);
		});

		test("getSchuelerStammdaten", async () => {
			const result = await api.getSchuelerStammdaten(schema, 1199);
			expect(result).toMatchSnapshot();
		});

		test("getSchuelerStammdatenMultiple: der Admin erhält die Stammdaten", async () => {
			const ids = new ArrayList<number>();
			ids.add(1199);
			const result = await api.getSchuelerStammdatenMultiple(ids, schema);
			expect(result.size()).toBe(1);
			expect(result.get(0).id).toBe(1199);
		});

		test("getSchuelerAuswahllisteFuerAbschnitt: der Admin erhält die Auswahlliste", async () => {
			const result = await api.getSchuelerAuswahllisteFuerAbschnitt(schema, 13);
			expect(result.idSchuljahresabschnitt).toBe(13);
			expect(result.schueler.size()).toBeGreaterThan(0);
		});

		describe("ohne die Kompetenz SCHUELER_INDIVIDUALDATEN_ANSEHEN", () => {
			const credentials = new BenutzerAllgemeinCredentials();
			credentials.anzeigename = "Ohne Kompetenz";
			credentials.benutzername = `ohne-kompetenz-${Date.now().toString(36)}`;
			credentials.password = "geheim";
			const apiOhneKompetenz = new ApiServer(backendURL, credentials.benutzername, credentials.password);
			let idBenutzer: number | undefined = undefined;

			beforeAll(async () => {
				const benutzer = await api.createBenutzerAllgemein(credentials, schema);
				idBenutzer = benutzer.id;
			});

			afterAll(async () => {
				if (idBenutzer !== undefined) {
					const ids = new ArrayList<number>();
					ids.add(idBenutzer);
					await api.removeBenutzerMenge(ids, schema);
				}
			});

			test("getSchuelerStammdaten wird mit 403 abgelehnt", async () => {
				await expect(apiOhneKompetenz.getSchuelerStammdaten(schema, 1199)).rejects.toHaveProperty("status", 403);
			});

			test("getSchuelerStammdatenMultiple wird mit 403 abgelehnt", async () => {
				const ids = new ArrayList<number>();
				ids.add(1199);
				await expect(apiOhneKompetenz.getSchuelerStammdatenMultiple(ids, schema)).rejects.toHaveProperty("status", 403);
			});

			test("getSchuelerAuswahllisteFuerAbschnitt wird mit 403 abgelehnt", async () => {
				await expect(apiOhneKompetenz.getSchuelerAuswahllisteFuerAbschnitt(schema, 13)).rejects.toHaveProperty("status", 403);
			});
		});

		test("getSchuelerFuerAbschnitt", async () => {
			const result = await api.getSchuelerFuerAbschnitt(schema, 13);
			expect(result).toMatchSnapshot();
		});

		test("getSchuelerAktuell", async () => {
			const result = await api.getSchuelerAktuell(schema);
			expect(result).toMatchSnapshot();
		});

		test("getFahrschuelerarten", async () => {
			const result = await api.getFahrschuelerarten(schema);
			expect(result).toMatchSnapshot();
		});

		test("getSchuelerFoerderschwerpunkte", async () => {
			const result = await api.getKatalogFoerderschwerpunkte(schema);
			expect(result).toMatchSnapshot();
		});
	});
});
