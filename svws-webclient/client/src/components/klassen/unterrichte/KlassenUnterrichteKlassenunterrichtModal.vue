<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>Klassenunterricht der Klasse {{ unterrichtsdaten.klasse.kuerzel }} anlegen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Fach" v-model="model.fach.value" :manager="fachManager" :validation="() => model.getFehler('idFach')"
						:removable="false" required />
					<ui-select label="Kursart" v-model="model.kursart.value" :manager="kursartManager" :validation="() => model.getFehler('kursart')"
						:removable="!unterrichtsdaten.istKursartErforderlich" :required="unterrichtsdaten.istKursartErforderlich" />
					<ui-select label="Lehrkraft" v-model="lehrkraft" :manager="lehrerManager" />
					<svws-ui-input-number placeholder="Wochenstunden" v-model="model.proxy.wochenstunden" :validation="() => model.getFehler('wochenstunden')"
						:min="0" :max="40" required />
				</svws-ui-input-wrapper>
				<div v-if="unterrichtsdaten.hinweisOberstufeKlassenunterricht !== undefined" class="flex gap-1 items-start text-ui-warning">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					<span>{{ unterrichtsdaten.hinweisOberstufeKlassenunterricht }}</span>
				</div>
				<div v-if="ergebnis !== null" class="flex flex-col gap-4">
					<div class="flex flex-col gap-1">
						<div class="font-bold">Anzulegen ({{ ausgewaehlt.size }} von {{ ergebnis.idsSchuelerAnzulegen.size() }})</div>
						<div v-if="ergebnis.idsSchuelerAnzulegen.isEmpty()" class="text-ui-secondary">Für keinen Schüler der Klasse ist der Unterricht noch anzulegen.</div>
						<div v-for="s in namen.anzulegen" :key="s.id" class="flex gap-2 items-center">
							<svws-ui-checkbox :model-value="ausgewaehlt.has(s.id)" @update:model-value="value => setSelected(s.id, value === true)">
								{{ s.name }}
							</svws-ui-checkbox>
							<span v-if="unterrichtsdaten.getHinweisStatus(s.id) !== null" class="text-ui-secondary" title="Der Status ist nicht Aktiv oder Extern">Status: {{ unterrichtsdaten.getHinweisStatus(s.id) }}</span>
							<span v-if="fachBelegtHinweis.has(s.id)" class="inline-flex gap-1 items-center text-ui-warning"
								title="Der Schüler hat das Fach bereits mit einer anderen Kursart oder in einem Kurs belegt, der Unterricht kann trotzdem angelegt werden">
								<span class="icon-sm i-ri-question-fill icon-ui-warning shrink-0" />
								Fach bereits belegt
							</span>
						</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerVorhanden.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold">Bereits vorhanden, das Fach ist ohne Kurs mit dieser Kursart belegt ({{ ergebnis.idsSchuelerVorhanden.size() }})</div>
						<div v-for="s in namen.vorhanden" :key="s.id">{{ s.name }}</div>
					</div>
					<div v-if="!ergebnis.idsSchuelerFachBelegt.isEmpty()" class="flex flex-col gap-1 text-ui-secondary">
						<div class="font-bold"
							title="Das Fach ist in einem Kurs mit der gleichen allgemeinen Kursart oder in der Oberstufe mit einer Kursart der Laufbahn belegt">
							Nicht möglich, das Fach ist in einem Kurs bereits belegt ({{ ergebnis.idsSchuelerFachBelegt.size() }})
						</div>
						<div v-for="s in namen.fachBelegt" :key="s.id">{{ s.name }}</div>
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

	import { computed, ref, shallowRef, watch } from "vue";

	import type { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { KlassenUnterrichtCreateModelProxy } from "~/components/klassen/unterrichte/modelproxy/KlassenUnterrichtCreateModelProxy";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	const model = new KlassenUnterrichtCreateModelProxy(() => unterrichtsdaten.createKlassenunterricht([], -1,
		unterrichtsdaten.kursartStandard?.daten(unterrichtsdaten.schuljahr)?.kuerzel ?? null, null, 0), () => unterrichtsdaten.schuljahr, unterrichtsdaten.istKursartErforderlich);

	/** Das Ergebnis der Prüfung für alle Schüler der Klasse oder null, solange das Fach fehlt */
	const ergebnis = shallowRef<LehrerUnterrichtCreateResponse | null>(null);
	/** Die Namen der Schüler zu dem Ergebnis der Prüfung */
	const namen = computed(() => ({
		anzulegen: unterrichtsdaten.getSchuelerNames(ergebnis.value?.idsSchuelerAnzulegen ?? []),
		vorhanden: unterrichtsdaten.getSchuelerNames(ergebnis.value?.idsSchuelerVorhanden ?? []),
		fachBelegt: unterrichtsdaten.getSchuelerNames(ergebnis.value?.idsSchuelerFachBelegt ?? []),
	}));
	/** Die IDs der Schüler, die das Fach bereits belegt haben, für die der Unterricht aber mit einem Hinweis angelegt werden kann */
	const fachBelegtHinweis = computed<Set<number>>(() => new Set((ergebnis.value === null) ? [] : ergebnis.value.idsSchuelerFachBelegtHinweis));
	/** Die IDs der ausgewählten Schüler, vorausgewählt sind die aktiven und externen Schüler, die das Fach noch nicht belegt haben */
	const ausgewaehlt = ref<Set<number>>(new Set());
	const isLoading = ref<boolean>(false);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	const isValid = computed<boolean>(() => !model.hatBlockierendeFehler() && (ausgewaehlt.value.size > 0));

	const lehrkraft = computed<LehrerListeEintrag | null | undefined>({
		get: () => unterrichtsdaten.getLehrkraft(model.proxy.idLehrer),
		set: (value) => model.proxy.idLehrer = value?.id ?? null,
	});

	const fachManager = new SelectManager<FachDaten>({
		options: computed(() => unterrichtsdaten.faecher),
		optionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
		selectionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
	});

	const kursartManager = new SelectManager<ZulaessigeKursart>({
		options: computed(() => unterrichtsdaten.kursartenKlassenunterricht),
		optionDisplayText: k => `${k.daten(unterrichtsdaten.schuljahr)?.kuerzel ?? ""} (${k.daten(unterrichtsdaten.schuljahr)?.text ?? ""})`,
		selectionDisplayText: k => k.daten(unterrichtsdaten.schuljahr)?.kuerzel ?? "",
	});

	const lehrerManager = new SelectManager<LehrerListeEintrag>({
		options: computed(() => unterrichtsdaten.lehrkraefte),
		sort: "alphabetical",
		optionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
		selectionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
	});

	// Prüft für Fach und Kursart, welche Schüler den Unterricht oder das Fach schon haben
	watch([() => model.proxy.idFach, () => model.proxy.kursart], async ([idFach, kursart]) => {
		const nummer = ++pruefung;
		ergebnis.value = null;
		ausgewaehlt.value = new Set();
		if (idFach < 0) {
			return;
		}
		const idsSchueler = unterrichtsdaten.schueler.map(s => s.id);
		const result = await unterrichtsdaten.checkUnterricht(unterrichtsdaten.createKlassenunterricht(idsSchueler, idFach, kursart, null, 0));
		if (nummer === pruefung) {
			ergebnis.value = result;
			ausgewaehlt.value = new Set(unterrichtsdaten.getVorauswahlKlassenunterricht(result));
		}
	});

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
			const { idFach, kursart, idLehrer, wochenstunden } = model.proxy;
			await unterrichtsdaten.addUnterricht(unterrichtsdaten.createKlassenunterricht([...ausgewaehlt.value], idFach, kursart, idLehrer, wochenstunden));
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
