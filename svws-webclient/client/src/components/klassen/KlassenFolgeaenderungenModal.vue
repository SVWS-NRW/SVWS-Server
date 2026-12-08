<template>
	<svws-ui-modal :show="query.info !== null" @update:show="onUpdateShow" :auto-close="false" :close-in-title="false" size="small">
		<template #modalTitle>Lernabschnitte werden geändert</template>
		<template #modalDescription>
			<div v-if="query.info !== null" class="flex flex-col gap-4 text-left">
				<div>
					Die Änderung wird auch in die aktuellen Lernabschnitte der Schüler übernommen.<br>
					Geändert: {{ query.info.attribute.join(", ") }}<br>
					Betroffen: {{ query.info.countSchueler }} Schüler in {{ query.info.countKlassen }} {{ (query.info.countKlassen === 1) ? "Klasse" : "Klassen" }}
				</div>
				<div>Davon abweichende Angaben einzelner Schüler werden dabei überschrieben.</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="query.reply(false)">Abbrechen</svws-ui-button>
			<svws-ui-button type="primary" @click="query.reply(true)">Fortfahren</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	/** Die Abfrage, die das Modal anzeigt und beantwortet */
	const query = useKlassenAuswahlState().stammdaten.query;

	/** Ein Schließen des Modals auf anderem Weg als über die Knöpfe gilt als Abbrechen */
	function onUpdateShow(show: boolean) {
		if (!show) {
			query.reply(false);
		}
	}

</script>
