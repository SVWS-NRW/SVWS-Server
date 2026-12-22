<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-button type="secondary" @click="statistikState.reload()" :disabled="statistikState.hasPendingReload">
			<span v-if="!statistikState.hasPendingReload" class="icon i-ri-loop-right-line" />
			<svws-ui-spinner v-else spinning />
			Daten aktualisieren
		</svws-ui-button>
	</Teleport>
	<!-- Hinweis direkt unter der Tabbar, in Höhe und Breite an die Tabbar angeglichen -->
	<Teleport to=".svws-sub-nav-target" defer>
		<div class="-mx-3 h-10 px-2.5 flex items-center rounded-md bg-ui-caution text-ui-oncaution text-sm font-bold">
			Diese Ansicht befindet sich noch in der Entwicklung.
		</div>
	</Teleport>
	<header class="svws-ui-header">
		<div class="svws-ui-header--title">
			<div class="svws-headline-wrapper">
				<h2 class="svws-headline">
					{{ schuleState.stammdaten.bezeichnung1 }}
					<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
						{{ schuleState.stammdaten.schulNr }}
					</svws-ui-badge>
				</h2>
				<span class="svws-subline">
					{{ schuleState.stammdaten.schulform }}
				</span>
			</div>
		</div>
		<div class="svws-ui-header--actions" />
	</header>

	<!-- Während des Aktualisierens werden Reiter und Inhalt ausgegraut und sind nicht bedienbar, da die Auswahl-States neu initialisiert werden -->
	<svws-ui-tab-bar :tab-manager :focus-switching-enabled :focus-help-visible :class="{ 'svws-api--pending': statistikState.hasPendingReload }" :inert="statistikState.hasPendingReload">
		<template #badge="{ tab }">
			<template v-if="tab.name !== 'statistik.uebersicht'">
				<svws-ui-badge size="big" v-if="badges(tab.name) !== 0" class="ml-1" type="error">{{ badges(tab.name) }}</svws-ui-badge>
				<span v-else class="icon icon-ui-success i-ri-check-line" />
			</template>
		</template>
		<router-view />
	</svws-ui-tab-bar>
</template>

<script setup lang="ts">


	import { useSchuleState } from "@ui/states/SchuleState";
	import { useStatistikState } from "@ui/states/statistik/StatistikState";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";

	import type { StatistikAppProps } from "./StatistikAppProps";

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const props = defineProps<StatistikAppProps>();
	const schuleState = useSchuleState();
	const statistikState = useStatistikState();

	function badges(name: string): number {
		switch (name) {
			case 'statistik.lehrer':
				return statistikState.validatorGesamt.getFehlerLehrer().size();
			case 'statistik.schueler':
				return statistikState.validatorGesamt.getFehlerSchueler().size();
			case 'statistik.klassen':
				return statistikState.validatorGesamt.getFehlerKlassen().size();
			case 'statistik.kurse':
				return statistikState.validatorGesamt.getFehlerKurse().size();
			default:
				return 0;
		}
	};

</script>
