<template>
	<svws-ui-tab-bar :tab-manager="() => manager.tabManager" secondary
		class="flex min-h-0 flex-1 flex-col [&>.svws-ui-tab-content]:min-h-0 [&>.svws-ui-tab-content]:flex-1">
		<template #badge="{ tab }">
			<span>&nbsp;({{ manager.zeilenNachTab.get(tab.name)?.length ?? 0 }})</span>
		</template>
		<div class="@container flex h-full min-h-0 flex-col gap-3">
			<div class="flex flex-col gap-4 @min-[54rem]:flex-row">
				<fieldset class="box-content min-w-0 rounded-md border border-ui px-4.5 pb-3 pt-1 @min-[54rem]:flex-[3_1_0%]">
					<legend class="px-1 text-sm font-medium">
						{{ manager.aktiverTab.value === 'abweichungen' ? 'Zuordnungsvorschlag aus Schülerdaten' : 'Quelldaten' }}
					</legend>
					<div class="-mx-1.5 grid grid-cols-1 gap-3 @min-[32rem]:grid-cols-3">
						<svws-ui-multi-select v-model="manager.filterStatus.value" :items="manager.statusOptionen"
							:item-text="manager.statusText" title="Status" :disabled="laden" />
						<svws-ui-multi-select v-model="manager.filterQuelljahrgaenge.value" :items="manager.jahrgaenge"
							:item-text="jahrgangText" title="Jahrgang" :disabled="laden" />
						<svws-ui-multi-select v-model="manager.filterQuellklassen.value" :items="manager.quellklassen.value"
							:item-text="item => item" title="Klasse" :disabled="laden" />
					</div>
				</fieldset>
				<fieldset class="box-content min-w-0 rounded-md border border-ui px-4.5 pb-3 pt-1 @min-[54rem]:flex-[2_1_0%]">
					<legend class="px-1 text-sm font-medium">UV-Planungsdaten</legend>
					<div class="-mx-1.5 grid grid-cols-1 gap-3 @min-[32rem]:grid-cols-3 @min-[54rem]:grid-cols-2">
						<svws-ui-multi-select v-model="manager.filterZieljahrgaenge.value" :items="manager.jahrgaenge"
							:item-text="jahrgangText" title="Jahrgang" :disabled="laden" />
						<svws-ui-multi-select v-model="manager.filterZielklassen.value" :items="manager.zielklassen.value"
							:item-text="item => item" title="Klasse" :disabled="laden" />
					</div>
				</fieldset>
			</div>
			<div class="flex flex-wrap items-center gap-4">
				<svws-ui-text-input v-model="manager.suchtext.value" type="search" placeholder="Schüler suchen" class="max-w-sm" :disabled="laden" />
				<svws-ui-checkbox v-if="manager.nurUngueltige.value" v-model="manager.nurUngueltige.value" type="toggle" :disabled="laden">
					Nur ungültige Zuordnungen
				</svws-ui-checkbox>
				<svws-ui-checkbox v-if="manager.hatKlaerungsfaelle.value" v-model="manager.nurKlaerungsfaelle.value" type="toggle" :disabled="laden">
					Nur Klärungsfälle
				</svws-ui-checkbox>
				<svws-ui-checkbox v-if="manager.aktiverTab.value === 'fehlende'" v-model="manager.abschlussAusblenden.value" type="toggle" :disabled="laden">
					Schüler mit Abschluss ausblenden
				</svws-ui-checkbox>
			</div>
			<p v-if="sichtbareVorschlaege.length === 0">Keine Einträge für diese Auswahl.</p>
			<ui-table-grid v-else name="Schüler im UV-Abgleich" :manager="() => gridManager" :header-count="2" hide-selection
				class="min-h-0 w-full max-w-none! flex-1 [&>thead]:min-w-fit [&>thead]:border-b-2 [&>thead]:border-ui-75">
				<template #header="{ i }">
					<template v-if="i === 1">
						<th colspan="3" class="col-span-3" aria-hidden="true" />
						<th v-if="manager.aktiverTab.value === 'fehlende'" scope="col" class="p-2 text-center">Übernehmen</th>
						<th colspan="2" scope="colgroup" class="col-span-2 border-x border-t">
							<template v-if="manager.aktiverTab.value === 'abweichungen'">Zuordnungsvorschlag<br>aus Schülerdaten</template>
							<template v-else>Quelldaten</template>
						</th>
						<th colspan="2" scope="colgroup" class="col-span-2 border-x border-t">UV-Planungsdaten</th>
						<th v-if="manager.aktiverTab.value !== 'aktuell'" aria-hidden="true" />
						<th v-if="manager.zeigtLoeschspalte.value" scope="col" class="p-2 text-center" title="Aus dem UV-Plan entfernen">
							<span class="icon-sm i-ri-delete-bin-line icon-ui-danger" aria-hidden="true" />
							<span class="sr-only">Aus dem UV-Plan entfernen</span>
						</th>
					</template>
					<template v-else>
						<th v-for="spalte in manager.namensspalten" :key="spalte.feld" scope="col" class="text-left"
							:aria-sort="manager.sortierfeld.value === spalte.feld ? (manager.aufsteigend.value ? 'ascending' : 'descending') : undefined">
							<button type="button" class="inline-flex items-center gap-1 rounded-sm hover:text-ui-brand focus-visible:ring-2"
								@click="manager.sortiereNach(spalte.feld)">
								{{ spalte.text }}
								<span aria-hidden="true" class="icon-sm"
									:class="manager.sortierfeld.value === spalte.feld
										? (manager.aufsteigend.value ? 'i-ri-arrow-up-s-line' : 'i-ri-arrow-down-s-line') : 'i-ri-expand-up-down-line'" />
							</button>
						</th>
						<th scope="col" class="px-1"><span class="sr-only">Status</span></th>
						<th v-if="manager.aktiverTab.value === 'fehlende'" class="p-2 text-center">
							<svws-ui-checkbox :model-value="manager.alleZurUebernahmeMarkiert.value"
								:indeterminate="manager.teilweiseZurUebernahmeMarkiert.value"
								:disabled="laden || manager.zurUebernahmeWaehlbareZeilen.value.length === 0"
								title="Alle sichtbaren Schüler zur Übernahme auswählen"
								@update:model-value="manager.markiereAlleZurUebernahme">
								<span class="sr-only">Alle sichtbaren Schüler zur Übernahme auswählen</span>
							</svws-ui-checkbox>
						</th>
						<th scope="col" class="border-l p-2 text-center">Jahrgang</th>
						<th scope="col" class="border-r p-2 text-center">Klasse</th>
						<th scope="col" class="border-l p-2 text-center">Jahrgang</th>
						<th scope="col" class="border-r p-2 text-center">Klasse</th>
						<th v-if="manager.aktiverTab.value !== 'aktuell'" scope="col" class="text-left">Hinweis</th>
						<th v-if="manager.zeigtLoeschspalte.value" class="p-2 text-center">
							<svws-ui-checkbox :model-value="manager.alleZumEntfernenMarkiert.value" :indeterminate="manager.teilweiseZumEntfernenMarkiert.value"
								color="error" class="[&_input:enabled]:accent-ui-danger" :disabled="laden"
								title="Alle sichtbaren Schüler zum Entfernen auswählen" @update:model-value="manager.markiereAlleZumEntfernen">
								<span class="sr-only">Alle sichtbaren Schüler zum Entfernen auswählen</span>
							</svws-ui-checkbox>
						</th>
					</template>
				</template>
				<template #default="{ row: eintrag }">
					<th scope="row" class="p-2 text-left font-normal">{{ eintrag.nachname }}</th>
					<td class="p-2 text-left">{{ eintrag.vorname }}</td>
					<td class="whitespace-nowrap px-1 text-center">
						<abbr v-if="eintrag.statusLabel" :title="eintrag.statusLabel"
							class="inline-flex items-center rounded-sm border border-ui bg-ui px-1 text-base leading-tight no-underline">
							{{ eintrag.statusLabel.charAt(0) }}
						</abbr>
					</td>
					<td v-if="manager.aktiverTab.value === 'fehlende'" class="p-2">
						<div class="flex justify-center">
							<svws-ui-checkbox v-model="eintrag.uebernehmen" :disabled="laden || eintrag.entfernen">
								<span class="sr-only">{{ eintrag.vorname }} {{ eintrag.nachname }} übernehmen</span>
							</svws-ui-checkbox>
						</div>
					</td>
					<td class="border-l p-2 text-center">
						{{ jahrgangAnzeige(manager.aktiverTab.value === 'abweichungen' ? eintrag.vorgeschlagenerJahrgang : eintrag.quelljahrgang) }}
					</td>
					<td class="border-r p-2 text-center">
						{{ (manager.aktiverTab.value === 'abweichungen' ? eintrag.vorgeschlageneKlasse : eintrag.quellklasse) ?? "-" }}
					</td>
					<td class="border-l p-2 text-center">
						<div class="flex justify-center">
							<ui-select v-if="manager.istBearbeitungsTab.value" :model-value="eintrag.jahrgang"
								@update:model-value="jahrgang => manager.setzeZieljahrgang(eintrag, jahrgang)"
								class="w-24! text-left" :manager="zieljahrgangSelectManager" :label="eintrag.jahrgang ? 'Zieljahrgang' : '-'"
								:required="eintrag.uebernehmen || manager.hatUvAenderung(eintrag)"
								:disabled="laden || eintrag.entfernen" :removable="false" :searchable="false" headless />
							<span v-else>{{ jahrgangAnzeige(eintrag.uvJahrgang) }}</span>
						</div>
					</td>
					<td class="border-r p-2 text-center">
						<div class="flex justify-center">
							<ui-select v-if="manager.istBearbeitungsTab.value"
								:key="eintrag.jahrgang?.id" :model-value="eintrag.klasse"
								@update:model-value="klasse => manager.setzeZielklasse(eintrag, klasse)"
								class="w-32! text-left" :label="eintrag.klasse ? 'Zielklasse' : '-'"
								:manager="klassenManager.get(eintrag.jahrgang?.id ?? -1) ?? keineKlassen" :searchable="false" headless removable
								:disabled="laden || eintrag.entfernen || !eintrag.jahrgang" />
							<span v-else>{{ eintrag.uvKlasse?.text ?? "-" }}</span>
						</div>
					</td>
					<td v-if="manager.aktiverTab.value !== 'aktuell'" class="p-2 text-left">
						<p v-if="eintrag.abschluss">Versetzungsvermerk: Abschluss.</p>
						<p v-if="!eintrag.inQuelle">Kein Eintrag im Quellabschnitt.</p>
						<template v-if="manager.istBearbeitungsTab.value">
							<p v-if="!eintrag.hinweise.isEmpty()">{{ [...eintrag.hinweise].join(" ") }}</p>
							<p v-if="eintrag.klasse?.vorlagenkonflikt">
								Für {{ eintrag.klasse.kuerzelNeueKlasse }} gibt es unterschiedliche Vorlagen. Die Klasse wird ohne Vorlage angelegt.
							</p>
							<p v-if="!manager.istZuordnungGueltig(eintrag)">Zieljahrgang und Zielklasse prüfen.</p>
							<p v-else-if="manager.aktiverTab.value === 'fehlende' && eintrag.klaerungsfall && !eintrag.uebernehmen">
								Zuordnung prüfen und zur Übernahme auswählen.
							</p>
						</template>
					</td>
					<td v-if="manager.zeigtLoeschspalte.value" class="p-2">
						<div class="flex justify-center">
							<svws-ui-checkbox :model-value="eintrag.entfernen"
								@update:model-value="entfernen => manager.markiereZumEntfernen(eintrag, entfernen)"
								color="error" class="[&_input:enabled]:accent-ui-danger" :disabled="laden"
								:title="`${eintrag.vorname} ${eintrag.nachname} aus dem UV-Plan entfernen`">
								<span class="sr-only">{{ eintrag.vorname }} {{ eintrag.nachname }} aus dem UV-Plan entfernen</span>
							</svws-ui-checkbox>
						</div>
					</td>
				</template>
			</ui-table-grid>
		</div>
	</svws-ui-tab-bar>
</template>

<script setup lang="ts">

	import { computed, watch } from "vue";

	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import UiTableGrid from "@ui/ui/controls/tablegrid/UiTableGrid.vue";

	import type { Klassenoption, UvSchuelerImportVorschauManager, Vorschauzeile } from "./UvSchuelerImportVorschauManager";

	const props = defineProps<{ manager: UvSchuelerImportVorschauManager; laden: boolean }>();

	watch(() => props.manager.zielklassen.value, klassen => {
		props.manager.filterZielklassen.value = props.manager.filterZielklassen.value.filter(klasse => klassen.includes(klasse));
	});

	const jahrgangText = (jahrgang: JahrgangsDaten) => jahrgang.kuerzel ?? String(jahrgang.id);

	const zieljahrgangSelectManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => props.manager.jahrgaenge),
		optionDisplayText: jahrgangText,
		selectionDisplayText: jahrgangText,
		sort: "unsorted",
	});

	function jahrgangAnzeige(jahrgang: JahrgangsDaten | null): string {
		return jahrgang === null ? "-" : jahrgangText(jahrgang);
	}

	const keineKlassen = new SelectManager<Klassenoption>({ options: [] });
	const klassenManager = computed(() => new Map([...props.manager.klassenNachJahrgang].map(([id, klassen]) => [id, new SelectManager<Klassenoption>({
		options: klassen, optionDisplayText: klasse => klasse.text, selectionDisplayText: klasse => klasse.text, sort: "unsorted",
	})])));

	const sichtbareVorschlaege = computed(() => props.manager.sichtbareVorschlaege.value);
	const gridManager = computed(() => {
		const columns = [
			{ kuerzel: "nachname", name: "Nachname", width: "minmax(8rem, 1fr)" },
			{ kuerzel: "vorname", name: "Vorname", width: "minmax(7rem, 1fr)" },
			{ kuerzel: "status", name: "Status", width: "2rem" },
		];
		if (props.manager.aktiverTab.value === "fehlende") {
			columns.push({ kuerzel: "uebernehmen", name: "Übernehmen", width: "8rem" });
		}
		columns.push(
			{ kuerzel: "quelljahrgang", name: "Jahrgang", width: "7rem" },
			{ kuerzel: "quellklasse", name: "Klasse", width: "8rem" },
			{ kuerzel: "zieljahrgang", name: "Jahrgang", width: "7rem" },
			{ kuerzel: "zielklasse", name: "Klasse", width: "9rem" }
		);
		if (props.manager.aktiverTab.value !== "aktuell") {
			columns.push({ kuerzel: "hinweis", name: "Hinweis", width: "minmax(12rem, 2fr)" });
		}
		if (props.manager.zeigtLoeschspalte.value) {
			columns.push({ kuerzel: "entfernen", name: "Entfernen", width: "3rem" });
		}
		return new GridManager<number, Vorschauzeile, Vorschauzeile[]>({ daten: sichtbareVorschlaege, getRowKey: row => row.idSchueler, columns });
	});

</script>
