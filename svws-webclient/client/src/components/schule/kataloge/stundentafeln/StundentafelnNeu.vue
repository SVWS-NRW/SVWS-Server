<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card title="Allgemein">
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-text-input placeholder="Bezeichnung" class="contentFocusField"
					v-model="model.proxy.bezeichnung"
					:validation="() => model.getFehler('bezeichnung')"
					:max-len="50" required />
				<ui-select label="Jahrgang"
					v-model="jahrgang"
					:manager="jahrgangSelectManager"
					searchable required :removable="false" />
				<div v-if="isJahrgangsuebergreifend" class="col-span-full text-ui-secondary">
					Eine jahrgangsübergreifende Stundentafel wird allen Klassen und Lernabschnitten angeboten, zu denen Schulgliederung und Fachklasse passen.
					Ohne Angabe einer Schulgliederung gilt sie für alle Schulgliederungen.
				</div>
				<ui-select v-if="isJahrgangsuebergreifend" label="Schulgliederung"
					v-model="model.schulgliederung.value"
					:manager="schulgliederungSelectManager"
					searchable statistics />
				<ui-select v-if="state.hasGewichtungAndFachklasse" label="Fachklasse"
					v-model="fachklasse"
					:manager="fachklasseSelectManager"
					searchable />
				<svws-ui-input-number placeholder="Sortierung"
					v-model="model.proxy.sortierung"
					:validation="() => model.getFehler('sortierung')"
					:min="0" required />
				<svws-ui-checkbox v-model="model.proxy.istSichtbar">
					Sichtbar
				</svws-ui-checkbox>
			</svws-ui-input-wrapper>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="cancel">
					Abbrechen
				</svws-ui-button>
				<svws-ui-button @click="add" :disabled="!isValid || isLoading">
					Speichern
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { StundentafelModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelModelProxy";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";
	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	const state = useStundentafelnAuswahlState();
	const schuleState = useSchuleState();
	const guard = useNavigationGuard();

	const isLoading = ref<boolean>(false);

	// Der Eintrag JU muss bewusst gewählt werden, daher wird die Auswahl neben der ID im Proxy gehalten, die bei JU wie ohne Auswahl null ist
	const selectedJahrgang = ref<JahrgangsDaten | null>(null);

	const daten = new Stundentafel();
	const model = new StundentafelModelProxy(
		() => daten,
		// Solange kein Jahrgang gewählt ist, steht nicht fest, mit welchen Stundentafeln die Bezeichnung zu vergleichen ist
		() => (selectedJahrgang.value === null) ? [] : state.liste.list()
	);

	const jahrgang = computed<JahrgangsDaten | null>({
		get: () => selectedJahrgang.value,
		set: (value) => {
			selectedJahrgang.value = value;
			model.proxy.idJahrgang = ((value === null) || (value.id === state.jahrgangsuebergreifend.id)) ? null : value.id;
			// Bei einer Stundentafel eines Jahrgangs ergibt sich die Schulgliederung aus dem Jahrgang
			if (model.proxy.idJahrgang !== null) {
				model.proxy.idSchulgliederung = null;
			}
			model.validate();
		},
	});

	const isJahrgangsuebergreifend = computed<boolean>(() => selectedJahrgang.value?.id === state.jahrgangsuebergreifend.id);

	const jahrgangSelectManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => [state.jahrgangsuebergreifend, ...state.jahrgaenge.list()]),
		optionDisplayText: j => `${j.kuerzel ?? "—"} - ${j.bezeichnung ?? ""}`,
		selectionDisplayText: j => `${j.kuerzel ?? "—"} - ${j.bezeichnung ?? ""}`,
	});

	const schulgliederungSelectManager = new CoreTypeSelectManager({
		clazz: Schulgliederung.class,
		schuljahr: schuleState.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	// Fachklasse (nur BK, SB und HI)
	const fachklasse = computed<FachklasseEintrag | null>({
		get: () => (model.proxy.idFachklasse === null) ? null : state.fachklassen.get(model.proxy.idFachklasse),
		set: (value) => model.proxy.idFachklasse = value?.id ?? null,
	});

	const fachklasseSelectManager = new SelectManager<FachklasseEintrag>({
		options: computed(() => state.fachklassen.list()),
		optionDisplayText: f => getFachklasseText(f),
		selectionDisplayText: f => getFachklasseText(f),
	});

	function getFachklasseText(fachklasse: FachklasseEintrag): string {
		return `${fachklasse.kuerzel ?? "—"} - ${fachklasse.bezeichnung ?? ""}`;
	}

	const isValid = computed<boolean>(() => (selectedJahrgang.value !== null) && !model.hatBlockierendeFehler());

	async function add(): Promise<void> {
		if (isLoading.value || !isValid.value) {
			return;
		}
		isLoading.value = true;
		try {
			const { bezeichnung, idJahrgang, idSchulgliederung, idFachklasse, istSichtbar, sortierung } = model.proxy;
			await guard.withoutGuard(async () => await state.add({ bezeichnung, idJahrgang, idSchulgliederung, idFachklasse, istSichtbar, sortierung }));
		} finally {
			isLoading.value = false;
		}
	}

	async function cancel(): Promise<void> {
		await guard.withoutGuard(async () => await state.navigator.select(null));
	}

	watch([() => model.proxy, selectedJahrgang], () => {
		if (!isLoading.value) {
			guard.isDirty.value = true;
		}
	}, { deep: true });

</script>
