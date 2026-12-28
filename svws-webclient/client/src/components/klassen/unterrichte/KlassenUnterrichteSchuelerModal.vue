<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>{{ titel }}</template>
		<template #modalContent>
			<div class="flex flex-col gap-6 text-left overflow-y-auto -m-1 p-1">
				<template v-for="gruppe in gruppen" :key="gruppe.titel">
					<klassen-unterrichte-schueler-gruppe v-if="gruppe.schueler.length > 0" :gruppe @leistungsdaten="emit('update:show', false)" />
				</template>
			</div>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import type { KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
		/** Der Titel des Modals */
		titel: string;
		/** Die Gruppen der Schüler, leere Gruppen werden nicht angezeigt */
		gruppen: KlassenUnterrichtSchuelerGruppe[];
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

</script>
