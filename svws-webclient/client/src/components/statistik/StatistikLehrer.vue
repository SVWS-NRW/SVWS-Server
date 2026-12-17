<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe> <hilfe-statistik-lehrer /> </svws-ui-modal-hilfe>
	</Teleport>
	<div class="page flex gap-8">
		<ui-table-grid :manager="() => gridManager" class="w-fit">
			<template #default="{ row: [lehrer, fehler, anzahl] }">
				<template v-if="(fehler === null) && (lehrer === null)">
					<td class="text-left bg-ui-50">
						—
					</td>
					<td class="flex flex-row justify-between text-left bg-ui-50">
						<div>Allgemein</div>
						<div>{{ anzahl }} Fehler</div>
					</td>
				</template>
				<template v-else-if="(fehler === null) && (lehrer !== null)">
					<td class="text-left bg-ui-50">
						{{ lehrer.kuerzel }}
					</td>
					<td class="flex flex-row justify-between text-left bg-ui-50">
						<div>{{ lehrer.nachname }}, {{ lehrer.vorname }}</div>
						<div>{{ anzahl }} Fehler</div>
					</td>
				</template>
				<template v-else-if="fehler !== null">
					<td class="text-left p-1">
						<div class="flex flex-row gap-2 justify-between items-center">
							<span class="max-w-fit px-1 bg-ui-selected border-ui-selected text-ui-onselected border font-mono text-xs rounded-sm">{{ fehler.getFehlercode() }}</span>
							<span class="icon" :class="getIconClass(fehler.getFehlerart())" />
						</div>
					</td>
					<td class="text-left">
						{{ fehler.getFehlermeldung() }}
					</td>
				</template>
			</template>
		</ui-table-grid>
		<div v-if="hasAuswahl && (lehrerAuswahlState.idSelected !== null)" class="flex min-w-0 flex-1 flex-col">
			<div class="font-bold ml-8 mb-4 flex flex-row items-center" @click="lehrerAuswahlState.gotoLehrer(lehrerAuswahlState.selected)"><span class="icon cursor-pointer i-ri-link" /> {{ lehrerAuswahlState.selected.nachname }}, {{ lehrerAuswahlState.selected.vorname }}</div>
			<svws-ui-tab-bar :tab-manager="() => tabManager">
				<lehrer-individualdaten v-if="tabManager.tab.name === 'LS'" :zeige-alles="false" />
				<lehrer-personaldaten v-if="(tabManager.tab.name === 'LP') && lehrerAuswahlState.personaldaten.hasDaten" />
				<lehrer-unterrichtsdaten v-if="(tabManager.tab.name === 'LU') && lehrerAuswahlState.personaldaten.hasDaten && lehrerAuswahlState.unterrichtsdaten.hasDaten" />
			</svws-ui-tab-bar>
		</div>
		<div v-else class="app--content--placeholder flex flex-col">
			<span class="icon i-ri-checkbox-line" />
			<div class="text-5xl text-uistatic-50">Es wurden keine Fehler gefunden.</div>
		</div>
	</div>
</template>

<script setup lang="ts">
	import { computed } from 'vue';

	import type { LehrerStatistikGesamt } from '@core/asd/data/statistik/LehrerStatistikGesamt';
	import type { ValidatorFehler } from '@core/asd/validate/ValidatorFehler';
	import { ValidatorFehlerart } from '@core/asd/validate/ValidatorFehlerart';
	import { ArrayList } from '@core/java/util/ArrayList';
	import type { List } from '@core/java/util/List';
	import { useStatistikState } from '@ui/states/statistik/StatistikState';
	import { useRegionSwitch } from '@ui/ui/composables/useRegionSwitch';
	import { GridManager } from '@ui/ui/controls/tablegrid/GridManager';
	import { TabManager } from '@ui/ui/nav/TabManager';

	import { useStatistikFehlerAuswahl } from "~/composables/useStatistikFehlerAuswahl";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const statistikState = useStatistikState();
	const lehrerAuswahlState = useLehrerAuswahlState();

	function getIconClass(fehler: ValidatorFehlerart) {
		return {
			'i-ri-alert-fill': (fehler.ordinal() === ValidatorFehlerart.MUSS.ordinal()),
			'icon-ui-danger': (fehler.ordinal() === ValidatorFehlerart.MUSS.ordinal()),
			'i-ri-error-warning-fill': (fehler.ordinal() === ValidatorFehlerart.KANN.ordinal()),
			'icon-ui-caution': (fehler.ordinal() === ValidatorFehlerart.KANN.ordinal()),
			'i-ri-question-fill': (fehler.ordinal() === ValidatorFehlerart.HINWEIS.ordinal()),
			'icon-ui-warning': (fehler.ordinal() === ValidatorFehlerart.HINWEIS.ordinal()),
		};
	}

	const gridManager = new GridManager<string, readonly [LehrerStatistikGesamt | null, ValidatorFehler | null, number], List<readonly [LehrerStatistikGesamt | null, ValidatorFehler | null, number]>>({
		daten: computed(() => {
			const liste = new ArrayList<readonly [LehrerStatistikGesamt | null, ValidatorFehler | null, number]>();
			const allgFehler = statistikState.validatorGesamt.getFehlerByLehrerID(-1);
			if (!allgFehler.isEmpty()) {
				liste.add([null, null, allgFehler.size()]);
				for (let i = 0; i < allgFehler.size(); i++) {
					liste.add([null, allgFehler.get(i), i]);
				}
			}
			for (const lehrer of statistikState.statistikGesamt.lehrer) {
				const fehlerListe = statistikState.validatorGesamt.getFehlerByLehrerID(lehrer.id);
				if (!fehlerListe.isEmpty()) {
					liste.add([lehrer, null, fehlerListe.size()]);
					for (let i = 0; i < fehlerListe.size(); i++) {
						liste.add([lehrer, fehlerListe.get(i), i]);
					}
				}
			}
			return liste;
		}),
		getRowKey: row => `ID_${row[0] === null ? 'allgemein' : row[0].id}_${row[2]}`,
		allowEmptyRowSelection: true,
		columns: [
			// { kuerzel: "Auswahl", name: "Auswahl", width: "3rem", hideable: false },
			{ kuerzel: "Name", name: "Name", width: '6rem' },
			// { kuerzel: "Validator", name: "Validator", width: '1fr' },
			{ kuerzel: "Fehlermeldung", name: "Fehlermeldung", width: '32rem' },
		],
	});

	const tabs = [
		{ name: "LS", text: "Stammdaten" },
		{ name: "LP", text: "Personaldaten" },
		{ name: "LU", text: "Unterricht" },
	];

	/** Die Reiter, welche die Personaldaten benötigen. Der Reiter Unterricht benötigt sie für die Bilanz und die Anrechnungen. */
	const tabsMitPersonaldaten = ["LP", "LU"];

	// Die Personal- und Unterrichtsdaten werden nur geladen, solange ein Reiter ausgewählt ist, der sie benötigt
	// (siehe auch RouteStatistikLehrer.leaveBefore)
	const tabManager = new TabManager(tabs, tabs[0], async (tab) => {
		const tabBisher = tabManager.tab.name;
		if (tab.name === tabBisher) {
			return;
		}
		const loads: Promise<void>[] = [];
		if (tabsMitPersonaldaten.includes(tab.name) && !tabsMitPersonaldaten.includes(tabBisher)) {
			loads.push(lehrerAuswahlState.loadPersonaldaten());
		}
		if (tab.name === "LU") {
			loads.push(lehrerAuswahlState.loadUnterrichtsdaten());
		}
		await Promise.all(loads);
		if (tabBisher === "LU") {
			await lehrerAuswahlState.unloadUnterrichtsdaten();
		}
		if (!tabsMitPersonaldaten.includes(tab.name) && tabsMitPersonaldaten.includes(tabBisher)) {
			await lehrerAuswahlState.unloadPersonaldaten();
		}
	});

	const { hasAuswahl } = useStatistikFehlerAuswahl({
		gridManager,
		tabManager,
		getIdSelected: () => lehrerAuswahlState.idSelected,
		setEintrag: statistikState.setLehrer,
		tabDefault: "LS",
		laengePraefix: 2,
	});

</script>
