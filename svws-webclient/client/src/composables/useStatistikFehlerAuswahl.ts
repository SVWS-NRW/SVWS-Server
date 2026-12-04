import { onMounted, ref, watch } from 'vue';

import type { ValidatorFehler } from '@core/asd/validate/ValidatorFehler';
import type { List } from '@core/java/util/List';
import type { GridManager } from '@ui/ui/controls/tablegrid/GridManager';
import type { TabManager } from '@ui/ui/nav/TabManager';

/**
 * Eine Zeile der Fehlerliste in der Statistik: der Eintrag (null bei allgemeinen Fehlern), der Fehler (null bei der Kopfzeile
 * eines Eintrags) und bei der Kopfzeile die Anzahl der Fehler, sonst der Index des Fehlers.
 */
export type StatistikFehlerZeile<T extends { id: number }> = readonly [T | null, ValidatorFehler | null, number];

/** Die Optionen für die Auswahl über die Fehlerliste einer Statistik-Ansicht */
export interface StatistikFehlerAuswahlOptionen<T extends { id: number }> {
	/** Der Grid-Manager der Fehlerliste */
	gridManager: GridManager<string, StatistikFehlerZeile<T>, List<StatistikFehlerZeile<T>>>;
	/** Der Tab-Manager der Reiter auf der rechten Seite */
	tabManager: TabManager;
	/** Gibt die ID des im Auswahl-State ausgewählten Eintrags zurück */
	getIdSelected: () => number | null;
	/** Wählt den Eintrag mit der ID im Auswahl-State aus */
	setEintrag: (id: number) => Promise<void>;
	/** Der Name des Reiters, der bei einem Fehlercode ohne eigenen Reiter gewählt wird */
	tabDefault: string;
	/** Die Anzahl der Zeichen des Fehlercode-Präfixes, die den Namen des Reiters ergeben */
	laengePraefix: number;
}

/**
 * Verbindet die Fehlerliste einer Statistik-Ansicht mit dem Auswahl-State und den Reitern auf der rechten Seite: Beim Betreten
 * der Ansicht wird der erste Eintrag der Liste ausgewählt. Bei der Auswahl einer Zeile wird deren Eintrag ausgewählt und bei
 * einem Fehler der Reiter zum Präfix des Fehlercodes gewählt.
 *
 * @param optionen   die Optionen
 *
 * @returns hasAuswahl gibt an, ob in der Statistik ein Eintrag ausgewählt ist. Bis dahin wird keine Auswahl einer anderen
 *          Ansicht angezeigt.
 */
export function useStatistikFehlerAuswahl<T extends { id: number }>(optionen: StatistikFehlerAuswahlOptionen<T>) {

	const { gridManager, tabManager, getIdSelected, setEintrag, tabDefault, laengePraefix } = optionen;

	/** Gibt an, ob in der Statistik bereits ein Eintrag ausgewählt wurde. Bis dahin wird keine Auswahl einer anderen Ansicht angezeigt. */
	const hasAuswahl = ref<boolean>(false);

	/** Der Schlüssel und Fehlercode der zuletzt ausgewerteten Zeile, damit eine Neuberechnung der Daten Auswahl und Reiter nur neu setzt, wenn sich die Zeile geändert hat */
	let keyZeileZuletzt: string | null = null;

	watch([() => gridManager.daten, () => gridManager.focusRow], async () => {
		const datenSize = gridManager.daten.size();
		// Ohne Fehler (z. B. nach dem Aktualisieren korrigierter Daten) wird rechts kein Eintrag angezeigt
		if (datenSize === 0) {
			hasAuswahl.value = false;
			keyZeileZuletzt = null;
			return;
		}
		let index = gridManager.focusRow;
		if (index === null) {
			return;
		}
		// Ist die Liste kürzer geworden, so wird die letzte Zeile ausgewählt
		if (index >= datenSize) {
			index = (datenSize - 1);
			gridManager.doFocusRowIfNotFocussed(index);
		}
		const zeile = gridManager.daten.get(index);
		const key = `${gridManager.getRowKey(zeile)}_${zeile[1]?.getFehlercode() ?? ''}`;
		if (key === keyZeileZuletzt) {
			return;
		}
		keyZeileZuletzt = key;
		const [eintrag, fehler] = zeile;
		// Allgemeine Fehler gehören zu keinem Eintrag, daher wird rechts kein Eintrag angezeigt
		if (eintrag === null) {
			hasAuswahl.value = false;
			return;
		}
		// Bei einem anderen Fehler desselben Eintrags wird nur der Reiter angepasst
		if (eintrag.id !== getIdSelected()) {
			await setEintrag(eintrag.id);
		}
		hasAuswahl.value = true;
		// Bei der Kopfzeile eines Eintrags bleibt der Reiter erhalten
		if (fehler === null) {
			return;
		}
		const validator = fehler.getValidator();
		const praefix = (validator === null) ? null : validator.getFehlercodePraefix().slice(0, laengePraefix);
		const name = ((praefix !== null) && tabManager.existsTab(praefix)) ? praefix : tabDefault;
		await tabManager.setTab(tabManager.getTab(name));
	});

	// Beim Betreten der Ansicht wird der erste Eintrag der Liste ausgewählt
	onMounted(() => {
		for (let i = 0; i < gridManager.daten.size(); i++) {
			if (gridManager.daten.get(i)[0] !== null) {
				gridManager.doFocusRowIfNotFocussed(i);
				break;
			}
		}
	});

	return { hasAuswahl };

}
