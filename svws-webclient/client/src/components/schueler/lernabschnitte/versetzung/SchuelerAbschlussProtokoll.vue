<template>
	<!-- Mit col-span-full bleibt der Knopf auch bei schmalen Fenstern neben der Überschrift -->
	<svws-ui-content-card class="col-span-full" title="Protokoll der Berechnung">
		<template #actions v-if="(protokoll !== '') && abschluss.hatKompetenzUpdate">
			<svws-ui-button type="trash" title="Protokoll löschen" @click="showModal = true" />
		</template>
		<p v-if="protokoll === ''" class="text-ui-secondary">Es ist kein Protokoll vorhanden.</p>
		<div v-else class="whitespace-pre-wrap">{{ protokoll }}</div>
	</svws-ui-content-card>
	<svws-ui-modal v-model:show="showModal">
		<template #modalTitle>Protokoll löschen</template>
		<template #modalDescription>Soll das Protokoll der Berechnung gelöscht werden? Der Versetzungsvermerk und der Abschluss bleiben erhalten.</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="showModal = false">Abbrechen</svws-ui-button>
			<svws-ui-button type="danger" @click="deleteProtokoll">Löschen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const abschluss = lernabschnitte.abschluss;

	/** Gibt an, ob die Rückfrage vor dem Löschen angezeigt wird */
	const showModal = ref<boolean>(false);

	const protokoll = computed<string>(() => lernabschnitte.lernabschnitt.textErgebnisPruefungsalgorithmus ?? "");

	async function deleteProtokoll(): Promise<void> {
		showModal.value = false;
		await lernabschnitte.patchLernabschnitt({ textErgebnisPruefungsalgorithmus: null });
	}

</script>
