<template>
	<div v-if="schuelerzuordnung.hasDaten" class="page page-flex-row">
		<Teleport to=".svws-sub-nav-target" defer>
			<svws-ui-sub-nav :focus-switching-enabled :focus-help-visible>
				<svws-ui-button :type="schuelerzuordnung.getSetting('kurswechsel') ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="schuelerzuordnung.setSetting('kurswechsel', !schuelerzuordnung.getSetting('kurswechsel'))"
					title="Modus wechseln: Ist ein Schüler im Fach bereits in einem anderen Kurs, so wechselt er den Kurs oder es werden zusätzliche Leistungsdaten angelegt.">
					<span class="icon-sm i-ri-loop-right-line" /> Anderer Kurs im Fach: <span>{{ schuelerzuordnung.getSetting('kurswechsel') ? "Kurswechsel" : "zusätzlich anlegen" }}</span>
				</svws-ui-button>
				<svws-ui-button v-if="schuelerzuordnung.istGost" :type="schuelerzuordnung.getSetting('nurMitFachwahl') ? 'transparent' : 'danger'" :disabled="readonly"
					class="subNavigationFocusField" @click="schuelerzuordnung.setSetting('nurMitFachwahl', !schuelerzuordnung.getSetting('nurMitFachwahl'))"
					title="Modus wechseln: Schüler werden nur zugeordnet, wenn die Fachwahl in der Laufbahnplanung zur Kursart passt, oder ohne Prüfung der Fachwahl.">
					<span class="icon-sm i-ri-loop-right-line" /> Fachwahl: <span>{{ schuelerzuordnung.getSetting('nurMitFachwahl') ? "muss passen" : "nicht prüfen" }}</span>
				</svws-ui-button>
				<svws-ui-button :type="schuelerzuordnung.getSetting('sperreBeiErfasstenDaten') ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="schuelerzuordnung.setSetting('sperreBeiErfasstenDaten', !schuelerzuordnung.getSetting('sperreBeiErfasstenDaten'))"
					title="Modus wechseln: Schüler mit Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden werden nicht aus dem Kurs entfernt oder trotzdem entfernt.">
					<span class="icon-sm i-ri-loop-right-line" /> Erfasste Daten: <span>{{ schuelerzuordnung.getSetting('sperreBeiErfasstenDaten') ? "Entfernen gesperrt" : "Entfernen erlaubt" }}</span>
				</svws-ui-button>
			</svws-ui-sub-nav>
		</Teleport>
		<!-- Die Schüler im Kurs -->
		<div class="flex flex-col gap-2 min-w-96 overflow-y-hidden">
			<div class="flex items-center gap-2">
				<span class="text-headline-sm">Im Kurs ({{ schuelerzuordnung.schueler.length }})</span>
				<div v-if="!readonly" class="ml-auto flex gap-1">
					<template v-if="schuelerzuordnung.istDifferenzierungskurs">
						<svws-ui-button type="transparent" :disabled="isLoading || (selectedSchueler.size === 0)"
							@click="setKursart('E')" title="Die ausgewählten Schüler auf die Erweiterungsebene (E) setzen">
							Kursart E
						</svws-ui-button>
						<svws-ui-button type="transparent" :disabled="isLoading || (selectedSchueler.size === 0)"
							@click="setKursart('G')" title="Die ausgewählten Schüler auf die Grundebene (G) setzen">
							Kursart G
						</svws-ui-button>
					</template>
					<svws-ui-tooltip :disabled="!schuelerzuordnung.hasRemoveLocked(selectedSchueler)" :indicator="false">
						<svws-ui-button type="transparent" :disabled="isLoading || (selectedSchueler.size === 0) || schuelerzuordnung.hasRemoveLocked(selectedSchueler)"
							@click="remove(selectedSchueler)"
							:title="schuelerzuordnung.hasRemoveLocked(selectedSchueler) ? undefined : 'Die ausgewählten Schüler aus dem Kurs entfernen'">
							Entfernen <span class="icon-sm i-ri-arrow-right-line" />
						</svws-ui-button>
						<template #content>
							Entfernen gesperrt: Bei mindestens einem der ausgewählten Schüler sind bereits Daten erfasst.
						</template>
					</svws-ui-tooltip>
				</div>
			</div>
			<span v-if="schuelerzuordnung.schueler.length === 0" class="opacity-50">Dem Kurs sind keine Schüler zugeordnet.</span>
			<ui-table-grid v-else class="max-w-full" :manager="() => gridSchueler" name="Schüler im Kurs">
				<template #header>
					<template v-for="col of gridSchueler.cols.values()" :key="col.name">
						<th v-if="col.kuerzel === 'Auswahl'" class="flex items-start justify-center">
							<svws-ui-checkbox :model-value="isAllSelected(schuelerzuordnung.schueler, selectedSchueler)"
								:indeterminate="isPartiallySelected(schuelerzuordnung.schueler, selectedSchueler)"
								aria-label="Alle Schüler im Kurs auswählen" @update:model-value="v => toggleAll('schueler', v === true)" />
						</th>
						<th v-else :class="{ 'text-left': col.kuerzel === 'Name' }">{{ col.kuerzel }}</th>
					</template>
				</template>
				<template #default="{ row }">
					<td v-if="!readonly" class="flex items-start justify-center" @click.stop>
						<svws-ui-checkbox :model-value="selectedSchueler.has(row.idSchueler)" @update:model-value="v => toggle('schueler', row, v === true)" />
					</td>
					<td class="flex items-start">
						<svws-ui-tooltip :disabled="getRemoveLockText(row) === null" :indicator="false" v-bind="getTooltipAttrs(getRemoveLockText(row) !== null, 'w-full')">
							<button type="button" class="w-full text-left" :class="{ 'cursor-pointer hover:font-bold': !readonly && !schuelerzuordnung.isRemoveLocked(row) }"
								:disabled="readonly || isLoading || schuelerzuordnung.isRemoveLocked(row)" :title="getRemoveTitle(row)" @click.stop="remove([row.idSchueler])">
								{{ row.nachname }}, {{ row.vorname }}
							</button>
							<template #content>{{ getRemoveLockText(row) }}</template>
						</svws-ui-tooltip>
					</td>
					<td>{{ row.klasse ?? "—" }}</td>
					<td>{{ getStatusText(row.status) }}</td>
					<td>
						<div class="flex justify-center">
							<button v-if="schuelerzuordnung.istDifferenzierungskurs" type="button" class="button button--small" :disabled="readonly || isLoading"
								:title="readonly ? undefined : 'Zwischen Kursart E und G wechseln'" @click.stop="toggleKursart(row)">
								{{ row.kursart ?? "—" }}
							</button>
							<span v-else>{{ row.kursart ?? "—" }}</span>
						</div>
					</td>
					<td>
						<div class="flex justify-center h-full">
							<svws-ui-tooltip v-if="row.hatErfassteDaten" :indicator="false">
								<span class="icon-sm i-ri-file-list-3-line" />
								<template #content>Es sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.</template>
							</svws-ui-tooltip>
						</div>
					</td>
				</template>
			</ui-table-grid>
		</div>
		<!-- Die Schüler, die dem Kurs zugeordnet werden können -->
		<div class="flex flex-col gap-2 min-w-lg overflow-y-hidden">
			<div class="flex items-center gap-2">
				<span class="text-headline-sm">Nicht im Kurs ({{ schuelerzuordnung.kandidaten.length }})</span>
				<div v-if="!readonly" class="ml-auto flex gap-1">
					<svws-ui-tooltip :disabled="!schuelerzuordnung.hasAssignLocked(selectedKandidaten)" :indicator="false">
						<svws-ui-button type="transparent" :disabled="isLoading || (selectedKandidaten.size === 0) || schuelerzuordnung.hasAssignLocked(selectedKandidaten)"
							@click="assign(selectedKandidaten)"
							:title="schuelerzuordnung.hasAssignLocked(selectedKandidaten) ? undefined : 'Die ausgewählten Schüler dem Kurs zuordnen'">
							<span class="icon-sm i-ri-arrow-left-line" /> Zuordnen
						</svws-ui-button>
						<template #content>
							Zuordnen gesperrt: Mindestens einer der ausgewählten Schüler hat keine passende Fachwahl oder der Kurswechsel ist gesperrt.
						</template>
					</svws-ui-tooltip>
				</div>
			</div>
			<div class="flex flex-col gap-2 w-full">
				<div class="flex items-center gap-2">
					<svws-ui-text-input type="search" :model-value="schuelerzuordnung.filter.search" @update:model-value="v => schuelerzuordnung.setFilter({ search: v ?? '' })"
						placeholder="Suche nach Namen" class="grow" />
					<svws-ui-button type="transparent" size="small" @click="isFilterOpen = !isFilterOpen"
						:title="isFilterOpen ? 'Filter ausblenden' : 'Filter einblenden'">
						<span class="icon" :class="isFilterOpen ? 'i-ri-arrow-up-s-line' : 'i-ri-filter-line'" />
						<span>Filter</span>
					</svws-ui-button>
				</div>
				<div v-if="isFilterOpen" class="grid grid-cols-2 items-end gap-2">
					<ui-select-multi label="Status" v-model="filterStatus" :manager="statusSelectManager" />
					<div class="flex flex-col gap-1">
						<svws-ui-checkbox type="toggle" :model-value="schuelerzuordnung.filter.onlyWithoutKurszuordnung"
							@update:model-value="v => schuelerzuordnung.setFilter({ onlyWithoutKurszuordnung: v === true })"
							title="Nur Schüler zeigen, die im Fach keinem anderen Kurs zugeordnet sind">
							Nur ohne Kurszuordnung
						</svws-ui-checkbox>
						<svws-ui-checkbox v-if="schuelerzuordnung.istGost" type="toggle" :model-value="schuelerzuordnung.filter.onlyWithFachwahl"
							@update:model-value="v => schuelerzuordnung.setFilter({ onlyWithFachwahl: v === true })"
							title="Nur Schüler zeigen, deren Fachwahl in der Laufbahnplanung zum Kurs passt">
							Nur mit passender Fachwahl
						</svws-ui-checkbox>
					</div>
					<ui-select-multi label="Jahrgang" v-model="filterJahrgaenge" :manager="jahrgaengeSelectManager" />
					<ui-select-multi label="Klasse" v-model="filterKlassen" :manager="klassenSelectManager" />
				</div>
			</div>
			<span v-if="schuelerzuordnung.kandidaten.length === 0" class="opacity-50">Keine Schüler gefunden, die nicht im Kurs sind.</span>
			<ui-table-grid v-else class="max-w-full" :manager="() => gridKandidaten" name="Nicht im Kurs">
				<template #header>
					<template v-for="col of gridKandidaten.cols.values()" :key="col.name">
						<th v-if="col.kuerzel === 'Auswahl'" class="flex items-start justify-center">
							<svws-ui-checkbox :model-value="isAllSelected(schuelerzuordnung.kandidaten, selectedKandidaten)"
								:indeterminate="isPartiallySelected(schuelerzuordnung.kandidaten, selectedKandidaten)"
								aria-label="Alle Schüler auswählen, die nicht im Kurs sind" @update:model-value="v => toggleAll('kandidaten', v === true)" />
						</th>
						<th v-else :class="{ 'text-left': (col.kuerzel === 'Name') || (col.kuerzel === 'Hinweise') }">{{ col.kuerzel }}</th>
					</template>
				</template>
				<template #default="{ row }">
					<td v-if="!readonly" class="flex items-start justify-center" @click.stop>
						<svws-ui-checkbox :model-value="selectedKandidaten.has(row.idSchueler)" @update:model-value="v => toggle('kandidaten', row, v === true)" />
					</td>
					<td class="flex items-start">
						<svws-ui-tooltip :disabled="getAssignLockText(row) === null" :indicator="false" v-bind="getTooltipAttrs(getAssignLockText(row) !== null, 'w-full')">
							<button type="button" class="w-full text-left" :class="{ 'cursor-pointer hover:font-bold': !readonly && !schuelerzuordnung.isAssignLocked(row) }"
								:disabled="readonly || isLoading || schuelerzuordnung.isAssignLocked(row)" :title="getAssignTitle(row)" @click.stop="assign([row.idSchueler])">
								{{ row.nachname }}, {{ row.vorname }}
							</button>
							<template #content>{{ getAssignLockText(row) }}</template>
						</svws-ui-tooltip>
					</td>
					<td>{{ row.klasse ?? "—" }}</td>
					<td>{{ row.jahrgang ?? "—" }}</td>
					<td>{{ getStatusText(row.status) }}</td>
					<td>
						<div class="flex justify-center h-full">
							<svws-ui-tooltip v-if="row.hatErfassteDaten" :indicator="false">
								<span class="icon-sm i-ri-file-list-3-line" />
								<template #content>Im Kurs {{ row.andererKurs ?? "" }} sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.</template>
							</svws-ui-tooltip>
						</div>
					</td>
					<td>
						<svws-ui-tooltip :disabled="schuelerzuordnung.getHinweise(row).length === 0" :indicator="false"
							v-bind="getTooltipAttrs(schuelerzuordnung.getHinweise(row).length > 0, 'w-full min-w-0')">
							<div class="flex items-center gap-1 min-w-0 w-full text-left">
								<span v-if="row.hatFachwahl === false" class="icon-sm icon-ui-danger i-ri-error-warning-line shrink-0" />
								<span class="truncate">
									<template v-for="(hinweis, index) of schuelerzuordnung.getHinweise(row)" :key="hinweis.text">
										<template v-if="index > 0">, </template><span :class="{ 'text-ui-danger': hinweis.isWarning }">{{ hinweis.text }}</span>
									</template>
								</span>
							</div>
							<template #content>
								<div v-for="hinweis of schuelerzuordnung.getHinweise(row)" :key="hinweis.text">
									<span class="font-bold" :class="{ 'text-ui-danger': hinweis.isWarning }">{{ hinweis.text }}:</span> {{ hinweis.description }}
								</div>
							</template>
						</svws-ui-tooltip>
					</td>
				</template>
			</ui-table-grid>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref, shallowRef, watch } from "vue";

	import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
	import type { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();
	const kurseAuswahlState = useKurseAuswahlState();
	const schuelerzuordnung = kurseAuswahlState.schuelerzuordnung;

	const readonly = computed<boolean>(() => !schuelerzuordnung.hatKompetenzUpdate);
	const schuljahr = computed<number>(() => kurseAuswahlState.schuljahresabschnitt.schuljahr);

	const isLoading = ref<boolean>(false);

	/** Die IDs der ausgewählten Schüler im Kurs bzw. der ausgewählten Schüler, die nicht im Kurs sind */
	const selectedSchueler = shallowRef<Set<number>>(new Set());
	const selectedKandidaten = shallowRef<Set<number>>(new Set());

	// Mit neuen Daten oder einem geänderten Filter gelten die bisher ausgewählten Einträge nicht mehr
	watch([() => schuelerzuordnung.daten, () => schuelerzuordnung.kandidaten], () => {
		selectedSchueler.value = new Set();
		selectedKandidaten.value = new Set();
	});

	/** Die Liste, auf die sich eine Auswahl bezieht: die Schüler im Kurs oder die Schüler, die nicht im Kurs sind */
	type ListType = "schueler" | "kandidaten";

	function getSelection(list: ListType): typeof selectedSchueler {
		return (list === "schueler") ? selectedSchueler : selectedKandidaten;
	}

	function toggle(list: ListType, entry: KursSchuelerZuordnungEintrag, value: boolean): void {
		const selection = getSelection(list);
		const ids = new Set(selection.value);
		if (value) {
			ids.add(entry.idSchueler);
		} else {
			ids.delete(entry.idSchueler);
		}
		selection.value = ids;
	}

	function toggleAll(list: ListType, value: boolean): void {
		const entries = (list === "schueler") ? schuelerzuordnung.schueler : schuelerzuordnung.kandidaten;
		getSelection(list).value = value ? new Set(entries.map(e => e.idSchueler)) : new Set();
	}

	function isAllSelected(entries: KursSchuelerZuordnungEintrag[], selection: Set<number>): boolean {
		return (entries.length > 0) && (selection.size === entries.length);
	}

	function isPartiallySelected(entries: KursSchuelerZuordnungEintrag[], selection: Set<number>): boolean {
		return (selection.size > 0) && (selection.size < entries.length);
	}

	const gridSchueler = computed(() => new GridManager<number, KursSchuelerZuordnungEintrag, KursSchuelerZuordnungEintrag[]>({
		daten: computed(() => schuelerzuordnung.schueler),
		getRowKey: e => e.idSchueler,
		columns: [
			...(readonly.value ? [] : [{ kuerzel: "Auswahl", name: "Auswahl", width: "2rem", hideable: false }]),
			{ kuerzel: "Name", name: "Name", width: "minmax(10rem, 2fr)" },
			{ kuerzel: "Klasse", name: "Klasse", width: "4.5rem" },
			{ kuerzel: "Status", name: "Status", width: "7rem" },
			{ kuerzel: "Kursart", name: "Kursart", width: "5rem" },
			{ kuerzel: "Daten", name: "Erfasste Daten", width: "3.5rem" },
		],
	}));

	const gridKandidaten = computed(() => new GridManager<number, KursSchuelerZuordnungEintrag, KursSchuelerZuordnungEintrag[]>({
		daten: computed(() => schuelerzuordnung.kandidaten),
		getRowKey: e => e.idSchueler,
		columns: [
			...(readonly.value ? [] : [{ kuerzel: "Auswahl", name: "Auswahl", width: "2rem", hideable: false }]),
			{ kuerzel: "Name", name: "Name", width: "minmax(10rem, 2fr)" },
			{ kuerzel: "Klasse", name: "Klasse", width: "4.5rem" },
			{ kuerzel: "Jg.", name: "Jahrgang", width: "3rem" },
			{ kuerzel: "Status", name: "Status", width: "7rem" },
			{ kuerzel: "Daten", name: "Erfasste Daten", width: "3.5rem" },
			{ kuerzel: "Hinweise", name: "Hinweise", width: "minmax(8rem, 1.5fr)" },
		],
	}));

	// Die Klassen für einen Tooltip, nur wenn er aktiv ist. Ein deaktivierter Tooltip rendert nur seinen Inhalt ohne eigenes
	// Element und kann die Klassen daher nicht übernehmen (Vue-Warnung), der Inhalt nimmt die Breite dann selbst ein.
	function getTooltipAttrs(enabled: boolean, classes: string): { class?: string } {
		return enabled ? { class: classes } : {};
	}

	// Der Text des Tooltips, wenn das Entfernen gesperrt ist, sonst null
	function getRemoveLockText(entry: KursSchuelerZuordnungEintrag): string | null {
		if (readonly.value || !schuelerzuordnung.isRemoveLocked(entry)) {
			return null;
		}
		return "Entfernen gesperrt: Es sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.";
	}

	function getRemoveTitle(entry: KursSchuelerZuordnungEintrag): string | undefined {
		return (readonly.value || schuelerzuordnung.isRemoveLocked(entry)) ? undefined : "Aus dem Kurs entfernen";
	}

	// Der Text des Tooltips, wenn das Zuordnen gesperrt ist, sonst null
	function getAssignLockText(entry: KursSchuelerZuordnungEintrag): string | null {
		if (readonly.value) {
			return null;
		}
		if (schuelerzuordnung.isFachwahlLocked(entry)) {
			return "Zuordnen gesperrt: Keine passende Fachwahl in der Laufbahnplanung.";
		}
		if (schuelerzuordnung.isKurswechselLocked(entry)) {
			return `Kurswechsel gesperrt: Im Kurs ${entry.andererKurs ?? ""} sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.`;
		}
		return null;
	}

	function getAssignTitle(entry: KursSchuelerZuordnungEintrag): string | undefined {
		return (readonly.value || schuelerzuordnung.isAssignLocked(entry)) ? undefined : "Dem Kurs zuordnen";
	}

	function getStatusText(status: number): string {
		return SchuelerStatus.data().getWertByIDOrNull(status)?.daten(schuljahr.value)?.text ?? "—";
	}

	// Die Filter unterhalb der Suche lassen sich wie in der Auswahl ausblenden
	const isFilterOpen = ref(true);

	const filterStatus = computed<SchuelerStatus[]>({
		get: () => [...schuelerzuordnung.statusFilter.values],
		set: (value) => schuelerzuordnung.statusFilter.setValues(value),
	});

	const filterKlassen = computed<string[]>({
		get: () => schuelerzuordnung.filter.klassen,
		set: (value) => schuelerzuordnung.setFilter({ klassen: [...value] }),
	});

	const filterJahrgaenge = computed<string[]>({
		get: () => schuelerzuordnung.filter.jahrgaenge,
		set: (value) => schuelerzuordnung.setFilter({ jahrgaenge: [...value] }),
	});

	const statusSelectManager = new SelectManager<SchuelerStatus>({
		options: computed(() => schuelerzuordnung.statusFilter.options),
		optionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
		selectionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
	});

	const klassenSelectManager = new SelectManager<string>({
		options: computed(() => schuelerzuordnung.klassen),
		optionDisplayText: klasse => klasse,
		selectionDisplayText: klasse => klasse,
	});

	const jahrgaengeSelectManager = new SelectManager<string>({
		options: computed(() => schuelerzuordnung.jahrgaenge),
		optionDisplayText: jahrgang => jahrgang,
		selectionDisplayText: jahrgang => jahrgang,
	});

	async function execute(action: () => Promise<void>): Promise<void> {
		if (readonly.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			await action();
		} finally {
			isLoading.value = false;
		}
	}

	async function assign(idsSchueler: Iterable<number>): Promise<void> {
		await execute(() => schuelerzuordnung.assign(idsSchueler));
	}

	async function remove(idsSchueler: Iterable<number>): Promise<void> {
		await execute(() => schuelerzuordnung.remove(idsSchueler));
	}

	async function setKursart(kursart: "E" | "G"): Promise<void> {
		await execute(() => schuelerzuordnung.setKursart(selectedSchueler.value, kursart));
	}

	async function toggleKursart(entry: KursSchuelerZuordnungEintrag): Promise<void> {
		await execute(() => schuelerzuordnung.setKursart([entry.idSchueler], (entry.kursart === "E") ? "G" : "E"));
	}

</script>
