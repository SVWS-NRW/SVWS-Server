import type { ComponentPublicInstance } from "vue";
import { nextTick, shallowRef } from "vue";

/**
 * Scrollt gezielt zu einer Zeile einer Tabelle, zum Beispiel zu einem neu angelegten Eintrag. Die Tabelle bindet dazu in jeder Zeile
 * ein Element über `:ref="rowRef(key)"` ein.
 *
 * @returns die Funktion für das ref in der Zeile und die Funktion, die zu einer Zeile scrollt
 */
export function useScrollToRow<K extends PropertyKey>() {

	const targetKey = shallowRef<K | null>(null);
	let targetElement: HTMLElement | null = null;

	function setTargetElement(element: Element | ComponentPublicInstance | null): void {
		targetElement = (element instanceof HTMLElement) ? element : null;
	}

	/**
	 * Gibt das ref für ein Element der Zeile zurück. Es ist nur bei der Zeile gesetzt, zu der gerade gescrollt wird.
	 *
	 * @param key   der eindeutige Schlüssel der Zeile
	 *
	 * @returns die Funktion für das ref oder undefined
	 */
	function rowRef(key: K | null) {
		return ((key !== null) && (key === targetKey.value)) ? setTargetElement : undefined;
	}

	/**
	 * Scrollt nach dem nächsten Rendern zu der Zeile. Ist die Zeile bereits sichtbar oder nicht vorhanden, so passiert nichts.
	 *
	 * @param key   der eindeutige Schlüssel der Zeile
	 */
	async function scrollToRow(key: K | null): Promise<void> {
		targetKey.value = key;
		await nextTick();
		targetElement?.scrollIntoView({ block: "nearest" });
		targetKey.value = null;
	}

	return { rowRef, scrollToRow };
}
