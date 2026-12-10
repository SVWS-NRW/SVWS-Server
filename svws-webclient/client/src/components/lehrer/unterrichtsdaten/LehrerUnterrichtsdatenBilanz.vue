<template>
	<ui-table-grid :manager="() => gridManager" name="Stundenübersicht" hide-selection :show-row-highlight="false">
		<template #header>
			<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
				{{ col.kuerzel }}
			</th>
		</template>
		<template #default="{ row }">
			<td class="text-left" :class="{ 'font-bold border-t border-ui-secondary bg-ui-neutral': row.istSumme }">{{ row.text }}</td>
			<td class="text-right tabular-nums" :class="{ 'font-bold border-t border-ui-secondary bg-ui-neutral': row.istSumme }">{{ row.wert }}</td>
		</template>
		<template #footer>
			<td class="text-left font-bold bg-ui-neutral">Differenz zum Soll</td>
			<td class="text-right tabular-nums font-bold bg-ui-neutral">{{ (bilanz.bilanz === null) ? "—" : formatStunden(bilanz.bilanz) }}</td>
		</template>
	</ui-table-grid>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import type { LehrerUnterrichtBilanz } from "~/states/lehrer/LehrerUnterrichtsdatenState";

	/** Eine Zeile der Bilanz */
	interface BilanzRow {
		text: string;
		wert: string;
		istSumme: boolean;
	}

	const lehrerAuswahlState = useLehrerAuswahlState();
	const abschnittState = useAbschnittState();

	const bilanz = computed<LehrerUnterrichtBilanz>(() => lehrerAuswahlState.unterrichtsdaten.getBilanz(
		lehrerAuswahlState.personaldaten.abschnittBySchuljahresabschnitt(abschnittState.auswahl.id)));

	const rows = computed<BilanzRow[]>(() => {
		const b = bilanz.value;
		return [
			{ text: "Klassenunterricht", wert: formatStunden(b.klassenunterricht), istSumme: false },
			{ text: "Kursunterricht", wert: formatStunden(b.kursunterricht), istSumme: false },
			{ text: "Zwischensumme", wert: formatStunden(b.zwischensumme), istSumme: true },
			// Die Reihenfolge entspricht der Tabelle der Mehr- und Minderleistungen und Anrechnungsstunden
			{ text: "Mehrleistungen", wert: "− " + formatStunden(b.mehrleistungen), istSumme: false },
			{ text: "Minderleistungen", wert: "+ " + formatStunden(b.minderleistungen), istSumme: false },
			{ text: "Anrechnungsstunden", wert: "+ " + formatStunden(b.anrechnungen), istSumme: false },
			{ text: "Gesamtsumme", wert: formatStunden(b.gesamtsumme), istSumme: true },
			{ text: "Pflichtstundensoll", wert: (b.pflichtstundensoll === null) ? "—" : "− " + formatStunden(b.pflichtstundensoll), istSumme: false },
		];
	});

	const gridManager = new GridManager<string, BilanzRow, BilanzRow[]>({
		daten: rows,
		getRowKey: row => row.text,
		columns: [
			{ kuerzel: "Art", name: "Art der Wochenstunden", width: "minmax(10rem, 1fr)" },
			{ kuerzel: "Std.", name: "Wochenstunden", width: "6rem" },
		],
	});

	/** Formatiert die Stunden wie bei den Anrechnungsstunden mit zwei Nachkommastellen */
	function formatStunden(stunden: number): string {
		return stunden.toLocaleString("de-DE", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
	}

</script>
