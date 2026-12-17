<template>
	<div class="page page-grid-cards">
		<div v-if="!hatReportCards">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<svws-ui-input-wrapper class="flex flex-col gap-4">
			<report-cards :ui-nutzung="ReportingReportvorlageUiNutzung.SCHUELER" :ids="idsJeDatenContext" :stundenplaene
				v-model:current-action="currentAction" @update:hat-vorlagen="hatVorlagen => hatReportCards = hatVorlagen" />
		</svws-ui-input-wrapper>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import { ReportingReportvorlageDatenContext } from "@core/core/types/reporting/ReportingReportvorlageDatenContext";
	import { ReportingReportvorlageUiNutzung } from "@core/core/types/reporting/ReportingReportvorlageUiNutzung";
	import type { List } from "@core/java/util/List";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const schuelerAuswahlState = useSchuelerAuswahlState();

	const hatReportCards = ref<boolean>(false);

	const idsJeDatenContext = new Map<ReportingReportvorlageDatenContext, () => List<number>>([
		[ReportingReportvorlageDatenContext.SCHUELER, () => schuelerAuswahlState.liste.auswahlKeyList()],
		[ReportingReportvorlageDatenContext.STUNDENPLANUNG_SCHUELER, () => schuelerAuswahlState.liste.auswahlKeyList()],
	]);

	const stundenplaene = computed(() => [...schuelerAuswahlState.mapStundenplaene.values()]);

	const { currentAction } = useCurrentAction();

</script>
