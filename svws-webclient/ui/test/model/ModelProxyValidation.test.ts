import { describe, expect, test } from "vitest";
import { ref } from "vue";

import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { IllegalStateException } from "@core/java/lang/IllegalStateException";
import { ModelProxyValidation } from "@ui/model/ModelProxyValidation";

describe("ModelProxyValidation Testsuite", () => {
	describe("ModelProxyValidation Initialisierung", () => {
		test("ModelProxyValidation wird erfolgreich mit zwei Validatoren initialisiert", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: 'Max', lastName: 'Mustermann' });
			const modelValidation = getModelProxyValidation(() => initialModel.value, false);

			expect(modelValidation).toBeTruthy();
			expect(modelValidation.getAlleFehler().isEmpty()).toBe(true);
		});

		test("ModelProxyValidation Initialisierung schlägt fehl, wenn ein Validator doppelt zugewiesen wird", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: 'Max', lastName: 'Mustermann' });
			const modelValidation = new ModelProxyValidation<TestModel>(false, []);
			expect(modelValidation).toBeTruthy();

			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);
			modelValidation.addValidator(validatorFirstName, false, "firstName");
			expect(() => modelValidation.addValidator(validatorFirstName, false, "firstName")).toThrow("Ein Validator sollte nur einmalig zu der Konfiguration hinzugefügt werden. Bitte fassen sie die Aufrufe zusammen.");
		});

		test("ModelProxyValidation Initialisierung führt, wenn konfiguriert, eine initiale Validierung aus", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: '', lastName: 'Mustermann' });
			const modelValidation = getModelProxyValidation(() => initialModel.value, true);

			expect(modelValidation.getFehler("firstName").size()).toBe(1);
			expect(modelValidation.getFehler("lastName").size()).toBe(0);
			expect(modelValidation.getAlleFehler().size()).toBe(1);
		});

	});

	describe("ModelProxyValidation Validierung", () => {

		test("ModelProxyValidation Validierung wird erfolgreich durchgeführt.", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: 'Max', lastName: 'Mustermann' });
			const validatorLastName = new LastNameValidatorMock(() => initialModel.value.lastName, () => initialModel.value.firstName);
			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);

			const modelValidation = new ModelProxyValidation<TestModel>(false, ["firstName"]);
			modelValidation.addValidator(validatorFirstName, false, "firstName", "lastName"); // lastName ist hier nicht nötig, wird aber für die Coverage ergänzt.
			modelValidation.addValidator(validatorLastName, false, "lastName", "firstName");
			modelValidation.validate();

			expect(modelValidation.getAlleFehler().isEmpty()).toBe(true);
		});

		test("ModelProxyValidation Validatoren werden korrekt registriert.", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: 'Max', lastName: 'Mustermann' });
			const validatorLastName = new LastNameValidatorMock(() => initialModel.value.lastName, () => initialModel.value.firstName);
			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);

			const modelValidation = new ModelProxyValidation<TestModel>(false, ["firstName"]);
			modelValidation.addValidator(validatorFirstName, false, "firstName");
			modelValidation.addValidator(validatorLastName, false, "lastName", "firstName");

			// eslint-disable-next-line @typescript-eslint/dot-notation, @typescript-eslint/unbound-method
			const isValidatorForProp = modelValidation['isValidatorForProp'];
			expect(isValidatorForProp.call(modelValidation, "id", validatorFirstName)).toBe(false);
			expect(isValidatorForProp.call(modelValidation, "id", validatorLastName)).toBe(false);
			expect(isValidatorForProp.call(modelValidation, "firstName", validatorFirstName)).toBe(true);
			expect(isValidatorForProp.call(modelValidation, "firstName", validatorLastName)).toBe(true);
			expect(isValidatorForProp.call(modelValidation, "lastName", validatorFirstName)).toBe(false);
			expect(isValidatorForProp.call(modelValidation, "lastName", validatorLastName)).toBe(true);

			// eslint-disable-next-line @typescript-eslint/dot-notation, @typescript-eslint/unbound-method
			const getPropsForValidator = modelValidation['getPropsForValidator'];
			expect(getPropsForValidator.call(modelValidation, validatorFirstName)).toEqual(new Set(["firstName"]));
			expect(getPropsForValidator.call(modelValidation, validatorLastName)).toEqual(new Set(["lastName", "firstName"]));

			// eslint-disable-next-line @typescript-eslint/dot-notation, @typescript-eslint/unbound-method
			const getPropForValidatorResults = modelValidation['getPropForValidatorResults'];
			expect(getPropForValidatorResults.call(modelValidation, validatorFirstName)).toBe("firstName");
			expect(getPropForValidatorResults.call(modelValidation, validatorLastName)).toBe("lastName");
		});

		test("ModelProxyValidation Validierung kann mit enable, disable und toggle für eine Property deaktiviert werden.", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: '', lastName: '' });

			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);
			const validatorLastName = new LastNameValidatorMock(() => initialModel.value.lastName, () => initialModel.value.firstName);

			const modelValidation = new ModelProxyValidation<TestModel>(true, ["firstName"]);
			modelValidation.addValidator(validatorFirstName, false, "firstName");
			modelValidation.addValidator(validatorLastName, false, "lastName", "firstName");

			// Der Validator für lastName erzeugt zwei Fehler, der Validator für firstName wurde deaktiviert
			expect(modelValidation.getFehler("firstName").size()).toBe(0);
			expect(modelValidation.getFehler("lastName").size()).toBe(2);
			expect(modelValidation.getAlleFehler().size()).toBe(2);

			// Aktiviere den Validator für firstName, es wird ein Fehler mehr gemeldet
			modelValidation.enable("firstName");
			expect(modelValidation.getFehler("firstName").size()).toBe(1);
			expect(modelValidation.getFehler("lastName").size()).toBe(2);
			expect(modelValidation.getAlleFehler().size()).toBe(3);

			// Deaktiviere den Validator für lastName, es werden zwei Fehler weniger gemeldet
			modelValidation.disable("lastName");
			expect(modelValidation.getFehler("firstName").size()).toBe(1);
			expect(modelValidation.getFehler("lastName").size()).toBe(0);
			expect(modelValidation.getAlleFehler().size()).toBe(1);

			// Ein Toggle auf den Validator für firstName deaktiviert diesen wieder
			modelValidation.toggle("firstName");
			expect(modelValidation.getFehler("firstName").size()).toBe(0);
			expect(modelValidation.getFehler("lastName").size()).toBe(0);
			expect(modelValidation.getAlleFehler().size()).toBe(0);

			// Ein Toggle auf den Validator für lastName aktiviert diesen wieder
			modelValidation.toggle("lastName");
			expect(modelValidation.getFehler("firstName").size()).toBe(0);
			expect(modelValidation.getFehler("lastName").size()).toBe(2);
			expect(modelValidation.getAlleFehler().size()).toBe(2);

			// Ein disable auf den Validator für firstName ändert nichts
			modelValidation.disable("firstName");
			expect(modelValidation.getFehler("firstName").size()).toBe(0);
			expect(modelValidation.getFehler("lastName").size()).toBe(2);
			expect(modelValidation.getAlleFehler().size()).toBe(2);

			// Ein enable auf den Validator für lastName ändert auch nichts
			modelValidation.enable("lastName");
			expect(modelValidation.getFehler("firstName").size()).toBe(0);
			expect(modelValidation.getFehler("lastName").size()).toBe(2);
			expect(modelValidation.getAlleFehler().size()).toBe(2);
		});

	});


	describe("ModelProxyValidation Blockierende Validatoren", () => {
		test("Ein blockierender Validator markiert die Fehler als blockierend und füllt die blockierenden Listen", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: '', lastName: 'Mustermann' });
			const modelValidation = new ModelProxyValidation<TestModel>(false, []);
			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);

			// Registrierung eines blockierenden Validators
			modelValidation.addValidator(validatorFirstName, true, "firstName");
			modelValidation.validate();

			// Fehler müssen in den normalen UND den blockierenden Listen sein
			expect(modelValidation.getAlleFehler().size()).toBe(1);
			expect(modelValidation.getAlleBlockierendenFehler().size()).toBe(1);
			expect(modelValidation.getBlockierendeFehler("firstName").size()).toBe(1);

			// Das Fehler-Objekt selbst muss das Flag auf true haben
			const fehler = modelValidation.getAlleBlockierendenFehler().get(0);
			expect(fehler.isBlocking()).toBe(true);
		});

		test("Ein nicht-blockierender Validator lässt das blockierende Ergebnis leer", () => {
			const initialModel = ref<TestModel>({ id: 1, firstName: '', lastName: 'Mustermann' });
			const modelValidation = new ModelProxyValidation<TestModel>(false, []);
			const validatorFirstName = new FirstNameValidatorMock(() => initialModel.value.firstName);

			// Registrierung als nicht-blockierender Validator
			modelValidation.addValidator(validatorFirstName, false, "firstName");
			modelValidation.validate();

			expect(modelValidation.getAlleFehler().size()).toBe(1);
			expect(modelValidation.getAlleBlockierendenFehler().isEmpty()).toBe(true);
			expect(modelValidation.getBlockierendeFehler("firstName").isEmpty()).toBe(true);

			const fehler = modelValidation.getAlleFehler().get(0);
			expect(fehler.isBlocking()).toBe(false);
		});
	});

	describe("ModelProxyValidation mit blockierenden Validatoren, deren Meldungen durch ASD-Fehler ersetzt werden", () => {

		test("addBlockingValidatorAsd_withoutAsdSubvalidators_throwsError", () => {
			const validation = new ModelProxyValidation<TestModel>(false, []);
			const tech = new TechRequiredMock(() => "");

			expect(() => validation.addBlockingValidatorAsd(tech, [], "firstName"))
				.toThrow("Es muss mindestens ein ASD-Subvalidator angegeben werden, welcher die Meldungen des Validators ersetzt.");
		});

		test("addBlockingValidatorAsd_alreadyRegistered_throwsError", () => {
			const validation = new ModelProxyValidation<TestModel>(false, []);
			const tech = new TechRequiredMock(() => "");
			validation.addValidator(tech, true, "firstName");

			expect(() => validation.addBlockingValidatorAsd(tech, [AsdLeerMock], "firstName"))
				.toThrow("Ein Validator sollte nur einmalig zu der Konfiguration hinzugefügt werden. Bitte fassen sie die Aufrufe zusammen.");
		});

		test("validate_techViolatedAndAsdReportsSameRule_blocksAndShowsOnlyBlockingAsdCopy", () => {
			const setup = createSetup("");

			setup.validation.validate();

			const displayedFehler = [...setup.validation.getFehler("firstName")];
			expect([...setup.validation.getBlockierendeFehler("firstName")]).toEqual([...setup.tech.getFehler()]);
			expect(displayedFehler.map(f => f.getFehlermeldung())).toEqual([AsdLeerMock.MELDUNG, AsdAndereRegelMock.MELDUNG]);
			expect(displayedFehler.map(f => f.isBlocking())).toEqual([true, false]);
			expect(displayedFehler[0].getFehlercode()).toBe(AsdLeerMock.FEHLERCODE);
			expect([...setup.asd.getFehler()].some(f => f.isBlocking())).toBe(false);
			expectBlockingFehlerIsShown(setup.validation);
		});

		test("validate_techViolatedAndAsdInactive_blocksAndShowsOwnMeldung", () => {
			const setup = createSetup("", false);

			setup.validation.validate();

			const displayedFehler = [...setup.validation.getFehler("firstName")];
			expect(displayedFehler).toHaveLength(1);
			expect(displayedFehler[0]).toMatchObject({ _fehlermeldung: TechRequiredMock.MELDUNG, _isBlocking: true });
			expectBlockingFehlerIsShown(setup.validation);
		});

		test("validate_techSatisfiedAndAsdReportsSameRule_doesNotBlock", () => {
			const setup = createSetup("Leer");

			setup.validation.validate();

			const displayedFehler = [...setup.validation.getFehler("firstName")];
			expect(setup.validation.getAlleBlockierendenFehler().isEmpty()).toBe(true);
			expect(displayedFehler).toHaveLength(1);
			expect(displayedFehler[0]).toMatchObject({ _fehlermeldung: AsdLeerMock.MELDUNG, _isBlocking: false });
		});

		test("validate_techViolatedAndAsdReportsOnlyOtherFehler_showsBothAndBlocksOnlyOwn", () => {
			const setup = createSetup("", true, false);

			setup.validation.validate();

			const displayedFehler = [...setup.validation.getFehler("firstName")];
			expect(displayedFehler.map(f => f.getFehlermeldung())).toEqual([AsdAndereRegelMock.MELDUNG, TechRequiredMock.MELDUNG]);
			expect(displayedFehler.map(f => f.isBlocking())).toEqual([false, true]);
			expectBlockingFehlerIsShown(setup.validation);
		});

		test("validate_asdSubvalidatorOfSameRuleThrows_showsOwnMeldung", () => {
			const setup = createSetup("", true, true, true);

			setup.validation.validate();

			const displayedFehler = [...setup.validation.getFehler("firstName")];
			expect(displayedFehler.map(f => f.getFehlermeldung())).toContain(TechRequiredMock.MELDUNG);
			expect(displayedFehler.filter(f => f.isBlocking()).map(f => f.getFehlermeldung())).toEqual([TechRequiredMock.MELDUNG]);
			expectBlockingFehlerIsShown(setup.validation);
		});

		test("validate_techSatisfiedAndAsdSilent_hasNoFehler", () => {
			const setup = createSetup("Meier");

			setup.validation.validate();

			expect(setup.validation.getAlleFehler().isEmpty()).toBe(true);
			expect(setup.validation.getAlleBlockierendenFehler().isEmpty()).toBe(true);
		});

		test("validate_registrationOrderReversed_showsAsdFehlerAsWell", () => {
			const value = (): string => "";
			const validation = new ModelProxyValidation<TestModel>(false, []);
			validation.addBlockingValidatorAsd(new TechRequiredMock(value), [AsdLeerMock], "firstName");
			validation.addValidator(new AsdObervalidatorMock(value, true, true, false), false, "firstName");

			validation.validate();

			const displayedFehler = [...validation.getFehler("firstName")];
			expect(displayedFehler.map(f => f.getFehlermeldung())).toEqual([AsdLeerMock.MELDUNG, AsdAndereRegelMock.MELDUNG]);
			expect(displayedFehler.map(f => f.isBlocking())).toEqual([true, false]);
			expect(validation.getBlockierendeFehler("firstName").size()).toBe(1);
		});

		test("validate_asdReportsSameRuleAtOtherProp_showsOwnMeldung", () => {
			const value = (): string => "";
			const validation = new ModelProxyValidation<TestModel>(false, []);
			validation.addValidator(new AsdObervalidatorMock(value, true, true, false), false, "lastName");
			validation.addBlockingValidatorAsd(new TechRequiredMock(value), [AsdLeerMock], "firstName");

			validation.validate();

			expect([...validation.getFehler("firstName")].map(f => f.getFehlermeldung())).toEqual([TechRequiredMock.MELDUNG]);
			expect([...validation.getFehler("lastName")].map(f => f.getFehlermeldung())).toEqual([AsdLeerMock.MELDUNG, AsdAndereRegelMock.MELDUNG]);
			expect(validation.getBlockierendeFehler("firstName").size()).toBe(1);
			expect(validation.getBlockierendeFehler("lastName").isEmpty()).toBe(true);
		});

	});

});


interface TestModel {
	id: number,
	firstName: string,
	lastName: string,
	email?: string | null,
}

class FirstNameValidatorMock extends BasicValidator {
	private readonly firstName: () => string | null;

	constructor(firstName: () => string | null) {
		super(ValidatorFehlerart.MUSS);
		this.firstName = firstName;
	}

	protected pruefe(): boolean {
		if (this.firstName() === null || this.firstName() === '') {
			this.addFehler(0, "FirstName is empty");
			return false;
		}

		return this.getFehler().isEmpty();
	}
}


class LastNameValidatorMock extends BasicValidator {
	private readonly firstName: () => string | null;
	private readonly lastName: () => string | null;

	constructor(lastName: () => string | null, firstName: () => string | null) {
		super(ValidatorFehlerart.MUSS);
		this.lastName = lastName;
		this.firstName = firstName;
	}

	protected pruefe(): boolean {
		if (this.lastName() === null || this.lastName() === '') {
			this.addFehler(0, "LastName is empty");
		}

		if (this.lastName() === this.firstName()) {
			this.addFehler(1, "LastName and FirstName must be different");
		}

		return this.getFehler().isEmpty();
	}
}

function getModelProxyValidation(data: () => TestModel, autoRevalidate: boolean, disabled: Iterable<keyof TestModel> = []): ModelProxyValidation<TestModel> {
	const modelValidation = new ModelProxyValidation<TestModel>(autoRevalidate, disabled);
	modelValidation.addValidator(new FirstNameValidatorMock(() => data().firstName), false, 'firstName');
	modelValidation.addValidator(new LastNameValidatorMock(() => data().lastName, () => data().firstName), false, 'lastName', 'firstName');
	return modelValidation;
}

/**
 * Prüft die Invariante, dass für jede Prop mit blockierenden Fehlern auch ein blockierender Fehler angezeigt wird.
 *
 * @param validation   die Validierung
 */
function expectBlockingFehlerIsShown(validation: ModelProxyValidation<TestModel>): void {
	const hasBlockingFehler = !validation.getBlockierendeFehler("firstName").isEmpty();
	const isDisplayed = [...validation.getFehler("firstName")].some(f => f.isBlocking());
	expect(isDisplayed).toBe(hasBlockingFehler);
}

function createSetup(name: string, asdActive = true, asdLeerActive = true, asdLeerThrows = false): {
	validation: ModelProxyValidation<TestModel>, tech: TechRequiredMock, asd: AsdObervalidatorMock } {
	const value = (): string => name;
	const validation = new ModelProxyValidation<TestModel>(false, []);
	const asd = new AsdObervalidatorMock(value, asdActive, asdLeerActive, asdLeerThrows);
	const tech = new TechRequiredMock(value);
	validation.addValidator(asd, false, "firstName");
	validation.addBlockingValidatorAsd(tech, [AsdLeerMock], "firstName");
	return { validation, tech, asd };
}

class TechRequiredMock extends BasicValidator {
	public static readonly MELDUNG = "Technisch: Der Wert ist erforderlich";

	constructor(private readonly value: () => string) {
		super(ValidatorFehlerart.MUSS);
	}

	protected pruefe(): boolean {
		if (this.value() === "") {
			this.addFehler(0, TechRequiredMock.MELDUNG);
			return false;
		}
		return true;
	}
}

class AsdObervalidatorMock extends BasicValidator {
	constructor(value: () => string, private readonly active: boolean, asdLeerActive: boolean, asdLeerThrows: boolean) {
		super(ValidatorFehlerart.HINWEIS);
		if (asdLeerActive) {
			this._validatoren.add(new AsdLeerMock(value, asdLeerThrows));
		}
		this._validatoren.add(new AsdAndereRegelMock(value));
	}

	protected isActive(): boolean {
		return this.active;
	}

	protected pruefe(): boolean {
		return true;
	}
}

class AsdLeerMock extends BasicValidator {
	public static readonly MELDUNG = "ASD: Kein Wert vorhanden";
	public static readonly FEHLERCODE = "TST00";

	constructor(private readonly value: () => string, private readonly throws: boolean) {
		super(ValidatorFehlerart.HINWEIS);
	}

	public getFehlercodePraefix(): string {
		return AsdLeerMock.FEHLERCODE;
	}

	protected pruefe(): boolean {
		if (this.throws) {
			throw new IllegalStateException("Testfehler");
		}
		if ((this.value() === "") || (this.value() === "Leer")) {
			this.addFehler(0, AsdLeerMock.MELDUNG);
			return false;
		}
		return true;
	}
}

class AsdAndereRegelMock extends BasicValidator {
	public static readonly MELDUNG = "ASD: Andere Regel verletzt";

	constructor(private readonly value: () => string) {
		super(ValidatorFehlerart.HINWEIS);
	}

	public getFehlercodePraefix(): string {
		return "TST10";
	}

	protected pruefe(): boolean {
		if (this.value() === "") {
			this.addFehler(0, AsdAndereRegelMock.MELDUNG);
			return false;
		}
		return true;
	}
}
