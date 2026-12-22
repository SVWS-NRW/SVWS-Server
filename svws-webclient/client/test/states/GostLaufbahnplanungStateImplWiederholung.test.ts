import { beforeEach, describe, expect, test, vi } from "vitest";

import { GostSchuelerFachwahl } from "@core/core/data/gost/GostSchuelerFachwahl";
import { GostSchuelerWiederholung } from "@core/core/data/gost/GostSchuelerWiederholung";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";

import { GostLaufbahnplanungStateImpl } from "~/states/GostLaufbahnplanungStateImpl";

const server = vi.hoisted(() => ({
	getGostSchuelerWiederholung: vi.fn(),
	patchGostSchuelerFachwahl: vi.fn(),
	patchGostSchuelerFachwahlAktuellePlanung: vi.fn(),
	getGostSchuelerLaufbahnplanung: vi.fn(),
	getGostSchuelerLaufbahnplanungAktuellePlanung: vi.fn(),
}));

vi.mock("~/router/Api", () => ({ api: { schema: "test", server } }));

/** Ein Abiturjahrgang, in den der Schüler wechseln soll. */
const ABITURJAHR = 2030;

/** Erlaubt dem Test, den Zustand einer geöffneten Laufbahnplanung direkt zu setzen. */
class TestState extends GostLaufbahnplanungStateImpl {

	public oeffne(abiturjahrWiederholung: number | null, aktuellePlanung: boolean, idSchueler = 1) {
		const auswahlSchueler = new SchuelerListeEintrag();
		auswahlSchueler.id = idSchueler;
		const wiederholung = new GostSchuelerWiederholung();
		wiederholung.idSchueler = idSchueler;
		wiederholung.abiturjahr = abiturjahrWiederholung;
		this.setPatchedState({ mode: 'schueler', auswahlSchueler, wiederholung, aktuellePlanung });
	}

}

/**
 * Liefert den Stand einer Wiederholung, wie ihn der Server meldet.
 *
 * @param abiturjahr                 das Abiturjahr der Wiederholung oder null, wenn keine besteht
 * @param abiturjahrLernabschnitt    das Abiturjahr des aktuellen Lernabschnitts
 * @param wechselEntfaellt           true, wenn die Wiederholung entfällt
 *
 * @returns der Stand
 */
function stand(abiturjahr: number | null, abiturjahrLernabschnitt: number, wechselEntfaellt = false): GostSchuelerWiederholung {
	const wiederholung = new GostSchuelerWiederholung();
	wiederholung.idSchueler = 1;
	wiederholung.abiturjahr = abiturjahr;
	wiederholung.abiturjahrLernabschnitt = abiturjahrLernabschnitt;
	wiederholung.wechselEntfaellt = wechselEntfaellt;
	return wiederholung;
}

/**
 * Die Planung einer Wiederholung darf nur geändert werden, solange die Wiederholung besteht oder übernommen ist. Nach dem Verwerfen
 * würde die Änderung sonst in der Laufbahnplanung des bisherigen Jahrgangs landen.
 */
describe("GostLaufbahnplanungStateImpl: Änderung der Planung einer Wiederholung", () => {

	beforeEach(() => {
		vi.resetAllMocks();
	});

	test("Eine verworfene Wiederholung verhindert die Änderung", async () => {
		const state = new TestState();
		state.oeffne(ABITURJAHR, false);
		server.getGostSchuelerWiederholung.mockResolvedValue(stand(null, ABITURJAHR - 1));

		await expect(state.setWahl(10, new GostSchuelerFachwahl())).rejects.toBeInstanceOf(UserNotificationException);
		expect(server.patchGostSchuelerFachwahl).not.toHaveBeenCalled();
	});

	test("Eine entfallene, noch nicht verworfene Wiederholung verhindert die Änderung", async () => {
		const state = new TestState();
		state.oeffne(ABITURJAHR, false);
		server.getGostSchuelerWiederholung.mockResolvedValue(stand(ABITURJAHR, ABITURJAHR - 1, true));

		await expect(state.setWahl(10, new GostSchuelerFachwahl())).rejects.toBeInstanceOf(UserNotificationException);
		expect(server.patchGostSchuelerFachwahl).not.toHaveBeenCalled();
	});

	test("Eine bestehende Wiederholung erlaubt die Änderung", async () => {
		const state = new TestState();
		state.oeffne(ABITURJAHR, false);
		server.getGostSchuelerWiederholung.mockResolvedValue(stand(ABITURJAHR, ABITURJAHR - 1));

		await state.setWahl(10, new GostSchuelerFachwahl());
		expect(server.patchGostSchuelerFachwahl).toHaveBeenCalledOnce();
	});

	test("Eine übernommene Wiederholung erlaubt die Änderung, weil die Planung schon zu ihrem Jahrgang gehört", async () => {
		const state = new TestState();
		state.oeffne(ABITURJAHR, false);
		server.getGostSchuelerWiederholung.mockResolvedValue(stand(null, ABITURJAHR));

		await state.setWahl(10, new GostSchuelerFachwahl());
		expect(server.patchGostSchuelerFachwahl).toHaveBeenCalledOnce();
	});

	test("Wechselt während der Abfrage der Schüler, wird nichts gesendet", async () => {
		const state = new TestState();
		state.oeffne(ABITURJAHR, false);
		server.getGostSchuelerWiederholung.mockImplementation(() => {
			state.oeffne(null, false, 2);
			return Promise.resolve(stand(ABITURJAHR, ABITURJAHR - 1));
		});

		await state.setWahl(10, new GostSchuelerFachwahl());
		expect(server.patchGostSchuelerFachwahl).not.toHaveBeenCalled();
	});

	test("Ohne Wiederholung und in der aktuellen Planung entfällt die Abfrage", async () => {
		const state = new TestState();
		state.oeffne(null, false);
		await state.setWahl(10, new GostSchuelerFachwahl());
		state.oeffne(ABITURJAHR, true);
		await state.setWahl(10, new GostSchuelerFachwahl());

		expect(server.getGostSchuelerWiederholung).not.toHaveBeenCalled();
		expect(server.patchGostSchuelerFachwahl).toHaveBeenCalledOnce();
		expect(server.patchGostSchuelerFachwahlAktuellePlanung).toHaveBeenCalledOnce();
	});

});

/** Die Wiederholung ist im Stable Mode freigegeben und wird daher unabhängig vom Server-Modus geladen. */
describe("GostLaufbahnplanungStateImpl: Laden der Wiederholung", () => {

	beforeEach(() => {
		vi.resetAllMocks();
	});

	test("Beim Öffnen der Laufbahnplanung wird die Wiederholung auch im Stable Mode beim Server abgefragt", async () => {
		server.getGostSchuelerWiederholung.mockResolvedValue(stand(null, ABITURJAHR));
		// Die weiteren Daten werden für den Test nicht benötigt, das Laden bricht danach ab
		server.getGostSchuelerLaufbahnplanung.mockRejectedValue(new Error("nicht benötigt"));
		const auswahlSchueler = new SchuelerListeEintrag();
		auswahlSchueler.id = 1;

		await expect(new GostLaufbahnplanungStateImpl().ladeSchuelerDaten(auswahlSchueler)).rejects.toThrow();

		expect(server.getGostSchuelerWiederholung).toHaveBeenCalledWith("test", 1);
	});

});
