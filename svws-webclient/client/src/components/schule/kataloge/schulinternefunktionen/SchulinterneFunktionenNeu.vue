<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="1">
					<svws-ui-text-input placeholder="Bezeichnung" span="2"
						v-model="model.proxy.bezeichnung"
						:validation="() => model.getFehler('bezeichnung')"
						:max-len="50" required />
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-spacing :size="2" />
			<svws-ui-content-card title="Ansicht & Sortierung">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-input-number placeholder="Sortierung"
						v-model="model.proxy.sortierung"
						:validation="() => model.getFehler('sortierung')"
						:min="0"
						:disabled
						:removable="false" required />
					<svws-ui-spacing />
					<svws-ui-checkbox v-model="model.proxy.istSichtbar">
						Sichtbar
					</svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>

			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="cancel">
					Abbrechen
				</svws-ui-button>

				<svws-ui-button :disabled="!formIsValid" @click="addSchulinterneFunktion">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>

		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { SchulinterneFunktion } from "@core/core/data/schule/SchulinterneFunktion";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import { SchulinterneFunktionenModelProxy } from "~/components/schule/kataloge/schulinternefunktionen/modelproxy/SchulinterneFunktionenModelProxy";
	import type { SchulinterneFunktionenNeuProps } from "~/components/schule/kataloge/schulinternefunktionen/SchulinterneFunktionenNeuProps";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";

	const props = defineProps<SchulinterneFunktionenNeuProps>();
	const guard = useNavigationGuard();
	const benutzerState = useBenutzerState();

	const initialData = ref<SchulinterneFunktion>(Object.assign(new SchulinterneFunktion(), { istSichtbar: true }));
	const model = new SchulinterneFunktionenModelProxy(() => initialData.value, props.manager);
	const formIsValid = computed(() => model.getAlleFehler().isEmpty());
	const hatKompetenzAdd = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN));
	const disabled = computed<boolean>(() => !hatKompetenzAdd.value);

	const isLoading = ref<boolean>(false);

	// util
	async function addSchulinterneFunktion() {
		if (isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			const { id, referenziertInAnderenTabellen, ...partialData } = model.proxy;
			await guard.withoutGuard(async () => await props.add(partialData));
		} finally {
			isLoading.value = false;
		}
	}

	async function cancel() {
		await guard.withoutGuard(async () => await props.goToDefaultView(null));
	}

	// watchers
	watch(() => model.proxy, async () => {
		if (isLoading.value) {
			return;
		}
		guard.isDirty.value = true;
	}, { immediate: false, deep: true });
</script>
