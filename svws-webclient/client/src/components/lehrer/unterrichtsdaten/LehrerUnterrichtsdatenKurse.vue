<template>
	<ui-table-grid :manager="() => gridManager" name="Kursunterricht" hide-selection class="w-full max-w-full">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row, index }">
			<td class="text-left" :class="getSeparatorClass(index)">
				<button type="button" class="inline-flex items-center gap-1" :title="`Zum Kurs ${row.kurs.kuerzel}`" @click="unterrichtsdaten.gotoKurs(row.kurs.id)">
					<span class="icon-sm i-ri-link" />
					{{ row.kurs.kuerzel }}
				</button>
				<span v-if="row.istZusatzkraft" class="text-ui-secondary ml-1" title="Die Lehrkraft ist als weitere Lehrkraft im Kurs eingetragen">(Zusatzkraft)</span>
			</td>
			<td :class="getSeparatorClass(index)">{{ unterrichtsdaten.getJahrgangKurs(row.kurs) }}</td>
			<td class="text-right" :class="getSeparatorClass(index)">{{ formatStunden(row.kurs.wochenstunden) }}</td>
			<td :class="getSeparatorClass(index)">{{ unterrichtsdaten.getKuerzelLehrer(row.kurs.idLehrer) }}</td>
			<td class="text-right font-bold" :class="getSeparatorClass(index)">
				{{ row.istNurInLeistungsdaten ? "—" : formatStunden(row.wochenstunden) }}
			</td>
			<td :class="getSeparatorClass(index)">
				<!-- Die Zellen der Tabelle sind Block-Elemente, daher steht der Hinweis in einem eigenen Flex-Container hinter der Anzahl -->
				<div class="flex justify-end items-center gap-1">
					<button type="button" class="inline-flex items-center gap-1" title="Schüler des Kurses anzeigen" @click="openModal(row)">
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
	<lehrer-unterrichtsdaten-kursunterricht-modal v-if="showModalAnlegen" v-model:show="showModalAnlegen" />
	<lehrer-unterrichtsdaten-lehrer-modal v-if="rowLehrer !== null" :show="rowLehrer !== null" @update:show="closeModalLehrer" :row="rowLehrer" />
	<lehrer-unterrichtsdaten-schueler-modal v-if="selectedRow !== null" :show="selectedRow !== null" @update:show="closeModal"
		:titel="`Kurs ${selectedRow.kurs.kuerzel}`"
		:gruppen="[
			{ titel: 'Mit Leistungsdaten zum Kurs', schueler: selectedRow.schuelerMitLeistungsdaten, istHinweis: false },
			{ titel: 'Davon mit einem anderen Fachlehrer als der Kursleitung', schueler: selectedRow.schuelerAbweichenderFachlehrer, istHinweis: true },
			{ titel: 'Ohne Leistungsdaten zum Kurs', schueler: selectedRow.schuelerOhneLeistungsdaten, istHinweis: true },
		]" />
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from "vue";

	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import type { LehrerUnterrichtKursRow } from "~/states/lehrer/LehrerUnterrichtsdatenState";

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

	/** Gibt an, ob das Modal zum Anlegen von Kursunterricht angezeigt wird */
	const showModalAnlegen = ref<boolean>(false);

	/** Die Zeile, deren Schüler im Modal angezeigt werden, oder null */
	const selectedRow = shallowRef<LehrerUnterrichtKursRow | null>(null);

	/** Die Zeile, in der die Lehrkraft ausgetragen oder ersetzt wird, oder null */
	const rowLehrer = shallowRef<LehrerUnterrichtKursRow | null>(null);

	/** Die Aktion zum Anlegen von Unterricht in der Summenzeile */
	const footerActions: TableAction[] = [{ label: "Kursunterricht anlegen", action: () => showModalAnlegen.value = true, iconClasses: "i-ri-add-line" }];

	const rows = computed<LehrerUnterrichtKursRow[]>(() => unterrichtsdaten.kursunterricht);

	/** Der Index der ersten Zeile als Zusatzkraft, diese wird optisch von den übrigen Zeilen abgetrennt */
	const indexErsteZusatzkraft = computed<number>(() => rows.value.findIndex(z => z.istZusatzkraft));

	const summe = computed<number>(() => unterrichtsdaten.getBilanz(null).kursunterricht);

	const gridManager = new GridManager<string, LehrerUnterrichtKursRow, LehrerUnterrichtKursRow[]>({
		daten: rows,
		getRowKey: row => [row.istZusatzkraft ? 1 : 0, row.kurs.id].join("|"),
		columns: [
			{ kuerzel: "Kurs", name: "Kursbezeichnung", width: "minmax(8rem, 1fr)" },
			{ kuerzel: "Jg.", name: "Jahrgang (JU: jahrgangsübergreifend)", width: "4rem" },
			{ kuerzel: "Kursstd.", name: "Wochenstunden des Kurses", width: "6rem" },
			{ kuerzel: "Leitung", name: "Kürzel der Kursleitung", width: "5.5rem" },
			{ kuerzel: "Std.", name: "Wochenstunden der Lehrkraft", width: "4.5rem" },
			{ kuerzel: "Schüler", name: "Anzahl der Schüler mit Leistungsdaten zum Kurs", width: "5.5rem" },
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

	function openModal(row: LehrerUnterrichtKursRow): void {
		selectedRow.value = row;
	}

	function closeModalLehrer(show: boolean): void {
		if (!show) {
			rowLehrer.value = null;
		}
	}

	function getRowActions(row: LehrerUnterrichtKursRow): TableAction[] {
		return [{ label: unterrichtsdaten.canDeleteUnterricht(row) ? "Lehrkraft austragen, ersetzen oder Unterricht entfernen" : "Lehrkraft austragen oder ersetzen", action: () => rowLehrer.value = row, iconClasses: "i-ri-user-shared-line" }];
	}

</script>
