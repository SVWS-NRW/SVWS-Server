<template>
	<div class="page page-flex-row max-w-440">
		<Teleport to=".svws-sub-nav-target" v-if="hatUpdateKompetenz" defer>
			<svws-ui-sub-nav :focus-switching-enabled :focus-help-visible>
				<svws-ui-button :disabled="apiStatus.pending" type="transparent" title="Planung importieren" @click="showModalImport = true"><span class="icon i-ri-download-2-line" /> Importieren…</svws-ui-button>
				<s-laufbahnplanung-import-modal v-model:show="showModalImport" multiple :import-laufbahnplanung />
				<svws-ui-button :disabled="apiStatus.pending" type="transparent" title="Planung exportieren" @click="export_laufbahnplanung"><span class="icon i-ri-upload-2-line" />Exportiere {{ auswahl.length > 0 ? 'Auswahl':'alle' }}</svws-ui-button>
				<s-modal-laufbahnplanung-alle-fachwahlen-zuruecksetzen :gost-jahrgangsdaten="jahrgangsdaten" :reset-fachwahlen="resetFachwahlenAlle" :selected="auswahl" />
				<s-modal-laufbahnplanung-alle-fachwahlen-loeschen :reset-auswahl :loeschen-fachwahlen-selected :selected="auswahl" />
			</svws-ui-sub-nav>
		</Teleport>
		<Teleport to=".svws-ui-header--actions" defer>
			<svws-ui-button-select type="secondary" :dropdown-actions :disabled="apiStatus.pending">
				<template #icon> <svws-ui-spinner spinning v-if="apiStatus.pending" /> <span class="icon i-ri-printer-line" v-else /> </template>
			</svws-ui-button-select>
		</Teleport>
		<div class="min-w-160 h-full flex flex-col gap-y-6">
			<div class="flex flex-row items-center justify-between">
				<div class="flex flex-col gap-y-1">
					<svws-ui-checkbox type="toggle" :model-value="filterFehler()" @update:model-value="setFilterFehler">Nur Fehler</svws-ui-checkbox>
					<svws-ui-checkbox type="toggle" :model-value="filterExterne()" @update:model-value="setFilterExterne">Externe ausblenden</svws-ui-checkbox>
					<svws-ui-checkbox type="toggle" :model-value="filterNurMitFachwahlen()" @update:model-value="setFilterNurMitFachwahlen">Nur mit Fachwahlen</svws-ui-checkbox>
					<svws-ui-checkbox type="toggle" :model-value="filterNeuaufnahmen()" @update:model-value="setFilterNeuaufnahmen">Neuaufnahmen</svws-ui-checkbox>
				</div>
				<svws-ui-radio-group class="radio--row">
					<svws-ui-radio-option v-model="art" value="ef1" name="ef1" label="EF.1" />
					<svws-ui-radio-option v-model="art" value="gesamt" name="gesamt" label="Gesamt" />
				</svws-ui-radio-group>
			</div>
			<svws-ui-table :items="dataSorted" :no-data="filtered.isEmpty()" no-data-html="Keine Laufbahnfehler gefunden."
				clickable v-model:clicked="schueler" :columns selectable v-model="auswahl" scroll count v-model:sort-by-and-order="sortByAndOrder">
				<template #header(linkToSchueler)>
					<span class="icon i-ri-group-line" />
				</template>
				<template #header(ergebnis)>
					<svws-ui-tooltip class="w-6">
						<span class="icon i-ri-alert-line -my-1 -mx-0.5" />
						<template #content>
							Anzahl der Fehler insgesamt
						</template>
					</svws-ui-tooltip>
				</template>
				<template #cell(linkToSchueler)="{ rowData }">
					<button type="button" @click.stop="gotoLaufbahnplanung(rowData.schueler.id)" class="button button--icon" title="Zur Laufbahnplanung">
						<span class="icon i-ri-link" />
					</button>
				</template>
				<template #cell(name)="{rowData}">
					<span class="line-clamp-1 leading-tight -my-0.5 break-all">{{ rowData.schueler.nachname }}, {{ rowData.schueler.vorname }}</span>
					<span v-if="mapWiederholungen().get(rowData.schueler.id)?.wechselVollzogen === false" class="icon-sm i-ri-arrow-go-back-fill icon-ui-danger ml-2 inline-block shrink-0" title="Geplante Wiederholung zweier GOSt-Halbjahre" />
					<span v-if="rowData.schueler.status !== 2" class="svws-ui-badge text-sm font-bold mt-0 ml-1 bg-ui-50 text-ui-100">
						{{ SchuelerStatus.data().getEintragByID(rowData.schueler.status)?.text ?? '—' }}
					</span>
				</template>
				<template #cell(beratung)="{rowData}">
					{{ (rowData.beratungsDatum === null) ? '—' : new Date(rowData.beratungsDatum).toLocaleDateString("de-DE", {year: "numeric", month: "2-digit", day: "2-digit",}) }}
				</template>
				<template #cell(ruecklauf)="{rowData}">
					{{ (rowData.ruecklaufDatum === null) ? '—' : new Date(rowData.ruecklaufDatum).toLocaleDateString("de-DE", {year: "numeric", month: "2-digit", day: "2-digit",}) }}
				</template>
				<template #cell(hinweise)="cell">
					<span v-if="counterAnzahlOderWochenstunden(cell.rowData.ergebnis.fehlercodes) > 0" class="opacity-75 -my-0.5"><span class="icon i-ri-information-line" /></span>
				</template>
				<template #cell(ergebnis)="{rowData}">
					<span v-if="!rowData.hatFachwahlen">
						<svws-ui-tooltip>
							<span class="icon icon-ui-danger i-ri-alert-line -my-1" />
							<template #content>
								Es liegen derzeit noch keine Fachwahlen vor.
							</template>
						</svws-ui-tooltip>
					</span>
					<span :class="counter(rowData.ergebnis.fehlercodes) === 0 ? 'opacity-25' : ''">{{ counter(rowData.ergebnis.fehlercodes) }}</span>
				</template>
			</svws-ui-table>
		</div>
		<div v-if="!filtered.isEmpty() && schueler" class="min-w-120 h-full overflow-y-hidden flex flex-col">
			<div class="flex flex-col mb-4">
				<log-box :logs :status="statusAction">
					<template #button>
						<svws-ui-button v-if="statusAction !== undefined" type="transparent" @click="clearLog" title="Log verwerfen">Log verwerfen</svws-ui-button>
					</template>
				</log-box>
			</div>
			<div class="flex flex-row w-full mb-2">
				<div class="grow">
					<svws-ui-tooltip :indicator="false">
						<span class="text-headline-md" title="Zur Laufbahnplanung">{{ `${schueler?.schueler?.vorname} ${schueler?.schueler?.nachname}` }}</span>
						<template #content>
							ID: {{ schueler?.schueler?.id || '' }}
						</template>
					</svws-ui-tooltip>
				</div>
				<div>
					<div class="flex flex-col">
						<svws-ui-button type="transparent" @click="gotoLaufbahnplanung(schueler?.schueler?.id || 0)"><span class="icon i-ri-link" />Zur Laufbahnplanung</svws-ui-button>
						<svws-ui-button type="transparent" @click="gotoSprachenfolge(schueler?.schueler?.id || 0)"><span class="icon i-ri-link" />Zur Sprachenfolge</svws-ui-button>
					</div>
				</div>
			</div>
			<div class="h-full grow overflow-y-auto flex flex-col">
				<div class="pb-2">
					<s-laufbahnplanung-fehler :fehlerliste="() => schueler.ergebnis.fehlercodes" :pruefungs-art="gostBelegpruefungsArt" />
				</div>
				<div>
					<s-laufbahnplanung-informationen :fehlerliste="() => schueler.ergebnis.fehlercodes" />
				</div>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef } from 'vue';

	import { SchuelerStatus } from '@core/asd/types/schueler/SchuelerStatus';
	import type { GostBelegpruefungErgebnisFehler } from '@core/core/abschluss/gost/GostBelegpruefungErgebnisFehler';
	import { GostBelegpruefungsArt } from '@core/core/abschluss/gost/GostBelegpruefungsArt';
	import { GostBelegungsfehlerArt } from '@core/core/abschluss/gost/GostBelegungsfehlerArt';
	import { GostBelegpruefungsErgebnisse } from '@core/core/data/gost/GostBelegpruefungsErgebnisse';
	import { BenutzerKompetenz } from '@core/core/types/benutzer/BenutzerKompetenz';
	import { ReportingReportvorlage } from '@core/core/types/reporting/ReportingReportvorlage';
	import { ArrayList } from '@core/java/util/ArrayList';
	import type { List } from '@core/java/util/List';
	import { useAbschnittState } from '@ui/states/AbschnittState';
	import { useApiStatusState } from "@ui/states/ApiStatusState";
	import { useBenutzerState } from '@ui/states/BenutzerState';
	import { useReportingState } from '@ui/states/ReportingState';
	import type { DataTableColumn, SortByAndOrder } from '@ui/types';
	import { useRegionSwitch } from '@ui/ui/composables/useRegionSwitch';

	import type { GostLaufbahnfehlerProps } from "./SGostLaufbahnfehlerProps";

	const props = defineProps<GostLaufbahnfehlerProps>();
	const apiStatus = useApiStatusState();
	const benutzerState = useBenutzerState();
	const reportingState = useReportingState();

	const abschnittState = useAbschnittState();
	const logs = ref<List<string | null> | undefined>();
	const statusAction = ref<boolean | undefined>();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const hatUpdateKompetenz = computed<boolean>(() => {
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_ALLGEMEIN)
			|| (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_FUNKTIONSBEZOGEN)
				&& benutzerState.kompetenzenAbiturjahrgaenge.has(props.jahrgangsdaten().abiturjahr));
	});

	const columns: DataTableColumn[] = [
		{ key: "linkToSchueler", label: " ", fixedWidth: 1.75, align: "center" },
		{ key: 'name', label: 'Name, Vorname', span: 2, sortable: true },
		{ key: 'beratung', labe: 'Beratung', fixedWidth: 5.5, align: "center", sortable: true },
		{ key: 'ruecklauf', labe: 'Rücklauf', fixedWidth: 5.5, align: "center", sortable: true },
		{ key: 'hinweise', label: 'K/WS', tooltip: 'Gibt an, ob Hinweise zu der Anzahl von Kursen oder Wochenstunden vorliegen', fixedWidth: 3.5, align: 'center' },
		{ key: 'ergebnis', label: 'Fehler', tooltip: 'Anzahl der Fehler insgesamt', fixedWidth: 3.5, align: 'right', sortable: true },
	];
	const sortByAndOrder = ref<SortByAndOrder | undefined>();

	const dataSorted = computed(() => {
		const temp = sortByAndOrder.value;
		if (temp === undefined) {
			return filtered.value;
		}
		const arr = [...filtered.value];
		arr.sort((a, b) => {
			switch (temp.key) {
				case 'name':
					return a.schueler.nachname.localeCompare(b.schueler.nachname, "de-DE");
				case 'beratung':
					return a.beratungsDatum?.localeCompare(b.beratungsDatum ?? '', "de-DE") ?? 0;
				case 'ruecklauf':
					return a.ruecklaufDatum?.localeCompare(b.ruecklaufDatum ?? '', "de-DE") ?? 0;
				default:
					return 0;
			}
		});
		return temp.order === true ? arr : arr.reverse();
	});

	const showModalImport = ref<boolean>(false);

	const filtered = computed<List<GostBelegpruefungsErgebnisse>>(() => {
		if (!props.filterFehler() && !props.filterExterne() && !props.filterNurMitFachwahlen() && !props.filterNeuaufnahmen()) {
			return props.listBelegpruefungsErgebnisse();
		}
		const a: List<GostBelegpruefungsErgebnisse> = new ArrayList();
		for (const e of props.listBelegpruefungsErgebnisse()) {
			let erlaubt = true;
			if (props.filterFehler() && e.ergebnis.erfolgreich) {
				erlaubt = false;
			}
			if ((props.filterExterne()) && (SchuelerStatus.data().getWertByID(e.schueler.status) === SchuelerStatus.EXTERN)) {
				erlaubt = false;
			}
			if (props.filterNurMitFachwahlen() && !e.hatFachwahlen) {
				erlaubt = false;
			}
			if (props.filterNeuaufnahmen() && (SchuelerStatus.data().getWertByID(e.schueler.status) !== SchuelerStatus.NEUAUFNAHME)) {
				erlaubt = false;
			}
			if (erlaubt) {
				a.add(e);
			}
		}
		return a;
	});

	const ids = ref(new Set<number>());
	const auswahl = computed<GostBelegpruefungsErgebnisse[]>({
		get: () => {
			const list = [];
			for (const s of filtered.value) {
				if (ids.value.has(s.schueler.id)) {
					list.push(s);
				}
			}
			return list;
		},
		set: (value) => {
			ids.value.clear();
			for (const s of value) {
				ids.value.add(s.schueler.id);
			}
		},
	});

	function resetAuswahl() {
		auswahl.value = [];
	}

	const schueler_state = shallowRef<GostBelegpruefungsErgebnisse>();
	const schueler = computed<GostBelegpruefungsErgebnisse>({
		get: () => (schueler_state.value !== undefined) && filtered.value.contains(schueler_state.value)
			? schueler_state.value
			: filtered.value.isEmpty() ? new GostBelegpruefungsErgebnisse() : filtered.value.get(0),
		set: (value) => schueler_state.value = value,
	});

	const art = computed<'ef1' | 'gesamt' | 'auto'>({
		get: () => {
			return props.gostBelegpruefungsArt() === GostBelegpruefungsArt.EF1 ? 'ef1' : 'gesamt';
		},
		set: (value) => {
			if (value === 'auto') {
				return;
			}
			void props.setGostBelegpruefungsArt(value === 'ef1' ? GostBelegpruefungsArt.EF1 : GostBelegpruefungsArt.GESAMT);
		},
	});

	function counter(fehlercodes: List<GostBelegpruefungErgebnisFehler> | undefined): number {
		if (fehlercodes === undefined) {
			return 0;
		}
		let res = 0;
		for (const fehler of fehlercodes) {
			if (GostBelegungsfehlerArt.fromKuerzel(fehler.art) !== GostBelegungsfehlerArt.HINWEIS) {
				res++;
			}
		}
		return res;
	}

	function counterAnzahlOderWochenstunden(fehlercodes: List<GostBelegpruefungErgebnisFehler> | undefined): number {
		if (fehlercodes === undefined) {
			return 0;
		}
		let res = 0;
		for (const fehler of fehlercodes) {
			if ((GostBelegungsfehlerArt.fromKuerzel(fehler.art) === GostBelegungsfehlerArt.HINWEIS) &&
				(fehler.code.startsWith("WST") || fehler.code.startsWith("ANZ"))) {
				res++;
			}
		}
		return res;
	}

	const dropdownActions = computed(() => {
		const actions = [
			{ text: `Laufbahnwahlbogen (gesamt)`, action: () => downloadPDF("Laufbahnwahlbogen", false, false, false, false, 'pdf'), default: true },
			{ text: `Laufbahnwahlbogen (einzeln)`, action: () => downloadPDF("Laufbahnwahlbogen", false, false, false, true, 'pdf') },
			{ text: `Laufbahnwahlbogen (gesamt, nur Belegung)`, action: () => downloadPDF("Laufbahnwahlbogen", true, false, false, false, 'pdf') },
			{ text: `Laufbahnwahlbogen (einzeln, nur Belegung)`, action: () => downloadPDF("Laufbahnwahlbogen", true, false, false, true, 'pdf') },
		];
		if (reportingState.istEmailVersandErlaubt()) {
			actions.push({ text: `E-Mail mit Laufbahnwahlbogen`, action: () => downloadPDF("Laufbahnwahlbogen", false, false, false, false, 'email') },
				{ text: `E-Mail mit Laufbahnwahlbogen (nur Belegung)`, action: () => downloadPDF("Laufbahnwahlbogen", true, false, false, false, 'email') });
		}
		actions.push({ text: `Ergebnisliste (nur Summen)`, action: () => downloadPDF("Ergebnisliste", false, false, false, false, 'pdf') },
			{ text: `Ergebnisliste (nur Summen und Fehler)`, action: () => downloadPDF("Ergebnisliste", false, true, false, false, 'pdf') },
			{ text: `Ergebnisliste (vollständig)`, action: () => downloadPDF("Ergebnisliste", false, true, true, false, 'pdf') });

		return actions;
	});

	async function downloadPDF(vorlage: string, nurBelegung: boolean, mitFehlern: boolean, mitHinweisen: boolean, einzelausgabe: boolean, type: 'pdf' | 'email') {
		const list = new ArrayList<number>();
		if (auswahl.value.length > 0) {
			for (const e of filtered.value) {
				if (auswahl.value.includes(e)) {
					list.add(e.schueler.id);
				}
			}
		}
		if (list.isEmpty()) {
			list.add(schueler.value.schueler.id);
		}

		const reportvorlage = vorlage === "Laufbahnwahlbogen"
			? ReportingReportvorlage.SCHUELER_V_GOST_LAUFBAHNPLANUNG_WAHLBOGEN
			: ReportingReportvorlage.SCHUELER_V_GOST_LAUFBAHNPLANUNG_ERGEBNISUEBERSICHT;

		const reportingParameter = reportvorlage.getReportingParameter();
		// Wiederholer werden so gedruckt, wie die Liste dieses Jahrgangs sie zeigt
		reportvorlage.setReportingParameterVorlageparameter(reportingParameter, "abiturjahrgangPlanung", props.jahrgangsdaten().abiturjahr.toString());

		if (vorlage === "Laufbahnwahlbogen") {
			reportvorlage.setReportingParameterVorlageparameter(reportingParameter, "nurBelegteFaecher", nurBelegung.toString());
			reportvorlage.setReportingParameterVorlageparameter(reportingParameter, "einzelausgabeDaten", einzelausgabe.toString());
		} else {
			reportvorlage.setReportingParameterVorlageparameter(reportingParameter, "mitFehlernKommentaren", mitFehlern.toString());
			reportvorlage.setReportingParameterVorlageparameter(reportingParameter, "mitHinweisen", mitHinweisen.toString());
		}

		reportingParameter.idsHauptdaten = list;
		reportingParameter.idSchuljahresabschnitt = abschnittState.auswahl.id;
		if (type === 'pdf') {
			await reportingState.createPDFReport(reportingParameter);
		} else {
			const result = await reportingState.createEMailReport(reportingParameter);
			statusAction.value = result.success;
			logs.value = result.log;
		}
	}

	async function export_laufbahnplanung() {
		const list = new ArrayList<number>();
		const arr = auswahl.value.length > 0 ? auswahl.value : filtered.value;
		for (const s of arr) {
			list.add(s.schueler.id);
		}
		const { data, name } = await props.exportLaufbahnplanung(list);
		const link = document.createElement("a");
		link.href = URL.createObjectURL(data);
		link.download = name;
		link.target = "_blank";
		link.click();
		URL.revokeObjectURL(link.href);
	}

	function clearLog() {
		logs.value = undefined;
		statusAction.value = undefined;
	}

</script>
