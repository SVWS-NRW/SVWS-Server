<template>
	<!-- Ohne geladene Betriebe, z.B. beim Verlassen der Ansicht nach dem Verwerfen der Daten, wird nichts angezeigt -->
	<div v-if="schuelerBetriebe.hasDaten" class="page page-grid-cards">
		<svws-ui-content-card title="Betriebe" class="col-span-full">
			<schueler-betriebe-table :schueler-betriebe
				:delete-betriebe
				v-model:selected-betrieb="selectedBetrieb"
				@create="openModal()" />
			<schueler-betriebe-create-form :schueler-betriebe
				:create-modal-is-open
				:add
				@close-modal="closeModal()" />
			<schueler-betriebe-patch-form v-if="(selectedBetrieb !== null) && !createModalIsOpen"
				:schueler-betriebe
				:selected-betrieb
				:patch
				:go-to-betrieb />
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from 'vue';

	import type { SchuelerBetrieb } from "@core/asd/data/schueler/SchuelerBetrieb";
	import type { List } from "@core/java/util/List";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const schuelerBetriebe = useSchuelerAuswahlState().betriebe;

	const add = (data: Partial<SchuelerBetrieb>) => schuelerBetriebe.liste.add(data);
	const patch = (idSchuelerBetrieb: number, data: Partial<SchuelerBetrieb>) => schuelerBetriebe.liste.patch(idSchuelerBetrieb, data);
	const deleteBetriebe = (idsSchuelerBetriebe: List<number>) => schuelerBetriebe.liste.remove(idsSchuelerBetriebe);
	const goToBetrieb = schuelerBetriebe.goToBetrieb;

	const betriebe = computed(() => [...schuelerBetriebe.liste.entries]);
	const selectedBetrieb = ref<SchuelerBetrieb | null>(null);

	// --- create modal---
	const createModalIsOpen = ref(false);

	function openModal() {
		createModalIsOpen.value = true;
	}

	function closeModal() {
		createModalIsOpen.value = false;
		selectedBetrieb.value = null;
	}

	watch(betriebe, (neu) => {
		if (neu.length === 0) {
			selectedBetrieb.value = null;
		} else if (selectedBetrieb.value === null) {
			selectedBetrieb.value = neu[0];
		} else {
			const current = neu.find(e => e.id === selectedBetrieb.value?.id);
			selectedBetrieb.value = current ?? neu[0];
		}
	}, { immediate: true });

</script>
