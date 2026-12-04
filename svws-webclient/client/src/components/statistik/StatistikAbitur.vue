<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe> <hilfe-statistik-abitur /> </svws-ui-modal-hilfe>
	</Teleport>
	<!-- Die kleinen Tabellen stehen nebeneinander und brechen je nach ihrer Größe um, die Schülerliste folgt darunter -->
	<div class="page flex flex-wrap items-start content-start gap-8">
		<ui-table-grid name="Summen Abitur" :manager="() => gridManagerSummen" class="w-fit" hide-selection>
			<template #header>
				<th class="text-left">Abitur</th>
				<th>Anzahl</th>
			</template>
			<template #default="{ row }">
				<td class="text-left">{{ row.text }}</td>
				<td>{{ row.anzahl }}</td>
			</template>
		</ui-table-grid>
		<ui-table-grid name="Häufigkeit der Abiturfächer" :manager="() => gridManagerFaecher" class="w-fit" hide-selection>
			<template #header>
				<template v-for="col of gridManagerFaecher.cols.values()" :key="col.kuerzel">
					<th v-if="gridManagerFaecher.isColVisible(col.kuerzel)" :class="{ 'text-left': col.kuerzel === 'Fach' }">
						<svws-ui-tooltip v-if="col.kuerzel !== col.name">
							{{ col.kuerzel }}
							<template #content>{{ col.name }}</template>
						</svws-ui-tooltip>
						<template v-else>{{ col.kuerzel }}</template>
					</th>
				</template>
			</template>
			<template #default="{ row }">
				<td class="text-left" :title="row.text">{{ row.kuerzel }} <span class="text-ui-secondary">{{ row.text }}</span></td>
				<td>{{ row.lk }}</td>
				<td>{{ row.ab3 }}</td>
				<td>{{ row.ab4 }}</td>
				<td v-if="matrix.mitAB5">{{ row.ab5 }}</td>
				<td class="font-bold">{{ row.gesamt }}</td>
			</template>
		</ui-table-grid>
		<ui-table-grid name="Häufigkeit der Abiturnoten" :manager="() => gridManagerNoten" class="w-fit" hide-selection>
			<template #header>
				<th>Note</th>
				<th>Anzahl</th>
			</template>
			<template #default="{ row }">
				<td>{{ row.note ?? 'ohne Note' }}</td>
				<td>{{ row.anzahl }}</td>
			</template>
		</ui-table-grid>
		<ui-table-grid name="Abiturienten" :manager="() => gridManagerSchueler" class="basis-full w-fit" hide-selection>
			<template #header>
				<template v-for="col of gridManagerSchueler.cols.values()" :key="col.kuerzel">
					<th v-if="gridManagerSchueler.isColVisible(col.kuerzel)" :class="{ 'text-left': col.kuerzel === 'Name' }">
						<svws-ui-tooltip v-if="col.kuerzel !== col.name">
							{{ col.kuerzel }}
							<template #content>{{ col.name }}</template>
						</svws-ui-tooltip>
						<template v-else>{{ col.kuerzel }}</template>
					</th>
				</template>
			</template>
			<template #default="{ row }">
				<td class="text-left">{{ getName(row) }}</td>
				<td v-for="i in (matrix.mitAB5 ? 5 : 4)" :key="i">{{ getAbiturfach(row, i) }}</td>
				<td>{{ getAbiturNote(row) ?? '—' }}</td>
				<td><span v-if="row.abitur?.istZugelassen === true" class="icon i-ri-check-line" /></td>
				<td><span v-if="row.abitur?.hatBestanden === true" class="icon i-ri-check-line" /></td>
				<td><span v-if="row.abitur?.istZurueckgetreten === true" class="icon i-ri-check-line" /></td>
			</template>
		</ui-table-grid>
	</div>
</template>

<script setup lang="ts">

	import { computed } from 'vue';

	import type { SchuelerStatistikGesamt } from '@core/asd/data/statistik/SchuelerStatistikGesamt';
	import { useSchuleState } from '@ui/states/SchuleState';
	import { useStatistikState } from '@ui/states/statistik/StatistikState';
	import { GridManager } from '@ui/ui/controls/tablegrid/GridManager';

	import type { AbiturFachZeile, AbiturNoteHaeufigkeit } from './StatistikAbiturUtils';
	import { getAbiturFaecherMatrix, getAbiturienten, getAbiturNote, getAbiturNotenHaeufigkeit, getAbiturSummen, sortAbiturienten } from './StatistikAbiturUtils';

	const schuleState = useSchuleState();
	const statistikState = useStatistikState();

	const abiturienten = computed(() => sortAbiturienten(getAbiturienten(statistikState.statistikGesamt), statistikState.mapSchueler));

	const matrix = computed(() => getAbiturFaecherMatrix(abiturienten.value, schuleState.abschnitt.schuljahr));

	function getName(schueler: SchuelerStatistikGesamt): string {
		const eintrag = statistikState.mapSchueler.get(schueler.id);
		return (eintrag === undefined) ? `Schüler (ID ${schueler.id})` : `${eintrag.nachname}, ${eintrag.vorname}`;
	}

	function getAbiturfach(schueler: SchuelerStatistikGesamt, nummer: number): string {
		const faecher = schueler.abitur?.abifach;
		return ((faecher === undefined) || (faecher.size() < nummer)) ? '—' : faecher.get(nummer - 1);
	}

	const gridManagerSummen = new GridManager<string, { text: string, anzahl: number }, { text: string, anzahl: number }[]>({
		daten: computed(() => {
			const summen = getAbiturSummen(abiturienten.value);
			return [
				{ text: "zugelassen", anzahl: summen.zugelassen },
				{ text: "bestanden", anzahl: summen.bestanden },
				{ text: "zurückgetreten", anzahl: summen.zurueckgetreten },
			];
		}),
		getRowKey: row => row.text,
		columns: [
			{ kuerzel: "Abitur", name: "Abitur", width: "10rem" },
			{ kuerzel: "Anzahl", name: "Anzahl", width: "5rem" },
		],
	});

	const gridManagerFaecher = new GridManager<string, AbiturFachZeile, AbiturFachZeile[]>({
		daten: computed(() => matrix.value.zeilen),
		getRowKey: row => row.kuerzel,
		columns: [
			{ kuerzel: "Fach", name: "Fach", width: "16rem" },
			{ kuerzel: "LK", name: "Leistungskurs (1. und 2. Abiturfach)", width: "4rem" },
			{ kuerzel: "AB3", name: "3. Abiturfach", width: "4rem" },
			{ kuerzel: "AB4", name: "4. Abiturfach", width: "4rem" },
			{ kuerzel: "AB5", name: "5. Abiturfach", width: "4rem" },
			{ kuerzel: "Gesamt", name: "Gesamt", width: "5rem" },
		],
		colsVisible: computed<Map<string, boolean | null>>({
			get: () => new Map([["AB5", matrix.value.mitAB5]]),
			set: (_value) => {},
		}),
	});

	const gridManagerNoten = new GridManager<string, AbiturNoteHaeufigkeit, AbiturNoteHaeufigkeit[]>({
		daten: computed(() => getAbiturNotenHaeufigkeit(abiturienten.value)),
		getRowKey: row => row.note ?? "",
		columns: [
			{ kuerzel: "Note", name: "Note", width: "7rem" },
			{ kuerzel: "Anzahl", name: "Anzahl", width: "5rem" },
		],
	});

	const gridManagerSchueler = new GridManager<number, SchuelerStatistikGesamt, SchuelerStatistikGesamt[]>({
		daten: abiturienten,
		getRowKey: row => row.id,
		columns: [
			{ kuerzel: "Name", name: "Name, Vorname", width: "16rem" },
			{ kuerzel: "LK1", name: "1. Abiturfach (Leistungskurs)", width: "4rem" },
			{ kuerzel: "LK2", name: "2. Abiturfach (Leistungskurs)", width: "4rem" },
			{ kuerzel: "AB3", name: "3. Abiturfach", width: "4rem" },
			{ kuerzel: "AB4", name: "4. Abiturfach", width: "4rem" },
			{ kuerzel: "AB5", name: "5. Abiturfach", width: "4rem" },
			{ kuerzel: "Note", name: "Abiturnote", width: "4rem" },
			{ kuerzel: "Zugel.", name: "zum Abitur zugelassen", width: "5rem" },
			{ kuerzel: "Best.", name: "Abitur bestanden", width: "5rem" },
			{ kuerzel: "Zurückg.", name: "von der Abiturprüfung zurückgetreten", width: "6rem" },
		],
		colsVisible: computed<Map<string, boolean | null>>({
			get: () => new Map([["AB5", matrix.value.mitAB5]]),
			set: (_value) => {},
		}),
	});

</script>
