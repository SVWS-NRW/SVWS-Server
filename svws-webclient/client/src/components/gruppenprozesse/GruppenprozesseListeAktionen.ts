import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";

import type { GruppenprozessListe, GruppenprozessListeRow } from "~/states/GruppenprozessListe";

/**
 * Beschreibt die ausstehende Änderung einer Zeile einer Gruppenprozess-Liste.
 *
 * @param liste   die Liste mit den ausstehenden Änderungen
 * @param row     die Zeile
 *
 * @returns der Text zur ausstehenden Änderung oder ein leerer String, wenn keine Änderung aussteht
 */
export function getChangesText(liste: GruppenprozessListe<any, any>, row: GruppenprozessListeRow<any>): string {
	switch (liste.getPendingType(row.idKatalog)) {
		case "add": return `Wird ergänzt (${row.idsMissing.length})`;
		case "remove": return `Wird entfernt (${row.idsPresent.length})`;
		case "patch": return `Wird geändert (${row.idsPresent.length})`;
		default: return "";
	}
}

/**
 * Bestimmt die Aktionen einer Zeile einer Gruppenprozess-Liste: Eine ausstehende Änderung kann zurückgenommen werden,
 * ansonsten kann der Katalogwert bei allen Datensätzen ergänzt oder entfernt werden.
 *
 * @param liste   die Liste mit den ausstehenden Änderungen
 * @param row     die Zeile
 *
 * @returns die Aktionen der Zeile
 */
export function getActions(liste: GruppenprozessListe<any, any>, row: GruppenprozessListeRow<any>): TableAction[] {
	if (liste.getPendingType(row.idKatalog) !== null) {
		return [{ label: "Änderung zurücknehmen", action: () => liste.removePending(row.idKatalog), iconClasses: "i-ri-arrow-go-back-line" }];
	}
	return [
		{ label: "Bei allen ergänzen", action: () => liste.add(row.idKatalog), iconClasses: "i-ri-add-line", disabled: row.idsMissing.length === 0 },
		{ label: "Bei allen entfernen", action: () => liste.remove(row.idKatalog), trash: true },
	];
}
