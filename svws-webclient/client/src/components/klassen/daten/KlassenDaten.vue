<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe>
			<hilfe-klassen-daten />
		</svws-ui-modal-hilfe>
	</Teleport>
	<div class="page page-grid-cards">
		<div class="flex flex-col gap-y-16 lg:gap-y-20">
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Kürzel" :disabled="!hatKompetenzUpdate" :required="true" :max-len="15" v-model="modelProxy.proxy.kuerzel"
						@change="modelProxy.patch"
						:validation="() => modelProxy.getFehler('kuerzel')" focus />
					<svws-ui-text-input placeholder="Beschreibung" :disabled="!hatKompetenzUpdate" :max-len="150" v-model="modelProxy.proxy.beschreibung"
						@change="modelProxy.patch"
						:validation="() => modelProxy.getFehler('beschreibung')" />
					<svws-ui-spacing />

					<ui-select label="Klassen-Jahrgang" v-model="modelProxy.jahrgang.value"
						:manager="jahrgangManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select label="Parallelität" v-model="modelProxy.parallelitaet.value"
						:manager="parallelitaetManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<svws-ui-spacing />

					<ui-select label="Teilstandort" v-model="modelProxy.teilstandort.value"
						:manager="teilstandortManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<div class="flex flex-row">
						<svws-ui-input-number placeholder="Sortierung" :disabled="!hatKompetenzUpdate" :required="true"
							v-model="modelProxy.proxy.sortierung" @change="modelProxy.patch"
							:validation="() => modelProxy.getFehler('sortierung')" />
					</div>
					<svws-ui-spacing />

					<ui-select v-if="zeigeVorgaengerklassen()" label="Vorgängerklasse" v-model="modelProxy.vorgaengerklasse.value"
						:manager="vorgaengerklasseManager" :disabled="!hatKompetenzUpdate" />
					<svws-ui-text-input v-else placeholder="Vorgängerklasse" :model-value="modelProxy.proxy.kuerzelVorgaengerklasse ?? '—'" disabled />
					<ui-select v-if="zeigeFolgeklassen()" label="Folgeklasse" v-model="modelProxy.folgeklasse.value"
						:manager="folgeklasseManager" :disabled="!hatKompetenzUpdate" />
					<svws-ui-text-input v-else placeholder="Folgeklasse" :model-value="modelProxy.proxy.kuerzelFolgeklasse ?? '—'" disabled />
					<svws-ui-spacing />

					<ui-select label="Schulgliederung" v-model="modelProxy.schulgliederung.value"
						:manager="schulgliederungManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="[Schulform.BK, Schulform.SB].includes(schuleState.schulform)" label="Fachklasse" v-model="modelProxy.fachklasse.value"
						:manager="fachklasseManager" :disabled="!hatKompetenzUpdate" />
					<ui-select label="Prüfungsordnung" v-model="modelProxy.proxy.pruefungsordnung" :manager="pruefungsordnungManager"
						:validation="() => modelProxy.getFehler('pruefungsordnung')" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend() || schuleState.schulform.istWeiterbildung()" label="Klassenart" v-model="modelProxy.klassenart.value"
						:manager="klassenartManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend()" label="Organisationsform" v-model="modelProxy.organisationsformAllgemeinbildend.value"
						:manager="organisationsformAllgemeinbildendManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istBerufsbildend()" label="Organisationsform" v-model="modelProxy.organisationsformBerufsbildend.value"
						:manager="organisationsformBerufsbildendManager" :disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istWeiterbildung()" label="Organisationsform" v-model="modelProxy.organisationsformWeiterbildend.value"
						:manager="organisationsformWeiterbildendManager" :disabled="!hatKompetenzUpdate" :removable="false" />
				</svws-ui-input-wrapper>

				<svws-ui-spacing :size="2" />

				<svws-ui-input-wrapper :grid="1">
					<svws-ui-checkbox v-if="[Schulform.BK, Schulform.SB].includes(schuleState.schulform)" v-model="modelProxy.proxy.istJva"
						:disabled="!hatKompetenzUpdate" statistics>
						JVA-Klasse
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="showReformpaedagogik" v-model="modelProxy.proxy.istReformpaedagogik" :disabled="!hatKompetenzUpdate" statistics>
						Reformpädagogik
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-model="modelProxy.proxy.noteneingabeGesperrt" :disabled="!hatKompetenzUpdate"> Noteneingabe gesperrt</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="schuleState.schulform === Schulform.G" :disabled="!hatKompetenzUpdate"
						v-model="modelProxy.proxy.verwendungAnkreuzkompetenzen">
						In dieser Klasse werden Ankreuzkompetenzen verwendet
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="schuleState.schulform === Schulform.WB" :disabled="!hatKompetenzUpdate"
						v-model="modelProxy.proxy.beginnSommersemester">
						Beginn im Sommersemester
					</svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Klassenleitung">
				<svws-ui-table :columns="columnsKlassenleitungen" :items="listeKlassenlehrer" :clickable="hatKompetenzUpdate" :clicked="klassenleitungClicked"
					@update:clicked="setKlassenleitungClicked">
					<template #header(linkToLehrer)>
						<span class="icon i-ri-group-line" />
					</template>
					<template #cell(linkToLehrer)="{rowData}">
						<svws-ui-button type="icon" @click="klassenState.gotoLehrer(rowData)">
							<span class="icon i-ri-link" />
						</svws-ui-button>
					</template>
					<template v-if="hatKompetenzUpdate" #cell(aktionen)="{ rowData }">
						<div style="vertical-align: center; display: flex;">
							<div class="w-6">
								<svws-ui-button type="icon" @click.stop="removeKlassenleitungHandler(rowData)">
									<span class="icon i-ri-delete-bin-line" />
								</svws-ui-button>
							</div>
						</div>
					</template>
					<template #footer v-if="hatKompetenzUpdate">
						<div style="vertical-align: center; display: flex; float: right; margin-right: 5.7pt">
							<div v-if="klassenleitungClicked !== null" class="w-6 me-1">
								<svws-ui-button v-if="showPfeilHoch" type="icon" @click="erhoeheReihenfolge">
									<span class="icon i-ri-arrow-up-line" />
								</svws-ui-button>
								<svws-ui-button v-else-if="showPfeilRunter" type="icon" @click="reduziereReihenfolge">
									<span class="icon i-ri-arrow-down-line" />
								</svws-ui-button>
							</div>
							<div style="display: flex; justify-content: flex-end">
								<klassen-daten-lehrer-zuweisung-modal v-slot="{openModal}">
									<svws-ui-button type="icon" @click="openModal"><span class="icon i-ri-add-line" /></svws-ui-button>
								</klassen-daten-lehrer-zuweisung-modal>
							</div>
						</div>
					</template>
				</svws-ui-table>
			</svws-ui-content-card>
		</div>
		<svws-ui-content-card title="Klassenliste">
			<ui-select-multi label="Status" v-model="filterSchuelerStatus" :manager="schuelerStatusSelectManager" class="col-span-full" />
			<svws-ui-spacing />
			<svws-ui-table :columns="colsSchueler" :items="klassenState.schuelerstatus.filter(klassenState.stammdaten.datenOrException().schueler)" count>
				<template #cell(status)="{ value } : { value: number}">
					<span :class="{'opacity-25': value === 2}">{{ SchuelerStatus.data().getWertByID(value)?.daten(schuljahr)?.text ?? "—" }}</span>
				</template>
				<template #header(linkToSchueler)>
					<span class="icon i-ri-group-line" />
				</template>
				<template #cell(linkToSchueler)="{ rowData }">
					<button type="button" @click.stop="klassenState.gotoSchueler(rowData)" class="button button--icon" title="Schüler ansehen">
						<span class="icon i-ri-link" />
					</button>
				</template>
			</svws-ui-table>
		</svws-ui-content-card>
		<klassen-folgeaenderungen-modal />
	</div>
</template>

<script setup lang="ts">

	import { computed, onBeforeUnmount, ref, watch } from "vue";

	import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
	import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
	import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
	import { Klassenart } from "@core/asd/types/klassen/Klassenart";
	import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
	import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
	import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import type { DataTableColumn } from "@ui/types";
	import { CoreTypeSchulformSelectFilter } from "@ui/ui/controls/select/filter/CoreTypeSchulformSelectFilter";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { KlassenDatenModelProxy } from "../KlassenDatenModelProxy";
	import KlassenFolgeaenderungenModal from "../KlassenFolgeaenderungenModal.vue";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const klassenState = useKlassenAuswahlState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	const listAndereKlassen = computed(() => {
		const arr = [];
		for (const k of klassenState.liste.list()) {
			if (k.id !== klassenState.idSelected) {
				arr.push(k);
			}
		}
		return arr;
	});

	const dataNotPatched = () => klassenState.stammdaten.datenOrException();
	const listOfAutopatchProps: Iterable<keyof KlassenDaten> = ["idJahrgang", "parallelitaet", "teilstandort", "idVorgaengerklasse",
		"idFolgeklasse", "idSchulgliederung", "idFachklasse", "idKlassenart", "idBerufsbildendOrganisationsform", "idAllgemeinbildendOrganisationsform",
		"idWeiterbildungOrganisationsform", "noteneingabeGesperrt", "verwendungAnkreuzkompetenzen", "beginnSommersemester",
		"istReformpaedagogik", "istJva", "pruefungsordnung"];
	const modelProxy = new KlassenDatenModelProxy(
		() => dataNotPatched(),
		() => listAndereKlassen.value,
		listOfAutopatchProps,
		(p) => klassenState.stammdaten.patch(p)
	);

	// Mit der Ansicht wird auch das Modal geschlossen
	onBeforeUnmount(() => klassenState.stammdaten.query.reply(false));

	watch(() => klassenState.stammdaten.datenOrException().klassenLeitungen, () => {
		klassenleitungClicked.value = null;
	});

	const schuljahr = computed<number>(() => abschnittState.auswahl.schuljahr);

	const showReformpaedagogik = [Schulform.G, Schulform.H, Schulform.V, Schulform.S, Schulform.R, Schulform.PS, Schulform.SK, Schulform.GE, Schulform.GY, Schulform.SR, Schulform.SG]
		.includes(schuleState.schulform);

	function getSelectTextFachklasse(fk: FachklasseEintrag): string {
		return (fk.kuerzel ?? '') + ' - ' + (fk.bezeichnung ?? '');
	}

	function getSelectTextJahrgang(jg: JahrgangsDaten): string {
		switch (jg.kuerzel) {
			case null:
				return 'JU - Jahrgangsübergreifend';
			case 'E1':
				return '1E' + ' - ' + jg.bezeichnung;
			case 'E2':
				return '2E' + ' - ' + jg.bezeichnung;
			default:
				return jg.kuerzel + ' - ' + jg.bezeichnung;
		}
	}
	const jahrgangManager = new SelectManager<JahrgangsDaten>({
		options: modelProxy.jahrgaenge,
		optionDisplayText: getSelectTextJahrgang,
		selectionDisplayText: getSelectTextJahrgang,
	});

	const parallelitaetManager = new SelectManager<string>({
		options: ["---", ...Array.from({ length: 26 }, (_, i) => String.fromCodePoint(65 + i))],
		optionDisplayText: p => p,
		selectionDisplayText: p => p,
		sort: "unsorted",
	});

	const teilstandortManager = new SelectManager<string>({
		options: computed(() => [...klassenState.teilstandorte.list()].map(t => t.adrMerkmal ?? "")),
		optionDisplayText: t => klassenState.getTeilstandortText(t),
		selectionDisplayText: t => klassenState.getTeilstandortText(t),
	});

	const vorgaengerklasseManager = new SelectManager<KlassenDatenMinimal>({
		options: modelProxy.listeVorgaengerklassen,
		optionDisplayText: k => k.kuerzel ?? "---",
		selectionDisplayText: k => k.kuerzel ?? "---",
	});

	const folgeklasseManager = new SelectManager<KlassenDatenMinimal>({
		options: modelProxy.listeFolgeklassen,
		optionDisplayText: k => k.kuerzel ?? "---",
		selectionDisplayText: k => k.kuerzel ?? "---",
	});

	const fachklasseManager = new SelectManager<FachklasseEintrag>({
		options: modelProxy.fachklassen,
		optionDisplayText: getSelectTextFachklasse,
		selectionDisplayText: getSelectTextFachklasse,
	});

	/** Die Optionen, die für alle Auswahlfelder zu Katalogen der Statistik gelten. Maßgeblich ist das Schuljahr, in dem die Klassen definiert sind */
	const katalogOptionen = {
		schuljahr,
		schulformen: computed(() => schuleState.schulform),
		filters: [new CoreTypeSchulformSelectFilter("schulform", () => schuleState.schulform)],
	};

	const schulgliederungManager = new CoreTypeSelectManager({ clazz: Schulgliederung.class, ...katalogOptionen });
	const pruefungsordnungManager = new SelectManager<string>({
		options: modelProxy.pruefungsordnungen,
		optionDisplayText: kuerzel => modelProxy.getPruefungsordnungText(kuerzel),
		selectionDisplayText: kuerzel => modelProxy.getPruefungsordnungText(kuerzel),
	});

	const klassenartManager = new CoreTypeSelectManager({ clazz: Klassenart.class, ...katalogOptionen });
	const organisationsformAllgemeinbildendManager = new CoreTypeSelectManager({ clazz: AllgemeinbildendOrganisationsformen.class, ...katalogOptionen });
	const organisationsformBerufsbildendManager = new CoreTypeSelectManager({ clazz: BerufskollegOrganisationsformen.class, ...katalogOptionen });
	const organisationsformWeiterbildendManager = new CoreTypeSelectManager({ clazz: WeiterbildungskollegOrganisationsformen.class, ...katalogOptionen });

	const schuelerStatusSelectManager = new SelectManager<SchuelerStatus>({
		options: computed(() => klassenState.schuelerstatus.options),
		optionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
		selectionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
		sort: "unsorted",
	});


	const hatKompetenzAnsehen = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN));
	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN));

	const klassenleitungClicked = ref<LehrerListeEintrag | null>(null);

	function setKlassenleitungClicked(value: LehrerListeEintrag | null) {
		klassenleitungClicked.value = value;
	}

	const ersteKlassenleitungId = computed<number | undefined>(() =>
		listeKlassenlehrer.value.length > 0 ? listeKlassenlehrer.value[0].id : undefined
	);

	const letzteKlassenleitungId = computed<number | undefined>(() =>
		listeKlassenlehrer.value.length > 0 ? listeKlassenlehrer.value[modelProxy.proxy.klassenLeitungen.size() - 1].id : undefined
	);

	const showPfeilHoch = computed<boolean>(() => {
		if (!klassenleitungClicked.value) {
			return false;
		}

		return (listeKlassenlehrer.value.length > 0)
			&& (klassenleitungClicked.value.id !== ersteKlassenleitungId.value)
			&& modelProxy.proxy.klassenLeitungen.contains(klassenleitungClicked.value.id);
	});

	const showPfeilRunter = computed<boolean>(() => {
		if (!klassenleitungClicked.value) {
			return false;
		}

		return (listeKlassenlehrer.value.length > 0)
			&& (klassenleitungClicked.value.id !== letzteKlassenleitungId.value)
			&& modelProxy.proxy.klassenLeitungen.contains(klassenleitungClicked.value.id);
	});

	const jgWBK = new Set<Jahrgaenge>([
		Jahrgaenge.VORKURS_SEMESTER_1, Jahrgaenge.VORKURS_SEMESTER_2,
		Jahrgaenge.SEMESTER_01, Jahrgaenge.SEMESTER_02, Jahrgaenge.SEMESTER_03, Jahrgaenge.SEMESTER_04, Jahrgaenge.SEMESTER_05, Jahrgaenge.SEMESTER_06,
		Jahrgaenge.REALSCHULE_VORKURS_SEMESTER_1, Jahrgaenge.REALSCHULE_VORKURS_SEMESTER_2,
		Jahrgaenge.REALSCHULE_SEMESTER_01, Jahrgaenge.REALSCHULE_SEMESTER_02, Jahrgaenge.REALSCHULE_SEMESTER_03, Jahrgaenge.REALSCHULE_SEMESTER_04,
	]);

	function istSemesterBetrieb(): boolean {
		if (schuleState.schulform === Schulform.WB) {
			return true;
		}
		const jgdaten = modelProxy.jahrgang.value;
		if ((jgdaten === null) || (jgdaten.idJahrgangStatistik === null)) {
			return false;
		}
		const jg = Jahrgaenge.data().getWertByIDOrNull(jgdaten.idJahrgangStatistik);
		if (jg === null) {
			return false;
		}
		return jgWBK.has(jg);
	}

	function zeigeVorgaengerklassen(): boolean {
		if (modelProxy.listeVorgaengerklassen.value.isEmpty()) {
			return false;
		}
		if (istSemesterBetrieb()) {
			return true;
		}
		const sja = abschnittState.auswahl;
		return (sja.abschnitt === 1);
	}

	function zeigeFolgeklassen(): boolean {
		if (modelProxy.listeFolgeklassen.value.isEmpty()) {
			return false;
		}
		if (istSemesterBetrieb()) {
			return true;
		}
		const sja = abschnittState.auswahl;
		return (sja.abschnitt === 2);
	}

	async function removeKlassenleitungHandler(rowData: LehrerListeEintrag): Promise<void> {
		await klassenState.stammdaten.removeKlassenleitung(rowData.id);
		if ((klassenleitungClicked.value !== null) && (klassenleitungClicked.value.id === rowData.id)) {
			klassenleitungClicked.value = null;
		}
	}

	async function erhoeheReihenfolge(): Promise<void> {
		if (!klassenleitungClicked.value) {
			return;
		}
		await klassenState.stammdaten.updateReihenfolgeKlassenleitung(klassenleitungClicked.value.id, true);
	}

	async function reduziereReihenfolge(): Promise<void> {
		if (!klassenleitungClicked.value) {
			return;
		}
		await klassenState.stammdaten.updateReihenfolgeKlassenleitung(klassenleitungClicked.value.id, false);
	}

	const filterSchuelerStatus = computed<SchuelerStatus[]>({
		get: () => [...klassenState.schuelerstatus.values],
		set: (value) => klassenState.schuelerstatus.setValues(value),
	});

	const listeKlassenlehrer = computed<LehrerListeEintrag[]>(() => {
		const a: LehrerListeEintrag[] = [];
		for (const klassenLeitung of klassenState.stammdaten.datenOrException().klassenLeitungen) {
			const lehrer: LehrerListeEintrag | null = klassenState.lehrer.get(klassenLeitung);
			if (lehrer !== null) {
				a.push(lehrer);
			}
		}
		return a;
	});

	const columnsKlassenleitungen = computed<Array<DataTableColumn>>(() => {
		const result = new Array<DataTableColumn>();
		result.push(
			{ key: "linkToLehrer", label: " ", fixedWidth: 1.75, align: "center" },
			{ key: "kuerzel", label: "Kürzel", span: 1, sortable: false, statistic: true },
			{ key: "nachname", label: "Nachname", span: 2, sortable: false },
			{ key: "vorname", label: "Rufname", span: 2, sortable: false });
		if (hatKompetenzUpdate.value) {
			result.push({ key: "aktionen", label: "", span: 2, sortable: false, align: "right" });
		}
		return result;
	});


	const colsSchueler: DataTableColumn[] = [
		{ key: "linkToSchueler", label: " ", fixedWidth: 1.75, align: "center" },
		{ key: "nachname", label: "Nachname", span: 1, sortable: true },
		{ key: "vorname", label: "Rufname", span: 1, sortable: true },
		{ key: "status", label: "Status", sortable: true, span: 0.5 },
	];

</script>
