<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="PLZ" class="contentFocusField"
						v-model="model.proxy.plz"
						:validation="() => model.getFehler('plz')"
						:max-len="10" :disabled required />
					<svws-ui-text-input placeholder="Ortsname"
						v-model="model.proxy.ortsname"
						:validation="() => model.getFehler('ortsname')"
						:max-len="50" :disabled required />
					<svws-ui-text-input placeholder="Kreis"
						v-model="model.proxy.kreis"
						:validation="() => model.getFehler('kreis')"
						:max-len="3" :disabled />
					<ui-select label="Land"
						:manager="laenderManager"
						v-model="model.bundesland.value"
						:validation="() => model.getFehler('idBundesland')"
						:disabled />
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
					<svws-ui-checkbox v-model="model.proxy.istSichtbar" :disabled>
						Sichtbar
					</svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="cancel">
					Abbrechen
				</svws-ui-button>
				<svws-ui-button @click="addOrt" :disabled="!formIsValid">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { Laender } from "@core/asd/types/schule/Laender";
	import { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";

	import { OrtModelProxy } from "~/components/schule/kataloge/orte/modelproxy/OrtModelProxy";
	import type { OrteNeuProps } from "~/components/schule/kataloge/orte/OrteNeuProps";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";

	const props = defineProps<OrteNeuProps>();
	const guard = useNavigationGuard();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();

	const initialData = ref<OrtKatalogEintrag>(Object.assign(new OrtKatalogEintrag(), { istSichtbar: true, sortierung: 32000 }));
	const model = new OrtModelProxy(
		() => initialData.value,
		() => props.manager().liste.list()
	);
	const isLoading = ref<boolean>(false);
	const hatKompetenzAdd = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN));
	const disabled = computed<boolean>(() => !hatKompetenzAdd.value);

	const formIsValid = computed(() => !model.hatBlockierendeFehler());

	const laenderManager = new CoreTypeSelectManager({
		clazz: Laender.class,
		schuljahr: schuleState.schuljahr,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	// --- util ---
	async function addOrt() {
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

