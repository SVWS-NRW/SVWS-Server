<template>
	<slot :open-modal />
	<svws-ui-modal :show size="medium" @update:show="closeModal">
		<template #modalTitle>Fächer aus der Stundentafel übernehmen</template>
		<template #modalDescription>
			<template v-if="result === null">
				Die sichtbaren Fächer der Stundentafel {{ state.stundentafel?.bezeichnung ?? "" }} werden in die Leistungsdaten der Schüler der
				ausgewählten Klassen im Schuljahresabschnitt {{ abschnittText }} übernommen. Fächer, die ein Schüler bereits in seinen
				Leistungsdaten hat, werden übersprungen.
			</template>
			<div v-else class="flex flex-col gap-1">
				<div>Für {{ result.idsSchueler.size() }} Schüler wurden insgesamt {{ result.leistungsdaten.size() }} Leistungsdaten angelegt.</div>
				<div v-if="!result.idsSchuelerFachVorhanden.isEmpty()">
					Bei {{ result.idsSchuelerFachVorhanden.size() }} Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.
				</div>
			</div>
		</template>
		<template #modalContent v-if="result === null">
			<div v-if="state.klassen.length === 0" class="text-ui-secondary">Dem Jahrgang sind im Schuljahresabschnitt keine passenden Klassen zugeordnet.</div>
			<div v-else class="flex flex-col gap-1 text-left">
				<svws-ui-checkbox :model-value="allSelected" :indeterminate="someSelected" @update:model-value="toggleSelectionAll">
					Alle Klassen
				</svws-ui-checkbox>
				<svws-ui-checkbox v-for="klasse in state.klassen" :key="klasse.id" class="ml-4"
					:model-value="selection.has(klasse.id)" :disabled="!state.hatKompetenzKlasse(klasse.id)"
					@update:model-value="value => toggleSelection(klasse.id, value)">
					{{ klasse.kuerzel ?? "—" }}
				</svws-ui-checkbox>
			</div>
		</template>
		<template #modalActions>
			<template v-if="result === null">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="transfer" :disabled="(selection.size === 0) || running">
					<svws-ui-spinner v-if="running" spinning /> Übernehmen
				</svws-ui-button>
			</template>
			<svws-ui-button v-else @click="closeModal">Schließen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
	import { useAbschnittState } from "@ui/states/AbschnittState";

	import { useJahrgaengeAuswahlState } from "~/states/jahrgaenge/JahrgaengeAuswahlState";

	const state = useJahrgaengeAuswahlState().stundentafel;

	const show = ref<boolean>(false);

	const selection = ref<Set<number>>(new Set());

	const result = ref<StundentafelTransferResponse | null>(null);

	const running = ref<boolean>(false);

	const abschnittText = computed<string>(() => {
		const abschnitt = useAbschnittState().auswahl;
		return `${abschnitt.schuljahr}/${(abschnitt.schuljahr + 1) % 100}.${abschnitt.abschnitt}`;
	});

	// Klassen ohne Kompetenz des Benutzers können nicht ausgewählt werden
	const selectableKlassen = computed(() => state.klassen.filter(k => state.hatKompetenzKlasse(k.id)));

	const allSelected = computed<boolean>(() => (selectableKlassen.value.length > 0) && selectableKlassen.value.every(k => selection.value.has(k.id)));

	const someSelected = computed<boolean>(() => (selection.value.size > 0) && !allSelected.value);

	function toggleSelectionAll(value: boolean): void {
		selection.value = new Set(value ? selectableKlassen.value.map(k => k.id) : []);
	}

	function toggleSelection(id: number, value: boolean): void {
		const newSelection = new Set(selection.value);
		if (value) {
			newSelection.add(id);
		} else {
			newSelection.delete(id);
		}
		selection.value = newSelection;
	}

	function openModal(): void {
		selection.value = new Set();
		result.value = null;
		show.value = true;
	}

	function closeModal(): void {
		show.value = false;
	}

	async function transfer(): Promise<void> {
		running.value = true;
		try {
			result.value = await state.transfer([...selection.value]);
		} finally {
			running.value = false;
		}
	}

</script>
