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
						:removable="!unterrichtsdaten.istKursartErforderlich" :required="unterrichtsdaten.istKursartErforderlich" :disabled="klasse === null" />
					<svws-ui-input-number placeholder="Wochenstunden" v-model="model.proxy.wochenstunden" :validation="() => model.getFehler('wochenstunden')"
						:min="0" :max="40" required />
				</svws-ui-input-wrapper>
				<div v-if="(klasse !== null) && unterrichtsdaten.istOberstufe(klasse.idJahrgang)" class="flex gap-1 items-start text-ui-warning">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					<span>Die Klasse gehört zur gymnasialen Oberstufe. Dort werden die Leistungsdaten in der Regel über die Laufbahn- und Kursplanung angelegt.</span>
				</div>
				<div v-if="ergebnis !== null" class="flex flex-col gap-4">
					<div class="flex flex-col gap-1">
						<div class="font-bold">Anzulegen ({{ ausgewaehlt.size }} von {{ ergebnis.idsSchuelerAnzulegen.size() }})</div>
						<div v-if="ergebnis.idsSchuelerAnzulegen.isEmpty()" class="text-ui-secondary">Für keinen Schüler der Klasse ist der Unterricht noch anzulegen.</div>
						<div v-for="id in sortiert.anzulegen" :key="id" class="flex gap-2 items-center">
							<svws-ui-checkbox :model-value="ausgewaehlt.has(id)" @update:model-value="value => setSelected(id, value === true)">
								{{ getName(id) }}
							</svws-ui-checkbox>
							<span v-if="getHinweisStatus(id) !== null" class="text-ui-secondary" title="Der Status ist nicht Aktiv oder Extern">Status: {{ getHinweisStatus(id) }}</span>
							<span v-if="fachBelegtHinweis.has(id)" class="inline-flex gap-1 items-center text-ui-warning"
								title="Der Schüler hat das Fach bereits mit einer anderen Kursart oder in einem Kurs belegt, der Unterricht kann trotzdem angelegt werden">
								<span class="icon-sm i-ri-question-fill icon-ui-warning shrink-0" />
								Fach bereits belegt
							</span>
						</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerVorhanden.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold">Bereits vorhanden, das Fach ist ohne Kurs mit dieser Kursart belegt ({{ ergebnis.idsSchuelerVorhanden.size() }})</div>
						<div v-for="id in sortiert.vorhanden" :key="id">{{ getName(id) }}</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerFachBelegt.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold"
							title="Das Fach ist in einem Kurs mit der gleichen allgemeinen Kursart oder in der Oberstufe mit einer Kursart der Laufbahn belegt">
							Nicht möglich, das Fach ist in einem Kurs bereits belegt ({{ ergebnis.idsSchuelerFachBelegt.size() }})
						</div>
						<div v-for="id in sortiert.fachBelegt" :key="id">{{ getName(id) }}</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerOhneLernabschnitt.isEmpty()" class="flex flex-col gap-1 text-ui-warning">
						<div class="flex gap-1 items-center font-bold">
							<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
							Ohne Lernabschnitt im Schuljahresabschnitt ({{ ergebnis.idsSchuelerOhneLernabschnitt.size() }})
						</div>
						<div v-for="id in sortiert.ohneLernabschnitt" :key="id">{{ getName(id) }}</div>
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
	import type { List } from "@core/java/util/List";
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

	const model = new LehrerUnterrichtCreateModelProxy(() => new LehrerUnterrichtCreateRequest(), () => unterrichtsdaten.schuljahr,
		unterrichtsdaten.istKursartErforderlich);

	const klassen = shallowRef<KlassenDaten[]>([]);
	const klasse = shallowRef<KlassenDaten | null>(null);

	/** Das Ergebnis der Prüfung für alle Schüler der Klasse oder null, solange Klasse oder Fach fehlen */
	const ergebnis = shallowRef<LehrerUnterrichtCreateResponse | null>(null);
	/** Die IDs der Schüler, die das Fach bereits belegt haben, für die der Unterricht aber mit einem Hinweis angelegt werden kann */
	const fachBelegtHinweis = computed<Set<number>>(() => new Set((ergebnis.value === null) ? [] : ergebnis.value.idsSchuelerFachBelegtHinweis));
	/** Die IDs der ausgewählten Schüler, vorausgewählt sind die aktiven und externen Schüler, die das Fach noch nicht belegt haben */
	const ausgewaehlt = ref<Set<number>>(new Set());
	/** Die IDs der Schüler aus dem Ergebnis der Prüfung, jeweils nach den Namen der Schüler der Klasse sortiert */
	const sortiert = computed<Record<"anzulegen" | "vorhanden" | "fachBelegt" | "ohneLernabschnitt", number[]>>(() => {
		const e = ergebnis.value;
		const schueler = klasse.value?.schueler ?? [];
		const sort = (ids: List<number> | undefined) => (ids === undefined) ? [] : unterrichtsdaten.sortSchuelerIds(ids, schueler);
		return { anzulegen: sort(e?.idsSchuelerAnzulegen), vorhanden: sort(e?.idsSchuelerVorhanden), fachBelegt: sort(e?.idsSchuelerFachBelegt),
			ohneLernabschnitt: sort(e?.idsSchuelerOhneLernabschnitt) };
	});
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

	// Prüft für Klasse, Fach und Kursart, welche Schüler den Unterricht oder das Fach schon haben
	watch([klasse, () => model.proxy.idFach, () => model.proxy.kursart], async ([k, idFach, kursart]) => {
		ergebnis.value = null;
		ausgewaehlt.value = new Set();
		if ((k === null) || (idFach < 0)) {
			return;
		}
		const nummer = ++pruefung;
		const idsSchueler = [...k.schueler].map(s => s.id);
		const result = await unterrichtsdaten.checkUnterricht(unterrichtsdaten.createUnterricht(idsSchueler, idFach, kursart, 0, null));
		if (nummer === pruefung) {
			ergebnis.value = result;
			ausgewaehlt.value = new Set(unterrichtsdaten.getVorauswahlKlassenunterricht(result, k.schueler));
		}
	});

	function getName(idSchueler: number): string {
		const schueler = [...(klasse.value?.schueler ?? [])].find(s => s.id === idSchueler);
		return (schueler === undefined) ? `#${idSchueler}` : `${schueler.nachname}, ${schueler.vorname}`;
	}

	function getHinweisStatus(idSchueler: number): string | null {
		const schueler = [...(klasse.value?.schueler ?? [])].find(s => s.id === idSchueler);
		return (schueler === undefined) ? null : unterrichtsdaten.getHinweisStatus(schueler.status);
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
