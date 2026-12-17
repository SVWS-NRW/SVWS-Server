<template>
	<div class="page page-grid-cards">
		<div v-if="!hatReportCards">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<div class="flex flex-col gap-4">
			<report-cards :ui-nutzung="ReportingReportvorlageUiNutzung.KURSE" :ids="idsJeDatenContext"
				v-model:current-action="currentAction" @update:hat-vorlagen="hatVorlagen => hatReportCards = hatVorlagen" />
		</div>
	</div>
</template>

<script setup lang="ts">
	import { ref } from "vue";

	import { ReportingReportvorlageDatenContext } from "@core/core/types/reporting/ReportingReportvorlageDatenContext";
	import { ReportingReportvorlageUiNutzung } from "@core/core/types/reporting/ReportingReportvorlageUiNutzung";
	import type { List } from "@core/java/util/List";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";

	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	const kurseAuswahlState = useKurseAuswahlState();

	const { currentAction } = useCurrentAction();

	const hatReportCards = ref<boolean>(false);

	const idsJeDatenContext = new Map<ReportingReportvorlageDatenContext, () => List<number>>([
		[ReportingReportvorlageDatenContext.KURSE, () => kurseAuswahlState.liste.auswahlKeyList()],
	]);

</script>
