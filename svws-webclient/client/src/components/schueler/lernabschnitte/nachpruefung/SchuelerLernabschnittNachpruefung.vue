<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<svws-ui-todo />
			<div v-if="lernabschnitte.lernabschnitt.nachpruefungen !== null">
				<div>mögliche Nachprüfungsfächer</div>
				<div v-for="fach in lernabschnitte.lernabschnitt.nachpruefungen!.moegliche" :key="fach">
					{{ fach }}
				</div>
				<div>Nachprüfungen</div>
				<div v-for="pruefung in lernabschnitte.lernabschnitt.nachpruefungen!.pruefungen" :key="pruefung.fachID">
					{{ `${pruefung.grund} ${pruefung.datum} ${pruefung.fachID} ${pruefung.note}` }}
				</div>
			</div>
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;

</script>
