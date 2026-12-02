import { describe, expect, test, vi } from "vitest";

import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { MultiModelProxyValidation } from "@ui/model/MultiModelProxyValidation";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

interface TestModel {
	id: number;
	von: number | null;
	bis: number | null;
	name: string | null;
}

/** Ein Validator, der prüft, dass "von" nicht nach "bis" liegt */
class ValidatorVonBis extends BasicValidator {

	public constructor(private readonly daten: () => TestModel) {
		super(ValidatorFehlerart.MUSS);
	}

	protected pruefe(): boolean {
		const d = this.daten();
		if ((d.von !== null) && (d.bis !== null) && (d.von > d.bis)) {
			this.addFehler(0, "Von darf nicht nach Bis liegen.");
			return false;
		}
		return true;
	}

}

/**
 * Erzeugt eine Validierung für die übergebenen Daten. Das Pending gilt wie beim MultiModelProxy für alle Datensätze und
 * die Validatoren lesen die Sicht aus Daten und Pending.
 */
function createValidation(daten: TestModel[]) {
	const pending: Partial<TestModel> = {};
	const map = new Map<number, TestModel>(daten.map(d => [d.id, d]));
	const sicht = (id: number): TestModel => ({ ...map.get(id)!, ...pending });
	const validation = new MultiModelProxyValidation<TestModel>(prop => prop in pending);
	validation.reset(map.keys());
	return { pending, map, sicht, validation };
}

function messages(liste: Iterable<{ getFehlermeldung(): string | null }>): (string | null)[] {
	return [...liste].map(f => f.getFehlermeldung());
}

describe("MultiModelProxyValidation Testsuite", () => {

	test("ohne Validatoren gibt es keine Fehler", () => {
		const { validation } = createValidation([{ id: 1, von: 1, bis: 2, name: null }]);
		validation.validate();
		expect(validation.hatFehler()).toBe(false);
		expect(validation.hatBlockierendeFehler()).toBe(false);
		expect(validation.getFehler("von").isEmpty()).toBe(true);
		expect(validation.getAlleFehler().isEmpty()).toBe(true);
	});

	test("die Anzahl der Datensätze entspricht den IDs beim Zurücksetzen, auch ohne Validatoren", () => {
		const { validation } = createValidation([{ id: 1, von: 1, bis: 2, name: null }, { id: 2, von: 1, bis: 2, name: null }]);
		expect(validation.count).toBe(2);
		validation.reset([]);
		expect(validation.count).toBe(0);
	});

	describe("Aktivität der Validatoren über das Pending", () => {

		test("ein Validator ohne ausstehendes Attribut läuft nicht und meldet nichts, auch wenn die Daten ungültig sind", () => {
			const { validation, sicht } = createValidation([{ id: 1, von: 5, bis: 2, name: null }]);
			const validator = new ValidatorVonBis(() => sicht(1));
			const run = vi.spyOn(validator, "run");
			validation.addValidator(1, validator, { isBlocking: true, props: ["von", "bis"] });
			validation.validate();
			expect(run).not.toHaveBeenCalled();
			expect(validation.hatFehler()).toBe(false);
		});

		test("ein Validator mit ausstehendem Attribut läuft und prüft gegen Daten und Pending", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: 1, bis: 2, name: null }]);
			validation.addValidator(1, new ValidatorVonBis(() => sicht(1)), { isBlocking: true, props: ["von", "bis"] });
			pending.von = 5;
			validation.validate("von");
			expect(messages(validation.getFehler("von"))).toEqual(["Von darf nicht nach Bis liegen."]);
		});

		test("die Fehler werden dem ersten Attribut zugeordnet, auch wenn nur ein weiteres Attribut aussteht", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: 5, bis: 9, name: null }]);
			validation.addValidator(1, new ValidatorVonBis(() => sicht(1)), { isBlocking: true, props: ["von", "bis"] });
			pending.bis = 2;
			validation.validate("bis");
			expect(messages(validation.getFehler("von"))).toEqual(["Von darf nicht nach Bis liegen."]);
			expect(validation.getFehler("bis").isEmpty()).toBe(true);
		});

		test("wird das Pending entfernt, so verschwinden die Fehler bei der nächsten Validierung", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			pending.von = 20;
			validation.validate("von");
			expect(validation.hatFehler()).toBe(true);
			delete pending.von;
			validation.validate("von");
			expect(validation.hatFehler()).toBe(false);
		});

		test("eine externe Aktivitätsprüfung macht einen Validator auch ohne eigenes Pending aktiv", () => {
			const { validation, sicht } = createValidation([{ id: 1, von: 5, bis: 2, name: null }]);
			let extern = false;
			validation.addValidator(1, new ValidatorVonBis(() => sicht(1)), { isBlocking: true, props: ["von"], isActive: () => extern });
			validation.validate();
			expect(validation.hatFehler()).toBe(false);
			extern = true;
			validation.validate();
			expect(messages(validation.getFehler("von"))).toEqual(["Von darf nicht nach Bis liegen."]);
		});

		test("mit Filter laufen nur die Validatoren des Attributes neu, die übrigen behalten ihr Ergebnis", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			const vonValidator = new ValidatorNumberRange(() => sicht(1).von, 0, 10);
			const bisValidator = new ValidatorNumberRange(() => sicht(1).bis, 0, 10);
			validation.addValidator(1, vonValidator, { isBlocking: true, props: ["von"] });
			validation.addValidator(1, bisValidator, { isBlocking: true, props: ["bis"] });
			pending.von = 20;
			pending.bis = 30;
			validation.validate();
			const runVon = vi.spyOn(vonValidator, "run");
			const runBis = vi.spyOn(bisValidator, "run");
			validation.validate("bis");
			expect(runVon).not.toHaveBeenCalled();
			expect(runBis).toHaveBeenCalledOnce();
			expect(validation.getFehler("von").size()).toBe(1);
			expect(validation.getFehler("bis").size()).toBe(1);
		});

	});

	describe("Zusammenfassung über die Datensätze", () => {

		test("eine Meldung, die alle Datensätze betrifft, erscheint einmal ohne Zusatz", () => {
			const daten = [1, 2, 3].map(id => ({ id, von: null, bis: null, name: null }));
			const { validation, sicht, pending } = createValidation(daten);
			for (const d of daten) {
				validation.addValidator(d.id, new ValidatorNumberRange(() => sicht(d.id).von, 0, 10), { isBlocking: true, props: ["von"] });
			}
			pending.von = 20;
			validation.validate("von");
			expect(messages(validation.getFehler("von"))).toEqual(["Der Wert darf höchstens 10 sein."]);
			expect(messages(validation.getAlleFehler())).toEqual(["Der Wert darf höchstens 10 sein."]);
		});

		test("eine Meldung, die nur einen Teil der Datensätze betrifft, erhält den Zusatz mit der Anzahl", () => {
			const daten = [{ id: 1, von: 5, bis: null, name: null }, { id: 2, von: 1, bis: null, name: null }, { id: 3, von: 7, bis: null, name: null }];
			const { validation, sicht, pending } = createValidation(daten);
			for (const d of daten) {
				validation.addValidator(d.id, new ValidatorVonBis(() => sicht(d.id)), { isBlocking: true, props: ["bis"] });
			}
			pending.bis = 3;
			validation.validate("bis");
			expect(messages(validation.getFehler("bis"))).toEqual(["Von darf nicht nach Bis liegen. (2 von 3)"]);
		});

		test("Datensätze ohne Validatoren zählen bei der Gesamtzahl mit", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }, { id: 2, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			pending.von = 20;
			validation.validate();
			expect(messages(validation.getFehler("von"))).toEqual(["Der Wert darf höchstens 10 sein. (1 von 2)"]);
		});

		test("unterschiedliche Meldungen werden getrennt aufgeführt", () => {
			const daten = [{ id: 1, von: null, bis: null, name: null }, { id: 2, von: null, bis: null, name: null }];
			const { validation, sicht, pending } = createValidation(daten);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			validation.addValidator(2, new ValidatorNumberRange(() => sicht(2).von, 30, null), { isBlocking: true, props: ["von"] });
			pending.von = 20;
			validation.validate();
			expect(messages(validation.getFehler("von"))).toEqual(["Der Wert darf höchstens 10 sein. (1 von 2)", "Der Wert muss mindestens 30 sein. (1 von 2)"]);
		});

		test("die Details nennen je Meldung die IDs der betroffenen Datensätze", () => {
			const daten = [{ id: 1, von: 5, bis: null, name: null }, { id: 2, von: 1, bis: null, name: null }, { id: 3, von: 7, bis: null, name: null }];
			const { validation, sicht, pending } = createValidation(daten);
			for (const d of daten) {
				validation.addValidator(d.id, new ValidatorVonBis(() => sicht(d.id)), { isBlocking: true, props: ["bis"] });
			}
			pending.bis = 3;
			validation.validate();
			const details = validation.getFehlerDetails("bis");
			expect(details.length).toBe(1);
			expect(details[0].fehler.getFehlermeldung()).toBe("Von darf nicht nach Bis liegen. (2 von 3)");
			expect(details[0].ids).toEqual([1, 3]);
			expect(validation.getFehlerDetails("von")).toEqual([]);
		});

		test("die zusammengefassten Fehler behalten die Fehlerart des Validators", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: false, props: ["von"] });
			pending.von = 20;
			validation.validate();
			expect(validation.getFehler("von").get(0).getFehlerart()).toBe(ValidatorFehlerart.MUSS);
		});

	});

	describe("Blockierende Fehler", () => {

		test("Fehler eines blockierenden Validators sind blockierend", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			pending.von = 20;
			validation.validate();
			expect(validation.hatBlockierendeFehler()).toBe(true);
			expect(validation.getBlockierendeFehler("von").size()).toBe(1);
			expect(validation.getAlleBlockierendenFehler().size()).toBe(1);
			expect(validation.getFehler("von").get(0).isBlocking()).toBe(true);
		});

		test("Fehler eines nicht blockierenden Validators erscheinen nur unter den Fehlern", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: false, props: ["von"] });
			pending.von = 20;
			validation.validate();
			expect(validation.hatFehler()).toBe(true);
			expect(validation.hatBlockierendeFehler()).toBe(false);
			expect(validation.getBlockierendeFehler("von").isEmpty()).toBe(true);
			expect(validation.getFehler("von").get(0).isBlocking()).toBe(false);
		});

		test("die blockierenden Fehler stehen je Attribut zur Verfügung", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).bis, 0, 10), { isBlocking: false, props: ["bis"] });
			pending.von = 20;
			pending.bis = 20;
			validation.validate();
			const jeAttribut = validation.getBlockierendeFehlerByAttribute();
			expect([...jeAttribut.keys()]).toEqual(["von"]);
			expect(messages(jeAttribut.get("von")!)).toEqual(["Der Wert darf höchstens 10 sein."]);
		});

	});

	describe("Verwaltung der Validatoren", () => {

		test("reset verwirft die Validatoren und die Ergebnisse", () => {
			const { validation, sicht, pending } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			validation.addValidator(1, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] });
			pending.von = 20;
			validation.validate();
			validation.reset([1]);
			expect(validation.hatFehler()).toBe(false);
			validation.validate();
			expect(validation.hatFehler()).toBe(false);
		});

		test("ein Validator darf nur einmal hinzugefügt werden", () => {
			const { validation, sicht } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			const validator = new ValidatorNumberRange(() => sicht(1).von, 0, 10);
			validation.addValidator(1, validator, { isBlocking: true, props: ["von"] });
			expect(() => validation.addValidator(1, validator, { isBlocking: true, props: ["von"] })).toThrow();
		});

		test("ein Validator für eine unbekannte ID wird abgelehnt", () => {
			const { validation, sicht } = createValidation([{ id: 1, von: null, bis: null, name: null }]);
			expect(() => validation.addValidator(2, new ValidatorNumberRange(() => sicht(1).von, 0, 10), { isBlocking: true, props: ["von"] })).toThrow();
		});

	});

});
