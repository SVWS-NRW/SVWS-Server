<template>
	<slot :open-modal />
	<svws-ui-modal :show size="medium" @update:show="closeModal">
		<template #modalTitle>Fächer aus der Stundentafel übernehmen</template>
		<template #modalDescription>
			<template v-if="result === null">
				Die sichtbaren Fächer der Stundentafel {{ state.stammdaten.daten?.bezeichnung ?? "" }} werden in die Leistungsdaten der Schüler der
				ausgewählten Klassen im Schuljahresabschnitt {{ abschnittText }} übernommen. Fächer, die ein Schüler bereits in seinen
				Leistungsdaten hat, werden übersprungen.
			</template>
			<div v-else class="flex flex-col gap-1">
				<div>Bei {{ result.idsSchueler.size() }} Schülern geprüft, {{ result.leistungsdaten.size() }} Leistungsdaten angelegt.</div>
				<div v-if="!result.idsSchuelerFachVorhanden.isEmpty()">
					Bei {{ result.idsSchuelerFachVorhanden.size() }} Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.
				</div>
			</div>
		</template>
		<template #modalContent v-if="result === null">
			<div v-if="state.transferBlockReason !== null" class="text-ui-danger text-left mb-2">{{ state.transferBlockReason }}</div>
			<div v-if="state.klassen.length === 0" class="text-ui-secondary">Im Schuljahresabschnitt gibt es keine zur Stundentafel passenden Klassen.</div>
			<div v-else class="flex flex-col gap-1 text-left max-h-[50vh] overflow-y-auto -m-1 p-1">
				<svws-ui-checkbox :model-value="allSelected" :indeterminate="someSelected" @update:model-value="value => toggleSelectionAll(value === true)">
					Alle Klassen
				</svws-ui-checkbox>
				<template v-for="gruppe in state.klassen" :key="gruppe.jahrgang.id">
					<div v-if="isJahrgangsuebergreifend" class="ml-4 mt-2 font-bold">Jahrgang {{ gruppe.jahrgang.kuerzel ?? "—" }}</div>
					<svws-ui-checkbox v-for="klasse in gruppe.klassen" :key="klasse.id" class="ml-4"
						:model-value="selection.has(klasse.id)" :disabled="!state.hatKompetenzKlasse(klasse.id)"
						@update:model-value="value => toggleSelection(klasse.id, value === true)">
						{{ klasse.kuerzel ?? "—" }}
					</svws-ui-checkbox>
				</template>
			</div>
		</template>
		<template #modalActions>
			<template v-if="result === null">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="transfer" :disabled="!canTransfer">
					<svws-ui-spinner v-if="running" spinning /> Übernehmen
				</svws-ui-button>
			</template>
			<svws-ui-button v-else @click="closeModal">Schließen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
	import { useAbschnittState } from "@ui/states/AbschnittState";

	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	const state = useStundentafelnAuswahlState();

	const show = ref<boolean>(false);

	const selection = ref<Set<number>>(new Set());

	const result = ref<StundentafelTransferResponse | null>(null);

	const running = ref<boolean>(false);

	// Zählt, wie oft das Modal geöffnet wurde, um das Ergebnis einer Übernahme dem Aufruf zuzuordnen, in dem sie gestartet wurde
	let openCount = 0;

	const abschnittText = computed<string>(() => {
		const abschnitt = useAbschnittState().auswahl;
		return `${abschnitt.schuljahr}/${(abschnitt.schuljahr + 1) % 100}.${abschnitt.abschnitt}`;
	});

	// Klassen ohne Kompetenz des Benutzers können nicht ausgewählt werden
	const selectableKlassen = computed(() => state.klassen.flatMap(g => g.klassen).filter(k => state.hatKompetenzKlasse(k.id)));

	// Eine gewählte Klasse kann nach einer Änderung der Stundentafel nicht mehr passen und darf dann nicht übernommen werden
	const selectedKlassen = computed(() => selectableKlassen.value.filter(k => selection.value.has(k.id)));

	// Eine jahrgangsübergreifende Stundentafel passt zu Klassen mehrerer Jahrgänge, diese werden dann nach Jahrgang gruppiert angezeigt
	const isJahrgangsuebergreifend = computed<boolean>(() => state.stammdaten.daten?.idJahrgang === null);

	const allSelected = computed<boolean>(() => (selectableKlassen.value.length > 0) && (selectedKlassen.value.length === selectableKlassen.value.length));

	const someSelected = computed<boolean>(() => (selectedKlassen.value.length > 0) && !allSelected.value);

	// Das Modal kann geöffnet werden, während die Stundentafel noch gespeichert wird. Bis zur Antwort des Servers gelten hier noch
	// die bisherigen Klassen und die bisherige Sichtbarkeit.
	const canTransfer = computed<boolean>(() => (selectedKlassen.value.length > 0) && !running.value && !state.stammdaten.isSaving
		&& (state.transferBlockReason === null));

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
		openCount++;
		selection.value = new Set();
		result.value = null;
		show.value = true;
	}

	function closeModal(): void {
		show.value = false;
	}

	// Beim Wechsel der Stundentafel, z. B. mit „Zurück“ im Browser, würden die gewählten Klassen sonst für die neue Stundentafel gelten
	watch(() => state.stammdaten.id, closeModal);

	async function transfer(): Promise<void> {
		const openCountStart = openCount;
		running.value = true;
		try {
			const response = await state.transfer(selectedKlassen.value.map(k => k.id));
			// Das Ergebnis gehört nicht zu einem inzwischen neu geöffneten Modal
			if (openCount === openCountStart) {
				result.value = response;
			}
		} finally {
			running.value = false;
		}
	}

</script>
