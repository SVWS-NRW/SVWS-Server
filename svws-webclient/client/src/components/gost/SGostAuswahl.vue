<template>
	<div class="h-full flex flex-col">
		<div class="secondary-menu--headline">
			<h1><span class="select-none">Oberstufe</span></h1>
			<div><abschnitt-auswahl /></div>
		</div>
		<div class="secondary-menu--header" />
		<svws-ui-table :clicked="auswahl" clickable :model-value="selected()" @update:model-value="setAuswahl" :selectable="hatUpdateKompetenz" :unselectable
			@update:clicked="gotoAbiturjahrgang" :items :columns :filter-open="false" scroll-into-view :focus-switching-enabled :focus-help-visible allow-arrow-key-selection>
			<template #filterAdvanced>
				<div class="col-span-full flex flex-wrap gap-x-5">
					<svws-ui-checkbox type="toggle" :model-value="filterNurAktuelle()" @update:model-value="setFilterNurAktuelle">Nur Aktuelle Jahrgänge</svws-ui-checkbox>
				</div>
			</template>
			<template #cell(abiturjahr)="{ value }">
				<span v-if="value === -1" class="opacity-25"> — </span>
				<span v-else> {{ value }} </span>
				<svws-ui-spinner :spinning="(apiStatus.pending && value === (auswahl?.abiturjahr))" />
			</template>
			<template #cell(jahrgang)="{ value }">
				<span v-if="!value" class="opacity-25"> — </span>
				<span v-else> {{ value }} </span>
			</template>
			<template #actions v-if="hatUpdateKompetenz">
				<svws-ui-tooltip v-if="mapJahrgaengeOhneAbiJahrgang().size > 0" position="bottom">
					<svws-ui-button type="icon" @click="gotoCreationMode" :has-focus="items.length === 0">
						<span class="icon i-ri-add-line" />
					</svws-ui-button>
					<template #content>Abiturjahr hinzufügen</template>
				</svws-ui-tooltip>
			</template>
		</svws-ui-table>
		<router-view name="gost_child_auswahl" />
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { GostJahrgang } from "@core/core/data/gost/GostJahrgang";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useApiStatusState } from "@ui/states/ApiStatusState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";

	import type { GostAuswahlProps } from "./SGostAuswahlProps";

	const props = defineProps<GostAuswahlProps>();
	const apiStatus = useApiStatusState();
	const benutzerState = useBenutzerState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const columns = [
		{ key: "bezeichnung", label: "Abiturjahrgang", sortable: true, span: 2 },
		{ key: "abiturjahr", label: "Jahr", sortable: true },
		{ key: "jahrgang", label: "Stufe", sortable: true }];

	const items = computed<GostJahrgang[]>(() => {
		const list = [...props.mapAbiturjahrgaenge().values()];
		const filtern = props.filterNurAktuelle();
		return list.filter(a => filtern && !a.istAbgeschlossen).sort((a, b) => (a.bezeichnung ?? "") < (b.bezeichnung ?? "") ? 1 : -1);
	});

	const hatUpdateKompetenz = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.OBERSTUFE_ABITURJAHRGAENGE_VERWALTEN));

	const unselectable = computed(() => {
		const set = new Set<GostJahrgang>();
		for (const j of items.value) {
			if (j.abiturjahr < 0) {
				set.add(j);
			}
		}
		return set;
	});

	async function setAuswahl(list: GostJahrgang[]) {
		props.setSelected(list);
		if (props.selected().length > 0) {
			await props.gotoGruppenprozess(true);
		} else {
			let auswahl;
			if (props.auswahl === undefined) {
				[auswahl] = items.value;
			} else {
				auswahl = props.auswahl;
			}
			await props.gotoAbiturjahrgang(auswahl);
		}
	}

</script>
