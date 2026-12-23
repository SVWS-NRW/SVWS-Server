import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { LehrerFunktion } from "@core/asd/data/lehrer/LehrerFunktion";
import { LehrerLehramtEintrag } from "@core/asd/data/lehrer/LehrerLehramtEintrag";
import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import { LehrerPersonalabschnittsdatenAnrechnungsstunden } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdatenAnrechnungsstunden";
import { LehrerPersonaldaten } from "@core/asd/data/lehrer/LehrerPersonaldaten";
import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
import { LehrerLehramt } from "@core/asd/types/lehrer/LehrerLehramt";
import { LehrerRechtsverhaeltnis } from "@core/asd/types/lehrer/LehrerRechtsverhaeltnis";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { LehrerPersonaldatenBereich } from "~/states/lehrer/LehrerPersonaldatenBereich";
import { LehrerStammdatenBereich } from "~/states/lehrer/LehrerStammdatenBereich";

const SCHULJAHR = 2020;

/** Die ID des aktuellen Abschnitts der Schule: Abschnitt 1 (Schuljahr 2020) oder 2 (Schuljahr 2026), ausgewählt ist immer Abschnitt 1 */
const aktuell = vi.hoisted(() => ({ idSchuljahresabschnitt: 1 }));

const server = vi.hoisted(() => ({
	getLehrerStammdatenMultiple: vi.fn(),
	patchLehrerStammdatenMultiple: vi.fn(),
	getLehrerPersonaldatenMultiple: vi.fn(),
	patchLehrerPersonaldatenMultiple: vi.fn(),
	createLehrerPersonalabschnittsdatenMultiple: vi.fn(),
	patchLehrerPersonalabschnittsdatenMultiple: vi.fn(),
	createLehrerFunktionen: vi.fn(),
	deleteLehrerFunktionen: vi.fn(),
	addLehrerPersonalabschnittsdatenMehrleistungen: vi.fn(),
	patchLehrerPersonalabschnittsdatenMehrleistungen: vi.fn(),
	deleteLehrerPersonalabschnittsdatenMehrleistungen: vi.fn(),
	addLehrerPersonalabschnittsdatenMinderleistungen: vi.fn(),
	patchLehrerPersonalabschnittsdatenMinderleistungen: vi.fn(),
	deleteLehrerPersonalabschnittsdatenMinderleistungen: vi.fn(),
	addLehrerPersonalabschnittsdatenAllgemeineAnrechnungen: vi.fn(),
	patchLehrerPersonalabschnittsdatenAllgemeineAnrechnungen: vi.fn(),
	deleteLehrerPersonalabschnittsdatenAllgemeineAnrechnungen: vi.fn(),
}));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async (f: () => Promise<void>) => await f() }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 1, schuljahr: 2020 } }) }));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("@ui/states/kataloge/SchulinterneFunktionenState", () => ({ useSchulinterneFunktionenState: () => ({ schulinterneFunktionen: { byId: new Map([[7, { bezeichnung: "Sammlung" }]]) } }) }));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: SCHULJAHR,
		get validatorKontext() {
			const abschnitte = [{ id: 1, schuljahr: SCHULJAHR, abschnitt: 1 }, { id: 2, schuljahr: 2026, abschnitt: 1 }].map(a => Object.assign(new Schuljahresabschnitt(), a));
			return new ValidatorKontext(123456, Schulform.GY, ArrayList.of(...abschnitte), aktuell.idSchuljahresabschnitt, false);
		},
	}),
}));

/** Erzeugt Abschnittsdaten */
function abschnitt(id: number, idLehrer: number, werte: Partial<LehrerPersonalabschnittsdaten> = {}): LehrerPersonalabschnittsdaten {
	return Object.assign(new LehrerPersonalabschnittsdaten(), { id, idLehrer, idSchuljahresabschnitt: 1, ...werte });
}

/** Lehrer 1 hat Abschnittsdaten (ID 10) im aktuellen Abschnitt, Lehrer 2 nur im Abschnitt 99 (ID 20) */
function personaldaten(id: number): LehrerPersonaldaten {
	const result = Object.assign(new LehrerPersonaldaten(), { id });
	result.abschnittsdaten.add((id === 1) ? abschnitt(10, 1, { pflichtstundensoll: 25.5 }) : abschnitt(20, 2, { idSchuljahresabschnitt: 99, pflichtstundensoll: 12 }));
	return result;
}

/** Gibt die ID eines Staates zurück, bei dem die Prüfung für Beamte greift bzw. nicht greift */
function idNationalitaet(iso3: string): number {
	return Nationalitaeten.values().map(n => n.daten(SCHULJAHR)).find(n => n?.iso3 === iso3)!.id;
}

describe("LehrerPersonaldatenBereich", () => {

	let state: GenericGruppenprozessState<LehrerListeEintrag>;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.resetAllMocks();
		aktuell.idSchuljahresabschnitt = 1;
		server.getLehrerStammdatenMultiple.mockImplementation(async (ids: Iterable<number>) => [...ids].map(id =>
			Object.assign(new LehrerStammdaten(), { id, geburtsdatum: "1980-01-01", idStaatsangehoerigkeit: idNationalitaet("DEU") })));
		server.getLehrerPersonaldatenMultiple.mockImplementation(async (ids: Iterable<number>) => [...ids].map(id => personaldaten(id)));
	});

	/** Meldet die Bereiche der Stammdaten und der Personaldaten für die Lehrer mit den IDs 1 und 2 an */
	async function registered() {
		state = new GenericGruppenprozessState<LehrerListeEintrag>({
			getEntry: id => Object.assign(new LehrerListeEintrag(), { id, nachname: "Nachname" + id, vorname: "Vorname" + id }),
			getMultiSelection: () => ArrayList.of(1, 2),
			commit: vi.fn(),
		});
		const stammdaten = await state.register(LehrerStammdatenBereich.SCHLUESSEL, () => new LehrerStammdatenBereich());
		const mapSchulen = new Map([["654321", Object.assign(new SchulEintrag(), { kuerzel: "ABC" })]]);
		const bereich = await state.register(LehrerPersonaldatenBereich.SCHLUESSEL, () => new LehrerPersonaldatenBereich(stammdaten, () => mapSchulen));
		return { stammdaten, bereich };
	}

	/** Die Parameter des ersten Aufrufes einer Server-Methode mit einer Liste */
	function gesendet(mock: typeof server.patchLehrerPersonaldatenMultiple): unknown[] {
		return [...mock.mock.calls[0][0]];
	}

	test("Zugang und Abgang werden je Lehrer gesendet, die Abschnittsdaten bleiben unberührt", async () => {
		const { bereich } = await registered();
		bereich.model.zugangsdatum.value = "2020-08-01";
		await state.patchMultiple();
		expect(gesendet(server.patchLehrerPersonaldatenMultiple)).toEqual([{ id: 1, zugangsdatum: "2020-08-01" }, { id: 2, zugangsdatum: "2020-08-01" }]);
		expect(server.createLehrerPersonalabschnittsdatenMultiple).not.toHaveBeenCalled();
		expect(server.patchLehrerPersonalabschnittsdatenMultiple).not.toHaveBeenCalled();
		expect(bereich.mapDaten.get(2)?.zugangsdatum).toBe("2020-08-01");
	});

	test("es zählen nur die Abschnittsdaten des aktuellen Abschnittes, fehlende werden nicht beim Laden angelegt", async () => {
		const { bereich } = await registered();
		expect([...bereich.abschnittsdaten.valueCounts("pflichtstundensoll")]).toEqual([[25.5, 1], [null, 1]]);
		expect(server.createLehrerPersonalabschnittsdatenMultiple).not.toHaveBeenCalled();
		expect(bereich.hasPending).toBe(false);
	});

	test("Speichern patcht vorhandene Abschnittsdaten über deren ID und legt fehlende mit den neuen Werten an", async () => {
		const { bereich } = await registered();
		server.createLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(21, 2, { pflichtstundensoll: 20 })]);
		server.patchLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(10, 1, { pflichtstundensoll: 20 })]);
		bereich.abschnittsdaten.setPending("pflichtstundensoll", 20);
		expect(state.hasPending).toBe(true);
		await state.patchMultiple();
		expect(gesendet(server.createLehrerPersonalabschnittsdatenMultiple)).toEqual([{ idLehrer: 2, idSchuljahresabschnitt: 1, pflichtstundensoll: 20 }]);
		expect(gesendet(server.patchLehrerPersonalabschnittsdatenMultiple)).toEqual([{ id: 10, pflichtstundensoll: 20 }]);
		expect([...bereich.abschnittsdaten.valueCounts("pflichtstundensoll")]).toEqual([[20, 2]]);
		expect(bereich.mapDaten.get(2)?.abschnittsdaten.size()).toBe(2);
		expect(state.hasPending).toBe(false);
	});

	test("scheitert das Patchen nach dem Anlegen, so werden die Abschnittsdaten beim nächsten Speichern nicht erneut angelegt", async () => {
		const { bereich } = await registered();
		server.createLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(21, 2, { pflichtstundensoll: 20 })]);
		server.patchLehrerPersonalabschnittsdatenMultiple.mockRejectedValueOnce(new Error("Fehler"));
		bereich.abschnittsdaten.setPending("pflichtstundensoll", 20);
		await expect(state.patchMultiple()).rejects.toThrow("Fehler");
		expect(bereich.hasPending).toBe(true);
		server.patchLehrerPersonalabschnittsdatenMultiple.mockClear();
		server.patchLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([]);
		await state.patchMultiple();
		expect(server.createLehrerPersonalabschnittsdatenMultiple).toHaveBeenCalledOnce();
		expect(gesendet(server.patchLehrerPersonalabschnittsdatenMultiple)).toEqual([{ id: 10, pflichtstundensoll: 20 }, { id: 21, pflichtstundensoll: 20 }]);
	});

	test("ein negatives Pflichtstundensoll und ein geleertes Pflichtfeld sperren das Speichern", async () => {
		const { bereich } = await registered();
		bereich.abschnittsdaten.setPending("pflichtstundensoll", -1);
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise[0]).toContain("Pflichtstundensoll:");
		bereich.abschnittsdaten.clearPending();
		expect(state.isPatchAllowed).toBe(true);
		bereich.abschnittsdaten.setPending("idEinsatzstatus", null);
		expect(state.isPatchAllowed).toBe(false);
	});

	describe("Kombinierte Validatoren", () => {

		test("beim Leeren des Rechtsverhältnisses erscheint am Feld und in den Hinweisen nur die ASD-Meldung", async () => {
			const { bereich } = await registered();
			bereich.abschnittsdaten.setPending("idRechtsverhaeltnis", null);
			expect([...bereich.abschnittsdaten.getFehler("idRechtsverhaeltnis")].map(f => f.getFehlermeldung())).toEqual(["Lehrer Rechtsverhältnis: Das Feld darf nicht leer sein."]);
			expect(state.isPatchAllowed).toBe(false);
			expect(state.patchHinweise).toEqual(["Rechtsverhältnis: Lehrer Rechtsverhältnis: Das Feld darf nicht leer sein."]);
		});

		test("beim Leeren der Beschäftigungsart erscheint am Feld und in den Hinweisen nur die ASD-Meldung", async () => {
			const { bereich } = await registered();
			bereich.abschnittsdaten.setPending("idBeschaeftigungsart", null);
			expect([...bereich.abschnittsdaten.getFehler("idBeschaeftigungsart")].map(f => f.getFehlermeldung())).toEqual(["Kein Wert im Feld 'beschaeftigungsart'."]);
			expect(state.isPatchAllowed).toBe(false);
			expect(state.patchHinweise).toEqual(["Beschäftigungsart: Kein Wert im Feld 'beschaeftigungsart'."]);
		});

		test("bei negativem Pflichtstundensoll erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", async () => {
			const { bereich } = await registered();
			bereich.abschnittsdaten.setPending("pflichtstundensoll", -1);
			expect([...bereich.abschnittsdaten.getFehler("pflichtstundensoll")].map(f => f.getFehlermeldung())).toEqual(["Unzulässiger Wert im Feld 'pflichtstundensoll'. Zulässig sind im Stundenmodell Werte im Bereich von 0,00 bis 41,00 Wochenstunden. Im Minutenmodell zwischen 0,00 und 1845,00 Minuten."]);
			expect(state.isPatchAllowed).toBe(false);
		});

	});

	test("die Beschäftigungsart wird im Abschnitt der Daten geprüft, nicht im aktuellen Abschnitt der Schule", async () => {
		aktuell.idSchuljahresabschnitt = 2;
		const { bereich } = await registered();
		const idBisSchuljahr2023 = LehrerBeschaeftigungsart.data().getLastEintragBySchluesselOrNull("ST")!.id;
		bereich.abschnittsdaten.setPending("idBeschaeftigungsart", idBisSchuljahr2023);
		expect([...bereich.abschnittsdaten.getFehler("idBeschaeftigungsart")].map(f => f.getFehlercode())).not.toContain("LPPB02");
	});

	test("das Rechtsverhältnis wird mit der ausstehenden Staatsangehörigkeit der Stammdaten geprüft, ohne das Speichern zu sperren", async () => {
		const { stammdaten, bereich } = await registered();
		const meldungen = () => [...bereich.abschnittsdaten.getFehler("idRechtsverhaeltnis")].map(f => f.getFehlermeldung() ?? "");
		bereich.abschnittsdaten.rechtsverhaeltnis.value = LehrerRechtsverhaeltnis.L.daten(SCHULJAHR);
		expect(meldungen().filter(m => m.includes("Staatsangehörigkeit"))).toEqual([]);
		stammdaten.model.setPending("idStaatsangehoerigkeit", idNationalitaet("USA"));
		expect(meldungen().filter(m => m.includes("Staatsangehörigkeit"))).toHaveLength(1);
		expect(state.isPatchAllowed).toBe(true);
		stammdaten.model.removePending("idStaatsangehoerigkeit");
		expect(meldungen().filter(m => m.includes("Staatsangehörigkeit"))).toEqual([]);
	});

	test("auch ohne eigene Änderung wird die ausstehende Staatsangehörigkeit geprüft, bis sie verworfen oder der Bereich abgemeldet wird", async () => {
		server.getLehrerPersonaldatenMultiple.mockImplementation(async (ids: Iterable<number>) => [...ids].map(id => {
			const daten = personaldaten(id);
			daten.abschnittsdaten.get(0).idRechtsverhaeltnis = LehrerRechtsverhaeltnis.L.daten(SCHULJAHR)!.id;
			return daten;
		}));
		const { stammdaten, bereich } = await registered();
		const idsBetroffen = () => bereich.abschnittsdaten.getFehlerDetails("idRechtsverhaeltnis")
			.filter(d => d.fehler.getFehlermeldung()?.includes("Staatsangehörigkeit") === true).flatMap(d => d.ids);
		expect(idsBetroffen()).toEqual([]);
		stammdaten.model.setPending("idStaatsangehoerigkeit", idNationalitaet("USA"));
		expect(idsBetroffen()).toEqual([1]);
		state.clearPending();
		expect(idsBetroffen()).toEqual([]);
		state.reset();
		const validate = vi.spyOn(bereich.abschnittsdaten, "validate");
		stammdaten.model.setPending("idStaatsangehoerigkeit", idNationalitaet("USA"));
		expect(validate).not.toHaveBeenCalled();
	});

	test("die Lehrämter werden bei Beamten auf Widerruf (LAA) je Lehrer geprüft", async () => {
		server.getLehrerPersonaldatenMultiple.mockImplementation(async (ids: Iterable<number>) => [...ids].map(id => {
			const daten = personaldaten(id);
			if (id === 1) {
				for (const lehramt of LehrerLehramt.values()) {
					daten.lehraemter.add(Object.assign(new LehrerLehramtEintrag(), { idKatalogLehramt: lehramt.daten(SCHULJAHR)?.id ?? -1 }));
				}
			}
			return daten;
		}));
		const { bereich } = await registered();
		bereich.abschnittsdaten.rechtsverhaeltnis.value = LehrerRechtsverhaeltnis.W.daten(SCHULJAHR);
		const details = bereich.abschnittsdaten.getFehlerDetails("idRechtsverhaeltnis").filter(d => d.fehler.getFehlermeldung()?.includes("muss das Lehramt") === true);
		expect(details.map(d => d.ids)).toEqual([[2]]);
		expect(bereich.abschnittsdaten.bezeichnung(2)).toBe("Nachname2, Vorname2");
	});

	describe("Schulinterne Funktionen", () => {

		/** Erzeugt eine Funktion */
		function funktion(id: number, idAbschnittsdaten: number, idFunktion: number): LehrerFunktion {
			return Object.assign(new LehrerFunktion(), { id, idAbschnittsdaten, idFunktion });
		}

		test("Ergänzen legt fehlende Abschnittsdaten an und übernimmt die neuen Funktionen", async () => {
			const { bereich } = await registered();
			server.createLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(21, 2)]);
			server.createLehrerFunktionen.mockResolvedValue([funktion(70, 10, 7), funktion(71, 21, 7)]);
			bereich.funktionen.add(7);
			expect(state.hasPending).toBe(true);
			await state.patchMultiple();
			expect(gesendet(server.createLehrerPersonalabschnittsdatenMultiple)).toEqual([{ idLehrer: 2, idSchuljahresabschnitt: 1 }]);
			expect(gesendet(server.createLehrerFunktionen)).toEqual([{ idAbschnittsdaten: 10, idFunktion: 7 }, { idAbschnittsdaten: 21, idFunktion: 7 }]);
			expect(bereich.funktionen.rows.map(row => [row.text, row.idsPresent])).toEqual([["Sammlung", [1, 2]]]);
			expect(state.hasPending).toBe(false);
		});

		test("werden gleichzeitig Beschäftigungsdaten geändert, so werden fehlende Abschnittsdaten nur einmal angelegt", async () => {
			const { bereich } = await registered();
			server.createLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(21, 2, { pflichtstundensoll: 20 })]);
			server.patchLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(10, 1, { pflichtstundensoll: 20 })]);
			server.createLehrerFunktionen.mockResolvedValue([]);
			bereich.abschnittsdaten.setPending("pflichtstundensoll", 20);
			bereich.funktionen.add(7);
			await state.patchMultiple();
			expect(server.createLehrerPersonalabschnittsdatenMultiple).toHaveBeenCalledOnce();
			expect(gesendet(server.createLehrerFunktionen)).toEqual([{ idAbschnittsdaten: 10, idFunktion: 7 }, { idAbschnittsdaten: 21, idFunktion: 7 }]);
		});

		test("Entfernen löscht die Funktion bei allen Lehrern, die sie haben", async () => {
			const { bereich } = await registered();
			bereich.mapDaten.get(1)!.abschnittsdaten.get(0).funktionen.add(funktion(70, 10, 7));
			bereich.funktionen.remove(7);
			await state.patchMultiple();
			expect(gesendet(server.deleteLehrerFunktionen)).toEqual([70]);
			expect(bereich.funktionen.rows).toEqual([]);
			expect(server.createLehrerPersonalabschnittsdatenMultiple).not.toHaveBeenCalled();
		});

	});

	describe.each([
		{ liste: "mehrleistungen", attr: "mehrleistung", api: "Mehrleistungen" },
		{ liste: "minderleistungen", attr: "minderleistung", api: "Minderleistungen" },
		{ liste: "anrechnungen", attr: "anrechnungen", api: "AllgemeineAnrechnungen" },
	] as const)("$liste", ({ liste, attr, api }) => {

		/** Erzeugt einen Eintrag mit Stunden */
		function stunden(id: number, idAbschnittsdaten: number, idGrund: number, anzahl: number): LehrerPersonalabschnittsdatenAnrechnungsstunden {
			return Object.assign(new LehrerPersonalabschnittsdatenAnrechnungsstunden(), { id, idAbschnittsdaten, idGrund, anzahl });
		}

		test("Ergänzen mit Stunden legt den Grund bei allen Lehrern an, auch ohne vorhandene Abschnittsdaten", async () => {
			const { bereich } = await registered();
			server.createLehrerPersonalabschnittsdatenMultiple.mockResolvedValue([abschnitt(21, 2)]);
			server[`addLehrerPersonalabschnittsdaten${api}`].mockResolvedValue([stunden(80, 10, 5, 1.5), stunden(81, 21, 5, 1.5)]);
			bereich[liste].add(5);
			expect(bereich[liste].getValue(5, "anzahl")).toBe(1);
			bereich[liste].setValue(5, "anzahl", 1.5);
			await state.patchMultiple();
			expect(gesendet(server[`addLehrerPersonalabschnittsdaten${api}`])).toEqual([
				{ idAbschnittsdaten: 10, idGrund: 5, anzahl: 1.5 }, { idAbschnittsdaten: 21, idGrund: 5, anzahl: 1.5 }]);
			expect(bereich[liste].rows.map(row => row.idsPresent)).toEqual([[1, 2]]);
		});

		test("Stunden ändern und Entfernen gelten für vorhandene Einträge", async () => {
			const { bereich } = await registered();
			const eintraege = bereich.mapDaten.get(1)!.abschnittsdaten.get(0)[attr];
			eintraege.add(stunden(80, 10, 5, 1));
			eintraege.add(stunden(81, 10, 6, 1));
			bereich[liste].setValue(5, "anzahl", 0);
			bereich[liste].remove(6);
			await state.patchMultiple();
			expect(gesendet(server[`patchLehrerPersonalabschnittsdaten${api}`])).toEqual([{ id: 80, anzahl: 0 }]);
			expect(gesendet(server[`deleteLehrerPersonalabschnittsdaten${api}`])).toEqual([81]);
			expect([...eintraege].map(e => [e.id, e.anzahl])).toEqual([[80, 0]]);
			expect(state.hasPending).toBe(false);
		});

		test.each([null, -1])("die Stundenzahl %o sperrt das Speichern", async anzahl => {
			const { bereich } = await registered();
			bereich[liste].add(5);
			bereich[liste].setValue(5, "anzahl", anzahl);
			expect(state.isPatchAllowed).toBe(false);
		});

	});

	test("die Stammschule wird mit Kürzel bzw. als eigene Schule angezeigt", async () => {
		const { bereich } = await registered();
		expect(bereich.abschnittsdaten.displayText("stammschulnummer", "654321")).toBe("ABC - 654321");
		expect(bereich.abschnittsdaten.displayText("stammschulnummer", "123456")).toBe("Eigene Schule - 123456");
	});

});
