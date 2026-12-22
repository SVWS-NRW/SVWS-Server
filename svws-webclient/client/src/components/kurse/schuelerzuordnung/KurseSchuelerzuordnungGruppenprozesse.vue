<template>
	<div class="page page-flex-col">
		<Teleport to=".svws-sub-nav-target" defer>
			<svws-ui-sub-nav :focus-switching-enabled :focus-help-visible>
				<svws-ui-button :type="bereich.getSetting('kurswechsel') ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="bereich.setSetting('kurswechsel', !bereich.getSetting('kurswechsel'))"
					title="Modus wechseln: Ist ein Schüler im Fach bereits in einem anderen Kurs, so wechselt er den Kurs oder es werden zusätzliche Leistungsdaten angelegt.">
					<span class="icon-sm i-ri-loop-right-line" /> Anderer Kurs im Fach: <span>{{ bereich.getSetting('kurswechsel') ? "Kurswechsel" : "zusätzlich anlegen" }}</span>
				</svws-ui-button>
				<svws-ui-button v-if="bereich.hasGost" :type="bereich.getSetting('nurMitFachwahl') ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="bereich.setSetting('nurMitFachwahl', !bereich.getSetting('nurMitFachwahl'))"
					title="Modus wechseln: Schüler werden nur zugeordnet, wenn die Fachwahl in der Laufbahnplanung zur Kursart passt, oder ohne Prüfung der Fachwahl.">
					<span class="icon-sm i-ri-loop-right-line" /> Fachwahl: <span>{{ bereich.getSetting('nurMitFachwahl') ? "muss passen" : "nicht prüfen" }}</span>
				</svws-ui-button>
				<svws-ui-button :type="bereich.getSetting('sperreBeiErfasstenDaten') ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="bereich.setSetting('sperreBeiErfasstenDaten', !bereich.getSetting('sperreBeiErfasstenDaten'))"
					title="Modus wechseln: Schüler mit Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden werden nicht aus dem Kurs entfernt oder trotzdem entfernt.">
					<span class="icon-sm i-ri-loop-right-line" /> Erfasste Daten: <span>{{ bereich.getSetting('sperreBeiErfasstenDaten') ? "Entfernen gesperrt" : "Entfernen erlaubt" }}</span>
				</svws-ui-button>
				<svws-ui-button :type="isSchienenmodus ? 'transparent' : 'danger'" :disabled="readonly" class="subNavigationFocusField"
					@click="bereich.setSetting('schienenkonflikte', !isSchienenmodus)"
					title="Modus wechseln: Beim Zuordnen verlässt ein Schüler die gewählten Kurse, die eine Schiene mit dem Kurs gemeinsam haben, oder die Schienen werden nicht beachtet.">
					<span class="icon-sm i-ri-loop-right-line" /> Schienen: <span>{{ isSchienenmodus ? "Konflikte auflösen" : "nicht beachten" }}</span>
				</svws-ui-button>
				<svws-ui-button type="transparent" class="subNavigationFocusField" @click="bereich.setSetting('gruppierungKlassen', !gruppierungKlassen)"
					title="Ansicht wechseln: Die Schüler werden in den Matrizen nach Klassen gruppiert oder ohne Gruppierung gezeigt.">
					<span class="icon-sm i-ri-loop-right-line" /> Gruppierung: <span>{{ gruppierungKlassen ? "Klassen" : "keine" }}</span>
				</svws-ui-button>
			</svws-ui-sub-nav>
		</Teleport>
		<!-- Der gemeinsame Filter aller Matrizen -->
		<div class="flex flex-col gap-2">
			<div class="flex flex-wrap items-center gap-x-4 gap-y-2">
				<div class="w-96">
					<svws-ui-text-input type="search" :model-value="bereich.filter.search" @update:model-value="v => bereich.setFilter({ search: v ?? '' })"
						placeholder="Suche nach Namen" />
				</div>
				<!-- Das Suchfeld hat oben 0.8em und unten 0.2em Abstand für sein Label, die Schalter stehen daher um 0.3em tiefer auf seiner Mitte -->
				<div class="flex flex-col gap-1 mt-[0.6em]">
					<svws-ui-checkbox type="toggle" :model-value="bereich.filter.onlyWithoutKurs" @update:model-value="v => bereich.setFilter({ onlyWithoutKurs: v === true })"
						title="Nur Schüler zeigen, die keinem der Kurse ihrer Matrix zugeordnet sind">
						Nur ohne Kurs
					</svws-ui-checkbox>
					<svws-ui-checkbox v-if="isSchienenmodus" type="toggle" :model-value="bereich.filter.onlyFreeSchieneOrSchienenkonflikt"
						@update:model-value="v => bereich.setFilter({ onlyFreeSchieneOrSchienenkonflikt: v === true })"
						title="Nur Schüler zeigen, die in einer Schiene keinem der Kurse zugeordnet sind oder mehreren Kursen derselben Schiene">
						Nur mit freier Schiene oder Konflikt
					</svws-ui-checkbox>
				</div>
			</div>
			<div class="flex flex-wrap items-end gap-x-4 gap-y-2">
				<div class="w-96">
					<ui-select-multi label="Status" v-model="filterStatus" :manager="statusSelectManager" />
				</div>
				<div class="w-96">
					<ui-select-multi label="Klasse" v-model="filterKlassen" :manager="klassenSelectManager" />
				</div>
			</div>
		</div>
		<span v-if="bereich.matrices.length === 0" class="opacity-50">Keine Schüler gefunden, die den gewählten Kursen zugeordnet sind oder zugeordnet werden können.</span>
		<!-- Ein Tab je Jahrgang, gezeigt wird nur die Matrix des gewählten Jahrgangs -->
		<svws-ui-tab-bar v-if="activeMatrix !== null" :tab-manager="() => tabManager" secondary show-single-tab class="flex flex-col min-h-0 grow">
			<section v-for="matrix of [activeMatrix]" :key="matrix.key" class="flex flex-col gap-2 h-full" :data-matrix="matrix.key">
				<div v-if="matrix.isGost" class="flex items-center gap-1 text-ui-caution">
					<span class="icon-sm i-ri-error-warning-fill icon-ui-caution" />
					In der gymnasialen Oberstufe erfolgt die Zuordnung der Schüler zu den Kursen bevorzugt über die Kursplanung.
				</div>
				<div class="flex flex-col min-h-0 grow max-w-full" data-cells @mouseover="showLockReason" @mouseleave="hideLockReason">
					<ui-table-grid :manager="() => getGrid(matrix)" :header-count="isSchienenmodus ? 3 : 2" :name="matrix.label" hide-selection :fixed-columns>
						<template #header="{ i, fixedCell }">
							<template v-if="isSchienenmodus && (i === 1)">
								<th v-if="!readonly" v-bind="fixedCell(0)" />
								<th style="grid-column: span 2 / span 2" class="ui-divider" v-bind="fixedCell(indexName)" />
								<th v-for="group of bereich.getSchienenGroups(matrix)" :key="group.key" class="justify-center ui-divider-strong"
									:style="`grid-column: span ${group.count} / span ${group.count}`" :title="getSchienenTitle(group.label)">
									{{ group.label }}
								</th>
								<th />
							</template>
							<template v-else-if="i === (isSchienenmodus ? 2 : 1)">
								<th v-if="!readonly" v-bind="fixedCell(0)" />
								<th class="text-left ui-divider" style="grid-column: span 2 / span 2" v-bind="fixedCell(indexName)">Schüler</th>
								<template v-for="(column, index) of matrix.columns" :key="column.key">
									<th v-if="column.isFirst" class="justify-center" :class="getDividerClass(matrix.columns[index + column.count - 1])"
										:style="`grid-column: span ${column.count} / span ${column.count}`" :title="getKursTitle(column)">
										<span class="block truncate">{{ column.kurs.kuerzel }}</span>
										<span class="block">({{ column.zuordnung.schueler.size() }})</span>
									</th>
								</template>
								<th />
							</template>
							<template v-else>
								<th v-if="!readonly" class="flex items-start justify-center" v-bind="fixedCell(0)">
									<svws-ui-checkbox :model-value="isAllSelected(matrix)" :indeterminate="isPartiallySelected(matrix)"
										:aria-label="`Alle Schüler der Matrix ${matrix.label} auswählen`" @update:model-value="v => toggleAll(matrix, v === true)" />
								</th>
								<th class="text-left" v-bind="fixedCell(indexName)">Name</th>
								<th class="text-left ui-divider" v-bind="fixedCell(indexName + 1)">Klasse</th>
								<th v-for="column of matrix.columns" :key="column.key" class="flex-col items-center gap-1" :class="getDividerClass(column)">
									<span>{{ column.kursart ?? "" }}</span>
									<div v-if="!readonly && (selected.size > 0)" class="flex gap-1">
										<button type="button" class="button button--small" :disabled="isLoading || isAssignDisabled(column, matrix)"
											:title="getGroupActionTitle(column, matrix, 'assign')" @click="assignSelected(column, matrix)">
											<span class="icon-sm i-ri-add-line" />
										</button>
										<button type="button" class="button button--small" :disabled="isLoading || isRemoveDisabled(column, matrix)"
											:title="getGroupActionTitle(column, matrix, 'remove')" @click="removeSelected(column, matrix)">
											<span class="icon-sm i-ri-subtract-line" />
										</button>
									</div>
								</th>
								<th class="text-left">Hinweise</th>
							</template>
						</template>
						<template #default="{ row: groupedRow, fixedCell }">
							<!-- Die Klasse steht in den festen Spalten, damit sie beim horizontalen Scrollen sichtbar bleibt -->
							<template v-if="groupedRow.type === 'klasse'">
								<td class="flex items-center gap-2 text-left font-bold bg-ui-50" :data-klasse="groupedRow.klasse ?? ''" v-bind="fixedCell(0)"
									:style="`grid-column: span ${fixedColumns} / span ${fixedColumns}`">
									<svws-ui-checkbox v-if="!readonly" :model-value="isAllSelectedIds(groupedRow.idsSchueler)"
										:indeterminate="isPartiallySelectedIds(groupedRow.idsSchueler)" :aria-label="`Alle Schüler der Klasse ${groupedRow.klasse ?? 'ohne Klasse'} auswählen`"
										@update:model-value="v => toggleIds(groupedRow.idsSchueler, v === true)" />
									<span>{{ groupedRow.klasse ?? "Ohne Klasse" }} ({{ groupedRow.idsSchueler.length }})</span>
								</td>
								<td class="bg-ui-50" :style="`grid-column: span ${getGrid(matrix).cols.size() - fixedColumns} / span ${getGrid(matrix).cols.size() - fixedColumns}`" />
							</template>
							<template v-else v-for="row of [groupedRow.row]" :key="row.idSchueler">
								<td v-if="!readonly" class="flex items-start justify-center" v-bind="fixedCell(0)" @click.stop>
									<svws-ui-checkbox :model-value="selected.has(row.idSchueler)" @update:model-value="v => toggle(row.idSchueler, v === true)"
										:aria-label="`${row.nachname}, ${row.vorname} auswählen`" />
								</td>
								<td class="text-left" v-bind="fixedCell(indexName)">
									<button type="button" class="inline-flex items-center gap-1 text-left" :title="`Zu den Leistungsdaten von ${row.nachname}, ${row.vorname}`"
										@click.stop="gotoLeistungsdaten(row)">
										<span class="icon-sm i-ri-link" />
										{{ row.nachname }}, {{ row.vorname }}
									</button>
								</td>
								<td class="text-left ui-divider" v-bind="fixedCell(indexName + 1)">{{ row.klasse ?? "—" }}</td>
								<!-- Die Zellen ohne Button und Tooltip je Zelle, da bei vielen Kursen sonst zehntausende Elemente und Komponenten entstehen -->
								<template v-for="column of matrix.columns" :key="column.key">
									<td v-for="cell of [bereich.getCell(row, column)]" :key="cell.title" class="flex items-center justify-center" :data-cell="`${row.idSchueler}-${column.key}`"
										:class="[{ 'hover:bg-ui-hover cursor-pointer': isCellClickable(cell) }, getDividerClass(column)]" :role="(cell.action !== null) ? 'button' : undefined"
										:title="isCellClickable(cell) ? cell.title : undefined" :aria-label="(cell.action !== null) ? cell.title : undefined"
										:aria-pressed="(cell.action !== null) ? cell.isChecked : undefined" :aria-disabled="(cell.action !== null) ? !isCellClickable(cell) : undefined"
										:data-lock-reason="(!readonly && (cell.action !== null)) ? (cell.lockReason ?? undefined) : undefined"
										@click.stop="isCellClickable(cell) && executeCellAction(row, column)">
										<span v-if="cell.action !== null" class="icon-sm" :class="[cell.isChecked ? 'i-ri-checkbox-line' : 'i-ri-checkbox-blank-line', { 'opacity-50': cell.lockReason !== null }]" />
									</td>
								</template>
								<td class="text-left">
									<template v-for="(hinweis, index) of bereich.getHinweise(row, matrix)" :key="hinweis.text">
										<template v-if="index > 0">, </template>
										<span :class="{ 'text-ui-danger': hinweis.isWarning }" :title="hinweis.description">{{ hinweis.text }}</span>
									</template>
								</td>
							</template>
						</template>
					</ui-table-grid>
				</div>
			</section>
		</svws-ui-tab-bar>
		<kurse-schuelerzuordnung-lock-tooltip ref="lockTooltip" />
	</div>
</template>

<script setup lang="ts">

	import { computed, shallowRef, useTemplateRef, watch } from "vue";

	import type { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
	import { useRegionSwitch } from "@ui/ui/composables/useRegionSwitch";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
	import type { TabData } from "@ui/ui/nav/TabManager";
	import { TabManager } from "@ui/ui/nav/TabManager";

	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";
	import type { KurseSchuelerZuordnungCell, KurseSchuelerZuordnungColumn, KurseSchuelerZuordnungGroupAction, KurseSchuelerZuordnungGroupedRow, KurseSchuelerZuordnungMatrix,
		KurseSchuelerZuordnungRow } from "~/states/kurse/KurseSchuelerZuordnungBereich";
	import { KurseSchuelerZuordnungBereich } from "~/states/kurse/KurseSchuelerZuordnungBereich";

	import KurseSchuelerzuordnungLockTooltip from "./KurseSchuelerzuordnungLockTooltip.vue";

	const { focusHelpVisible, focusSwitchingEnabled } = useRegionSwitch();
	const kurseAuswahlState = useKurseAuswahlState();
	const bereich = kurseAuswahlState.gruppenprozesse.bereichOrException(KurseSchuelerZuordnungBereich.SCHLUESSEL);

	const readonly = computed<boolean>(() => !bereich.hatKompetenzUpdate);
	const schuljahr = computed<number>(() => kurseAuswahlState.schuljahresabschnitt.schuljahr);
	const isSchienenmodus = computed<boolean>(() => bereich.getSetting("schienenkonflikte"));
	const gruppierungKlassen = computed<boolean>(() => bereich.getSetting("gruppierungKlassen"));

	const isLoading = computed<boolean>(() => bereich.hasPendingChange);

	// Beim horizontalen Scrollen bleiben die Auswahl, sofern vorhanden, sowie Name und Klasse fest stehen
	const indexName = computed<number>(() => readonly.value ? 0 : 1);
	const fixedColumns = computed<number>(() => indexName.value + 2);

	/** Die IDs der ausgewählten Schüler über alle Matrizen */
	const selected = shallowRef<Set<number>>(new Set());
	watch(() => kurseAuswahlState.idSchuljahresabschnitt, () => {
		selected.value = new Set();
	});

	/**
	 * Der Schlüssel der Matrix des gewählten Tabs oder undefined für die Voreinstellung. Es wird immer nur eine Matrix gezeigt, da bei
	 * vielen Kursen sonst sehr viele Zellen auf einmal dargestellt werden.
	 */
	const activeKey = shallowRef<string | undefined>(undefined);

	// Gewählt ist zunächst die erste Matrix, ebenso wenn die gewählte Matrix durch den Filter ausgeblendet ist
	const activeMatrix = computed<KurseSchuelerZuordnungMatrix | null>(() => bereich.matrices.find(m => m.key === activeKey.value)
		?? ((bereich.matrices.length > 0) ? bereich.matrices[0] : null));

	// Je Jahrgang ein Tab mit der Anzahl der Schüler, neu erzeugt, wenn sich die Matrizen oder deren Anzahlen ändern
	const tabManager = computed<TabManager>(() => {
		const tabs: TabData[] = bereich.matrices.map(m => ({ name: m.key, text: `${m.label} (${m.rows.length})` }));
		const tab = tabs.find(t => t.name === activeMatrix.value?.key) ?? tabs[0];
		return new TabManager(tabs, tab, async (value: TabData) => {
			activeKey.value = value.name;
		});
	});

	const grids = new Map<string, GridManager<string, KurseSchuelerZuordnungGroupedRow, KurseSchuelerZuordnungGroupedRow[]>>();

	// Die Grid-Manager werden je Matrix und Spaltenaufbau wiederverwendet, damit die Darstellung beim Neuladen erhalten bleibt
	function getGrid(matrix: KurseSchuelerZuordnungMatrix): GridManager<string, KurseSchuelerZuordnungGroupedRow, KurseSchuelerZuordnungGroupedRow[]> {
		const key = `${matrix.key}|${String(readonly.value)}|${matrix.columns.map(s => s.key).join(",")}`;
		let grid = grids.get(key);
		if (grid === undefined) {
			grid = new GridManager<string, KurseSchuelerZuordnungGroupedRow, KurseSchuelerZuordnungGroupedRow[]>({
				daten: computed(() => {
					const current = bereich.matrices.find(m => m.key === matrix.key);
					return (current === undefined) ? [] : bereich.getGroupedRows(current);
				}),
				getRowKey: z => z.key,
				columns: [
					...(readonly.value ? [] : [{ kuerzel: "Auswahl", name: "Auswahl", width: "2rem", hideable: false }]),
					{ kuerzel: "Name", name: "Name", width: "14rem" },
					{ kuerzel: "Klasse", name: "Klasse", width: "4.5rem" },
					...matrix.columns.map(s => ({ kuerzel: s.key, name: `${s.kurs.kuerzel} ${s.kursart ?? ""}`.trim(), width: "4.5rem" })),
					{ kuerzel: "Hinweise", name: "Hinweise", width: "minmax(28rem, 1fr)" },
				],
			});
			grids.set(key, grid);
		}
		return grid;
	}

	function getKursTitle(column: KurseSchuelerZuordnungColumn): string {
		const schienen = [...column.kurs.schienen];
		return `${column.kurs.kuerzel}: ${column.zuordnung.schueler.size()} Schüler` + ((schienen.length === 0) ? "" : `, Schiene ${schienen.join(", ")}`);
	}

	/** Die Trennlinie nach der letzten Spalte eines Kurses, an den Grenzen der Schienengruppen kräftiger */
	function getDividerClass(column: KurseSchuelerZuordnungColumn): Record<string, boolean> {
		return { "ui-divider": column.isLastInKursGroup && !column.isLastInSchienenGroup, "ui-divider-strong": column.isLastInSchienenGroup };
	}

	function getSchienenTitle(label: string): string {
		return (label === "—") ? "Kurse ohne Schiene" : `Kurse in den Schienen ${label.substring(1).replaceAll("+", ", ")}`;
	}

	function getSelectedIn(matrix: KurseSchuelerZuordnungMatrix): number[] {
		return matrix.rows.map(z => z.idSchueler).filter(id => selected.value.has(id));
	}

	function toggle(idSchueler: number, value: boolean): void {
		const ids = new Set(selected.value);
		if (value) {
			ids.add(idSchueler);
		} else {
			ids.delete(idSchueler);
		}
		selected.value = ids;
	}

	function toggleAll(matrix: KurseSchuelerZuordnungMatrix, value: boolean): void {
		toggleIds(matrix.rows.map(z => z.idSchueler), value);
	}

	function toggleIds(idsSchueler: number[], value: boolean): void {
		const ids = new Set(selected.value);
		for (const id of idsSchueler) {
			if (value) {
				ids.add(id);
			} else {
				ids.delete(id);
			}
		}
		selected.value = ids;
	}

	function isAllSelectedIds(idsSchueler: number[]): boolean {
		return (idsSchueler.length > 0) && idsSchueler.every(id => selected.value.has(id));
	}

	function isPartiallySelectedIds(idsSchueler: number[]): boolean {
		return idsSchueler.some(id => selected.value.has(id)) && !isAllSelectedIds(idsSchueler);
	}

	function isAllSelected(matrix: KurseSchuelerZuordnungMatrix): boolean {
		return (matrix.rows.length > 0) && (getSelectedIn(matrix).length === matrix.rows.length);
	}

	function isPartiallySelected(matrix: KurseSchuelerZuordnungMatrix): boolean {
		const count = getSelectedIn(matrix).length;
		return (count > 0) && (count < matrix.rows.length);
	}

	// Die Gruppenaktionen der gezeigten Matrix je Spalte, einmal je Auswahl berechnet, da sie im Kopf mehrfach benötigt werden
	const groupActions = computed<Map<string, { assign: KurseSchuelerZuordnungGroupAction, remove: KurseSchuelerZuordnungGroupAction }>>(() => {
		const result = new Map<string, { assign: KurseSchuelerZuordnungGroupAction, remove: KurseSchuelerZuordnungGroupAction }>();
		if (readonly.value || (selected.value.size === 0)) {
			return result;
		}
		const matrix = activeMatrix.value;
		if (matrix === null) {
			return result;
		}
		const idsSchueler = getSelectedIn(matrix);
		for (const column of matrix.columns) {
			result.set(`${matrix.key}|${column.key}`, { assign: bereich.getGroupActionAssign(column, idsSchueler),
				remove: bereich.getGroupActionRemove(column, idsSchueler) });
		}
		return result;
	});

	function getGroupAction(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix, type: "assign" | "remove"): KurseSchuelerZuordnungGroupAction {
		return groupActions.value.get(`${matrix.key}|${column.key}`)?.[type] ?? { idsSchueler: [], isLocked: false };
	}

	function isAssignDisabled(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix): boolean {
		const action = getGroupAction(column, matrix, "assign");
		return (action.idsSchueler.length === 0) || action.isLocked;
	}

	function isRemoveDisabled(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix): boolean {
		const action = getGroupAction(column, matrix, "remove");
		return (action.idsSchueler.length === 0) || action.isLocked;
	}

	function getGroupActionTitle(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix, type: "assign" | "remove"): string {
		const kurs = column.kurs.kuerzel + ((column.kursart === null) ? "" : ` (Kursart ${column.kursart})`);
		const action = getGroupAction(column, matrix, type);
		if (action.isLocked) {
			return "Gesperrt: Für mindestens einen der ausgewählten Schüler ist die Aktion gesperrt.";
		}
		return (type === "assign") ? `Die ausgewählten Schüler dem Kurs ${kurs} zuordnen (${action.idsSchueler.length})`
			: `Die ausgewählten Schüler aus dem Kurs ${kurs} entfernen (${action.idsSchueler.length})`;
	}

	const filterStatus = computed<SchuelerStatus[]>({
		get: () => [...bereich.statusFilter.values],
		set: (value) => bereich.statusFilter.setValues(value),
	});

	const filterKlassen = computed<string[]>({
		get: () => bereich.filter.klassen,
		set: (value) => bereich.setFilter({ klassen: [...value] }),
	});

	const statusSelectManager = new SelectManager<SchuelerStatus>({
		options: computed(() => bereich.statusFilter.options),
		optionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
		selectionDisplayText: status => status.daten(schuljahr.value)?.text ?? "—",
	});

	const klassenSelectManager = new SelectManager<string>({
		options: computed(() => bereich.klassen),
		optionDisplayText: klasse => klasse,
		selectionDisplayText: klasse => klasse,
	});

	async function execute(action: () => Promise<void>): Promise<void> {
		if (readonly.value || isLoading.value) {
			return;
		}
		await action();
	}

	async function executeCellAction(row: KurseSchuelerZuordnungRow, column: KurseSchuelerZuordnungColumn): Promise<void> {
		await execute(() => bereich.executeCellAction(row, column));
	}

	function isCellClickable(cell: KurseSchuelerZuordnungCell): boolean {
		return (cell.action !== null) && (cell.lockReason === null) && !readonly.value && !isLoading.value;
	}

	// Das gemeinsame Tooltip für den Grund der Sperre, gesteuert über die Mausereignisse der Matrix statt über ein Tooltip je Zelle
	const lockTooltip = useTemplateRef<InstanceType<typeof KurseSchuelerzuordnungLockTooltip>>("lockTooltip");

	function showLockReason(event: MouseEvent): void {
		const element = (event.target instanceof Element) ? event.target.closest<HTMLElement>("[data-lock-reason]") : null;
		const text = element?.dataset.lockReason;
		if ((element === null) || (text === undefined)) {
			lockTooltip.value?.hide();
		} else {
			lockTooltip.value?.show(element, text);
		}
	}

	function hideLockReason(): void {
		lockTooltip.value?.hide();
	}

	async function gotoLeistungsdaten(row: KurseSchuelerZuordnungRow): Promise<void> {
		await bereich.gotoLeistungsdaten(row);
	}

	async function assignSelected(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix): Promise<void> {
		await execute(() => bereich.assign(column, bereich.getGroupActionAssign(column, getSelectedIn(matrix)).idsSchueler));
	}

	async function removeSelected(column: KurseSchuelerZuordnungColumn, matrix: KurseSchuelerZuordnungMatrix): Promise<void> {
		await execute(() => bereich.remove(column, bereich.getGroupActionRemove(column, getSelectedIn(matrix)).idsSchueler));
	}

</script>
