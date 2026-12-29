import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { KlassenDatenModelProxy } from "~/components/klassen/modelproxy/KlassenDatenModelProxy";

/** Die Jahrgänge der Schule, der Statistik-Jahrgang wird gesetzt, sobald die Core-Types geladen sind */
const jahrgaenge = vi.hoisted((): { id: number, kuerzel: string, idJahrgangStatistik?: number }[] => [{ id: 5, kuerzel: "05" }, { id: 6, kuerzel: "06" }, { id: 7, kuerzel: "E3" }, { id: 8, kuerzel: "EF" }]);

/** Die Lehrkräfte der Schule, nur Lehrkraft 10 ist für die Statistik relevant */
const lehrer = vi.hoisted(() => [{ id: 10, istRelevantFuerStatistik: true }, { id: 11, istRelevantFuerStatistik: false }]);

/** Die Schulform der Schule, Standard ist das Gymnasium */
const schule = vi.hoisted(() => ({ schulform: null as Schulform | null }));

/** Gibt an, ob der ausgewählte Schuljahresabschnitt der aktuelle Abschnitt der Schule ist */
const abschnitt = vi.hoisted(() => ({ istAktuell: true }));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({
	useKlassenAuswahlState: () => ({
		jahrgaenge: { list: () => jahrgaenge, get: (id: number) => jahrgaenge.find(jahrgang => jahrgang.id === id) ?? null },
		fachklassen: { get: () => null },
		lehrer: { list: () => lehrer },
		get mitParallelitaet() {
			return ![Schulform.BK, Schulform.SB].includes(schule.schulform ?? Schulform.GY);
		},
	}),
}));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		get schulform() {
			return schule.schulform ?? Schulform.GY;
		},
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(123456, schule.schulform ?? Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));
vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({
		auswahl: { schuljahr: 2025 },
		istSchuljahresabschnittAktuell: () => abschnitt.istAktuell,
	}),
}));

describe("KlassenDatenModelProxy", () => {

	const patch = vi.fn();
	let klassen: KlassenListeEintrag[];
	let model: KlassenDatenModelProxy;

	/** Liefert die Fehlermeldungen aller Validatoren zum Kürzel, auch der nicht blockierenden ASD-Validatoren */
	function fehlermeldungenKuerzel(): (string | null)[] {
		return [...model.getFehler("kuerzel")].map(fehler => fehler.getFehlermeldung());
	}

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		jahrgaenge[0].idJahrgangStatistik = Jahrgaenge.JAHRGANG_05.daten(2025)!.id;
		jahrgaenge[3].idJahrgangStatistik = Jahrgaenge.EF.daten(2025)!.id;
	});

	beforeEach(() => {
		vi.resetAllMocks();
		abschnitt.istAktuell = true;
		schule.schulform = null;
		const klasse = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", parallelitaet: "A", idJahrgang: 5, idFachklasse: 100 });
		klassen = [
			Object.assign(new KlassenListeEintrag(), { id: 1, kuerzel: "05a" }),
			Object.assign(new KlassenListeEintrag(), { id: 2, kuerzel: "05b" }),
		];
		model = new KlassenDatenModelProxy(() => klasse, () => klassen, patch);
	});

	test("die eigene Klasse in der Klassenliste führt nicht zu einem doppelten Kürzel", () => {
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
		model.proxy.kuerzel = "05c";
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
	});

	test("ein Kürzel mit mehr als 15 Zeichen ist ein blockierender Fehler", () => {
		model.proxy.kuerzel = "a".repeat(16);
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		model.proxy.kuerzel = "a".repeat(15);
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(true);
	});

	describe("Kombinierte Validatoren", () => {

		test.each([
			{ kuerzel: "", message: "Kürzel der Klasse: Der eingetragene Wert darf nicht leer sein." },
			{ kuerzel: "05b", message: "Kürzel der Klasse: Das eingetragene Kürzel kommt mehrfach vor." },
		])("beim Kürzel '$kuerzel' erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ kuerzel, message }) => {
			model.proxy.kuerzel = kuerzel;
			expect(fehlermeldungenKuerzel()).toEqual([message]);
			expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		});

		test.each([
			{ kuerzel: "   ", message: "Bitte geben Sie einen Wert an." },
			{ kuerzel: "a".repeat(16), message: "Der Wert darf maximal 15 Zeichen lang sein." },
		])("beim Kürzel '$kuerzel' bleibt an einem Gymnasium die eigene Meldung stehen, das Speichern ist blockiert", ({ kuerzel, message }) => {
			model.proxy.kuerzel = kuerzel;
			expect(fehlermeldungenKuerzel()).toEqual([message]);
			expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		});

	});

	test("das Kürzel einer anderen Klasse in anderer Schreibweise ist zulässig, Groß- und Kleinschreibung wird unterschieden", () => {
		model.proxy.kuerzel = "05B";
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(true);
		expect(fehlermeldungenKuerzel()).not.toContain("Kürzel der Klasse: Das eingetragene Kürzel kommt mehrfach vor.");
	});

	test("eine ungültige Schulgliederung wird vom ASD-Validator gemeldet", () => {
		expect(model.getFehler("idSchulgliederung").isEmpty()).toBe(false);
		model.proxy.idSchulgliederung = Schulgliederung.getDefault(Schulform.GY)?.daten(2025)?.id ?? -1;
		expect(model.getFehler("idSchulgliederung").isEmpty()).toBe(true);
	});

	test("eine fehlende allgemeinbildende Organisationsform wird an einem Gymnasium vom ASD-Validator gemeldet", () => {
		expect(model.getFehler("idAllgemeinbildendOrganisationsform").isEmpty()).toBe(false);
		model.proxy.idAllgemeinbildendOrganisationsform = AllgemeinbildendOrganisationsformen.GANZTAG.daten(2025)?.id ?? null;
		expect(model.getFehler("idAllgemeinbildendOrganisationsform").isEmpty()).toBe(true);
	});

	test("die Organisationsformen der Berufs- und Weiterbildungskollegs werden an einem Gymnasium nicht geprüft", () => {
		expect(model.getFehler("idBerufsbildendOrganisationsform").isEmpty()).toBe(true);
		expect(model.getFehler("idWeiterbildungOrganisationsform").isEmpty()).toBe(true);
	});

	test("eine fehlende Klassenart wird an einem Gymnasium vom ASD-Validator gemeldet", () => {
		expect(model.getFehler("idKlassenart").isEmpty()).toBe(false);
		model.proxy.idKlassenart = Klassenart.getDefault(Schulform.GY)?.daten(2025)?.id ?? null;
		expect(model.getFehler("idKlassenart").isEmpty()).toBe(true);
	});

	test("die Auswahl --- entfernt die Parallelität", () => {
		patch.mockResolvedValue(true);
		model.parallelitaet.value = "---";
		expect(patch).toHaveBeenCalledExactlyOnceWith({ parallelitaet: null });
		expect(model.parallelitaet.value).toBe("---");
		model.parallelitaet.value = "B";
		expect(patch).toHaveBeenLastCalledWith({ parallelitaet: "B" });
	});

	test("eine abgelehnte Übernahme in die Lernabschnitte wird zurückgenommen, andere ausstehende Änderungen bleiben", async () => {
		patch.mockResolvedValue(false);
		model.proxy.beschreibung = "Neu";
		model.proxy.idJahrgang = 6;
		await vi.waitFor(() => expect(model.proxy.idJahrgang).toBe(5));
		model.proxy.idFachklasse = null;
		await vi.waitFor(() => expect(model.proxy.idFachklasse).toBe(100));
		model.proxy.istReformpaedagogik = true;
		await vi.waitFor(() => expect(model.proxy.istReformpaedagogik).toBe(false));
		model.proxy.pruefungsordnung = "GY/APO-SI05/5-10";
		await vi.waitFor(() => expect(model.proxy.pruefungsordnung).toBeNull());
		expect(model.pending).toEqual({ beschreibung: "Neu" });
	});

	test("ohne Jahrgang ist die Klasse jahrgangsübergreifend, dies steht auch zur Auswahl", () => {
		patch.mockResolvedValue(true);
		const jahrgangsuebergreifend = model.jahrgaenge.value.getFirst();
		expect([...model.jahrgaenge.value].map(jahrgang => jahrgang.kuerzel)).toEqual([null, "05", "06", "EF"]);
		expect(model.jahrgang.value?.id).toBe(5);
		model.jahrgang.value = jahrgangsuebergreifend;
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idJahrgang: null });
		expect(model.jahrgang.value).toBe(jahrgangsuebergreifend);
	});

	describe("Kombination aus Jahrgang und Parallelität", () => {

		beforeEach(() => {
			Object.assign(klassen[0], { idJahrgang: 5, parallelitaet: "A" });
			Object.assign(klassen[1], { idJahrgang: 5, parallelitaet: "B" });
		});

		test("die Kombination der eigenen Klasse in der Klassenliste wird nicht als doppelt gemeldet", () => {
			model.proxy.parallelitaet = "C";
			expect(model.getFehler("idJahrgang").isEmpty()).toBe(true);
			expect(model.getFehler("parallelitaet").isEmpty()).toBe(true);
		});

		test("die Kombination einer anderen Klasse wird beim Jahrgang und bei der Parallelität gemeldet", () => {
			model.proxy.parallelitaet = "B";
			expect(model.getFehler("idJahrgang").isEmpty()).toBe(false);
			expect(model.getFehler("parallelitaet").isEmpty()).toBe(false);
			expect(model.getBlockierendeFehler("parallelitaet").isEmpty()).toBe(true);
		});

		test("eine doppelte Kombination zweier anderer Klassen wird bei der eigenen Klasse nicht gemeldet", () => {
			klassen.push(Object.assign(new KlassenListeEintrag(), { id: 3, kuerzel: "05b2", idJahrgang: 5, parallelitaet: "B" }));
			model.proxy.parallelitaet = "C";
			expect(model.getFehler("idJahrgang").isEmpty()).toBe(true);
			expect(model.getFehler("parallelitaet").isEmpty()).toBe(true);
		});

		test("bei der Neuanlage wird die Kombination einer bestehenden Klasse gemeldet", () => {
			const neueKlasse = Object.assign(new KlassenDaten(), { idJahrgang: 5, parallelitaet: "C" });
			const modelNeu = new KlassenDatenModelProxy(() => neueKlasse, () => klassen);
			expect(modelNeu.getFehler("parallelitaet").isEmpty()).toBe(true);
			modelNeu.proxy.parallelitaet = "B";
			expect(modelNeu.getFehler("idJahrgang").isEmpty()).toBe(false);
			expect(modelNeu.getFehler("parallelitaet").isEmpty()).toBe(false);
		});

		test.each([Schulform.BK, Schulform.SB])("bei der Schulform %s wird die Kombination nicht geprüft, da es dort keine Parallelität gibt", (schulform) => {
			schule.schulform = schulform;
			const klasse = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", parallelitaet: "B", idJahrgang: 5 });
			const modelBK = new KlassenDatenModelProxy(() => klasse, () => klassen);
			expect(modelBK.getFehler("idJahrgang").isEmpty()).toBe(true);
			expect(modelBK.getFehler("parallelitaet").isEmpty()).toBe(true);
		});

		test("die Kombination einer anderen Klasse wird auch bei Änderung des Jahrgangs gemeldet", () => {
			Object.assign(klassen[1], { idJahrgang: 6, parallelitaet: "A" });
			model.proxy.idJahrgang = 6;
			expect(model.getFehler("idJahrgang").isEmpty()).toBe(false);
			expect(model.getFehler("parallelitaet").isEmpty()).toBe(false);
		});

	});

	describe("Klassenleitung", () => {

		/** Erzeugt das Model zu einer Klasse mit den angegebenen Klassenleitungen */
		function createModel(...idsLehrer: number[]): KlassenDatenModelProxy {
			const klasse = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", idJahrgang: 5, klassenLeitungen: ArrayList.of(...idsLehrer) });
			return new KlassenDatenModelProxy(() => klasse, () => klassen, patch);
		}

		test("ohne Klassenleitung wird ein Fehler gemeldet", () => {
			expect(model.getFehler("klassenLeitungen").isEmpty()).toBe(false);
		});

		test("mit einer statistikrelevanten Lehrkraft als Klassenleitung wird kein Fehler gemeldet", () => {
			expect(createModel(10).getFehler("klassenLeitungen").isEmpty()).toBe(true);
		});

		test("eine Lehrkraft, die für die Statistik nicht relevant ist, wird gemeldet", () => {
			expect(createModel(10, 11).getFehler("klassenLeitungen").isEmpty()).toBe(false);
		});

		test("eine unbekannte Lehrkraft wird gemeldet", () => {
			expect(createModel(10, 99).getFehler("klassenLeitungen").isEmpty()).toBe(false);
		});

		test("außerhalb des aktuellen Schuljahresabschnitts wird die Statistikrelevanz der Lehrkraft nicht geprüft", () => {
			abschnitt.istAktuell = false;
			expect(createModel(10, 11).getFehler("klassenLeitungen").isEmpty()).toBe(true);
		});

		test("die Fehler einer einzelnen Klassenleitung werden nur zu unzulässigen Lehrkräften gemeldet", () => {
			const model = createModel(10, 11, 99);
			expect(model.getFehlerKlassenleitung(10).isEmpty()).toBe(true);
			expect(model.getFehlerKlassenleitung(11).isEmpty()).toBe(false);
			expect(model.getFehlerKlassenleitung(99).isEmpty()).toBe(false);
		});

		test("außerhalb des aktuellen Schuljahresabschnitts wird zu einer einzelnen Klassenleitung kein Fehler gemeldet", () => {
			abschnitt.istAktuell = false;
			expect(createModel(11).getFehlerKlassenleitung(11).isEmpty()).toBe(true);
		});

		test("eine Änderung der Klassenleitungen wird geprüft und gepatcht", () => {
			patch.mockResolvedValue(true);
			const klassenLeitungen = ArrayList.of(10);
			model.proxy.klassenLeitungen = klassenLeitungen;
			expect(model.getFehler("klassenLeitungen").isEmpty()).toBe(true);
			expect(patch).toHaveBeenCalledExactlyOnceWith({ klassenLeitungen });
		});

		test("fehlerhafte Klassenleitungen werden trotzdem gepatcht", () => {
			patch.mockResolvedValue(true);
			const klassenLeitungen = ArrayList.of(11);
			model.proxy.klassenLeitungen = klassenLeitungen;
			expect(model.getFehler("klassenLeitungen").isEmpty()).toBe(false);
			expect(model.getBlockierendeFehler("klassenLeitungen").isEmpty()).toBe(true);
			expect(patch).toHaveBeenCalledExactlyOnceWith({ klassenLeitungen });
		});

	});

	describe("Prüfungsordnung", () => {

		function createModel(pruefungsordnung: string | null): KlassenDatenModelProxy {
			const klasse = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", idJahrgang: 5, pruefungsordnung,
				idSchulgliederung: Schulgliederung.getDefault(Schulform.GY)!.daten(2025)!.id });
			return new KlassenDatenModelProxy(() => klasse, () => [], patch);
		}

		test("die Auswahl enthält die zulässigen Kürzel zu Schulform, Gliederung und Jahrgang der Klasse", () => {
			const auswahl = createModel(null).pruefungsordnungen.value;
			expect(auswahl).toContain("GY/APO-SI05/5-10");
			expect(auswahl).not.toContain("GE/APO-SI20/5-10");
		});

		test("ein unzulässiger Bestandswert bleibt in der Auswahl und wird als fehlerhaft markiert, ein zulässiger nicht", () => {
			const unzulaessig = createModel("GE/APO-SI20/5-10");
			expect(unzulaessig.pruefungsordnungen.value).toContain("GE/APO-SI20/5-10");
			expect(unzulaessig.getFehler("pruefungsordnung").isEmpty()).toBe(false);
			expect(createModel("GY/APO-SI05/5-10").getFehler("pruefungsordnung").isEmpty()).toBe(true);
		});

		test("eine unzulässige Prüfungsordnung ist blockierend und wird nicht gepatcht", () => {
			patch.mockResolvedValue(true);
			const model = createModel("GY/APO-SI05/5-10");
			model.proxy.pruefungsordnung = "GE/APO-SI20/5-10";
			expect(model.getBlockierendeFehler("pruefungsordnung").isEmpty()).toBe(false);
			expect(model.hatBlockierendeFehler()).toBe(true);
			expect(patch).not.toHaveBeenCalled();
		});

		test("ein unzulässiger Bestandswert blockiert den Patch anderer Attribute nicht", () => {
			patch.mockResolvedValue(true);
			const model = createModel("GE/APO-SI20/5-10");
			model.proxy.idJahrgang = 6;
			expect(model.getBlockierendeFehler("pruefungsordnung").isEmpty()).toBe(false);
			expect(model.getBlockierendeFehler("idJahrgang").isEmpty()).toBe(true);
			expect(patch).toHaveBeenCalledExactlyOnceWith({ idJahrgang: 6 });
		});

		test("nach einer Änderung des Jahrgangs wird die Prüfungsordnung erneut geprüft", () => {
			const model = createModel("GY/APO-SI05/5-10");
			expect(model.getFehler("pruefungsordnung").isEmpty()).toBe(true);
			model.proxy.idJahrgang = 8;
			expect(model.getFehler("pruefungsordnung").isEmpty()).toBe(false);
			model.proxy.idJahrgang = 5;
			expect(model.getFehler("pruefungsordnung").isEmpty()).toBe(true);
		});

		test("die Anzeige ergänzt das Kürzel um den Text des Core-Types", () => {
			expect(createModel(null).getPruefungsordnungText("GY/APO-SI05/5-10")).toMatch(/^GY\/APO-SI05\/5-10 \(.+\)$/u);
		});

	});

	test("die Werte der Kataloge sind Einträge, ohne gültige ID ist nichts ausgewählt", () => {
		expect(model.schulgliederung.value).toBeNull();
		expect(model.klassenart.value).toBeNull();
		expect(model.teilstandort.value).toBeNull();
		const eintrag = AllgemeinbildendOrganisationsformen.GANZTAG.daten(2025);
		model.organisationsformAllgemeinbildend.value = eintrag;
		expect(model.proxy.idAllgemeinbildendOrganisationsform).toBe(eintrag?.id);
		expect(model.organisationsformAllgemeinbildend.value).toBe(eintrag);
	});

});
