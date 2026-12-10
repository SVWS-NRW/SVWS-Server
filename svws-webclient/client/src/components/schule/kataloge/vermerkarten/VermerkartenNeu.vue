<template>
	<div class="page page-grid-cards">
		<VermerkartenNotify class="col-span-full font-bold text-center border rounded-sm p-2 text-ui-caution" />
		<svws-ui-content-card>
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Bezeichnung" span="2"
						v-model="model.proxy.bezeichnung"
						:validation="() => model.getFehler('bezeichnung')"
						:max-len="30" required />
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
				<svws-ui-button @click="addVermerkart" :disabled="!formIsValid">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">
	import { computed, ref, watch } from "vue";

	import { VermerkartEintrag } from "@core/core/data/schule/VermerkartEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import { VermerkartenModelProxy } from "~/components/schule/kataloge/vermerkarten/modelproxy/VermerkartenModelProxy";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";

	import type { VermerkartenNeuProps } from "./VermerkartenNeuProps";

	const props = defineProps<VermerkartenNeuProps>();
	const guard = useNavigationGuard();
	const benutzerState = useBenutzerState();

	const isLoading = ref<boolean>(false);
	const initialData = ref<VermerkartEintrag>(Object.assign(new VermerkartEintrag(), { istSichtbar: true }));
	const model = new VermerkartenModelProxy(() => initialData.value, props.manager);
	const formIsValid = computed(() => model.getAlleFehler().isEmpty());
	const hatKompetenzAdd = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN));
	const disabled = computed<boolean>(() => !hatKompetenzAdd.value);


	async function addVermerkart() {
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

	watch(() => model.proxy, async () => {
		if (isLoading.value) {
			return;
		}

		guard.isDirty.value = true;
	}, { immediate: false, deep: true });

</script>
