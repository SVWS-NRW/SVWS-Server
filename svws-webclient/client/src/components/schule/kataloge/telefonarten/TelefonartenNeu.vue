<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Bezeichnung" class="contentFocusField" span="2"
						v-model="model.proxy.bezeichnung"
						:validation="() => model.getFehler('bezeichnung')"
						:max-len="30" :disabled required />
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
					<svws-ui-input-wrapper />
					<svws-ui-checkbox v-model="model.proxy.istSichtbar" :disabled>
						Sichtbar
					</svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="cancel">
					Abbrechen
				</svws-ui-button>
				<svws-ui-button @click="addTelefonart" :disabled="!isValid || !hatKompetenzUpdate">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { Telefonart } from "@core/core/data/schule/Telefonart";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import { TelefonartenModelProxy } from "~/components/schule/kataloge/telefonarten/modelproxy/TelefonartenModelProxy";
	import type { TelefonartenNeuProps } from "~/components/schule/kataloge/telefonarten/TelefonartenNeuProps";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";

	const props = defineProps<TelefonartenNeuProps>();
	const guard = useNavigationGuard();
	const benutzerState = useBenutzerState();

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN));
	const disabled = computed(() => !hatKompetenzUpdate.value);
	const initialData = ref<Telefonart>(Object.assign(new Telefonart(), { istSichtbar: true, sortierung: 32000 }));
	const model = new TelefonartenModelProxy(() => initialData.value, () => props.manager().liste.list());
	const isLoading = ref<boolean>(false);

	const isValid = computed<boolean>(() => model.getAlleFehler().isEmpty());

	// util
	async function addTelefonart() {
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
		await guard.withoutGuard(async () => await props.gotoDefaultView(null));
	}

	watch(() => model.proxy, async () => {
		if (isLoading.value) {
			return;
		}
		guard.isDirty.value = true;
	}, { immediate: false, deep: true });

</script>
