<template>
	<div class="page page-grid-cards">
		<div v-if="!hatReportCards">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<div class="flex flex-col gap-4">
			<report-cards :ui-nutzung="ReportingReportvorlageUiNutzung.KLASSEN" :ids="idsJeDatenContext" :stundenplaene
				v-model:current-action="currentAction" @update:hat-vorlagen="hatVorlagen => hatReportCards = hatVorlagen" />
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import { ReportingReportvorlageDatenContext } from "@core/core/types/reporting/ReportingReportvorlageDatenContext";
	import { ReportingReportvorlageUiNutzung } from "@core/core/types/reporting/ReportingReportvorlageUiNutzung";
	import type { List } from "@core/java/util/List";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const klassenState = useKlassenAuswahlState();

	const hatReportCards = ref<boolean>(false);

	/** Die Klassen liefern Klassen-IDs und für schülerbezogene Vorlagen die IDs der Schüler aus den gewählten Klassen. */
	const idsJeDatenContext = new Map<ReportingReportvorlageDatenContext, () => List<number>>([
		[ReportingReportvorlageDatenContext.KLASSEN, () => klassenState.liste.auswahlKeyList()],
		[ReportingReportvorlageDatenContext.STUNDENPLANUNG_KLASSEN, () => klassenState.liste.auswahlKeyList()],
		[ReportingReportvorlageDatenContext.SCHUELER, () => klassenState.getSchuelerIDsDerAuswahl()],
	]);

	const stundenplaene = computed(() => [...klassenState.mapStundenplaene.values()]);

	const { currentAction } = useCurrentAction();

</script>
