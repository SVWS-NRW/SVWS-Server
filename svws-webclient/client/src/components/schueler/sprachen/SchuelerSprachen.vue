<template>
	<!-- Ohne geladene Sprachen, z.B. beim Verlassen der Ansicht nach dem Verwerfen der Daten, wird nichts angezeigt -->
	<div v-if="sprachen.hasDaten" class="page page-flex-col min-w-196 max-w-354">
		<schueler-sprachbelegung :sprachbelegungen :patch-sprachbelegung :add-sprachbelegung :remove-sprachbelegungen :readonly />
		<schueler-sprachpruefung-herkunftssprachlich :sprachpruefungen :patch-sprachpruefung :add-sprachpruefung :remove-sprachpruefungen :readonly />
		<schueler-sprachpruefung-feststellungspruefung :sprachpruefungen :patch-sprachpruefung :add-sprachpruefung :remove-sprachpruefungen :readonly />
	</div>
</template>

<script setup lang="ts">

	import { computed } from 'vue';

	import type { Sprachbelegung } from '@core/asd/data/schueler/Sprachbelegung';
	import type { Sprachpruefung } from '@core/asd/data/schueler/Sprachpruefung';
	import { BenutzerKompetenz } from '@core/core/types/benutzer/BenutzerKompetenz';
	import { useBenutzerState } from '@ui/states/BenutzerState';

	import { useSchuelerAuswahlState } from '~/states/schueler/SchuelerAuswahlState';

	const benutzerState = useBenutzerState();
	const schuelerAuswahlState = useSchuelerAuswahlState();
	const sprachen = schuelerAuswahlState.sprachen;

	const sprachbelegungen = () => sprachen.belegungen.entries;
	const sprachpruefungen = () => sprachen.pruefungen.entries;
	const patchSprachbelegung = (daten: Partial<Sprachbelegung>, sprache: string) => sprachen.belegungen.patch(daten, sprache);
	const addSprachbelegung = (daten: Partial<Sprachbelegung>) => sprachen.belegungen.add(daten);
	const removeSprachbelegungen = (belegungen: Sprachbelegung[]) => sprachen.belegungen.remove(belegungen);
	const patchSprachpruefung = (daten: Partial<Sprachpruefung>, id: number) => sprachen.pruefungen.patch(daten, id);
	const addSprachpruefung = (daten: Partial<Sprachpruefung>) => sprachen.pruefungen.add(daten);
	const removeSprachpruefungen = (pruefungen: Sprachpruefung[]) => sprachen.pruefungen.remove(pruefungen);

	const readonly = computed<boolean>(() => !(benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)
		|| (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
			&& benutzerState.kompetenzenKlasse.has(schuelerAuswahlState.selected.idKlasse))
	));

</script>
