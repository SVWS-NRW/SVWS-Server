<template>
	<table class="ui-table-grid" :class="{ 'ui-table-grid--fixed-columns': fixedColumns > 0 }" :aria-label="name">
		<thead v-if="$slots.header">
			<template v-for="i in headerCount" :key="i">
				<tr>
					<slot :i :fixed-cell name="header" />
				</tr>
			</template>
		</thead>
		<tbody>
			<template v-for="(row, index) in manager().daten" :key="manager().getRowKey(row)">
				<tr :class="[{ 'hover:bg-ui-hover': showRowHighlight,'bg-ui-selected': !hideSelection && (manager().focusRow === index) }, 'group']"
					@click="rowClicked(index)">
					<slot :row :index :fixed-cell />
				</tr>
			</template>
		</tbody>
		<tfoot v-if="$slots.footer && (footerCount > 0)">
			<template v-for="i in footerCount" :key="i">
				<tr>
					<slot :i :fixed-cell name="footer" />
				</tr>
			</template>
		</tfoot>
	</table>
</template>

<script setup lang="ts" generic="T, U extends PropertyKey">

	import { computed } from 'vue';

	import { DeveloperNotificationException } from '@core/core/exceptions/DeveloperNotificationException';
	import type { Collection } from '@core/java/util/Collection';

	import type { GridManager } from './GridManager';

	export interface CellFormat {
		widths: string[];
	}

	function rowClicked(index: number) {
		props.manager().doFocusRowIfNotFocussed(index);
	}

	const props = withDefaults(defineProps<{
		headerCount?: number,
		footerCount?: number,
		name?: string,
		manager: () => GridManager<U, T, Collection<T> | T[]>,
		hideSelection?: boolean,
		showRowHighlight?: boolean,
		fixedColumns?: number,
	}>(), {
		headerCount: 1,
		footerCount: 1,
		name: undefined,
		hideSelection: false,
		showRowHighlight: true,
		fixedColumns: 0,
	});

	const gridTemplateColumnsComputed = computed<string>(() => props.manager().getGridTemplateColumns());

	const fixedColumnOffsets = computed<string[]>(() => props.manager().getFixedColumnOffsets(props.fixedColumns));

	/**
	 * Gibt die Attribute für eine Zelle zurück, die beim horizontalen Scrollen fest stehen bleibt. Die Zelle bindet
	 * diese mit v-bind ein. Eine Zelle, die sich über mehrere Spalten erstreckt, gibt den Index ihrer ersten Spalte an.
	 *
	 * @param index   der Index der ersten Spalte der Zelle unter den festen Spalten
	 *
	 * @returns die Klasse und den Abstand vom linken Rand der Tabelle
	 */
	function fixedCell(index: number): { class: string, style: { left: string } } {
		const offset = fixedColumnOffsets.value.at(index);
		if ((index < 0) || (offset === undefined)) {
			throw new DeveloperNotificationException(`Die Spalte mit dem Index ${index} gehört nicht zu den ${props.fixedColumns} festen Spalten.`);
		}
		return { class: "ui-table-grid-fixed-cell", style: { left: offset } };
	}

</script>

<style scoped>

	tr {
		grid-template-columns: v-bind(gridTemplateColumnsComputed);
	}

</style>
