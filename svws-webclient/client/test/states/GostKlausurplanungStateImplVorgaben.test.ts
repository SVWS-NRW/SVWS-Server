import { describe, expect, test, vi } from "vitest";

import type { GostKlausurvorgabe } from "@core/core/data/gost/klausuren/GostKlausurvorgabe";
import { ListUtils } from "@core/core/utils/ListUtils";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GostKlausurplanungStateImpl } from "~/states/GostKlausurplanungStateImpl";

const mocks = vi.hoisted(() => ({
	patchGostKlausurenVorgabenMultiple: vi.fn(),
}));

/** Statt der Registrierung im AppContext liefert useApiStatusState eine eigene Instanz des API-Status */
vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

/** Die übrigen States werden gemockt, damit der Test nicht deren Abhängigkeiten lädt */
vi.mock("~/states/AbschnittStateImpl", () => ({ abschnittStateImpl: {} }));
vi.mock("~/states/ConfigStateImpl", () => ({ configStateImpl: {} }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: {} }));

const vorgaben = () => ListUtils.create1<Partial<GostKlausurvorgabe>>({ id: 1, dauer: 90 });

describe("Tests für das Schreiben von Klausurvorgaben im GostKlausurplanungStateImpl", () => {

	test("Schreibvorgang | Sperrt weitere Schreibvorgänge bis zum Ende, unabhängig vom laufenden API-Aufruf", async () => {
		const state = new GostKlausurplanungStateImpl();
		const apiStatus = useApiStatusState();
		let beendeAufruf: (grund: Error) => void = () => { /* wird gleich gesetzt */ };
		mocks.patchGostKlausurenVorgabenMultiple.mockReturnValueOnce(new Promise((_, reject) => beendeAufruf = reject));
		const erster = state.patchKlausurvorgaben(vorgaben());
		expect(state.vorgabenSchreibvorgangLaeuft).toBe(true);
		expect(apiStatus.isPending("gost.klausurvorgaben.schreiben")).toBe(true);
		// Gesperrt werden nur die Vorgaben über den benannten Vorgang, nicht die gesamte Oberfläche
		expect(apiStatus.pending).toBe(false);
		await state.patchKlausurvorgaben(vorgaben());
		expect(mocks.patchGostKlausurenVorgabenMultiple).toHaveBeenCalledOnce();
		expect(state.vorgabenSchreibvorgangLaeuft).toBe(true);
		beendeAufruf(new Error("Abbruch"));
		await expect(erster).rejects.toThrow("Abbruch");
		expect(state.vorgabenSchreibvorgangLaeuft).toBe(false);
	});

	test("Schreibvorgang | Ein bereits laufender API-Aufruf (z. B. ein Routing) bleibt danach bestehen", async () => {
		const state = new GostKlausurplanungStateImpl();
		const apiStatus = useApiStatusState();
		mocks.patchGostKlausurenVorgabenMultiple.mockRejectedValueOnce(new Error("Abbruch"));
		apiStatus.start();
		await expect(state.patchKlausurvorgaben(vorgaben())).rejects.toThrow("Abbruch");
		expect(state.vorgabenSchreibvorgangLaeuft).toBe(false);
		expect(apiStatus.pending).toBe(true);
		apiStatus.stop();
	});

});
