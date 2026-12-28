<template>
	<ui-table-grid :manager="() => gridManager" name="Kursunterricht" hide-selection class="w-full max-w-full [&_tbody_td]:content-center">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row }">
			<td class="text-left">
				<button type="button" class="inline-flex items-center gap-1" :title="`Zum Kurs ${row.kurs.kuerzel}`" @click="unterrichtsdaten.gotoKurs(row.kurs.id)">
					<span class="icon-sm i-ri-link" />
					{{ row.kurs.kuerzel }}
				</button>
			</td>
			<td class="text-left">{{ unterrichtsdaten.getKuerzelFach(row.kurs.idFach) }}</td>
			<td class="text-left">
				<ui-select v-if="unterrichtsdaten.hatKompetenzKurse && unterrichtsdaten.canChangeKursart" headless :removable="false" :title="`Kursart im Kurs ${row.kurs.kuerzel}`"
					:model-value="(row.kurs.kursartAllg === '') ? null : row.kurs.kursartAllg" :manager="kursartManager" :disabled="isLoading"
					@update:model-value="(value: string | null | undefined) => selectKursart(row, value ?? null)" />
				<template v-else>{{ row.kurs.kursartAllg }}</template>
			</td>
			<td>{{ unterrichtsdaten.getJahrgangKurs(row.kurs) }}</td>
			<td>{{ [...row.kurs.schienen].join(", ") }}</td>
			<td class="text-left">
				<ui-select v-if="unterrichtsdaten.hatKompetenzKurse" headless :title="`Kursleitung im Kurs ${row.kurs.kuerzel}`"
					:model-value="unterrichtsdaten.getLehrkraft(row.kurs.idLehrer)" :manager="lehrerManager" :disabled="isLoading"
					@update:model-value="(value: LehrerListeEintrag | null | undefined) => selectKursleitung(row, value ?? null)" />
				<template v-else>{{ unterrichtsdaten.getKuerzelLehrer(row.kurs.idLehrer) || "—" }}</template>
			</td>
			<td class="text-left">{{ [...row.kurs.weitereLehrer].map(l => unterrichtsdaten.getKuerzelLehrer(l.idLehrer)).join(", ") }}</td>
			<td class="text-right">{{ row.kurs.wochenstunden }}</td>
			<td>
				<!-- Die Zellen der Tabelle sind Block-Elemente, daher steht der Hinweis in einem eigenen Flex-Container hinter der Anzahl -->
				<div class="flex justify-end items-center gap-1">
					<button type="button" class="inline-flex items-center gap-1" :title="unterrichtsdaten.hatKompetenzUnterricht ? 'Schüler des Kurses anzeigen und bearbeiten' : 'Schüler des Kurses anzeigen'" @click="idKursSchueler = row.kurs.id">
						{{ row.schueler.length }} / {{ row.schueler.length + row.schuelerAndereKlassen.length }}
						<span class="icon-sm i-ri-eye-line" />
					</button>
					<!-- Der Platz für den Hinweis bleibt auch ohne Hinweis frei, damit die Anzahlen untereinander stehen -->
					<div class="w-4 shrink-0 flex">
						<ui-validation-tooltip v-if="row.validation.hasFehler" :validation-result="row.validation" />
					</div>
				</div>
			</td>
			<td>
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzKurse" :actions="getRowActions(row)" />
			</td>
		</template>
		<template #footer>
			<td class="col-span-9 pl-1 text-left text-ui-secondary bg-ui-neutral">{{ (rows.length === 0) ? "Die Schüler der Klasse sind in keinem Kurs." : "" }}</td>
			<td class="pr-1 py-1 bg-ui-neutral">
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzUnterricht" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<klassen-unterrichte-kursunterricht-modal v-if="showModalAnlegen" :show="true" @update:show="showModalAnlegen = false" />
	<klassen-unterrichte-entfernen-modal v-if="rowEntfernen !== null" :show="true" @update:show="rowEntfernen = null" :row="rowEntfernen" />
	<svws-ui-modal v-if="kursleitungNeu !== null" :show="true" @update:show="kursleitungNeu = null" size="small">
		<template #modalTitle>Kursleitung im Kurs {{ kursleitungNeu.row.kurs.kuerzel }} ändern</template>
		<template #modalDescription>
			In dem Kurs sind auch {{ kursleitungNeu.row.schuelerAndereKlassen.length }} Schüler anderer Klassen. Die Änderung der Kursleitung
			gilt für den gesamten Kurs und damit auch für diese Schüler.
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="kursleitungNeu = null">Abbrechen</svws-ui-button>
			<svws-ui-button @click="confirmKursleitung">Kursleitung ändern</svws-ui-button>
		</template>
	</svws-ui-modal>
	<svws-ui-modal v-if="kursartNeu !== null" :show="true" @update:show="kursartNeu = null" size="small">
		<template #modalTitle>Kursart im Kurs {{ kursartNeu.row.kurs.kuerzel }} in {{ kursartNeu.kursart }} ändern</template>
		<template #modalDescription>
			<div class="flex flex-col gap-2">
				<div v-if="kursartNeu.row.schuelerAndereKlassen.length > 0">
					In dem Kurs sind auch {{ kursartNeu.row.schuelerAndereKlassen.length }} Schüler anderer Klassen. Die Änderung der Kursart gilt für den
					gesamten Kurs und damit auch für diese Schüler.
				</div>
				<div v-if="isDifferenzierungVerloren(kursartNeu.row)">
					Die Schüler des Kurses sind bisher einzeln in E und G eingestuft (aus der Klasse: {{ getAnzahlKursart(kursartNeu.row, "E") }}-mal E,
					{{ getAnzahlKursart(kursartNeu.row, "G") }}-mal G). Diese Einstufung geht bei der Änderung verloren.
				</div>
				<div v-if="kursartNeu.kursart === 'DK'">
					Schüler mit der Kursart E behalten diese in den Leistungsdaten, alle übrigen Schüler des Kurses erhalten die Kursart G. Die Kursart
					kann danach in der Schülerzuordnung des Kurses für einzelne Schüler geändert werden.
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="kursartNeu = null">Abbrechen</svws-ui-button>
			<svws-ui-button @click="confirmKursart">Kursart ändern</svws-ui-button>
		</template>
	</svws-ui-modal>
	<klassen-unterrichte-schueler-modal v-if="rowSchueler !== null" :show="true" @update:show="idKursSchueler = null" :titel="`Kurs ${rowSchueler.kurs.kuerzel}`" :gruppen />
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef, watch } from "vue";

	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenKursunterrichtRow, KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Die ID des Kurses, dessen Schüler im Modal angezeigt werden sollen, oder null */
	const idKursSchueler = ref<number | null>(null);

	/** Die aktuelle Zeile zum Modal der Schüler. Sie ist null und das Modal geschlossen, wenn kein Schüler der Klasse mehr im Kurs ist. */
	const rowSchueler = computed<KlassenKursunterrichtRow | null>(() => (idKursSchueler.value === null) ? null : unterrichtsdaten.findKursunterricht(idKursSchueler.value));

	/** Die Schüler, die nicht aus dem Kurs genommen werden können, mit der Begründung oder null, solange das noch geprüft wird */
	const gesperrt = shallowRef<Map<number, string> | null>(null);

	/** Die Schüler außerhalb des Kurses, die das Fach bereits belegt haben, mit der Angabe dazu oder null, solange das noch geprüft wird */
	const fachBelegt = shallowRef<{ gesperrt: Map<number, string>, hinweise: Map<number, string> } | null>(null);

	/** Gibt an, ob das Modal zum Anlegen von Kursunterricht angezeigt wird */
	const showModalAnlegen = ref<boolean>(false);

	/** Die Zeile, deren Kurs entfernt wird, oder null */
	const rowEntfernen = shallowRef<KlassenKursunterrichtRow | null>(null);

	/** Die gewählte Kursleitung, die wegen der Schüler anderer Klassen noch zu bestätigen ist, oder null */
	const kursleitungNeu = shallowRef<{ row: KlassenKursunterrichtRow, idLehrer: number | null } | null>(null);

	/** Die gewählte Kursart, die noch zu bestätigen ist, oder null */
	const kursartNeu = shallowRef<{ row: KlassenKursunterrichtRow, kursart: string } | null>(null);

	const isLoading = ref<boolean>(false);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	const footerActions: TableAction[] = [{ label: "Kursunterricht anlegen", action: () => showModalAnlegen.value = true, iconClasses: "i-ri-add-line" }];

	const rows = computed<KlassenKursunterrichtRow[]>(() => unterrichtsdaten.kursunterricht);

	const gridManager = new GridManager<number, KlassenKursunterrichtRow, KlassenKursunterrichtRow[]>({
		daten: rows,
		getRowKey: row => row.kurs.id,
		columns: [
			{ kuerzel: "Kurs", name: "Kursbezeichnung", width: "minmax(7rem, 1fr)" },
			{ kuerzel: "Fach", name: "Fach", width: "4.5rem" },
			{ kuerzel: "Kursart", name: "Allgemeine Kursart", width: "7rem" },
			{ kuerzel: "Jg.", name: "Jahrgang (JU: jahrgangsübergreifend)", width: "3.5rem" },
			{ kuerzel: "Schiene", name: "Schienen des Kurses", width: "5rem" },
			{ kuerzel: "Leitung", name: "Kursleitung", width: "minmax(14rem, 2fr)" },
			{ kuerzel: "Weitere", name: "Kürzel der weiteren Lehrkräfte", width: "5.5rem" },
			{ kuerzel: "Std.", name: "Wochenstunden des Kurses", width: "3.5rem" },
			{ kuerzel: "Schüler", name: "Anzahl der Schüler aus dieser Klasse / im gesamten Kurs", width: "6.5rem" },
			{ kuerzel: "", name: "Aktionen", width: "3rem" },
		],
	});

	const kursartManager = new SelectManager<string>({
		options: computed(() => [...unterrichtsdaten.kursartenKurs.keys()]),
		optionDisplayText: k => `${k} (${unterrichtsdaten.kursartenKurs.get(k) ?? "???"})`,
		selectionDisplayText: k => k,
	});

	const lehrerManager = new SelectManager<LehrerListeEintrag>({
		options: computed(() => unterrichtsdaten.lehrkraefte),
		sort: "alphabetical",
		optionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
		selectionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
	});

	function getRowActions(row: KlassenKursunterrichtRow): TableAction[] {
		const istGesperrt = row.schuelerAndereKlassen.length > 0;
		return [{
			label: istGesperrt ? "Kurs entfernen: nicht möglich, da auch Schüler anderer Klassen im Kurs sind" : "Kurs entfernen",
			action: () => rowEntfernen.value = row, disabled: istGesperrt, trash: true,
		}];
	}

	const gruppen = computed<KlassenUnterrichtSchuelerGruppe[]>(() => {
		const row = rowSchueler.value;
		if (row === null) {
			return [];
		}
		const imKurs: KlassenUnterrichtSchuelerGruppe = { titel: "Schüler der Klasse", schueler: row.schueler, istHinweis: false };
		if (unterrichtsdaten.hatKompetenzKurse) {
			imKurs.aktion = {
				label: "Entfernen", gesperrt: gesperrt.value,
				bestaetigung: "Die ausgewählten Schüler werden aus dem Kurs genommen und ihre Leistungsdaten in diesem Kurs gelöscht.",
				execute: idsSchueler => unterrichtsdaten.removeSchuelerFromKurs(row.kurs, idsSchueler),
			};
		}
		const result = [
			imKurs,
			{ titel: "Davon mit einer anderen Lehrkraft als der Kursleitung", schueler: row.schuelerAbweichend, istHinweis: true },
			{ titel: "Davon mit abweichender Kursart oder abweichenden Wochenstunden", schueler: row.schuelerAbweichendeAngaben, istHinweis: true },
		];
		if (unterrichtsdaten.hatKompetenzUnterricht) {
			result.push({
				titel: "Schüler der Klasse, die nicht im Kurs sind", istHinweis: false,
				schueler: unterrichtsdaten.getSchuelerNichtImKurs(row).map(s => ({ schueler: s, leistungsdaten: null })),
				aktion: {
					label: "Ergänzen", gesperrt: fachBelegt.value?.gesperrt ?? null, hinweise: fachBelegt.value?.hinweise,
					hinweis: unterrichtsdaten.hinweisOberstufeKursunterricht,
					execute: idsSchueler => unterrichtsdaten.addSchuelerToKurs(row.kurs, idsSchueler),
				},
			});
		}
		result.push({ titel: "Schüler anderer Klassen", schueler: row.schuelerAndereKlassen.map(s => ({ schueler: s, leistungsdaten: null })), istHinweis: false });
		return result;
	});

	// Prüft beim Öffnen des Modals und nach jeder Änderung, welche Schüler entfernt bzw. ergänzt werden können
	// Die Zeile wird auch ohne neue Daten neu berechnet, daher hängt die Prüfung an den geladenen Daten
	watch([idKursSchueler, () => unterrichtsdaten.daten], async () => {
		const nummer = ++pruefung;
		const row = rowSchueler.value;
		gesperrt.value = null;
		fachBelegt.value = null;
		if ((row === null) || !unterrichtsdaten.hatKompetenzUnterricht) {
			return;
		}
		const idsNichtImKurs = unterrichtsdaten.getSchuelerNichtImKurs(row).map(s => s.id);
		const [erfasst, ergebnis] = await Promise.all([
			unterrichtsdaten.hatKompetenzKurse ? unterrichtsdaten.loadGesperrteSchuelerKurs(row.kurs) : null,
			(idsNichtImKurs.length > 0) ? unterrichtsdaten.checkUnterricht(unterrichtsdaten.createKursunterricht(idsNichtImKurs, row.kurs)) : null,
		]);
		if (nummer !== pruefung) {
			return;
		}
		gesperrt.value = erfasst;
		fachBelegt.value = {
			gesperrt: new Map([...ergebnis?.idsSchuelerFachBelegt ?? []].map(id => [id, "Fach bereits belegt"])),
			hinweise: new Map([...ergebnis?.idsSchuelerFachBelegtHinweis ?? []].map(id => [id, "Fach bereits mit anderer Kursart oder in einem weiteren Kurs belegt"])),
		};
	});

	/** Ändert die Kursleitung, bei Schülern anderer Klassen im Kurs erst nach einer Bestätigung */
	async function selectKursleitung(row: KlassenKursunterrichtRow, lehrer: LehrerListeEintrag | null): Promise<void> {
		const idLehrer = lehrer?.id ?? null;
		if (row.schuelerAndereKlassen.length > 0) {
			kursleitungNeu.value = { row, idLehrer };
			return;
		}
		await patchKursleitung(row, idLehrer);
	}

	async function confirmKursleitung(): Promise<void> {
		if (kursleitungNeu.value === null) {
			return;
		}
		const { row, idLehrer } = kursleitungNeu.value;
		kursleitungNeu.value = null;
		await patchKursleitung(row, idLehrer);
	}

	function getAnzahlKursart(row: KlassenKursunterrichtRow, kursart: string): number {
		return row.schueler.filter(s => s.leistungsdaten?.kursart === kursart).length;
	}

	/** Gibt an, ob beim Ändern der Kursart DK die Einstufung der einzelnen Schüler verloren geht. Die der Schüler anderer Klassen ist nicht bekannt. */
	function isDifferenzierungVerloren(row: KlassenKursunterrichtRow): boolean {
		return (row.kurs.kursartAllg === "DK")
			&& ((row.schuelerAndereKlassen.length > 0) || ((getAnzahlKursart(row, "E") > 0) && (getAnzahlKursart(row, "G") > 0)));
	}

	/** Ändert die Kursart, bei Schülern anderer Klassen im Kurs, der Kursart DK oder dem Verlust der Einstufung in E und G erst nach einer Bestätigung */
	async function selectKursart(row: KlassenKursunterrichtRow, kursart: string | null): Promise<void> {
		if ((kursart === null) || (kursart === row.kurs.kursartAllg)) {
			return;
		}
		// Bei DK behalten Schüler die Kursart E, bei allen übrigen trägt der Server G ein
		if ((row.schuelerAndereKlassen.length > 0) || (kursart === "DK") || isDifferenzierungVerloren(row)) {
			kursartNeu.value = { row, kursart };
			return;
		}
		await patchKursart(row, kursart);
	}

	async function confirmKursart(): Promise<void> {
		if (kursartNeu.value === null) {
			return;
		}
		const { row, kursart } = kursartNeu.value;
		kursartNeu.value = null;
		await patchKursart(row, kursart);
	}

	async function patchKursart(row: KlassenKursunterrichtRow, kursart: string): Promise<void> {
		isLoading.value = true;
		try {
			await unterrichtsdaten.patchKursartKurs(row, kursart);
		} finally {
			isLoading.value = false;
		}
	}

	async function patchKursleitung(row: KlassenKursunterrichtRow, idLehrer: number | null): Promise<void> {
		isLoading.value = true;
		try {
			await unterrichtsdaten.patchKursleitung(row, idLehrer);
		} finally {
			isLoading.value = false;
		}
	}

</script>
