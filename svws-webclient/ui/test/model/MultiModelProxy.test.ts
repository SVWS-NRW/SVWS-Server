import { describe, expect, test, vi } from "vitest";
import { nextTick, ref } from "vue";

import { Validator } from "@core/asd/validate/Validator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import type { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import type { List } from "@core/java/util/List";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

interface TestModel {
	id: number;
	name: string | null;
	aktiv: boolean;
	datum: string | null;
}

function model(id: number, name: string | null, aktiv = false, datum: string | null = null): TestModel {
	return { id, name, aktiv, datum };
}

/** Erzeugt einen Proxy auf einer reaktiven Datenmenge; der Patch ist ein Mock, der standardmäßig erfolgreich ist */
function createProxy(daten: TestModel[], patch: (partials: List<Partial<TestModel>>) => Promise<void> = vi.fn(async () => undefined)) {
	const data = ref<TestModel[]>(daten);
	const proxy = new MultiModelProxy<TestModel>({ data: () => data.value, getId: m => m.id, patchMultiple: patch });
	return { data, proxy, patch };
}

describe("MultiModelProxy Testsuite", () => {

	describe("Initialisierung", () => {
		test("ohne Änderungen gibt es kein Pending und keine Partials", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B")]);
			expect(proxy.hasPending).toBe(false);
			expect(proxy.isPending("name")).toBe(false);
			expect(proxy.pending).toEqual({});
			expect([...proxy.partials()]).toEqual([]);
		});
	});

	describe("Häufigkeitsverteilung der aktuellen Werte", () => {
		test("liefert je Wert die Anzahl der Datensätze in der Reihenfolge des ersten Auftretens", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B"), model(3, "A")]);
			expect([...proxy.valueCounts("name")]).toEqual([["A", 2], ["B", 1]]);
		});

		test("fehlende Werte (null) werden unter null gezählt", () => {
			const { proxy } = createProxy([model(1, null), model(2, "B"), model(3, null)]);
			expect(proxy.valueCounts("name").get(null)).toBe(2);
			expect(proxy.valueCounts("name").get("B")).toBe(1);
		});

		test("bei leerer Datenmenge ist die Verteilung leer", () => {
			const { proxy } = createProxy([]);
			expect(proxy.valueCounts("name").size).toBe(0);
		});

		test("die Gesamtzahl der Datensätze steht zur Verfügung", () => {
			expect(createProxy([model(1, "A"), model(2, "B")]).proxy.count).toBe(2);
			expect(createProxy([]).proxy.count).toBe(0);
		});

		test("das Pending verändert die Verteilung der aktuellen Werte nicht", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B")]);
			proxy.setPending("name", "X");
			expect([...proxy.valueCounts("name")]).toEqual([["A", 1], ["B", 1]]);
		});
	});

	describe("Pending setzen und entfernen", () => {
		test("setPending setzt hasPending, isPending und den Wert für das Feld", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B")]);
			proxy.setPending("name", "X");
			expect(proxy.hasPending).toBe(true);
			expect(proxy.isPending("name")).toBe(true);
			expect(proxy.isPending("datum")).toBe(false);
			expect(proxy.pending).toEqual({ name: "X" });
		});

		test("ein Pending-Wert null zählt als Pending (Wert leeren)", () => {
			const { proxy } = createProxy([model(1, "A")]);
			proxy.setPending("name", null);
			expect(proxy.hasPending).toBe(true);
			expect(proxy.isPending("name")).toBe(true);
			expect(proxy.pending.name).toBeNull();
		});

		test("removePending nimmt nur das eine Feld zurück", () => {
			const { proxy } = createProxy([model(1, "A")]);
			proxy.setPending("name", "X");
			proxy.setPending("aktiv", true);
			proxy.removePending("name");
			expect(proxy.isPending("name")).toBe(false);
			expect(proxy.isPending("aktiv")).toBe(true);
			expect(proxy.hasPending).toBe(true);
			proxy.removePending("aktiv");
			expect(proxy.hasPending).toBe(false);
		});

		test("removePending auf einem Feld ohne Pending ändert nichts", () => {
			const { proxy } = createProxy([model(1, "A")]);
			proxy.removePending("name");
			expect(proxy.hasPending).toBe(false);
		});

		test("clearPending verwirft alles Pending", () => {
			const { proxy } = createProxy([model(1, "A")]);
			proxy.setPending("name", "X");
			proxy.setPending("aktiv", true);
			proxy.clearPending();
			expect(proxy.hasPending).toBe(false);
			expect(proxy.pending).toEqual({});
			expect([...proxy.partials()]).toEqual([]);
		});
	});

	describe("Partials je Datensatz", () => {
		test("je Datensatz entsteht ein Teilobjekt mit ID und den Pending-Werten", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B")]);
			proxy.setPending("name", "X");
			proxy.setPending("aktiv", true);
			expect([...proxy.partials()]).toEqual([{ id: 1, name: "X", aktiv: true }, { id: 2, name: "X", aktiv: true }]);
		});

		test("ein Pending-Wert null erscheint als null im Teilobjekt", () => {
			const { proxy } = createProxy([model(1, "A")]);
			proxy.setPending("name", null);
			expect([...proxy.partials()]).toEqual([{ id: 1, name: null }]);
		});
	});

	describe("Patch", () => {
		test("patchMultiple übergibt die Partials, leert danach das Pending", async () => {
			const { proxy, patch } = createProxy([model(1, "A"), model(2, "B")]);
			proxy.setPending("name", "X");
			await expect(proxy.patchMultiple()).resolves.toBeUndefined();
			expect(patch).toHaveBeenCalledTimes(1);
			expect([...(patch as ReturnType<typeof vi.fn>).mock.calls[0][0]]).toEqual([{ id: 1, name: "X" }, { id: 2, name: "X" }]);
			expect(proxy.hasPending).toBe(false);
		});

		test("ohne Pending wird nichts gepatcht", async () => {
			const { proxy, patch } = createProxy([model(1, "A")]);
			await expect(proxy.patchMultiple()).resolves.toBeUndefined();
			expect(patch).not.toHaveBeenCalled();
		});

		test("wirft der Patch, bleibt das Pending erhalten und der Fehler wird weitergegeben", async () => {
			const fehler = new Error("Server nicht erreichbar");
			const { proxy } = createProxy([model(1, "A")], vi.fn(() => Promise.reject(fehler)));
			proxy.setPending("name", "X");
			await expect(proxy.patchMultiple()).rejects.toBe(fehler);
			expect(proxy.hasPending).toBe(true);
			expect(proxy.pending).toEqual({ name: "X" });
		});
	});

	describe("Anzeige-Mapper", () => {
		test("displayText nutzt den konfigurierten Mapper, sonst den Rohwert", () => {
			const data = ref([model(1, "A")]);
			const proxy = new MultiModelProxy<TestModel>({
				data: () => data.value, getId: m => m.id, patchMultiple: async () => undefined,
				displayMappers: new Map([["aktiv", (v: boolean) => v ? "Ja" : "Nein"]]),
			});
			expect(proxy.displayText("aktiv", true)).toBe("Ja");
			expect(proxy.displayText("aktiv", false)).toBe("Nein");
			expect(proxy.displayText("name", "A")).toBe("A");
		});

		test("nullText nutzt den konfigurierten Text für fehlende Werte, sonst den Standard", () => {
			const proxy = new MultiModelProxy<TestModel>({
				data: () => [model(1, "A")], getId: m => m.id, patchMultiple: async () => undefined,
				nullTexts: new Map([["name", "Ohne Namen"]]),
			});
			expect(proxy.nullText("name")).toBe("Ohne Namen");
			expect(proxy.nullText("aktiv")).toBe("Keine Daten");
		});

		test("pendingSummary beschreibt die ausstehenden Änderungen mit Bezeichnung und aufbereitetem Wert", () => {
			const proxy = new MultiModelProxy<TestModel>({
				data: () => [model(1, "A")], getId: m => m.id, patchMultiple: async () => undefined,
				displayMappers: new Map([["aktiv", MultiModelProxy.booleanDisplayMapper]]),
				nullTexts: new Map([["datum", "Ohne Datum"]]),
				attributBezeichnungen: new Map([["aktiv", "Ist aktiv"], ["datum", "Datum"]]),
			});
			expect(proxy.pendingSummary).toEqual([]);
			proxy.setPending("aktiv", false);
			proxy.setPending("datum", null);
			proxy.setPending("name", "B");
			expect(proxy.pendingSummary).toEqual(["Ist aktiv: Nein", "Datum: Ohne Datum", "name: B"]);
		});
	});

	describe("vordefinierte Anzeige-Mapper", () => {

		test("booleanDisplayMapper liefert Ja und Nein", () => {
			expect(MultiModelProxy.booleanDisplayMapper(true)).toBe("Ja");
			expect(MultiModelProxy.booleanDisplayMapper(false)).toBe("Nein");
		});

		test("dateDisplayMapper formatiert ein ISO-Datum deutsch", () => {
			expect(MultiModelProxy.dateDisplayMapper("2024-03-05")).toBe("05.03.2024");
		});

	});

	describe("attribute (computed für die Bindung in der UI)", () => {
		test("ohne Pending liefert es den Default, danach den (gemappten) Pending-Wert", () => {
			const { proxy } = createProxy([model(1, "A")]);
			const roh = proxy.attribute({ attr: "datum", defaultValue: null });
			const gemappt = proxy.attribute({ attr: "name", defaultValue: "-", fromPending: (v: string | null) => `<${v}>`, toPending: v => v.toUpperCase() });
			expect(roh.value).toBeNull();
			expect(gemappt.value).toBe("-");
			roh.value = "2022-05-05";
			gemappt.value = "abc";
			expect(roh.value).toBe("2022-05-05");
			expect(proxy.pending).toEqual({ datum: "2022-05-05", name: "ABC" });
			expect(gemappt.value).toBe("<ABC>");
		});

		test("das Setzen ist ein Pending für die gesamte Auswahl", () => {
			const { proxy } = createProxy([model(1, "A"), model(2, "B")]);
			proxy.attribute({ attr: "aktiv", defaultValue: false }).value = true;
			expect([...proxy.partials()]).toEqual([{ id: 1, aktiv: true }, { id: 2, aktiv: true }]);
		});

		test.each([null, ""])("mit emptyRemovesPending nimmt ein leerer Wert (%o) die ausstehende Änderung zurück", leer => {
			const { proxy } = createProxy([model(1, "A")]);
			const name = proxy.attribute<"name", string | null>({ attr: "name", defaultValue: null, emptyRemovesPending: true });
			name.value = leer;
			expect(proxy.hasPending).toBe(false);
			name.value = "X";
			expect(proxy.pending).toEqual({ name: "X" });
			name.value = leer;
			expect(proxy.hasPending).toBe(false);
		});

		test("mit emptyRemovesPending bleibt das bewusste Leeren des Wertes (null) bei einem leeren Wert erhalten", () => {
			const { proxy } = createProxy([model(1, "A")]);
			const name = proxy.attribute<"name", string | null>({ attr: "name", defaultValue: null, emptyRemovesPending: true });
			proxy.setPending("name", null);
			name.value = null;
			expect(proxy.pending).toEqual({ name: null });
		});
	});

	describe("Validierung", () => {

		interface JahrModel {
			id: number;
			jahr: number | null;
			minJahr: number;
		}

		/** Ein Proxy, der je Datensatz prüft, dass das Jahr nicht vor dem Mindestjahr des Datensatzes liegt (blockierend) und höchstens 2100 ist (nicht blockierend) */
		class JahrProxy extends MultiModelProxy<JahrModel> {

			public readonly aufrufe: MultiModelProxyRecord<JahrModel>[] = [];

			protected override addValidatoren(record: MultiModelProxyRecord<JahrModel>): void {
				this.aufrufe.push(record);
				record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.jahr, record.proxy.minJahr, null), "jahr");
				record.addValidator(new ValidatorNumberRange(() => record.proxy.jahr, null, 2100), "jahr");
			}

		}

		function createJahrProxy(daten: JahrModel[], patch: (partials: List<Partial<JahrModel>>) => Promise<void> = vi.fn(async () => undefined),
			config: Partial<MultiModelProxyConfiguration<JahrModel>> = {}) {
			const data = ref<JahrModel[]>(daten);
			const proxy = new JahrProxy({ data: () => data.value, getId: m => m.id, patchMultiple: patch, ...config });
			proxy.createValidators();
			return { data, proxy, patch };
		}

		function messages(liste: Iterable<{ getFehlermeldung(): string | null }>): (string | null)[] {
			return [...liste].map(f => f.getFehlermeldung());
		}

		test("ohne erzeugte Validierung gibt es keine Validatoren und keine Fehler", () => {
			const data = ref<JahrModel[]>([{ id: 1, jahr: null, minJahr: 2000 }]);
			const proxy = new JahrProxy({ data: () => data.value, getId: m => m.id, patchMultiple: vi.fn(async () => undefined) });
			proxy.setPending("jahr", 1990);
			expect(proxy.aufrufe).toEqual([]);
			expect(proxy.hatFehler()).toBe(false);
		});

		test("createValidators meldet die Validatoren je Datensatz an", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2010 }]);
			expect(proxy.aufrufe.map(d => d.id)).toEqual([1, 2]);
		});

		test("die Sicht eines Datensatzes kombiniert seine Daten mit dem Pending", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: 1999, minJahr: 2000 }]);
			const record = proxy.aufrufe[0];
			expect(record.proxy).toEqual({ id: 1, jahr: 1999, minJahr: 2000 });
			proxy.setPending("jahr", 2020);
			expect(record.proxy).toEqual({ id: 1, jahr: 2020, minJahr: 2000 });
		});

		test("ungültige Daten ohne Pending führen zu keinen Fehlern", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: 1990, minJahr: 2000 }]);
			expect(proxy.hatFehler()).toBe(false);
		});

		test("setPending validiert das Attribut, removePending und clearPending entfernen die Fehler wieder", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }]);
			proxy.setPending("jahr", 1990);
			expect(messages(proxy.getFehler("jahr"))).toEqual(["Der Wert muss mindestens 2000 sein."]);
			expect(proxy.hatBlockierendeFehler()).toBe(true);
			proxy.removePending("jahr");
			expect(proxy.hatFehler()).toBe(false);
			proxy.setPending("jahr", 1990);
			proxy.clearPending();
			expect(proxy.hatFehler()).toBe(false);
		});

		test("Fehler, die nur einen Teil der Datensätze betreffen, nennen die Anzahl und in den Details die IDs", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2010 }, { id: 3, jahr: null, minJahr: 2020 }]);
			proxy.setPending("jahr", 2015);
			expect(messages(proxy.getFehler("jahr"))).toEqual(["Der Wert muss mindestens 2020 sein. (1 von 3)"]);
			expect(proxy.getFehlerDetails("jahr").map(d => d.ids)).toEqual([[3]]);
		});

		test("die blockierenden und alle Fehler stehen wie beim ModelProxy zur Verfügung", () => {
			const { proxy } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }]);
			proxy.setPending("jahr", 2200);
			expect(proxy.hatFehler()).toBe(true);
			expect(proxy.hatBlockierendeFehler()).toBe(false);
			expect(messages(proxy.getAlleFehler())).toEqual(["Der Wert darf höchstens 2100 sein."]);
			expect(proxy.getAlleBlockierendenFehler().isEmpty()).toBe(true);
			proxy.setPending("jahr", 1990);
			expect(messages(proxy.getBlockierendeFehler("jahr"))).toEqual(["Der Wert muss mindestens 2000 sein."]);
			expect([...proxy.getBlockierendeFehlerByAttribute().keys()]).toEqual(["jahr"]);
		});

		test("bei blockierenden Fehlern wird das Speichern verweigert und das Pending bleibt erhalten", async () => {
			const { proxy, patch } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }]);
			proxy.setPending("jahr", 1990);
			await expect(proxy.patchMultiple()).rejects.toThrow();
			expect(patch).not.toHaveBeenCalled();
			expect(proxy.pending).toEqual({ jahr: 1990 });
		});

		test("nicht blockierende Fehler verhindern das Speichern nicht, danach gibt es keine Fehler mehr", async () => {
			const { proxy, patch } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }]);
			proxy.setPending("jahr", 2200);
			await proxy.patchMultiple();
			expect(patch).toHaveBeenCalledOnce();
			expect(proxy.hatFehler()).toBe(false);
		});

		test("eine erneut erzeugte Validierung berücksichtigt nur die aktuellen Datensätze", () => {
			const { data, proxy } = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }, { id: 2, jahr: null, minJahr: 2020 }]);
			data.value = [{ id: 2, jahr: null, minJahr: 2020 }];
			proxy.createValidators();
			proxy.setPending("jahr", 2015);
			expect(messages(proxy.getFehler("jahr"))).toEqual(["Der Wert muss mindestens 2020 sein."]);
		});

		test("die Validatoren lesen die Daten über die ID, auch wenn ein Datensatz durch ein neues Objekt ersetzt wurde", () => {
			const { data, proxy } = createJahrProxy([{ id: 1, jahr: 2001, minJahr: 2000 }]);
			data.value = [{ id: 1, jahr: 2005, minJahr: 2000 }];
			expect(proxy.aufrufe[0].proxy.jahr).toBe(2005);
		});

		test("die Bezeichnungen der Datensätze und Attribute kommen aus der Konfiguration oder werden ersetzt", () => {
			const ohne = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }]).proxy;
			expect(ohne.bezeichnung(1)).toBe("ID 1");
			expect(ohne.attributBezeichnung("jahr")).toBe("jahr");
			const mit = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }], undefined, {
				bezeichnung: id => `Datensatz ${id}`, attributBezeichnungen: new Map([["jahr", "Jahr"]]),
			}).proxy;
			expect(mit.bezeichnung(1)).toBe("Datensatz 1");
			expect(mit.attributBezeichnung("jahr")).toBe("Jahr");
			const ohneBezeichnung = createJahrProxy([{ id: 1, jahr: null, minJahr: 2000 }], undefined, { bezeichnung: () => null }).proxy;
			expect(ohneBezeichnung.bezeichnung(1)).toBe("ID 1");
		});

		describe("Ersetzen der Meldungen blockierender Validatoren durch ASD-Fehler", () => {

			/** Ein ASD-Subvalidator ohne Konfiguration, der meldet, dass kein Jahr vorhanden ist. Er benötigt keinen Kontext. */
			class AsdJahrLeerMock extends Validator {

				public static readonly MELDUNG = "ASD: Kein Jahr vorhanden.";

				public constructor(private readonly jahr: () => number | null) {
					super(null as unknown as ValidatorKontext);
				}

				public override getValidatorFehlerart(): ValidatorFehlerart {
					return ValidatorFehlerart.HINWEIS;
				}

				public override getFehlercodePraefix(): string {
					return "TST";
				}

				protected override isActive(): boolean {
					return true;
				}

				protected pruefe(): boolean {
					if (this.jahr() === null) {
						this.addFehler(0, AsdJahrLeerMock.MELDUNG);
						return false;
					}
					return true;
				}

			}

			/** Ein Proxy, der das Jahr verlangt und die Meldung durch den ASD-Fehler ersetzen lässt */
			class JahrAsdProxy extends MultiModelProxy<JahrModel> {

				protected override addValidatoren(record: MultiModelProxyRecord<JahrModel>): void {
					record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.jahr), [AsdJahrLeerMock], "jahr");
					record.addValidator(new AsdJahrLeerMock(() => record.proxy.jahr), "jahr");
				}

			}

			test("die ASD-Meldung erscheint am Attribut und in den Hinweisen zum Speichern, das Speichern ist blockiert", () => {
				const data = ref<JahrModel[]>([{ id: 1, jahr: 2001, minJahr: 2000 }, { id: 2, jahr: 2002, minJahr: 2000 }]);
				const proxy = new JahrAsdProxy({ data: () => data.value, getId: m => m.id, patchMultiple: vi.fn(async () => undefined),
					attributBezeichnungen: new Map([["jahr", "Jahr"]]) });
				proxy.createValidators();
				proxy.setPending("jahr", null);
				expect(messages(proxy.getFehler("jahr"))).toEqual([AsdJahrLeerMock.MELDUNG]);
				expect(proxy.hatBlockierendeFehler()).toBe(true);
				expect(proxy.patchHinweise).toEqual([`Jahr: ${AsdJahrLeerMock.MELDUNG}`]);
			});

		});

	});

});
