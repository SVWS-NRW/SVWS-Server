<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Bezeichnung" span="2"
						v-model="model.proxy.bezeichnung"
						:validation="() => model.getFehler('bezeichnung')"
						:max-len="30" required />
					<svws-ui-input-number placeholder="Entfernung zur Schule"
						v-model=" model.proxy.entfernungSchule"
						:min="0" :disabled />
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
				<svws-ui-button @click="addHaltestelle" :disabled="!formIsValid || !hatKompetenzAdd">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { Haltestelle } from "@core/core/data/schule/Haltestelle";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import type { HaltestellenNeuProps } from "~/components/schule/kataloge/haltestellen/HaltestellenNeuProps";
	import { HaltestellenModelProxy } from "~/components/schule/kataloge/haltestellen/modelproxy/HaltestellenModelProxy";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";

	const props = defineProps<HaltestellenNeuProps>();
	const guard = useNavigationGuard();
	const benutzerState = useBenutzerState();

	const isLoading = ref<boolean>(false);
	const hatKompetenzAdd = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN));
	const disabled = computed<boolean>(() => !hatKompetenzAdd.value);

	const initialData = ref<Haltestelle>(Object.assign(new Haltestelle(), { istSichtbar: true }));
	const model = new HaltestellenModelProxy(() => initialData.value, props.manager);
	const formIsValid = computed(() => model.getAlleFehler().isEmpty());

	// --- util ---
	async function addHaltestelle() {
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

	function cancel() {
		void guard.withoutGuard(async () => await props.goToDefaultView(null));
	}

	watch(() => model.proxy, async () => {
		if (isLoading.value) {
			return;
		}

		guard.isDirty.value = true;
	}, { immediate: false, deep: true });

</script>
