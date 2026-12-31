import { describe, expect, test, vi } from "vitest";

import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { ArrayList } from "@core/java/util/ArrayList";

import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const server = vi.hoisted(() => ({ getJahrgaenge: vi.fn(), patchJahrgang: vi.fn() }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("~/router/Api", () => ({ api: { schema: "schema", server } }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlStateRoutingAdapter", async () => {
	const { RoutingStatus } = await import("~/router/RoutingStatus");
	return {
		jahrgaengeAuswahlStateRoutingAdapter: {
			hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true,
			goto: () => Promise.resolve(RoutingStatus.STOPPED_ROUTING_IS_ACTIVE),
		},
	};
});

/**
 * Prüft die Daten des gewählten Jahrgangs, deren Änderungen in den Eintrag der Auswahlliste übernommen werden.
 */
describe("JahrgaengeStammdatenState", () => {

	test("Nach einem Wechsel des Schuljahresabschnitts erscheint ein Patch der Daten im Eintrag der neuen Liste", async () => {
		// Wie beim Server liefert jeder Aufruf neue Objekte
		server.getJahrgaenge.mockImplementation(() => Promise.resolve(ArrayList.of(
			Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "05", bezeichnung: "Jahrgang 05", sortierung: 1, istSichtbar: true }),
			Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "06", bezeichnung: "Jahrgang 06", sortierung: 2, istSichtbar: true })
		)));
		server.patchJahrgang.mockResolvedValue(undefined);
		const state = new JahrgaengeAuswahlStateImpl();
		await state.init(1, true);
		await state.navigator.select(2);

		await state.init(7, false);

		await state.stammdaten.patch({ bezeichnung: "Klasse 6" });
		expect(state.stammdaten.datenOrException().bezeichnung).toBe("Klasse 6");
		expect(state.liste.get(2)?.bezeichnung).toBe("Klasse 6");
		expect([...state.filter.visible].find(j => j.id === 2)?.bezeichnung).toBe("Klasse 6");
	});

	test("Nach einem erneuten Laden der Liste zeigen die Daten die neuen Werte des Servers und nicht die bisherigen", async () => {
		server.getJahrgaenge.mockImplementationOnce(() => Promise.resolve(ArrayList.of(
			Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "06", bezeichnung: "Jahrgang 06", sortierung: 2, istSichtbar: true, referenziertInAnderenTabellen: false })
		))).mockImplementationOnce(() => Promise.resolve(ArrayList.of(
			Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "06", bezeichnung: "Klasse 6", sortierung: 2, istSichtbar: true, referenziertInAnderenTabellen: true })
		)));
		const state = new JahrgaengeAuswahlStateImpl();
		await state.init(1, true);
		await state.navigator.select(2);

		await state.init(7, false);

		expect(state.stammdaten.datenOrException().bezeichnung).toBe("Klasse 6");
		expect(state.stammdaten.datenOrException().referenziertInAnderenTabellen).toBe(true);
		expect(state.liste.get(2)?.bezeichnung).toBe("Klasse 6");
		expect(state.liste.get(2)?.referenziertInAnderenTabellen).toBe(true);
	});

	describe("Wechsel, bevor der Server auf den Patch geantwortet hat", () => {

		/** Wählt den Jahrgang 1 und startet einen Patch, der erst mit der zurückgegebenen Funktion beantwortet wird */
		async function startPatch(): Promise<{ state: JahrgaengeAuswahlStateImpl, respond: () => void, patch: Promise<boolean> }> {
			server.getJahrgaenge.mockImplementation(() => Promise.resolve(ArrayList.of(
				Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "05", bezeichnung: "Jahrgang 05", sortierung: 1, istSichtbar: true }),
				Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "06", bezeichnung: "Jahrgang 06", sortierung: 2, istSichtbar: true })
			)));
			const antwort = Promise.withResolvers<void>();
			server.patchJahrgang.mockReturnValueOnce(antwort.promise);
			const state = new JahrgaengeAuswahlStateImpl();
			await state.init(1, true);
			await state.navigator.select(1);
			return { state, respond: antwort.resolve, patch: state.stammdaten.patch({ bezeichnung: "Klasse 5" }) };
		}

		test("Der neu gewählte Jahrgang bleibt gewählt und die Liste zeigt die Änderung", async () => {
			const { state, respond, patch } = await startPatch();
			await state.navigator.select(2);
			respond();
			await patch;

			expect(state.idSelected).toBe(2);
			expect(state.stammdaten.id).toBe(2);
			expect(state.liste.get(1)?.bezeichnung).toBe("Klasse 5");
			expect(state.liste.get(2)?.bezeichnung).toBe("Jahrgang 06");
		});

		test("Nach dem Verlassen der Ansicht tritt kein Fehler auf und der State bleibt leer", async () => {
			const { state, respond, patch } = await startPatch();
			state.reset();
			respond();

			await expect(patch).resolves.toBe(false);
			expect(state.stammdaten.hasDaten).toBe(false);
		});

		test("Nach dem Wechsel des Schuljahresabschnitts zeigen Ansicht und neue Liste die Änderung", async () => {
			const { state, respond, patch } = await startPatch();
			await state.init(7, false);
			respond();
			await patch;

			expect(state.stammdaten.datenOrException().bezeichnung).toBe("Klasse 5");
			expect(state.liste.get(1)?.bezeichnung).toBe("Klasse 5");
		});

		test("Nach dem Wechsel von Schuljahresabschnitt und Jahrgang zeigt die neue Liste die Änderung, die übrigen Werte bleiben die neu geladenen", async () => {
			const { state, respond, patch } = await startPatch();
			server.getJahrgaenge.mockResolvedValue(ArrayList.of(
				Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "5", bezeichnung: "Jahrgang 05", sortierung: 1, istSichtbar: true }),
				Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "6", bezeichnung: "Jahrgang 06", sortierung: 2, istSichtbar: true })));
			await state.init(7, false);
			await state.navigator.select(2);
			respond();

			expect(await patch).toBe(false);
			expect(state.stammdaten.id).toBe(2);
			expect(state.liste.get(1)?.bezeichnung).toBe("Klasse 5");
			expect(state.liste.get(1)?.kuerzel).toBe("5");
			expect(state.liste.get(2)?.bezeichnung).toBe("Jahrgang 06");
		});

	});

});
