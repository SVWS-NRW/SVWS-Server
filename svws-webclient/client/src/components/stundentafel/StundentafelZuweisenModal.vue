<template>
	<slot :open-modal />
	<svws-ui-modal :show size="big" @update:show="closeModal">
		<template #modalTitle>Stundentafel zuweisen</template>
		<template #modalDescription>
			<template v-if="result === null">
				Die sichtbaren Fächer der ausgewählten Stundentafel werden in die Leistungsdaten {{ target }} übernommen.
				Bereits vorhandene Fächer werden übersprungen.
			</template>
			<div v-else class="flex flex-col gap-1">
				<div>Es wurden {{ result.leistungsdaten.size() }} Leistungsdaten angelegt.</div>
				<div v-if="result.idsSchuelerFachVorhanden.size() === 1">
					Bei einem Schüler war mindestens ein Fach bereits vorhanden und wurde übersprungen.
				</div>
				<div v-else-if="result.idsSchuelerFachVorhanden.size() > 1">
					Bei {{ result.idsSchuelerFachVorhanden.size() }} Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.
				</div>
			</div>
		</template>
		<template #modalContent v-if="result === null">
			<div class="grid grid-cols-[minmax(10rem,1fr)_3fr] gap-4 text-left">
				<div class="flex flex-col gap-1" role="listbox" aria-label="Stundentafeln">
					<button v-for="stundentafel in stundentafeln" :key="stundentafel.id" type="button" role="option"
						class="px-2 py-1 rounded-md text-left hover:bg-ui-hover"
						:class="{ 'bg-ui-selected font-bold': stundentafel.id === selected?.id }"
						:aria-selected="stundentafel.id === selected?.id"
						@click="selected = stundentafel">
						{{ StundentafelUtils.getText(stundentafel) }}
					</button>
				</div>
				<ui-table-grid v-if="selected !== null" name="Fächer der Stundentafel" :manager="() => gridManager">
					<template #header>
						<th class="text-left">Fach</th>
						<th class="text-left">Kursart</th>
						<th class="text-left">Wochenstunden</th>
						<th class="text-left">Lehrkraft</th>
					</template>
					<template #default="{ row }">
						<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ liste.getFachText(row) }}</td>
						<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.kursartAllg ?? "—" }}</td>
						<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.wochenstunden }}</td>
						<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ liste.getLehrerKuerzel(row) }}</td>
					</template>
					<template #footer v-if="faecher.length === 0">
						<td class="col-span-full my-1 pl-1 text-left text-ui-secondary">Die Stundentafel enthält keine sichtbaren Fächer.</td>
					</template>
				</ui-table-grid>
			</div>
		</template>
		<template #modalActions>
			<template v-if="result === null">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="assignSelected" :disabled="(selected === null) || running">
					<svws-ui-spinner v-if="running" spinning /> Übernehmen
				</svws-ui-button>
			</template>
			<svws-ui-button v-else @click="closeModal">Schließen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
	import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
	import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import type { StundentafelnListeState } from "~/states/StundentafelnListeState";

	const props = defineProps<{
		/** Die Stundentafeln, die zur Auswahl stehen */
		stundentafeln: Stundentafel[];
		/** Der Teil-State der Stundentafeln für die Texte der Fächer und Lehrkräfte */
		liste: Pick<StundentafelnListeState, "getFachText" | "getLehrerKuerzel">;
		/** Die Beschreibung des Ziels im Genitiv, z.B. „der Schüler der Klasse 5a“ */
		target: string;
		/** Die Methode, welche die Fächer der Stundentafel mit der übergebenen ID übernimmt */
		assign: (idStundentafel: number) => Promise<StundentafelTransferResponse>;
	}>();

	const show = ref<boolean>(false);

	const selected = ref<Stundentafel | null>(null);

	const result = ref<StundentafelTransferResponse | null>(null);

	const running = ref<boolean>(false);

	const faecher = computed<StundentafelFach[]>(() => (selected.value === null) ? [] : [...StundentafelUtils.getVisibleFaecher(selected.value)]);

	const gridManager = computed(() => new GridManager<string, StundentafelFach, StundentafelFach[]>({
		daten: faecher,
		getRowKey: row => `stundentafelfach-${row.id}`,
		columns: [
			{ kuerzel: "fach", name: "Fach", width: "minmax(10rem,1fr)", hideable: false },
			{ kuerzel: "kursart", name: "Kursart", width: "6rem", hideable: false },
			{ kuerzel: "wochenstunden", name: "Wochenstunden", width: "8rem", hideable: false },
			{ kuerzel: "lehrkraft", name: "Lehrkraft", width: "6rem", hideable: false },
		],
	}));

	// Zu Beginn ist immer der erste Eintrag ausgewählt
	function openModal(): void {
		selected.value = props.stundentafeln.at(0) ?? null;
		result.value = null;
		show.value = true;
	}

	function closeModal(): void {
		show.value = false;
	}

	async function assignSelected(): Promise<void> {
		if (selected.value === null) {
			return;
		}
		running.value = true;
		try {
			result.value = await props.assign(selected.value.id);
		} finally {
			running.value = false;
		}
	}

</script>
