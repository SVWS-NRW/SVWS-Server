<template>
	<div v-if="gruppenprozesse.hasPending" class="flex gap-4">
		<SvwsUiTooltip color="light" :show-arrow="false">
			<template #content>
				<template v-if="gruppenprozesse.isPatchAllowed">
					<div class="font-bold">Änderungen übernehmen:</div>
				</template>
				<template v-else>
					<div class="font-bold">Speichern nicht möglich:</div>
					<div v-for="hinweis of gruppenprozesse.patchHinweise" :key="hinweis">{{ hinweis }}</div>
					<div class="font-bold mt-2">Ausstehende Änderungen:</div>
				</template>
				<template v-for="bereich of summary" :key="bereich.label">
					<div class="mt-1">{{ bereich.label }}</div>
					<div v-for="entry of bereich.entries" :key="entry" class="pl-2">{{ entry }}</div>
				</template>
			</template>
			<svws-ui-button :disabled="!gruppenprozesse.isPatchAllowed || disableSave" @click="speichern" type="primary" size="big">
				Speichern
				<svws-ui-spinner :spinning="loading" />
			</svws-ui-button>
		</SvwsUiTooltip>
		<SvwsUiTooltip color="light" :show-arrow="false">
			<template #content>
				<div class="font-bold">Änderungen verwerfen:</div>
				<template v-for="bereich of summary" :key="bereich.label">
					<div class="mt-1">{{ bereich.label }}</div>
					<div v-for="entry of bereich.entries" :key="entry" class="pl-2">{{ entry }}</div>
				</template>
			</template>
			<svws-ui-button @click="gruppenprozesse.clearPending()" type="danger" size="big">
				Zurücksetzen
			</svws-ui-button>
		</SvwsUiTooltip>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { GenericGruppenprozessState, GruppenprozessPendingSummary } from "~/states/GenericGruppenprozessState";

	const props = withDefaults(defineProps<{
		/** Der Orchestrator der Gruppenprozesse, dessen ausstehende Änderungen aller Bereiche gespeichert oder verworfen werden */
		gruppenprozesse: GenericGruppenprozessState<any>;
		/** Sperrt das Speichern, z.B. bei ungültigen Eingaben */
		disableSave?: boolean;
	}>(), {
		disableSave: false,
	});

	const loading = ref<boolean>(false);

	const maxEntries = 5;

	const summary = computed<GruppenprozessPendingSummary[]>(() => props.gruppenprozesse.pendingSummary.map(bereich => {
		if (bereich.entries.length <= maxEntries) {
			return bereich;
		}
		const entries = [...bereich.entries.slice(0, maxEntries), `… und ${bereich.entries.length - maxEntries} weitere`];
		return { label: bereich.label, entries };
	}));

	async function speichern() {
		loading.value = true;
		try {
			await props.gruppenprozesse.patchMultiple();
		} finally {
			loading.value = false;
		}
	}

</script>
