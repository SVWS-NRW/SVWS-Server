<template>
	<template v-if="(state.stammdaten.hasDaten && (state.navigator.activeViewType === ViewType.DEFAULT)) || (state.navigator.activeViewType !== ViewType.DEFAULT)">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<div class="svws-headline-wrapper">
					<template v-if="state.navigator.activeViewType === ViewType.DEFAULT">
						<h2 class="svws-headline">
							<span>
								{{ state.stammdaten.datenOrException().bezeichnung }}
							</span>
							<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
								ID: {{ state.stammdaten.datenOrException().id }}
							</svws-ui-badge>
						</h2>
					</template>
					<template v-else-if="state.navigator.activeViewType === ViewType.HINZUFUEGEN">
						<h2 class="svws-headline">Anlegen einer neuen Stundentafel</h2>
					</template>
					<template v-else-if="state.navigator.activeViewType === ViewType.GRUPPENPROZESSE">
						<div class="flex flex-row gap-3">
							<h2 class="svws-headline text-ui-brand">Mehrfachauswahl</h2>
							<svws-ui-button v-if="state.liste.auswahlExists()" size="normal" type="danger" @click="resetSelection">
								Auswahl aufheben
							</svws-ui-button>
						</div>
						<span class="svws-subline">{{ stundentafelnSubline }}</span>
					</template>
				</div>
			</div>
			<div class="svws-ui-header--actions">
				<gruppenprozesse-aktionen v-if="state.navigator.activeViewType === ViewType.GRUPPENPROZESSE" :gruppenprozesse="state.gruppenprozesse" />
			</div>
		</header>
		<svws-ui-tab-bar :tab-manager :focus-switching-enabled :focus-help-visible>
			<router-view v-if="state.navigator.isViewRouted" />
		</svws-ui-tab-bar>
	</template>
	<div v-else class="app--content--placeholder">
		<span class="icon i-ri-archive-line" />
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import type { RouteTabProps } from "~/router/RouteTabNode";
	import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

	defineProps<RouteTabProps>();

	const state = useStundentafelnAuswahlState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const stundentafelnSubline = computed(() => {
		const auswahlStundentafelnList = state.liste.auswahlSorted();
		if (auswahlStundentafelnList.size() > 5) {
			return `${auswahlStundentafelnList.size()} Stundentafeln ausgewählt`;
		}
		return [...auswahlStundentafelnList].map(s => s.bezeichnung).join(', ');
	});

	async function resetSelection() {
		await state.navigator.select(state.idSelected);
	}

</script>
