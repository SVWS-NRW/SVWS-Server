<template>
	<svws-ui-input-wrapper :grid="2">
		<div class="col-span-full">
			<span class="font-bold">{{ row.text }}</span>
			<div v-if="row.idsPresent.length > 0">
				Bei {{ row.idsPresent.length }} von {{ liste.count }} Schülern bereits vorhanden, deren Einträge bleiben unverändert.
			</div>
		</div>
		<svws-ui-text-input placeholder="Start des Schulbesuchs" type="date" v-model="datumVon" />
		<svws-ui-text-input placeholder="Ende des Schulbesuchs" type="date" v-model="datumBis" />
		<ui-select label="Jahrgang von" v-model="jahrgangVon" :manager="jahrgangVonManager" :disabled="!datumVon" />
		<ui-select label="Jahrgang bis" v-model="jahrgangBis" :manager="jahrgangBisManager" :disabled="!datumBis" />
		<ui-select label="Schulgliederung" class="col-span-full" v-model="schulgliederung" :manager="schulgliederungManager" :disabled="!datumBis" />
	</svws-ui-input-wrapper>
</template>

<script setup lang="ts">

	import type { WritableComputedRef } from "vue";
	import { computed } from "vue";

	import type { JahrgaengeKatalogEintrag } from "@core/asd/data/jahrgang/JahrgaengeKatalogEintrag";
	import type { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
	import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
	import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
	import type { Schulform } from "@core/asd/types/schule/Schulform";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { DateUtils } from "@core/core/utils/DateUtils";
	import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";

	import type { GruppenprozessListeRow } from "~/states/GruppenprozessListe";
	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";
	import type { BisherigeSchulenListe } from "~/states/schueler/SchuelerSchulbesuchBereich";
	import { SchuelerSchulbesuchBereich } from "~/states/schueler/SchuelerSchulbesuchBereich";

	const props = defineProps<{
		/** Die ausstehenden Ergänzungen der bisher besuchten Schulen */
		liste: BisherigeSchulenListe;
		/** Die Zeile mit der Schule, die ergänzt wird */
		row: GruppenprozessListeRow<SchuelerSchulbesuchSchule>;
	}>();

	const herkunftschulenState = useHerkunftschulenState();
	const bereich = useSchuelerAuswahlState().gruppenprozesse.bereichOrException(SchuelerSchulbesuchBereich.SCHLUESSEL);

	const schulform = computed<Schulform | null>(() => herkunftschulenState.getSchulform(herkunftschulenState.herkunftschulen.byId.get(props.row.idKatalog)));

	function createDatum(attr: "datumVon" | "datumBis"): WritableComputedRef<string | null> {
		return computed({
			get: () => props.liste.getValue(props.row.idKatalog, attr),
			set: value => bereich.setDatumBisherigeSchule(props.row.idKatalog, attr, value),
		});
	}

	const datumVon = createDatum("datumVon");
	const datumBis = createDatum("datumBis");

	// Die Kataloge richten sich wie in der Einzelansicht nach dem Schuljahr des Datums
	const jahrVon = computed<number>(() => (datumVon.value === null) ? -1 : DateUtils.getSchuljahrFromDateISO8601(datumVon.value));
	const jahrBis = computed<number>(() => (datumBis.value === null) ? -1 : DateUtils.getSchuljahrFromDateISO8601(datumBis.value));

	const jahrgangVon = computed<JahrgaengeKatalogEintrag | null>({
		get: () => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(jahrVon.value, props.liste.getValue(props.row.idKatalog, "jahrgangVon") ?? ""),
		set: value => props.liste.setValue(props.row.idKatalog, "jahrgangVon", value?.schluessel ?? null),
	});

	const jahrgangBis = computed<JahrgaengeKatalogEintrag | null>({
		get: () => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(jahrBis.value, props.liste.getValue(props.row.idKatalog, "jahrgangBis") ?? ""),
		set: value => props.liste.setValue(props.row.idKatalog, "jahrgangBis", value?.schluessel ?? null),
	});

	const schulgliederung = computed<SchulgliederungKatalogEintrag | null>({
		get: () => Schulgliederung.data().getEintragBySchuljahrUndSchluessel(jahrBis.value, props.liste.getValue(props.row.idKatalog, "schluesselSchulgliederung") ?? ""),
		set: value => props.liste.setValue(props.row.idKatalog, "schluesselSchulgliederung", value?.schluessel ?? null),
	});

	const text = { schulformen: schulform, optionDisplayText: "text", selectionDisplayText: "text" } as const;
	const jahrgangVonManager = new CoreTypeSelectManager({ clazz: Jahrgaenge.class, schuljahr: jahrVon, ...text });
	const jahrgangBisManager = new CoreTypeSelectManager({ clazz: Jahrgaenge.class, schuljahr: jahrBis, ...text });
	const schulgliederungManager = new CoreTypeSelectManager({ clazz: Schulgliederung.class, schuljahr: jahrBis, ...text });

</script>
