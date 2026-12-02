<template>
	<div class="w-250 p-4">
		<svws-ui-content-card>
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-todo>TODO: istAbschlussPrognose</svws-ui-todo>
				<svws-ui-todo>TODO: versetzungsvermerk</svws-ui-todo>
				<svws-ui-todo>TODO: abschlussart</svws-ui-todo>
				<svws-ui-select title="Folgeklasse" :readonly v-model="folgeklasse" :items="lernabschnitte.klassen" :item-text="i => `${i.kuerzel}`" autocomplete />
			</svws-ui-input-wrapper>
			<svws-ui-spacing />
			<svws-ui-input-wrapper>
				<svws-ui-todo> TODO: abschluss </svws-ui-todo>
				<svws-ui-todo> TODO: abschlussBerufsbildend </svws-ui-todo>
			</svws-ui-input-wrapper>
			<svws-ui-spacing />
			<svws-ui-textarea-input placeholder="Text für Abschluss-Berechnung" :readonly :model-value="lernabschnitte.lernabschnitt.textErgebnisPruefungsalgorithmus"
				@change="textErgebnisPruefungsalgorithmus => lernabschnitte.patchLernabschnitt({ textErgebnisPruefungsalgorithmus })"
				resizeable="vertical" :autoresize="true" />
			<svws-ui-spacing :size="2" />
			<template #actions v-if="!readonly">
				<div class="col-span-full flex gap-4">
					<svws-ui-button type="primary"> Versetzungs-/Abschluss-Berechnung </svws-ui-button>
				</div>
			</template>
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from 'vue';

	import type { KlassenDaten } from '@core/asd/data/klassen/KlassenDaten';
	import { BenutzerKompetenz } from '@core/core/types/benutzer/BenutzerKompetenz';
	import { useBenutzerState } from '@ui/states/BenutzerState';

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const benutzerState = useBenutzerState();

	const readonly = computed<boolean>(() => !(benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)
		|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN))
	);

	const folgeklasse = computed<KlassenDaten | undefined>({
		get: () => {
			const id = lernabschnitte.lernabschnitt.folgeklassenID;
			if (id === null) {
				return undefined;
			}
			return lernabschnitte.getKlasseOrException(id);
		},
		set: (value) => void lernabschnitte.patchLernabschnitt({ folgeklassenID: (value === undefined) ? null : value.id }),
	});

</script>
