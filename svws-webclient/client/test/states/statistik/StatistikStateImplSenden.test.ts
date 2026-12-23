import { beforeEach, describe, expect, test, vi } from "vitest";

import { OpenApiError } from "@core/api/OpenApiError";
import { OperationResponse } from "@core/core/data/OperationResponse";

import { StatistikStateImpl } from "~/states/statistik/StatistikStateImpl";

/** Die API-Aufrufe und die Auswahl-States als eigene Mocks */
const mocks = vi.hoisted(() => ({
	sendStatistik: vi.fn(),
	auswahlImpl: { init: vi.fn() },
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("~/router/RouteManager", () => ({
	RouteManager: { doRoute: vi.fn() },
}));

vi.mock("~/states/SchuleStateImpl", () => ({
	schuleStateImpl: { abschnitt: { id: 2 } },
}));

vi.mock("~/states/klassen/KlassenAuswahlStateImpl", () => ({ klassenAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/kurse/KurseAuswahlStateImpl", () => ({ kurseAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/lehrer/LehrerAuswahlStateImpl", () => ({ lehrerAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/schueler/SchuelerAuswahlStateImpl", () => ({ schuelerAuswahlStateImpl: mocks.auswahlImpl }));

describe("Tests für das Senden der Statistik im StatistikStateImpl", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Senden | Bei Erfolg wird die Antwort des Servers zurückgegeben", async () => {
		const response = new OperationResponse();
		response.success = true;
		mocks.sendStatistik.mockResolvedValueOnce(response);
		expect(await new StatistikStateImpl().sendStatistik()).toBe(response);
		expect(mocks.sendStatistik).toHaveBeenCalledExactlyOnceWith("test");
	});

	test("Senden | Bei einem Fehler wird die Meldung aus der Antwort des Servers zurückgegeben", async () => {
		const response = new Response('{"success":false,"log":["Fehlende Berechtigung"]}', { status: 502 });
		mocks.sendStatistik.mockRejectedValueOnce(new OpenApiError(response, "Fetch failed"));
		const result = await new StatistikStateImpl().sendStatistik();
		expect(result.success).toBe(false);
		expect([...result.log]).toEqual(["Fehlende Berechtigung"]);
	});

	test.each([
		["Antwort ohne OperationResponse", new OpenApiError(new Response("", { status: 403 }), "Fetch failed"), "Fetch failed"],
		["Fehler ohne Antwort", new OpenApiError(new Error("Netzwerk"), "Keine Verbindung"), "Keine Verbindung"],
		["Unbekannter Fehler", "kaputt", "unbekannt"],
	])("Senden | %s ergibt eine allgemeine Fehlermeldung", async (_, fehler, meldung) => {
		mocks.sendStatistik.mockRejectedValueOnce(fehler);
		const result = await new StatistikStateImpl().sendStatistik();
		expect(result.success).toBe(false);
		expect([...result.log]).toEqual([`Unerwarteter Fehler bei der Statistikabgabe: ${meldung}`]);
	});

});
