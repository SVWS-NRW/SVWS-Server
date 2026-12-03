<template>
	<div v-if="ladeFehler" class="page p-4">
		<p>Die Leitungsdaten konnten für die Notenübersicht nicht geladen werden.</p>
	</div>
	<div v-else-if="managerNotenuebersicht === null" class="page p-4">
		<p>Die Notenübersicht wird geladen …</p>
	</div>
	<div v-else-if="berechtigt" class="page page-flex-col gap-4 overflow-hidden p-4 enm-uebersicht enm-notenuebersicht">
		<div class="flex shrink-0 flex-col items-start gap-3">
			<div class="w-full">
				<h1 class="text-headline-lg enm-uebersicht-titel">Notenübersicht</h1>
				<p class="text-ui-secondary">Fächer und Teilleistungen der Schüler in den Klassen, für die Sie berechtigt sind.</p>
			</div>
			<div class="w-full max-w-lg enm-schuelersuche">
				<svws-ui-select title="Nach Vor- oder Nachname suchen" :model-value="auswahlSchueler" :items="schuelerListe"
					:item-text="schuelerAnzeige" :item-filter="filterSchueler" :max-results="75" autocomplete removable
					@update:model-value="value => auswahlSchueler = value ?? null" />
			</div>
		</div>
		<svws-ui-table class="min-h-0 flex-1 enm-notentabelle" aria-label="Notenübersicht" :items="eintraegeGefiltert" :columns="spalten" unique-key="id"
			:virtual-row-height="zeilenhoehe" :no-data="eintraegeGefiltert.length === 0"
			:no-data-text="!klassenAuswahlAktiv ? 'Bitte wählen Sie links eine Klasse aus.' : 'Für die Auswahl sind keine Teilleistungen vorhanden.'" fit-width scroll>
			<template #cell="{ value, column, rowData }">
				<template v-if="istNotenspalte(column.key)">
					<div class="w-full text-center">
						<svws-ui-badge v-if="value !== '-' && getNotenBadge(column.key, rowData, value) !== null"
							type="light"
							class="!mx-auto"
							:style="getNotenBadge(column.key, rowData, value) === 'gelb' ? badgeGelbStyle : badgeRotStyle">
							{{ value }}
						</svws-ui-badge>
						<template v-else>{{ value }}</template>
					</div>
				</template>
				<span v-else class="enm-notentabelle-wert" :title="value">{{ value }}</span>
			</template>
		</svws-ui-table>
	</div>
	<div v-else class="page p-4">
		<p>Für diese Übersicht ist eine Klassen- oder Abteilungsleitungsberechtigung erforderlich.</p>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef, watch } from 'vue';

	import { ENMLehrerFunktion } from '@core/core/data/enm/ENMLehrerFunktion';
	import type { ENMv2Klasse } from '@core/core/data/enm/v2/ENMv2Klasse';
	import type { ENMv2Schueler } from '@core/core/data/enm/v2/ENMv2Schueler';
	import type { ENMv2Teilleistungsart } from '@core/core/data/enm/v2/ENMv2Teilleistungsart';
	import type { DataTableColumn } from '@ui/types';

	import { enmPunkteAnsicht as punkteAnsicht, enmSchriftgroesse } from './EnmAnsichtseinstellungen';
	import type { EnmManager } from './EnmManager';
	import { ermittleNotenWarnstufe } from './EnmNotenWarnstufe';

	interface SchuelerEintrag {
		schueler: ENMv2Schueler;
		klasse: ENMv2Klasse;
	}

	interface FachEintrag {
		id: number;
		idKlasse: number;
		idSchueler: number;
		fachSortierung: number;
		klasse: string;
		klassenkuerzel: string;
		schueler: string;
		jahrgang: string;
		fach: string;
		lerngruppe: string;
		fachlehrer: string;
		note: string;
		noteOriginal: string;
		[key: string]: string | number;
	}

	type LerngruppenInfo = Pick<FachEintrag, 'fachSortierung' | 'fach' | 'lerngruppe' | 'fachlehrer'>;

	const props = defineProps<{
		ladeManagerNotenuebersicht: () => Promise<EnmManager>;
		auswahlAnsicht: () => ENMLehrerFunktion;
		auswahlEinzel: () => ENMv2Klasse | null;
		auswahlMehrfach: () => ENMv2Klasse[];
	}>();
	const auswahlSchueler = shallowRef<SchuelerEintrag | null>(null);
	const managerNotenuebersicht = shallowRef<EnmManager | null>(null);
	const ladeFehler = ref(false);
	const zeilenhoehe = computed(() => 32 * enmSchriftgroesse.value / 100);
	const sortierungDeutsch = new Intl.Collator('de');
	const badgeGelbStyle = {
		backgroundColor: '#FCD34D',
		borderColor: '#FBBF24',
		color: '#000000',
	};
	const badgeRotStyle = {
		backgroundColor: '#EF4444',
		borderColor: '#DC2626',
		color: '#FFFFFF',
	};

	let ladeVersion = 0;
	watch(() => props.auswahlAnsicht(), async () => {
		const aktuelleLadeVersion = ++ladeVersion;
		auswahlSchueler.value = null;
		managerNotenuebersicht.value = null;
		ladeFehler.value = false;
		try {
			const manager = await props.ladeManagerNotenuebersicht();
			if (aktuelleLadeVersion === ladeVersion) {
				managerNotenuebersicht.value = manager;
			}
		} catch {
			if (aktuelleLadeVersion === ladeVersion) {
				ladeFehler.value = true;
			}
		}
	}, { immediate: true });

	const berechtigt = computed(() => {
		const manager = managerNotenuebersicht.value;
		if (manager === null) {
			return false;
		}
		for (const klasse of manager.listKlassenKlassenlehrer) {
			if (istKlasseZugaenglich(klasse, manager)) {
				return true;
			}
		}
		return false;
	});

	const ausgewählteKlassen = computed(() => {
		const mehrfach = props.auswahlMehrfach();
		if (mehrfach.length > 0) {
			return new Set(mehrfach.map(klasse => klasse.id));
		}
		const einzel = props.auswahlEinzel();
		return (einzel === null) ? null : new Set([einzel.id]);
	});
	const klassenAuswahlAktiv = computed(() => ausgewählteKlassen.value !== null);
	watch(ausgewählteKlassen, klassen => {
		if ((auswahlSchueler.value !== null) && ((klassen === null) || !klassen.has(auswahlSchueler.value.klasse.id))) {
			auswahlSchueler.value = null;
		}
	});
	const schuelerListe = computed((): SchuelerEintrag[] => {
		const manager = managerNotenuebersicht.value;
		const klassen = ausgewählteKlassen.value;
		if (!berechtigt.value || (manager === null) || (klassen === null)) {
			return [];
		}
		const result: SchuelerEintrag[] = [];
		for (const klasse of manager.listKlassenKlassenlehrer) {
			if (!istKlasseZugaenglich(klasse, manager) || !klassen.has(klasse.id)) {
				continue;
			}
			const schueler = manager.mapKlassenSchueler.get(klasse.id);
			if (schueler === null) {
				continue;
			}
			for (const eintrag of schueler) {
				result.push({ schueler: eintrag, klasse });
			}
		}
		return result;
	});

	const teilleistungsarten = computed(() => {
		const manager = managerNotenuebersicht.value;
		if (manager === null) {
			return [];
		}
		const ids = new Set<number>();
		for (const { schueler } of schuelerListe.value) {
			for (const leistung of schueler.leistungsdaten) {
				for (const teilleistung of leistung.teilleistungen) {
					ids.add(teilleistung.artID);
				}
			}
		}
		const result: ENMv2Teilleistungsart[] = [];
		for (const id of ids) {
			const art = manager.mapTeilleistungsarten.get(id);
			if (art !== null) {
				result.push(art);
			}
		}
		return result.sort((a, b) => {
			const sortierung = (a.sortierung ?? 0) - (b.sortierung ?? 0);
			return sortierung !== 0 ? sortierung : sortierungDeutsch.compare(a.bezeichnung ?? '', b.bezeichnung ?? '');
		});
	});

	const spalten = computed(() => {
		const maxNamenslaenge = schuelerListe.value.reduce((max, eintrag) =>
			Math.max(max, `${eintrag.schueler.nachname ?? ''}, ${eintrag.schueler.vorname ?? ''}`.length), 'Schüler'.length);
		const namensAnteil = Math.min(18, Math.max(12, (maxNamenslaenge * 0.58) + 3));
		const result: DataTableColumn[] = [
			{ key: 'klasse', label: 'Klasse', span: 5, sortable: true },
			{ key: 'schueler', label: 'Schüler', span: namensAnteil, sortable: true },
			{ key: 'fach', label: 'Fach', span: 4, sortable: true },
			{ key: 'lerngruppe', label: 'Lerngruppe', span: 8, sortable: true },
			{ key: 'fachlehrer', label: 'Fachlehrer', span: 7, sortable: true },
		];
		for (const art of teilleistungsarten.value) {
			const label = art.bezeichnung ?? `Teilleistung ${art.id}`;
			const span = Math.min(7, Math.max(4, (label.length * 0.55) + 2));
			result.push({ key: `teilleistung_${art.id}`, label, span, align: 'center', sortable: true });
		}
		result.push({ key: 'note', label: 'Note', span: 4.5, align: 'center', sortable: true });
		return result;
	});

	const eintraege = computed((): FachEintrag[] => {
		const manager = managerNotenuebersicht.value;
		if (!berechtigt.value || (manager === null) || !klassenAuswahlAktiv.value) {
			return [];
		}
		const result: FachEintrag[] = [];
		const arten = teilleistungsarten.value;
		const infosNachLerngruppe = new Map<number, LerngruppenInfo | null>();
		const punkteAktiv = punkteAnsicht.value;
		for (const { schueler, klasse } of schuelerListe.value) {
			const faecher: FachEintrag[] = [];
			const klassenkuerzel = klasse.kuerzel ?? klasse.kuerzelAnzeige ?? '';
			const jahrgang = getJahrgangKuerzel(klasse, manager);
			const schuelername = `${schueler.nachname ?? ''}, ${schueler.vorname ?? ''}`;
			const zeigePunkte = punkteAktiv && !/^(05|06|07|08|09|10)/.test(klassenkuerzel);
			for (const leistung of schueler.leistungsdaten) {
				let info = infosNachLerngruppe.get(leistung.lerngruppenID);
				if (info === undefined) {
					info = getLerngruppenInfo(leistung.lerngruppenID, manager);
					infosNachLerngruppe.set(leistung.lerngruppenID, info);
				}
				if (info === null) {
					continue;
				}
				const eintrag: FachEintrag = {
					...info,
					id: leistung.id,
					idKlasse: klasse.id,
					idSchueler: schueler.id,
					klasse: klasse.kuerzelAnzeige ?? klassenkuerzel,
					klassenkuerzel,
					schueler: schuelername,
					jahrgang,
					note: getAnzeigewert(leistung.note, zeigePunkte),
					noteOriginal: leistung.note ?? '-',
				};
				for (const art of arten) {
					eintrag[`teilleistung_${art.id}`] = '-';
					eintrag[`teilleistung_${art.id}_original`] = '-';
				}
				for (const teilleistung of leistung.teilleistungen) {
					eintrag[`teilleistung_${teilleistung.artID}`] = getAnzeigewert(teilleistung.note, zeigePunkte);
					eintrag[`teilleistung_${teilleistung.artID}_original`] = teilleistung.note ?? '-';
				}
				faecher.push(eintrag);
			}
			faecher.sort((a, b) => {
				const sortierung = a.fachSortierung - b.fachSortierung;
				return sortierung !== 0 ? sortierung : sortierungDeutsch.compare(a.lerngruppe, b.lerngruppe);
			});
			result.push(...faecher);
		}
		return result;
	});

	const eintraegeGefiltert = computed(() => {
		if (auswahlSchueler.value === null) {
			return eintraege.value;
		}
		const idSchueler = auswahlSchueler.value.schueler.id;
		const idKlasse = auswahlSchueler.value.klasse.id;
		return eintraege.value.filter(eintrag => (eintrag.idSchueler === idSchueler) && (eintrag.idKlasse === idKlasse));
	});

	function istKlasseZugaenglich(klasse: ENMv2Klasse, manager: EnmManager): boolean {
		if (manager.lehrerFunktion === ENMLehrerFunktion.KLASSENLEITUNG) {
			return manager.klasseIstKlassenleitung(klasse.id);
		}
		if (manager.lehrerFunktion === ENMLehrerFunktion.ABTEILUNGSLEITUNG) {
			return manager.klasseIstAbteilungsleitung(klasse.id);
		}
		return false;
	}

	function getJahrgangKuerzel(klasse: ENMv2Klasse, manager: EnmManager): string {
		const jahrgang = (klasse.idJahrgang === null) ? null : manager.mapJahrgaenge.get(klasse.idJahrgang);
		return (jahrgang?.kuerzel ?? jahrgang?.kuerzelAnzeige ?? klasse.kuerzel ?? klasse.kuerzelAnzeige ?? '').toUpperCase();
	}

	function getLerngruppenInfo(idLerngruppe: number, manager: EnmManager): LerngruppenInfo | null {
		const lerngruppe = manager.mapLerngruppen.get(idLerngruppe);
		const fach = lerngruppe === null ? null : manager.mapFaecher.get(lerngruppe.fachID);
		if (lerngruppe === null || fach === null) {
			return null;
		}
		return {
			fachSortierung: fach.sortierung,
			fach: fach.kuerzelAnzeige !== '' ? fach.kuerzelAnzeige : fach.kuerzel,
			lerngruppe: lerngruppe.bezeichnung ?? '',
			fachlehrer: manager.lerngruppeGetFachlehrerOrNull(idLerngruppe),
		};
	}

	const notenpunkteNachKuerzel = computed(() => {
		const result = new Map<string, string>();
		const manager = managerNotenuebersicht.value;
		if (manager === null) {
			return result;
		}
		for (const note of manager.daten.noten) {
			if (note.notenpunkte !== null) {
				result.set(normalisiereNotenkuerzel(note.kuerzel), String(note.notenpunkte));
			}
		}
		return result;
	});

	function normalisiereNotenkuerzel(kuerzel: string | null): string {
		return (kuerzel ?? '').trim().replace(/[−–]/g, '-').toLowerCase();
	}

	function getNotenBadge(spalte: string, zeile: FachEintrag, wert: unknown): 'gelb' | 'orange' | null {
		if (!istNotenspalte(spalte)) {
			return null;
		}
		let warnstufen = notenWarnstufen.get(zeile);
		if (warnstufen?.has(spalte) === true) {
			return warnstufen.get(spalte) ?? null;
		}
		const notenWert = punkteAnsicht.value && !/^(05|06|07|08|09|10)/.test(zeile.klassenkuerzel)
			? (spalte === 'note' ? zeile.noteOriginal : zeile[`${spalte}_original`])
			: wert;
		const note = typeof notenWert === 'string' || typeof notenWert === 'number' ? String(notenWert) : null;
		const warnstufe = ermittleNotenWarnstufe(zeile.jahrgang, zeile.klassenkuerzel, note);
		const badge = warnstufe === 'rot' ? 'orange' : warnstufe;
		warnstufen ??= new Map<string, 'gelb' | 'orange' | null>();
		warnstufen.set(spalte, badge);
		notenWarnstufen.set(zeile, warnstufen);
		return badge;
	}

	const notenWarnstufen = new WeakMap<FachEintrag, Map<string, 'gelb' | 'orange' | null>>();

	function getAnzeigewert(wert: string | null, zeigePunkte: boolean): string {
		if (wert === null || !zeigePunkte) {
			return wert ?? '-';
		}
		return notenpunkteNachKuerzel.value.get(normalisiereNotenkuerzel(wert)) ?? wert;
	}

	function istNotenspalte(spalte: string): boolean {
		return (spalte === 'note') || spalte.startsWith('teilleistung_');
	}

	function schuelerAnzeige(eintrag: SchuelerEintrag): string {
		const name = `${eintrag.schueler.nachname ?? ''}, ${eintrag.schueler.vorname ?? ''}`;
		return `${name} (${eintrag.klasse.kuerzelAnzeige ?? eintrag.klasse.kuerzel ?? ''})`;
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

</script>

<style scoped>
	.enm-notentabelle {
		font-size: calc(1rem * var(--enm-table-scale, 1));
	}

	.enm-notentabelle :deep(.svws-ui-tr) {
		font-size: 1em;
	}

	.enm-notentabelle :deep(.svws-ui-thead .svws-ui-td) {
		font-size: 0.916em;
	}

	.enm-notentabelle :deep(.svws-ui-thead .svws-sortable-column) {
		flex-wrap: wrap;
		column-gap: 0.2rem;
		row-gap: 0;
		padding-block: 0.35rem;
	}

	.enm-notentabelle :deep(.svws-ui-thead .line-clamp-1) {
		display: block;
		-webkit-line-clamp: unset;
		overflow-wrap: anywhere;
		word-break: normal;
	}

	.enm-notentabelle :deep(.svws-ui-thead .svws-sorting-icon) {
		margin-block: 0;
	}

	.enm-notentabelle :deep(.svws-ui-badge) {
		font-size: 1em;
		line-height: 1.33;
		padding-inline: 0.25em;
	}

	.enm-notentabelle-wert {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
		overflow-wrap: anywhere;
		line-height: 1.15;
	}
</style>
