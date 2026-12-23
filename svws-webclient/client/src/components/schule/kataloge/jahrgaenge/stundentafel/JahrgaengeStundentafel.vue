<template>
	<Teleport v-if="(stundentafel !== null) && state.hasTransferKompetenz" to=".svws-sub-nav-target" defer>
		<svws-ui-sub-nav>
			<div class="flex gap-2 items-center">
				<jahrgaenge-stundentafel-transfer-modal v-slot="{ openModal }">
					<svws-ui-button type="transparent" class="subNavigationFocusField" :disabled="state.transferBlockReason !== null" @click="openModal()"
						title="Überträgt die sichtbaren Fächer der Stundentafel in die Leistungsdaten der Schüler ausgewählter Klassen">
						<span class="icon-sm i-ri-arrow-right-circle-line" /> Fächer aus der Stundentafel übernehmen
					</svws-ui-button>
				</jahrgaenge-stundentafel-transfer-modal>
				<span v-if="state.transferBlockReason !== null" class="text-ui-secondary">{{ state.transferBlockReason }}</span>
			</div>
		</svws-ui-sub-nav>
	</Teleport>
	<div class="page page-grid-cards">
		<svws-ui-content-card title="Stundentafel">
			<svws-ui-input-wrapper :grid="2">
				<ui-select label="Stundentafel" class="contentFocusField"
					v-model="selected"
					:manager="stundentafelSelectManager"
					:disabled="state.stundentafeln.length === 0"
					:removable="false" />
				<div class="flex flex-row gap-2 items-center">
					<svws-ui-button v-if="state.hasUpdateKompetenz" type="secondary" @click="openAddModal">
						<span class="icon i-ri-add-line" /> Neue Stundentafel
					</svws-ui-button>
					<svws-ui-button v-if="state.hasDeleteKompetenz && (stundentafel !== null)" type="danger" @click="showDeleteModal = true">
						<span class="icon i-ri-delete-bin-line" /> Löschen
					</svws-ui-button>
				</div>
				<template v-if="stundentafel !== null">
					<div v-if="stundentafel.idJahrgang === null" class="col-span-full text-ui-secondary">
						Allgemeine Stundentafel ohne Jahrgang: Sie wird allen Klassen und Lernabschnitten angeboten, zu denen Schulgliederung und Fachklasse passen.
					</div>
					<svws-ui-text-input placeholder="Bezeichnung"
						v-model="model.proxy.bezeichnung"
						:validation="() => model.getFehler('bezeichnung')"
						@change="model.patch"
						:max-len="50" required :readonly />
					<svws-ui-input-number placeholder="Sortierung"
						v-model="model.proxy.sortierung"
						:validation="() => model.getFehler('sortierung')"
						@change="model.patch"
						:min="0" :readonly />
					<ui-select v-if="stundentafel.idJahrgang === null" label="Schulgliederung"
						v-model="model.schulgliederung.value"
						:manager="schulgliederungSelectManager"
						placeholder="alle Schulgliederungen"
						searchable statistics :readonly />
					<ui-select v-if="state.hasGewichtungAndFachklasse" label="Fachklasse"
						v-model="fachklasse"
						:manager="fachklasseSelectManager"
						searchable :readonly />
					<svws-ui-checkbox v-model="model.proxy.istSichtbar" :readonly>
						Sichtbar
					</svws-ui-checkbox>
				</template>
			</svws-ui-input-wrapper>
			<div v-if="state.stundentafeln.length === 0" class="mt-4 text-ui-secondary">Für diesen Jahrgang ist noch keine Stundentafel vorhanden.</div>
		</svws-ui-content-card>
		<svws-ui-content-card v-if="stundentafel !== null" title="Fächer" class="col-span-full">
			<jahrgaenge-stundentafel-faecher />
		</svws-ui-content-card>
	</div>
	<svws-ui-modal :show="newModel !== null" @update:show="closeAddModal">
		<template #modalTitle>Neue Stundentafel</template>
		<template #modalContent v-if="newModel !== null">
			<svws-ui-input-wrapper class="gap-y-2">
				<svws-ui-text-input placeholder="Bezeichnung"
					v-model="newModel.proxy.bezeichnung"
					:validation="() => getNewFehler('bezeichnung')"
					:max-len="50" required focus />
				<svws-ui-radio-group :row="true">
					<svws-ui-radio-option :value="false" v-model="newAllgemein" name="stundentafelArt" label="Für diesen Jahrgang" />
					<svws-ui-radio-option :value="true" v-model="newAllgemein" name="stundentafelArt" label="Allgemein (ohne Jahrgang)" />
				</svws-ui-radio-group>
				<template v-if="newAllgemein">
					<ui-select label="Schulgliederung"
						v-model="newModel.schulgliederung.value"
						:manager="schulgliederungSelectManager"
						placeholder="alle Schulgliederungen"
						searchable statistics />
					<ui-select v-if="state.hasGewichtungAndFachklasse" label="Fachklasse"
						v-model="newFachklasse"
						:manager="fachklasseSelectManager"
						searchable />
				</template>
			</svws-ui-input-wrapper>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="closeAddModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="add" :disabled="newModel.hatBlockierendeFehler()">Anlegen</svws-ui-button>
			</div>
		</template>
	</svws-ui-modal>
	<svws-ui-modal :show="showDeleteModal" type="danger" @update:show="value => showDeleteModal = value">
		<template #modalTitle>Stundentafel löschen</template>
		<template #modalDescription>
			Soll die Stundentafel {{ stundentafel?.bezeichnung ?? "" }} mit allen ihren Fächern gelöscht werden?
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="showDeleteModal = false">Abbrechen</svws-ui-button>
			<svws-ui-button type="danger" @click="remove">Löschen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from "vue";

	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
	import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { StundentafelModelProxy } from "~/components/schule/kataloge/jahrgaenge/modelproxy/StundentafelModelProxy";
	import { useJahrgaengeAuswahlState } from "~/states/jahrgaenge/JahrgaengeAuswahlState";

	const state = useJahrgaengeAuswahlState().stundentafel;
	const schuleState = useSchuleState();

	const stundentafel = computed<Stundentafel | null>(() => state.stundentafel);

	const readonly = computed<boolean>(() => !state.hasUpdateKompetenz);

	// --- Auswahl der Stundentafel ---

	const selected = computed<Stundentafel | null>({
		get: () => stundentafel.value,
		set: (value) => state.select(value?.id ?? null),
	});

	const stundentafelSelectManager = new SelectManager<Stundentafel>({
		options: computed(() => state.stundentafeln),
		optionDisplayText: s => state.getStundentafelText(s),
		selectionDisplayText: s => state.getStundentafelText(s),
	});

	// --- Ändern ---

	// Ohne ausgewählte Stundentafel wird die Karte nicht angezeigt, der ModelProxy arbeitet dann auf einer leeren Stundentafel
	const model = new StundentafelModelProxy(
		() => stundentafel.value ?? new Stundentafel(),
		() => state.stundentafeln,
		async (data) => {
			await state.patchStundentafel(data);
			return true;
		}
	);

	// Schulgliederung (nur bei allgemeinen Stundentafeln, null: alle Schulgliederungen)
	const schulgliederungSelectManager = new CoreTypeSelectManager({
		clazz: Schulgliederung.class,
		schuljahr: schuleState.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	// --- Fachklasse (nur BK, SB und HI) ---

	const fachklasse = computed<FachklasseEintrag | null>({
		get: () => getFachklasse(model.proxy.idFachklasse),
		set: (value) => model.proxy.idFachklasse = value?.id ?? null,
	});

	const fachklasseSelectManager = new SelectManager<FachklasseEintrag>({
		options: computed(() => state.fachklassen),
		optionDisplayText: f => getFachklasseText(f),
		selectionDisplayText: f => getFachklasseText(f),
	});

	function getFachklasse(id: number | null): FachklasseEintrag | null {
		return state.fachklassen.find(f => f.id === id) ?? null;
	}

	function getFachklasseText(fachklasse: FachklasseEintrag): string {
		return `${fachklasse.kuerzel ?? "—"} - ${fachklasse.bezeichnung ?? ""}`;
	}

	// --- Anlegen und Löschen ---

	const newModel = shallowRef<StundentafelModelProxy | null>(null);

	const newAllgemein = ref<boolean>(false);

	const newFachklasse = computed<FachklasseEintrag | null>({
		get: () => getFachklasse(newModel.value?.proxy.idFachklasse ?? null),
		set: (value) => {
			if (newModel.value !== null) {
				newModel.value.proxy.idFachklasse = value?.id ?? null;
			}
		},
	});

	function openAddModal(): void {
		const data = new Stundentafel();
		newModel.value = new StundentafelModelProxy(() => data, () => state.stundentafeln);
		newAllgemein.value = false;
	}

	function closeAddModal(): void {
		newModel.value = null;
	}

	function getNewFehler(prop: keyof Stundentafel): List<ValidatorFehler> {
		return newModel.value?.getFehler(prop) ?? new ArrayList<ValidatorFehler>();
	}

	async function add(): Promise<void> {
		const proxy = newModel.value?.proxy ?? null;
		if ((proxy === null) || (newModel.value?.hatBlockierendeFehler() ?? true)) {
			return;
		}
		closeAddModal();
		if (newAllgemein.value) {
			await state.add({ bezeichnung: proxy.bezeichnung, idSchulgliederung: proxy.idSchulgliederung, idFachklasse: proxy.idFachklasse }, true);
		} else {
			await state.add({ bezeichnung: proxy.bezeichnung }, false);
		}
	}

	const showDeleteModal = ref<boolean>(false);

	async function remove(): Promise<void> {
		showDeleteModal.value = false;
		await state.remove();
	}

</script>
