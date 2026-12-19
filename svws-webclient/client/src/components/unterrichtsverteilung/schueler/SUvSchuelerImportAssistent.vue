<template>
	<section class="flex min-h-0 min-w-0 flex-1 flex-col gap-4" aria-labelledby="schuelerimport-titel">
		<header class="shrink-0 space-y-3 border-b border-ui pb-4">
			<div>
				<h2 id="schuelerimport-titel" ref="titel" tabindex="-1" class="text-xl font-semibold">Schüler prüfen und synchronisieren</h2>
				<p class="text-sm text-ui-secondary" aria-live="polite">
					{{ vorschau === null ? "1 von 2 · Quelle und Einstellungen" : "2 von 2 · Prüfen und synchronisieren" }}
				</p>
			</div>
			<div class="grid max-w-3xl grid-cols-1 gap-4 rounded-md bg-ui-neutral p-3 sm:grid-cols-2">
				<div class="min-w-0">
					<p class="text-sm text-ui-secondary">Ziel-UV-Planungsabschnitt</p>
					<p class="font-medium">{{ zielplanText }}</p>
					<p v-if="zielabschnitt" class="text-sm text-ui-secondary">Zielabschnitt für Klassen: {{ abschnittText(zielabschnitt) }}</p>
					<p v-else role="alert">Kein passender Zielabschnitt vorhanden.</p>
				</div>
				<div v-if="vorschau === null" class="min-w-0">
					<ui-select v-model="selectedAbschnitt" :manager="abschnittManager" label="Quell-Schuljahresabschnitt auswählen"
						:disabled="laden" :removable="false" :searchable="false" required />
					<p class="text-sm text-ui-secondary">
						Die Schülerdaten aus diesem Schuljahresabschnitt bilden die Grundlage für den Abgleich mit der UV-Planung.
					</p>
				</div>
				<div v-else class="min-w-0">
					<p class="text-sm text-ui-secondary">Quell-Schuljahresabschnitt</p>
					<p class="font-medium">{{ selectedAbschnitt ? abschnittText(selectedAbschnitt) : "-" }}</p>
				</div>
			</div>
		</header>
		<div v-if="vorschau === null" class="grid min-h-0 max-w-3xl flex-1 auto-rows-min grid-cols-1 gap-5 overflow-auto sm:grid-cols-2">
			<div v-if="hatSchuljahreswechsel" class="flex flex-col gap-3">
				<ui-select v-model="jahrgang" :manager="jahrgangManager" label="Jahrgänge" :disabled="laden" :removable="false" :searchable="false" required />
				<p class="text-sm text-ui-secondary">Den Jahrgang aus der Quelle übernehmen oder den hinterlegten Folgejahrgang vorschlagen.</p>
				<svws-ui-checkbox v-if="folgejahrgang" v-model="versetzungsvermerkeBeruecksichtigen" :disabled="laden">
					Versetzungsvermerke berücksichtigen
				</svws-ui-checkbox>
				<p v-if="folgejahrgang" class="text-sm text-ui-secondary">
					Berücksichtigt zum Beispiel einen Verbleib im bisherigen Jahrgang oder eine individuelle Folgeklasse.
				</p>
			</div>
			<div class="flex flex-col gap-3">
				<ui-select v-model="klasse" :manager="klasseManager" label="Automatische Klassenzuweisung"
					:disabled="laden" :removable="false" :searchable="false" required />
				<p class="text-sm text-ui-secondary">
					Die Einstellung bestimmt, ob automatisch eine Zielklasse vorgeschlagen wird. In der Vorschau können Sie die Klasse jederzeit manuell wählen.
					Bei einem Jahrgangswechsel wird die Zuordnung entfernt, wenn die Klasse den neuen Jahrgang nicht zulässt.
				</p>
				<svws-ui-checkbox v-if="klassenUebernehmen" v-model="createMissingKlassen" :disabled="laden">
					Fehlende Klassen anlegen
				</svws-ui-checkbox>
				<p v-if="klassenUebernehmen" class="text-sm text-ui-secondary">
					Neue Klassen werden beim Synchronisieren für die bestätigten Zuordnungen angelegt.
				</p>
			</div>
		</div>
		<s-uv-schueler-import-vorschau v-else :manager="vorschau" :laden />
		<svws-ui-notification v-if="fehler" type="error">{{ fehler }}</svws-ui-notification>
		<div v-if="vorschau && vorschau.ungueltigeEintraege.value.length > 0" class="flex flex-wrap items-center gap-2" role="alert">
			<span>
				{{ vorschau.ungueltigeEintraege.value.length }}
				{{ vorschau.ungueltigeEintraege.value.length === 1 ? "ungültige Zuordnung" : "ungültige Zuordnungen" }}.
				Bitte Zieljahrgang und Klasse prüfen.
			</span>
			<svws-ui-button type="secondary" @click="vorschau.zeigeUngueltige()">Betroffene Schüler anzeigen</svws-ui-button>
		</div>
		<footer class="flex shrink-0 flex-wrap items-center justify-end gap-2 border-t border-ui pt-3">
			<p v-if="vorschau !== null" class="mr-auto text-sm text-ui-secondary" aria-live="polite">
				{{ vorschau.ausgewaehlteEintraege.value.length }} zur Übernahme · {{ vorschau.zuEntfernendeEintraege.value.length }} zum Entfernen
			</p>
			<div class="grid grid-cols-[auto_auto_minmax(9rem,auto)] items-center gap-2">
				<svws-ui-button class="col-start-1 row-start-1" type="secondary" @click="props.schliessen" :disabled="laden">Abbrechen</svws-ui-button>
				<svws-ui-button class="col-start-2 row-start-1" :class="{ invisible: vorschau === null }" type="secondary" @click="zurueck"
					:disabled="laden || vorschau === null">
					Zurück
				</svws-ui-button>
				<svws-ui-button v-if="vorschau === null" class="col-start-3 row-start-1" type="primary" @click="ladeVorschau"
					:disabled="laden || !kannVorschauLaden">
					{{ laden ? "Lädt …" : "Weiter" }}
				</svws-ui-button>
				<svws-ui-button v-else class="col-start-3 row-start-1" type="primary" @click="bereiteSynchronisationVor" :disabled="laden || !kannUebernehmen">
					{{ laden ? "Speichert …" : "Synchronisieren" }}
				</svws-ui-button>
			</div>
		</footer>
		<svws-ui-modal v-model:show="zeigeBestaetigung" size="small">
			<template #modalTitle>Synchronisierung bestätigen</template>
			<template #modalContent>
				<p>Änderungen für „{{ zielplanText }}“ aus allen Tabs, einschließlich ausgeblendeter Einträge</p>
				<ul v-if="syncAuftrag" class="mt-3 list-disc pl-5">
					<li>{{ schuelerAnzahl(syncAuftrag.anlagen.size()) }} hinzugefügt.</li>
					<li>{{ schuelerAnzahl(syncAuftrag.idsZuEntfernen.size()) }} aus dem UV-Plan gelöscht.</li>
					<li>{{ schuelerAnzahl(syncAuftrag.aenderungen.size()) }} verändert.</li>
					<li v-if="!syncAuftrag.neueKlassen.isEmpty()">
						{{ syncAuftrag.neueKlassen.size() === 1 ? "1 UV-Klasse wird" : `${syncAuftrag.neueKlassen.size()} UV-Klassen werden` }} neu angelegt.
					</li>
				</ul>
				<p v-if="syncAuftrag && !syncAuftrag.idsZuEntfernen.isEmpty()" class="mt-3">
					Beim Löschen entfallen auch die Gruppenzuordnungen im UV-Plan. Die Schülerstammdaten bleiben erhalten.
				</p>
			</template>
			<template #modalActions>
				<svws-ui-button type="secondary" @click="zeigeBestaetigung = false">Abbrechen</svws-ui-button>
				<svws-ui-button type="primary" :disabled="laden || !kannUebernehmen" @click="synchronisiere">Synchronisieren</svws-ui-button>
			</template>
		</svws-ui-modal>
	</section>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef, watch } from "vue";

	import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
	import type { UvSchuelerSyncAenderungen } from "@core/core/data/uv/schueler/UvSchuelerSyncAenderungen";
	import { UvSchuelerImportEingabe } from "@core/core/utils/uv/schueler/UvSchuelerImportEingabe";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { useUvState } from "@ui/states/UvState";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import SUvSchuelerImportVorschau from "./SUvSchuelerImportVorschau.vue";
	import type { UvSchuelerImportVorschauManager } from "./UvSchuelerImportVorschauManager";
	import { erstelleVorschauManager, quellabschnitteFuerPlan } from "./UvSchuelerImportVorschauManager";

	const props = defineProps<{
		schliessen: () => void;
	}>();
	const titel = ref<HTMLElement | null>(null);

	onMounted(() => titel.value?.focus());

	const abschnittState = useAbschnittState();
	const state = useUvState();
	const schuleState = useSchuleState();

	const laden = ref(false);
	const fehler = ref<string | null>(null);
	const vorschau = shallowRef<UvSchuelerImportVorschauManager | null>(null);
	const folgejahrgang = ref(false);
	const klassenUebernehmen = ref(true);
	const versetzungsvermerkeBeruecksichtigen = ref(true);
	const createMissingKlassen = ref(true);

	const jahrgangManager = new SelectManager<string>({ options: ["beibehalten", "Folgejahrgang"], sort: "unsorted" });
	const automatischeKlasse = "Bisherige Klasse bzw. Folgeklasse übernehmen";
	const klasseManager = new SelectManager<string>({ options: ["Keine", automatischeKlasse], sort: "unsorted" });
	const jahrgang = computed({
		get: () => folgejahrgang.value ? "Folgejahrgang" : "beibehalten",
		set: (wert: string) => folgejahrgang.value = wert === "Folgejahrgang",
	});
	const klasse = computed({
		get: () => klassenUebernehmen.value ? automatischeKlasse : "Keine",
		set: (wert: string) => klassenUebernehmen.value = wert === automatischeKlasse,
	});

	const abschnittText = (sja: Schuljahresabschnitt) => `${sja.schuljahr}/${sja.schuljahr + 1} - ${sja.abschnitt}. Abschnitt`;
	const quellabschnitte = computed(() => state.planungsabschnitt === null ? []
		: quellabschnitteFuerPlan(abschnittState.alle, state.planungsabschnitt.schuljahr));
	const abschnittManager = new SelectManager<Schuljahresabschnitt>({
		options: quellabschnitte, optionDisplayText: abschnittText, selectionDisplayText: abschnittText, sort: "unsorted",
	});
	const selectedAbschnitt = ref<Schuljahresabschnitt | null | undefined>();
	watch(quellabschnitte, abschnitte => {
		selectedAbschnitt.value = abschnitte.find(a => a.id === schuleState.abschnitt.id)
			?? abschnitte.find(a => a.schuljahr === state.planungsabschnitt?.schuljahr && a.abschnitt === 1)
			?? abschnitte[0];
	}, { immediate: true });

	const hatSchuljahreswechsel = computed(() => !!selectedAbschnitt.value && selectedAbschnitt.value.schuljahr !== state.planungsabschnitt?.schuljahr);
	watch(selectedAbschnitt, () => {
		folgejahrgang.value = hatSchuljahreswechsel.value;
	}, { immediate: true });

	const zielplanText = computed(() => {
		const plan = state.planungsabschnitt;
		if (plan === null || plan.id === -1) {
			return "–";
		}
		const schuljahr = `${plan.schuljahr}/${plan.schuljahr + 1}`;
		const beschreibung = plan.beschreibung?.trim() ?? "";
		return beschreibung === "" ? schuljahr : `${beschreibung} (${schuljahr})`;
	});

	// Beim Übergang aus dem Vorjahr werden neue Klassen im ersten Abschnitt des Planjahrs angelegt.
	const zielabschnitt = computed(() => {
		const plan = state.planungsabschnitt;
		return plan && hatSchuljahreswechsel.value ? abschnittState.getBySchuljahrUndHalbjahr(plan.schuljahr, 1) : selectedAbschnitt.value;
	});

	const kannVorschauLaden = computed(() => {
		const plan = state.planungsabschnitt;
		return !!selectedAbschnitt.value && !!zielabschnitt.value && plan !== null && plan.id !== -1;
	});

	function zurueck() {
		vorschau.value = null;
		fehler.value = null;
		titel.value?.focus();
	}

	async function ladeVorschau() {
		const quelle = selectedAbschnitt.value;
		const ziel = zielabschnitt.value;
		if (!quelle || !ziel || !kannVorschauLaden.value || laden.value) {
			return;
		}
		laden.value = true;
		fehler.value = null;
		try {
			const eingabe = new UvSchuelerImportEingabe();
			eingabe.idZielabschnitt = ziel.id;
			eingabe.folgejahrgang = hatSchuljahreswechsel.value && folgejahrgang.value;
			eingabe.klassenzuweisungenUebernehmen = klassenUebernehmen.value;
			eingabe.versetzungsvermerkeBeruecksichtigen = versetzungsvermerkeBeruecksichtigen.value;
			eingabe.createMissingKlassen = klassenUebernehmen.value && createMissingKlassen.value;

			const ergebnis = await state.planung.getSchuelerImportVorschau(quelle, eingabe);
			const plan = state.planungsabschnitt;
			if (plan === null || plan.id !== ergebnis.idZielplan) {
				throw new Error("Der UV-Zielplan wurde gewechselt.");
			}
			vorschau.value = erstelleVorschauManager(state.uvManager, ergebnis, quelle.schuljahr);
		} catch (error) {
			fehler.value = error instanceof Error ? error.message : "Die Vorschau konnte nicht geladen werden.";
		} finally {
			laden.value = false;
		}
	}

	const syncAuftrag = shallowRef<UvSchuelerSyncAenderungen | null>(null);
	const zeigeBestaetigung = computed({
		get: () => syncAuftrag.value !== null,
		set: (offen: boolean) => {
			if (!offen) {
				syncAuftrag.value = null;
			}
		},
	});

	function schuelerAnzahl(anzahl: number): string {
		return anzahl === 1 ? "1 Schüler wird" : `${anzahl} Schüler werden`;
	}

	const kannUebernehmen = computed(() => vorschau.value !== null && vorschau.value.idZielplan === state.planungsabschnitt?.id
		&& vorschau.value.kannUebernehmen.value);

	function bereiteSynchronisationVor() {
		if (!laden.value && kannUebernehmen.value && vorschau.value !== null) {
			syncAuftrag.value = vorschau.value.erstelleAuftrag();
		}
	}

	async function synchronisiere() {
		const entwurf = vorschau.value;
		const auftrag = syncAuftrag.value;
		if (entwurf === null || auftrag === null || laden.value || !kannUebernehmen.value) {
			return;
		}
		syncAuftrag.value = null;
		laden.value = true;
		fehler.value = null;
		try {
			await state.planung.synchronisiereSchueler(entwurf.idZielplan, auftrag);
			props.schliessen();
		} catch (error) {
			fehler.value = error instanceof Error ? error.message : "Die Schüler konnten nicht synchronisiert werden.";
		} finally {
			laden.value = false;
		}
	}

</script>
