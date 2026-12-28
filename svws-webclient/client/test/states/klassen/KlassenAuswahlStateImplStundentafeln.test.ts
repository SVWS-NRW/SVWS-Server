import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { OpenApiError } from "@core/api/OpenApiError";
import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { KlassenAuswahlStateImpl } from "~/states/klassen/KlassenAuswahlStateImpl";
import type { StundentafelnListeState } from "~/states/StundentafelnListeState";

const server = vi.hoisted(() => ({ transferStundentafel: vi.fn() }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute: vi.fn() } }));

/** Belegt die geladenen Stundentafeln direkt, da für das Laden über update() weitere States nötig wären */
function setStundentafeln(liste: StundentafelnListeState, ...stundentafeln: Stundentafel[]): void {
	(liste as unknown as { setPatchedState: (patch: { stundentafeln: List<Stundentafel> }) => void }).setPatchedState({ stundentafeln: ArrayList.of(...stundentafeln) });
}

type TransferCall = [{ idStundentafel: number, idsKlassen: ArrayList<number> }, string, number];

/**
 * Prüft die Übernahme der Fächer einer Stundentafel in die Leistungsdaten der Schüler von Klassen.
 */
describe("KlassenAuswahlStateImpl: Stundentafel zuweisen", () => {

	let state: KlassenAuswahlStateImpl;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor dem State geladen werden
		await import("~/router/error/RouteError");
		state = (await import("~/states/klassen/KlassenAuswahlStateImpl")).klassenAuswahlStateImpl;
	}, 120_000);

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("assignStundentafel: Überträgt die Stundentafel für die ausgewählte Klasse in deren Schuljahresabschnitt", async () => {
		const response = new StundentafelTransferResponse();
		server.transferStundentafel.mockResolvedValue(response);
		vi.spyOn(state.stammdaten, "datenOrException").mockReturnValue(Object.assign(new KlassenDaten(), { id: 7, idSchuljahresabschnitt: 17 }));

		// Die Methode wird als Prop an das Modal übergeben und muss daher auch ohne Bindung an den State funktionieren
		const assign = state.assignStundentafel;
		expect(await assign(1)).toBe(response);

		const [request, schema, idAbschnitt] = server.transferStundentafel.mock.calls[0] as TransferCall;
		expect(request.idStundentafel).toBe(1);
		expect([...request.idsKlassen]).toEqual([7]);
		expect(schema).toBe("test");
		expect(idAbschnitt).toBe(17);
	});

	test("assignStundentafel: Aktualisiert danach den Unterricht der Klasse, falls er geladen ist", async () => {
		server.transferStundentafel.mockResolvedValue(new StundentafelTransferResponse());
		vi.spyOn(state.stammdaten, "datenOrException").mockReturnValue(Object.assign(new KlassenDaten(), { id: 7, idSchuljahresabschnitt: 17 }));
		const reload = vi.spyOn(state.unterrichtsdaten, "reload").mockResolvedValue();
		const hasDaten = vi.spyOn(state.unterrichtsdaten, "hasDaten", "get").mockReturnValue(false);

		await state.assignStundentafel(1);
		expect(reload).not.toHaveBeenCalled();

		hasDaten.mockReturnValue(true);
		await state.assignStundentafel(1);
		expect(reload).toHaveBeenCalledTimes(1);
		hasDaten.mockRestore();
		reload.mockRestore();
	});

	test("assignStundentafeln: Übernimmt je Stundentafel alle Klassen in einem Aufruf und protokolliert Erfolg und Fehler je Stundentafel", async () => {
		const response = new StundentafelTransferResponse();
		response.leistungsdaten.add(new SchuelerLeistungsdaten());
		response.idsSchuelerFachVorhanden.add(501);
		server.transferStundentafel.mockResolvedValueOnce(response).mockRejectedValueOnce(new Error("Keine Berechtigung"));

		const [success, logs] = await state.assignStundentafeln([
			{ idKlasse: 7, kuerzel: "5a", idStundentafel: 1, bezeichnung: "Tafel A" },
			{ idKlasse: 8, kuerzel: "5b", idStundentafel: 2, bezeichnung: "Tafel B" },
			{ idKlasse: 9, kuerzel: "5c", idStundentafel: 1, bezeichnung: "Tafel A" },
		], 17);

		const calls = server.transferStundentafel.mock.calls as TransferCall[];
		expect(calls.map(([r, , idAbschnitt]) => `${r.idStundentafel}:${[...r.idsKlassen].join(",")}@${idAbschnitt}`)).toEqual(["1:7,9@17", "2:8@17"]);
		expect(success).toBe(false);
		expect([...logs]).toEqual([
			"Klassen 5a, 5c (Tafel A): 1 Leistungsdaten angelegt, bei 1 Schülern waren Fächer bereits vorhanden.",
			"Klasse 5b (Tafel B): Fehler bei der Übernahme: Keine Berechtigung",
		]);
	});

	test("assignStundentafeln: Erhalten alle Klassen dieselbe Stundentafel, so genügt ein Aufruf", async () => {
		server.transferStundentafel.mockResolvedValue(new StundentafelTransferResponse());

		const [success, logs] = await state.assignStundentafeln([
			{ idKlasse: 7, kuerzel: "5a", idStundentafel: 1, bezeichnung: "Tafel A" },
			{ idKlasse: 8, kuerzel: "5b", idStundentafel: 1, bezeichnung: "Tafel A" },
		], 17);

		expect(server.transferStundentafel).toHaveBeenCalledTimes(1);
		expect(success).toBe(true);
		expect([...logs]).toEqual(["Klassen 5a, 5b (Tafel A): 0 Leistungsdaten angelegt."]);
	});

	test("assignStundentafeln: Bei einem Fehler des Servers steht dessen Meldung im Protokoll", async () => {
		const response = new Response("Der Benutzer hat keine funktionsbezogene Kompetenz für die Klasse.", { status: 403 });
		server.transferStundentafel.mockRejectedValueOnce(new OpenApiError(response, "Fetch failed"));

		const [success, logs] = await state.assignStundentafeln([{ idKlasse: 7, kuerzel: "5a", idStundentafel: 1, bezeichnung: "Tafel A" }], 17);

		expect(success).toBe(false);
		expect([...logs]).toEqual(["Klasse 5a (Tafel A): Fehler bei der Übernahme: Der Benutzer hat keine funktionsbezogene Kompetenz für die Klasse."]);
	});

	test("assignStundentafeln: Ohne Meldung des Servers steht der Status-Code im Protokoll", async () => {
		server.transferStundentafel.mockRejectedValueOnce(new OpenApiError(new Response("", { status: 500 }), "Fetch failed"));

		const [, logs] = await state.assignStundentafeln([{ idKlasse: 7, kuerzel: "5a", idStundentafel: 1, bezeichnung: "Tafel A" }], 17);

		expect([...logs]).toEqual(["Klasse 5a (Tafel A): Fehler bei der Übernahme: Status-Code 500"]);
	});

	test("reset: Die geladenen Stundentafeln werden verworfen", () => {
		const stundentafel = Object.assign(new Stundentafel(), { id: 1, idJahrgang: 5, bezeichnung: "Tafel A", istSichtbar: true });
		setStundentafeln(state.stundentafeln, stundentafel);
		expect(state.stundentafeln.getStundentafeln(5, null, null)).toEqual([stundentafel]);

		state.reset();

		expect(state.stundentafeln.getStundentafeln(5, null, null)).toEqual([]);
	});

});
