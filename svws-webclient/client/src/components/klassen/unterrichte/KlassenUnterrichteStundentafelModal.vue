<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="big">
		<template #modalTitle>Stundentafel aus dem Unterricht der Klasse {{ unterrichtsdaten.klasse.kuerzel }} erstellen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<svws-ui-text-input placeholder="Bezeichnung" v-model="model.proxy.bezeichnung" :validation="() => model.getFehler('bezeichnung')" required :max-len="50" />
				<svws-ui-checkbox v-model="mitLehrkraeften">Lehrkräfte übernehmen</svws-ui-checkbox>
				<ui-table-grid :manager="() => gridManager" name="Unterricht für die Stundentafel" hide-selection class="w-full max-w-full">
					<template #header>
						<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name">
							{{ col.kuerzel }}
						</th>
					</template>
					<template #default="{ row }">
						<td>
							<svws-ui-checkbox :model-value="ausgewaehlt.has(row.key)" :disabled="isGesperrt(row)" :title="`${unterrichtsdaten.getKuerzelFach(row.idFach)} übernehmen`"
								@update:model-value="value => setSelected(row, value === true)" />
						</td>
						<td v-for="(text, index) in getTexte(row)" :key="index" class="text-left"
							:class="isGesperrt(row) ? 'text-ui-secondary cursor-not-allowed' : 'cursor-pointer'" @click="toggle(row)">
							{{ text }}
						</td>
					</template>
				</ui-table-grid>
				<div v-if="hasKurse" class="flex gap-1 items-start text-ui-secondary">
					<span class="icon i-ri-information-line shrink-0" />
					<span>Eine Stundentafel enthält keine Kurse. Wird sie später einer Klasse zugewiesen, so werden auch die aus Kursen übernommenen Fächer
						für alle Schüler der Klasse als Unterricht ohne Kurs angelegt.</span>
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('update:show', false)" :disabled="isLoading">Abbrechen</svws-ui-button>
			<svws-ui-button @click="create" :disabled="(ausgewaehlt.size === 0) || model.hatBlockierendeFehler() || isLoading">
				Erstellen ({{ ausgewaehlt.size }} {{ (ausgewaehlt.size === 1) ? "Fach" : "Fächer" }})
			</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { StundentafelModelProxy } from "~/components/schule/kataloge/stundentafeln/modelproxy/StundentafelModelProxy";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenStundentafelEintrag } from "~/states/klassen/KlassenStundentafelBuilder";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const klassenState = useKlassenAuswahlState();
	const unterrichtsdaten = klassenState.unterrichtsdaten;

	const eintraege = computed<KlassenStundentafelEintrag[]>(() => unterrichtsdaten.stundentafelEintraege);

	/** Die Schlüssel der ausgewählten Einträge, zu Beginn nur Klassenunterricht */
	const ausgewaehlt = ref<Set<string>>(new Set(eintraege.value.filter(e => e.istVorausgewaehlt).map(e => e.key)));

	const mitLehrkraeften = ref<boolean>(false);
	const isLoading = ref<boolean>(false);

	const daten = Object.assign(new Stundentafel(), { bezeichnung: `Stundentafel ${unterrichtsdaten.klasse.kuerzel ?? ""}`.trim() });
	const model = new StundentafelModelProxy(() => daten,
		() => klassenState.stundentafeln.getStundentafeln(unterrichtsdaten.klasse.idJahrgang, null, unterrichtsdaten.klasse.idFachklasse));

	/** Die IDs der Fächer, die bereits ausgewählt sind. Eine Stundentafel enthält jedes Fach nur einmal */
	const idsFaecher = computed<Set<number>>(() => new Set(eintraege.value.filter(e => ausgewaehlt.value.has(e.key)).map(e => e.idFach)));

	const hasKurse = computed<boolean>(() => eintraege.value.some(e => e.kurse.length > 0));

	const gridManager = new GridManager<string, KlassenStundentafelEintrag, KlassenStundentafelEintrag[]>({
		daten: eintraege,
		getRowKey: row => row.key,
		columns: [
			{ kuerzel: "", name: "Auswahl", width: "2.5rem" },
			{ kuerzel: "Fach", name: "Fach", width: "minmax(5rem, 1fr)" },
			{ kuerzel: "Kursart", name: "Allgemeine Kursart", width: "5.5rem" },
			{ kuerzel: "Std.", name: "Wochenstunden", width: "4rem" },
			{ kuerzel: "Lehrkraft", name: "Lehrkraft, falls sie eindeutig ist", width: "6rem" },
			{ kuerzel: "Unterricht", name: "Klassenunterricht oder Kurse", width: "minmax(10rem, 2fr)" },
			{ kuerzel: "Schüler", name: "Anzahl der Schüler der Klasse mit diesem Unterricht", width: "5rem" },
			{ kuerzel: "Hinweis", name: "Hinweis", width: "minmax(11rem, 2fr)" },
		],
	});

	function getTexte(row: KlassenStundentafelEintrag): string[] {
		return [
			unterrichtsdaten.getKuerzelFach(row.idFach),
			row.kursartAllg ?? "—",
			`${row.wochenstunden}`,
			(row.idLehrer === null) ? "—" : unterrichtsdaten.getKuerzelLehrer(row.idLehrer),
			(row.kurse.length === 0) ? "Klassenunterricht" : row.kurse.map(k => k.kuerzel).join(", "),
			`${row.idsSchueler.size}`,
			isGesperrt(row) ? "Fach bereits ausgewählt" : "",
		];
	}

	function isGesperrt(row: KlassenStundentafelEintrag): boolean {
		return !ausgewaehlt.value.has(row.key) && idsFaecher.value.has(row.idFach);
	}

	function toggle(row: KlassenStundentafelEintrag): void {
		setSelected(row, !ausgewaehlt.value.has(row.key));
	}

	function setSelected(row: KlassenStundentafelEintrag, value: boolean): void {
		if (isGesperrt(row)) {
			return;
		}
		const neu = new Set(ausgewaehlt.value);
		if (value) {
			neu.add(row.key);
		} else {
			neu.delete(row.key);
		}
		ausgewaehlt.value = neu;
	}

	async function create(): Promise<void> {
		if ((ausgewaehlt.value.size === 0) || model.hatBlockierendeFehler() || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			await unterrichtsdaten.addStundentafel(model.proxy.bezeichnung, eintraege.value.filter(e => ausgewaehlt.value.has(e.key)), mitLehrkraeften.value);
			await klassenState.stundentafeln.update();
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
