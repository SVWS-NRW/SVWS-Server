<template>
	<Teleport v-if="state.hasTransferKompetenz" to=".svws-sub-nav-target" defer>
		<svws-ui-sub-nav>
			<div class="flex gap-2 items-center">
				<stundentafeln-transfer-modal v-slot="{ openModal }">
					<svws-ui-button type="transparent" class="subNavigationFocusField" :disabled="state.transferBlockReason !== null" @click="openModal()"
						title="Überträgt die sichtbaren Fächer der Stundentafel in die Leistungsdaten der Schüler ausgewählter Klassen">
						<span class="icon-sm i-ri-arrow-right-circle-line" /> Fächer aus der Stundentafel übernehmen
					</svws-ui-button>
				</stundentafeln-transfer-modal>
				<span v-if="state.transferBlockReason !== null" class="text-ui-secondary">{{ state.transferBlockReason }}</span>
			</div>
		</svws-ui-sub-nav>
	</Teleport>
	<div class="page page-grid-cards">
		<svws-ui-content-card title="Allgemein">
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-text-input placeholder="Bezeichnung" class="contentFocusField"
					v-model="model.proxy.bezeichnung"
					:validation="() => model.getFehler('bezeichnung')"
					@change="model.patch"
					:max-len="50" required :readonly />
				<svws-ui-text-input placeholder="Jahrgang" :model-value="jahrgangText" readonly />
				<div v-if="isJahrgangsuebergreifend" class="col-span-full text-ui-secondary">
					Eine jahrgangsübergreifende Stundentafel wird allen Klassen und Lernabschnitten angeboten, zu denen Schulgliederung und Fachklasse passen.
					Ohne Angabe einer Schulgliederung gilt sie für alle Schulgliederungen.
				</div>
				<div v-if="isSchulgliederungUnknown" class="col-span-full text-ui-danger">
					Die gespeicherte Schulgliederung ist unbekannt, daher passt die Stundentafel zu keiner Klasse. Bitte die Schulgliederung neu wählen.
				</div>
				<ui-select v-if="isJahrgangsuebergreifend" label="Schulgliederung"
					v-model="model.schulgliederung.value"
					:manager="schulgliederungSelectManager"
					searchable statistics :readonly />
				<ui-select v-if="state.hasGewichtungAndFachklasse" label="Fachklasse"
					v-model="fachklasse"
					:manager="fachklasseSelectManager"
					searchable :readonly />
				<svws-ui-input-number placeholder="Sortierung"
					v-model="model.proxy.sortierung"
					:validation="() => model.getFehler('sortierung')"
					@change="model.patch"
					:min="0" :readonly />
				<svws-ui-checkbox v-model="model.proxy.istSichtbar" :readonly>
					Sichtbar
				</svws-ui-checkbox>
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card title="Fächer" class="col-span-full">
			<stundentafeln-faecher />
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { StundentafelModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelModelProxy";
	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	const state = useStundentafelnAuswahlState();
	const schuleState = useSchuleState();

	const model = new StundentafelModelProxy(
		() => state.stammdaten.datenOrException(),
		() => state.liste.list(),
		async data => await state.stammdaten.patch(data)
	);

	const readonly = computed<boolean>(() => !state.hasUpdateKompetenz);

	const isJahrgangsuebergreifend = computed<boolean>(() => model.proxy.idJahrgang === null);

	const isSchulgliederungUnknown = computed<boolean>(() => isJahrgangsuebergreifend.value && (model.proxy.idSchulgliederung !== null)
		&& (model.schulgliederung.value === null));

	const jahrgangText = computed<string>(() => {
		const jahrgang = state.getJahrgang(model.proxy.idJahrgang);
		return (jahrgang === null) ? "—" : `${jahrgang.kuerzel ?? "—"} - ${jahrgang.bezeichnung ?? ""}`;
	});

	// Schulgliederung (nur bei jahrgangsübergreifenden Stundentafeln, null: alle Schulgliederungen)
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

</script>
