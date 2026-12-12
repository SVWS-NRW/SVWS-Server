<template>
	<div v-if="unterrichtsdaten.leitungsaufgaben.length === 0" class="text-ui-secondary">Keine Leitungsaufgaben</div>
	<ul v-else class="flex flex-col gap-1">
		<li v-for="aufgabe of unterrichtsdaten.leitungsaufgaben" :key="`${aufgabe.art}|${aufgabe.id}`">
			<button v-if="aufgabe.art === 'Klassenleitung'" type="button" class="inline-flex items-center gap-1 text-left" :title="`Zur Klasse ${aufgabe.bezeichnung}`"
				@click="unterrichtsdaten.gotoKlasse(aufgabe.id)">
				<span class="icon-sm i-ri-link" />
				{{ aufgabe.text }}
			</button>
			<span v-else>{{ aufgabe.text }}</span>
		</li>
	</ul>
</template>

<script setup lang="ts">

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

</script>
