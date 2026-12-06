<template>
	<div class="flex flex-col w-full h-full overflow-hidden">
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Gliederungen der Schule">
				<ui-table-grid class="max-w-full" :class="{ '[&_tbody>tr]:cursor-pointer': !readonly }"
					:manager="() => gridManager"
					name="Gliederungen">
					<template #header>
						<template v-for="col of gridManager.cols.values()" :key="col.name">
							<th v-if="col.kuerzel === 'Auswahl'" class="flex items-start justify-center">
								<svws-ui-checkbox :model-value="bulkAllChecked"
									:indeterminate="bulkIntermediate"
									:disabled="gridManager.daten.length === 0"
									aria-label="Alle Gliederungen auswählen"
									@update:model-value="toggleBulkAll" />
							</th>
							<th v-else-if="col.kuerzel === 'RowActions'" />
							<th v-else class="flex items-start" :class="{ 'justify-center': col.kuerzel !== 'Bezeichnung' }">
								{{ col.kuerzel }}
							</th>
						</template>
					</template>
					<template #default="{ row }">
						<td v-if="!readonly" class="flex items-start justify-center" @click.stop>
							<svws-ui-checkbox :model-value="selected.has(row.id)"
								@update:model-value="toggleSelection(row, $event)" />
						</td>
						<td class="flex items-start justify-center" @click="editGliederung(row)">
							<span class="inline-flex items-center justify-center gap-1">
								<svws-ui-tooltip v-if="selected.has(row.id) && row.referenziertInAnderenTabellen">
									<span class="icon icon-ui-danger i-ri-alert-line" />
									<template #content>
										Diese Gliederung wird an anderer Stelle verwendet und kann daher nicht gelöscht werden.
									</template>
								</svws-ui-tooltip>
								{{ getKatalogEintrag(row)?.kuerzel ?? '—' }}
							</span>
						</td>
						<td class="flex items-start" @click="editGliederung(row)">{{ getKatalogEintrag(row)?.text ?? 'unbekannte Gliederung' }}</td>
						<td v-if="mitDoppelqualifikation" class="flex items-start justify-center" @click="editGliederung(row)">
							<span v-if="row.istDoppelqualifikation" class="icon i-ri-check-line" />
						</td>
						<td class="flex items-start justify-center" @click="editGliederung(row)">{{ row.sortierung }}</td>
						<td class="flex items-start justify-center" @click="editGliederung(row)">
							<span v-if="row.istSichtbar" class="icon i-ri-check-line" />
						</td>
						<td v-if="!readonly" class="flex items-start justify-center" @click.stop>
							<ui-table-actions :actions="getRowActions(row)" />
						</td>
					</template>
					<template v-if="!readonly" #footer>
						<template v-for="col of gridManager.cols.values()" :key="col.name">
							<td v-if="col.kuerzel === 'RowActions'" class="flex items-start justify-center">
								<ui-table-actions :actions="footerActions" always-visible />
							</td>
							<td v-else />
						</template>
					</template>
				</ui-table-grid>
				<schule-gliederung-modal v-if="model !== null"
					:show="model !== null"
					:data="model"
					:is-patch
					:mit-doppelqualifikation
					:get-auswahl
					@save="save"
					@close-modal="closeModal" />
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from "vue";

	import { SchuleSchulgliederung } from "@core/asd/data/schule/SchuleSchulgliederung";
	import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { SchuleSchulgliederungModelProxy } from "~/components/schule/stammdaten/gliederungen/modelproxy/SchuleSchulgliederungModelProxy";

	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();

	const readonly = computed<boolean>(() => !benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN));
	// Eine Doppelqualifikation gibt es nur bei den Schulformen BK und SB
	const mitDoppelqualifikation = computed<boolean>(() => (schuleState.schulform === Schulform.BK) || (schuleState.schulform === Schulform.SB));

	const model = shallowRef<SchuleSchulgliederungModelProxy | null>(null);
	const isPatch = ref<boolean>(false);
	const selected = ref<Set<number>>(new Set());

	const gridManager = computed(() => new GridManager<number, SchuleSchulgliederung, SchuleSchulgliederung[]>({
		// Sortiert nach der Sortierung und bei gleicher Sortierung nach dem Kürzel
		daten: computed(() => [...schuleState.stammdaten.schulgliederungen].sort((a, b) => (a.sortierung !== b.sortierung)
			? (a.sortierung - b.sortierung)
			: (getKatalogEintrag(a)?.kuerzel ?? "").localeCompare(getKatalogEintrag(b)?.kuerzel ?? "", "de-DE"))),
		getRowKey: row => row.id,
		columns: [
			...(readonly.value ? [] : [{ kuerzel: "Auswahl", name: "Auswahl", width: "2rem", hideable: false }]),
			{ kuerzel: "Kürzel", name: "Kürzel der Gliederung", width: "minmax(4rem, 0.5fr)" },
			{ kuerzel: "Bezeichnung", name: "Bezeichnung der Gliederung", width: "minmax(12rem, 3fr)" },
			...(mitDoppelqualifikation.value ? [{ kuerzel: "Doppelqual.", name: "Doppelqualifikation", width: "minmax(6rem, 0.75fr)" }] : []),
			{ kuerzel: "Sortierung", name: "Sortierung", width: "minmax(5rem, 0.5fr)" },
			{ kuerzel: "Sichtbar", name: "Sichtbar", width: "minmax(4rem, 0.5fr)" },
			...(readonly.value ? [] : [{ kuerzel: "RowActions", name: "Zeilenaktionen", width: "4rem", hideable: false }]),
		],
	}));

	function getKatalogEintrag(schulgliederung: SchuleSchulgliederung): SchulgliederungKatalogEintrag | null {
		return Schulgliederung.data().getEintragByID(schulgliederung.idSchulgliederung);
	}

	// Zur Auswahl stehen die im Schuljahr für die Schulform gültigen Gliederungen, die an der Schule noch nicht vorhanden sind
	function getAuswahl(): SchulgliederungKatalogEintrag[] {
		const schuljahr = schuleState.schuljahr;
		const vorhanden = new Set<string>();
		for (const schulgliederung of schuleState.stammdaten.schulgliederungen) {
			const eintrag = getKatalogEintrag(schulgliederung);
			if (eintrag !== null) {
				vorhanden.add(eintrag.kuerzel);
			}
		}
		const result: SchulgliederungKatalogEintrag[] = [];
		for (const sgl of Schulgliederung.getBySchuljahrAndSchulform(schuljahr, schuleState.schulform)) {
			const eintrag = sgl.daten(schuljahr);
			if ((eintrag !== null) && !vorhanden.has(eintrag.kuerzel)) {
				result.push(eintrag);
			}
		}
		return result;
	}

	// Verwendete Gliederungen können nicht gelöscht werden und mindestens eine Gliederung muss an der Schule erhalten bleiben
	function istLoeschbar(rows: SchuleSchulgliederung[]): boolean {
		return (rows.length > 0) && (rows.length < gridManager.value.daten.length) && !rows.some(row => row.referenziertInAnderenTabellen);
	}

	function getRowActions(row: SchuleSchulgliederung): TableAction[] {
		return [
			{ label: "Gliederung bearbeiten", iconClasses: "i-ri-edit-2-line", action: () => editGliederung(row) },
			{ label: "Gliederung löschen", trash: true, action: () => deleteGliederungen([row.id]), disabled: !istLoeschbar([row]) },
		];
	}

	const selectedGliederungen = computed<SchuleSchulgliederung[]>(() => gridManager.value.daten.filter(row => selected.value.has(row.id)));

	const bulkAllChecked = computed<boolean>(() => (selectedGliederungen.value.length > 0) && (selectedGliederungen.value.length === gridManager.value.daten.length));

	const bulkIntermediate = computed<boolean>(() => (selectedGliederungen.value.length > 0) && (selectedGliederungen.value.length < gridManager.value.daten.length));

	const footerActions = computed<TableAction[]>(() => [
		{ label: "Gliederung hinzufügen", iconClasses: "i-ri-add-line", action: addGliederung, disabled: getAuswahl().length === 0 },
		{
			label: "Ausgewählte Gliederungen löschen",
			trash: true,
			action: () => deleteGliederungen(selectedGliederungen.value.map(row => row.id)),
			disabled: !istLoeschbar(selectedGliederungen.value),
		},
	]);

	function toggleBulkAll(value: boolean): void {
		selected.value = new Set(value ? gridManager.value.daten.map(row => row.id) : []);
	}

	function toggleSelection(row: SchuleSchulgliederung, value: boolean): void {
		const neu = new Set(selected.value);
		if (value) {
			neu.add(row.id);
		} else {
			neu.delete(row.id);
		}
		selected.value = neu;
	}

	function addGliederung(): void {
		const neu = new SchuleSchulgliederung();
		model.value = new SchuleSchulgliederungModelProxy(() => neu);
		isPatch.value = false;
	}

	function editGliederung(row: SchuleSchulgliederung): void {
		if (readonly.value) {
			return;
		}
		model.value = new SchuleSchulgliederungModelProxy(() => row, (data) => schuleState.patchSchulgliederung(data, row.id));
		isPatch.value = true;
	}

	async function save(): Promise<void> {
		if (model.value === null) {
			return;
		}
		if (isPatch.value) {
			await model.value.patch();
		} else {
			const { idSchulgliederung, istDoppelqualifikation, sortierung, istSichtbar } = model.value.proxy;
			await schuleState.addSchulgliederung({ idSchulgliederung, istDoppelqualifikation, sortierung, istSichtbar });
		}
		closeModal();
	}

	function closeModal(): void {
		model.value = null;
	}

	async function deleteGliederungen(ids: number[]): Promise<void> {
		if (ids.length === 0) {
			return;
		}
		await schuleState.deleteSchulgliederungen(ArrayList.of(...ids));
		const vorhanden = new Set([...schuleState.stammdaten.schulgliederungen].map(g => g.id));
		selected.value = new Set([...selected.value].filter(id => vorhanden.has(id)));
	}

</script>
