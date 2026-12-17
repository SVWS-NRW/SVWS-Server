<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe> <hilfe-statistik-schueler /> </svws-ui-modal-hilfe>
	</Teleport>
	<div class="page flex gap-8">
		<div class="flex flex-col gap-4 w-fit">
			<ui-select label="Schüler" class="w-64" v-model="schuelerFilter" :manager="schuelerFilterManager" :removable="false" />
			<ui-table-grid :manager="() => gridManager">
				<template #default="{ row: [eintrag, fehler, anzahl] }">
					<template v-if="(fehler === null) && (eintrag === null)">
						<td class="text-left bg-ui-50">
							—
						</td>
						<td class="flex flex-row justify-between text-left bg-ui-50">
							<div>Allgemein</div>
							<div>{{ anzahl }} Fehler</div>
						</td>
					</template>
					<template v-else-if="(fehler === null) && (eintrag !== null)">
						<td class="text-left bg-ui-50">
							{{ SchuelerStatus.data().getWertByID(getEintrag(eintrag.id).status).name() }}
						</td>
						<td class="flex flex-row justify-between text-left bg-ui-50">
							<div>{{ getEintrag(eintrag.id).nachname }}, {{ getEintrag(eintrag.id).vorname }}</div>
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
		</div>
		<div v-if="hasAuswahl && (schuelerAuswahlState.idSelected !== null)" class="flex min-w-0 flex-1 flex-col">
			<div class="font-bold ml-8 mb-4 flex flex-row items-center" @click="schuelerAuswahlState.gotoSchueler(schuelerAuswahlState.selected)"><span class="mr-2 icon cursor-pointer i-ri-link" /> {{ schuelerAuswahlState.selected.nachname }}, {{ schuelerAuswahlState.selected.vorname }}</div>
			<svws-ui-tab-bar :tab-manager="() => tabManager">
				<schueler-individualdaten v-if="tabManager.tab.name === 'SS'" :zeige-alles="false" />
				<schueler-schulbesuch v-if="(tabManager.tab.name === 'SB') && schuelerAuswahlState.schulbesuchsdaten.hasDaten" />
				<schueler-betriebe v-if="(tabManager.tab.name === 'SA') && schuelerAuswahlState.betriebe.hasDaten" />
				<statistik-schueler-lernabschnitte v-if="(tabManager.tab.name === 'SL') && schuelerAuswahlState.lernabschnitte.hasDaten" />
			</svws-ui-tab-bar>
		</div>
		<div v-else class="app--content--placeholder flex flex-col">
			<span class="icon i-ri-checkbox-line" />
			<div class="text-5xl text-uistatic-50">Es wurden keine Fehler gefunden.</div>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
	import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
	import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
	import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { StatistikSchuelerFilter, useStatistikState } from "@ui/states/statistik/StatistikState";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import { TabManager } from "@ui/ui/nav/TabManager";

	import { useStatistikFehlerAuswahl } from "~/composables/useStatistikFehlerAuswahl";
	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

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

	const statistikState = useStatistikState();
	const schuelerAuswahlState = useSchuelerAuswahlState();

	function getEintrag(id: number) {
		const eintrag = statistikState.mapSchueler.get(id);
		if (eintrag === undefined) {
			throw new DeveloperNotificationException("Es wurde ein Schüler mit ungültiger ID gesucht");
		}
		return eintrag;
	}

	const gridManager = new GridManager<string, readonly [SchuelerStatistikGesamt | null, ValidatorFehler | null, number], List<readonly [SchuelerStatistikGesamt | null, ValidatorFehler | null, number]>>({
		daten: computed(() => {
			const liste = new ArrayList<readonly [SchuelerStatistikGesamt | null, ValidatorFehler | null, number]>();
			const allgFehler = statistikState.validatorGesamt.getFehlerBySchuelerID(-1);
			if (!allgFehler.isEmpty()) {
				liste.add([null, null, allgFehler.size()]);
				for (let i = 0; i < allgFehler.size(); i++) {
					liste.add([null, allgFehler.get(i), i]);
				}
			}
			for (const eintrag of statistikState.schuelerGefiltert) {
				const fehlerListe = statistikState.validatorGesamt.getFehlerBySchuelerID(eintrag.id);
				if (!fehlerListe.isEmpty()) {
					liste.add([eintrag, null, fehlerListe.size()]);
					for (let i = 0; i < fehlerListe.size(); i++) {
						liste.add([eintrag, fehlerListe.get(i), i]);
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

	const schuelerFilterManager = new SelectManager({
		options: Object.values(StatistikSchuelerFilter),
		optionDisplayText: filter => filter,
		selectionDisplayText: filter => filter,
		sort: "unsorted",
	});

	/** Der Schlüssel einer Zeile der Fehlerliste aus Zeilenschlüssel und Fehlercode */
	function getKeyZeile(index: number): string {
		const zeile = gridManager.daten.get(index);
		return `${gridManager.getRowKey(zeile)}_${zeile[1]?.getFehlercode() ?? ''}`;
	}

	// Beim Wechsel der Schülermenge behält die Zeile mit dem Fokus diesen, sofern sie noch enthalten ist, sonst erhält ihn die erste Zeile
	const schuelerFilter = computed<StatistikSchuelerFilter>({
		get: () => statistikState.schuelerFilter,
		set: (value) => {
			const focusRow = gridManager.focusRow;
			const key = ((focusRow === null) || (focusRow >= gridManager.daten.size())) ? null : getKeyZeile(focusRow);
			statistikState.schuelerFilter = value;
			if (gridManager.daten.isEmpty()) {
				return;
			}
			let index = 0;
			for (let i = 0; i < gridManager.daten.size(); i++) {
				if (getKeyZeile(i) === key) {
					index = i;
					break;
				}
			}
			gridManager.doFocusRowIfNotFocussed(index);
		},
	});

	const tabs = [
		{ name: "SS", text: "Stammdaten" },
		{ name: "SB", text: "Schulbesuch" },
	];
	if ([Schulform.BK, Schulform.SB].includes(useSchuleState().schulform)) {
		tabs.push({ name: "SA", text: "Betriebe" });
	}
	tabs.push({ name: "SL", text: "Lernabschnitte" });


	// Die Schulbesuchsdaten, die Betriebe und die Lernabschnitte werden nur geladen, solange der jeweilige Reiter ausgewählt ist
	// (siehe auch RouteStatistikSchueler.leaveBefore)
	const tabManager = new TabManager(tabs, tabs[0], async (tab) => {
		if (tab.name === tabManager.tab.name) {
			return;
		}
		if (tabManager.tab.name === "SB") {
			await schuelerAuswahlState.unloadSchulbesuchsdaten();
		} else if (tabManager.tab.name === "SA") {
			await schuelerAuswahlState.unloadBetriebe();
		} else if (tabManager.tab.name === "SL") {
			await statistikState.unloadSchuelerLernabschnitte();
		}
		if (tab.name === "SB") {
			await schuelerAuswahlState.loadSchulbesuchsdaten();
		} else if (tab.name === "SA") {
			await schuelerAuswahlState.loadBetriebe();
		} else if (tab.name === "SL") {
			await statistikState.loadSchuelerLernabschnitte();
		}
	});

	const { hasAuswahl } = useStatistikFehlerAuswahl({
		gridManager,
		tabManager,
		getIdSelected: () => schuelerAuswahlState.idSelected,
		setEintrag: statistikState.setSchueler,
		tabDefault: "SS",
		laengePraefix: 2,
	});

</script>
