import { describe, expect, test } from "vitest";

import { ENMLehrerFunktion } from "@core/core/data/enm/ENMLehrerFunktion";
import { ENMv2Daten } from "@core/core/data/enm/v2/ENMv2Daten";
import { ENMv2Fach } from "@core/core/data/enm/v2/ENMv2Fach";
import { ENMv2Jahrgang } from "@core/core/data/enm/v2/ENMv2Jahrgang";
import { ENMv2Klasse } from "@core/core/data/enm/v2/ENMv2Klasse";
import { ENMv2Lehrer } from "@core/core/data/enm/v2/ENMv2Lehrer";
import { ENMv2Leistung } from "@core/core/data/enm/v2/ENMv2Leistung";
import { ENMv2Lerngruppe } from "@core/core/data/enm/v2/ENMv2Lerngruppe";
import { ENMv2Schueler } from "@core/core/data/enm/v2/ENMv2Schueler";

import { EnmManager } from "../../../src/components/enm/EnmManager";

/** Erzeugt leere ENM-Daten für den Lehrer mit der übergebenen ID, wobei die Schulleitung bei anderen Lehrern liegt. */
function createDaten(idLehrer: number): ENMv2Daten {
	const daten = new ENMv2Daten();
	daten.lehrerID = idLehrer;
	daten.idSchulleitung = 1;
	daten.idSchulleitungStv = 2;
	return daten;
}

/**
 * Erzeugt ENM-Daten mit einer Klasse 5a, in der zwei Schüler im Fach M im Klassenunterricht bzw. im Kurs M-GK1 von den Lehrern
 * MUS (ID 40) und BEI (ID 41) unterrichtet werden. Ist gleicherFachlehrer gesetzt, so unterrichtet MUS beide in einer gemeinsamen Lerngruppe.
 */
function createDatenLerngruppen(idLehrer: number | null, gleicherFachlehrer: boolean, istKurs: boolean = false): ENMv2Daten {
	const daten = createDaten(1);
	daten.lehrerID = idLehrer;
	const jahrgang = new ENMv2Jahrgang();
	jahrgang.id = 5;
	jahrgang.kuerzel = "05";
	jahrgang.kuerzelAnzeige = "05";
	daten.jahrgaenge.add(jahrgang);
	const klasse = new ENMv2Klasse();
	klasse.id = 10;
	klasse.kuerzel = "5a";
	klasse.kuerzelAnzeige = "5a";
	klasse.idJahrgang = 5;
	daten.klassen.add(klasse);
	const fach = new ENMv2Fach();
	fach.id = 30;
	fach.kuerzel = "M";
	fach.kuerzelAnzeige = "M";
	daten.faecher.add(fach);
	for (const [id, kuerzel] of [[40, "MUS"], [41, "BEI"]] as const) {
		const lehrer = new ENMv2Lehrer();
		lehrer.id = id;
		lehrer.kuerzel = kuerzel;
		daten.lehrer.add(lehrer);
	}
	const idsFachlehrer = gleicherFachlehrer ? [40] : [40, 41];
	for (const idFachlehrer of idsFachlehrer) {
		const lerngruppe = new ENMv2Lerngruppe();
		lerngruppe.id = idFachlehrer - 39;
		lerngruppe.kID = istKurs ? 20 : 10;
		lerngruppe.fachID = 30;
		lerngruppe.kursartID = istKurs ? 1 : null;
		lerngruppe.kursartKuerzel = istKurs ? "GK" : null;
		lerngruppe.bezeichnung = istKurs ? "M-GK1" : "M";
		lerngruppe.idsLehrer.add(idFachlehrer);
		daten.lerngruppen.add(lerngruppe);
	}
	for (const idSchueler of [1, 2]) {
		const schueler = new ENMv2Schueler();
		schueler.id = idSchueler;
		schueler.klasseID = 10;
		schueler.jahrgangID = 5;
		schueler.nachname = "Schüler";
		schueler.vorname = `Vorname ${idSchueler}`;
		const leistung = new ENMv2Leistung();
		leistung.id = 100 + idSchueler;
		leistung.lerngruppenID = gleicherFachlehrer ? 1 : idSchueler;
		schueler.leistungsdaten.add(leistung);
		daten.schueler.add(schueler);
	}
	return daten;
}

/** Gibt die Bezeichnungen der Lerngruppen-Auswahl des Managers zurück. */
function getBezeichnungenAuswahl(manager: EnmManager): string[] {
	return [...manager.mapLerngruppenAuswahl.values()].map((e) => e.bezeichnung);
}

describe("EnmManager", () => {
	describe("istSchulleitung", () => {
		test("Schulleitung und stellvertretende Schulleitung aus den ENM-Daten gehören zur Schulleitung", () => {
			expect(new EnmManager(createDaten(1), ENMLehrerFunktion.SCHULLEITUNG).istSchulleitung()).toBe(true);
			expect(new EnmManager(createDaten(2), ENMLehrerFunktion.SCHULLEITUNG).istSchulleitung()).toBe(true);
		});

		test("Ein weiteres Mitglied der Schulleitung wird anerkannt, wenn die Daten mit der Funktion Schulleitung geladen wurden", () => {
			expect(new EnmManager(createDaten(3), ENMLehrerFunktion.SCHULLEITUNG).istSchulleitung()).toBe(true);
		});

		test("Ein Fachlehrer gehört nicht zur Schulleitung", () => {
			expect(new EnmManager(createDaten(3), ENMLehrerFunktion.FACHLEHRER).istSchulleitung()).toBe(false);
		});
	});

	describe("mapLerngruppenAuswahl", () => {
		test("Klassenunterricht im selben Fach mit verschiedenen Fachlehrern wird in der Auswahl durch die Lehrerkürzel unterschieden", () => {
			const manager = new EnmManager(createDatenLerngruppen(3, false), ENMLehrerFunktion.SCHULLEITUNG);
			expect(getBezeichnungenAuswahl(manager)).toEqual(["M (MUS)", "M (BEI)"]);
		});

		test("Ein Fachlehrer sieht nur seine Lerngruppe und diese ohne Lehrerkürzel", () => {
			const manager = new EnmManager(createDatenLerngruppen(41, false), ENMLehrerFunktion.FACHLEHRER);
			expect(getBezeichnungenAuswahl(manager)).toEqual(["M"]);
		});

		test("Eine Lerngruppe ohne weitere Lerngruppe im selben Fach der Klasse behält ihre Bezeichnung", () => {
			const manager = new EnmManager(createDatenLerngruppen(null, true), ENMLehrerFunktion.SCHULLEITUNG);
			expect(getBezeichnungenAuswahl(manager)).toEqual(["M"]);
		});

		test("Ein Kurs mit verschiedenen Fachlehrern wird in der Auswahl durch die Lehrerkürzel unterschieden", () => {
			const manager = new EnmManager(createDatenLerngruppen(3, false, true), ENMLehrerFunktion.SCHULLEITUNG);
			expect(getBezeichnungenAuswahl(manager)).toEqual(["M-GK1 (MUS)", "M-GK1 (BEI)"]);
		});

		test("Ein Kurs mit einem gemeinsamen Fachlehrer behält in der Auswahl seine Bezeichnung", () => {
			const manager = new EnmManager(createDatenLerngruppen(null, true, true), ENMLehrerFunktion.SCHULLEITUNG);
			expect(getBezeichnungenAuswahl(manager)).toEqual(["M-GK1"]);
		});
	});
});
