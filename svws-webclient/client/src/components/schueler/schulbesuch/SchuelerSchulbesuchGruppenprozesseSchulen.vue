<template>
	<div class="flex flex-col gap-4">
		<ui-table-grid v-if="liste.rows.length > 0" name="Bisher besuchte Schulen" :manager="() => gridManager" :footer-count="0" hide-selection>
			<template #header>
				<th class="text-left">Schule</th>
				<th class="text-left">Vorhanden</th>
				<th class="text-left">Änderung</th>
				<th />
			</template>
			<template #default="{ row }">
				<td class="text-left">{{ row.text }}</td>
				<td class="text-left">
					<svws-ui-tooltip :indicator="false">
						{{ row.idsPresent.length }} von {{ liste.count }}
						<template #content>
							<div v-if="row.idsPresent.length > 0">Vorhanden: {{ liste.getBezeichnungen(row.idsPresent) }}</div>
							<div v-if="row.idsMissing.length > 0">Fehlt: {{ liste.getBezeichnungen(row.idsMissing) }}</div>
						</template>
					</svws-ui-tooltip>
				</td>
				<td class="text-left font-bold text-ui-brand">{{ getChangesText(liste, row) }}</td>
				<td class="pr-3 py-1">
					<ui-table-actions :actions="getActions(liste, row)" always-visible />
				</td>
			</template>
		</ui-table-grid>
		<div v-else>Keine Einträge vorhanden.</div>
		<schueler-schulbesuch-gruppenprozesse-schule v-for="row of addedRows" :key="row.idKatalog" :liste :row />
		<ui-select label="Schule bei allen ergänzen" :model-value="selected" @update:model-value="addSelected" :manager="schulenManager" searchable />
	</div>
</template>

<script setup lang="ts">

	import { computed, nextTick, shallowRef } from "vue";

	import type { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
	import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
	import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { getActions, getChangesText } from "~/components/gruppenprozesse/GruppenprozesseListeAktionen";
	import type { GruppenprozessListeRow } from "~/states/GruppenprozessListe";
	import type { BisherigeSchulenListe } from "~/states/schueler/SchuelerSchulbesuchBereich";

	import SchuelerSchulbesuchGruppenprozesseSchule from "./SchuelerSchulbesuchGruppenprozesseSchule.vue";

	const props = defineProps<{
		/** Die ausstehenden Änderungen der bisher besuchten Schulen */
		liste: BisherigeSchulenListe;
	}>();

	type Row = GruppenprozessListeRow<SchuelerSchulbesuchSchule>;

	const herkunftschulenState = useHerkunftschulenState();

	const gridManager = new GridManager<number, Row, Row[]>({
		daten: computed(() => props.liste.rows),
		getRowKey: row => row.idKatalog,
		columns: [
			{ kuerzel: "schule", name: "Schule", width: "minmax(10rem,2fr)", hideable: false },
			{ kuerzel: "vorhanden", name: "Vorhanden", width: "7rem", hideable: false },
			{ kuerzel: "aenderung", name: "Änderung", width: "minmax(9rem,1fr)", hideable: false },
			{ kuerzel: "buttons", name: "Aktionen", width: "6rem", hideable: false },
		],
	});

	const addedRows = computed<Row[]>(() => props.liste.rows.filter(isAdded));

	function isAdded(row: Row): boolean {
		return props.liste.getPendingType(row.idKatalog) === "add";
	}

	/** Die Auswahl einer neuen Schule, sie wird nach dem Vormerken wieder geleert */
	const selected = shallowRef<SchulEintrag | null>(null);

	const schulenManager = new SelectManager<SchulEintrag>({
		options: computed(() => {
			const idsPresent = new Set(props.liste.rows.map(row => row.idKatalog));
			return [...herkunftschulenState.herkunftschulen.list].filter(schule => !idsPresent.has(schule.id));
		}),
		optionDisplayText: schule => props.liste.getText(schule.id),
		selectionDisplayText: schule => props.liste.getText(schule.id),
	});

	async function addSelected(schule: SchulEintrag | null | undefined): Promise<void> {
		if ((schule === null) || (schule === undefined)) {
			return;
		}
		selected.value = schule;
		props.liste.add(schule.id);
		await nextTick();
		selected.value = null;
	}

</script>
