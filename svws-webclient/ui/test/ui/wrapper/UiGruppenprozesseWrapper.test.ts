import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import UiGruppenprozesseWrapper from "@ui/ui/wrapper/UiGruppenprozesseWrapper.vue";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

interface JahrModel {
	id: number;
	jahr: number | null;
	minJahr: number;
}

/** Ein Proxy, der je Datensatz prüft, dass das Jahr nicht vor dem Mindestjahr des Datensatzes liegt */
class JahrProxy extends MultiModelProxy<JahrModel> {

	protected override addValidatoren(record: MultiModelProxyRecord<JahrModel>): void {
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.jahr, record.proxy.minJahr, null), "jahr");
	}

}

function createModel(daten: JahrModel[]): JahrProxy {
	const model = new JahrProxy({ data: () => daten, getId: d => d.id, patchMultiple: vi.fn(async () => undefined), bezeichnung: id => `Name ${id}` });
	model.createValidators();
	return model;
}

/** Der Tooltip wird so ersetzt, dass sein Inhalt immer gerendert wird */
function mountWrapper(model: JahrProxy) {
	return mount(UiGruppenprozesseWrapper, {
		// Der Typparameter der generischen Komponente kann beim Mounten nicht abgeleitet werden
		props: { model, attributeName: "jahr" as never },
		global: { stubs: { SvwsUiTooltip: { template: "<div><slot /><slot name=\"content\" /></div>" } } },
	});
}

describe("UiGruppenprozesseWrapper Testsuite", () => {

	describe("Fehler im Tooltip", () => {

		test("ohne Fehler bleibt der Text des Tooltips unverändert (ohne zusätzliche Leerzeichen)", () => {
			const model = createModel([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2000 }]);
			model.setPending("jahr", 2010);
			const inhalt = mountWrapper(model).find(".py-1.px-1.flex.flex-col").element.textContent;
			expect(inhalt).toBe("Aktuell: Keine Daten (2)  Nachher: 2010 (2)");
		});

		test("ohne Fehler gibt es keinen Abschnitt für die Fehler", () => {
			const model = createModel([{ id: 1, jahr: null, minJahr: 2000 }]);
			model.setPending("jahr", 2010);
			const wrapper = mountWrapper(model);
			expect(wrapper.find("[data-testid='gruppenprozess-fehler']").exists()).toBe(false);
		});

		test("ein Fehler, der alle Datensätze betrifft, wird ohne Namen angezeigt", () => {
			const model = createModel([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2000 }]);
			model.setPending("jahr", 1990);
			const fehler = mountWrapper(model).find("[data-testid='gruppenprozess-fehler']");
			expect(fehler.text()).toContain("Der Wert muss mindestens 2000 sein.");
			expect(fehler.text()).not.toContain("Name");
		});

		test("ein Fehler, der einen Teil der Datensätze betrifft, nennt die betroffenen Datensätze", () => {
			const model = createModel([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2020 }, { id: 3, jahr: null, minJahr: 2020 }]);
			model.setPending("jahr", 2010);
			const fehler = mountWrapper(model).find("[data-testid='gruppenprozess-fehler']");
			expect(fehler.text()).toContain("Der Wert muss mindestens 2020 sein. (2 von 3)");
			expect(fehler.text()).toContain("Name 2; Name 3");
			expect(fehler.text()).not.toContain("Name 1");
		});

		test("es werden höchstens zehn Namen genannt, die übrigen werden gezählt", () => {
			const daten: JahrModel[] = [{ id: 0, jahr: null, minJahr: 2000 }];
			for (let id = 1; id <= 12; id++) {
				daten.push({ id, jahr: null, minJahr: 2020 });
			}
			const model = createModel(daten);
			model.setPending("jahr", 2010);
			const text = mountWrapper(model).find("[data-testid='gruppenprozess-fehler']").text();
			expect(text).toContain("Name 10");
			expect(text).not.toContain("Name 11");
			expect(text).toContain("und 2 weitere");
		});

	});

});
