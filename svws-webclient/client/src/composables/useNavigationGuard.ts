import type { Ref } from "vue";
import { onMounted, onUnmounted, ref } from "vue";

import { NavigationGuardQuery } from "@ui/ui/modal/NavigationGuardQuery";

import type { NavigationGuard } from "~/router/NavigationGuard";
import { RouteManager } from "~/router/RouteManager";

/** Der Zugriff einer Komponente auf ihren Navigation-Guard */
export interface NavigationGuardHandle {

	/** Gibt an, ob ungespeicherte Eingaben vorliegen. Solange das der Fall ist, wird jede Navigation unterbrochen */
	isDirty: Ref<boolean>;

	/** Die Abfrage für das Modal `svws-ui-navigation-guard-modal`, das beim Unterbrechen einer Navigation nachfragt */
	query: NavigationGuardQuery;

	/**
	 * Führt eine Aktion aus, nach der ohne Rückfrage navigiert werden soll, z.B. das Speichern oder Abbrechen eines
	 * Formulars. Die Eingaben gelten dafür als gespeichert. Schlägt die Aktion fehl, so gelten sie wieder als
	 * ungespeichert und der Fehler wird weitergegeben.
	 *
	 * @param action   die Aktion
	 *
	 * @returns das Ergebnis der Aktion
	 */
	withoutGuard: <T>(action: () => Promise<T>) => Promise<T>;

}

/**
 * Meldet für eine Komponente mit Eingaben (z.B. ein Formular zum Anlegen) einen Guard beim {@link RouteManager} an, solange
 * die Komponente eingehängt ist. Liegen ungespeicherte Eingaben vor, so wird jede Navigation unterbrochen und über das
 * Modal nachgefragt, ob die Eingaben verworfen werden sollen.
 *
 * @returns der Zugriff auf den Guard
 */
export function useNavigationGuard(): NavigationGuardHandle {

	const isDirty = ref<boolean>(false);
	const query = new NavigationGuardQuery();

	const guard: NavigationGuard = {
		isBlocked: () => isDirty.value,
		queryConfirmation: async () => {
			if ((await query.query()) !== "discard") {
				return false;
			}
			isDirty.value = false;
			return true;
		},
	};

	async function withoutGuard<T>(action: () => Promise<T>): Promise<T> {
		isDirty.value = false;
		try {
			return await action();
		} catch (e) {
			isDirty.value = true;
			throw e;
		}
	}

	let abmelden: (() => void) | undefined = undefined;
	onMounted(() => abmelden = RouteManager.registerGuard(guard));
	onUnmounted(() => abmelden?.());

	return { isDirty, query, withoutGuard };
}
