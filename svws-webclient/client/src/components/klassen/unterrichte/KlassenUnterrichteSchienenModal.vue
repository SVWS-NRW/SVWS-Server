<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>{{ gruppe.bezeichnung }}: Schiene eintragen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<ui-select-multi label="Schienen" v-model="schienen" :manager="schienenManager" required />
				<div v-if="kurse === null" class="text-ui-secondary">Lade die Kurse …</div>
				<div v-else class="flex flex-col gap-1">
					<div class="font-bold">Kurse des Jahrgangs ohne Schiene ({{ ausgewaehlt.size }} ausgewählt)</div>
					<div v-for="kurs in kurse" :key="kurs.id" class="flex gap-2 items-center">
						<svws-ui-checkbox :model-value="ausgewaehlt.has(kurs.id)" @update:model-value="value => setSelected(kurs.id, value === true)">
							{{ unterrichtsdaten.getTextKurs(kurs) }}
						</svws-ui-checkbox>
						<span class="text-ui-secondary">{{ unterrichtsdaten.getKuerzelLehrer(kurs.idLehrer) }}</span>
						<span v-if="!idsKurseKlasse.has(kurs.id)" class="text-ui-secondary">ohne Schüler der Klasse</span>
					</div>
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('update:show', false)" :disabled="isLoading">Abbrechen</svws-ui-button>
			<svws-ui-button @click="execute" :disabled="!isValid || isLoading">Eintragen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef } from "vue";

	import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenKursgruppe } from "~/states/klassen/KlassenKursgruppenBuilder";

	const props = defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
		/** Die Gruppe, bei deren Kursen die Schiene eingetragen wird */
		gruppe: KlassenKursgruppe;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Die passenden Kurse ohne Schiene oder null, solange sie nicht geladen sind */
	const kurse = shallowRef<KursDaten[] | null>(null);
	/** Die IDs der ausgewählten Kurse, vorausgewählt sind die Kurse mit Schülern der Klasse */
	const ausgewaehlt = ref<Set<number>>(new Set());
	const schienen = shallowRef<Iterable<number> | null>([]);
	const isLoading = ref<boolean>(false);

	const idsKurseKlasse = computed<Set<number>>(() => new Set(props.gruppe.kurse.map(k => k.id)));

	const isValid = computed<boolean>(() => ([...schienen.value ?? []].length > 0) && (ausgewaehlt.value.size > 0));

	const schienenManager = new SelectManager<number>({
		options: Array.from({ length: 40 }, (_, i) => i + 1),
		optionDisplayText: i => `Schiene ${i}`,
		selectionDisplayText: i => `Schiene ${i}`,
		sort: (a, b) => a - b,
	});

	onMounted(async () => {
		kurse.value = await unterrichtsdaten.loadKurseWithoutSchiene(props.gruppe);
		ausgewaehlt.value = new Set(kurse.value.map(k => k.id).filter(id => idsKurseKlasse.value.has(id)));
	});

	function setSelected(idKurs: number, value: boolean): void {
		const neu = new Set(ausgewaehlt.value);
		if (value) {
			neu.add(idKurs);
		} else {
			neu.delete(idKurs);
		}
		ausgewaehlt.value = neu;
	}

	async function execute(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			await unterrichtsdaten.addSchienen((kurse.value ?? []).filter(k => ausgewaehlt.value.has(k.id)), [...schienen.value ?? []]);
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
