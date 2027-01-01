<template>
	<svws-ui-content-card v-if="abschluss.daten !== null" title="Abschluss">
		<svws-ui-input-wrapper :grid="2">
			<p v-if="abschluss.hatAnderePruefungsordnung" class="col-span-full text-ui-danger">
				Bei dem Lernabschnitt ist die Prüfungsordnung {{ lernabschnitte.lernabschnitt.pruefungsOrdnung }} eingetragen. Ein Abschluss kann hier
				erst eingetragen werden, wenn die Prüfungsordnung unter „Allgemein“ angepasst wurde.
			</p>
			<p v-if="abschluss.fehltTypKlasse10 && !abschluss.hatAnderePruefungsordnung" class="col-span-full text-ui-danger">
				Eine Berechnung und das Eintragen eines Abschlusses sind erst möglich, wenn unter „Allgemein“ die Prüfungsordnung für die Klasse 10 Typ A oder Typ B
				eingetragen wurde.
			</p>
			<p v-if="kuerzelNichtZugeordnet !== null" class="col-span-full">
				Bei dem Lernabschnitt ist bereits der Abschluss {{ kuerzelNichtZugeordnet }} eingetragen, der hier nicht ausgewählt werden kann. Er bleibt
				erhalten, bis ein anderer Abschluss eingetragen wird, und wird dann durch diesen ersetzt.
			</p>
			<ui-select class="col-span-full" label="Abschluss" v-model="idAbschluss" :manager="abschlussManager" :readonly="readonly || abschluss.hatAnderePruefungsordnung || abschluss.fehltTypKlasse10" />
			<ui-select label="Abschlussart" v-model="idAbschlussart" :manager="abschlussartManager" :readonly />
			<svws-ui-checkbox v-if="abschluss.hatPrognose" class="self-center" v-model="istPrognose" :readonly>Abschluss ist eine Prognose</svws-ui-checkbox>
			<ui-select-multi class="col-span-full" label="Mögliche Nachprüfungsfächer" v-model="npFaecher" :manager="npFaecherManager" :readonly />
		</svws-ui-input-wrapper>
	</svws-ui-content-card>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { SchulabschlussAllgemeinbildendKatalogEintrag } from "@core/asd/data/schule/SchulabschlussAllgemeinbildendKatalogEintrag";
	import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	/** Die Bezeichnungen der Abschlussarten, der Index entspricht der ID */
	const abschlussarten = ["Jahrgang ohne Abschluss", "Abschluss erreicht", "Ohne Abschluss", "Ohne Abschluss, Nachprüfung möglich"];

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const abschluss = lernabschnitte.abschluss;

	const readonly = computed<boolean>(() => !abschluss.hatKompetenzUpdate);

	const abschlussManager = new SelectManager<SchulabschlussAllgemeinbildendKatalogEintrag>({
		options: computed(() => abschluss.abschluesse),
		optionDisplayText: eintrag => eintrag.text,
		selectionDisplayText: eintrag => eintrag.text,
		sort: "unsorted",
	});

	const idAbschluss = computed<SchulabschlussAllgemeinbildendKatalogEintrag | null>({
		get: () => {
			const id = abschluss.daten?.idAbschluss ?? null;
			return (id === null) ? null : SchulabschlussAllgemeinbildend.data().getEintragByID(id);
		},
		set: (value) => void abschluss.patch({ idAbschluss: value?.id ?? null }),
	});

	const kuerzelNichtZugeordnet = computed<string | null>(() => abschluss.daten?.kuerzelAbschlussNichtZugeordnet ?? null);

	const abschlussartManager = new SelectManager<number>({
		options: [...abschlussarten.keys()],
		optionDisplayText: id => abschlussarten[id],
		selectionDisplayText: id => abschlussarten[id],
		sort: "unsorted",
	});

	const idAbschlussart = computed<number | null>({
		get: () => abschluss.daten?.idAbschlussart ?? null,
		set: (value) => void abschluss.patch({ idAbschlussart: value }),
	});

	const istPrognose = computed<boolean>({
		get: () => abschluss.daten?.istAbschlussPrognose ?? false,
		set: (value) => void abschluss.patch({ istAbschlussPrognose: value }),
	});

	const npFaecher = computed<Iterable<string>>({
		get: () => [...abschluss.daten?.npFaecher ?? []],
		set: (value) => {
			const faecher = new ArrayList<string>();
			for (const fach of value) {
				faecher.add(fach);
			}
			void abschluss.patch({ npFaecher: faecher });
		},
	});

	const npFaecherManager = new SelectManager<string>({
		options: computed(() => abschluss.nachpruefungsfaecher),
		sort: "unsorted",
	});

</script>
