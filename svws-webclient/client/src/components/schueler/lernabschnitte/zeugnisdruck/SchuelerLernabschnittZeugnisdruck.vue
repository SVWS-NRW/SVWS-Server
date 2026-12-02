<template>
	<div class="w-250 p-4">
		<svws-ui-content-card>
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-text-input placeholder="Konferenz-Datum" :model-value="lernabschnitte.lernabschnitt.datumKonferenz" type="date" disabled />
				<svws-ui-text-input placeholder="Zeugnis-Datum" :model-value="lernabschnitte.lernabschnitt.datumZeugnis" @change="datumZeugnis=>lernabschnitte.patchLernabschnitt({ datumZeugnis })" type="date" focus />
			</svws-ui-input-wrapper>
			<svws-ui-spacing />
			<svws-ui-input-wrapper class="opacity-50">
				<svws-ui-todo> TODO: nur Anzeige - abschluss </svws-ui-todo>
				<svws-ui-todo> TODO: nur Anzeige - abschlussBerufsbildend </svws-ui-todo>
				<svws-ui-todo> TODO: zeugnisart </svws-ui-todo>
			</svws-ui-input-wrapper>
			<svws-ui-spacing />
			<svws-ui-input-wrapper>
				<svws-ui-textarea-input placeholder="Zeugnisbemerkungen" :readonly :model-value="lernabschnitte.lernabschnitt.bemerkungen.zeugnisAllgemein"
					@change="zeugnisAllgemein => lernabschnitte.patchBemerkungen({ zeugnisAllgemein: zeugnisAllgemein === null ? '' : zeugnisAllgemein })" resizeable="vertical" :autoresize="true" />
				<svws-ui-textarea-input placeholder="Arbeits- und Sozialverhalten" :readonly :model-value="lernabschnitte.lernabschnitt.bemerkungen.zeugnisASV"
					@change="zeugnisASV => lernabschnitte.patchBemerkungen({ zeugnisASV: zeugnisASV === null ? '' : zeugnisASV })" resizeable="vertical" :autoresize="true" />
				<svws-ui-textarea-input placeholder="Außerunterrichtliches Engagement" :readonly :model-value="lernabschnitte.lernabschnitt.bemerkungen.zeugnisAUE"
					@change="zeugnisAUE => lernabschnitte.patchBemerkungen({ zeugnisAUE: zeugnisAUE === null ? '' : zeugnisAUE })" resizeable="vertical" :autoresize="true" />
				<svws-ui-textarea-input placeholder="Bemerkung Versetzung" :readonly :model-value="lernabschnitte.lernabschnitt.bemerkungen.versetzungsentscheidung"
					@change="versetzungsentscheidung => lernabschnitte.patchBemerkungen({ versetzungsentscheidung: versetzungsentscheidung === null ? '' : versetzungsentscheidung })"
					resizeable="vertical" :autoresize="true" />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const benutzerState = useBenutzerState();

	const readonly = computed<boolean>(() => !(benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)
		|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN))
	);

</script>
