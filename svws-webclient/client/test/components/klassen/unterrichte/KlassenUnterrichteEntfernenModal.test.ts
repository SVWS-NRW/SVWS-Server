import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import { ValidationResult } from "@ui/validation/ValidationResult";

import KlassenUnterrichteEntfernenModal from "~/components/klassen/unterrichte/KlassenUnterrichteEntfernenModal.vue";
import type { KlassenKursunterrichtRow } from "~/states/klassen/KlassenUnterrichtsdatenState";

const unterrichtsdaten = vi.hoisted(() => ({
	createUnterrichtDelete: vi.fn(),
	checkDeleteUnterricht: vi.fn(),
	deleteUnterricht: vi.fn(),
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten }) }));

/**
 * Prüft das Modal zum Entfernen eines Unterrichts.
 */
describe("KlassenUnterrichteEntfernenModal", () => {

	const errorHandler = vi.fn();

	beforeEach(() => {
		vi.clearAllMocks();
	});

	async function mountModal() {
		const row: KlassenKursunterrichtRow = {
			kurs: Object.assign(new KursDaten(), { id: 30, kuerzel: "KR-05" }),
			schueler: [{ schueler: Object.assign(new Schueler(), { id: 1 }), leistungsdaten: Object.assign(new KlassenUnterrichtLeistungsdaten(), { id: 11 }) }],
			schuelerAbweichend: [], schuelerAbweichendeAngaben: [],
			schuelerAndereKlassen: [], validation: new ValidationResult(new ArrayList()),
		};
		const wrapper = shallowMount(KlassenUnterrichteEntfernenModal, {
			props: { show: true, row },
			global: { config: { errorHandler }, stubs: { SvwsUiModal: { template: "<div><slot name='modalContent' /><slot name='modalActions' /></div>" },
				SvwsUiButton: { props: ["disabled"], template: "<button :disabled><slot /></button>" } } },
		});
		await flushPromises();
		return { wrapper, istGesperrt: wrapper.findAll("button")[1].attributes("disabled") !== undefined };
	}

	test("Nach erfolgreicher Prüfung kann entfernt werden", async () => {
		unterrichtsdaten.checkDeleteUnterricht.mockResolvedValue(new LehrerUnterrichtDeleteResponse());
		const { wrapper, istGesperrt } = await mountModal();
		expect(istGesperrt).toBe(false);
		expect(wrapper.text()).toContain("Betroffene Schüler");
	});

	test.each([[[11], null], [[11, 12], "Außerdem wird 1 Leistungsdatensatz"], [[11, 12, 13], "Außerdem werden 2 Leistungsdatensätze"]])(
		"Auf Leistungsdaten, die nicht zu den angezeigten Schülern gehören, wird hingewiesen (%s)", async (idsLeistungsdaten, hinweis) => {
			const ergebnis = new LehrerUnterrichtDeleteResponse();
			idsLeistungsdaten.forEach(id => ergebnis.idsLeistungsdaten.add(id));
			unterrichtsdaten.checkDeleteUnterricht.mockResolvedValue(ergebnis);
			const { wrapper } = await mountModal();
			expect(wrapper.text().includes("Außerdem")).toBe(hinweis !== null);
			expect(wrapper.text()).toContain(hinweis ?? "Betroffene Schüler");
		});

	test("Lehnt der Server das Entfernen ab, so wird die Begründung angezeigt und das Entfernen bleibt gesperrt", async () => {
		unterrichtsdaten.checkDeleteUnterricht.mockRejectedValue(new UserNotificationException("Frühere Lernabschnitte"));
		const { wrapper, istGesperrt } = await mountModal();
		expect(istGesperrt).toBe(true);
		expect(wrapper.text()).toContain("Frühere Lernabschnitte");
		expect(wrapper.text()).not.toContain("Prüfe die Leistungsdaten");
		expect(errorHandler).not.toHaveBeenCalled();
	});

	test("Schlägt die Prüfung aus einem anderen Grund fehl, so wird das angezeigt und der Fehler weiter gemeldet", async () => {
		const fehler = new Error("Netzwerk");
		unterrichtsdaten.checkDeleteUnterricht.mockRejectedValue(fehler);
		const { wrapper, istGesperrt } = await mountModal();
		expect(istGesperrt).toBe(true);
		expect(wrapper.text()).toContain("Die Leistungsdaten konnten nicht geprüft werden.");
		expect(errorHandler.mock.calls[0][0]).toBe(fehler);
	});

});
