<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>Klassenunterricht anlegen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left">
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Klasse" v-model="klasse" :manager="klassenManager" :removable="false" required />
					<ui-select label="Fach" v-model="model.fach.value" :manager="fachManager" :validation="() => model.getFehler('idFach')"
						:removable="false" required />
					<ui-select label="Kursart" v-model="model.kursart.value" :manager="kursartManager" :validation="() => model.getFehler('kursart')"
						:removable="false" required :disabled="klasse === null" />
					<svws-ui-input-number placeholder="Wochenstunden" v-model="model.proxy.wochenstunden" :validation="() => model.getFehler('wochenstunden')"
						:min="0" :max="40" required />
				</svws-ui-input-wrapper>
				<div v-if="(klasse !== null) && unterrichtsdaten.istOberstufe(klasse.idJahrgang)" class="text-ui-warning">
					Die Klasse gehört zur gymnasialen Oberstufe. Dort werden die Leistungsdaten in der Regel über die Laufbahn- und Kursplanung angelegt.
				</div>
				<div v-if="ergebnis !== null" class="flex flex-col gap-4">
					<div class="flex flex-col gap-1">
						<div class="font-bold">Anzulegen ({{ ausgewaehlt.size }} von {{ ergebnis.idsSchuelerAnzulegen.size() }})</div>
						<div v-if="ergebnis.idsSchuelerAnzulegen.isEmpty()" class="text-ui-secondary">Für keinen Schüler der Klasse ist der Unterricht noch anzulegen.</div>
						<svws-ui-checkbox v-for="id in ergebnis.idsSchuelerAnzulegen" :key="id" :model-value="ausgewaehlt.has(id)"
							@update:model-value="value => setSelected(id, value === true)">
							{{ getName(id) }}
						</svws-ui-checkbox>
					</div>
					<div v-if="!ergebnis.idsSchuelerVorhanden.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold">Bereits vorhanden, das Fach ist ohne Kurs belegt ({{ ergebnis.idsSchuelerVorhanden.size() }})</div>
						<div v-for="id in ergebnis.idsSchuelerVorhanden" :key="id">{{ getName(id) }}</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerFachBelegt.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold">Bereits vorhanden, das Fach ist in einem Kurs belegt ({{ ergebnis.idsSchuelerFachBelegt.size() }})</div>
						<div v-for="id in ergebnis.idsSchuelerFachBelegt" :key="id">{{ getName(id) }}</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerOhneLernabschnitt.isEmpty()" class="flex flex-col gap-1 text-ui-warning">
						<div class="font-bold">Ohne Lernabschnitt im Schuljahresabschnitt ({{ ergebnis.idsSchuelerOhneLernabschnitt.size() }})</div>
						<div v-for="id in ergebnis.idsSchuelerOhneLernabschnitt" :key="id">{{ getName(id) }}</div>
					</div>
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('update:show', false)" :disabled="isLoading">Abbrechen</svws-ui-button>
			<svws-ui-button @click="create" :disabled="!isValid || isLoading">Anlegen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef, watch } from "vue";

	import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
	import type { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
	import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { LehrerUnterrichtCreateModelProxy } from "~/components/lehrer/unterrichtsdaten/modelproxy/LehrerUnterrichtCreateModelProxy";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

	const model = new LehrerUnterrichtCreateModelProxy(() => new LehrerUnterrichtCreateRequest(), () => unterrichtsdaten.schuljahr);

	const klassen = shallowRef<KlassenDaten[]>([]);
	const klasse = shallowRef<KlassenDaten | null>(null);

	/** Das Ergebnis der Prüfung für alle Schüler der Klasse oder null, solange Klasse oder Fach fehlen */
	const ergebnis = shallowRef<LehrerUnterrichtCreateResponse | null>(null);
	/** Die IDs der ausgewählten Schüler, vorausgewählt sind alle Schüler, für die der Unterricht anzulegen ist */
	const ausgewaehlt = ref<Set<number>>(new Set());
	const isLoading = ref<boolean>(false);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	const isValid = computed<boolean>(() => (klasse.value !== null) && !model.hatBlockierendeFehler() && (ausgewaehlt.value.size > 0));

	const klassenManager = new SelectManager<KlassenDaten>({
		options: klassen,
		optionDisplayText: k => k.kuerzel ?? "",
		selectionDisplayText: k => k.kuerzel ?? "",
	});

	const fachManager = new SelectManager<FachDaten>({
		options: computed(() => unterrichtsdaten.faecher),
		optionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
		selectionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
	});

	const kursartManager = new SelectManager<ZulaessigeKursart>({
		options: computed(() => (klasse.value === null) ? [] : unterrichtsdaten.getKursartenKlassenunterricht(klasse.value)),
		optionDisplayText: k => `${k.daten(unterrichtsdaten.schuljahr)?.kuerzel ?? ""} (${k.daten(unterrichtsdaten.schuljahr)?.text ?? ""})`,
		selectionDisplayText: k => k.daten(unterrichtsdaten.schuljahr)?.kuerzel ?? "",
	});

	onMounted(async () => {
		klassen.value = await unterrichtsdaten.loadKlassen();
	});

	watch(klasse, k => {
		model.kursart.value = (k === null) ? null : unterrichtsdaten.getKursartStandard(k);
	});

	watch([klasse, () => model.proxy.idFach], async ([k, idFach]) => {
		ergebnis.value = null;
		ausgewaehlt.value = new Set();
		if ((k === null) || (idFach < 0)) {
			return;
		}
		const nummer = ++pruefung;
		const idsSchueler = [...k.schueler].map(s => s.id);
		const result = await unterrichtsdaten.checkUnterricht(unterrichtsdaten.createUnterricht(idsSchueler, idFach, null, 0, null));
		if (nummer === pruefung) {
			ergebnis.value = result;
			ausgewaehlt.value = new Set(result.idsSchuelerAnzulegen);
		}
	});

	function getName(idSchueler: number): string {
		const schueler = [...(klasse.value?.schueler ?? [])].find(s => s.id === idSchueler);
		return (schueler === undefined) ? `#${idSchueler}` : `${schueler.nachname}, ${schueler.vorname}`;
	}

	function setSelected(idSchueler: number, value: boolean): void {
		const neu = new Set(ausgewaehlt.value);
		if (value) {
			neu.add(idSchueler);
		} else {
			neu.delete(idSchueler);
		}
		ausgewaehlt.value = neu;
	}

	async function create(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			const daten = model.proxy;
			await unterrichtsdaten.addUnterricht(unterrichtsdaten.createUnterricht([...ausgewaehlt.value], daten.idFach, daten.kursart, daten.wochenstunden, null));
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
