import { afterEach, beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { shallowRef, triggerRef } from "vue";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerLernabschnittAllgemeinModelProxy } from "~/components/schueler/lernabschnitte/allgemein/modelproxy/SchuelerLernabschnittAllgemeinModelProxy";

/** Die Schulform der Schule, Standard ist das Gymnasium */
const schule = vi.hoisted(() => ({ schulform: null as Schulform | null }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		get schulform() {
			return schule.schulform ?? Schulform.GY;
		},
		abschnitt: { schuljahr: 2025 },
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(123456, schule.schulform ?? Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ getOrNull: () => null }) }));

describe("SchuelerLernabschnittAllgemeinModelProxy", () => {

	/** Die Meldung des ASD-Validators KK20 */
	const MELDUNG_PROFILKLASSE = "Klassenart der Klasse: In der vorliegenden Klasse ist mindestens ein(e) Schüler(in) mit der Klassenart "
		+ "'Profilklasse' vorhanden. In den Daten zu dieser Klasse findet sich jedoch kein entsprechender Eintrag zur Profilklasse.";

	let idProfilklasse: number;
	let idRegelklasse: number;
	let klassen: KlassenDaten[];
	let model: SchuelerLernabschnittAllgemeinModelProxy;

	/** Liefert die Fehlermeldungen aller Validatoren zur Klassenart, auch der nicht blockierenden ASD-Validatoren */
	function fehlermeldungenKlassenart(): (string | null)[] {
		return [...model.getFehler("idKlassenart")].map(fehler => fehler.getFehlermeldung());
	}

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		idProfilklasse = Klassenart.PK.daten(2025)!.id;
		idRegelklasse = Klassenart.RK.daten(2025)!.id;
	});

	beforeEach(() => {
		schule.schulform = null;
		klassen = [
			Object.assign(new KlassenDaten(), { id: 1, kuerzel: "EFa", idKlassenart: idRegelklasse }),
			Object.assign(new KlassenDaten(), { id: 2, kuerzel: "EFp", idKlassenart: idProfilklasse }),
		];
		const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, klassenID: 1, idKlassenart: idRegelklasse });
		model = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => klassen, () => [], () => [], () => []);
	});

	test("eine Regelklasse beim Schüler wird in einer Regelklasse nicht gemeldet", () => {
		expect(fehlermeldungenKlassenart()).not.toContain(MELDUNG_PROFILKLASSE);
	});

	test("eine Profilklasse beim Schüler wird gemeldet, wenn die Klasse keine Profilklasse ist", () => {
		model.proxy.idKlassenart = idProfilklasse;
		expect(fehlermeldungenKlassenart()).toContain(MELDUNG_PROFILKLASSE);
		expect(model.getBlockierendeFehler("idKlassenart").isEmpty()).toBe(true);
	});

	test("eine Profilklasse beim Schüler wird nach dem Wechsel in eine Profilklasse nicht mehr gemeldet", () => {
		model.proxy.idKlassenart = idProfilklasse;
		model.proxy.klassenID = 2;
		expect(fehlermeldungenKlassenart()).not.toContain(MELDUNG_PROFILKLASSE);
	});

	test("eine Profilklasse beim Schüler wird ohne zugeordnete Klasse nicht gemeldet", () => {
		model.proxy.idKlassenart = idProfilklasse;
		model.proxy.klassenID = null;
		expect(fehlermeldungenKlassenart()).not.toContain(MELDUNG_PROFILKLASSE);
	});

	describe("Prüfungsordnung", () => {

		function createModel(pruefungsOrdnung: string | null, patch?: (data: Partial<SchuelerLernabschnittsdaten>) => Promise<boolean>): SchuelerLernabschnittAllgemeinModelProxy {
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, pruefungsOrdnung });
			return new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => [], patch);
		}

		test("ohne Prüfungsordnung wird kein Fehler gemeldet", () => {
			expect([...createModel(null).getFehler("pruefungsOrdnung")]).toEqual([]);
		});

		test("ohne Prüfungsordnung enthält die Auswahl keinen leeren Eintrag", () => {
			expect(createModel(null).pruefungsordnungen.value).not.toContain(null);
		});

		test("die Prüfungsordnung kann entfernt werden und wird mit null gespeichert", async () => {
			const patch = vi.fn().mockResolvedValue(true);
			const m = createModel("GY/APO-SI05/5-10", patch);

			m.proxy.pruefungsOrdnung = null;
			await new Promise(resolve => setTimeout(resolve));

			expect(patch).toHaveBeenCalledWith({ pruefungsOrdnung: null });
			expect([...m.getFehler("pruefungsOrdnung")]).toEqual([]);
		});

	});

	describe("Fachklasse", () => {

		test("zur Auswahl stehen die sichtbaren Fachklassen der Schulgliederung, eine gesetzte bleibt auch unpassend erhalten", () => {
			const idA01 = Schulgliederung.A01.daten(2025)!.id;
			const idA02 = Schulgliederung.A02.daten(2025)!.id;
			const fachklassen = [
				Object.assign(new FachklasseEintrag(), { id: 1, kuerzel: "A1", idSchulgliederung: idA01, istSichtbar: true }),
				Object.assign(new FachklasseEintrag(), { id: 2, kuerzel: "A2", idSchulgliederung: idA01, istSichtbar: false }),
				Object.assign(new FachklasseEintrag(), { id: 3, kuerzel: "B1", idSchulgliederung: idA02, istSichtbar: true }),
				Object.assign(new FachklasseEintrag(), { id: 4, kuerzel: "B2", idSchulgliederung: idA02, istSichtbar: false }),
			];
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, idSchulgliederung: idA01, fachklasseID: 4 });
			const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => fachklassen);

			expect([...proxy.selectableFachklassen.value].map(f => f.id)).toEqual([1, 4]);
			expect(proxy.fachklasse.value?.id).toBe(4);
		});

		describe("ASD-Prüfung der Fachklasse (SLB)", () => {

			/** Liefert die Fehlermeldungen zur Fachklasse */
			function fehlermeldungenFachklasse(proxy: SchuelerLernabschnittAllgemeinModelProxy): (string | null)[] {
				return [...proxy.getFehler("fachklasseID")].map(fehler => fehler.getFehlermeldung());
			}

			function createProxy(fachklasseID: number | null, fachklassen: FachklasseEintrag[], idFachklasseStatistik: number | null = null): SchuelerLernabschnittAllgemeinModelProxy {
				const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, schuljahresabschnitt: 1, fachklasseID, idFachklasseStatistik });
				return new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => fachklassen);
			}

			afterEach(() => {
				schule.schulform = null;
			});

			test("am Berufskolleg wird eine fehlende Fachklasse gemeldet, eine gültige nicht", () => {
				schule.schulform = Schulform.BK;
				const idStatistik = [...Fachklasse.data().getWerte()].find(f => f.daten(2025) !== null)!.daten(2025)!.id;
				const fachklasse = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: idStatistik, istSichtbar: true });

				expect(fehlermeldungenFachklasse(createProxy(null, [fachklasse]))).toContain("Fachklasse des Schülers: Das Feld  'Fachklasse' darf nicht leer sein.");
				expect(fehlermeldungenFachklasse(createProxy(5, [fachklasse], idStatistik))).toEqual([]);
			});

			test("an einer Fachklasse ohne gültige statistische Fachklasse wird dies gemeldet", () => {
				schule.schulform = Schulform.BK;
				const fachklasse = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: -12345, istSichtbar: true });

				expect(fehlermeldungenFachklasse(createProxy(5, [fachklasse], -12345))).toContain("Fachklasse des Schülers: Das Feld 'Fachklasse' muss zulässig sein.");
			});

			test("eine inzwischen abgelaufene Fachklasse wird in einem Lernabschnitt, in dessen Schuljahr sie gültig ist, nicht gemeldet", () => {
				schule.schulform = Schulform.BK;
				// Der Katalog der Schule kennt für das aktuelle Schuljahr keine statistische Fachklasse mehr, der Lernabschnitt aus 2025 schon
				const abgelaufen = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: null, istSichtbar: true });
				const idStatistik = Fachklasse.data().getWertByBezeichner("fk10_11700").daten(2025)!.id;

				expect(fehlermeldungenFachklasse(createProxy(5, [abgelaufen], idStatistik))).toEqual([]);
			});

			test("nach dem Wechsel auf eine abgelaufene Fachklasse wird mit dem vom Server nachgeladenen Wert erneut geprüft", async () => {
				schule.schulform = Schulform.BK;
				const abgelaufen = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: null, istSichtbar: true });
				const idStatistik = Fachklasse.data().getWertByBezeichner("fk10_11700").daten(2025)!.id;
				const daten = shallowRef(Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, schuljahresabschnitt: 1 }));
				const patch = async (data: Partial<SchuelerLernabschnittsdaten>): Promise<boolean> => {
					await new Promise(resolve => setTimeout(resolve));
					Object.assign(daten.value, data, { idFachklasseStatistik: idStatistik });
					triggerRef(daten);
					return true;
				};
				const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => daten.value, () => [], () => [], () => [], () => [], () => [abgelaufen], patch);
				expect(fehlermeldungenFachklasse(proxy)).toHaveLength(1);

				proxy.fachklasse.value = abgelaufen;

				await vi.waitFor(() => expect(daten.value.fachklasseID).toBe(5));
				await vi.waitFor(() => expect(fehlermeldungenFachklasse(proxy)).toEqual([]));
			});

			test("am Gymnasium wird eine fehlende Fachklasse nicht gemeldet", () => {
				expect(fehlermeldungenFachklasse(createProxy(null, []))).toEqual([]);
			});

		});

		test("die Auswahl der Prüfungsordnung richtet sich sofort nach der gewählten Fachklasse, nicht erst nach dem Speichern", () => {
			schule.schulform = Schulform.BK;
			const idStatistik = [...Fachklasse.data().getWerte()].find(f => f.daten(2025)?.ebene1 === "Agrarwirtschaft")!.daten(2025)!.id;
			const fachklasse = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: idStatistik, istSichtbar: true });
			const idE01 = Schulgliederung.E01.daten(2025)!.id;
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, schuljahresabschnitt: 1, idSchulgliederung: idE01 });
			const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => [fachklasse]);
			expect(proxy.pruefungsordnungen.value).not.toContain("APO-BK-15/E-Agrar-2");

			proxy.fachklasse.value = fachklasse;

			expect(proxy.pruefungsordnungen.value).toContain("APO-BK-15/E-Agrar-2");
		});

		test("die Auswahl der Prüfungsordnung richtet sich bei unveränderter Fachklasse nach der statistischen Fachklasse des Lernabschnitts", () => {
			schule.schulform = Schulform.BK;
			const idFachklasseStatistik = [...Fachklasse.data().getWerte()].find(f => f.daten(2025)?.ebene1 === "Agrarwirtschaft")!.daten(2025)!.id;
			const abgelaufen = Object.assign(new FachklasseEintrag(), { id: 5, idFachklasse: null, istSichtbar: true });
			const idSchulgliederung = Schulgliederung.E01.daten(2025)!.id;
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, schuljahresabschnitt: 1, idSchulgliederung, fachklasseID: 5, idFachklasseStatistik });
			const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => [abgelaufen]);

			expect(proxy.pruefungsordnungen.value).toContain("APO-BK-15/E-Agrar-2");
		});

		test("eine gewählte Fachklasse wird sofort gespeichert", async () => {
			const fachklasse = Object.assign(new FachklasseEintrag(), { id: 5, kuerzel: "FK", istSichtbar: true });
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1 });
			const patch = vi.fn().mockResolvedValue(true);
			const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], () => [fachklasse], patch);

			proxy.fachklasse.value = fachklasse;
			await new Promise(resolve => setTimeout(resolve));

			expect(patch).toHaveBeenCalledWith({ fachklasseID: 5 });
		});

		test("beim Wechsel in eine Klasse mit Fachklasse wird deren Fachklasse mit gespeichert, ohne Fachklasse bleibt die bisherige", async () => {
			const klasseMit = Object.assign(new KlassenDaten(), { id: 1, kuerzel: "BK1", idFachklasse: 5 });
			const klasseOhne = Object.assign(new KlassenDaten(), { id: 2, kuerzel: "BK2", idFachklasse: null });
			const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, klassenID: null, fachklasseID: 3 });
			const patch = vi.fn().mockResolvedValue(true);
			const proxy = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [klasseMit, klasseOhne], () => [], () => [], () => [], patch);

			proxy.klasse.value = klasseMit;
			await new Promise(resolve => setTimeout(resolve));
			expect(patch).toHaveBeenLastCalledWith({ klassenID: 1, fachklasseID: 5 });

			proxy.klasse.value = klasseOhne;
			await new Promise(resolve => setTimeout(resolve));
			expect(patch).toHaveBeenLastCalledWith({ klassenID: 2 });
		});

		describe("Klassenwechsel, der wegen eines unpassenden Jahrgangs gesperrt ist", () => {

			/** Klasse 1 gehört zu Jahrgang 1 und hat keine Fachklasse, Klasse 2 zu Jahrgang 2 mit Fachklasse 5, Klasse 3 zu Jahrgang 1 mit Fachklasse 6 */
			const klassenBK = [
				Object.assign(new KlassenDaten(), { id: 1, idJahrgang: 1, idFachklasse: null }),
				Object.assign(new KlassenDaten(), { id: 2, idJahrgang: 2, idFachklasse: 5 }),
				Object.assign(new KlassenDaten(), { id: 3, idJahrgang: 1, idFachklasse: 6 }),
			];
			const jahrgaenge = [
				Object.assign(new JahrgangsDaten(), { id: 1, idJahrgangStatistik: 1 }),
				Object.assign(new JahrgangsDaten(), { id: 2, idJahrgangStatistik: 2 }),
			];
			const fachklassen = [3, 5, 6].map(id => Object.assign(new FachklasseEintrag(), { id, istSichtbar: true }));

			let lernabschnitt: SchuelerLernabschnittsdaten;
			let patches: Partial<SchuelerLernabschnittsdaten>[];

			function createProxy(klassenID: number): SchuelerLernabschnittAllgemeinModelProxy {
				patches = [];
				lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, klassenID, jahrgangID: 1, fachklasseID: 3 });
				const patch = async (data: Partial<SchuelerLernabschnittsdaten>): Promise<boolean> => {
					patches.push(data);
					Object.assign(lernabschnitt, data);
					return true;
				};
				return new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => klassenBK, () => jahrgaenge, () => [], () => fachklassen, patch);
			}

			async function waehleKlasse(proxy: SchuelerLernabschnittAllgemeinModelProxy, klasse: KlassenDaten): Promise<void> {
				proxy.klasse.value = klasse;
				await new Promise(resolve => setTimeout(resolve));
			}

			test("die Fachklasse wird nicht ohne die Klasse gespeichert, sondern gemeinsam nach der Korrektur des Jahrgangs", async () => {
				const proxy = createProxy(1);

				await waehleKlasse(proxy, klassenBK[1]);
				expect(patches).toEqual([]);

				proxy.jahrgang.value = jahrgaenge[1];
				await new Promise(resolve => setTimeout(resolve));
				expect(patches).toEqual([{ klassenID: 2, fachklasseID: 5, jahrgangID: 2 }]);
			});

			test("beim Zurückwechseln auf die gespeicherte Klasse bleibt die gespeicherte Fachklasse erhalten", async () => {
				for (const klasse of [klassenBK[0], klassenBK[2]]) {
					const proxy = createProxy(klasse.id);

					await waehleKlasse(proxy, klassenBK[1]);
					await waehleKlasse(proxy, klasse);

					expect(lernabschnitt.klassenID).toBe(klasse.id);
					expect(lernabschnitt.fachklasseID).toBe(3);
					expect(proxy.fachklasse.value?.id).toBe(3);
				}
			});

			test("eine währenddessen selbst gewählte Fachklasse bleibt beim Zurückwechseln erhalten", async () => {
				const proxy = createProxy(1);

				await waehleKlasse(proxy, klassenBK[1]);
				proxy.fachklasse.value = fachklassen[2];
				await waehleKlasse(proxy, klassenBK[0]);

				expect(lernabschnitt.klassenID).toBe(1);
				expect(lernabschnitt.fachklasseID).toBe(6);
			});

			test("passen Klasse und Jahrgang schon im gespeicherten Lernabschnitt nicht zusammen, so kann die Fachklasse dennoch geändert werden", async () => {
				const proxy = createProxy(2);

				proxy.fachklasse.value = fachklassen[2];
				await new Promise(resolve => setTimeout(resolve));

				expect(patches).toEqual([{ fachklasseID: 6 }]);
			});

		});

	});

});
