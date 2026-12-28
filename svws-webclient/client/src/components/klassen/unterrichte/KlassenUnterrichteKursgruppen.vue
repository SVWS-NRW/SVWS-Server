<template>
	<ui-table-grid :manager="() => gridManager" name="Kursgruppen" hide-selection class="w-full max-w-full">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row }">
			<td class="text-left">{{ row.bezeichnung }}</td>
			<td class="text-left">{{ row.kurse.map(k => k.kuerzel).join(", ") }}</td>
			<td>
				<!-- Die Zellen der Tabelle sind Block-Elemente, daher steht der Hinweis in einem eigenen Flex-Container hinter der Anzahl -->
				<div class="flex justify-end items-center gap-1">
					<button v-if="row.schuelerOhneKurs.length > 0" type="button" class="inline-flex items-center gap-1" title="Schüler ohne Kurs anzeigen"
						@click="rowSchueler = row">
						{{ row.schuelerOhneKurs.length }}
						<span class="icon-sm i-ri-eye-line" />
					</button>
					<span v-else>—</span>
					<!-- Der Platz für den Hinweis bleibt auch ohne Hinweis frei, damit die Anzahlen untereinander stehen -->
					<div class="w-4 shrink-0 flex">
						<ui-validation-tooltip v-if="row.validation.hasFehler" :validation-result="row.validation" />
					</div>
				</div>
			</td>
			<td>
				<ui-table-actions v-if="(row.schiene === null) && unterrichtsdaten.hatKompetenzSchienen"
					:actions="[{ label: 'Schiene bei den Kursen der Gruppe eintragen', action: () => rowSchiene = row, iconClasses: 'i-ri-calendar-event-line' }]" />
			</td>
		</template>
	</ui-table-grid>
	<klassen-unterrichte-schienen-modal v-if="rowSchiene !== null" :show="true" @update:show="rowSchiene = null" :gruppe="rowSchiene" />
	<klassen-unterrichte-schueler-modal v-if="rowSchueler !== null" :show="true" @update:show="rowSchueler = null" :titel="rowSchueler.bezeichnung"
		:gruppen="[{ titel: 'Schüler der Klasse ohne Kurs', schueler: rowSchueler.schuelerOhneKurs.map(s => ({ schueler: s, leistungsdaten: null })), istHinweis: true }]" />
</template>

<script setup lang="ts">

	import { computed, shallowRef } from "vue";

	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenKursgruppe } from "~/states/klassen/KlassenKursgruppenBuilder";

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Die Gruppe, deren Schüler ohne Kurs im Modal angezeigt werden, oder null */
	const rowSchueler = shallowRef<KlassenKursgruppe | null>(null);

	/** Die Gruppe, bei deren Kursen eine Schiene eingetragen wird, oder null */
	const rowSchiene = shallowRef<KlassenKursgruppe | null>(null);

	const gridManager = new GridManager<string, KlassenKursgruppe, KlassenKursgruppe[]>({
		daten: computed(() => unterrichtsdaten.kursgruppen),
		getRowKey: row => row.key,
		columns: [
			{ kuerzel: "Gruppe", name: "Kurse, von denen jeder Schüler in der Regel einen besucht", width: "minmax(12rem, 1fr)" },
			{ kuerzel: "Kurse", name: "Kurse der Gruppe mit Schülern der Klasse", width: "minmax(12rem, 2fr)" },
			{ kuerzel: "Ohne Kurs", name: "Anzahl der Schüler der Klasse ohne Kurs dieser Gruppe", width: "7rem" },
			{ kuerzel: "", name: "Aktionen", width: "3rem" },
		],
	});

</script>
