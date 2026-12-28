<template>
	<ui-table-grid :manager="() => gridManager" name="Klassenunterricht" hide-selection class="w-full max-w-full [&_tbody_td]:content-center">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row }">
			<td class="text-left">{{ unterrichtsdaten.getKuerzelFach(row.idFach) }}</td>
			<td class="text-left">
				<ui-select v-if="unterrichtsdaten.canChangeKursart" headless :removable="false" :title="`Kursart im Fach ${unterrichtsdaten.getKuerzelFach(row.idFach)}`"
					:model-value="row.kursart" :manager="kursartManager" :disabled="isLoading"
					@update:model-value="(value: string | null | undefined) => selectKursart(row, value ?? null)" />
				<template v-else>{{ row.kursart ?? "—" }}</template>
			</td>
			<td class="text-left">
				<ui-select v-if="unterrichtsdaten.hatKompetenzUnterricht" headless :title="`Lehrkraft im Fach ${unterrichtsdaten.getKuerzelFach(row.idFach)}`"
					:model-value="unterrichtsdaten.getLehrkraft(row.idLehrer)" :manager="lehrerManager" :disabled="isLoading"
					@update:model-value="(value: LehrerListeEintrag | null | undefined) => patchLehrer(row, value?.id ?? null)" />
				<template v-else>{{ unterrichtsdaten.getKuerzelLehrer(row.idLehrer) || "—" }}</template>
			</td>
			<td class="text-left">{{ row.idsZusatzkraefte.map(id => unterrichtsdaten.getKuerzelLehrer(id)).join(", ") }}</td>
			<td class="text-right">{{ row.wochenstunden }}</td>
			<td>
				<!-- Die Zellen der Tabelle sind Block-Elemente, daher steht der Hinweis in einem eigenen Flex-Container hinter der Anzahl -->
				<div class="flex justify-end items-center gap-1">
					<button type="button" class="inline-flex items-center gap-1" :title="unterrichtsdaten.hatKompetenzUnterricht ? 'Schüler der Klasse anzeigen und bearbeiten' : 'Schüler der Klasse anzeigen'" @click="rowSelected = row">
						{{ row.schueler.length }}
						<span class="icon-sm i-ri-eye-line" />
					</button>
					<!-- Der Platz für den Hinweis bleibt auch ohne Hinweis frei, damit die Anzahlen untereinander stehen -->
					<div class="w-4 shrink-0 flex">
						<ui-validation-tooltip v-if="row.validation.hasFehler" :validation-result="row.validation" />
					</div>
				</div>
			</td>
			<td>
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzUnterricht" :actions="getRowActions(row)" />
			</td>
		</template>
		<template #footer>
			<td class="col-span-6 pl-1 text-left text-ui-secondary bg-ui-neutral">
				{{ (rows.length === 0) ? "Die Schüler der Klasse haben keinen Unterricht ohne Kurs." : "" }}
			</td>
			<td class="pr-1 py-1 bg-ui-neutral">
				<ui-table-actions v-if="unterrichtsdaten.hatKompetenzUnterricht" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<klassen-unterrichte-klassenunterricht-modal v-if="showModalAnlegen" :show="true" @update:show="showModalAnlegen = false" />
	<klassen-unterrichte-entfernen-modal v-if="rowEntfernen !== null" :show="true" @update:show="rowEntfernen = null" :row="rowEntfernen" />
	<svws-ui-modal v-if="kursartNeu !== null" :show="true" @update:show="kursartNeu = null" size="small">
		<template #modalTitle>Kursart im Fach {{ unterrichtsdaten.getKuerzelFach(kursartNeu.row.idFach) }} in {{ kursartNeu.kursart }} ändern</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<div v-if="kursartNeu.istZusammenfassung">
					Für dieses Fach gibt es bei der Lehrkraft bereits Unterricht mit der Kursart {{ kursartNeu.kursart }}. Beide werden zu einem Unterricht
					zusammengefasst und lassen sich danach nur noch für einzelne Schüler wieder trennen.
				</div>
				<div v-if="kursartNeu.uebersprungen.length > 0" class="flex flex-col gap-1">
					<div class="font-bold">Keine Änderung, da das Fach bereits mit dieser Kursart belegt ist ({{ kursartNeu.uebersprungen.length }})</div>
					<div v-for="s in kursartNeu.uebersprungen" :key="s.id">{{ s.name }}</div>
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="kursartNeu = null">Abbrechen</svws-ui-button>
			<svws-ui-button @click="confirmKursart" :disabled="kursartNeu.anzahl === 0">Kursart ändern</svws-ui-button>
		</template>
	</svws-ui-modal>
	<klassen-unterrichte-schueler-modal v-if="rowSchueler !== null" :show="true" @update:show="rowSelected = null"
		:titel="`${unterrichtsdaten.getKuerzelFach(rowSchueler.idFach)}${(rowSchueler.kursart === null) ? '' : ` (${rowSchueler.kursart})`}`" :gruppen />
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef, watch } from "vue";

	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenUnterrichtRow, KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Die Zeile, deren Schüler im Modal angezeigt werden sollen, oder null */
	const rowSelected = shallowRef<KlassenUnterrichtRow | null>(null);

	/** Die aktuelle Zeile zum Modal der Schüler. Sie ist null und das Modal geschlossen, wenn kein Schüler den Unterricht mehr hat. */
	const rowSchueler = computed<KlassenUnterrichtRow | null>(() => (rowSelected.value === null) ? null : unterrichtsdaten.findKlassenunterricht(rowSelected.value));

	/** Die Schüler, bei denen der Unterricht nicht entfernt werden kann, mit der Begründung oder null, solange das noch geprüft wird */
	const gesperrt = shallowRef<Map<number, string> | null>(null);

	/** Gibt an, ob das Modal zum Anlegen von Klassenunterricht angezeigt wird */
	const showModalAnlegen = ref<boolean>(false);

	/** Die Zeile, deren Unterricht entfernt wird, oder null */
	const rowEntfernen = shallowRef<KlassenUnterrichtRow | null>(null);

	/** Die gewählte Kursart, die wegen übersprungener Schüler oder zusammenfallender Zeilen noch zu bestätigen ist, oder null */
	const kursartNeu = shallowRef<{
		row: KlassenUnterrichtRow, kursart: string, anzahl: number, uebersprungen: { id: number, name: string }[], istZusammenfassung: boolean,
	} | null>(null);

	const isLoading = ref<boolean>(false);

	/** Zählt die Prüfungen, damit nur das Ergebnis der letzten Prüfung übernommen wird */
	let pruefung = 0;

	const footerActions: TableAction[] = [{ label: "Klassenunterricht anlegen", action: () => showModalAnlegen.value = true, iconClasses: "i-ri-add-line" }];

	const rows = computed<KlassenUnterrichtRow[]>(() => unterrichtsdaten.klassenunterricht);

	const gridManager = new GridManager<string, KlassenUnterrichtRow, KlassenUnterrichtRow[]>({
		daten: rows,
		getRowKey: row => [row.idFach, row.kursart ?? "", row.idLehrer ?? ""].join("|"),
		columns: [
			{ kuerzel: "Fach", name: "Fach", width: "minmax(6rem, 1fr)" },
			{ kuerzel: "Kursart", name: "Kursart", width: "7rem" },
			{ kuerzel: "Lehrkraft", name: "Lehrkraft", width: "minmax(14rem, 2fr)" },
			{ kuerzel: "Zusatzkraft", name: "Kürzel der Zusatzkräfte", width: "7rem" },
			{ kuerzel: "Std.", name: "Wochenstunden des Unterrichts", width: "4.5rem" },
			{ kuerzel: "Schüler", name: "Anzahl der Schüler der Klasse mit diesem Unterricht", width: "5.5rem" },
			{ kuerzel: "", name: "Aktionen", width: "3rem" },
		],
	});

	/** Die zulässigen Kursarten (Kürzel auf Bezeichnung) */
	const kursarten = computed<Map<string, string>>(() => new Map(unterrichtsdaten.kursartenKlassenunterricht
		.map(k => k.daten(unterrichtsdaten.schuljahr)).filter(k => k !== null).map(k => [k.kuerzel, k.text])));

	const kursartManager = new SelectManager<string>({
		options: computed(() => [...kursarten.value.keys()]),
		optionDisplayText: k => `${k} (${kursarten.value.get(k) ?? "???"})`,
		selectionDisplayText: k => k,
	});

	const lehrerManager = new SelectManager<LehrerListeEintrag>({
		options: computed(() => unterrichtsdaten.lehrkraefte),
		sort: "alphabetical",
		optionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
		selectionDisplayText: l => unterrichtsdaten.getTextLehrkraft(l),
	});

	function getRowActions(row: KlassenUnterrichtRow): TableAction[] {
		return [{ label: "Klassenunterricht entfernen", action: () => rowEntfernen.value = row, trash: true }];
	}

	const gruppen = computed<KlassenUnterrichtSchuelerGruppe[]>(() => {
		const row = rowSchueler.value;
		if (row === null) {
			return [];
		}
		const mitUnterricht: KlassenUnterrichtSchuelerGruppe = { titel: "Mit diesem Unterricht", schueler: row.schueler, istHinweis: false };
		const ohneFach: KlassenUnterrichtSchuelerGruppe = { titel: "Ohne das Fach", schueler: row.schuelerOhneFach, istHinweis: true };
		if (unterrichtsdaten.hatKompetenzUnterricht) {
			mitUnterricht.aktion = {
				label: "Entfernen", gesperrt: gesperrt.value,
				bestaetigung: "Die Leistungsdaten der ausgewählten Schüler in diesem Unterricht werden gelöscht.",
				execute: idsSchueler => unterrichtsdaten.removeSchuelerFromKlassenunterricht(row, idsSchueler),
			};
			ohneFach.aktion = {
				label: "Ergänzen", gesperrt: new Map(), hinweis: unterrichtsdaten.hinweisOberstufeKlassenunterricht,
				execute: idsSchueler => unterrichtsdaten.addSchuelerToKlassenunterricht(row, idsSchueler),
			};
		}
		return [mitUnterricht, { titel: "Im Fach bei einer anderen Lehrkraft oder mit anderer Kursart", schueler: row.schuelerAbweichend, istHinweis: true }, ohneFach];
	});

	// Prüft beim Öffnen des Modals und nach jeder Änderung, bei welchen Schülern bereits Daten erfasst sind
	// Die Zeile wird auch ohne neue Daten neu berechnet, daher hängt die Prüfung an den geladenen Daten
	watch([rowSelected, () => unterrichtsdaten.daten], async () => {
		const nummer = ++pruefung;
		const row = rowSchueler.value;
		gesperrt.value = null;
		if ((row === null) || !unterrichtsdaten.hatKompetenzUnterricht) {
			return;
		}
		const result = await unterrichtsdaten.loadGesperrteSchuelerKlassenunterricht(row);
		if (nummer === pruefung) {
			gesperrt.value = result;
		}
	});

	/** Ändert die Kursart, bei übersprungenen Schülern oder zusammenfallenden Zeilen erst nach einer Bestätigung */
	async function selectKursart(row: KlassenUnterrichtRow, kursart: string | null): Promise<void> {
		if ((kursart === null) || (kursart === row.kursart)) {
			return;
		}
		isLoading.value = true;
		try {
			const ergebnis = await unterrichtsdaten.checkKursartKlassenunterricht(row, kursart);
			const istZusammenfassung = !ergebnis.idsSchuelerGeaendert.isEmpty() && (unterrichtsdaten.findKlassenunterricht({ ...row, kursart }) !== null);
			if (istZusammenfassung || !ergebnis.idsSchuelerFachBelegt.isEmpty()) {
				kursartNeu.value = {
					row, kursart, anzahl: ergebnis.idsSchuelerGeaendert.size(), istZusammenfassung,
					uebersprungen: unterrichtsdaten.getSchuelerNames(ergebnis.idsSchuelerFachBelegt),
				};
				return;
			}
			await unterrichtsdaten.patchKursartKlassenunterricht(row, kursart);
		} finally {
			isLoading.value = false;
		}
	}

	async function confirmKursart(): Promise<void> {
		if (kursartNeu.value === null) {
			return;
		}
		const { row, kursart } = kursartNeu.value;
		kursartNeu.value = null;
		isLoading.value = true;
		try {
			await unterrichtsdaten.patchKursartKlassenunterricht(row, kursart);
		} finally {
			isLoading.value = false;
		}
	}

	async function patchLehrer(row: KlassenUnterrichtRow, idLehrer: number | null): Promise<void> {
		isLoading.value = true;
		try {
			await unterrichtsdaten.patchLehrerKlassenunterricht(row, idLehrer);
		} finally {
			isLoading.value = false;
		}
	}

</script>
