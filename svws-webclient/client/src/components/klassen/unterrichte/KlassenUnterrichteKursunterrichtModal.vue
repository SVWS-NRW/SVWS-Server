<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="big">
		<template #modalTitle>Kursunterricht für die Klasse {{ unterrichtsdaten.klasse.kuerzel }} anlegen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<svws-ui-radio-group v-if="unterrichtsdaten.hatKompetenzKurse" :row="true">
					<svws-ui-radio-option value="bestehend" v-model="modus" name="modus" label="Bestehender Kurs" />
					<svws-ui-radio-option value="neu" v-model="modus" name="modus" label="Neuer Kurs" />
				</svws-ui-radio-group>
				<svws-ui-input-wrapper v-if="modus === 'bestehend'" :grid="2">
					<ui-select label="Kurs" v-model="kursAuswahl" :manager="kursManager" :removable="false" required />
					<div v-if="kursAuswahl" class="flex items-center text-ui-secondary">
						{{ unterrichtsdaten.getKuerzelFach(kursAuswahl.idFach) }}, {{ kursAuswahl.kursartAllg }}, {{ kursAuswahl.wochenstunden }} Wochenstunden,
						Kursleitung {{ unterrichtsdaten.getKuerzelLehrer(kursAuswahl.idLehrer) || "—" }}
					</div>
				</svws-ui-input-wrapper>
				<template v-else>
					<svws-ui-input-wrapper :grid="2">
						<svws-ui-text-input placeholder="Kürzel" v-model="kursModel.proxy.kuerzel" :validation="() => kursModel.getFehler('kuerzel')" required :max-len="20" />
						<ui-select label="Fach" v-model="kursModel.fach.value" :manager="fachManager" :validation="() => kursModel.getFehler('idFach')"
							:removable="false" required />
						<ui-select label="Kursart" v-model="kursModel.kursartAllg.value" :manager="kursartManager" :validation="() => kursModel.getFehler('kursartAllg')"
							:removable="false" required />
						<svws-ui-input-number placeholder="Wochenstunden" v-model="kursModel.proxy.wochenstunden" :validation="() => kursModel.getFehler('wochenstunden')"
							:min="0" :max="40" required />
						<ui-select label="Kursleitung" v-model="kursleitung" :manager="lehrerManager" />
						<ui-select-multi label="Jahrgänge" v-model="kursModel.jahrgaenge.value" :manager="jahrgaengeManager" />
					</svws-ui-input-wrapper>
					<ui-card compact collapsible :is-open="false" title="Weitere Angaben zum Kurs">
						<svws-ui-input-wrapper :grid="2">
							<svws-ui-text-input placeholder="Zeugnisbezeichnung" v-model="kursModel.proxy.bezeichnungZeugnis"
								:validation="() => kursModel.getFehler('bezeichnungZeugnis')" :max-len="130" />
							<ui-select label="Fortschreibungsart" v-model="kursModel.fortschreibungsart.value" :manager="fortschreibungsartManager" :removable="false" />
							<ui-select-multi label="Schienen" v-model="kursModel.schienen.value" :manager="schienenManager" />
							<svws-ui-checkbox v-model="kursModel.proxy.istEpochalunterricht">Epochalunterricht</svws-ui-checkbox>
						</svws-ui-input-wrapper>
					</ui-card>
				</template>
				<div v-if="unterrichtsdaten.hinweisOberstufeKursunterricht !== undefined" class="flex gap-1 items-start text-ui-warning">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					<span>{{ unterrichtsdaten.hinweisOberstufeKursunterricht }}</span>
				</div>
				<div v-if="(modus === 'neu') || kursAuswahl" class="flex flex-col gap-2">
					<div class="flex gap-4 items-center">
						<div class="font-bold grow">Schüler der Klasse ({{ ausgewaehlt.size }} ausgewählt)</div>
						<svws-ui-button type="secondary" @click="selectAll">Alle auswählen</svws-ui-button>
						<svws-ui-button type="secondary" @click="ausgewaehlt = new Set()" :disabled="ausgewaehlt.size === 0">Keine</svws-ui-button>
					</div>
					<div class="grid grid-cols-2 gap-x-8 gap-y-1">
						<template v-for="s in schueler" :key="s.id">
							<span v-if="gesperrt.has(s.id)" class="text-ui-secondary" :title="gesperrt.get(s.id)?.erklaerung">{{ s.name }} – {{ gesperrt.get(s.id)?.text }}</span>
							<div v-else class="flex gap-2 items-center">
								<svws-ui-checkbox :model-value="ausgewaehlt.has(s.id)" @update:model-value="value => setSelected(s.id, value === true)">
									{{ s.name }}
								</svws-ui-checkbox>
								<span v-if="unterrichtsdaten.getHinweisStatus(s.id) !== null" class="text-ui-secondary" title="Der Status ist nicht Aktiv oder Extern">Status: {{ unterrichtsdaten.getHinweisStatus(s.id) }}</span>
								<span v-if="fachBelegtHinweis.has(s.id)" class="inline-flex gap-1 items-center text-ui-warning"
									title="Der Schüler hat das Fach bereits mit einer anderen Kursart oder in einem weiteren Kurs belegt, der Unterricht kann trotzdem angelegt werden">
									<span class="icon-sm i-ri-question-fill icon-ui-warning shrink-0" />
									Fach bereits belegt
								</span>
							</div>
						</template>
					</div>
				</div>
				<div v-if="(kursOhneZuordnung !== null) && !isLoading" class="flex gap-1 items-start text-ui-warning">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					<span>
						Der Kurs {{ kursOhneZuordnung.kuerzel }} wurde angelegt, die Schüler konnten ihm aber nicht zugeordnet werden. Die Zuordnung kann
						hier für den bestehenden Kurs erneut versucht werden.
					</span>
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

	import { KursDaten } from "@core/asd/data/kurse/KursDaten";
	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
	import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { KlassenUnterrichtKursNeuModelProxy } from "~/components/klassen/unterrichte/modelproxy/KlassenUnterrichtKursNeuModelProxy";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Gibt an, ob Unterricht zu einem bestehenden Kurs oder zu einem neuen Kurs angelegt wird */
	const modus = ref<"bestehend" | "neu">("bestehend");

	const kurse = shallowRef<KursDaten[]>([]);
	const kursAuswahl = shallowRef<KursDaten | null | undefined>(null);

	/** Die Eingaben für einen neuen Kurs, vorbelegt mit dem Jahrgang der Klasse */
	const kursModel = new KlassenUnterrichtKursNeuModelProxy(() => createKursDaten(), () => kurse.value);

	/** Das Ergebnis der Prüfung oder null */
	const ergebnis = shallowRef<LehrerUnterrichtCreateResponse | null>(null);
	/** Die IDs der ausgewählten Schüler, zu Beginn ist niemand ausgewählt */
	const ausgewaehlt = ref<Set<number>>(new Set());
	const isLoading = ref<boolean>(false);
	/** Der neu angelegte Kurs, falls ihm die Schüler danach nicht zugeordnet werden konnten, sonst null */
	const kursOhneZuordnung = shallowRef<KursDaten | null>(null);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	const schueler = computed<{ id: number, name: string }[]>(() => unterrichtsdaten.getSchuelerNames(unterrichtsdaten.schueler.map(s => s.id)));

	/** Die Schüler, die nicht ausgewählt werden können, da sie den Unterricht oder das Fach schon haben, mit der Begründung */
	const gesperrt = computed<Map<number, { text: string, erklaerung: string }>>(() => {
		const result = new Map<number, { text: string, erklaerung: string }>();
		for (const id of ergebnis.value?.idsSchuelerFachBelegt ?? []) {
			result.set(id, { text: "Fach bereits belegt",
				erklaerung: "Der Schüler hat das Fach bereits mit der gleichen allgemeinen Kursart oder in der Oberstufe mit einer Kursart der Laufbahn belegt" });
		}
		for (const id of ergebnis.value?.idsSchuelerVorhanden ?? []) {
			result.set(id, { text: "bereits im Kurs", erklaerung: "Der Schüler hat bereits Leistungsdaten zu diesem Kurs" });
		}
		return result;
	});

	/** Die IDs der Schüler, die das Fach bereits belegt haben, für die der Kursunterricht aber mit einem Hinweis angelegt werden kann */
	const fachBelegtHinweis = computed<Set<number>>(() => new Set(ergebnis.value?.idsSchuelerFachBelegtHinweis ?? []));

	const isValid = computed<boolean>(() => {
		if (modus.value === "neu") {
			return !kursModel.hatBlockierendeFehler();
		}
		return (ergebnis.value !== null) && (ausgewaehlt.value.size > 0);
	});

	const kursleitung = computed<LehrerListeEintrag | null | undefined>({
		get: () => unterrichtsdaten.getLehrkraft(kursModel.proxy.idLehrer),
		set: (value) => kursModel.proxy.idLehrer = value?.id ?? null,
	});

	const kursManager = new SelectManager<KursDaten>({
		options: computed(() => kurse.value.filter(k => unterrichtsdaten.isKursForKlasse(k))),
		optionDisplayText: k => unterrichtsdaten.getTextKurs(k),
		selectionDisplayText: k => unterrichtsdaten.getTextKurs(k),
	});

	const fachManager = new SelectManager<FachDaten>({
		options: computed(() => unterrichtsdaten.faecher),
		optionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
		selectionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
	});

	const kursartManager = new SelectManager<string>({
		options: computed(() => [...unterrichtsdaten.kursartenKurs.keys()]),
		optionDisplayText: k => `${k} (${unterrichtsdaten.kursartenKurs.get(k) ?? "???"})`,
		selectionDisplayText: k => `${k} (${unterrichtsdaten.kursartenKurs.get(k) ?? "???"})`,
	});

	const lehrerManager = new SelectManager<LehrerListeEintrag>({
		options: computed(() => unterrichtsdaten.lehrkraefte),
		sort: "alphabetical",
		optionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
		selectionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
	});

	const jahrgaengeManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => unterrichtsdaten.jahrgaenge),
		optionDisplayText: j => j.kuerzel ?? "",
		selectionDisplayText: j => j.kuerzel ?? "",
	});

	const fortschreibungsartManager = new SelectManager<KursFortschreibungsart>({
		options: KursFortschreibungsart.values(),
		optionDisplayText: f => f.beschreibung,
		selectionDisplayText: f => f.beschreibung,
	});

	const schienenManager = new SelectManager<number>({
		options: Array.from({ length: 40 }, (_, i) => i + 1),
		optionDisplayText: i => `Schiene ${i}`,
		selectionDisplayText: i => `Schiene ${i}`,
		sort: (a, b) => a - b,
	});

	onMounted(async () => {
		kurse.value = await unterrichtsdaten.loadKurse();
	});

	// Ein Wechsel zwischen bestehendem und neuem Kurs setzt die Auswahl der Schüler zurück, außer nach dem Anlegen des neuen Kurses
	watch(modus, () => {
		if (!isLoading.value) {
			ausgewaehlt.value = new Set();
			kursOhneZuordnung.value = null;
		}
	});

	// Prüft für einen bestehenden Kurs bzw. für Fach und Kursart eines neuen Kurses, welche Schüler den Unterricht oder das Fach schon haben
	watch([modus, kursAuswahl, () => kursModel.proxy.idFach, () => kursModel.proxy.kursartAllg], async () => {
		const nummer = ++pruefung;
		ergebnis.value = null;
		const idsSchueler = unterrichtsdaten.schueler.map(s => s.id);
		let request = null;
		if (modus.value === "neu") {
			if (kursModel.proxy.idFach > 0) {
				request = unterrichtsdaten.createPruefungNeuerKurs(idsSchueler, kursModel.proxy.idFach, kursModel.kursartAllg.value);
			}
		} else if ((kursAuswahl.value !== null) && (kursAuswahl.value !== undefined)) {
			request = unterrichtsdaten.createKursunterricht(idsSchueler, kursAuswahl.value);
		}
		if (request === null) {
			return;
		}
		const result = await unterrichtsdaten.checkUnterricht(request);
		if (nummer === pruefung) {
			ergebnis.value = result;
			ausgewaehlt.value = new Set([...ausgewaehlt.value].filter(id => !gesperrt.value.has(id)));
		}
	});

	function createKursDaten(): KursDaten {
		const daten = Object.assign(new KursDaten(), { wochenstunden: 0 });
		const idJahrgang = unterrichtsdaten.klasse.idJahrgang;
		if (idJahrgang !== null) {
			daten.idJahrgaenge.add(idJahrgang);
		}
		return daten;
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

	function selectAll(): void {
		ausgewaehlt.value = new Set(schueler.value.map(s => s.id).filter(id => !gesperrt.value.has(id)));
	}

	/**
	 * Legt bei einem neuen Kurs zuerst den Kurs an und wechselt dann zu diesem als bestehendem Kurs. Schlägt danach das Anlegen des
	 * Unterrichts fehl, so kann es für den bestehenden Kurs wiederholt werden, ohne den Kurs erneut anzulegen.
	 */
	async function create(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			let zielkurs = kursAuswahl.value ?? null;
			const idsSchueler = [...ausgewaehlt.value];
			if (modus.value === "neu") {
				const { kuerzel, idFach, idLehrer, kursartAllg, wochenstunden, idJahrgaenge, bezeichnungZeugnis, idKursFortschreibungsart, schienen,
					istEpochalunterricht } = kursModel.proxy;
				zielkurs = await unterrichtsdaten.addKurs({ kuerzel, idFach, idLehrer, kursartAllg, wochenstunden, idJahrgaenge, bezeichnungZeugnis,
					idKursFortschreibungsart, schienen, istEpochalunterricht });
				kurse.value = [...kurse.value, zielkurs];
				kursAuswahl.value = zielkurs;
				modus.value = "bestehend";
				if (idsSchueler.length > 0) {
					kursOhneZuordnung.value = zielkurs;
				}
			}
			if ((zielkurs !== null) && (idsSchueler.length > 0)) {
				await unterrichtsdaten.addUnterricht(unterrichtsdaten.createKursunterricht(idsSchueler, zielkurs));
				kursOhneZuordnung.value = null;
			}
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
