<template>
	<div class="page page-grid-cards">
		<div v-if="!hatReportCards">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<svws-ui-input-wrapper class="flex flex-col gap-4">
			<report-cards :ui-nutzung="ReportingReportvorlageUiNutzung.LEHRER"
				:ids="idsJeDatenContext"
				:stundenplaene
				v-model:current-action="currentAction"
				@update:hat-vorlagen="hatVorlagen => hatReportCards = hatVorlagen" />
		</svws-ui-input-wrapper>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import { ReportingReportvorlageDatenContext } from "@core/core/types/reporting/ReportingReportvorlageDatenContext";
	import { ReportingReportvorlageUiNutzung } from "@core/core/types/reporting/ReportingReportvorlageUiNutzung";
	import type { List } from "@core/java/util/List";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	const lehrerAuswahlState = useLehrerAuswahlState();

	const hatReportCards = ref<boolean>(false);

	const idsJeDatenContext = new Map<ReportingReportvorlageDatenContext, () => List<number>>([
		[ReportingReportvorlageDatenContext.LEHRER, () => lehrerAuswahlState.liste.auswahlKeyList()],
		[ReportingReportvorlageDatenContext.STUNDENPLANUNG_LEHRER, () => lehrerAuswahlState.liste.auswahlKeyList()],
	]);

	const stundenplaene = computed(() => [...lehrerAuswahlState.mapStundenplaene.values()]);

	const { currentAction } = useCurrentAction();

</script>
