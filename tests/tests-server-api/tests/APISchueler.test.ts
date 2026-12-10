import { privilegedApiServer } from "@testUtils/APIUtils";
import { describe, expect, test } from "vitest";

import type { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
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
