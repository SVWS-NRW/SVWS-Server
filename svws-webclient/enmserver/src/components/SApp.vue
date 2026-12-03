<template>
	<svws-ui-app-layout no-secondary-menu :tertiary-menu="showAuswahlliste()" secondary-menu-small tertiary-menu-small>
		<template #sidebar>
			<svws-ui-menu :focus-switching-enabled :focus-help-visible>
				<template #header>
					<svws-ui-menu-header :user="auth.username" class="cursor-pointer" />
					<div class="w-full text-center mt-4">
						<svws-ui-tooltip position="right">
							<div class="w-full flex items-center justify-center">
								<span class="icon-xl" :class="{
									'i-ri-checkbox-blank-circle-line icon-ui-success': activityState.remainingSeconds > 60,
									'i-ri-progress-1-line icon-ui-success-hover': activityState.remainingSeconds <= 60 && activityState.remainingSeconds > 53,
									'i-ri-progress-2-line icon-ui-warning': activityState.remainingSeconds <= 53 && activityState.remainingSeconds > 46,
									'i-ri-progress-3-line icon-ui-warning-hover': activityState.remainingSeconds <= 46 && activityState.remainingSeconds > 39,
									'i-ri-progress-4-line icon-ui-caution': activityState.remainingSeconds <= 39 && activityState.remainingSeconds > 32,
									'i-ri-progress-5-line icon-ui-caution-hover': activityState.remainingSeconds <= 32 && activityState.remainingSeconds > 25,
									'i-ri-progress-6-line icon-ui-danger': activityState.remainingSeconds <= 25 && activityState.remainingSeconds > 18,
									'i-ri-progress-7-line icon-ui-danger-hover': activityState.remainingSeconds <= 18 && activityState.remainingSeconds > 11,
									'i-ri-progress-8-line icon-ui-danger-hover': activityState.remainingSeconds <= 11,
								}" />
							</div>
							<template #content>
								<span class="font-mono">
									{{ `${Math.floor(activityState.remainingSeconds / 60)}:${(activityState.remainingSeconds % 60).toString().padStart(2, '0')}` }} bis zum Ende Ihrer Sitzung. <br>Zum Verlängern klicken Sie mit der Maus auf das Fenster.
								</span>
							</template>
						</svws-ui-tooltip>
					</div>
				</template>
				<template #default>
					<template v-for="item in apps" :key="item.name">
						<template v-if="item.name !== 'einstellungen'">
							<svws-ui-menu-item :active="is_active(item)" :disabled="isAppDisabled(item)" @click="startSetApp(item)" @keydown.enter="startSetApp(item)">
								<template #icon>
									<span class="inline-block icon-lg i-ri-book-2-line" v-if="item.name === 'leistungen'" />
									<span class="inline-block icon-lg i-ri-book-2-line" v-if="item.name === 'teilleistungen'" />
									<span class="inline-block icon-lg i-ri-book-2-line" v-if="item.name === 'ankreuzkompetenzen'" />
									<span class="inline-block icon-lg i-ri-book-2-line" v-if="item.name === 'klassenleitung'" />
									<span class="inline-block icon-lg i-ri-book-2-line" v-if="item.name === 'schuelerfaecher'" />
									<span class="inline-block icon-lg i-ri-presentation-line" v-if="item.name === 'konferenzuebersicht'" />
								</template>
								<template #label><span class="text-xs"> {{ item.text }}</span> </template>
							</svws-ui-menu-item>
						</template>
					</template>
				</template>
				<template #footer>
					<template v-for="item in apps" :key="item.name">
						<template v-if="item.name === 'einstellungen'">
							<svws-ui-menu-item :active="is_active(item)" @click="startSetApp(item)" @keydown.enter="startSetApp(item)">
								<template #icon><span class="inline-block icon-lg i-ri-settings-3-line" /></template>
								<template #label><span class="text-xs"> {{ item.text }}</span> </template>
							</svws-ui-menu-item>
						</template>
					</template>
					<div class="enm-display-settings">
						<div class="enm-schriftsteuerung" role="group" aria-labelledby="enm-schriftsteuerung-titel">
							<div id="enm-schriftsteuerung-titel" class="enm-schriftsteuerung-titel">Schriftgröße</div>
							<div class="enm-schriftgroessen">
								<button v-for="groesse in schriftgroessen" :key="groesse" type="button" class="enm-schriftgroesse-button"
									:aria-pressed="enmSchriftgroesse === groesse" :aria-label="`Schriftgröße ${groesse} Prozent`"
									:style="{ fontSize: `${groesse}%` }" @click="enmSchriftgroesse = groesse">
									A
								</button>
							</div>
						</div>
						<div class="enm-punkte-steuerung" role="group" aria-label="Notenanzeige">
							<button type="button" class="enm-punkte-toggle" role="switch" :aria-checked="enmPunkteAnsicht"
								:aria-label="enmPunkteAnsicht ? 'Punkte anzeigen; zu Noten wechseln' : 'Noten anzeigen; zu Punkten wechseln'"
								@click="enmPunkteAnsicht = !enmPunkteAnsicht">
								<span :class="{ 'enm-punkte-toggle-aktiv': !enmPunkteAnsicht }">Noten</span>
								<span class="enm-punkte-toggle-schalter" :class="{ 'enm-punkte-toggle-an': enmPunkteAnsicht }"><span /></span>
								<span :class="{ 'enm-punkte-toggle-aktiv': enmPunkteAnsicht }">Punkte</span>
							</button>
						</div>
					</div>
					<ui-color-mode />
					<svws-ui-menu-item subline="" @click="doLogout">
						<template #label>Abmelden</template>
						<template #icon> <span class="icon-lg i-ri-logout-circle-line" /> </template>
					</svws-ui-menu-item>
				</template>
				<template #version>
					<div class="flex gap-1">
						<div class="mt-1">{{ version }} <a :href="`https://github.com/SVWS-NRW/SVWS-Server/commit/${githash}`" v-if="version.includes('SNAPSHOT')">{{ githash.substring(0, 8) }}</a></div>
						<div type="transparent" class="cursor-pointer icon" @click="copyToClipboard" :class="{
							'i-ri-file-copy-line': copied === null,
							'i-ri-error-warning-fill': copied === false,
							'i-ri-check-line icon-ui-brand': copied === true,
						}" />
					</div>
				</template>
				<template #metaNavigation>
					<impressum-modal v-slot="{ openModal }">
						<svws-ui-button type="transparent" @click="openModal()">
							Impressum
						</svws-ui-button>
					</impressum-modal>
					<datenschutz-modal v-slot="{ openModal }">
						<svws-ui-button type="transparent" @click="openModal()">
							Datenschutz
						</svws-ui-button>
					</datenschutz-modal>
				</template>
			</svws-ui-menu>
		</template>
		<template #tertiaryMenu v-if="app.hide !== true">
			<template v-if="pendingSetApp">
				<div class="h-full flex flex-col">
					<div class="secondary-menu--headline">
						<h1>{{ pendingSetApp }}</h1>
					</div>
					<div class="secondary-menu--header" />
					<div class="secondary-menu--content" />
				</div>
			</template>
			<template v-else>
				<div class="h-full flex flex-col">
					<div class="pt-8 enm-ansicht-auswahl">
						<div v-if="optionsAuswahlAnsicht().size > 1" class="relative">
							<label for="enm-ansicht" class="absolute -top-2 left-2 rounded-sm bg-ui px-1 text-sm">Ansicht</label>
							<select id="enm-ansicht" class="w-full rounded-md border border-ui bg-ui px-3 font-medium text-ui"
								:value="laufendeAnsicht?.id ?? auswahlAnsicht().id" :disabled="laufendeAnsicht !== null" @change="wechsleAnsicht">
								<option v-for="funktion in optionsAuswahlAnsicht()" :key="funktion.id" :value="funktion.id">{{ funktion.text }}</option>
							</select>
						</div>
						<p v-if="laufendeAnsicht !== null" class="px-2 pt-1 text-sm text-ui-secondary" role="status">Ansicht wird geladen …</p>
						<p v-else-if="ansichtLadefehler" class="px-2 pt-1 text-sm text-ui-danger" role="alert">Die Ansicht konnte nicht geladen werden.</p>
					</div>
					<div class="flex-1 relative min-h-0">
						<router-view :key="app.name" name="liste" />
					</div>
				</div>
			</template>
		</template>
		<template #main>
			<main class="app--page h-full" :class="app.name" role="main">
				<div v-show="pendingSetApp" class="flex flex-col w-full h-full grow">
					<svws-ui-header>
						<div class="flex items-center">
							<div class="w-20 mr-6" v-if="(app.name === 'schueler') || (app.name === 'lehrer')">
								<div class="inline-block h-20 rounded-xl animate-pulse w-20 bg-ui-75" />
							</div>
							<div>
								<span class="inline-block h-[1em] rounded-sm animate-pulse w-52 bg-ui-75" />
								<br>
								<span class="inline-block h-[1em] rounded-sm animate-pulse w-20 bg-ui-75" />
							</div>
						</div>
					</svws-ui-header>
				</div>
				<p v-if="focusSwitchingEnabled" v-show="focusHelpVisible" class="region-enumeration">8</p>
				<div v-show="!pendingSetApp" class="flex flex-col w-full h-full grow overflow-hidden" :class="{'focus-region': focusSwitchingEnabled, 'highlighted': focusHelpVisible}">
					<router-view :key="app.name" />
				</div>
			</main>
		</template>
	</svws-ui-app-layout>
</template>

<script setup lang="ts">

	import { useActivityState } from "@wenom/states/ActivityState";
	import { useAuthState } from "@wenom/states/AuthState";
	import { onMounted, onUnmounted, ref, shallowRef, watch } from "vue";

	import { ENMLehrerFunktion } from "@core/core/data/enm/ENMLehrerFunktion";
	import { githash } from "@githash";
	import { enmPunkteAnsicht, enmSchriftgroesse } from '@ui/components/enm/EnmAnsichtseinstellungen';
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import type { TabData } from "@ui/ui/nav/TabManager";
	import { version } from "@version";

	import type { AppProps } from './SAppProps';

	const activityState = useActivityState();
	const auth = useAuthState();

	const props = defineProps<AppProps>();

	const { focusHelpVisible, focusSwitchingEnabled, enable, disable } = useRegionSwitch();

	const pendingSetApp = ref('');
	const laufendeAnsicht = shallowRef<ENMLehrerFunktion | null>(null);
	const ansichtLadefehler = ref(false);
	const copied = ref<boolean | null>(null);
	const schriftgroessen = [100, 115, 125, 140];
	const gespeicherteSchriftgroesse = Number(localStorage.getItem('enmSchriftgroesse') ?? 100);
	enmSchriftgroesse.value = schriftgroessen.reduce((naechste, groesse) =>
		Math.abs(groesse - gespeicherteSchriftgroesse) < Math.abs(naechste - gespeicherteSchriftgroesse) ? groesse : naechste, 100);
	enmPunkteAnsicht.value = localStorage.getItem('enmPunkteAnsicht') === 'true';
	watch(enmSchriftgroesse, groesse => {
		const skala = String(groesse / 100);
		document.documentElement.style.setProperty('--enm-table-scale', skala);
		localStorage.setItem('enmSchriftgroesse', String(groesse));
	}, { immediate: true });
	watch(enmPunkteAnsicht, punkte => localStorage.setItem('enmPunkteAnsicht', String(punkte)), { immediate: true });

	async function wechsleAnsicht(event: Event) {
		const select = event.currentTarget as HTMLSelectElement;
		const funktion = ENMLehrerFunktion.fromID(Number(select.value));
		if (funktion === null || laufendeAnsicht.value !== null || funktion === props.auswahlAnsicht()) {
			return;
		}
		laufendeAnsicht.value = funktion;
		ansichtLadefehler.value = false;
		try {
			await props.setAnsicht(funktion);
		} catch {
			ansichtLadefehler.value = true;
		} finally {
			laufendeAnsicht.value = null;
		}
	}

	async function copyToClipboard() {
		try {
			await navigator.clipboard.writeText(`${version} ${githash}`);
		} catch {
			copied.value = false;
		}
		copied.value = true;
	}

	function is_active(current: TabData): boolean {
		const routename = props.app.name.split('.')[0];
		const title = current.text;
		if (routename !== current.name) {
			return false;
		}
		if (document.title !== title) {
			document.title = title;
			document.querySelector("link[rel~='icon']")?.setAttribute('href', 'assets/favicon.svg');
		}
		return true;
	}

	function isAppDisabled(item: TabData): boolean {
		const funktion = props.enmManager().lehrerFunktion;
		if ((item.name === 'schuelerfaecher') || (item.name === 'konferenzuebersicht')) {
			return (funktion !== ENMLehrerFunktion.KLASSENLEITUNG) && (funktion !== ENMLehrerFunktion.ABTEILUNGSLEITUNG);
		}
		if (item.name === 'klassenleitung') {
			const manager = props.enmManager();
			for (const klasse of manager.listKlassenKlassenlehrer) {
				if (manager.klasseIstKlassenleitung(klasse.id)) {
					return false;
				}
			}
			return true;
		}
		return false;
	}

	const hideAuswahlliste = new Set<string>(["statistik"]);

	function showAuswahlliste(): boolean {
		return !hideAuswahlliste.has(props.selectedChild.name);
	}

	async function startSetApp(app: TabData) {
		if (laufendeAnsicht.value !== null || pendingSetApp.value !== '' || isAppDisabled(app)) {
			return;
		}
		pendingSetApp.value = app.text;
		try {
			await props.setApp(app);
		} finally {
			pendingSetApp.value = '';
		}
	}

	async function doLogout() {
		await auth.logout(true);
		document.title = "WeNoM";
	}

	onMounted(() => {
		enable();
	});

	onUnmounted(() => {
		disable();
		document.documentElement.style.removeProperty('--enm-table-scale');
	});


</script>
