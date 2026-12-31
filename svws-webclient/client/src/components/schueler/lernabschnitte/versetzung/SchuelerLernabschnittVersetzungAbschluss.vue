<template>
	<div class="page page-grid-cards">
		<div class="flex flex-col gap-y-8 lg:gap-y-12">
			<svws-ui-content-card title="Versetzung">
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Versetzungsvermerk" v-model="versetzungsvermerk" :manager="versetzungsvermerkManager" :readonly searchable />
					<svws-ui-select title="Folgeklasse" :readonly v-model="folgeklasse" :items="abschluss.folgeklassen" :item-text="i => `${i.kuerzel}`" autocomplete />
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<schueler-abschluss-sek1-ergebnis v-if="abschluss.bereich === 'Realschule'" />
			<svws-ui-content-card v-else title="Abschluss">
				<p class="text-ui-secondary">Die Anzeige und die Berechnung des Abschlusses werden für diese Schulform noch nicht unterstützt.</p>
			</svws-ui-content-card>
		</div>
		<div class="flex flex-col gap-y-8 lg:gap-y-12">
			<schueler-abschluss-realschule v-if="(abschluss.bereich === 'Realschule') && abschluss.hatBerechnung" />
			<schueler-abschluss-protokoll />
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from 'vue';

	import type { KlassenDaten } from '@core/asd/data/klassen/KlassenDaten';
	import type { VersetzungsvermerkKatalogEintrag } from '@core/asd/data/schueler/VersetzungsvermerkKatalogEintrag';
	import { Versetzungsvermerk } from '@core/asd/types/schueler/Versetzungsvermerk';
	import { useSchuleState } from '@ui/states/SchuleState';
	import { CoreTypeSelectManager } from '@ui/ui/controls/select/manager/CoreTypeSelectManager';

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const abschluss = lernabschnitte.abschluss;

	const readonly = computed<boolean>(() => !abschluss.hatKompetenzUpdate);

	const versetzungsvermerkManager = new CoreTypeSelectManager({
		clazz: Versetzungsvermerk.class,
		schuljahr: computed<number>(() => lernabschnitte.schuljahr),
		schulformen: useSchuleState().schulform,
	});

	const versetzungsvermerk = computed<VersetzungsvermerkKatalogEintrag | null>({
		get: () => abschluss.versetzungsvermerk,
		set: (value) => void lernabschnitte.patchLernabschnitt({ idVersetzungsvermerk: value?.id ?? null }),
	});

	const folgeklasse = computed<KlassenDaten | undefined>({
		get: () => abschluss.folgeklasse ?? undefined,
		set: (value) => void lernabschnitte.patchLernabschnitt({ folgeklassenID: (value === undefined) ? null : value.id }),
	});

</script>
