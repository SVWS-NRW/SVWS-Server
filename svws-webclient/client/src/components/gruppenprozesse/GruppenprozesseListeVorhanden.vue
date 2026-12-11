<template>
	<svws-ui-tooltip :indicator="false">
		{{ row.idsPresent.length }} von {{ liste.count }}
		<template #content>
			<div v-if="row.idsPresent.length > 0">Vorhanden: {{ liste.getBezeichnungen(row.idsPresent) }}</div>
			<div v-if="row.idsMissing.length > 0">Fehlt: {{ liste.getBezeichnungen(row.idsMissing) }}</div>
		</template>
	</svws-ui-tooltip>
</template>

<script setup lang="ts" generic="T extends object, A extends keyof T">

	import type { GruppenprozessListe, GruppenprozessListeRow } from "~/states/GruppenprozessListe";

	defineProps<{
		/** Die Liste mit den ausstehenden Änderungen */
		liste: GruppenprozessListe<T, A>;
		/** Die Zeile, deren Vorkommen angezeigt wird */
		row: GruppenprozessListeRow<T>;
	}>();

</script>
