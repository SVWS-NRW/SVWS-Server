<template>
	<div class="validation-tooltip">
		<svws-ui-tooltip position="right" :disabled>
			<span class="validation-tooltip-icon" :class="{'disabled': disabled}">
				<span v-if="hasBlockierendeFehler" class="icon i-ri-prohibited-line"
					:class="{ 'icon-ui-disabled': disabled, 'icon-ui-danger': !disabled }" />
				<span class="icon" :class="tooltipIconClasses" />
			</span>
			<template #content>
				<div class="validation-tooltip-content">
					<!-- Blockierende Fehler: unabhängig von der Fehlerart, da die Eingabe nicht gespeichert wird -->
					<div v-if="hasBlockierendeFehler" class="fehlergruppen-container fehlergruppen-container-blockierend">
						<div class="fehlergruppe-headline-blockierend">
							<span class="icon i-ri-prohibited-line icon-ui-danger" />
							<span>Speichern nicht möglich</span>
						</div>
						<div class="fehlergruppe">
							<div v-for="f in validationResult.blockierendeFehler" :key="f.getFehlermeldung() + f.getFehlercode()" class="fehlergruppe-item">
								<div v-if="isStatisticFehler(f)" class="fehler-badge">{{ f.getFehlercode() }}</div>
								<span v-else class="fehler-icon" />
								<span class="fehler-text">{{ f.getFehlermeldung() }}</span>
							</div>
						</div>
					</div>

					<!-- Nicht-Statistik Fehlergruppen -->
					<div v-if="hasNonStatisticFehler" class="fehlergruppen-container fehlergruppen-container-allgemein">
						<div v-for="gruppe in nonStatisticGruppen" :key="gruppe.fehlerart.toString()" class="fehlergruppe fehlergruppe-fehlerart">
							<div class="fehlergruppe-headline-fehlerart">
								<span class="icon" :class="gruppe.iconClasses" />
								<span>{{ formatFehlerart(gruppe.fehlerart) }}</span>
								<span class="fehlergruppe-headline-linie" />
							</div>
							<div v-for="f in gruppe.fehler" :key="f.getFehlermeldung() + f.getFehlercode()" class="fehlergruppe-item">
								<span class="fehler-icon" />
								<span class="fehler-text">{{ f.getFehlermeldung() }}</span>
							</div>
						</div>
					</div>

					<!-- Statistik Fehlergruppen -->
					<fieldset v-if="hasStatisticFehler" class="fehlergruppen-container fehlergruppen-container-statistik">
						<!-- Statistik Headline auf der Rahmenlinie -->
						<legend class="statistic-headline">
							<span class="icon i-ri-bar-chart-2-line icon-ui-statistic pointer-events-auto" />
							<span>Statistik</span>
						</legend>

						<div v-for="gruppe in statisticGruppen" :key="gruppe.fehlerart.toString()" class="fehlergruppe fehlergruppe-fehlerart">
							<div class="fehlergruppe-headline-fehlerart">
								<span class="icon" :class="gruppe.iconClasses" />
								<span>{{ formatFehlerart(gruppe.fehlerart) }}</span>
								<span class="fehlergruppe-headline-linie" />
							</div>
							<div v-for="f in gruppe.fehler" :key="f.getFehlermeldung() + f.getFehlercode()" class="fehlergruppe-item">
								<div class="fehler-badge">{{ f.getFehlercode() }}</div>
								<span class="fehler-text">{{ f.getFehlermeldung() }}</span>
							</div>
						</div>
					</fieldset>
				</div>
			</template>
		</svws-ui-tooltip>
	</div>
</template>
<script setup lang="ts">

	import { computed } from "vue";

	import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
	import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";

	import type { ValidationResult } from "../validation/ValidationResult";

	const props = defineProps<{
		validationResult: ValidationResult;
		disabled?: boolean;
	}>();

	const hasBlockierendeFehler = computed(() => props.validationResult.hasBlockierendeFehler);
	const hasStatisticFehler = computed(() => !statisticFehler.value.isEmpty());
	const hasNonStatisticFehler = computed(() => !nonStatisticFehler.value.isEmpty());

	/** Die Darstellung einer Fehlerart in der Überschrift ihrer Gruppe */
	interface FehlerartDarstellung {
		fehlerart: ValidatorFehlerart;
		iconClasses: string;
	}

	/** Eine Gruppe von Fehlern derselben Fehlerart mit der Darstellung für die Überschrift */
	interface FehlerartGruppe extends FehlerartDarstellung {
		fehler: List<ValidatorFehler>;
	}

	/** Die Fehlerarten in der Reihenfolge der Anzeige mit dem Icon für die Überschriften */
	const fehlerartDarstellungen: Array<FehlerartDarstellung> = [
		{ fehlerart: ValidatorFehlerart.MUSS, iconClasses: "i-ri-alert-fill icon-ui-danger" },
		{ fehlerart: ValidatorFehlerart.KANN, iconClasses: "i-ri-error-warning-fill icon-ui-caution" },
		{ fehlerart: ValidatorFehlerart.HINWEIS, iconClasses: "i-ri-question-fill icon-ui-warning" },
	];

	const statisticGruppen = computed(() => getFehlerartGruppen(statisticFehler.value));
	const nonStatisticGruppen = computed(() => getFehlerartGruppen(nonStatisticFehler.value));

	const statisticFehler = computed<List<ValidatorFehler>>(() => {
		const statisticFehler = new ArrayList<ValidatorFehler>();
		for (const fehler of props.validationResult.fehler) {
			if (isStatisticFehler(fehler) && !fehler.isBlocking()) {
				statisticFehler.add(fehler);
			}
		}
		return statisticFehler;
	});

	const nonStatisticFehler = computed<List<ValidatorFehler>>(() => {
		const nonStatisticFehler = new ArrayList<ValidatorFehler>();
		for (const fehler of props.validationResult.fehler) {
			if (!isStatisticFehler(fehler) && !fehler.isBlocking()) {
				nonStatisticFehler.add(fehler);
			}
		}
		return nonStatisticFehler;
	});

	const parentFehlerart = computed(() => props.validationResult.fehlerart);

	const tooltipIconClasses = computed(() => {
		return {
			'icon-ui-disabled': props.disabled,
			'i-ri-alert-fill': (parentFehlerart.value.ordinal() === ValidatorFehlerart.MUSS.ordinal()),
			'icon-ui-danger': !props.disabled && (parentFehlerart.value.ordinal() === ValidatorFehlerart.MUSS.ordinal()),
			'i-ri-error-warning-fill': (parentFehlerart.value.ordinal() === ValidatorFehlerart.KANN.ordinal()),
			'icon-ui-caution': !props.disabled && (parentFehlerart.value.ordinal() === ValidatorFehlerart.KANN.ordinal()),
			'i-ri-question-fill': (parentFehlerart.value.ordinal() === ValidatorFehlerart.HINWEIS.ordinal()),
			'icon-ui-warning': !props.disabled && (parentFehlerart.value.ordinal() === ValidatorFehlerart.HINWEIS.ordinal()),
		};
	});

	function getFehlerByFehlerart(fehler: List<ValidatorFehler>, fehlerart: ValidatorFehlerart) {
		const fehlerByFehlerart = new ArrayList<ValidatorFehler>();
		for (const f of fehler) {
			if (f.getFehlerart().ordinal() === fehlerart.ordinal()) {
				fehlerByFehlerart.add(f);
			}
		}
		return fehlerByFehlerart;
	}

	function getFehlerartGruppen(fehler: List<ValidatorFehler>): Array<FehlerartGruppe> {
		return fehlerartDarstellungen
			.map(darstellung => ({ ...darstellung, fehler: getFehlerByFehlerart(fehler, darstellung.fehlerart) }))
			.filter(gruppe => !gruppe.fehler.isEmpty());
	}

	function formatFehlerart(fehlerart: ValidatorFehlerart): string {
		const bezeichnung = fehlerart.toString();
		return bezeichnung.charAt(0) + bezeichnung.slice(1).toLowerCase();
	}

	function isStatisticFehler(fehler: ValidatorFehler) {
		return fehler.getFehlercode() !== "";
	}

</script>
