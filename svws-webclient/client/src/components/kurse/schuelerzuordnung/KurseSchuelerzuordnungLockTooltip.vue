<template>
	<Teleport to="body">
		<Transition enter-active-class="duration-200 ease-out" enter-from-class="transform opacity-0" enter-to-class="opacity-100"
			leave-active-class="duration-100 ease-in" leave-from-class="opacity-100" leave-to-class="transform opacity-0">
			<div v-if="current !== null" ref="floating" :style="floatingStyles" class="tooltip transition-opacity tooltip--light">
				<span ref="floatingArrow" class="absolute rotate-45 bg-inherit aspect-square w-2 tooltip-arrow" :style="arrowStyles" />
				<div class="tooltip-content">{{ current.text }}</div>
			</div>
		</Transition>
	</Teleport>
</template>

<script setup lang="ts">

	// Ein gemeinsames Tooltip für den Grund der Sperre der Zelle unter dem Mauszeiger. Es ersetzt ein Tooltip je Zelle, da bei vielen Kursen
	// sonst zehntausende Komponenten entstehen. Der Zustand liegt nur in dieser Komponente, damit ein Wechsel nicht die Matrizen neu zeichnet.

	import { arrow, autoUpdate, flip, offset, shift, useFloating } from "@floating-ui/vue";
	import { computed, ref, shallowRef } from "vue";

	const current = shallowRef<{ element: HTMLElement, text: string } | null>(null);
	const floating = ref<HTMLElement | null>(null);
	const floatingArrow = ref<HTMLElement | null>(null);

	const { placement, middlewareData, floatingStyles } = useFloating(computed(() => current.value?.element ?? null), floating, {
		placement: "bottom",
		middleware: [flip(), shift(), offset(6), arrow({ element: floatingArrow })],
		whileElementsMounted: autoUpdate,
	});

	// Der Pfeil wie bei SvwsUiTooltip: an der Position der Zelle und auf der der Zelle zugewandten Seite
	const arrowStyles = computed<Record<string, string>>(() => {
		const opposite: Record<string, string> = { top: "bottom", right: "left", bottom: "top", left: "right" };
		const side = opposite[placement.value.split("-")[0]];
		const { x, y } = middlewareData.value.arrow ?? {};
		return { left: (x !== undefined) ? `${x}px` : "", top: (y !== undefined) ? `${y}px` : "", [side]: "-4px" };
	});

	/**
	 * Zeigt das Tooltip mit dem Grund der Sperre an der Zelle an.
	 *
	 * @param element   die Zelle
	 * @param text      der Grund der Sperre
	 */
	function show(element: HTMLElement, text: string): void {
		if ((current.value?.element !== element) || (current.value.text !== text)) {
			current.value = { element, text };
		}
	}

	/**
	 * Blendet das Tooltip aus.
	 */
	function hide(): void {
		if (current.value !== null) {
			current.value = null;
		}
	}

	defineExpose({ show, hide });

</script>
