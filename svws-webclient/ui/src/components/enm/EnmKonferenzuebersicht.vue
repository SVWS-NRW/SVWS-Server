<template>
	<div v-if="ladeFehler" class="page p-4">
		<p>Die Leitungsdaten konnten für die Konferenzübersicht nicht geladen werden.</p>
	</div>
	<div v-else-if="manager === null" class="page p-4">
		<p>Die Konferenzübersicht wird geladen …</p>
	</div>
	<div v-else-if="berechtigt" class="page page-flex-col gap-3 p-3 konferenz-druck-seite enm-uebersicht enm-konferenzuebersicht">
		<div v-if="mahnungsToggleSichtbar" class="flex items-center justify-end gap-2 text-ui-100 print:!hidden">
			<svws-ui-checkbox v-model="mahnungsAnsicht" type="toggle">Mahnungsübersicht</svws-ui-checkbox>
		</div>
		<div class="flex justify-end print:!hidden">
			<svws-ui-button @click="druckeKonferenzuebersicht">
				<span class="icon i-ri-printer-line" />
				Drucken
			</svws-ui-button>
		</div>
		<div class="flex flex-col items-start gap-3 print:!hidden">
			<header>
				<h1 class="text-headline-lg konferenz-titel enm-uebersicht-titel">
					<span class="konferenz-titel-bildschirm">Konferenzübersicht</span>
					<span class="konferenz-titel-druck">Konferenzübersicht {{ klassenLabelDruck }} - {{ druckdatum }}</span>
				</h1>
			</header>
			<div class="w-full max-w-lg enm-schuelersuche">
				<svws-ui-select title="Nach Vor- oder Nachname suchen" :model-value="auswahlSchueler" :items="schuelerListe"
					:item-text="schuelerAnzeige" :item-filter="filterSchueler" autocomplete removable
					@update:model-value="value => auswahlSchueler = value ?? null" />
			</div>
		</div>
		<div v-if="schuelerZeilenAngezeigt.length === 0" class="rounded-lg bg-ui-75 p-4 text-ui-100">
			{{ mahnungsAnsicht ? 'Keine gefährdeten Schüler in der ausgewählten Klasse.' : 'Keine Schüler in der ausgewählten Klasse.' }}
		</div>
		<div v-else class="min-h-0 min-w-0 flex-1 overflow-x-hidden overflow-y-auto konferenz-druck-liste">
			<div class="flex min-w-0 flex-col gap-8 konferenz-druck-karten">
				<article v-for="zeile in schuelerZeilenAngezeigt" :key="`${zeile.klasse.id}-${zeile.schueler.id}`"
					class="min-w-0 overflow-hidden rounded-lg border border-ui-50 konferenz-schueler-tabelle" :style="rasterStyle(zeile)">
					<header class="flex items-baseline gap-2 border-b border-ui-50 bg-ui px-3 py-1.5 konferenz-schueler-kopf">
						<h2 class="text-[1.3125rem] font-semibold konferenz-schueler-name">{{ zeile.schueler.nachname }}, {{ zeile.schueler.vorname }}</h2>
						<span class="text-xs text-ui-100 konferenz-klassenkuerzel">{{ zeile.klasse.kuerzelAnzeige ?? zeile.klasse.kuerzel }}</span>
					</header>
					<div class="min-w-0">
						<div class="konferenz-tabelleninhalt">
							<div class="grid konferenz-raster border-b border-ui-50 bg-ui-75">
								<div class="border-r border-ui-50 px-1 py-1 text-center text-xs font-semibold uppercase">Fach</div>
								<div v-for="fach in zeile.faecher" :key="fach.fachID" class="border-r border-ui-50 px-1 py-1 text-center last:border-r-0" :class="fach.lerngruppe.toLocaleUpperCase().includes('LK') ? 'bg-ui-selected text-ui-onselected' : ''">
									<div class="konferenz-kopftext text-sm font-bold" :title="fach.lerngruppe">{{ fach.lerngruppe || fach.kuerzel }}</div>
									<div class="konferenz-kopftext text-xs" :title="fach.lehrkraefte">{{ fach.lehrkraefte }}</div>
								</div>
							</div>
							<div class="grid konferenz-raster border-ui-50 bg-ui-75" :class="hatQuartalsnoten(zeile) ? 'border-b' : 'border-b-2'">
								<div class="grid place-items-center border-r border-ui-50 px-2 py-1 text-center text-xs font-semibold">Note</div>
								<div v-for="fach in zeile.faecher" :key="`note-${fach.fachID}`" class="grid min-h-8 place-items-center border-r border-ui-50 px-1 py-1 text-center last:border-r-0">
									<div class="flex h-full w-full items-center justify-center text-center">
										<svws-ui-badge v-if="istNoteneintragVorhanden(fach.leistung.note) && (getNotenBadge(zeile.klasse, fach.leistung.note) !== null)" type="light" class="!mx-auto !px-1.5 !py-0 text-base !font-semibold" :style="badgeStyle(zeile.klasse, fach.leistung.note)">{{ getAnzeigewert(zeile.klasse, fach.leistung.note) }}</svws-ui-badge>
										<span v-else-if="istNoteneintragVorhanden(fach.leistung.note)" class="text-base font-semibold text-ui-100">{{ getAnzeigewert(zeile.klasse, fach.leistung.note) }}</span>
									</div>
								</div>
							</div>
							<div v-if="hatQuartalsnoten(zeile)" class="grid konferenz-raster border-b-2 border-ui-50 bg-ui-75">
								<div class="grid place-items-center border-r border-ui-50 px-2 py-1 text-center text-xs font-semibold">Quartal</div>
								<div v-for="fach in zeile.faecher" :key="`quartal-${fach.fachID}`" class="grid min-h-8 place-items-center border-r border-ui-50 px-1 py-1 text-center last:border-r-0">
									<div class="flex h-full w-full items-center justify-center text-center">
										<svws-ui-badge v-if="istNoteneintragVorhanden(fach.leistung.noteQuartal) && (getNotenBadge(zeile.klasse, fach.leistung.noteQuartal) !== null)" type="light" class="!mx-auto !px-1.5 !py-0 text-base !font-semibold" :style="badgeStyle(zeile.klasse, fach.leistung.noteQuartal)">{{ getAnzeigewert(zeile.klasse, fach.leistung.noteQuartal) }}</svws-ui-badge>
										<span v-else-if="istNoteneintragVorhanden(fach.leistung.noteQuartal)" class="text-base font-semibold text-ui-100">{{ getAnzeigewert(zeile.klasse, fach.leistung.noteQuartal) }}</span>
									</div>
								</div>
							</div>
							<template v-if="istMittelstufe(zeile.klasse)">
								<div v-for="art in zeile.teilleistungsarten" :key="art.id" class="grid konferenz-raster border-b border-ui-50 last:border-b-0">
									<div class="grid place-items-center border-r border-ui-50 px-2 py-1 text-center text-sm">{{ art.bezeichnung ?? `Teilleistung ${art.id}` }}</div>
									<div v-for="fach in zeile.faecher" :key="`${art.id}-${fach.fachID}`" class="grid min-h-7 place-items-center gap-0.5 border-r border-ui-50 px-1 py-0.5 text-center last:border-r-0">
										<template v-for="(note, index) in fach.teilleistungen.get(art.id)" :key="index">
											<div class="flex w-full items-center justify-center text-center">
												<svws-ui-badge v-if="(note !== null) && (getNotenBadge(zeile.klasse, note) !== null)" type="light" class="!mx-auto !px-1.5 !py-0 text-base !font-semibold" :style="badgeStyle(zeile.klasse, note)">{{ getAnzeigewert(zeile.klasse, note) }}</svws-ui-badge>
												<span v-else class="text-base font-semibold text-ui-100">{{ getAnzeigewert(zeile.klasse, note) ?? '–' }}</span>
											</div>
										</template>
									</div>
								</div>
							</template>
							<template v-else>
								<div v-for="gruppe in oberstufenTeilleistungsgruppen" :key="gruppe.bezeichnung" class="grid konferenz-raster border-b border-ui-50 last:border-b-0">
									<div class="grid place-items-center border-r border-ui-50 px-2 py-1 text-center text-sm font-medium">{{ gruppe.bezeichnung }}</div>
									<div v-for="fach in zeile.faecher" :key="fach.fachID" class="grid min-h-7 grid-cols-2 items-center justify-items-center gap-1 border-r border-ui-50 px-1 py-0.5 text-center last:border-r-0">
										<div v-for="art in gruppe.arten" :key="art" class="flex flex-col items-center gap-0.5" :title="art">
											<template v-for="(note, indexNote) in fach.teilleistungen.get(art)" :key="indexNote">
												<div class="flex w-full items-center justify-center text-center">
													<svws-ui-badge v-if="(note !== null) && (getNotenBadge(zeile.klasse, note) !== null)" type="light" class="!mx-auto !px-1.5 !py-0 text-base !font-semibold" :style="badgeStyle(zeile.klasse, note)">{{ getAnzeigewert(zeile.klasse, note) }}</svws-ui-badge>
													<span v-else class="text-base font-semibold text-ui-100">{{ getAnzeigewert(zeile.klasse, note) ?? '–' }}</span>
												</div>
											</template>
										</div>
									</div>
								</div>
							</template>
						</div>
					</div>
				</article>
			</div>
		</div>
	</div>
	<div v-else class="page p-4">
		<p>Für diese Übersicht ist eine Klassen- oder Abteilungsleitungsberechtigung erforderlich.</p>
	</div>
</template>

<script setup lang="ts">
	import { computed, ref, shallowRef, watch } from 'vue';

	import { ENMLehrerFunktion } from '@core/core/data/enm/ENMLehrerFunktion';
	import type { ENMv2Klasse } from '@core/core/data/enm/v2/ENMv2Klasse';
	import type { ENMv2Leistung } from '@core/core/data/enm/v2/ENMv2Leistung';
	import type { ENMv2Schueler } from '@core/core/data/enm/v2/ENMv2Schueler';
	import type { ENMv2Teilleistungsart } from '@core/core/data/enm/v2/ENMv2Teilleistungsart';

	import { enmPunkteAnsicht as punkteAnsicht } from './EnmAnsichtseinstellungen';
	import type { EnmManager } from './EnmManager';
	import { ermittleNotenWarnstufe } from './EnmNotenWarnstufe';

	const oberstufenTeilleistungsgruppen = [
		{ bezeichnung: 'SoMi', arten: ['SoMi1', 'SoMi2'] },
		{ bezeichnung: 'Klausuren', arten: ['Kl1', 'Kl2'] },
	] as const;
	type OberstufenTeilleistungsart = typeof oberstufenTeilleistungsgruppen[number]['arten'][number];

	const oberstufenArtNachBezeichnung = new Map<string, OberstufenTeilleistungsart>([
		['somi1', 'SoMi1'], ['so1', 'SoMi1'], ['sonstigemitarbeit1', 'SoMi1'],
		['somi2', 'SoMi2'], ['so2', 'SoMi2'], ['sonstigemitarbeit2', 'SoMi2'],
		['kl1', 'Kl1'], ['klausur1', 'Kl1'],
		['kl2', 'Kl2'], ['klausur2', 'Kl2'],
	]);
	const ignorierteTeilleistungsarten = new Set(['schriftlgesamt', 'semesterhälftezwischennote', 'somigesamt']);

	interface SchuelerEintrag {
		schueler: ENMv2Schueler;
		klasse: ENMv2Klasse;
	}

	interface SchuelerZeile extends SchuelerEintrag {
		faecher: FachMitLeistung[];
		teilleistungsarten: ENMv2Teilleistungsart[];
	}

	interface FachEintrag {
		fachID: number;
		fachSortierung: number;
		kuerzel: string;
		lerngruppe: string;
		lehrkraefte: string;
	}

	interface FachMitLeistung extends FachEintrag {
		leistung: ENMv2Leistung;
		teilleistungen: Map<number | OberstufenTeilleistungsart, (string | null)[]>;
	}

	const props = defineProps<{
		ladeManagerNotenuebersicht: () => Promise<EnmManager>;
		auswahlAnsicht: () => ENMLehrerFunktion;
		auswahlEinzel: () => ENMv2Klasse | null;
		auswahlMehrfach: () => ENMv2Klasse[];
	}>();
	const manager = shallowRef<EnmManager | null>(null);
	const auswahlSchueler = ref<SchuelerEintrag | null>(null);
	const ladeFehler = ref(false);
	const mahnungsAnsicht = ref(false);
	const druckdatum = new Intl.DateTimeFormat('de-DE').format(new Date());
	const klassenLabelDruck = computed(() => {
		const kuerzel = new Set(schuelerListe.value.map(eintrag => eintrag.klasse.kuerzelAnzeige ?? eintrag.klasse.kuerzel ?? ''));
		const klassen = [...kuerzel].filter(value => value.length > 0);
		return klassen.length === 0 ? 'Klasse' : klassen.join(', ');
	});
	const mahnungsToggleSichtbar = computed(() => {
		const enmManager = manager.value;
		if ((enmManager === null) || (enmManager.lehrerFunktion !== ENMLehrerFunktion.ABTEILUNGSLEITUNG)) {
			return false;
		}
		for (const klasse of enmManager.listKlassenKlassenlehrer) {
			if (istKlasseZugaenglich(klasse, enmManager) && (klassenAuswahl.value === null || klassenAuswahl.value.has(klasse.id)) && istMahnungsJahrgang(klasse)) {
				return true;
			}
		}
		return false;
	});
	let ladeVersion = 0;

	watch(() => props.auswahlAnsicht(), async () => {
		const version = ++ladeVersion;
		manager.value = null;
		ladeFehler.value = false;
		try {
			const result = await props.ladeManagerNotenuebersicht();
			if (version === ladeVersion) {
				manager.value = result;
			}
		} catch {
			if (version === ladeVersion) {
				ladeFehler.value = true;
			}
		}
	}, { immediate: true });

	const berechtigt = computed(() => {
		if (manager.value === null) {
			return false;
		}
		for (const klasse of manager.value.listKlassenKlassenlehrer) {
			if (istKlasseZugaenglich(klasse, manager.value)) {
				return true;
			}
		}
		return false;
	});

	const klassenAuswahl = computed(() => {
		const mehrfach = props.auswahlMehrfach();
		if (mehrfach.length > 0) {
			return new Set(mehrfach.map(klasse => klasse.id));
		}
		const einzel = props.auswahlEinzel();
		return einzel === null ? null : new Set([einzel.id]);
	});

	const schuelerListe = computed((): SchuelerEintrag[] => {
		if ((berechtigt.value === false) || (manager.value === null)) {
			return [];
		}
		const result: SchuelerEintrag[] = [];
		for (const klasse of manager.value.listKlassenKlassenlehrer) {
			if (!istKlasseZugaenglich(klasse, manager.value) || (klassenAuswahl.value !== null && !klassenAuswahl.value.has(klasse.id))) {
				continue;
			}
			for (const schueler of manager.value.mapKlassenSchueler.get(klasse.id) ?? []) {
				result.push({ schueler, klasse });
			}
		}
		return result.sort((a, b) => {
			const klasseSortierung = (a.klasse.kuerzel ?? '').localeCompare(b.klasse.kuerzel ?? '', 'de');
			if (klasseSortierung !== 0) {
				return klasseSortierung;
			}
			const nachnameSortierung = (a.schueler.nachname ?? '').localeCompare(b.schueler.nachname ?? '', 'de');
			return nachnameSortierung !== 0 ? nachnameSortierung : (a.schueler.vorname ?? '').localeCompare(b.schueler.vorname ?? '', 'de');
		});
	});

	const schuelerZeilen = computed((): SchuelerZeile[] => {
		const enmManager = manager.value;
		if (enmManager === null) {
			return [];
		}
		const artenNachId = new Map<number, { art: ENMv2Teilleistungsart; oberstufenArt: OberstufenTeilleistungsart | undefined }>();
		for (const art of enmManager.mapTeilleistungsarten.values()) {
			const bezeichnung = (art.bezeichnung ?? '').normalize().toLowerCase().replace(/[^\p{L}\d]/gu, '');
			if (!ignorierteTeilleistungsarten.has(bezeichnung)) {
				artenNachId.set(art.id, { art, oberstufenArt: oberstufenArtNachBezeichnung.get(bezeichnung) });
			}
		}
		return schuelerListe.value.map(eintrag => {
			const mittelstufe = istMittelstufe(eintrag.klasse);
			const fachMap = new Map<number, FachMitLeistung>();
			const artenDerFaecher = new Set<ENMv2Teilleistungsart>();
			for (const leistung of eintrag.schueler.leistungsdaten) {
				const lerngruppe = enmManager.mapLerngruppen.get(leistung.lerngruppenID);
				const fach = lerngruppe === null ? null : enmManager.mapFaecher.get(lerngruppe.fachID);
				if ((lerngruppe === null) || (fach === null)) {
					continue;
				}
				const lehrkraefte: string[] = [];
				for (const id of lerngruppe.idsLehrer) {
					const kuerzel = enmManager.mapLehrer.get(id)?.kuerzel;
					if ((kuerzel !== null) && (kuerzel !== undefined) && (kuerzel !== '')) {
						lehrkraefte.push(kuerzel);
					}
				}
				const teilleistungen: FachMitLeistung['teilleistungen'] = new Map();
				for (const teilleistung of leistung.teilleistungen) {
					const zuordnung = artenNachId.get(teilleistung.artID);
					if (zuordnung === undefined) {
						continue;
					}
					const platz = mittelstufe ? zuordnung.art.id : zuordnung.oberstufenArt;
					if (platz === undefined) {
						continue;
					}
					if (mittelstufe) {
						artenDerFaecher.add(zuordnung.art);
					}
					const noten = teilleistungen.get(platz);
					if (noten === undefined) {
						teilleistungen.set(platz, [teilleistung.note]);
					} else {
						noten.push(teilleistung.note);
					}
				}
				fachMap.set(fach.id, {
					fachID: fach.id,
					fachSortierung: fach.sortierung,
					kuerzel: fach.kuerzelAnzeige !== '' ? fach.kuerzelAnzeige : fach.kuerzel,
					lerngruppe: lerngruppe.bezeichnung ?? '',
					lehrkraefte: lehrkraefte.join(', '),
					leistung,
					teilleistungen,
				});
			}
			const faecher = [...fachMap.values()].sort((a, b) => {
				const sortierung = a.fachSortierung - b.fachSortierung;
				return sortierung !== 0 ? sortierung : a.kuerzel.localeCompare(b.kuerzel, 'de');
			});
			const teilleistungsarten = [...artenDerFaecher].sort((a, b) => {
				const sortierung = (a.sortierung ?? 0) - (b.sortierung ?? 0);
				return sortierung !== 0 ? sortierung : (a.bezeichnung ?? '').localeCompare(b.bezeichnung ?? '', 'de');
			});
			return { ...eintrag, faecher, teilleistungsarten };
		});
	});
	const schuelerZeilenAngezeigt = computed(() => {
		let result = schuelerZeilen.value;
		if (auswahlSchueler.value !== null) {
			const { id: idSchueler } = auswahlSchueler.value.schueler;
			const { id: idKlasse } = auswahlSchueler.value.klasse;
			result = result.filter(zeile => zeile.schueler.id === idSchueler && zeile.klasse.id === idKlasse);
		}
		if (mahnungsAnsicht.value && mahnungsToggleSichtbar.value) {
			result = result.filter(zeile => istMahnungsJahrgang(zeile.klasse) && hatMahnungsnote(zeile));
		}
		return result;
	});

	function rasterStyle(zeile: SchuelerZeile) {
		const anzahl = zeile.faecher.length;
		const fachBreiteMm = Math.min(16, 162 / Math.max(anzahl, 1));
		return {
			'--konferenz-spalten': anzahl === 0 ? 'max-content' : `max-content repeat(${anzahl}, minmax(0, 1fr))`,
			'--druck-spalten': anzahl === 0 ? '23mm' : `23mm repeat(${anzahl}, ${fachBreiteMm}mm)`,
		};
	}
	const badgeGelbStyle = { backgroundColor: '#FCD34D', borderColor: '#FBBF24', color: '#000000' };
	const badgeRotStyle = { backgroundColor: '#EF4444', borderColor: '#DC2626', color: '#FFFFFF' };

	function istKlasseZugaenglich(klasse: ENMv2Klasse, enmManager: EnmManager): boolean {
		if (enmManager.lehrerFunktion === ENMLehrerFunktion.KLASSENLEITUNG) {
			return enmManager.klasseIstKlassenleitung(klasse.id);
		}
		if (enmManager.lehrerFunktion === ENMLehrerFunktion.ABTEILUNGSLEITUNG) {
			return enmManager.klasseIstAbteilungsleitung(klasse.id);
		}
		return false;
	}

	function schuelerAnzeige(eintrag: SchuelerEintrag): string {
		return `${eintrag.schueler.nachname ?? ''}, ${eintrag.schueler.vorname ?? ''} (${eintrag.klasse.kuerzelAnzeige ?? eintrag.klasse.kuerzel ?? ''})`;
	}

	const schuelerSuchtexte = new WeakMap<SchuelerEintrag, string>();

	function filterSchueler(eintraege: SchuelerEintrag[], suche: string): SchuelerEintrag[] {
		const begriff = suche.toLowerCase();
		return eintraege.filter(eintrag => {
			let suchtext = schuelerSuchtexte.get(eintrag);
			if (suchtext === undefined) {
				suchtext = `${eintrag.schueler.nachname ?? ''} ${eintrag.schueler.vorname ?? ''}`.toLowerCase();
				schuelerSuchtexte.set(eintrag, suchtext);
			}
			return suchtext.includes(begriff);
		});
	}

	function badgeStyle(klasse: ENMv2Klasse, wert: string | null): Record<string, string> | undefined {
		const art = getNotenBadge(klasse, wert);
		return art === 'gelb' ? badgeGelbStyle : art === 'rot' ? badgeRotStyle : undefined;
	}

	function getAnzeigewert(klasse: ENMv2Klasse, wert: string | null): string | null {
		if ((wert === null) || (punkteAnsicht.value === false) || istMittelstufe(klasse) || (manager.value === null)) {
			return wert;
		}
		const kuerzel = wert.trim().replace(/[−–]/g, '-').toLocaleLowerCase();
		for (const note of manager.value.daten.noten) {
			if ((note.kuerzel ?? '').trim().replace(/[−–]/g, '-').toLocaleLowerCase() === kuerzel) {
				return note.notenpunkte === null ? wert : String(note.notenpunkte);
			}
		}
		return wert;
	}

	function istNoteneintragVorhanden(note: string | null): boolean {
		return (note !== null) && (note.trim().length > 0);
	}

	function hatQuartalsnoten(zeile: SchuelerZeile): boolean {
		return zeile.faecher.some(fach => istNoteneintragVorhanden(fach.leistung.noteQuartal));
	}

	function istMittelstufe(klasse: ENMv2Klasse): boolean {
		return /^(05|06|07|08|09|10)/.test(klasse.kuerzel ?? klasse.kuerzelAnzeige ?? '');
	}

	function getJahrgangKuerzel(klasse: ENMv2Klasse): string {
		const jahrgang = (klasse.idJahrgang === null) ? null : manager.value?.mapJahrgaenge.get(klasse.idJahrgang);
		return (jahrgang?.kuerzel ?? jahrgang?.kuerzelAnzeige ?? klasse.kuerzel ?? klasse.kuerzelAnzeige ?? '').toUpperCase();
	}

	function istMahnungsJahrgang(klasse: ENMv2Klasse): boolean {
		return istMittelstufe(klasse) || getJahrgangKuerzel(klasse) === 'EF';
	}

	function hatMahnungsnote(zeile: SchuelerZeile): boolean {
		const jahrgang = getJahrgangKuerzel(zeile.klasse);
		for (const fach of zeile.faecher) {
			const wert = fach.leistung.note;
			if (wert === null) {
				continue;
			}
			const note = wert.trim().replace(/[−–]/g, '-').toUpperCase();
			if (['4+', '4', '4-', '5+', '5', '5-', '6'].includes(note)) {
				return true;
			}
			if (jahrgang === 'EF' && /^\d+$/.test(note) && Number(note) <= 6) {
				return true;
			}
		}
		return false;
	}

	function druckeKonferenzuebersicht(): void {
		const titel = `Konferenzübersicht ${klassenLabelDruck.value} - ${druckdatum}`;
		const druckStil = document.createElement('style');
		druckStil.id = 'enm-konferenz-druckseiten';
		druckStil.media = 'print';
		druckStil.textContent = `
			@page {
				size: A4 portrait;
				margin: 18mm 8mm 14mm;
				@top-center {
					content: ${JSON.stringify(titel)};
					font-family: Arial, Helvetica, sans-serif;
					font-size: 11pt;
					font-weight: 600;
					text-align: center;
					vertical-align: top;
					padding-top: 5mm;
					padding-bottom: 0;
				}
				@bottom-center {
					content: "Seite " counter(page) " von " counter(pages);
					font-family: Arial, Helvetica, sans-serif;
					font-size: 9pt;
					text-align: center;
				}
			}`;
		document.getElementById(druckStil.id)?.remove();
		document.head.append(druckStil);
		window.addEventListener('afterprint', () => druckStil.remove(), { once: true });
		window.print();
	}

	function getNotenBadge(klasse: ENMv2Klasse, wert: string | null): 'gelb' | 'rot' | null {
		const jahrgang = klasse.idJahrgang === null ? '' : manager.value?.mapJahrgaenge.get(klasse.idJahrgang)?.kuerzel
			?? manager.value?.mapJahrgaenge.get(klasse.idJahrgang)?.kuerzelAnzeige ?? klasse.kuerzel ?? klasse.kuerzelAnzeige ?? '';
		return ermittleNotenWarnstufe(jahrgang, klasse.kuerzel ?? '', wert);
	}
</script>

<style scoped>
	.konferenz-titel-druck {
		display: none;
	}

	.konferenz-druck-liste {
		padding-inline-end: 0.5rem;
	}

	.konferenz-schueler-tabelle {
		inline-size: 100%;
		max-inline-size: 100%;
		font-size: calc(1rem * var(--enm-table-scale, 1));
	}

	.konferenz-schueler-name {
		font-size: 1.3125em;
	}

	.konferenz-schueler-tabelle .text-xs {
		font-size: 0.75em;
	}

	.konferenz-raster .text-sm {
		font-size: 0.833em;
	}

	.konferenz-raster .text-base {
		font-size: 1em;
	}

	.konferenz-tabelleninhalt {
		display: grid;
		grid-template-columns: var(--konferenz-spalten);
	}

	.konferenz-raster {
		grid-column: 1 / -1;
		grid-template-columns: subgrid;
	}

	.konferenz-raster > :first-child {
		white-space: nowrap;
	}

	.konferenz-kopftext {
		overflow-wrap: anywhere;
	}

	@supports not (grid-template-columns: subgrid) {
		.konferenz-raster {
			display: contents;
		}

		.konferenz-raster.bg-ui-75 > :not(.bg-ui-selected) {
			background-color: var(--background-color-ui-75);
		}

		.konferenz-raster.border-b > div {
			border-bottom-width: 1px;
		}

		.konferenz-raster.border-b-2 > div {
			border-bottom-width: 2px;
		}
	}

	@page {
		size: A4 portrait;
		margin: 8mm;
	}

	@media print {
		.konferenz-druck-seite,
		.konferenz-druck-seite * {
			print-color-adjust: exact !important;
			-webkit-print-color-adjust: exact !important;
		}

		:global(body:has(.konferenz-druck-seite)),
		:global(body:has(.konferenz-druck-seite) #app),
		:global(body:has(.konferenz-druck-seite) .svws-ui-tab-content),
		:global(body:has(.konferenz-druck-seite) .svws-ui-page),
		:global(body:has(.konferenz-druck-seite) .app--layout),
		:global(body:has(.konferenz-druck-seite) .app--content),
		:global(body:has(.konferenz-druck-seite) .app--content-container),
		:global(body:has(.konferenz-druck-seite) .app--page),
		:global(body:has(.konferenz-druck-seite) .app--page > div:has(.konferenz-druck-seite)) {
			display: block !important;
			height: auto !important;
			min-height: 0 !important;
			overflow: visible !important;
		}

		.konferenz-titel-bildschirm {
			display: none !important;
		}

		.konferenz-druck-seite > header h1 {
			display: none !important;
		}

		.konferenz-druck-seite > header p {
			display: none !important;
		}

		.konferenz-druck-liste {
			overflow: visible !important;
			height: auto !important;
			min-height: 0 !important;
			flex: none !important;
			padding-inline-end: 0;
		}

		.konferenz-druck-seite {
			display: block !important;
			height: auto !important;
			min-height: 0 !important;
			overflow: visible !important;
		}

		.konferenz-druck-liste > div {
			display: block !important;
			width: fit-content !important;
			height: auto !important;
			min-width: 0 !important;
			overflow: visible !important;
		}

		.konferenz-schueler-tabelle {
			overflow: hidden !important;
			inline-size: max-content;
			max-inline-size: none;
			font-size: 1rem;
			break-inside: avoid-page !important;
			page-break-inside: avoid !important;
			margin-bottom: 2rem;
		}

		.konferenz-schueler-tabelle:last-child {
			margin-bottom: 0;
		}

		.konferenz-tabelleninhalt {
			grid-template-columns: var(--druck-spalten);
		}

		.konferenz-raster > :first-child {
			white-space: normal;
			overflow-wrap: anywhere;
		}
	}
</style>
