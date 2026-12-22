<template>
	<template v-if="(klassenState.stammdaten.hasDaten && (klassenState.navigator.activeViewType === ViewType.DEFAULT)) || (klassenState.navigator.activeViewType !== ViewType.DEFAULT)">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<div class="svws-headline-wrapper">
					<template v-if="klassenState.navigator.activeViewType === ViewType.DEFAULT">
						<h2 class="svws-headline">
							{{ klassenState.stammdaten.datenOrException().kuerzel ? 'Klasse ' + klassenState.stammdaten.datenOrException().kuerzel : '—' }}
							<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
								ID: {{ klassenState.stammdaten.datenOrException().id }}
							</svws-ui-badge>
						</h2>
						<span class="svws-subline">
							{{ lehrerkuerzel }}
						</span>
					</template>
					<template v-else-if="klassenState.navigator.activeViewType === ViewType.HINZUFUEGEN">
						<h2 class="svws-headline">Anlegen einer neuen Klasse...</h2>
					</template>
					<template v-else-if="klassenState.navigator.activeViewType === ViewType.GRUPPENPROZESSE">
						<div class="flex flex-row gap-3">
							<h2 class="svws-headline text-ui-brand">Mehrfachauswahl</h2>
							<svws-ui-button v-if="klassenState.liste.auswahlExists()" size="normal" type="danger" @click="resetSelection">
								Auswahl aufheben
							</svws-ui-button>
						</div>
						<span class="svws-subline">{{ klassenSubline }}</span>
					</template>
				</div>
			</div>
			<div class="svws-ui-header--actions">
				<gruppenprozesse-aktionen v-if="klassenState.navigator.activeViewType === ViewType.GRUPPENPROZESSE" :gruppenprozesse="klassenState.gruppenprozesse" />
			</div>
		</header>

		<svws-ui-tab-bar :tab-manager="() => tabManager(klassenState.navigator.activeViewType)" :focus-switching-enabled :focus-help-visible>
			<!-- Der Inhalt der bisherigen Route wird beim Wechsel der Ansicht nicht mehr angezeigt, da er ggf. ohne Auswahl nicht aufgebaut werden kann -->
			<router-view v-if="klassenState.navigator.isViewRouted" />
		</svws-ui-tab-bar>
	</template>
	<div v-else class="app--content--placeholder">
		<span class="icon i-ri-team-line" />
	</div>
	<!-- Fragt beim Verlassen nach, wenn in den Gruppenprozessen ausstehende Änderungen vorliegen (siehe GruppenprozessNavigationGuard) -->
	<svws-ui-navigation-guard-modal :query="klassenState.gruppenprozesse.query" />
	<!-- Fragt vor dem Speichern in den Gruppenprozessen nach, wenn auch Lernabschnitte geändert werden, ggf. auch beim Verlassen -->
	<klassen-folgeaenderungen-modal v-if="klassenState.navigator.activeViewType === ViewType.GRUPPENPROZESSE" />
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import type { TabManager } from "@ui/ui/nav/TabManager";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const props = defineProps<{
		tabManager: (viewType: ViewType) => TabManager;
		activeViewType: ViewType;
	}>();

	const klassenState = useKlassenAuswahlState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const klassenSubline = computed(() => {
		const auswahlKlassenList = klassenState.liste.auswahlSorted();
		if (auswahlKlassenList.size() > 5) {
			return `${auswahlKlassenList.size()} Klassen ausgewählt`;
		}
		return [...auswahlKlassenList].map(k => k.kuerzel).join(', ');
	});

	const lehrerkuerzel = computed<string>(() => {
		if (!klassenState.stammdaten.hasDaten) {
			return '';
		}
		let lehrerkuerzelStr = '';
		for (const lehrerId of klassenState.stammdaten.datenOrException().klassenLeitungen) {
			const lehrer = klassenState.lehrer.get(lehrerId);
			if (lehrer === null) {
				continue;
			}
			lehrerkuerzelStr += (lehrerkuerzelStr.length > 0) ? `, ${lehrer.kuerzel}` : lehrer.kuerzel;
		}
		return lehrerkuerzelStr;
	});

	async function resetSelection() {
		await klassenState.navigator.select(klassenState.stammdaten.vorherige?.id);
	}

</script>
