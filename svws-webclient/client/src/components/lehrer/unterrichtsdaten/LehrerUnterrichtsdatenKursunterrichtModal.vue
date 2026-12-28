<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="big">
		<template #modalTitle>Kursunterricht anlegen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left">
				<svws-ui-radio-group v-if="unterrichtsdaten.hatKompetenzKursCreate" :row="true">
					<svws-ui-radio-option value="bestehend" v-model="modusAuswahl" name="modus" label="Bestehender Kurs" />
					<svws-ui-radio-option value="neu" v-model="modusAuswahl" name="modus" label="Neuer Kurs mit der Lehrkraft als Kursleitung" />
				</svws-ui-radio-group>
				<svws-ui-input-wrapper v-if="modus === 'bestehend'" :grid="2">
					<ui-select label="Kurs" v-model="kurs" :manager="kursManager" :removable="false" required />
					<div v-if="kurs !== null" class="flex items-center text-ui-secondary">
						{{ unterrichtsdaten.getKuerzelFach(kurs.idFach) }}, {{ kurs.kursartAllg }}, {{ kurs.wochenstunden }} Wochenstunden,
						Kursleitung {{ unterrichtsdaten.getKuerzelLehrer(kurs.idLehrer) || "—" }}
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
				<div v-if="istOberstufe" class="flex gap-1 items-start text-ui-warning">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					<span>Der Kurs gehört zur gymnasialen Oberstufe. Dort werden die Kurszuordnungen in der Regel über die Kursplanung vorgenommen.</span>
				</div>
				<div v-if="(modus === 'neu') || (kurs !== null)" class="flex flex-col gap-2">
					<div class="flex gap-4 items-end">
						<ui-select-multi label="Klassen" v-model="filterKlassen" :manager="klassenManager" class="grow" />
						<svws-ui-button type="secondary" @click="selectAllVisible">Alle angezeigten auswählen</svws-ui-button>
						<svws-ui-button type="secondary" @click="ausgewaehlt = new Set()" :disabled="ausgewaehlt.size === 0">Keine</svws-ui-button>
					</div>
					<div class="font-bold">Schüler ({{ ausgewaehlt.size }} ausgewählt)</div>
					<div class="grid grid-cols-2 gap-x-8 gap-y-1 max-h-96 overflow-y-auto">
						<template v-for="s in angezeigteSchueler" :key="s.id">
							<span v-if="vorhanden.has(s.id)" class="text-ui-secondary" title="Der Schüler hat bereits Leistungsdaten zu diesem Kurs">
								{{ getName(s) }} – bereits im Kurs
							</span>
							<span v-else-if="fachBelegt.has(s.id)" class="text-ui-secondary"
								title="Der Schüler hat das Fach bereits mit der gleichen allgemeinen Kursart oder in der Oberstufe mit einer Kursart der Laufbahn belegt">
								{{ getName(s) }} – Fach bereits belegt
							</span>
							<div v-else class="flex gap-2 items-center">
								<svws-ui-checkbox :model-value="ausgewaehlt.has(s.id)" @update:model-value="value => setSelected(s.id, value === true)">
									{{ getName(s) }}
								</svws-ui-checkbox>
								<span v-if="unterrichtsdaten.getHinweisStatus(s.status) !== null" class="text-ui-secondary" title="Der Status ist nicht Aktiv oder Extern">Status: {{ unterrichtsdaten.getHinweisStatus(s.status) }}</span>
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
				<div v-if="(ergebnis !== null) && !ergebnis.idsSchuelerOhneLernabschnitt.isEmpty()" class="flex flex-col gap-1 text-ui-warning">
					<div class="flex gap-1 items-center font-bold">
						<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
						Ohne Lernabschnitt im Schuljahresabschnitt ({{ ergebnis.idsSchuelerOhneLernabschnitt.size() }})
					</div>
					<div v-for="id in ohneLernabschnitt" :key="id">{{ getNameById(id) }}</div>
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
	import { KursDaten } from "@core/asd/data/kurse/KursDaten";
	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
	import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
	import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
	import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { LehrerUnterrichtCreateModelProxy } from "~/components/lehrer/unterrichtsdaten/modelproxy/LehrerUnterrichtCreateModelProxy";
	import { LehrerUnterrichtKursNeuModelProxy } from "~/components/lehrer/unterrichtsdaten/modelproxy/LehrerUnterrichtKursNeuModelProxy";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

	/** Gibt an, ob Unterricht zu einem bestehenden Kurs oder zu einem neuen Kurs angelegt wird */
	const modus = ref<"bestehend" | "neu">("bestehend");

	const kurse = shallowRef<KursDaten[]>([]);
	const klassen = shallowRef<KlassenDaten[]>([]);
	const schueler = shallowRef<SchuelerListeEintrag[]>([]);
	const kurs = shallowRef<KursDaten | null>(null);

	/** Die Eingaben für den Unterricht zu einem bestehenden Kurs */
	const model = new LehrerUnterrichtCreateModelProxy(() => new LehrerUnterrichtCreateRequest(), () => unterrichtsdaten.schuljahr);
	/** Die Eingaben für einen neuen Kurs */
	const kursModel = new LehrerUnterrichtKursNeuModelProxy(() => Object.assign(new KursDaten(), { wochenstunden: 0 }), () => kurse.value);

	/** Das Ergebnis der Prüfung bzw. des Anlegens oder null */
	const ergebnis = shallowRef<LehrerUnterrichtCreateResponse | null>(null);
	/** Die IDs der Schüler, die bereits Leistungsdaten zu dem bestehenden Kurs haben */
	const vorhanden = computed<Set<number>>(() => new Set(((ergebnis.value === null) || (modus.value === "neu")) ? [] : ergebnis.value.idsSchuelerVorhanden));
	/** Die IDs der Schüler, die das Fach bereits so belegt haben, dass der Kursunterricht nicht zusätzlich angelegt werden kann */
	const fachBelegt = computed<Set<number>>(() => new Set((ergebnis.value === null) ? [] : ergebnis.value.idsSchuelerFachBelegt));
	/** Die IDs der Schüler, die das Fach bereits belegt haben, für die der Kursunterricht aber mit einem Hinweis angelegt werden kann */
	const fachBelegtHinweis = computed<Set<number>>(() => new Set((ergebnis.value === null) ? [] : ergebnis.value.idsSchuelerFachBelegtHinweis));
	/** Die IDs der Schüler ohne Lernabschnitt im Schuljahresabschnitt, nach Namen sortiert */
	const ohneLernabschnitt = computed<number[]>(() => (ergebnis.value === null) ? []
		: unterrichtsdaten.sortSchuelerIds(ergebnis.value.idsSchuelerOhneLernabschnitt, schueler.value));
	/** Die IDs der ausgewählten Schüler, zu Beginn ist niemand ausgewählt */
	const ausgewaehlt = ref<Set<number>>(new Set());
	/** Die Klassen, auf welche die angezeigten Schüler eingeschränkt werden; ohne Auswahl werden alle angezeigt */
	const filterKlassen = shallowRef<Iterable<KlassenDaten> | null>(null);
	const isLoading = ref<boolean>(false);
	/** Der neu angelegte Kurs, falls ihm die Schüler danach nicht zugeordnet werden konnten, sonst null */
	const kursOhneZuordnung = shallowRef<KursDaten | null>(null);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	/** Die IDs der Jahrgänge des Kurses, nach denen die Schüler gefiltert werden */
	const idsJahrgaenge = computed<number[]>(() => (modus.value === "neu") ? kursModel.jahrgaenge.value.map(j => j.id) : [...(kurs.value?.idJahrgaenge ?? [])]);

	const istOberstufe = computed<boolean>(() => idsJahrgaenge.value.some(id => unterrichtsdaten.istOberstufe(id)));

	/** Die Schüler der Jahrgänge des Kurses */
	const kandidaten = computed<SchuelerListeEintrag[]>(() => unterrichtsdaten.getSchuelerFuerJahrgaenge(schueler.value, idsJahrgaenge.value));

	const angezeigteSchueler = computed<SchuelerListeEintrag[]>(() => {
		const ids = new Set([...(filterKlassen.value ?? [])].map(k => k.id));
		return (ids.size === 0) ? kandidaten.value : kandidaten.value.filter(s => ids.has(s.idKlasse));
	});

	const isValid = computed<boolean>(() => {
		if (modus.value === "neu") {
			return !kursModel.hatBlockierendeFehler();
		}
		return (kurs.value !== null) && !model.hatBlockierendeFehler() && (ausgewaehlt.value.size > 0);
	});

	const kursManager = new SelectManager<KursDaten>({
		options: kurse,
		optionDisplayText: k => unterrichtsdaten.getTextKurs(k),
		selectionDisplayText: k => unterrichtsdaten.getTextKurs(k),
	});

	const fachManager = new SelectManager<FachDaten>({
		options: computed(() => unterrichtsdaten.faecher),
		optionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
		selectionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
	});

	const kursarten = computed<Map<string, string>>(() => unterrichtsdaten.getKursartenKurs());

	const kursartManager = new SelectManager<string>({
		options: computed(() => [...kursarten.value.keys()]),
		optionDisplayText: k => `${k} (${kursarten.value.get(k) ?? "???"})`,
		selectionDisplayText: k => `${k} (${kursarten.value.get(k) ?? "???"})`,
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

	const jahrgaengeManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => unterrichtsdaten.jahrgaenge),
		optionDisplayText: j => j.kuerzel ?? "",
		selectionDisplayText: j => j.kuerzel ?? "",
	});

	const klassenManager = new SelectManager<KlassenDaten>({
		options: computed(() => {
			const idsKlassen = new Set(kandidaten.value.map(s => s.idKlasse));
			return klassen.value.filter(k => idsKlassen.has(k.id));
		}),
		optionDisplayText: k => k.kuerzel ?? "",
		selectionDisplayText: k => k.kuerzel ?? "",
	});

	onMounted(async () => {
		[kurse.value, klassen.value, schueler.value] = await Promise.all([unterrichtsdaten.loadKurse(), unterrichtsdaten.loadKlassen(), unterrichtsdaten.loadSchueler()]);
	});

	/** Der Modus für die Auswahl durch den Benutzer: Ein Wechsel setzt die Auswahl der Schüler zurück */
	const modusAuswahl = computed<"bestehend" | "neu">({
		get: () => modus.value,
		set: (value) => {
			modus.value = value;
			ausgewaehlt.value = new Set();
			filterKlassen.value = null;
			ergebnis.value = null;
			kursOhneZuordnung.value = null;
		},
	});

	// Prüft für einen bestehenden Kurs bzw. für Fach und Kursart eines neuen Kurses, welche Schüler den Unterricht oder das Fach schon haben
	watch([modus, kurs, kursModel.fach, kursModel.kursartAllg, kandidaten], async ([m, k, fach, kursartAllg, liste]) => {
		const nummer = ++pruefung;
		model.setKurs(k);
		ergebnis.value = null;
		const idFach = (m === "neu") ? (fach?.id ?? null) : (k?.idFach ?? null);
		if ((idFach === null) || (liste.length === 0)) {
			return;
		}
		const idsSchueler = liste.map(s => s.id);
		const result = await unterrichtsdaten.checkUnterricht((m === "neu") ? unterrichtsdaten.createPruefungNeuerKurs(idsSchueler, idFach, kursartAllg)
			: unterrichtsdaten.createUnterricht(idsSchueler, idFach, null, 0, k?.id ?? null));
		if (nummer === pruefung) {
			ergebnis.value = result;
			ausgewaehlt.value = new Set([...ausgewaehlt.value].filter(id => !istGesperrt(id)));
		}
	});

	/** Gibt an, ob der Schüler nicht ausgewählt werden kann, da er den Unterricht oder das Fach schon hat */
	function istGesperrt(idSchueler: number): boolean {
		return vorhanden.value.has(idSchueler) || fachBelegt.value.has(idSchueler);
	}

	function getName(s: SchuelerListeEintrag): string {
		const kuerzelKlasse = klassen.value.find(k => k.id === s.idKlasse)?.kuerzel ?? "";
		return `${s.nachname}, ${s.vorname}` + ((kuerzelKlasse === "") ? "" : ` (${kuerzelKlasse})`);
	}

	function getNameById(idSchueler: number): string {
		const s = schueler.value.find(e => e.id === idSchueler);
		return (s === undefined) ? `#${idSchueler}` : getName(s);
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

	function selectAllVisible(): void {
		const neu = new Set(ausgewaehlt.value);
		for (const s of angezeigteSchueler.value) {
			if (!istGesperrt(s.id)) {
				neu.add(s.id);
			}
		}
		ausgewaehlt.value = neu;
	}

	/**
	 * Legt bei einem neuen Kurs zuerst den Kurs an und wechselt dann zu diesem als bestehendem Kurs. Schlägt danach das
	 * Anlegen des Unterrichts fehl, so kann es für den bestehenden Kurs wiederholt werden, ohne den Kurs erneut anzulegen.
	 */
	async function create(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			let zielkurs = kurs.value;
			if (modus.value === "neu") {
				const { kuerzel, idFach, kursartAllg, wochenstunden, idJahrgaenge, bezeichnungZeugnis, idKursFortschreibungsart, schienen,
					istEpochalunterricht } = kursModel.proxy;
				const neuerKurs = await unterrichtsdaten.addKurs({ kuerzel, idFach, kursartAllg, wochenstunden, idJahrgaenge, bezeichnungZeugnis,
					idKursFortschreibungsart, schienen, istEpochalunterricht });
				kurse.value = await unterrichtsdaten.loadKurse();
				modus.value = "bestehend";
				zielkurs = kurse.value.find(k => k.id === neuerKurs.id) ?? neuerKurs;
				kurs.value = zielkurs;
				if (ausgewaehlt.value.size === 0) {
					await unterrichtsdaten.reload();
					emit('update:show', false);
					return;
				}
				kursOhneZuordnung.value = zielkurs;
			}
			if (zielkurs === null) {
				return;
			}
			try {
				ergebnis.value = await unterrichtsdaten.addUnterricht(unterrichtsdaten.createUnterricht([...ausgewaehlt.value], zielkurs.idFach, null,
					zielkurs.wochenstunden, zielkurs.id));
			} catch (e) {
				// Der Kurs bleibt bestehen, daher werden die Unterrichtsdaten trotzdem neu geladen
				if (kursOhneZuordnung.value !== null) {
					await unterrichtsdaten.reload();
				}
				throw e;
			}
			kursOhneZuordnung.value = null;
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
