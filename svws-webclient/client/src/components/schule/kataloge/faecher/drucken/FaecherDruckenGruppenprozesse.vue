<template>
	<div class="page page-grid-cards">
		<div v-if="!hatReportCards">
			Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
		</div>
		<div class="flex flex-col gap-4">
			<report-cards :ui-nutzung="ReportingReportvorlageUiNutzung.FAECHER" :ids="idsJeDatenContext" :stundenplaene
				v-model:current-action="currentAction" @update:hat-vorlagen="hatVorlagen => hatReportCards = hatVorlagen" />
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { StundenplanListeEintrag } from "@core/core/data/stundenplan/StundenplanListeEintrag";
	import { ReportingReportvorlageDatenContext } from "@core/core/types/reporting/ReportingReportvorlageDatenContext";
	import { ReportingReportvorlageUiNutzung } from "@core/core/types/reporting/ReportingReportvorlageUiNutzung";
	import type { List } from "@core/java/util/List";
	import { useCurrentAction } from "@ui/ui/composables/useCurrentAction";

	import type { FaecherDruckenGruppenprozesseProps } from "./FaecherDruckenGruppenprozesseProps";

	const props = defineProps<FaecherDruckenGruppenprozesseProps>();

	const stundenplaeneById = computed<Map<number, StundenplanListeEintrag>>(() => props.manager().stundenplaeneById);
	const hatReportCards = ref<boolean>(false);

	// --- Berichte ---

	const idsJeDatenContext = new Map<ReportingReportvorlageDatenContext, () => List<number>>([
		[ReportingReportvorlageDatenContext.STUNDENPLANUNG_FACH, () => props.manager().liste.auswahlKeyList()],
	]);

	const stundenplaene = computed(() => [...stundenplaeneById.value.values()]);

	/// --- util ---

	const { currentAction } = useCurrentAction();

</script>
