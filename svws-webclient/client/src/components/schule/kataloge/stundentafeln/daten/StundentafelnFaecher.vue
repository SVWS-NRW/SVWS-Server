<template>
	<ui-table-grid class="max-w-full" name="Fächer der Stundentafel" :manager="() => gridManager">
		<template #header>
			<th v-if="state.hasUpdateKompetenz" class="flex flex-col justify-center items-center">
				<svws-ui-checkbox :model-value="allSelected"
					:indeterminate="someSelected"
					:disabled="faecher.length === 0"
					aria-label="Alle Fächer auswählen"
					@update:model-value="toggleSelectionAll" />
			</th>
			<th class="text-left">Fach</th>
			<th class="text-left">Bezeichnung</th>
			<th class="text-left">Kursart</th>
			<th class="text-left">Wochenstunden</th>
			<th class="text-left">Lehrkraft</th>
			<th class="text-left">Epochal</th>
			<th v-if="state.hasGewichtungAndFachklasse" class="text-left">Gewichtung</th>
			<th class="text-left">Sichtbar</th>
			<th class="text-left">Sortierung</th>
			<th />
		</template>
		<template #default="{ row }">
			<td v-if="state.hasUpdateKompetenz" class="h-[1.7rem] py-0 flex flex-col justify-center items-center">
				<svws-ui-checkbox :model-value="selection.has(row.id)"
					:aria-label="`Fach ${getFach(row)?.kuerzel ?? ''} auswählen`"
					@update:model-value="toggleSelection(row, $event)" />
			</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ getFach(row)?.kuerzel ?? "—" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ getFach(row)?.bezeichnung ?? "—" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.kursartAllg ?? "—" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.wochenstunden }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ getLehrer(row)?.kuerzel ?? "—" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.istEpochal ? "ja" : "nein" }}</td>
			<td v-if="state.hasGewichtungAndFachklasse" class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.gewichtungAllgemeinbildend }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.istSichtbar ? "ja" : "nein" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.sortierung }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center pr-3">
				<ui-table-actions v-if="state.hasUpdateKompetenz" :actions="getRowActions(row)" />
			</td>
		</template>
		<template #footer v-if="state.hasUpdateKompetenz || (faecher.length === 0)">
			<td class="col-span-full my-1 pr-3 flex flex-row items-center">
				<span v-if="faecher.length === 0" class="pl-1 text-left text-ui-secondary">Der Stundentafel sind noch keine Fächer zugeordnet.</span>
				<ui-table-actions v-if="state.hasUpdateKompetenz" class="ml-auto" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<svws-ui-modal :show="model !== null" @update:show="closeModal">
		<template #modalTitle>{{ isNew ? "Fach hinzufügen" : "Fach bearbeiten" }}</template>
		<template #modalContent v-if="model !== null">
			<svws-ui-input-wrapper class="gap-y-2">
				<ui-select label="Fach"
					v-model="fach"
					:manager="fachSelectManager"
					:validation="() => getFehler('idFach')"
					:readonly="!isNew"
					searchable required :removable="false" />
				<ui-select label="Kursart"
					v-model="kursart"
					:manager="kursartSelectManager"
					searchable />
				<svws-ui-input-number placeholder="Wochenstunden"
					v-model="model.proxy.wochenstunden"
					:validation="() => getFehler('wochenstunden')"
					:min="0" :max="999" required />
				<ui-select label="Lehrkraft"
					v-model="lehrer"
					:manager="lehrerSelectManager"
					searchable />
				<svws-ui-input-number v-if="state.hasGewichtungAndFachklasse" placeholder="Gewichtung allgemeinbildend"
					v-model="model.proxy.gewichtungAllgemeinbildend"
					:validation="() => getFehler('gewichtungAllgemeinbildend')"
					:min="0" :max="9" required />
				<svws-ui-input-number placeholder="Sortierung"
					v-model="model.proxy.sortierung"
					:validation="() => getFehler('sortierung')"
					:min="0" required />
				<svws-ui-checkbox v-model="model.proxy.istEpochal">Epochal</svws-ui-checkbox>
				<svws-ui-checkbox v-model="model.proxy.istSichtbar">Sichtbar</svws-ui-checkbox>
			</svws-ui-input-wrapper>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="save" :disabled="model.hatBlockierendeFehler()">Speichern</svws-ui-button>
			</div>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef, watch } from "vue";

	import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useFaecherState } from "@ui/states/kataloge/FaecherState";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { StundentafelFachModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelFachModelProxy";
	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	const state = useStundentafelnAuswahlState();

	const faecher = computed<StundentafelFach[]>(() => state.stammdaten.faecher);

	const gridManager = computed(() => new GridManager<string, StundentafelFach, StundentafelFach[]>({
		daten: faecher,
		getRowKey: row => `stundentafelfach-${row.id}`,
		columns: [
			...(state.hasUpdateKompetenz ? [{ kuerzel: "auswahl", name: "Auswahl", width: "2rem", hideable: false }] : []),
			{ kuerzel: "fach", name: "Fach", width: "6rem", hideable: false },
			{ kuerzel: "bezeichnung", name: "Bezeichnung", width: "minmax(10rem,1fr)", hideable: false },
			{ kuerzel: "kursart", name: "Kursart", width: "6rem", hideable: false },
			{ kuerzel: "wochenstunden", name: "Wochenstunden", width: "8rem", hideable: false },
			{ kuerzel: "lehrkraft", name: "Lehrkraft", width: "6rem", hideable: false },
			{ kuerzel: "epochal", name: "Epochal", width: "5rem", hideable: false },
			...(state.hasGewichtungAndFachklasse ? [{ kuerzel: "gewichtung", name: "Gewichtung", width: "6rem", hideable: false }] : []),
			{ kuerzel: "sichtbar", name: "Sichtbar", width: "5rem", hideable: false },
			{ kuerzel: "sortierung", name: "Sortierung", width: "6rem", hideable: false },
			{ kuerzel: "buttons", name: "Buttons", width: "4rem", hideable: false },
		],
	}));

	function getFach(row: StundentafelFach): FachDaten | undefined {
		return useFaecherState().faecher.byId.get(row.idFach);
	}

	function getLehrer(row: StundentafelFach): LehrerListeEintrag | null {
		return state.stammdaten.getLehrer(row.idLehrer);
	}

	// --- Mehrfachauswahl ---

	const selection = ref<Set<number>>(new Set());

	// Beim Wechsel der Stundentafel wird die Auswahl zurückgesetzt und das Modal geschlossen, da es sich auf die vorherige bezieht
	watch(() => state.stammdaten.id, () => {
		selection.value = new Set();
		closeModal();
	});

	const allSelected = computed<boolean>(() => (faecher.value.length > 0) && faecher.value.every(f => selection.value.has(f.id)));

	const someSelected = computed<boolean>(() => (selection.value.size > 0) && !allSelected.value);

	function toggleSelectionAll(value: boolean): void {
		selection.value = new Set(value ? faecher.value.map(f => f.id) : []);
	}

	function toggleSelection(row: StundentafelFach, value: boolean): void {
		const newSelection = new Set(selection.value);
		if (value) {
			newSelection.add(row.id);
		} else {
			newSelection.delete(row.id);
		}
		selection.value = newSelection;
	}

	// --- Aktionen ---

	function getRowActions(row: StundentafelFach): TableAction[] {
		return [
			{ label: "Bearbeiten", iconClasses: "i-ri-edit-2-line", action: () => openEdit(row) },
			{ label: "Fach entfernen", trash: true, action: () => void removeFaecher([row.id]) },
		];
	}

	const footerActions = computed<TableAction[]>(() => [
		{ label: "Fach hinzufügen", iconClasses: "i-ri-add-line", action: openAdd },
		{ label: "Ausgewählte Fächer entfernen", trash: true, action: () => void removeFaecher([...selection.value]), disabled: selection.value.size === 0 },
	]);

	async function removeFaecher(ids: number[]): Promise<void> {
		try {
			await state.stammdaten.removeFaecher(ids);
		} finally {
			// Auch bei einem Fehler können einzelne Fächer entfernt worden sein
			selection.value = new Set(faecher.value.map(f => f.id).filter(id => selection.value.has(id)));
		}
	}

	// --- Modal zum Hinzufügen und Bearbeiten ---

	const model = shallowRef<StundentafelFachModelProxy | null>(null);

	const isNew = ref<boolean>(false);

	function openAdd(): void {
		const data = new StundentafelFach();
		data.kursartAllg = state.stammdaten.defaultKursart;
		model.value = new StundentafelFachModelProxy(() => data);
		isNew.value = true;
	}

	function openEdit(row: StundentafelFach): void {
		model.value = new StundentafelFachModelProxy(() => row, async (data) => {
			await state.stammdaten.patchFach(row.id, data);
			return true;
		});
		isNew.value = false;
	}

	function closeModal(): void {
		model.value = null;
	}

	function getFehler(prop: keyof StundentafelFach): List<ValidatorFehler> {
		return model.value?.getFehler(prop) ?? new ArrayList<ValidatorFehler>();
	}

	async function save(): Promise<void> {
		const current = model.value;
		if ((current === null) || current.hatBlockierendeFehler()) {
			return;
		}
		closeModal();
		if (isNew.value) {
			const { idFach, kursartAllg, wochenstunden, idLehrer, istEpochal, gewichtungAllgemeinbildend, istSichtbar, sortierung } = current.proxy;
			await state.stammdaten.addFach({ idFach, kursartAllg, wochenstunden, idLehrer, istEpochal, gewichtungAllgemeinbildend, istSichtbar, sortierung });
		} else {
			await current.patch();
		}
	}

	// --- Auswahllisten im Modal ---

	const fach = computed<FachDaten | null>({
		get: () => useFaecherState().faecher.byId.get(model.value?.proxy.idFach ?? -1) ?? null,
		set: (value) => {
			if (model.value !== null) {
				model.value.proxy.idFach = value?.id ?? -1;
				// Beim Hinzufügen wird die Sortierung mit der des Fachs vorbelegt
				if (isNew.value && (value !== null)) {
					model.value.proxy.sortierung = value.sortierung;
				}
			}
		},
	});

	// Beim Hinzufügen werden nur Fächer angeboten, die der Stundentafel noch nicht zugeordnet sind
	const fachSelectManager = new SelectManager<FachDaten>({
		options: computed(() => state.stammdaten.selectableFaecher.filter(f => (model.value?.proxy.idFach === f.id) || !faecher.value.some(sf => sf.idFach === f.id))),
		optionDisplayText: f => `${f.kuerzel} - ${f.bezeichnung}`,
		selectionDisplayText: f => `${f.kuerzel} - ${f.bezeichnung}`,
	});

	const kursart = computed<string | null>({
		get: () => model.value?.proxy.kursartAllg ?? null,
		set: (value) => {
			if (model.value !== null) {
				model.value.proxy.kursartAllg = value;
			}
		},
	});

	// Eine bereits gespeicherte, nicht mehr zulässige Kursart wird weiterhin angezeigt, damit sie beim Bearbeiten erhalten bleibt
	const kursartSelectManager = new SelectManager<string>({
		options: computed(() => {
			const kuerzel = [...state.stammdaten.kursarten.keys()];
			const aktuell = model.value?.proxy.kursartAllg ?? null;
			return ((aktuell === null) || kuerzel.includes(aktuell)) ? kuerzel : [...kuerzel, aktuell];
		}),
		optionDisplayText: k => getKursartText(k),
		selectionDisplayText: k => getKursartText(k),
	});

	function getKursartText(kuerzel: string): string {
		const bezeichnung = state.stammdaten.kursarten.get(kuerzel);
		return (bezeichnung === undefined) ? kuerzel : `${kuerzel} - ${bezeichnung}`;
	}

	const lehrer = computed<LehrerListeEintrag | null>({
		get: () => state.stammdaten.getLehrer(model.value?.proxy.idLehrer ?? null),
		set: (value) => {
			if (model.value !== null) {
				model.value.proxy.idLehrer = value?.id ?? null;
			}
		},
	});

	const lehrerSelectManager = new SelectManager<LehrerListeEintrag>({
		// Eine zugeordnete, nicht mehr sichtbare Lehrkraft bleibt wählbar, damit die Auswahl sie anzeigen kann
		options: computed(() => {
			const current = state.stammdaten.getLehrer(model.value?.proxy.idLehrer ?? null);
			return ((current === null) || current.istSichtbar) ? state.stammdaten.lehrer : [...state.stammdaten.lehrer, current];
		}),
		optionDisplayText: l => `${l.kuerzel} - ${l.nachname}, ${l.vorname}`,
		selectionDisplayText: l => l.kuerzel,
	});

</script>
