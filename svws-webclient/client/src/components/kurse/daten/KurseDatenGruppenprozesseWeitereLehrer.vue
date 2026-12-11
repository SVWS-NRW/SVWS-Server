<template>
	<ui-table-grid class="max-w-full" name="Zusätzliche Lehrkräfte" :manager="() => gridManager" hide-selection>
		<template #header>
			<th class="text-left">Kürzel</th>
			<th class="text-left">Rufname</th>
			<th class="text-left">Nachname</th>
			<th class="text-left">Wochenstunden</th>
			<th class="text-left">Vorhanden</th>
			<th class="text-left">Änderung</th>
			<th />
		</template>
		<template #default="{ row }">
			<td class="flex flex-col justify-center text-left">{{ getLehrer(row)?.kuerzel ?? "-" }}</td>
			<td class="flex flex-col justify-center text-left">{{ getLehrer(row)?.vorname ?? "-" }}</td>
			<td class="flex flex-col justify-center text-left">{{ getLehrer(row)?.nachname ?? "-" }}</td>
			<td class="flex flex-col justify-center text-left">{{ formatWochenstunden(liste.getValue(row.idKatalog, 'wochenstundenLehrer')) }}</td>
			<td class="flex flex-col justify-center text-left">
				<gruppenprozesse-liste-vorhanden :liste :row />
			</td>
			<td class="flex flex-col justify-center text-left font-bold text-ui-brand">{{ getChangesText(liste, row) }}</td>
			<td class="pr-3 py-1">
				<ui-table-actions :actions="getRowActions(row)" always-visible />
			</td>
		</template>
		<template #footer>
			<td class="col-span-full my-1 pr-3 flex flex-row items-center">
				<span v-if="liste.rows.length === 0" class="pl-1 text-left text-ui-secondary">Keine zusätzlichen Lehrkräfte zugeordnet.</span>
				<ui-table-actions class="ml-auto" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<svws-ui-modal :show="istModalOffen" @update:show="closeModal">
		<template #modalTitle>{{ istBearbeitung ? "Zusätzliche Lehrkraft bearbeiten" : "Zusätzliche Lehrkraft hinzufügen" }}</template>
		<template #modalContent>
			<svws-ui-input-wrapper class="gap-y-2">
				<ui-select label="Lehrkraft" v-model="idLehrerModal" :manager="lehrerSelectManager" :readonly="istBearbeitung" required :removable="false" searchable statistics />
				<svws-ui-input-number placeholder="Wochenstunden" v-model="wochenstundenModal"
					:min="0" :decimal-places="2" statistics required />
			</svws-ui-input-wrapper>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="save" :disabled="!istSpeicherbar">{{ istBearbeitung ? "Übernehmen" : "Hinzufügen" }}</svws-ui-button>
			</div>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from "vue";

	import type { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { getActions, getChangesText } from "~/components/gruppenprozesse/GruppenprozesseListeAktionen";
	import type { GruppenprozessListe, GruppenprozessListeRow } from "~/states/GruppenprozessListe";
	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	const props = defineProps<{
		/** Die ausstehenden Änderungen der zusätzlichen Lehrkräfte */
		liste: GruppenprozessListe<KursLehrer, "wochenstundenLehrer">;
		/** Die IDs der Lehrkräfte, die ergänzt werden können */
		katalog: number[];
	}>();

	const kurseAuswahlState = useKurseAuswahlState();

	// --- Grid ---

	const gridManager = computed(() => new GridManager<number, GruppenprozessListeRow<KursLehrer>, GruppenprozessListeRow<KursLehrer>[]>({
		daten: computed(() => props.liste.rows),
		getRowKey: row => row.idKatalog,
		columns: [
			{ kuerzel: "kuerzel", name: "Kürzel", width: "6rem", hideable: false },
			{ kuerzel: "vorname", name: "Rufname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "nachname", name: "Nachname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "wochenstunden", name: "Wochenstunden", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "vorhanden", name: "Vorhanden", width: "7rem", hideable: false },
			{ kuerzel: "aenderung", name: "Änderung", width: "11rem", hideable: false },
			{ kuerzel: "buttons", name: "Aktionen", width: "6rem", hideable: false },
		],
	}));

	function getLehrer(row: GruppenprozessListeRow<KursLehrer>): LehrerListeEintrag | null {
		return kurseAuswahlState.lehrer.get(row.idKatalog);
	}

	const MAX_NACHKOMMASTELLEN_WOCHENSTUNDEN = 2;

	// Haben die Einträge der Kurse verschiedene Wochenstunden, so gibt es keinen gemeinsamen Wert
	function formatWochenstunden(wochenstunden: number | null): string {
		if (wochenstunden === null) {
			return "unterschiedlich";
		}
		return wochenstunden.toLocaleString("de-DE", { maximumFractionDigits: MAX_NACHKOMMASTELLEN_WOCHENSTUNDEN, useGrouping: false });
	}

	// Die Wochenstunden können nur bearbeitet werden, solange die Lehrkraft nicht entfernt werden soll
	function getRowActions(row: GruppenprozessListeRow<KursLehrer>): TableAction[] {
		if (props.liste.getPendingType(row.idKatalog) === "remove") {
			return getActions(props.liste, row);
		}
		return [
			{ label: "Bei allen bearbeiten", iconClasses: "i-ri-edit-2-line", action: () => openModalBearbeiten(row) },
			...getActions(props.liste, row),
		];
	}

	const footerActions = computed<TableAction[]>(() => [
		{ label: "Zusätzliche Lehrkraft bei allen hinzufügen", iconClasses: "i-ri-add-line", action: openModalHinzufuegen, disabled: props.liste.count === 0 },
	]);

	// --- Modal Hinzufügen und Bearbeiten ---

	const WOCHENSTUNDEN_DEFAULT = 0;

	const istModalOffen = ref<boolean>(false);

	const istBearbeitung = ref<boolean>(false);

	const idLehrerModal = shallowRef<number | null>(null);

	const wochenstundenModal = shallowRef<number | null>(WOCHENSTUNDEN_DEFAULT);

	// Zur Auswahl stehen die Lehrkräfte des Katalogs, die noch keine Zeile in der Tabelle haben. Beim Bearbeiten bleibt die bearbeitete Lehrkraft enthalten.
	const lehrerSelectManager = new SelectManager<number>({
		options: computed(() => {
			const idsVorhanden = new Set(props.liste.rows.map(row => row.idKatalog));
			return props.katalog.filter(id => !idsVorhanden.has(id) || (istBearbeitung.value && (id === idLehrerModal.value)))
				.sort((a, b) => props.liste.compare(a, b));
		}),
		optionDisplayText: id => props.liste.getText(id),
		selectionDisplayText: id => props.liste.getText(id),
	});

	// Speichern ist nur mit gewählter Lehrkraft und gültigen Wochenstunden möglich
	const istSpeicherbar = computed<boolean>(() => (idLehrerModal.value !== null) && (wochenstundenModal.value !== null) && (wochenstundenModal.value >= 0));

	function openModalHinzufuegen(): void {
		istBearbeitung.value = false;
		idLehrerModal.value = null;
		wochenstundenModal.value = WOCHENSTUNDEN_DEFAULT;
		istModalOffen.value = true;
	}

	// Haben die Kurse verschiedene Wochenstunden, so ist das Eingabefeld zunächst leer
	function openModalBearbeiten(row: GruppenprozessListeRow<KursLehrer>): void {
		istBearbeitung.value = true;
		idLehrerModal.value = row.idKatalog;
		wochenstundenModal.value = props.liste.getValue(row.idKatalog, "wochenstundenLehrer");
		istModalOffen.value = true;
	}

	function closeModal(): void {
		istModalOffen.value = false;
	}

	// Die Änderung wird nur vorgemerkt und erst mit den übrigen Änderungen der Gruppenprozesse gespeichert
	function save(): void {
		const idLehrer = idLehrerModal.value;
		const wochenstunden = wochenstundenModal.value;
		if ((idLehrer === null) || (wochenstunden === null)) {
			return;
		}
		if (!istBearbeitung.value) {
			props.liste.add(idLehrer);
		}
		if (wochenstunden !== props.liste.getValue(idLehrer, "wochenstundenLehrer")) {
			props.liste.setValue(idLehrer, "wochenstundenLehrer", wochenstunden);
		}
		closeModal();
	}

</script>
