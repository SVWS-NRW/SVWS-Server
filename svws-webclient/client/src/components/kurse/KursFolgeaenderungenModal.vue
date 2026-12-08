<template>
	<svws-ui-modal :show="query.info !== null" @update:show="onUpdateShow" :auto-close="false" :close-in-title="false" size="small">
		<template #modalTitle>Leistungsdaten werden geändert</template>
		<template #modalDescription>
			<div v-if="query.info !== null" class="flex flex-col gap-4 text-left">
				<div>
					Die Änderung wird auch in die Leistungsdaten der Schüler übernommen.<br>
					Geändert: {{ query.info.attribute.join(", ") }}<br>
					Betroffen: {{ query.info.countSchueler }} Schüler in {{ query.info.countKurse }} {{ (query.info.countKurse === 1) ? "Kurs" : "Kursen" }}
				</div>
				<div v-if="query.info.isKursartChanged">
					Mit der Kursart wird ggf. auch das Abiturfach in den Leistungsdaten angepasst: In einem Grundkurs entfällt ein 1. oder 2. Abiturfach,
					in einem Leistungskurs wird ein fehlendes Abiturfach als 1. Abiturfach eingetragen.
				</div>
				<div v-if="query.info.schuelerDoppeltesFach.length > 0" class="text-ui-danger">
					Achtung: Diese Schüler haben das neue Fach danach mehrfach: {{ schuelerDoppeltesFach }}
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="query.reply(false)">Abbrechen</svws-ui-button>
			<svws-ui-button type="primary" @click="query.reply(true)">Fortfahren</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	/** Die Abfrage, die das Modal anzeigt und beantwortet */
	const query = useKurseAuswahlState().stammdaten.query;

	/** Die maximale Anzahl der Schüler, die namentlich genannt werden */
	const maxCount = 10;

	const schuelerDoppeltesFach = computed<string>(() => {
		const names = query.info?.schuelerDoppeltesFach ?? [];
		const text = names.slice(0, maxCount).join("; ");
		return (names.length > maxCount) ? `${text} und ${names.length - maxCount} weitere` : text;
	});

	/** Ein Schließen des Modals auf anderem Weg als über die Knöpfe gilt als Abbrechen */
	function onUpdateShow(show: boolean) {
		if (!show) {
			query.reply(false);
		}
	}

</script>
