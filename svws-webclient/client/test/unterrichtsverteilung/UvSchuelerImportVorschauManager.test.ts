import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';

import { SchuelerStatusKatalogEintrag } from '@core/asd/data/schueler/SchuelerStatusKatalogEintrag';
import { Schuljahresabschnitt } from '@core/asd/data/schule/Schuljahresabschnitt';
import { SchuelerStatus } from '@core/asd/types/schueler/SchuelerStatus';
import { JahrgangsDaten } from '@core/core/data/jahrgang/JahrgangsDaten';
import { UvSchuelerSyncAenderungen } from '@core/core/data/uv/schueler/UvSchuelerSyncAenderungen';
import { UvKlasse } from '@core/core/data/uv/UvKlasse';
import { UvPlanungsabschnitt } from '@core/core/data/uv/UvPlanungsabschnitt';
import { UvPlanungsabschnittSchueler } from '@core/core/data/uv/UvPlanungsabschnittSchueler';
import { UvSchuelergruppe } from '@core/core/data/uv/UvSchuelergruppe';
import { DeveloperNotificationException } from '@core/core/exceptions/DeveloperNotificationException';
import { UvSchuelerImportManager } from '@core/core/utils/uv/schueler/UvSchuelerImportManager';
import { UvSchuelerPlanvergleich } from '@core/core/utils/uv/schueler/UvSchuelerPlanvergleich';
import { UvSchuelerZielauswahl } from '@core/core/utils/uv/schueler/UvSchuelerZielauswahl';
import { UvManager } from '@core/core/utils/uv/UvManager';
import { ArrayList } from '@core/java/util/ArrayList';
import type { List } from '@core/java/util/List';

import { erstelleVorschauManager, quellabschnitteFuerPlan } from '~/components/unterrichtsverteilung/schueler/UvSchuelerImportVorschauManager';

describe('UV-Schülersynchronisierung', () => {

	function auswahl(idSchueler: number, imPlan: boolean, kuerzelNeueKlasse: string | null): UvSchuelerZielauswahl {
		return Object.assign(new UvSchuelerZielauswahl(), {
			idSchueler, imPlan, idJahrgang: 5, kuerzelNeueKlasse, idVorlagenklasse: 7,
		});
	}

	test('Eine zurückgenommene Klassenzuweisung löst keine Änderung aus', () => {
		const vergleich = Object.assign(new UvSchuelerPlanvergleich(), { abweichung: true, idUvJahrgang: 5, idUvKlasse: 12 });
		const zuordnung = auswahl(1, true, null);
		expect(zuordnung.hatUvAenderung(vergleich)).toBe(true);
		zuordnung.idKlasse = 12;
		expect(zuordnung.hatUvAenderung(vergleich)).toBe(false);
	});

	test('Eine unpassende Klasse verhindert die Synchronisierung', () => {
		const zuordnung = auswahl(1, false, '06a');
		zuordnung.idsJahrgaengeErlaubt = ArrayList.of(6);
		expect(zuordnung.istGueltig()).toBe(false);
		expect(() => UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, ArrayList.of(zuordnung), new ArrayList<number>())).toThrow();
	});

	test('Ein Teilimport überträgt auch den nicht ausgewählten Jahrgang der neuen Klasse', () => {
		const ersterJahrgang = auswahl(1, false, '05a');
		ersterJahrgang.idsJahrgaengeErlaubt = ArrayList.of(5, 6);
		const auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, ArrayList.of(ersterJahrgang), new ArrayList<number>());
		const daten = JSON.parse(UvSchuelerSyncAenderungen.transpilerToJSON(auftrag));
		expect(daten.neueKlassen[0].idsJahrgaengeErlaubt).toEqual([5, 6]);
		expect(daten.anlagen).toHaveLength(1);
	});

	test('Anlage und Änderung verwenden dieselbe neue Klasse unabhängig von der Schreibweise', () => {
		const auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9,
			ArrayList.of(auswahl(1, false, '05a'), auswahl(2, true, '05A')), ArrayList.of(3));
		expect(JSON.parse(UvSchuelerSyncAenderungen.transpilerToJSON(auftrag))).toEqual({
			anlagen: [{ idPlanungsabschnitt: 4, idSchueler: 1, idJahrgang: 5, idKlasse: -2 }],
			aenderungen: [{ idPlanungsabschnitt: 4, idSchueler: 2, idJahrgang: 5, idKlasse: -2 }],
			idsZuEntfernen: [3],
			neueKlassen: [{ id: -2, idSchuljahresabschnitt: 9, kuerzel: '05a', idVorlagenklasse: 7, idsJahrgaengeErlaubt: [] }],
		});
	});

	test.each([false, true])('Jahrgänge und eindeutige Vorlage werden zusammengeführt (umgekehrt: %s)', umgekehrt => {
		const a = auswahl(1, false, '05a');
		a.idsJahrgaengeErlaubt = ArrayList.of(5, 6);
		a.idVorlagenklasse = null;
		const b = auswahl(2, true, '05A');
		b.idJahrgang = 7;
		b.idsJahrgaengeErlaubt = ArrayList.of(6, 7);
		const auswahlListe = umgekehrt ? ArrayList.of(b, a) : ArrayList.of(a, b);
		const auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, auswahlListe, new ArrayList<number>());
		expect(auftrag.neueKlassen.size()).toBe(1);
		const klasse = auftrag.neueKlassen.get(0);
		expect([...klasse.idsJahrgaengeErlaubt].sort()).toEqual([5, 6, 7]);
		expect(klasse.idVorlagenklasse).toBe(7);
		expect(auftrag.anlagen.get(0).idKlasse).toBe(klasse.id);
		expect(auftrag.aenderungen.get(0).idKlasse).toBe(klasse.id);
		expect([...b.idsJahrgaengeErlaubt]).toEqual([6, 7]);
		expect([...a.idsJahrgaengeErlaubt]).toEqual([5, 6]);
	});

	test.each([false, true])('Leere Liste erlaubt alle Jahrgänge, widersprüchliche Vorlagen bleiben verworfen (umgekehrt: %s)', umgekehrt => {
		const a = auswahl(1, false, '05a');
		const b = auswahl(2, true, '05A');
		b.idsJahrgaengeErlaubt = ArrayList.of(5);
		b.idVorlagenklasse = 8;
		const c = auswahl(3, false, '05a');
		c.idsJahrgaengeErlaubt = ArrayList.of(5, 6);
		const auswahlListe = umgekehrt ? ArrayList.of(c, b, a) : ArrayList.of(a, b, c);
		const auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, auswahlListe, new ArrayList<number>());
		const klasse = auftrag.neueKlassen.get(0);
		expect(klasse.idsJahrgaengeErlaubt.isEmpty()).toBe(true);
		expect(klasse.idVorlagenklasse).toBeNull();
	});

	test('Entfernen der Klasse überträgt explizit null und keine zusätzlichen Patch-Felder', () => {
		const auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, ArrayList.of(auswahl(1, true, null)), new ArrayList<number>());
		expect(JSON.parse(UvSchuelerSyncAenderungen.transpilerToJSON(auftrag))).toEqual({
			anlagen: [], neueKlassen: [], idsZuEntfernen: [],
			aenderungen: [{ idPlanungsabschnitt: 4, idSchueler: 1, idJahrgang: 5, idKlasse: null }],
		});
	});

	test('Zuordnung ohne Zieljahrgang verhindert auch bei weiteren gültigen Änderungen den gesamten Auftrag', () => {
		const ohneJahrgang = new UvSchuelerZielauswahl();
		ohneJahrgang.idSchueler = 1;
		expect(() => UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, ArrayList.of(ohneJahrgang), ArrayList.of(2)))
			.toThrow('Zieljahrgang');
	});
});

test('Alle Abschnitte des Planjahrs und nur der zweite Abschnitt des Vorjahrs sind absteigend wählbar', () => {
	const abschnitte = [2026, 2027, 2028].flatMap(schuljahr => [1, 2, 3].map(abschnitt =>
		Object.assign(new Schuljahresabschnitt(), { schuljahr, abschnitt })));
	expect(quellabschnitteFuerPlan(abschnitte, 2027).map(a => [a.schuljahr, a.abschnitt]))
		.toEqual([[2027, 3], [2027, 2], [2027, 1], [2026, 2]]);
});

describe('Vorschau der UV-Schüler', () => {
	beforeEach(() => {
		for (const [id, status] of SchuelerStatus.values().entries()) {
			vi.spyOn(status, 'daten').mockReturnValue(Object.assign(new SchuelerStatusKatalogEintrag(), { id, text: status.name() }));
		}
	});

	afterEach(() => {
		vi.restoreAllMocks();
	});

	function vorschau(zielkonflikt = false, vorlagenkonflikt = false, idSchuelergruppe = 1, erlaubteJahrgaenge: List<number> = new ArrayList<number>()) {
		const jahrgang = Object.assign(new JahrgangsDaten(), { id: 5, kuerzel: '05' });
		const uv = new UvManager(ArrayList.of(jahrgang), new ArrayList());
		uv.planungsabschnittAdd(Object.assign(new UvPlanungsabschnitt(), { id: 1, schuljahr: 2027 }));
		uv.schuelergruppeAdd(Object.assign(new UvSchuelergruppe(), { id: 1, idPlanungsabschnitt: 1, idsJahrgaengeErlaubt: erlaubteJahrgaenge }));
		uv.klasseAdd(Object.assign(new UvKlasse(), { id: 1, idPlanungsabschnitt: 1, idSchuelergruppe, idSchuljahresabschnitt: 3, kuerzel: '05a' }));
		uv.planungsabschnittSchuelerAdd(Object.assign(new UvPlanungsabschnittSchueler(), {
			idPlanungsabschnitt: 1, idSchueler: 1, idJahrgang: 5, idKlasse: 1 }));
		const person = {
			status: SchuelerStatus.AKTIV.daten(2027)?.id ?? -1, nachname: 'Test', vorname: 'Vorname', inQuelle: true, idQuelljahrgang: 5, abschluss: false,
			idVorlagenklasse: null, idZielklasse: null,
		};
		const planvergleiche: UvSchuelerPlanvergleich[] = [
			{ ...person, idSchueler: 1, imPlan: true, idUvKlasse: 1, idUvJahrgang: 5, abweichung: true,
				quellklasse: '04a', zielklasse: zielkonflikt ? '05a' : '05b', neueKlasse: !zielkonflikt,
				idZielklasse: zielkonflikt ? 1 : null, idZieljahrgang: 5, klaerungsfall: zielkonflikt, zielkonflikt },
			{ ...person, idSchueler: 2,
				quellklasse: '04c', zielklasse: null, neueKlasse: false, idZieljahrgang: null, klaerungsfall: true, zielkonflikt: false },
		].map(daten => Object.assign(new UvSchuelerPlanvergleich(), daten));
		if (vorlagenkonflikt) {
			planvergleiche[0].idVorlagenklasse = 7;
			Object.assign(planvergleiche[1], { zielklasse: '05B', neueKlasse: true, idZieljahrgang: 5, idVorlagenklasse: 8, klaerungsfall: false });
		}
		return erstelleVorschauManager(uv, { idZielplan: 1, idZielabschnitt: 3, planvergleiche }, 2027);
	}

	test.each(['Vorname Test', 'Test, Vorname', 'test vorname', '  VOR   tes ', '1'])('Schülersuche nach %s', suche => {
		const manager = vorschau();
		manager.suchtext.value = suche;
		expect(manager.sichtbareVorschlaege.value.map(eintrag => eintrag.idSchueler)).toEqual([1]);
	});

	test.each(['Test unbekannt', '2'])('Schülersuche verwirft nicht passende Eingabe %s', suche => {
		const manager = vorschau();
		manager.suchtext.value = suche;
		expect(manager.sichtbareVorschlaege.value).toHaveLength(0);
	});

	test('Eine fehlende Schülergruppe bricht die Vorschau als Datenfehler ab', () => {
		expect(() => vorschau(false, false, 99)).toThrow(DeveloperNotificationException);
	});

	test('Eine Gruppe ohne Jahrgangseinschränkung bleibt wählbar', () => {
		const manager = vorschau(true);
		expect(manager.klassenNachJahrgang.get(5)?.map(k => k.text)).toEqual(['05a']);
	});

	test('Ein zurückgenommener Jahrgangswechsel erzeugt keinen Patch für die bisherige UV-Klasse', () => {
		const manager = vorschau(false, false, 1, ArrayList.of(5));
		const eintrag = manager.sichtbareVorschlaege.value[0];
		manager.setzeZieljahrgang(eintrag, Object.assign(new JahrgangsDaten(), { id: 6 }));
		expect(eintrag.klasse).toBeNull();
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		expect(eintrag.klasse?.idKlasse).toBe(1);
		expect(manager.erstelleAuftrag().aenderungen.isEmpty()).toBe(true);
	});

	test('Ein fehlender Schüler behält nach dem Zurückwechseln seine vorgeschlagene neue Klasse', () => {
		const manager = vorschau(false, true);
		const eintrag = manager.ausgewaehlteEintraege.value[0];
		expect(eintrag.klasse?.kuerzelNeueKlasse).toBe('05b');
		manager.setzeZieljahrgang(eintrag, Object.assign(new JahrgangsDaten(), { id: 6 }));
		expect(eintrag.klasse).toBeNull();
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		const auftrag = manager.erstelleAuftrag();
		expect(auftrag.neueKlassen.get(0).kuerzel).toBe('05b');
		expect(auftrag.anlagen.get(0).idKlasse).toBe(auftrag.neueKlassen.get(0).id);
	});

	test('Eine ausdrücklich entfernte Klasse wird beim Jahrgangswechsel nicht wiederhergestellt', () => {
		const manager = vorschau(false, false, 1, ArrayList.of(5));
		const eintrag = manager.sichtbareVorschlaege.value[0];
		manager.setzeZielklasse(eintrag, null);
		manager.setzeZieljahrgang(eintrag, Object.assign(new JahrgangsDaten(), { id: 6 }));
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		expect(manager.erstelleAuftrag().aenderungen.get(0).idKlasse).toBeNull();
	});

	test('Eine zwischenzeitlich gewählte Klasse ersetzt die automatisch zurückgestellte Klasse', () => {
		const manager = vorschau();
		const eintrag = manager.sichtbareVorschlaege.value[0];
		manager.setzeZielklasse(eintrag, manager.klassenNachJahrgang.get(5)?.find(k => k.kuerzelNeueKlasse === '05b'));
		manager.setzeZieljahrgang(eintrag, Object.assign(new JahrgangsDaten(), { id: 6 }));
		expect(eintrag.klasse).toBeNull();
		manager.setzeZielklasse(eintrag, eintrag.uvKlasse);
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		expect(eintrag.klasse?.idKlasse).toBe(1);
		expect(manager.erstelleAuftrag().neueKlassen.isEmpty()).toBe(true);
	});

	test('Eine manuell gewählte Klasse bleibt nur bei passendem Jahrgang erhalten', () => {
		const manager = vorschau();
		const eintrag = manager.zeilenNachTab.get('fehlende')?.[0];
		if (eintrag === undefined) {
			throw new Error('Der Test benötigt einen fehlenden Schüler.');
		}

		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		eintrag.klasse = manager.klassenNachJahrgang.get(5)?.find(k => k.kuerzelNeueKlasse === '05b');
		eintrag.uebernehmen = true;
		expect(manager.erstelleAuftrag().anlagen.get(0).idKlasse).toBe(-2);
		manager.setzeZieljahrgang(eintrag, Object.assign(new JahrgangsDaten(), { id: 6 }));
		expect(eintrag.klasse).toBeNull();
		expect(manager.erstelleAuftrag().anlagen.get(0).idKlasse).toBeNull();
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		expect(eintrag.klasse?.kuerzelNeueKlasse).toBe('05b');
		expect(manager.erstelleAuftrag().anlagen.get(0).idKlasse).toBe(-2);
	});

	test('Teilimport berücksichtigt die abweichende Vorlage eines nicht übernommenen Schülers', () => {
		const manager = vorschau(false, true);
		const klasse = manager.klassenNachJahrgang.get(5)?.find(k => k.kuerzelNeueKlasse === '05b');
		expect(klasse?.vorlagenkonflikt).toBe(true);
		const auftrag = manager.erstelleAuftrag();
		expect(auftrag.anlagen.size()).toBe(1);
		expect(auftrag.aenderungen.size()).toBe(0);
		expect(auftrag.neueKlassen.get(0).idVorlagenklasse).toBeNull();
	});

	test('Ein Konflikt mit dem Ziel-Lernabschnitt bleibt bei übereinstimmendem UV-Stand sichtbar, ohne eine Änderung auszulösen', async () => {
		const manager = vorschau(true);
		await manager.tabManager.setTab(manager.tabManager.tabs[1]);
		expect(manager.aktiverTab.value).toBe('abweichungen');
		expect(manager.sichtbareVorschlaege.value).toHaveLength(1);
		expect(manager.kannUebernehmen.value).toBe(false);
	});

	test('Klassenfilter stammen jeweils aus der angezeigten Spalte des Tabs', async () => {
		const manager = vorschau();
		expect(manager.quellklassen.value).toEqual(['04a']);
		expect(manager.zielklassen.value).toEqual(['05a']);
		manager.filterQuellklassen.value = ['04a'];
		await manager.tabManager.setTab(manager.tabManager.tabs[1]);
		expect(manager.quellklassen.value).toEqual(['05b (neu)']);
		expect(manager.filterQuellklassen.value).toEqual([]);
		expect(manager.zielklassen.value).toEqual(['05a']);
		await manager.tabManager.setTab(manager.tabManager.tabs[2]);
		expect(manager.quellklassen.value).toEqual(['04c']);
		expect(manager.zielklassen.value).toEqual([]);
	});

	test('Ausgefilterte ungültige Zuordnungen sind erreichbar und bleiben nach Korrektur Klärungsfälle', async () => {
		const manager = vorschau();
		await manager.tabManager.setTab(manager.tabManager.tabs[2]);
		const eintrag = manager.sichtbareVorschlaege.value[0];
		eintrag.uebernehmen = true;
		manager.suchtext.value = 'nicht vorhanden';
		await manager.tabManager.setTab(manager.tabManager.tabs[0]);
		expect(manager.sichtbareVorschlaege.value).toHaveLength(0);
		expect(manager.kannUebernehmen.value).toBe(false);
		await manager.zeigeUngueltige();
		expect(manager.aktiverTab.value).toBe('fehlende');
		expect(manager.sichtbareVorschlaege.value).toEqual([eintrag]);
		manager.setzeZieljahrgang(eintrag, manager.jahrgaenge[0]);
		expect(manager.ungueltigeEintraege.value).toHaveLength(0);
		expect(manager.kannUebernehmen.value).toBe(true);
		manager.nurUngueltige.value = false;
		manager.nurKlaerungsfaelle.value = true;
		expect(manager.sichtbareVorschlaege.value).toEqual([eintrag]);
	});
});
