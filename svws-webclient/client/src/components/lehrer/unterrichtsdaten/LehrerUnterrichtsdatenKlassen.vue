<template>
	<ui-table-grid :manager="() => gridManager" name="Klassenunterricht" hide-selection class="w-full max-w-full">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row, index }">
			<td class="text-left" :class="getSeparatorClass(index)">
				{{ unterrichtsdaten.getKuerzelFach(row.idFach) }}
				<span v-if="row.istZusatzkraft" class="text-ui-secondary ml-1" title="Die Lehrkraft ist in diesem Unterricht Zusatzkraft">(Zusatzkraft)</span>
			</td>
			<td :class="getSeparatorClass(index)">
				<button type="button" class="inline-flex items-center gap-1" :title="`Zur Klasse ${row.klasse.kuerzel ?? ''}`"
					@click="unterrichtsdaten.gotoKlasse(row.klasse.id)">
					<span class="icon-sm i-ri-link" />
					{{ row.klasse.kuerzel }}
				</button>
			</td>
			<td :class="getSeparatorClass(index)">{{ unterrichtsdaten.getJahrgangKlasse(row) }}</td>
			<td :class="getSeparatorClass(index)">{{ row.kursart || "—" }}</td>
			<td class="text-right font-bold" :class="getSeparatorClass(index)">{{ formatStunden(row.wochenstunden) }}</td>
			<td :class="getSeparatorClass(index)">
				<!-- Die Zellen der Tabelle sind Block-Elemente, daher steht der Hinweis in einem eigenen Flex-Container hinter der Anzahl -->
				<div class="flex justify-end items-center gap-1">
					<button type="button" class="inline-flex items-center gap-1" title="Schüler der Klasse anzeigen" @click="openModal(row)">
						{{ row.schuelerMitLeistungsdaten.length }}
						<span class="icon-sm i-ri-eye-line" />
					</button>
					<!-- Der Platz für den Hinweis bleibt auch ohne Hinweis frei, damit die Anzahlen untereinander stehen -->
					<div class="w-4 shrink-0 flex">
						<ui-validation-tooltip v-if="row.validation.hasFehler" :validation-result="row.validation" />
					</div>
				</div>
			</td>
			<td :class="getSeparatorClass(index)">
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzLehrerPatch(row)" :actions="getRowActions(row)" />
			</td>
		</template>
		<template #footer>
			<td class="text-left font-bold bg-ui-neutral">Summe</td>
			<td class="bg-ui-neutral" />
			<td class="bg-ui-neutral" />
			<td class="bg-ui-neutral" />
			<td class="text-right font-bold bg-ui-neutral">{{ formatStunden(summe) }}</td>
			<td class="bg-ui-neutral" />
			<td class="pr-1 py-1 bg-ui-neutral">
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzUnterrichtCreate" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<lehrer-unterrichtsdaten-klassenunterricht-modal v-if="showModalAnlegen" v-model:show="showModalAnlegen" />
	<lehrer-unterrichtsdaten-lehrer-modal v-if="rowLehrer !== null" :show="rowLehrer !== null" @update:show="closeModalLehrer" :row="rowLehrer" />
	<lehrer-unterrichtsdaten-schueler-modal v-if="selectedRow !== null" :show="selectedRow !== null" @update:show="closeModal"
		:titel="`Klasse ${selectedRow.klasse.kuerzel ?? ''}, ${unterrichtsdaten.getKuerzelFach(selectedRow.idFach)}${(selectedRow.kursart === '') ? '' : ` (${selectedRow.kursart})`}`"
		:gruppen="[
			{ titel: 'Mit Leistungsdaten in diesem Unterricht', schueler: selectedRow.schuelerMitLeistungsdaten, istHinweis: false },
			{ titel: 'Im Fach bei einer anderen Lehrkraft oder mit anderer Kursart', schueler: selectedRow.schuelerAndereLehrkraft, istHinweis: true },
			{ titel: 'Ohne Leistungsdaten im Fach', schueler: selectedRow.schuelerOhneLeistungsdaten, istHinweis: true },
		]" />
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from "vue";

	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import type { LehrerUnterrichtKlasseRow } from "~/states/lehrer/LehrerUnterrichtsdatenState";

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

	/** Gibt an, ob das Modal zum Anlegen von Klassenunterricht angezeigt wird */
	const showModalAnlegen = ref<boolean>(false);

	/** Die Zeile, deren Schüler im Modal angezeigt werden, oder null */
	const selectedRow = shallowRef<LehrerUnterrichtKlasseRow | null>(null);

	/** Die Zeile, in der die Lehrkraft ausgetragen oder ersetzt wird, oder null */
	const rowLehrer = shallowRef<LehrerUnterrichtKlasseRow | null>(null);

	/** Die Aktion zum Anlegen von Unterricht in der Summenzeile */
	const footerActions: TableAction[] = [{ label: "Klassenunterricht anlegen", action: () => showModalAnlegen.value = true, iconClasses: "i-ri-add-line" }];

	const rows = computed<LehrerUnterrichtKlasseRow[]>(() => unterrichtsdaten.klassenunterricht);

	/** Der Index der ersten Zeile als Zusatzkraft, diese wird optisch von den übrigen Zeilen abgetrennt */
	const indexErsteZusatzkraft = computed<number>(() => rows.value.findIndex(z => z.istZusatzkraft));

	const summe = computed<number>(() => unterrichtsdaten.getBilanz(null).klassenunterricht);

	const gridManager = new GridManager<string, LehrerUnterrichtKlasseRow, LehrerUnterrichtKlasseRow[]>({
		daten: rows,
		getRowKey: row => [row.istZusatzkraft ? 1 : 0, row.klasse.id, row.idFach, row.kursart].join("|"),
		columns: [
			{ kuerzel: "Fach", name: "Fach", width: "minmax(8rem, 1fr)" },
			{ kuerzel: "Klasse", name: "Klasse", width: "5rem" },
			{ kuerzel: "Jg.", name: "Jahrgang", width: "4rem" },
			{ kuerzel: "Kursart", name: "Kursart", width: "5.5rem" },
			{ kuerzel: "Std.", name: "Wochenstunden der Lehrkraft", width: "4.5rem" },
			{ kuerzel: "Schüler", name: "Anzahl der Schüler mit Leistungsdaten in diesem Unterricht", width: "5.5rem" },
			{ kuerzel: "", name: "Aktionen", width: "3rem" },
		],
	});

	function getSeparatorClass(index: number): string {
		return ((index === indexErsteZusatzkraft.value) && (index > 0)) ? "border-t-2 border-ui-secondary" : "";
	}

	function formatStunden(stunden: number): string {
		return stunden.toLocaleString("de-DE", { maximumFractionDigits: 2 });
	}

	function closeModal(show: boolean): void {
		if (!show) {
			selectedRow.value = null;
		}
	}

	function openModal(row: LehrerUnterrichtKlasseRow): void {
		selectedRow.value = row;
	}

	function closeModalLehrer(show: boolean): void {
		if (!show) {
			rowLehrer.value = null;
		}
	}

	function getRowActions(row: LehrerUnterrichtKlasseRow): TableAction[] {
		return [{ label: unterrichtsdaten.canDeleteUnterricht(row) ? "Lehrkraft austragen, ersetzen oder Unterricht entfernen" : "Lehrkraft austragen oder ersetzen", action: () => rowLehrer.value = row, iconClasses: "i-ri-user-shared-line" }];
	}

</script>
