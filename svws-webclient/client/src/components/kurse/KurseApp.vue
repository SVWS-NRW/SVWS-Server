<template>
	<template v-if="(kurseAuswahlState.stammdaten.hasDaten && (kurseAuswahlState.navigator.activeViewType === ViewType.DEFAULT)) || (kurseAuswahlState.navigator.activeViewType !== ViewType.DEFAULT)">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<template v-if="kurseAuswahlState.navigator.activeViewType === ViewType.DEFAULT">
					<div class="svws-headline-wrapper">
						<h2 class="svws-headline">
							<span>{{ kurseAuswahlState.stammdaten.datenOrException().kuerzel }}</span>
							<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
								ID: {{ kurseAuswahlState.stammdaten.datenOrException().id }}
							</svws-ui-badge>
						</h2>
						<span class="svws-subline">
							{{ lehrerkuerzel }}
						</span>
					</div>
				</template>
				<template v-else-if="kurseAuswahlState.navigator.activeViewType === ViewType.HINZUFUEGEN">
					<div class="svws-headline-wrapper">
						<h2 class="svws-headline">Anlegen eines neuen Kurses...</h2>
					</div>
				</template>
				<template v-else-if="kurseAuswahlState.navigator.activeViewType === ViewType.GRUPPENPROZESSE">
					<div class="svws-headline-wrapper">
						<div class="flex flex-row gap-3">
							<h2 class="svws-headline text-ui-brand">Mehrfachauswahl</h2>
							<svws-ui-button v-if="kurseAuswahlState.liste.auswahlExists()" size="normal" type="danger" @click="resetSelection">
								Auswahl aufheben
							</svws-ui-button>
						</div>
						<span class="svws-subline">{{ kurseSubline }}</span>
					</div>
				</template>
			</div>
			<div class="svws-ui-header--actions">
				<gruppenprozesse-aktionen v-if="kurseAuswahlState.navigator.activeViewType === ViewType.GRUPPENPROZESSE" :gruppenprozesse="kurseAuswahlState.gruppenprozesse" />
			</div>
		</header>
		<svws-ui-tab-bar :tab-manager="() => tabManager(kurseAuswahlState.navigator.activeViewType)" :focus-switching-enabled :focus-help-visible>
			<!-- Der Inhalt der bisherigen Route wird beim Wechsel der Ansicht nicht mehr angezeigt, da er ggf. ohne Auswahl nicht aufgebaut werden kann -->
			<router-view v-if="kurseAuswahlState.navigator.isViewRouted" />
		</svws-ui-tab-bar>
	</template>
	<div v-else class="app--content--placeholder">
		<span class="icon i-ri-presentation-line" />
	</div>
	<!-- Fragt beim Verlassen nach, wenn in den Gruppenprozessen ausstehende Änderungen vorliegen (siehe GruppenprozessNavigationGuard) -->
	<svws-ui-navigation-guard-modal :query="kurseAuswahlState.gruppenprozesse.query" />
	<!-- Fragt vor dem Speichern in den Gruppenprozessen nach, wenn auch Leistungsdaten geändert werden, ggf. auch beim Verlassen -->
	<kurs-folgeaenderungen-modal v-if="kurseAuswahlState.navigator.activeViewType === ViewType.GRUPPENPROZESSE" />
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import type { TabManager } from "@ui/ui/nav/TabManager";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	const props = defineProps<{
		tabManager: (viewType: ViewType) => TabManager;
		activeViewType: ViewType;
	}>();

	const kurseAuswahlState = useKurseAuswahlState();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	// Kürzel der Lehrkraft des Kurses, gefolgt von den Kürzeln der Zusatzkräfte, jeweils kommasepariert. Ohne Lehrkräfte bleibt ein Leerzeichen, damit die Subline ihre Höhe behält.
	const lehrerkuerzel = computed<string>(() => {
		if (!kurseAuswahlState.stammdaten.hasDaten) {
			return '';
		}
		const daten = kurseAuswahlState.stammdaten.datenOrException();
		const idsLehrer = [daten.idLehrer, ...[...daten.weitereLehrer].map(kl => kl.idLehrer)];
		const kuerzel = idsLehrer
			.filter(id => id !== null)
			.map(id => kurseAuswahlState.lehrer.get(id)?.kuerzel ?? null)
			.filter(k => k !== null)
			.join(', ');
		return (kuerzel.length > 0) ? kuerzel : ' ';
	});

	const kurseSubline = computed(() => {
		const auswahlKurseList = kurseAuswahlState.liste.auswahlSorted();
		if (auswahlKurseList.size() > 5) {
			return `${auswahlKurseList.size()} Kurse ausgewählt`;
		}
		return [...auswahlKurseList].map(k => k.kuerzel).join(', ');
	});

	async function resetSelection() {
		await kurseAuswahlState.navigator.select(kurseAuswahlState.stammdaten.vorherige?.id);
	}

</script>
