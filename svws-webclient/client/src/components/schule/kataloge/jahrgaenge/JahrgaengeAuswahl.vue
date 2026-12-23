<template>
	<div class="h-full flex flex-col">
		<div class="secondary-menu--headline">
			<h1>Jahrgänge</h1>
		</div>
		<div class="secondary-menu--header" />
		<div class="secondary-menu--content">
			<svws-ui-table v-model="jahrgaenge"
				v-model:clicked="selectedJahrgaenge"
				:items="state.filter.visible" :columns
				clickable :selectable="!readonly" count :focus-switching-enabled :focus-help-visible scroll scroll-into-view filter-open>
				<template #search>
					<svws-ui-text-input v-model="state.filter.search" type="search" placeholder="Suchen" />
				</template>
				<template #filterAdvanced>
					<svws-ui-checkbox type="toggle" v-model="state.filter.nurSichtbarModel">Nur Sichtbare</svws-ui-checkbox>
				</template>
				<template #actions v-if="!readonly">
					<svws-ui-tooltip position="bottom">
						<svws-ui-button type="icon" v-if="benutzerState.benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN)"
							@click="state.navigator.gotoHinzufuegen(true)"
							:has-focus="noFilteredEntries" :disabled="isHinzufuegenView">
							<span class="icon i-ri-add-line" />
						</svws-ui-button>
						<template #content>
							Neuen Jahrgang anlegen
						</template>
					</svws-ui-tooltip>
				</template>
			</svws-ui-table>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import { useJahrgaengeAuswahlState } from "~/states/jahrgaenge/JahrgaengeAuswahlState";

	const state = useJahrgaengeAuswahlState();
	const benutzerState = useBenutzerState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();
	const readonly = computed<boolean>(() => !benutzerState.benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN));
	const isHinzufuegenView = computed<boolean>(() => state.navigator.activeViewType === ViewType.HINZUFUEGEN);
	const isGruppenprozesseOrHinzufuegenView = computed<boolean>(() => (state.navigator.activeViewType === ViewType.GRUPPENPROZESSE) || isHinzufuegenView.value);
	const noFilteredEntries = computed<boolean>(() => state.filter.visible.isEmpty());

	const jahrgaenge = computed<JahrgangsDaten[]>({
		get: () => [...state.liste.auswahl()],
		set: (v: JahrgangsDaten[]) => void setAuswahl(v),
	});

	const selectedJahrgaenge = computed<JahrgangsDaten | null>({
		get: () => (!isGruppenprozesseOrHinzufuegenView.value && state.stammdaten.hasDaten) ? state.selected : null,
		set: (v: JahrgangsDaten | null) => void state.navigator.select(v?.id ?? null),
	});

	const columns = [
		{ key: "kuerzel", label: "Kürzel", sortable: true, defaultSort: "asc" },
		{ key: "bezeichnung", label: "Bezeichnung", sortable: true, span: 3 },
	];

	async function setAuswahl(items: JahrgangsDaten[]): Promise<void> {
		await state.setMultiSelection(items);
		if (state.liste.auswahlExists()) {
			await state.navigator.gotoGruppenprozesse(true);
		} else {
			await state.navigator.select(state.stammdaten.vorherige?.id);
		}
	}

</script>
