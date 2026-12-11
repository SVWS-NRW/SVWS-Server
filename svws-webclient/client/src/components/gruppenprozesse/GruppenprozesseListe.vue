<template>
	<div class="flex flex-col gap-4">
		<ui-table-grid v-if="liste.rows.length > 0" :name :manager="() => gridManager" :footer-count="0" hide-selection>
			<template #header>
				<th class="text-left">{{ columnName }}</th>
				<th class="text-left">Vorhanden</th>
				<th v-for="value of values" :key="value">{{ value }}</th>
				<th class="text-left">Änderung</th>
				<th />
			</template>
			<template #default="{ row }">
				<td class="text-left">{{ row.text }}</td>
				<td class="text-left">
					<gruppenprozesse-liste-vorhanden :liste :row />
				</td>
				<slot name="values" :row :disabled="liste.getPendingType(row.idKatalog) === 'remove'" />
				<td class="text-left font-bold text-ui-brand">{{ getChangesText(liste, row) }}</td>
				<td class="pr-3 py-1">
					<ui-table-actions :actions="getActions(liste, row)" always-visible />
				</td>
			</template>
		</ui-table-grid>
		<div v-else>Keine Einträge vorhanden.</div>
		<ui-select :label="`${columnName} bei allen ergänzen`" :model-value="selected" @update:model-value="addSelected" :manager="selectManager" searchable />
	</div>
</template>

<script setup lang="ts">

	import { computed, nextTick, shallowRef } from "vue";

	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { getActions, getChangesText } from "~/components/gruppenprozesse/GruppenprozesseListeAktionen";
	import type { GruppenprozessListe, GruppenprozessListeRow } from "~/states/GruppenprozessListe";

	const props = withDefaults(defineProps<{
		/** Die Liste mit den ausstehenden Änderungen */
		liste: GruppenprozessListe<any, any>;
		/** Der Name der Tabelle */
		name: string;
		/** Die Überschrift der Spalte mit dem Katalogwert, z.B. "Funktion" */
		columnName: string;
		/** Die IDs der Katalogwerte, die ergänzt werden können */
		katalog: number[];
		/** Die Überschriften der Spalten mit weiteren Werten, deren Zellen der Slot "values" enthält */
		values?: string[];
	}>(), {
		values: () => [],
	});

	defineSlots<{
		values(props: { row: GruppenprozessListeRow<any>, disabled: boolean }): any;
	}>();

	const gridManager = computed(() => new GridManager<number, GruppenprozessListeRow<any>, GruppenprozessListeRow<any>[]>({
		daten: computed(() => props.liste.rows),
		getRowKey: row => row.idKatalog,
		columns: [
			{ kuerzel: "text", name: props.columnName, width: "minmax(10rem,2fr)", hideable: false },
			{ kuerzel: "vorhanden", name: "Vorhanden", width: "7rem", hideable: false },
			...props.values.map(value => ({ kuerzel: value, name: value, width: "6rem", hideable: false })),
			{ kuerzel: "aenderung", name: "Änderung", width: "minmax(9rem,1fr)", hideable: false },
			{ kuerzel: "buttons", name: "Aktionen", width: "6rem", hideable: false },
		],
	}));

	/** Die Auswahl eines neuen Katalogwertes, sie wird nach dem Vormerken wieder geleert */
	const selected = shallowRef<number | null>(null);

	const selectManager = new SelectManager<number>({
		options: computed(() => {
			const idsPresent = new Set(props.liste.rows.map(row => row.idKatalog));
			return props.katalog.filter(id => !idsPresent.has(id)).sort((a, b) => props.liste.compare(a, b));
		}),
		optionDisplayText: id => props.liste.getText(id),
		selectionDisplayText: id => props.liste.getText(id),
	});

	async function addSelected(id: number | null | undefined): Promise<void> {
		if ((id === null) || (id === undefined)) {
			return;
		}
		selected.value = id;
		props.liste.add(id);
		await nextTick();
		selected.value = null;
	}

</script>
