<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe> <hilfe-schueler-lernabschnitt-foerderempfehlungen /> </svws-ui-modal-hilfe>
	</Teleport>
	<div class="page w-300">
		<svws-ui-content-card class="w-full pl-1">
			<schueler-lernabschnitt-foerderempfehlungen-tabelle @open-modal="modalIsShown = true"
				:foerderempfehlungen="sortedFoerderempfehlungen"
				v-model:selected-foerderempfehlung="selectedFoerderempfehlung"
				:delete="foerderempfehlungen.remove" />
			<schueler-lernabschnitt-foerderempfehlungen-neu-modal v-model:is-open="modalIsShown"
				:lehrer :add="foerderempfehlungen.add" />
			<schueler-lernabschnitt-foerderempfehlungen-daten v-if="selectedFoerderempfehlung !== undefined"
				:selected-foerderempfehlung :lehrer :patch="foerderempfehlungen.patch" />
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed, onMounted, onUpdated, ref } from 'vue';

	import type { SchuelerFoerderempfehlung } from '@core/asd/data/schueler/SchuelerFoerderempfehlung';
	import { ArrayList } from '@core/java/util/ArrayList';
	import type { Comparator } from '@core/java/util/Comparator';

	import { useSchuelerAuswahlState } from '~/states/schueler/SchuelerAuswahlState';

	const schuelerAuswahlState = useSchuelerAuswahlState();
	const foerderempfehlungen = schuelerAuswahlState.lernabschnitte.foerderempfehlungen;
	const lehrer = () => schuelerAuswahlState.lehrer.list();
	const selectedFoerderempfehlung = ref<SchuelerFoerderempfehlung | undefined>(undefined);
	const modalIsShown = ref<boolean>(false);

	onUpdated(() => {
		selectedFoerderempfehlung.value = sortedFoerderempfehlungen.value.size() > 0 ? sortedFoerderempfehlungen.value.getFirst() : undefined;
	});

	onMounted(() => {
		selectedFoerderempfehlung.value = sortedFoerderempfehlungen.value.size() > 0 ? sortedFoerderempfehlungen.value.getFirst() : undefined;
	});

	const sortedFoerderempfehlungen = computed(() => {
		const list = new ArrayList<SchuelerFoerderempfehlung>();
		list.addAll(foerderempfehlungen.entries);
		list.sort(vergleicheNachDatumAngelegtAbsteigend);
		return list;
	});

	const vergleicheNachDatumAngelegtAbsteigend: Comparator<SchuelerFoerderempfehlung> = {
		compare: (a, b) => {
			const dateA = a.datumAngelegt === null ? 0 : new Date(a.datumAngelegt).getTime();
			const dateB = b.datumAngelegt === null ? 0 : new Date(b.datumAngelegt).getTime();
			return dateB - dateA;
		},
	};

</script>
