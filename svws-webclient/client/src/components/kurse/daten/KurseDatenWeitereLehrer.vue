<template>
	<ui-table-grid class="max-w-full" name="Zusätzliche Lehrkräfte" :manager="() => gridManagerKursLehrer">
		<template #header>
			<th v-if="hatUpdateKompetenz" class="flex flex-col justify-center items-center">
				<svws-ui-checkbox :model-value="alleAusgewaehlt"
					:indeterminate="teilweiseAusgewaehlt"
					:disabled="weitereLehrer.length === 0"
					aria-label="Alle Lehrkräfte auswählen"
					@update:model-value="toggleAuswahlAlle" />
			</th>
			<th class="flex flex-col justify-center items-center"><span class="icon i-ri-group-line" /></th>
			<th class="text-left">Kürzel</th>
			<th class="text-left">Rufname</th>
			<th class="text-left">Nachname</th>
			<th class="text-left">Wochenstunden</th>
			<th />
		</template>
		<template #default="{ row }">
			<td v-if="hatUpdateKompetenz" class="h-[1.7rem] py-0 flex flex-col justify-center items-center">
				<svws-ui-checkbox :model-value="ausgewaehlt.has(row.idLehrer)"
					:aria-label="`Lehrkraft ${kurseAuswahlState.lehrer.get(row.idLehrer)?.kuerzel ?? ''} auswählen`"
					@update:model-value="toggleAuswahl(row, $event)" />
			</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center items-center">
				<svws-ui-button v-if="kurseAuswahlState.lehrer.get(row.idLehrer) !== null" type="icon" class="ui-table-actions--button"
					title="Zur Lehrkraft wechseln" aria-label="Zur Lehrkraft wechseln" @click="gotoLehrer(row)">
					<span class="icon i-ri-link" />
				</svws-ui-button>
			</td>
			<td class="h-[1.7rem] py-0 flex flex-row items-center gap-1 text-left">
				{{ kurseAuswahlState.lehrer.get(row.idLehrer)?.kuerzel ?? "-" }}
				<ui-validation-tooltip v-if="getValidation(row).lehrkraft.hasFehler" :validation-result="getValidation(row).lehrkraft" />
			</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ kurseAuswahlState.lehrer.get(row.idLehrer)?.vorname ?? "-" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ kurseAuswahlState.lehrer.get(row.idLehrer)?.nachname ?? "-" }}</td>
			<td class="h-[1.7rem] py-0 flex flex-row items-center gap-1 text-left">
				{{ formatWochenstunden(row.wochenstundenLehrer) }}
				<ui-validation-tooltip v-if="getValidation(row).wochenstunden.hasFehler" :validation-result="getValidation(row).wochenstunden" />
			</td>
			<td class="h-[1.7rem] py-0 flex flex-col justify-center pr-3">
				<ui-table-actions v-if="hatUpdateKompetenz" :actions="getRowActions(row)" />
			</td>
		</template>
		<template #footer v-if="hatUpdateKompetenz || (weitereLehrer.length === 0)">
			<td class="col-span-full my-1 pr-3 flex flex-row items-center">
				<span v-if="weitereLehrer.length === 0" class="pl-1 text-left text-ui-secondary">Keine zusätzlichen Lehrkräfte zugeordnet.</span>
				<ui-table-actions v-if="hatUpdateKompetenz" class="ml-auto" :actions="footerActions" always-visible />
			</td>
		</template>
	</ui-table-grid>
	<svws-ui-modal :show="modalModel !== null" @update:show="closeModal">
		<template #modalTitle>{{ istBearbeitung ? "Zusätzliche Lehrkraft bearbeiten" : "Zusätzliche Lehrkraft hinzufügen" }}</template>
		<template #modalContent v-if="modalModel !== null">
			<svws-ui-input-wrapper class="gap-y-2">
				<ui-select label="Lehrkraft"
					v-model="modalModel.lehrer.value"
					:manager="lehrerSelectManager"
					:validation="() => getFehlerLehrer()"
					:readonly="istBearbeitung"
					required :removable="false" statistics />
				<svws-ui-input-number placeholder="Wochenstunden"
					v-model="modalModel.proxy.wochenstundenLehrer"
					:validation="() => getFehlerWochenstunden()"
					statistics :min="0" required />
			</svws-ui-input-wrapper>
			<div class="mt-7 flex flex-row gap-4 justify-end">
				<svws-ui-button type="secondary" @click="closeModal">Abbrechen</svws-ui-button>
				<svws-ui-button @click="save" :disabled="!istSpeicherbar(modalModel)">Speichern</svws-ui-button>
			</div>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">
	import { computed, ref, shallowRef, watch } from "vue";

	import { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
	import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";
	import type { ValidationResult } from "@ui/validation/ValidationResult";

	import type { KursDatenModelProxy } from "~/components/kurse/modelproxy/KursDatenModelProxy";
	import { KursLehrerModelProxy } from "~/components/kurse/modelproxy/KursLehrerModelProxy";
	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	const props = defineProps<{
		model: KursDatenModelProxy;
		hatUpdateKompetenz: boolean;
	}>();

	const MAX_NACHKOMMASTELLEN_WOCHENSTUNDEN = 2;

	const kurseAuswahlState = useKurseAuswahlState();

	const idKurs = computed<number>(() => kurseAuswahlState.stammdaten.datenOrException().id);

	const weitereLehrer = computed<KursLehrer[]>(() => [...kurseAuswahlState.stammdaten.datenOrException().weitereLehrer]);

	// --- Grid ---

	const gridManagerKursLehrer = computed(() => new GridManager<string, KursLehrer, KursLehrer[]>({
		daten: weitereLehrer,
		getRowKey: row => `kurslehrer-${row.idLehrer}`,
		columns: [
			...(props.hatUpdateKompetenz ? [{ kuerzel: "auswahl", name: "Auswahl", width: "2rem", hideable: false }] : []),
			{ kuerzel: "linkToLehrer", name: "Link zur Lehrkraft", width: "2.5rem", hideable: false },
			{ kuerzel: "kuerzel", name: "Kürzel", width: "6rem", hideable: false },
			{ kuerzel: "vorname", name: "Rufname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "nachname", name: "Nachname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "wochenstunden", name: "Wochenstunden", width: "8rem", hideable: false },
			{ kuerzel: "buttons", name: "Buttons", width: "4rem", hideable: false },
		],
	}));

	// --- ASD-Validierung ---

	/** Die Ergebnisse der ASD-Validatoren UZL und UZW zu einer zusätzlichen Lehrkraft */
	interface WeitereLehrkraftValidation {
		lehrkraft: ValidationResult;
		wochenstunden: ValidationResult;
	}

	// Die Validatoren laufen nur bei Änderungen einmal je zusätzlicher Lehrkraft und nicht bei jedem Rendern je Zugriff im Template
	const validationWeitereLehrer = computed<Map<number, WeitereLehrkraftValidation>>(() => new Map(weitereLehrer.value.map(kl => [kl.idLehrer, {
		lehrkraft: props.model.getWeitereLehrkraftValidation(kl.idLehrer),
		wochenstunden: props.model.getWochenstundenWeitereLehrkraftValidation(kl.wochenstundenLehrer),
	}])));

	function getValidation(row: KursLehrer): WeitereLehrkraftValidation {
		const validation = validationWeitereLehrer.value.get(row.idLehrer);
		if (validation === undefined) {
			throw new DeveloperNotificationException(`Zur zusätzlichen Lehrkraft mit der ID ${row.idLehrer} fehlt das Ergebnis der Validierung.`);
		}
		return validation;
	}

	// Ganzzahlige Werte ohne Nachkommastellen, bestehende Werte mit Nachkommastellen (z. B. aus Schild) mit bis zu zwei Stellen
	function formatWochenstunden(wochenstunden: number): string {
		return wochenstunden.toLocaleString("de-DE", { maximumFractionDigits: MAX_NACHKOMMASTELLEN_WOCHENSTUNDEN, useGrouping: false });
	}

	// --- Mehrfachauswahl ---

	const ausgewaehlt = ref<Set<number>>(new Set());

	// Beim Wechsel des Kurses wird die Auswahl zurückgesetzt, damit keine Lehrkräfte eines anderen Kurses ausgewählt bleiben
	watch(() => kurseAuswahlState.stammdaten.id, () => {
		ausgewaehlt.value = new Set();
	});

	const alleAusgewaehlt = computed<boolean>(() => (weitereLehrer.value.length > 0) && weitereLehrer.value.every(kl => ausgewaehlt.value.has(kl.idLehrer)));

	const teilweiseAusgewaehlt = computed<boolean>(() => (ausgewaehlt.value.size > 0) && !alleAusgewaehlt.value);

	function toggleAuswahlAlle(value: boolean): void {
		ausgewaehlt.value = new Set(value ? weitereLehrer.value.map(kl => kl.idLehrer) : []);
	}

	function toggleAuswahl(row: KursLehrer, value: boolean): void {
		const neu = new Set(ausgewaehlt.value);
		if (value) {
			neu.add(row.idLehrer);
		} else {
			neu.delete(row.idLehrer);
		}
		ausgewaehlt.value = neu;
	}

	// --- Aktionen ---

	function getRowActions(row: KursLehrer): TableAction[] {
		return [
			{ label: "Bearbeiten", iconClasses: "i-ri-edit-2-line", action: () => editLehrer(row) },
			{ label: "Lehrkraft entfernen", trash: true, action: () => void removeLehrer(row) },
		];
	}

	const footerActions = computed<TableAction[]>(() => [
		{ label: "Lehrkraft hinzufügen", iconClasses: "i-ri-add-line", action: addLehrer },
		{ label: "Ausgewählte Lehrkräfte entfernen", trash: true, action: () => void removeAusgewaehlteLehrer(), disabled: ausgewaehlt.value.size === 0 },
	]);

	async function gotoLehrer(row: KursLehrer): Promise<void> {
		const lehrer = kurseAuswahlState.lehrer.get(row.idLehrer);
		if (lehrer !== null) {
			await kurseAuswahlState.gotoLehrer(lehrer);
		}
	}

	async function removeLehrer(row: KursLehrer): Promise<void> {
		await removeLehrerByIds([row.idLehrer]);
	}

	async function removeAusgewaehlteLehrer(): Promise<void> {
		await removeLehrerByIds([...ausgewaehlt.value]);
	}

	// Nach dem Entfernen bleiben nur die Lehrkräfte ausgewählt, die dem Kurs weiterhin zugeordnet sind
	async function removeLehrerByIds(idsLehrer: number[]): Promise<void> {
		if (idsLehrer.length === 0) {
			return;
		}
		await kurseAuswahlState.stammdaten.removeLehrer(ArrayList.of(...idsLehrer), idKurs.value);
		const idsZugeordnet = new Set<number>(weitereLehrer.value.map(kl => kl.idLehrer));
		ausgewaehlt.value = new Set([...ausgewaehlt.value].filter(id => idsZugeordnet.has(id)));
	}

	// --- Modal Hinzufügen und Bearbeiten ---

	const modalModel = shallowRef<KursLehrerModelProxy | null>(null);

	const istBearbeitung = ref<boolean>(false);

	// Zur Auswahl stehen aktive und sichtbare Lehrkräfte, die dem Kurs noch nicht zugeordnet sind. Beim Bearbeiten bleibt die bearbeitete Lehrkraft enthalten.
	const lehrerAuswahl = computed<LehrerListeEintrag[]>(() => {
		const idBearbeitet = istBearbeitung.value ? (modalModel.value?.proxy.idLehrer ?? null) : null;
		const idsZugeordnet = new Set<number>(weitereLehrer.value.map(kl => kl.idLehrer));
		return [...kurseAuswahlState.lehrer.list()]
			.filter(l => (l.id === idBearbeitet) || (!idsZugeordnet.has(l.id) && l.istAktiv && l.istSichtbar));
	});

	const lehrerSelectManager = new SelectManager<LehrerListeEintrag>({
		options: lehrerAuswahl,
		optionDisplayText: l => l.kuerzel + ' - ' + l.vorname + ' ' + l.nachname,
		selectionDisplayText: l => l.kuerzel + ' - ' + l.vorname + ' ' + l.nachname,
	});

	function createModalModel(data: () => KursLehrer, patch?: (data: Partial<KursLehrer>) => Promise<boolean>): KursLehrerModelProxy {
		return new KursLehrerModelProxy(data, () => props.model.proxy.idLehrer, patch);
	}

	function addLehrer(): void {
		const eintrag = Object.assign(new KursLehrer(), { wochenstundenLehrer: 0, idKurs: idKurs.value });
		modalModel.value = createModalModel(() => eintrag);
		istBearbeitung.value = false;
	}

	function editLehrer(row: KursLehrer): void {
		const idKursAktuell = idKurs.value;
		modalModel.value = createModalModel(() => row, async (data: Partial<KursLehrer>) => {
			await kurseAuswahlState.stammdaten.patchLehrer(data, idKursAktuell, row.idLehrer);
			return true;
		});
		istBearbeitung.value = true;
	}

	// Speichern ist nur möglich, wenn Änderungen ausstehen und keine blockierenden Fehler vorliegen
	function istSpeicherbar(model: KursLehrerModelProxy): boolean {
		return (Object.keys(model.pending).length > 0) && !model.hatBlockierendeFehler();
	}

	function closeModal(): void {
		modalModel.value = null;
		istBearbeitung.value = false;
	}

	async function save(): Promise<void> {
		if (modalModel.value === null) {
			return;
		}
		if (istBearbeitung.value) {
			await modalModel.value.patch();
		} else {
			await kurseAuswahlState.stammdaten.addLehrer(modalModel.value.proxy, idKurs.value);
		}
		closeModal();
	}

	function getFehlerLehrer(): List<ValidatorFehler> {
		return modalModel.value?.getFehler("idLehrer") ?? new ArrayList<ValidatorFehler>();
	}

	function getFehlerWochenstunden(): List<ValidatorFehler> {
		return modalModel.value?.getFehler("wochenstundenLehrer") ?? new ArrayList<ValidatorFehler>();
	}

</script>
