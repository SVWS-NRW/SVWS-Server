<template>
	<div :class="[createHtmlPreview ? 'w-2/5' : 'w-full']">
		<svws-ui-tab-bar :tab-manager="() => tabManager">
			<div v-if="selectedRoute.name === 'eingabe'" class="overflow-auto pr-6">
				<div v-if="reportvorlage === undefined">
					<ui-select :manager="reportvorlageSelectManager" v-model="localReportvorlage" />
				</div>
				<div v-if="(idHauptdatenObjekt !== undefined) && (idHauptdatenObjekt < 0)">
					<svws-ui-input-number v-model="localIdHauptdatenObjekt" placeholder="ID des Hauptdaten-Objekts" />
				</div>
				<div v-if="idsHauptdaten === undefined">
					<svws-ui-text-input v-model="localIdsHauptdaten" placeholder="IDs Hauptdaten" />
				</div>
				<div v-if="idsDetaildaten === undefined">
					<svws-ui-text-input v-model="localIdsDetaildaten" placeholder="IDs Detaildaten" />
				</div>
				<div>
					<template v-for="gruppe in parameter.reportvorlageParameterGruppen" :key="gruppe.name">
						<div v-if="reportingState.istSichtbar(gruppe) && gruppe.reportvorlageParameter.size() > 0" class="border-2 border-ui-25 rounded-md p-2 my-2">
							<div class="flex flex-col mb-2">
								<div class="flex justify-between items-center">
									<div class="font-bold">{{ gruppe.name }}</div>
									<div class="flex flex-row">
										<svws-ui-button @click="() => setzeAlleCheckboxen(gruppe, true)" size="small" type="transparent">
											<span class="icon i-ri-checkbox-line" />
											Alle auswählen
										</svws-ui-button>
										<svws-ui-button @click="() => setzeAlleCheckboxen(gruppe, false)" size="small" type="transparent">
											<span class="icon i-ri-checkbox-blank-line" />
											Alle abwählen
										</svws-ui-button>
									</div>
								</div>
								<div v-if="gruppe.beschreibung" class="text-sm mt-1">{{ gruppe.beschreibung }}</div>
							</div>
							<div :class="['grid gap-2', gruppe.uiAnzahlSpalten === 0 ? 'grid-cols-1' : gruppe.uiAnzahlSpalten > 6 ? 'grid-cols-6' : `grid-cols-${gruppe.uiAnzahlSpalten}`]">
								<template v-for="vp in gruppe.reportvorlageParameter" :key="vp.name">
									<div v-if="reportingState.istParameterSichtbar(gruppe, vp)"
										:class="[vp.uiAnzahlSpalten === 0 ? 'col-span-1' : vp.uiAnzahlSpalten > 6 ? 'col-span-6' : `col-span-${vp.uiAnzahlSpalten}`, { 'opacity-50': !reportingState.istParameterAktiv(gruppe, vp) }]">
										<div v-if="istOptionsParameter(vp)" class="flex items-center gap-1">
											<ui-select class="flex-1 min-w-0" :label="vp.bezeichnung" :manager="mapSelectManagerOptionen.get(vp.name)" :disabled="!reportingState.istParameterAktiv(gruppe, vp)"
												:removable="false" :model-value="gewaehlteOption(vp)" @update:model-value="option => setzeOption(vp, option)" />
											<svws-ui-tooltip v-if="!reportingState.istParameterAktiv(gruppe, vp)">
												<span class="icon i-ri-information-line" />
												<template #content>
													{{ parameterBerechtigungText(gruppe, vp) }}
												</template>
											</svws-ui-tooltip>
										</div>
										<component v-else :is="inputComponent(vp)" v-model="parameterWert(vp).value" :name="vp.name" :disabled="!reportingState.istParameterAktiv(gruppe, vp)" :placeholder="vp.bezeichnung" :type="getInputType(vp.typ)">
											<label :for="vp.name"> {{ vp.bezeichnung }} </label>
											<svws-ui-tooltip v-if="!reportingState.istParameterAktiv(gruppe, vp)">
												<span class="icon i-ri-information-line" />
												<template #content>
													{{ parameterBerechtigungText(gruppe, vp) }}
												</template>
											</svws-ui-tooltip>
										</component>
									</div>
								</template>
							</div>
						</div>
					</template>
					<div class="text-left" />
					<div v-if="sortierungGruppen.length > 0" class="border-2 border-ui-25 rounded-md p-2 my-2 col-span-full">
						<div class="font-bold mb-2">Sortierung</div>
						<div class="flex flex-col gap-y-2">
							<template v-for="gruppe of sortierungGruppen" :key="gruppe.bezeichnung">
								<div class="flex items-center gap-1">
									<ui-select class="flex-1 min-w-0" :label="gruppe.bezeichnung" :manager="mapSelectManagerSortierung.get(gruppe.bezeichnung)" :disabled="!reportingState.istAktiv(gruppe)"
										:model-value="gruppe.sortierungDefinitionen.isEmpty() ? undefined : gruppe.sortierungDefinitionen.get(0)"
										@update:model-value="v => v instanceof ReportingSortierungDefinition ? gruppe.sortierungDefinitionen = ListUtils.create1(v) : gruppe.sortierungDefinitionen.clear()" />
									<svws-ui-tooltip v-if="!reportingState.istAktiv(gruppe)">
										<span class="icon i-ri-information-line" />
										<template #content>
											{{ gruppeBerechtigungText(gruppe) }}
										</template>
									</svws-ui-tooltip>
								</div>
							</template>
						</div>
					</div>
					<div v-if="filterGruppen.length > 0" class="border-2 border-ui-25 rounded-md p-2 my-2 col-span-full">
						<div class="font-bold mb-2">Filterung</div>
						<div class="flex flex-col gap-y-2">
							<template v-for="gruppe of filterGruppen" :key="gruppe.bezeichnung">
								<div class="flex items-center gap-1">
									<ui-select-multi v-if="gruppe.uiIstFilterMultiselect" class="flex-1 min-w-0" :label="gruppe.bezeichnung" :manager="mapSelectManagerFilter.get(gruppe.bezeichnung)" :disabled="!reportingState.istAktiv(gruppe)" :model-value="gruppe.filterDefinitionen"
										@update:model-value="v => filterUpdate(v, gruppe.filterDefinitionen)" />
									<ui-select v-else class="flex-1 min-w-0" :label="gruppe.bezeichnung" :manager="mapSelectManagerFilter.get(gruppe.bezeichnung)" :disabled="!reportingState.istAktiv(gruppe)"
										:model-value="gruppe.filterDefinitionen.isEmpty() ? undefined : gruppe.filterDefinitionen.get(0)"
										@update:model-value="v => v instanceof ReportingFilterDefinition ? gruppe.filterDefinitionen = ListUtils.create1(v) : gruppe.filterDefinitionen.clear()" />
									<svws-ui-tooltip v-if="!reportingState.istAktiv(gruppe)">
										<span class="icon i-ri-information-line" />
										<template #content>
											{{ gruppeBerechtigungText(gruppe) }}
										</template>
									</svws-ui-tooltip>
								</div>
							</template>
						</div>
					</div>
					<template v-if="ausgabeformat === 0 || ((parameter.ausgabeformatOptionen.size() > 1) && (ausgabeformat === undefined) && (parameter.ausgabeformat === 0))">
						<ui-select :manager="ausgabeSelectManager" v-model="parameter.ausgabeformat" />
					</template>
					<!-- PDF-Ausgabe -->
					<template v-if="parameter.ausgabeformatOptionen.contains(ReportingAusgabeformat.PDF.getId())">
						<div class="text-left col-span-4 flex gap-2">
							<svws-ui-button @click="downloadPDF" :is-loading class="mt-4">
								<svws-ui-spinner v-if="isLoading" spinning />
								<span v-else class="icon i-ri-printer-line" />
								Drucken
							</svws-ui-button>
							<svws-ui-button v-if="serverState.hasDev && createHtmlPreview"
								@click="openHtmlPreview" :is-loading class="mt-4">
								<svws-ui-spinner v-if="isLoading" spinning />
								<span v-else class="icon i-ri-eye-line" />
								Vorschau
							</svws-ui-button>
							<svws-ui-button v-if="serverState.hasDev && showJson" @click="downloadJSON('html')" :is-loading class="mt-4">
								JSON für HTML
							</svws-ui-button>
							<svws-ui-button v-if="serverState.hasDev && showJson" @click="downloadJSON('pdf')" :is-loading class="mt-4">
								JSON für PDF
							</svws-ui-button>
						</div>
					</template>
					<!-- E-Mail-Eingabefelder -->
					<template v-if="(parameter.ausgabeformatOptionen.contains(ReportingAusgabeformat.EMAIL.getId())) && (parameter.eMailDaten !== null) && reportingState.istEmailVersandErlaubt()">
						<div class="border-2 border-ui-25 rounded-md p-2 my-2">
							<div class="flex flex-col mb-2">
								<div class="font-bold">E-Mail-Versand</div>
								<div class="text-sm mt-1">Pro Datensatz werden die Dateien gemäß der obiger Einstellungen erzeugt und dann als E-Mail an die zugeordnete Person versendet.</div>
							</div>
							<div class="flex flex-col gap-4">
								<div class="flex flex-col gap-1">
									<svws-ui-text-input v-model="parameter.eMailDaten.betreff" placeholder="Betreff eingeben" />
									<svws-ui-textarea-input autoresize v-model="parameter.eMailDaten.text" placeholder="E-Mail-Text eingeben" />
								</div>
								<svws-ui-checkbox v-if="parameter.eMailDaten.istPrivateEmailAlternativeZulaessig" v-model="parameter.eMailDaten.istPrivateEmailAlternative">
									Private E-Mail-Adresse verwenden, wenn keine schulische E-Mail-Adresse vorhanden ist.
								</svws-ui-checkbox>
							</div>
						</div>
						<svws-ui-button @click="sendPdfByEmail" :is-loading>
							<svws-ui-spinner v-if="isLoading" spinning />
							<span v-else class="icon i-ri-mail-send-line" />
							E-Mails senden
						</svws-ui-button>
						<svws-ui-button v-if="serverState.hasDev && showJson" @click="downloadJSON('email')" :is-loading class="mt-4">
							JSON
						</svws-ui-button>
					</template>
					<div v-else-if="(parameter.ausgabeformatOptionen.contains(ReportingAusgabeformat.EMAIL.getId())) && (parameter.eMailDaten !== null)" class="border-2 border-ui-25 rounded-md p-2 my-2">
						<div class="font-bold">E-Mail-Versand</div>
						<div class="text-sm mt-1">
							<span class="icon icon-ui-caution i-ri-alert-line align-[-0.15em]" /> Sie besitzen nicht die erforderlichen Berechtigungen, um die Ausgabe als E-Mail zu versenden.
						</div>
					</div>
				<!-- Ende: E-Mail-Eingabefelder -->
				</div>
			</div>
			<div v-else>
				<svws-ui-textarea-input v-model="altParameter" />
				Achtung, die Buttons nur klicken, wenn die passende ausgabeformatOptionen gesetzt ist, sonst gibt es einen Fehler!
				<div class="text-left col-span-4 flex gap-2">
					<svws-ui-button @click="downloadPDF" :is-loading class="mt-4">
						<svws-ui-spinner v-if="isLoading" spinning />
						<span v-else class="icon i-ri-printer-line" />
						Drucken
					</svws-ui-button>
					<svws-ui-button v-if="serverState.hasDev && createHtmlPreview"
						@click="openHtmlPreview" :is-loading class="mt-4">
						<svws-ui-spinner v-if="isLoading" spinning />
						<span v-else class="icon i-ri-eye-line" />
						Vorschau
					</svws-ui-button>
					<svws-ui-button v-if="reportingState.istEmailVersandErlaubt()" @click="sendPdfByEmail" :is-loading>
						<svws-ui-spinner v-if="isLoading" spinning />
						<span v-else class="icon i-ri-mail-send-line" />
						E-Mails senden
					</svws-ui-button>
					<svws-ui-button @click="downloadJSONAusTextfeld" :is-loading>
						<span class="icon i-ri-save-3-line" />
						JSON speichern
					</svws-ui-button>
				</div>
			</div>
		</svws-ui-tab-bar>
	</div>
	<!-- HTML-Vorschau (rechte Spalte, nur in DEV mit verfügbarer Vorschau-API) -->
	<!-- <html-preview :html="previewHtml" v-if="serverState.hasDev && (createHtmlPreview !== undefined)" /> -->
	<div v-if="serverState.hasDev && createHtmlPreview" class="w-full sticky top-2 h-[calc(100vh-16rem)] flex flex-col">
		<div class="relative flex-1 min-h-0 overflow-hidden rounded-md border-2 border-ui-25 bg-white shadow-sm flex items-center justify-center">
			<iframe v-if="previewHtml !== ''" :srcdoc="previewHtml" sandbox="" class="absolute inset-0 w-full h-full border-0 bg-white" title="Reporting-Vorschau" />
			<div v-else class="text-black italic text-center p-8">
				Erstellen Sie eine Vorschau, um diese hier anzeigen zu lassen.
			</div>
		</div>
	</div>
</template>

<script setup lang="ts">

	import type { Component, ComputedRef } from "vue";
	import { computed, ref, watch, watchEffect } from "vue";

	import { ReportingFilterDefinition } from "@core/core/data/reporting/ReportingFilterDefinition";
	import { ReportingParameter } from "@core/core/data/reporting/ReportingParameter";
	import type { ReportingReportvorlageParameter } from "@core/core/data/reporting/ReportingReportvorlageParameter";
	import type { ReportingReportvorlageParameterGruppe } from "@core/core/data/reporting/ReportingReportvorlageParameterGruppe";
	import { ReportingReportvorlageParameterOption } from "@core/core/data/reporting/ReportingReportvorlageParameterOption";
	import { ReportingSortierungDefinition } from "@core/core/data/reporting/ReportingSortierungDefinition";
	import { ReportingAusgabeformat } from "@core/core/types/reporting/ReportingAusgabeformat";
	import { ReportingReportvorlage } from "@core/core/types/reporting/ReportingReportvorlage";
	import { ReportingReportvorlageParameterTyp } from "@core/core/types/reporting/ReportingReportvorlageParameterTyp";
	import { ReportingUIKomponentenTyp } from "@core/core/types/reporting/ReportingUIKomponentenTyp";
	import { ListUtils } from "@core/core/utils/ListUtils";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import type { ElementMitAnforderung } from "@ui/states/ReportingState";
	import { useReportingState } from "@ui/states/ReportingState";
	import { useServerState } from "@ui/states/ServerState";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import Checkbox from "@ui/ui/controls/SvwsUiCheckbox.vue";
	import InputNumber from "@ui/ui/controls/SvwsUiInputNumber.vue";
	import TextArea from "@ui/ui/controls/SvwsUiTextareaInput.vue";
	import Input from "@ui/ui/controls/SvwsUiTextInput.vue";
	import type { TabData } from "@ui/ui/nav/TabManager";
	import { TabManager } from "@ui/ui/nav/TabManager";

	const props = defineProps<{
		showJson?: boolean;
		reportvorlage?: ReportingReportvorlage;
		idHauptdatenObjekt?: number;
		idsHauptdaten?: Iterable<number>;
		idsDetaildaten?: Iterable<number>;
		ausgabeformat?: number;
		createHtmlPreview?: boolean;
	}>();

	const reportingState = useReportingState();
	const serverState = useServerState();


	/** Der Berechtigungs-Hinweis für einen wegen fehlender Kompetenz deaktivierten Parameter. */
	function parameterBerechtigungText(gruppe: ReportingReportvorlageParameterGruppe, vp: ReportingReportvorlageParameter): string {
		const namen = [...reportingState.fehlendeKompetenzNamen(gruppe.uiErforderlicheKompetenzen), ...reportingState.fehlendeKompetenzNamen(vp.uiErforderlicheKompetenzen)];
		return "Es fehlt die Berechtigung: " + namen.join(" oder ");
	}

	/** Der Berechtigungs-Hinweis für eine wegen fehlender Kompetenz deaktivierte Sortier- oder Filtergruppe. */
	function gruppeBerechtigungText(gruppe: ElementMitAnforderung): string {
		return "Es fehlt die Berechtigung: " + reportingState.fehlendeKompetenzNamen(gruppe.uiErforderlicheKompetenzen).join(" oder ");
	}

	/** Setzt alle aktiven und sichtbaren Checkboxen einer Gruppe auf den angegebenen Wert (deaktivierte/ausgeblendete werden übersprungen). */
	function setzeAlleCheckboxen(gruppe: ReportingReportvorlageParameterGruppe, wert: boolean): void {
		const params = checkboxes.value.get(gruppe.name);
		if (params === undefined) {
			return;
		}
		for (const vp of params) {
			if (reportingState.istParameterSichtbar(gruppe, vp) && reportingState.istParameterAktiv(gruppe, vp)) {
				parameterWert(vp).value = wert;
			}
		}
	}

	const tabs = computed<TabData[]>(() => [
		{ name: "eingabe", text: "Eingabe", hide: !props.showJson },
		{ name: "json", text: "JSON", hide: !props.showJson },
	]);

	async function setTab(tab: TabData) {
		selectedRoute.value = tab;
	}

	const tabManager = new TabManager(tabs.value, tabs.value[0], setTab);
	const selectedRoute = ref(tabs.value[0]);

	const isLoading = ref<boolean>(false);
	const previewHtml = ref<string>('');
	const logs = ref<List<string | null>>();
	const status = ref<boolean>();
	const localReportvorlage = ref<ReportingReportvorlage>();
	const localIdHauptdatenObjekt = ref<number>(-1);
	const localIdsHauptdaten = ref<string>("");
	const localIdsDetaildaten = ref<string>("");
	const parameter = ref<ReportingParameter>(new ReportingParameter());
	const altParameter = ref<string>();

	/** Die Vorlagen, die an dieser Schulform und im aktuellen ServerMode genutzt werden dürfen. Versorgt die Auswahlliste und die Vorauswahl, damit keine
	 * ausgeblendete Vorlage vorausgewählt wird. */
	const zulaessigeReportvorlagen = ReportingReportvorlage.values()
		.filter(vorlage => reportingState.istSchulformZulaessig(vorlage) && reportingState.istServerModeZulaessig(vorlage));

	watch(() => props.reportvorlage, () => {
			localReportvorlage.value = props.reportvorlage;
			if (localReportvorlage.value === undefined) {
				localReportvorlage.value = zulaessigeReportvorlagen.at(0);
			}
		},
		{ immediate: true });

	watchEffect(() => {
		const vorlage = localReportvorlage.value;
		if (vorlage === undefined) {
			parameter.value = new ReportingParameter();
		} else {
			parameter.value = reportingState.createParameter(vorlage);
		}
	});

	const sortierungGruppen = computed(() => {
		const list = [];
		for (const gruppe of parameter.value.sortierungDefinitionenGruppen) {
			if (reportingState.istSichtbar(gruppe) && !gruppe.sortierungDefinitionenOptionen.isEmpty()) {
				list.push(gruppe);
			}
		}
		return list;
	});

	const filterGruppen = computed(() => {
		const list = [];
		for (const gruppe of parameter.value.filterDefinitionenGruppen) {
			if (reportingState.istSichtbar(gruppe) && !gruppe.filterDefinitionenOptionen.isEmpty()) {
				list.push(gruppe);
			}
		}
		return list;
	});


	const mapSelectManagerSortierung = computed<Map<string, SelectManager<ReportingSortierungDefinition>>>(() => {
		const map = new Map<string, SelectManager<ReportingSortierungDefinition>>();
		for (const gruppe of parameter.value.sortierungDefinitionenGruppen) {
			if (gruppe.sortierungDefinitionen.isEmpty() && !gruppe.sortierungDefinitionenOptionen.isEmpty()) {
				gruppe.sortierungDefinitionen.add(gruppe.sortierungDefinitionenOptionen.get(0));
			}
			map.set(gruppe.bezeichnung, new SelectManager({
				options: gruppe.sortierungDefinitionenOptionen,
				selectionDisplayText: (option): string => option.bezeichnung,
				optionDisplayText: (option): string => option.bezeichnung,
			}));
		}
		return map;
	});

	const mapSelectManagerFilter = computed<Map<string, SelectManager<ReportingFilterDefinition>>>(() => {
		const map = new Map<string, SelectManager<ReportingFilterDefinition>>();
		for (const gruppe of parameter.value.filterDefinitionenGruppen) {
			map.set(gruppe.bezeichnung, new SelectManager({
				options: gruppe.filterDefinitionenOptionen,
				selectionDisplayText: (option): string => option.bezeichnung,
				optionDisplayText: (option): string => option.bezeichnung,
			}));
		}
		return map;
	});

	const ausgabeSelectManager = computed(() => {
		return new SelectManager({
			options: parameter.value.ausgabeformatOptionen,
			selectionDisplayText: (option) => ReportingAusgabeformat.getByID(option)?.name() ?? '—',
			optionDisplayText: (option) => ReportingAusgabeformat.getByID(option)?.name() ?? '—',
		});
	});


	function filterUpdate(list: Iterable<ReportingFilterDefinition> | null | undefined, selected: List<ReportingFilterDefinition>) {
		selected.clear();
		if ((list === undefined) || (list === null)) {
			return;
		}
		for (const item of list) {
			selected.add(item);
		}
	}

	const checkboxes: ComputedRef<Map<string, ReportingReportvorlageParameter[]>> = computed(() => {
		const map = new Map<string, ReportingReportvorlageParameter[]>();
		for (const gruppe of parameter.value.reportvorlageParameterGruppen) {
			const arr = map.get(gruppe.name) ?? [];
			for (const parameter of gruppe.reportvorlageParameter) {
				if (parameter.typ === ReportingReportvorlageParameterTyp.BOOLEAN.getId()) {
					arr.push(parameter);
				}
			}
			map.set(gruppe.name, arr);
		}
		return map;
	});

	const parameterWert = (vp: ReportingReportvorlageParameter) => computed({
		get: () => {
			const type = ReportingUIKomponentenTyp.getByID(vp.uiKomponentenTyp);
			switch (type.name()) {
				case "INPUT":
				case "TEXTAREA":
					return vp.wert;
				case "NUMBERPICKER":
					return Number.parseInt(vp.wert);
				case "DATEPICKER":
					return Date.parse(vp.wert);
				case "CHECKBOX":
				default:
					return vp.wert === "true";
			}
		},
		set: (value) => vp.wert = value.toString(),
	});

	/** Ein Optionsparameter erlaubt nur feste Werte und erscheint deshalb als Select statt als freie Eingabe. */
	function istOptionsParameter(vp: ReportingReportvorlageParameter): boolean {
		return !vp.optionen.isEmpty();
	}

	/** Je Optionsparameter ein SelectManager. Die Optionen bleiben unsortiert, weil ihre Reihenfolge aus der Vorlage stammt. */
	const mapSelectManagerOptionen = computed<Map<string, SelectManager<ReportingReportvorlageParameterOption>>>(() => {
		const map = new Map<string, SelectManager<ReportingReportvorlageParameterOption>>();
		for (const gruppe of parameter.value.reportvorlageParameterGruppen) {
			for (const vp of gruppe.reportvorlageParameter) {
				if (istOptionsParameter(vp)) {
					map.set(vp.name, new SelectManager({
						options: vp.optionen,
						sort: 'unsorted',
						selectionDisplayText: (option): string => option.bezeichnung,
						optionDisplayText: (option): string => option.bezeichnung,
					}));
				}
			}
		}
		return map;
	});

	function gewaehlteOption(vp: ReportingReportvorlageParameter): ReportingReportvorlageParameterOption | null {
		for (const option of vp.optionen) {
			if (option.wert === vp.wert) {
				return option;
			}
		}
		return null;
	}

	function setzeOption(vp: ReportingReportvorlageParameter, option: unknown): void {
		if (option instanceof ReportingReportvorlageParameterOption) {
			vp.wert = option.wert;
		}
	}

	const listHauptdaten = computed(() => {
		const list = new ArrayList<number>();
		const iterable = props.idsHauptdaten === undefined ? localIdsHauptdaten.value.split(',') : props.idsHauptdaten;
		for (const id of iterable) {
			list.add(Number(id));
		}
		return list;
	});

	const listDetaildaten = computed(() => {
		const list = new ArrayList<number>();
		const iterable = props.idsDetaildaten === undefined ? localIdsDetaildaten.value.split(',') : props.idsDetaildaten;
		for (const id of iterable) {
			list.add(Number(id));
		}
		return list;
	});

	function inputComponent(vp: ReportingReportvorlageParameter): Component {
		const type = ReportingUIKomponentenTyp.getByID(vp.uiKomponentenTyp);
		switch (type.name()) {
			case "INPUT":
				return Input;
			case "NUMBERPICKER":
				return InputNumber;
			case "DATEPICKER":
				return Input;
			case "TEXTAREA":
				return TextArea;
			case "CHECKBOX":
			default:
				return Checkbox;
		}
	}

	function getInputType(typ: number): 'date' | 'datetime-local' | '' {
		const inputTyp = ReportingReportvorlageParameterTyp.getByID(typ);
		if (ReportingReportvorlageParameterTyp.DATUM === inputTyp) {
			return 'date';
		} else if (ReportingReportvorlageParameterTyp.DATUM_UHRZEIT === inputTyp) {
			return 'datetime-local';
		} else {
			return '';
		}
	}

	const reportvorlageSelectManager = new SelectManager({
		options: zulaessigeReportvorlagen,
		selectionDisplayText: option => option.getBezeichnung(),
		optionDisplayText: option => option.getBezeichnung(),
	});

	async function downloadJSON(type: 'html' | 'pdf' | 'email') {
		parameter.value.idHauptdatenObjekt = (props.idHauptdatenObjekt !== undefined && props.idHauptdatenObjekt >= 0) ? props.idHauptdatenObjekt : localIdHauptdatenObjekt.value;
		parameter.value.idsHauptdaten = listHauptdaten.value;
		parameter.value.idsDetaildaten = listDetaildaten.value;
		if (type === 'html') {
			parameter.value.ausgabeformat = ReportingAusgabeformat.HTML.getId();
		} else if (type === 'pdf') {
			parameter.value.ausgabeformat = ReportingAusgabeformat.PDF.getId();
		} else {
			parameter.value.ausgabeformat = ReportingAusgabeformat.EMAIL.getId();
		}
		await reportingState.createJSONReportingParameter(parameter.value);
	}

	async function downloadJSONAusTextfeld() {
		if (altParameter.value === undefined) {
			return;
		}
		await reportingState.createJSONReportingParameter(ReportingParameter.transpilerFromJSON(altParameter.value));
	}

	async function downloadPDF() {
		isLoading.value = true;
		parameter.value.idHauptdatenObjekt = (props.idHauptdatenObjekt !== undefined && props.idHauptdatenObjekt >= 0) ? props.idHauptdatenObjekt : localIdHauptdatenObjekt.value;
		parameter.value.idsHauptdaten = listHauptdaten.value;
		parameter.value.idsDetaildaten = listDetaildaten.value;
		if ((selectedRoute.value.name === 'json') && (altParameter.value !== undefined)) {
			parameter.value = ReportingParameter.transpilerFromJSON(altParameter.value);
		}
		try {
			await reportingState.createPDFReport(parameter.value);
		} finally {
			isLoading.value = false;
		}
	}

	async function openHtmlPreview() {
		if (!props.createHtmlPreview) {
			return;
		}
		isLoading.value = true;
		parameter.value.idHauptdatenObjekt = (props.idHauptdatenObjekt !== undefined && props.idHauptdatenObjekt >= 0) ? props.idHauptdatenObjekt : localIdHauptdatenObjekt.value;
		parameter.value.idsHauptdaten = listHauptdaten.value;
		parameter.value.idsDetaildaten = listDetaildaten.value;
		if ((selectedRoute.value.name === 'json') && (altParameter.value !== undefined)) {
			parameter.value = ReportingParameter.transpilerFromJSON(altParameter.value);
		}
		parameter.value.ausgabeformat = ReportingAusgabeformat.HTML.getId();
		try {
			previewHtml.value = await reportingState.createHTMLReport(parameter.value);
		} finally {
			isLoading.value = false;
		}
	}

	async function sendPdfByEmail() {
		isLoading.value = true;
		parameter.value.idHauptdatenObjekt = (props.idHauptdatenObjekt !== undefined && props.idHauptdatenObjekt >= 0) ? props.idHauptdatenObjekt : localIdHauptdatenObjekt.value;
		parameter.value.idsHauptdaten = listHauptdaten.value;
		parameter.value.idsDetaildaten = listDetaildaten.value;
		try {
			const result = await reportingState.createEMailReport(parameter.value);
			status.value = result.success;
			logs.value = result.log;
		} finally {
			isLoading.value = false;
		}
	}

</script>
