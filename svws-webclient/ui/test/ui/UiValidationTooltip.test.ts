import { mount } from "@vue/test-utils";
import { afterEach, beforeEach, describe, expect, test } from "vitest";

import { BasicValidator } from "@core/asd/validate/BasicValidator";
import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { ArrayList } from "@core/java/util/ArrayList";
import UiValidationTooltip from "@ui/ui/UiValidationTooltip.vue";
import { ValidationResult } from "@ui/validation/ValidationResult";

beforeEach(() => {
	document.body.appendChild(document.createElement("body"));
});

afterEach(() => {
	document.body.innerHTML = "";
});

describe("UiValidationTooltip", () => {
	test("Validation Tooltip wird mit default props korrekt gerendert", () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		const icon = wrapper.find(".validation-tooltip-icon");
		expect(icon.exists()).toBe(true);
		expect(icon.classes()).not.toContain("disabled");
		expect(wrapper.find(".icon-ui-disabled").exists()).toBe(false);
		expect(wrapper.findAll(".icon-ui-danger").length).toBe(1);
	});

	test("Validation Tooltip wird gerendert, wenn Fehler da sind", () => {
		const validationResult = createValidationResult([ASDMussValidatorMock, MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});
		expect(wrapper.find(".validation-tooltip-icon").exists()).toBe(true);
	});

	test("Tooltip Icon wird korrekt angezeigt, wenn deaktiviert", () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult, disabled: true },
		});

		expect(wrapper.find(".validation-tooltip-icon.disabled").exists()).toBe(true);
		expect(wrapper.find(".icon-ui-disabled").exists()).toBe(true);
		expect(wrapper.findAll(".icon-ui-danger, .icon-ui-caution, .icon-ui-warning").length).toBe(0);
	});

	test("Tooltip Icon wird korrekt angezeigt (MUSS Fehler)", () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		expect(wrapper.find(".i-ri-alert-fill").exists()).toBe(true);
		expect(wrapper.find(".icon-ui-danger").exists()).toBe(true);
	});

	test("Tooltip Icon wird korrekt angezeigt (KANN Fehler)", () => {
		const validationResult = createValidationResult([KannValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		expect(wrapper.find(".i-ri-error-warning-fill").exists()).toBe(true);
		expect(wrapper.find(".icon-ui-caution").exists()).toBe(true);
	});

	test("Tooltip Icon wird korrekt angezeigt (HINWEIS Fehler)", () => {
		const validationResult = createValidationResult([HinweisValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		expect(wrapper.find(".i-ri-question-fill").exists()).toBe(true);
		expect(wrapper.find(".icon-ui-warning").exists()).toBe(true);
	});

	test("Zeige Statistik Headline, wenn Statistik Fehler existieren", async () => {
		const validationResult = createValidationResult([ASDMussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');


		const statistikHeadline = wrapper.find("fieldset.fehlergruppen-container-statistik > legend.statistic-headline");
		expect(statistikHeadline.exists()).toBeTruthy();
		expect(statistikHeadline.text()).toBe("Statistik");
		expect(statistikHeadline.find(".icon.i-ri-bar-chart-2-line.icon-ui-statistic").exists()).toBeTruthy();
	});

	test("Zeige keine Statistik Headline, wenn keine Statistik Fehler existieren", async () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');


		const statistikHeadline = wrapper.find(".statistic-headline");
		expect(statistikHeadline.exists()).toBeFalsy();
	});

	test("Fehler werden in korrekter Gruppierung und Reihenfolge angezeigt", async () => {
		const validationResult = createValidationResult(
			[ASDMussValidatorMock, ASDKannValidatorMock, ASDHinweisValidatorMock, MussValidatorMock, KannValidatorMock, HinweisValidatorMock]
		);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		// Prüfe Fehlerüberschriften
		const fehlergruppenHeadlines = wrapper.findAll(".fehlergruppe-headline-fehlerart");
		expect(fehlergruppenHeadlines.length).toBe(6);
		expect(fehlergruppenHeadlines.map(t => t.text())).toEqual(
			['Muss', 'Kann', 'Hinweis', 'Muss', 'Kann', 'Hinweis']
		);

		// Prüfe Fehlertexte
		const fehlergruppenItems = wrapper.findAll(".fehlergruppe-item");
		expect(fehlergruppenItems.length).toBe(12);
		expect(fehlergruppenItems.flatMap(t => t.findAll('.fehler-icon')).length).toBe(6);
		expect(fehlergruppenItems.map(t => t.find(".fehler-text").text())).toEqual(
			[
				"Dies ist ein Test Muss Fehler (1)",
				"Dies ist ein Test Muss Fehler (2)",
				"Dies ist ein Test Kann Fehler (1)",
				"Dies ist ein Test Kann Fehler (2)",
				"Dies ist ein Test Hinweis Fehler (1)",
				"Dies ist ein Test Hinweis Fehler (2)",
				"Dies ist ein Test ASD Muss Fehler (1)",
				"Dies ist ein Test ASD Muss Fehler (2)",
				"Dies ist ein Test ASD Kann Fehler (1)",
				"Dies ist ein Test ASD Kann Fehler (2)",
				"Dies ist ein Test ASD Hinweis Fehler (1)",
				"Dies ist ein Test ASD Hinweis Fehler (2)",
			]
		);

		// Prüfe Prüfcodes
		expect(fehlergruppenItems.map(t => {
			const badge = t.find(".fehler-badge");
			return badge.exists() ? badge.text() : "";
		})).toEqual([
			"",
			"",
			"",
			"",
			"",
			"",
			"MV",
			"MV",
			"KV",
			"KV",
			"HV",
			"HV",
		]);

	});

	test("render_statisticFehler_showsFehlerartIconsInStatisticContainer", async () => {
		const validationResult = createValidationResult([ASDMussValidatorMock, ASDKannValidatorMock, ASDHinweisValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		const headlines = wrapper.findAll(".fehlergruppen-container-statistik .fehlergruppe-headline-fehlerart");
		expect(headlines.map(h => h.text())).toEqual(["Muss", "Kann", "Hinweis"]);
		expect(headlines.map(h => h.find(".icon").classes())).toEqual([
			expect.arrayContaining(["i-ri-alert-fill", "icon-ui-danger"]),
			expect.arrayContaining(["i-ri-error-warning-fill", "icon-ui-caution"]),
			expect.arrayContaining(["i-ri-question-fill", "icon-ui-warning"]),
		]);
		expect(wrapper.find(".fehlergruppen-container-allgemein").exists()).toBe(false);
	});

	test("render_nonStatisticFehler_showsFehlerartHeadlineInAllgemeinContainerWithoutStatisticHeadline", async () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		const headlines = wrapper.findAll(".fehlergruppen-container-allgemein .fehlergruppe-headline-fehlerart");
		expect(headlines.map(h => h.text())).toEqual(["Muss"]);
		expect(headlines[0].find(".icon").classes()).toEqual(expect.arrayContaining(["i-ri-alert-fill", "icon-ui-danger"]));
		expect(wrapper.find(".statistic-headline").exists()).toBe(false);
		expect(wrapper.find(".fehlergruppen-container-statistik").exists()).toBe(false);
	});

	test("render_blockingAsdHinweis_showsBlockingGroupAndDangerIcon", async () => {
		const validationResult = createBlockingValidationResult([ASDHinweisValidatorMock], [KannValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		expect(wrapper.find(".icon-ui-danger").exists()).toBe(true);
		const blockierendHeadline = wrapper.find(".fehlergruppe-headline-blockierend");
		expect(blockierendHeadline.text()).toBe("Speichern nicht möglich");
		const items = wrapper.findAll(".fehlergruppe-item");
		expect(items.map(t => t.find(".fehler-text").text())).toEqual([
			"Dies ist ein Test ASD Hinweis Fehler (1)",
			"Dies ist ein Test ASD Hinweis Fehler (2)",
			"Dies ist ein Test Kann Fehler (1)",
			"Dies ist ein Test Kann Fehler (2)",
		]);
		expect(items.slice(0, 2).map(t => t.find(".fehler-badge").text())).toEqual(["HV", "HV"]);
		expect(wrapper.find(".statistic-headline").exists()).toBe(false);
	});

	test("render_blockingFehler_showsProhibitedIconLeftOfTriangle", () => {
		const validationResult = createBlockingValidationResult([MussValidatorMock], []);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		const icons = wrapper.find(".validation-tooltip-icon").findAll(".icon");
		expect(icons).toHaveLength(2);
		expect(icons[0].classes()).toEqual(expect.arrayContaining(["i-ri-prohibited-line", "icon-ui-danger"]));
		expect(icons[1].classes()).toEqual(expect.arrayContaining(["i-ri-alert-fill", "icon-ui-danger"]));
	});

	test("render_withoutBlockingFehler_showsOnlyTriangle", () => {
		const validationResult = createValidationResult([MussValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
		});

		const icons = wrapper.find(".validation-tooltip-icon").findAll(".icon");
		expect(icons).toHaveLength(1);
		expect(icons[0].classes()).toContain("i-ri-alert-fill");
		expect(wrapper.find(".i-ri-prohibited-line").exists()).toBe(false);
	});

	test("render_blockingFehlerDisabled_showsBothIconsDisabled", () => {
		const validationResult = createBlockingValidationResult([MussValidatorMock], []);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult, disabled: true },
		});

		const icons = wrapper.find(".validation-tooltip-icon").findAll(".icon");
		expect(icons.map(i => i.classes().includes("icon-ui-disabled"))).toEqual([true, true]);
		expect(wrapper.findAll(".icon-ui-danger")).toHaveLength(0);
	});

	test("hover_prohibitedIcon_opensSameTooltip", async () => {
		const validationResult = createBlockingValidationResult([MussValidatorMock], []);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});
		const trigger = wrapper.find('.tooltip-trigger');

		await trigger.trigger('mouseenter');

		expect(trigger.find(".i-ri-prohibited-line").exists()).toBe(true);
		expect(trigger.find(".i-ri-alert-fill").exists()).toBe(true);
		expect(wrapper.find(".fehlergruppe-headline-blockierend").exists()).toBe(true);
	});

	test("render_blockingTechFehler_showsBulletInsteadOfBadge", async () => {
		const validationResult = createBlockingValidationResult([HinweisValidatorMock], []);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		const items = wrapper.findAll(".fehlergruppe-item");
		expect(items).toHaveLength(2);
		expect(items.map(t => t.find(".fehler-icon").exists())).toEqual([true, true]);
		expect(items.map(t => t.find(".fehler-badge").exists())).toEqual([false, false]);
		expect(wrapper.find(".fehlergruppen-container-allgemein").exists()).toBe(false);
	});

	test("render_fehlerartGruppen_showsSeparatorLineInEveryHeadline", async () => {
		const validationResult = createValidationResult([ASDMussValidatorMock, KannValidatorMock]);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		const headlines = wrapper.findAll(".fehlergruppe-headline-fehlerart");
		expect(headlines.map(h => h.find(".fehlergruppe-headline-linie").exists())).toEqual([true, true]);
	});

	test("render_blockingStatisticFehler_showsBadgeInsteadOfBullet", async () => {
		const validationResult = createBlockingValidationResult([ASDMussValidatorMock], []);
		const wrapper = mount(UiValidationTooltip, {
			props: { validationResult: validationResult },
			global: { stubs: { 'svws-ui-tooltip': TooltipStub } },
		});

		await wrapper.find('.tooltip-trigger').trigger('mouseenter');

		const items = wrapper.findAll(".fehlergruppen-container-blockierend .fehlergruppe-item");
		expect(items.map(t => t.find(".fehler-badge").text())).toEqual(["MV", "MV"]);
		expect(items.map(t => t.find(".fehler-icon").exists())).toEqual([false, false]);
		expect(wrapper.find(".fehlergruppen-container-statistik").exists()).toBe(false);
	});

});

// Simuliert ein simples Tooltip ohne Transition, Teleport, etc...
const TooltipStub = {
	template: `
    <div class="tooltip-stub">
      <div
        class="tooltip-trigger"
        @mouseenter="open = true"
        @mouseleave="open = false"
      >
        <slot />
      </div>
      <div v-if="open" class="tooltip">
        <slot name="content" />
      </div>
    </div>
  `,
	data() {
		return { open: false };
	},
};

function createValidationResult(classes: (new () => BasicValidator)[]): ValidationResult {
	const fehler = new ArrayList<ValidatorFehler>();
	classes.map(cls => new cls()).forEach(validator => fehler.addAll(validator.getFehler()));
	return new ValidationResult(fehler);
}

function createBlockingValidationResult(blockingClasses: (new () => BasicValidator)[], classes: (new () => BasicValidator)[]): ValidationResult {
	const fehler = new ArrayList<ValidatorFehler>();
	blockingClasses.map(cls => new cls())
		.flatMap(validator => [...validator.getFehler()])
		.forEach(f => {
			f.setBlocking();
			fehler.add(f);
		});
	classes.map(cls => new cls()).forEach(validator => fehler.addAll(validator.getFehler()));
	return new ValidationResult(fehler);
}

class ASDMussValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.MUSS);
		this.run();
	}

	getFehlercodePraefix(): string {
		return "MV";
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test ASD Muss Fehler (1)");
		this.addFehler(1, "Dies ist ein Test ASD Muss Fehler (2)");
		return false;
	}
}

class ASDKannValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.KANN);
		this.run();
	}

	getFehlercodePraefix(): string {
		return "KV";
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test ASD Kann Fehler (1)");
		this.addFehler(1, "Dies ist ein Test ASD Kann Fehler (2)");
		return false;
	}
}

class ASDHinweisValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.HINWEIS);
		this.run();
	}

	getFehlercodePraefix(): string {
		return "HV";
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test ASD Hinweis Fehler (1)");
		this.addFehler(1, "Dies ist ein Test ASD Hinweis Fehler (2)");
		return false;
	}
}

class MussValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.MUSS);
		this.run();
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test Muss Fehler (1)");
		this.addFehler(1, "Dies ist ein Test Muss Fehler (2)");
		return false;
	}
}

class KannValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.KANN);
		this.run();
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test Kann Fehler (1)");
		this.addFehler(1, "Dies ist ein Test Kann Fehler (2)");
		return false;
	}
}

class HinweisValidatorMock extends BasicValidator {
	constructor() {
		super(ValidatorFehlerart.HINWEIS);
		this.run();
	}

	protected pruefe(): boolean {
		this.addFehler(0, "Dies ist ein Test Hinweis Fehler (1)");
		this.addFehler(1, "Dies ist ein Test Hinweis Fehler (2)");
		return false;
	}
}
