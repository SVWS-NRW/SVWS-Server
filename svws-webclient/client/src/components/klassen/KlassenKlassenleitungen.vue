<template>
	<svws-ui-content-card>
		<template #title>
			<div class="flex items-center gap-2">
				<h3 class="content-card--headline" title="Klassenleitung">Klassenleitung</h3>
				<svws-ui-tooltip position="top">
					<span class="icon i-ri-bar-chart-2-line icon-ui-statistic pointer-events-auto" />
					<template #content>Relevant für die Statistik</template>
				</svws-ui-tooltip>
				<ui-validation-tooltip v-if="filteredValidation.hasFehler" :validation-result="filteredValidation" />
			</div>
		</template>
		<ui-table-grid class="max-w-full" name="Klassenleitung" :manager="() => gridManager">
			<template #header>
				<th v-if="hatKompetenzUpdate" class="flex flex-col justify-center items-center">
					<svws-ui-checkbox :model-value="alleAusgewaehlt"
						:indeterminate="teilweiseAusgewaehlt"
						:disabled="rows.length === 0"
						aria-label="Alle Klassenleitungen auswählen"
						@update:model-value="toggleAuswahlAlle" />
				</th>
				<th class="flex flex-col justify-center items-center"><span class="icon i-ri-group-line" /></th>
				<th class="flex flex-row items-center text-left">Kürzel</th>
				<th class="flex flex-row items-center text-left">Nachname</th>
				<th class="flex flex-row items-center text-left">Rufname</th>
				<th />
			</template>
			<template #default="{ row, index }">
				<td v-if="hatKompetenzUpdate" class="h-[1.7rem] py-0 flex flex-col justify-center items-center">
					<svws-ui-checkbox :model-value="ausgewaehlt.has(row.id)"
						:aria-label="`Klassenleitung ${row.lehrer?.kuerzel ?? ''} auswählen`"
						@update:model-value="toggleAuswahl(row, $event)" />
				</td>
				<td class="h-[1.7rem] py-0 flex flex-col justify-center items-center">
					<svws-ui-button v-if="(row.lehrer !== null) && (gotoLehrer !== undefined)" type="icon" class="ui-table-actions--button" title="Zur Lehrkraft wechseln"
						aria-label="Zur Lehrkraft wechseln" @click="goto(row)">
						<span class="icon i-ri-link" />
					</svws-ui-button>
				</td>
				<td class="h-[1.7rem] py-0 flex flex-row items-center gap-1 text-left">
					{{ row.lehrer?.kuerzel ?? "-" }}
					<ui-validation-tooltip v-if="row.validation.hasFehler" :validation-result="row.validation" />
				</td>
				<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.lehrer?.nachname ?? "-" }}</td>
				<td class="h-[1.7rem] py-0 flex flex-col justify-center text-left">{{ row.lehrer?.vorname ?? "-" }}</td>
				<td class="h-[1.7rem] py-0 flex flex-col justify-center pr-3">
					<ui-table-actions v-if="hatKompetenzUpdate" :actions="getRowActions(row, index)" />
				</td>
			</template>
			<template #footer v-if="hatKompetenzUpdate || (rows.length === 0)">
				<td class="col-span-full my-1 pr-3 flex flex-row items-center">
					<span v-if="rows.length === 0" class="pl-1 text-left text-ui-secondary">Keine Klassenleitung eingetragen.</span>
					<klassen-daten-lehrer-zuweisung-modal v-if="hatKompetenzUpdate" :ids-klassenleitungen :add="addKlassenleitung" v-slot="{ openModal }">
						<ui-table-actions class="ml-auto" :actions="getFooterActions(openModal)" always-visible />
					</klassen-daten-lehrer-zuweisung-modal>
				</td>
			</template>
		</ui-table-grid>
		<slot />
	</svws-ui-content-card>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { ValidatorKll10KlassenKlassenleitungslisteLehrkraft } from "@core/asd/validate/klassen/ValidatorKll10KlassenKlassenleitungslisteLehrkraft";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";
	import { ValidationResult } from "@ui/validation/ValidationResult";

	import type { KlassenDatenModelProxy } from "~/components/klassen/modelproxy/KlassenDatenModelProxy";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import { KlassenStammdatenState } from "~/states/klassen/KlassenStammdatenState";


	type KlassenleitungRow = { id: number, lehrer: LehrerListeEintrag | null, validation: ValidationResult };

	const props = defineProps<{
		modelProxy: KlassenDatenModelProxy;
		hatKompetenzUpdate: boolean;
		gotoLehrer?: (lehrer: LehrerListeEintrag) => Promise<void>;
	}>();

	const klassenState = useKlassenAuswahlState();

	const ausgewaehlt = ref<Set<number>>(new Set());

	const idsKlassenleitungen = computed<number[]>(() => [...props.modelProxy.proxy.klassenLeitungen]);
	// Am Titel stehen nur die Fehler zu den Klassenleitungen insgesamt. Unzulässige Lehrkräfte werden in ihrer Zeile gemeldet.
	const filteredValidation = computed<ValidationResult>(() => {
		const fehler = [...props.modelProxy.getFehler("klassenLeitungen")]
			.filter(f => !(f.getValidator() instanceof ValidatorKll10KlassenKlassenleitungslisteLehrkraft));
		return new ValidationResult(ArrayList.of(...fehler));
	});
	const alleAusgewaehlt = computed<boolean>(() => (rows.value.length > 0) && rows.value.every(row => ausgewaehlt.value.has(row.id)));
	const teilweiseAusgewaehlt = computed<boolean>(() => (ausgewaehlt.value.size > 0) && !alleAusgewaehlt.value);

	const rows = computed<KlassenleitungRow[]>(() => idsKlassenleitungen.value.map(id => ({
		id,
		lehrer: klassenState.lehrer.get(id),
		validation: new ValidationResult(props.modelProxy.getFehlerKlassenleitung(id)),
	})));

	const gridManager = computed(() => new GridManager<string, KlassenleitungRow, KlassenleitungRow[]>({
		daten: rows,
		getRowKey: row => `klassenleitung-${row.id}`,
		columns: [
			...(props.hatKompetenzUpdate ? [{ kuerzel: "auswahl", name: "Auswahl", width: "2rem", hideable: false }] : []),
			{ kuerzel: "linkToLehrer", name: "Link zur Lehrkraft", width: "2.5rem", hideable: false },
			{ kuerzel: "kuerzel", name: "Kürzel", width: "6rem", hideable: false },
			{ kuerzel: "nachname", name: "Nachname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "vorname", name: "Rufname", width: "minmax(8rem,1fr)", hideable: false },
			{ kuerzel: "buttons", name: "Aktionen", width: "6.5rem", hideable: false },
		],
	}));

	// Nach einer Änderung der Klassenleitungen bleiben nur zugeordnete Klassenleitungen ausgewählt. Bei einem Wechsel der Klasse wird die Komponente neu erzeugt
	watch(idsKlassenleitungen, (ids) => {
		ausgewaehlt.value = new Set([...ausgewaehlt.value].filter(id => ids.includes(id)));
	});

	function toggleAuswahlAlle(value: boolean): void {
		ausgewaehlt.value = new Set(value ? rows.value.map(row => row.id) : []);
	}

	function toggleAuswahl(row: KlassenleitungRow, value: boolean): void {
		const neu = new Set(ausgewaehlt.value);
		if (value) {
			neu.add(row.id);
		} else {
			neu.delete(row.id);
		}
		ausgewaehlt.value = neu;
	}

	function getRowActions(row: KlassenleitungRow, index: number): TableAction[] {
		return [
			{
				label: "Nach oben verschieben",
				iconClasses: "i-ri-arrow-up-line",
				action: () => void updateReihenfolge(row.id, true),
				disabled: index === 0,
			},
			{
				label: "Nach unten verschieben",
				iconClasses: "i-ri-arrow-down-line",
				action: () => void updateReihenfolge(row.id, false),
				disabled: index === rows.value.length - 1,
			},
			{
				label: "Klassenleitung entfernen",
				trash: true,
				action: () => void removeKlassenleitung([row.id]),
			},
		];
	}

	function getFooterActions(openModal: () => void): TableAction[] {
		return [
			{
				label: "Klassenleitung hinzufügen",
				iconClasses: "i-ri-add-line",
				action: openModal,
			},
			{
				label: "Ausgewählte Klassenleitungen entfernen",
				trash: true,
				action: () => void removeKlassenleitung([...ausgewaehlt.value]),
				disabled: ausgewaehlt.value.size === 0,
			},
		];
	}

	async function goto(row: KlassenleitungRow): Promise<void> {
		if ((row.lehrer !== null) && (props.gotoLehrer !== undefined)) {
			await props.gotoLehrer(row.lehrer);
		}
	}

	// Die Änderung wird über den ModelProxy validiert und, sofern konfiguriert, automatisch gepatcht. Der Aufruf von applyToPending
	// statt der Zuweisung an den Proxy erlaubt es, auf den Patch zu warten.
	async function setKlassenleitungen(ids: ArrayList<number>): Promise<void> {
		await props.modelProxy.applyToPending({ klassenLeitungen: ids }, "klassenLeitungen");
	}

	async function addKlassenleitung(idLehrer: number): Promise<void> {
		const ids = new ArrayList<number>(props.modelProxy.proxy.klassenLeitungen);
		ids.add(idLehrer);
		await setKlassenleitungen(ids);
	}

	async function removeKlassenleitung(idsLehrer: number[]): Promise<void> {
		if (idsLehrer.length === 0) {
			return;
		}
		const ids = new ArrayList<number>();
		for (const id of props.modelProxy.proxy.klassenLeitungen) {
			if (!idsLehrer.includes(id)) {
				ids.add(id);
			}
		}
		await setKlassenleitungen(ids);
	}

	async function updateReihenfolge(idLehrer: number, erhoehe: boolean): Promise<void> {
		const ids = new ArrayList<number>(props.modelProxy.proxy.klassenLeitungen);
		if (KlassenStammdatenState.updateReihenfolge(ids, idLehrer, erhoehe)) {
			await setKlassenleitungen(ids);
		}
	}

</script>
