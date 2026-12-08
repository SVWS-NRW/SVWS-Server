<template>
	<gruppenprozesse-liste :liste :name :column-name :katalog :values="['Stunden']">
		<template #values="{ row, disabled }">
			<td>
				<svws-ui-input-number headless :placeholder="`Stunden ${row.text}`" :model-value="liste.getValue(row.idKatalog, 'anzahl')"
					@update:model-value="value => liste.setValue(row.idKatalog, 'anzahl', value)" :disabled :min="0" :decimal-places="2" :steps="false" />
			</td>
		</template>
	</gruppenprozesse-liste>
</template>

<script setup lang="ts">

	import GruppenprozesseListe from "~/components/gruppenprozesse/GruppenprozesseListe.vue";
	import type { LehrerStundenListe } from "~/states/lehrer/LehrerPersonaldatenBereich";

	defineProps<{
		/** Die Liste der Mehrleistungen, Minderleistungen oder Anrechnungen */
		liste: LehrerStundenListe;
		/** Der Name der Tabelle */
		name: string;
		/** Die Überschrift der Spalte mit dem Grund */
		columnName: string;
		/** Die IDs der Gründe, die ergänzt werden können */
		katalog: number[];
	}>();

</script>
