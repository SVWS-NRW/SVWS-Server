<template>
	<template v-if="(schuelerAuswahlState.stammdaten.hasDaten && (schuelerAuswahlState.navigator.activeViewType === ViewType.DEFAULT)) || (schuelerAuswahlState.navigator.activeViewType !== ViewType.DEFAULT)">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<template v-if="((schuelerAuswahlState.navigator.activeViewType === ViewType.DEFAULT) || (schuelerAuswahlState.navigator.activeViewType === ViewType.NEU))">
					<svws-ui-avatar :src="fotoSrc"
						:alt="fotoSrcAlt"
						@image:base64="foto => schuelerAuswahlState.stammdaten.patch({ foto })"
						:upload="!readonly"
						:capture="!readonly"
						:removable="!readonly" />
					<div v-if="schuelerAuswahlState.stammdaten.hasDaten" class="svws-headline-wrapper">
						<h2 class="svws-headline">
							<span>{{ vorname }} {{ nachname }}</span>
							<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
								ID: {{ schuelerAuswahlState.stammdaten.datenOrException().id }}
							</svws-ui-badge>
						</h2>
						<span v-if="klasse !== null" class="svws-subline">{{ klasse.kuerzel }}&nbsp;
							<svws-ui-badge type="light" title="ID" class="font-mono" size="small">
								<template v-for="l of klasse.klassenLeitungen">
									{{ schuelerAuswahlState.lehrer.get(l)?.kuerzel ?? '—' }}&nbsp;
								</template>
							</svws-ui-badge>
							<svws-ui-badge v-if="epJahre !== null" type="light" title="EP-Jahre" class="font-mono ml-2" size="small">
								{{ epJahre }}
							</svws-ui-badge>
						</span>
					</div>
					<div v-if="schuelerAuswahlState.stammdaten.datenOrException().keineAuskunftAnDritte" class="svws-headline-wrapper">
						<span class="icon-xxl icon-ui-danger i-ri-alert-line" />
						<span class="text-ui-danger content-center"> Keine Auskunft an Dritte </span>
					</div>
				</template>

				<template v-else-if="schuelerAuswahlState.navigator.activeViewType === ViewType.HINZUFUEGEN">
					<div class="svws-headline-wrapper">
						<h2 class="svws-headline">
							<span>Neuen Schüler anlegen...</span>
						</h2>
					</div>
				</template>

				<template v-else-if="schuelerAuswahlState.navigator.activeViewType === ViewType.GRUPPENPROZESSE">
					<div class="svws-headline-wrapper">
						<div class="flex flex-row gap-3">
							<h2 class="svws-headline text-ui-brand">Mehrfachauswahl</h2>
							<svws-ui-button v-if="schuelerAuswahlState.liste.auswahlExists()" size="normal" type="danger" @click="resetSelection">
								Auswahl aufheben
							</svws-ui-button>
						</div>
						<span class="svws-subline">{{ schuelerSubline }}</span>
					</div>
				</template>
			</div>
			<div class="svws-ui-header--actions print:hidden!">
				<gruppenprozesse-aktionen v-if="schuelerAuswahlState.navigator.activeViewType === ViewType.GRUPPENPROZESSE" :gruppenprozesse="schuelerAuswahlState.gruppenprozesse" />
			</div>
		</header>

		<svws-ui-tab-bar :tab-manager="() => tabManager(schuelerAuswahlState.navigator.activeViewType)" :focus-switching-enabled :focus-help-visible>
			<!-- Der Inhalt der bisherigen Route wird beim Wechsel der Ansicht nicht mehr angezeigt, da er ggf. ohne Auswahl nicht aufgebaut werden kann -->
			<router-view v-if="schuelerAuswahlState.navigator.isViewRouted" />
		</svws-ui-tab-bar>
	</template>

	<div v-else class="app--content--placeholder">
		<span class="icon i-ri-group-line" />
	</div>
	<!-- Fragt beim Verlassen nach, wenn in den Gruppenprozessen ausstehende Änderungen vorliegen (siehe GruppenprozessNavigationGuard) -->
	<svws-ui-navigation-guard-modal :query="schuelerAuswahlState.gruppenprozesse.query" />
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
	import { PrimarstufeSchuleingangsphaseBesuchsjahre } from "@core/asd/types/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahre";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import type { TabManager } from "@ui/ui/nav/TabManager";
	import { ViewType } from "@ui/ui/nav/ViewType";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const schuleState = useSchuleState();
	const benutzerState = useBenutzerState();
	const schuelerAuswahlState = useSchuelerAuswahlState();

	const props = defineProps<{
		tabManager: (viewType: ViewType) => TabManager;
		activeViewType: ViewType;
	}>();

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();

	const primarschulformen = new Set(
		[Schulform.FW, Schulform.HI, Schulform.WF, Schulform.G, Schulform.PS, Schulform.S, Schulform.KS, Schulform.V]
	);

	const readonly = computed<boolean>(() => !benutzerState.kompetenzen.has(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN));
	const primarstufe = computed<boolean>(() => primarschulformen.has(schuleState.schulform));
	const epJahre = computed<string | null>(() => {
		if (!primarstufe.value) {
			return null;
		}
		const ep = schuelerAuswahlState.selected.epJahre;
		if (ep === null) {
			return null;
		}
		return PrimarstufeSchuleingangsphaseBesuchsjahre.data().getWertByIDOrNull(ep)?.daten(schuleState.schuljahr)?.kuerzel ?? null;
	});

	const schuelerSubline = computed(() => {
		const auswahlSchuelerList = schuelerAuswahlState.liste.auswahlSorted();
		if (auswahlSchuelerList.isEmpty()) {
			return 'Keine Schüler ausgewählt';
		}
		if (auswahlSchuelerList.size() > 3) {
			return `${auswahlSchuelerList.size()} Schüler ausgewählt`;
		}
		return [...auswahlSchuelerList].map(k => `${k.vorname} ${k.nachname}`).join(', ');
	});

	const fotoSrc = computed<string | undefined>(() => {
		const base64Payload = schuelerAuswahlState.stammdaten.datenOrException().foto;
		if (base64Payload !== null) {
			return `data:image/png;base64, ${base64Payload}`;
		}
		return undefined;
	});
	const fotoSrcAlt = computed<string>(() => (fotoSrc.value !== undefined) ? `Foto von ${vorname.value} ${nachname.value}` : '');
	const nachname = computed<string>(() => schuelerAuswahlState.stammdaten.datenOrException().nachname);
	const vorname = computed<string>(() => schuelerAuswahlState.stammdaten.datenOrException().vorname);

	const klasse = computed<KlassenDaten | null>(() => {
		if (!schuelerAuswahlState.stammdaten.hasDaten) {
			return null;
		}
		return schuelerAuswahlState.klassen.get(schuelerAuswahlState.selected.idKlasse);
	});

	async function resetSelection() {
		await schuelerAuswahlState.navigator.select(schuelerAuswahlState.stammdaten.vorherige?.id);
	}

</script>
