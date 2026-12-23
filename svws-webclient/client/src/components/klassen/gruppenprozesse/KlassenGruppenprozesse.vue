<template>
	<div class="page page-grid-cards">
		<div v-if="!hatIrgendwelcheKompetenzen">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<div class="flex flex-col gap-4">
			<ui-card v-if="hatKompetenzLoeschen" icon="i-ri-delete-bin-line" title="Löschen" subtitle="Ausgewählte Klassen werden gelöscht."
				:is-open="currentAction === 'delete'" @update:is-open="(isOpen) => setCurrentAction('delete', isOpen)">
				<div class="w-full">
					<span v-if="alleKlassenLeer">Alle ausgewählten Klassen sind bereit zum Löschen.</span>
					<span v-if="leereKlassenVorhanden">Einige Klassen haben noch Schüler, leere Klassen können gelöscht werden.</span>
					<div v-if="!alleKlassenLeer">
						<span v-for="message in nichtAlleKlassenLeer" :key="message" class="text-ui-danger"> {{ message }} <br> </span>
					</div>
				</div>
				<template #buttonFooterLeft>
					<svws-ui-button :disabled="klassenState.getKlassenIDsMitSchuelern().size() === klassenState.liste.auswahlSize() || loading"
						:title="leereKlassenVorhanden ? 'Leere Klassen löschen' : 'Löschen'" @click="entferneKlassen" :is-loading="loading" class="mt-4">
						<svws-ui-spinner v-if="loading" spinning />
						<span v-else class="icon i-ri-play-line" />
						{{ leereKlassenVorhanden ? 'Leere Klassen löschen' : 'Löschen' }}
					</svws-ui-button>
				</template>
			</ui-card>
			<ui-card v-if="klassenState.stundentafeln.isAvailable" icon="i-ri-table-line" title="Stundentafel zuweisen"
				subtitle="Die Fächer der gewählten Stundentafel werden in die Leistungsdaten der Schüler der jeweiligen Klasse übernommen."
				:is-open="currentAction === 'stundentafel'" @update:is-open="(isOpen) => setCurrentAction('stundentafel', isOpen)">
				<ui-table-grid class="w-full" name="Stundentafeln der Klassen" :manager="() => stundentafelGridManager">
					<template #header>
						<th class="text-left">Klasse</th>
						<th class="text-left">Stundentafel</th>
					</template>
					<template #default="{ row }">
						<td class="text-left">{{ row.kuerzel ?? "—" }}</td>
						<td class="text-left">
							<span v-if="!klassenState.stundentafeln.hatKompetenzKlasse(row.id)" class="text-ui-secondary">Keine Berechtigung</span>
							<ui-select v-else-if="getStundentafeln(row).length > 0" headless
								:title="`Stundentafel der Klasse ${row.kuerzel ?? ''}`"
								:model-value="getStundentafel(row)"
								:manager="getStundentafelSelectManager(row)"
								@update:model-value="(value: Stundentafel | null | undefined) => setStundentafel(row, value ?? null)" />
							<span v-else class="text-ui-secondary">Keine passende Stundentafel vorhanden</span>
						</td>
					</template>
				</ui-table-grid>
				<template #buttonFooterLeft>
					<svws-ui-button :disabled="(stundentafelAssignments.length === 0) || loading" @click="assignStundentafeln" :is-loading="loading" class="mt-4">
						<svws-ui-spinner v-if="loading" spinning />
						<span v-else class="icon i-ri-play-line" />
						Zuweisen
					</svws-ui-button>
				</template>
			</ui-card>
			<log-box v-if="hatIrgendwelcheKompetenzen" :logs :status>
				<template #button>
					<svws-ui-button v-if="status !== undefined" type="transparent" @click="clearLog" title="Log verwerfen">Log verwerfen</svws-ui-button>
				</template>
			</log-box>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
	import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import type { StundentafelKlasseAssignment } from "~/states/klassen/KlassenAuswahlState";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import { KlassenDatenBereich } from "~/states/klassen/KlassenDatenBereich";

	const klassenState = useKlassenAuswahlState();
	const benutzerState = useBenutzerState();

	const hatKompetenzLoeschen = computed(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN));

	const hatIrgendwelcheKompetenzen = computed(() => hatKompetenzLoeschen.value || klassenState.stundentafeln.isAvailable);

	const { currentAction, setCurrentAction } = useCurrentAction();

	const loading = ref<boolean>(false);
	const logs = ref<List<string | null> | undefined>();
	const status = ref<boolean | undefined>();

	const alleKlassenLeer = computed(() => (currentAction.value === 'delete') && klassenState.getKlassenIDsMitSchuelern().isEmpty());

	const nichtAlleKlassenLeer = computed(() => {
		const errorLog: List<string> = new ArrayList<string>();
		if (!alleKlassenLeer.value) {
			for (const klasse of klassenState.getKlassenIDsMitSchuelern()) {
				errorLog.add(`Klasse ${klassenState.liste.get(klasse)?.kuerzel ?? '???'} (ID: ${klasse}) kann nicht gelöscht werden, da ihr noch Schüler zugeordnet sind.`);
			}
		}
		return errorLog;
	});

	const leereKlassenVorhanden = computed(() =>
		!alleKlassenLeer.value && (klassenState.getKlassenIDsMitSchuelern().size() !== klassenState.liste.auswahlSize()));

	function clearLog() {
		loading.value = false;
		logs.value = undefined;
		status.value = undefined;
	}

	async function entferneKlassen() {
		loading.value = true;

		const [delStatus, logMessages] = await klassenState.delete();
		logs.value = logMessages;
		status.value = delStatus;
		currentAction.value = '';

		loading.value = false;
	}

	// --- Stundentafel zuweisen ---

	const klassenAuswahl = computed<KlassenListeEintrag[]>(() => [...klassenState.liste.auswahlSorted()]);

	// Die zur Klasse passenden Stundentafeln, Schulgliederung und Fachklasse aus den Daten der Klasse (-1: keine eindeutige Schulgliederung)
	function getStundentafeln(klasse: KlassenListeEintrag): Stundentafel[] {
		const daten = klassenState.gruppenprozesse.bereich(KlassenDatenBereich.SCHLUESSEL)?.mapDaten.get(klasse.id) ?? null;
		const idSchulgliederung = ((daten === null) || (daten.idSchulgliederung < 0)) ? null : daten.idSchulgliederung;
		return klassenState.stundentafeln.getStundentafeln(klasse.idJahrgang, idSchulgliederung, daten?.idFachklasse ?? null);
	}

	const stundentafelGridManager = computed(() => new GridManager<string, KlassenListeEintrag, KlassenListeEintrag[]>({
		daten: klassenAuswahl,
		getRowKey: row => `klasse-${row.id}`,
		columns: [
			{ kuerzel: "klasse", name: "Klasse", width: "8rem", hideable: false },
			{ kuerzel: "stundentafel", name: "Stundentafel", width: "minmax(12rem,1fr)", hideable: false },
		],
	}));

	// Die abweichend von der Vorbelegung gewählten Stundentafeln je Klasse (null: keine Zuweisung)
	const changedStundentafeln = ref<Map<number, Stundentafel | null>>(new Map());

	// Vorbelegt ist die erste passende Stundentafel der Klasse, ohne Kompetenz für die Klasse erfolgt keine Zuweisung
	function getStundentafel(klasse: KlassenListeEintrag): Stundentafel | null {
		if (!klassenState.stundentafeln.hatKompetenzKlasse(klasse.id)) {
			return null;
		}
		const changed = changedStundentafeln.value.get(klasse.id);
		return (changed !== undefined) ? changed : (getStundentafeln(klasse).at(0) ?? null);
	}

	function setStundentafel(klasse: KlassenListeEintrag, stundentafel: Stundentafel | null): void {
		const changed = new Map(changedStundentafeln.value);
		changed.set(klasse.id, stundentafel);
		changedStundentafeln.value = changed;
	}

	const stundentafelSelectManagers = new Map<number, SelectManager<Stundentafel>>();

	function getStundentafelSelectManager(klasse: KlassenListeEintrag): SelectManager<Stundentafel> {
		let manager = stundentafelSelectManagers.get(klasse.id);
		if (manager === undefined) {
			manager = new SelectManager<Stundentafel>({
				options: computed(() => getStundentafeln(klasse)),
				optionDisplayText: s => StundentafelUtils.getText(s),
				selectionDisplayText: s => StundentafelUtils.getText(s),
			});
			stundentafelSelectManagers.set(klasse.id, manager);
		}
		return manager;
	}

	const stundentafelAssignments = computed<StundentafelKlasseAssignment[]>(() => {
		const result: StundentafelKlasseAssignment[] = [];
		for (const klasse of klassenAuswahl.value) {
			const stundentafel = getStundentafel(klasse);
			if (stundentafel !== null) {
				result.push({ idKlasse: klasse.id, kuerzel: klasse.kuerzel ?? "", idStundentafel: stundentafel.id, bezeichnung: stundentafel.bezeichnung });
			}
		}
		return result;
	});

	async function assignStundentafeln(): Promise<void> {
		loading.value = true;
		const [assignStatus, logMessages] = await klassenState.assignStundentafeln(stundentafelAssignments.value, klassenState.schuljahresabschnitt.id);
		logs.value = logMessages;
		status.value = assignStatus;
		currentAction.value = '';
		loading.value = false;
	}

</script>
