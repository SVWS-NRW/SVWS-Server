<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe>
			<hilfe-klassen-daten />
		</svws-ui-modal-hilfe>
	</Teleport>
	<Teleport v-if="klassenState.stundentafeln.isAvailable" to=".svws-sub-nav-target" defer>
		<svws-ui-sub-nav>
			<div class="flex gap-2 items-center">
				<div class="text-button font-normal">Stundentafel:</div>
				<stundentafel-zuweisen-modal :stundentafeln :liste="klassenState.stundentafeln" :target="`der Schüler der Klasse ${dataNotPatched().kuerzel ?? ''}`"
					:assign="klassenState.assignStundentafel" v-slot="{ openModal }">
					<svws-ui-button type="transparent" class="subNavigationFocusField" :disabled="(stundentafeln.length === 0) || !klassenState.stundentafeln.hatKompetenzKlasse(dataNotPatched().id)" @click="openModal()"
						title="Übernimmt die Fächer einer Stundentafel des Jahrgangs in die Leistungsdaten der Schüler der Klasse">
						<span class="icon-sm i-ri-table-line" /> Zuweisen
					</svws-ui-button>
				</stundentafel-zuweisen-modal>
			</div>
		</svws-ui-sub-nav>
	</Teleport>
	<div class="page page-grid-cards">
		<div class="flex flex-col gap-y-16 lg:gap-y-20">
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Kürzel"
						v-model="modelProxy.proxy.kuerzel"
						@change="modelProxy.patch"
						:validation="() => modelProxy.getFehler('kuerzel')"
						:disabled="!hatKompetenzUpdate"
						required :max-len="15" focus />
					<svws-ui-text-input placeholder="Beschreibung"
						v-model="modelProxy.proxy.beschreibung"
						@change="modelProxy.patch"
						:validation="() => modelProxy.getFehler('beschreibung')"
						:disabled="!hatKompetenzUpdate" :max-len="150" />
					<svws-ui-spacing />

					<ui-select label="Klassen-Jahrgang"
						v-model="modelProxy.jahrgang.value"
						:validation="() => modelProxy.getFehler('idJahrgang')"
						:manager="jahrgangManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select label="Parallelität"
						v-model="modelProxy.parallelitaet.value"
						:validation="() => modelProxy.getFehler('parallelitaet')"
						:manager="parallelitaetManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<svws-ui-spacing />

					<ui-select label="Teilstandort"
						v-model="modelProxy.teilstandort.value"
						:manager="teilstandortManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<div class="flex flex-row">
						<svws-ui-input-number placeholder="Sortierung"
							v-model="modelProxy.proxy.sortierung"
							@change="modelProxy.patch"
							:validation="() => modelProxy.getFehler('sortierung')"
							:disabled="!hatKompetenzUpdate" :required="true" />
					</div>
					<svws-ui-spacing />

					<ui-select v-if="zeigeVorgaengerklassen()" label="Vorgängerklasse"
						v-model="modelProxy.vorgaengerklasse.value"
						:manager="vorgaengerklasseManager"
						:disabled="!hatKompetenzUpdate" />
					<svws-ui-text-input v-else placeholder="Vorgängerklasse"
						:model-value="modelProxy.proxy.kuerzelVorgaengerklasse ?? '—'"
						disabled />
					<ui-select v-if="zeigeFolgeklassen()" label="Folgeklasse"
						v-model="modelProxy.folgeklasse.value"
						:manager="folgeklasseManager"
						:disabled="!hatKompetenzUpdate" />
					<svws-ui-text-input v-else placeholder="Folgeklasse"
						:model-value="modelProxy.proxy.kuerzelFolgeklasse ?? '—'"
						disabled />
					<svws-ui-spacing />

					<ui-select label="Schulgliederung"
						v-model="modelProxy.schulgliederung.value"
						:validation="() => modelProxy.getFehler('idSchulgliederung')"
						:manager="schulgliederungManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="klassenState.mitFachklassen" label="Fachklasse"
						v-model="modelProxy.fachklasse.value"
						:manager="fachklasseManager"
						:disabled="!hatKompetenzUpdate" />
					<ui-select label="Prüfungsordnung"
						v-model="modelProxy.proxy.pruefungsordnung"
						:validation="() => modelProxy.getFehler('pruefungsordnung')"
						:manager="pruefungsordnungManager"
						:disabled="!hatKompetenzUpdate" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend() || schuleState.schulform.istWeiterbildung()" label="Klassenart"
						v-model="modelProxy.klassenart.value"
						:validation="() => modelProxy.getFehler('idKlassenart')"
						:manager="klassenartManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend()" label="Organisationsform"
						v-model="modelProxy.organisationsformAllgemeinbildend.value"
						:validation="() => modelProxy.getFehler('idAllgemeinbildendOrganisationsform')"
						:manager="organisationsformAllgemeinbildendManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istBerufsbildend()" label="Organisationsform"
						v-model="modelProxy.organisationsformBerufsbildend.value"
						:validation="() => modelProxy.getFehler('idBerufsbildendOrganisationsform')"
						:manager="organisationsformBerufsbildendManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
					<ui-select v-if="schuleState.schulform.istWeiterbildung()" label="Organisationsform"
						v-model="modelProxy.organisationsformWeiterbildend.value"
						:validation="() => modelProxy.getFehler('idWeiterbildungOrganisationsform')"
						:manager="organisationsformWeiterbildendManager"
						:disabled="!hatKompetenzUpdate" :removable="false" />
				</svws-ui-input-wrapper>

				<svws-ui-spacing :size="2" />

				<svws-ui-input-wrapper :grid="1">
					<svws-ui-checkbox v-if="[Schulform.BK, Schulform.SB].includes(schuleState.schulform)"
						v-model="modelProxy.proxy.istJva"
						:disabled="!hatKompetenzUpdate" statistics>
						JVA-Klasse
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="showReformpaedagogik"
						v-model="modelProxy.proxy.istReformpaedagogik"
						:disabled="!hatKompetenzUpdate" statistics>
						Reformpädagogik
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-model="modelProxy.proxy.noteneingabeGesperrt" :disabled="!hatKompetenzUpdate"> Noteneingabe gesperrt</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="schuleState.schulform === Schulform.G"
						v-model="modelProxy.proxy.verwendungAnkreuzkompetenzen"
						:disabled="!hatKompetenzUpdate">
						In dieser Klasse werden Ankreuzkompetenzen verwendet
					</svws-ui-checkbox>
					<svws-ui-spacing :size="1" />
					<svws-ui-checkbox v-if="schuleState.schulform === Schulform.WB" :disabled="!hatKompetenzUpdate"
						v-model="modelProxy.proxy.beginnSommersemester">
						Beginn im Sommersemester
					</svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<klassen-klassenleitungen :key="modelProxy.proxy.id"
				:model-proxy
				:hat-kompetenz-update
				:goto-lehrer="lehrer => klassenState.gotoLehrer(lehrer)" />
		</div>
		<svws-ui-content-card title="Klassenliste">
			<ui-select-multi label="Status" class="col-span-full"
				v-model="filterSchuelerStatus"
				:manager="schuelerStatusSelectManager" />
			<svws-ui-spacing />
			<svws-ui-table :columns="colsSchueler"
				:items="klassenState.schuelerstatus.filter(klassenState.stammdaten.datenOrException().schueler)"
				count>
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

	import { computed, onBeforeUnmount } from "vue";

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
	import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import type { DataTableColumn } from "@ui/types";
	import { CoreTypeSchulformSelectFilter } from "@ui/ui/controls/select/filter/CoreTypeSchulformSelectFilter";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { KlassenDatenModelProxy } from "~/components/klassen/modelproxy/KlassenDatenModelProxy";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const klassenState = useKlassenAuswahlState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN));
	const schuljahr = computed<number>(() => abschnittState.auswahl.schuljahr);

	const dataNotPatched = () => klassenState.stammdaten.datenOrException();

	// --- Stundentafel zuweisen ---

	// Die Schulgliederung -1 bedeutet, dass der Klasse keine eindeutige Schulgliederung zugeordnet ist
	const stundentafeln = computed<Stundentafel[]>(() => {
		const klasse = dataNotPatched();
		return klassenState.stundentafeln.getStundentafeln(klasse.idJahrgang, (klasse.idSchulgliederung < 0) ? null : klasse.idSchulgliederung, klasse.idFachklasse);
	});

	const modelProxy = new KlassenDatenModelProxy(
		() => dataNotPatched(),
		() => klassenState.liste.list(),
		(p) => klassenState.stammdaten.patch(p)
	);

	// Mit der Ansicht wird auch das Modal geschlossen
	onBeforeUnmount(() => klassenState.stammdaten.query.reply(false));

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

	const filterSchuelerStatus = computed<SchuelerStatus[]>({
		get: () => [...klassenState.schuelerstatus.values],
		set: (value) => klassenState.schuelerstatus.setValues(value),
	});

	const colsSchueler: DataTableColumn[] = [
		{ key: "linkToSchueler", label: " ", fixedWidth: 1.75, align: "center" },
		{ key: "nachname", label: "Nachname", span: 1, sortable: true },
		{ key: "vorname", label: "Rufname", span: 1, sortable: true },
		{ key: "status", label: "Status", sortable: true, span: 0.5 },
	];

</script>
