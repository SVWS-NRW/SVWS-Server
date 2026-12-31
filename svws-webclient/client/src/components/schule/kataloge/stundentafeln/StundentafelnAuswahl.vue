<template>
	<div class="h-full flex flex-col">
		<div class="secondary-menu--headline">
			<h1>Stundentafeln</h1>
		</div>
		<div class="secondary-menu--header" />
		<div class="secondary-menu--content">
			<svws-ui-table v-model="stundentafeln"
				v-model:clicked="selectedStundentafel"
				:items="state.filter.visible" :columns
				clickable :selectable count :filtered="state.filter.isActive" :filter-reset="state.filter.setDefault"
				:focus-switching-enabled :focus-help-visible scroll scroll-into-view filter-open>
				<template #search>
					<svws-ui-text-input v-model="state.filter.search" type="search" placeholder="Suchen" />
				</template>
				<template #filterAdvanced>
					<svws-ui-checkbox type="toggle" v-model="state.filter.nurSichtbarModel">Nur Sichtbare</svws-ui-checkbox>
					<svws-ui-multi-select v-model="state.filter.jahrgaengeModel" title="Jahrgang" :items="state.filter.options.jahrgaenge"
						:item-text="getKuerzel" :item-filter="findByKuerzel" />
					<svws-ui-multi-select v-model="state.filter.schulgliederungenModel" title="Schulgliederung" :items="state.filter.options.schulgliederungen"
						:item-text="getTextSchulgliederung" />
					<svws-ui-multi-select v-if="state.hasGewichtungAndFachklasse" v-model="state.filter.fachklassenModel" title="Fachklasse"
						:items="state.filter.options.fachklassen" :item-text="getKuerzel" :item-filter="findByKuerzel" />
				</template>
				<template #cell(idJahrgang)="{ rowData }">
					{{ state.getJahrgang(rowData.idJahrgang)?.kuerzel ?? "—" }}
				</template>
				<template #cell(idFachklasse)="{ rowData }">
					{{ (rowData.idFachklasse === null) ? "" : (state.fachklassen.get(rowData.idFachklasse)?.kuerzel ?? "—") }}
				</template>
				<template #actions v-if="state.hasUpdateKompetenz">
					<svws-ui-tooltip position="bottom">
						<svws-ui-button type="icon"
							@click="state.navigator.gotoHinzufuegen(true)"
							:has-focus="state.filter.visible.isEmpty()" :disabled="isHinzufuegenView">
							<span class="icon i-ri-add-line" />
						</svws-ui-button>
						<template #content>
							Neue Stundentafel anlegen
						</template>
					</svws-ui-tooltip>
				</template>
			</svws-ui-table>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	const state = useStundentafelnAuswahlState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	// Die Mehrfachauswahl wird zum Löschen benötigt, das auch ohne die Kompetenz zum Ändern möglich ist
	const selectable = computed<boolean>(() => state.hasUpdateKompetenz || state.hasDeleteKompetenz);

	const isHinzufuegenView = computed<boolean>(() => state.navigator.activeViewType === ViewType.HINZUFUEGEN);
	const isGruppenprozesseOrHinzufuegenView = computed<boolean>(() => (state.navigator.activeViewType === ViewType.GRUPPENPROZESSE) || isHinzufuegenView.value);

	const stundentafeln = computed<Stundentafel[]>({
		get: () => [...state.liste.auswahl()],
		set: (v: Stundentafel[]) => void setAuswahl(v),
	});

	const selectedStundentafel = computed<Stundentafel | null>({
		get: () => (!isGruppenprozesseOrHinzufuegenView.value && state.stammdaten.hasDaten) ? state.selected : null,
		set: (v: Stundentafel | null) => void state.navigator.select(v?.id ?? null),
	});

	const columns = computed(() => [
		{ key: "bezeichnung", label: "Bezeichnung", sortable: true, span: 3 },
		{ key: "idJahrgang", label: "Jahrgang", tooltip: "Jahrgang (JU: jahrgangsübergreifend)", span: 1.5 },
		...(state.hasGewichtungAndFachklasse ? [{ key: "idFachklasse", label: "Fachklasse", span: 1.5 }] : []),
	]);

	function getKuerzel(eintrag: JahrgangsDaten | FachklasseEintrag): string {
		return eintrag.kuerzel ?? "";
	}

	function findByKuerzel(items: Iterable<JahrgangsDaten | FachklasseEintrag>, search: string) {
		return [...items].filter(i => getKuerzel(i).toLocaleLowerCase().includes(search.toLocaleLowerCase()));
	}

	function getTextSchulgliederung(schulgliederung: Schulgliederung): string {
		return schulgliederung.daten(state.filter.options.schuljahr)?.kuerzel ?? "—";
	}

	async function setAuswahl(items: Stundentafel[]): Promise<void> {
		await state.setMultiSelection(items);
		if (state.liste.auswahlExists()) {
			await state.navigator.gotoGruppenprozesse(true);
		} else {
			await state.navigator.select(state.idSelected);
		}
	}

</script>
