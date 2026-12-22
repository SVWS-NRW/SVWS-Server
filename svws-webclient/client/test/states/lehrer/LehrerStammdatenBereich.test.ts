import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { PersonalTyp } from "@core/core/types/PersonalTyp";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { GenericAuswahlGruppenprozessHost } from "~/states/GenericAuswahlState";
import { LehrerStammdatenBereich } from "~/states/lehrer/LehrerStammdatenBereich";

const patchMock = vi.hoisted(() => vi.fn());

vi.mock("~/router/Api", () => ({
	api: {
		server: {
			getLehrerStammdatenMultiple: vi.fn(async (ids: List<number>) => ArrayList.of(...[...ids].map(id =>
				Object.assign(new LehrerStammdaten(), { id, nachname: "Nachname" + id, vorname: "Vorname" + id, personalTyp: "LEHRKRAFT", istSichtbar: true, istRelevantFuerStatistik: true })))),
			patchLehrerStammdatenMultiple: patchMock,
		},
		schema: "test",
	},
}));

vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async (f: () => Promise<void>) => await f() }) }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("LehrerStammdatenBereich", () => {

	let eintraege: Map<number, LehrerListeEintrag>;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
		eintraege = new Map([1, 2].map(id => [id, Object.assign(new LehrerListeEintrag(), { id, personTyp: "LEHRKRAFT", istSichtbar: true, istRelevantFuerStatistik: true })]));
	});

	/** Meldet einen Bereich für die Lehrer mit den IDs 1 und 2 an */
	async function registered(): Promise<LehrerStammdatenBereich> {
		const host: GenericAuswahlGruppenprozessHost<LehrerListeEintrag> = {
			getEntry: id => eintraege.get(id) ?? null,
			getMultiSelection: () => ArrayList.of(1, 2),
			commit: vi.fn(),
		};
		const bereich = new LehrerStammdatenBereich();
		await bereich.anmelden(host, host.getMultiSelection());
		return bereich;
	}

	test("Speichern sendet die Änderungen je Lehrer und übernimmt Sichtbarkeit, Statistikrelevanz und Personal-Typ in die Auswahlliste", async () => {
		const bereich = await registered();
		bereich.model.istSichtbar.value = false;
		bereich.model.istRelevantFuerStatistik.value = false;
		bereich.model.personalTyp.value = PersonalTyp.SEKRETARIAT;
		await bereich.patchMultiple();
		const partial = { istSichtbar: false, istRelevantFuerStatistik: false, personalTyp: "SEKRETARIAT" };
		expect([...patchMock.mock.calls[0][0]]).toEqual([{ id: 1, ...partial }, { id: 2, ...partial }]);
		for (const eintrag of eintraege.values()) {
			expect(eintrag).toMatchObject({ istSichtbar: false, istRelevantFuerStatistik: false, personTyp: "SEKRETARIAT" });
		}
		expect(bereich.hasPending).toBe(false);
	});

	test("die Staatsangehörigkeit wird als Katalogeintrag gebunden", async () => {
		const bereich = await registered();
		const eintrag = Nationalitaeten.values()[0].daten(2020)!;
		bereich.model.staatsangehoerigkeit.value = eintrag;
		expect(bereich.model.pending.idStaatsangehoerigkeit).toBe(eintrag.id);
		expect(bereich.model.staatsangehoerigkeit.value).toEqual(eintrag);
		expect(bereich.model.displayText("idStaatsangehoerigkeit", eintrag.id)).toBe(eintrag.staatsangehoerigkeit);
		expect(bereich.isPatchAllowed).toBe(true);
	});

	test("eine fehlende Staatsangehörigkeit in den Daten wird ohne Änderung nicht bemängelt, das Leeren sperrt das Speichern", async () => {
		const bereich = await registered();
		expect(bereich.model.hatFehler()).toBe(false);
		bereich.model.setPending("idStaatsangehoerigkeit", null);
		expect(bereich.isPatchAllowed).toBe(false);
		expect(bereich.patchHinweise[0]).toContain("Staatsangehörigkeit:");
	});

	test("beim Leeren der Staatsangehörigkeit erscheint am Feld und in den Hinweisen nur die ASD-Meldung", async () => {
		const bereich = await registered();
		bereich.model.setPending("idStaatsangehoerigkeit", null);
		expect([...bereich.model.getFehler("idStaatsangehoerigkeit")].map(f => f.getFehlermeldung())).toEqual(["Das Feld 'Staatsangehörigkeit' muss besetzt sein."]);
		expect(bereich.patchHinweise).toEqual(["Staatsangehörigkeit: Das Feld 'Staatsangehörigkeit' muss besetzt sein."]);
	});

	test.each([["OStR", true], [null, true], ["x".repeat(16), false], [" OStR", false]])("Amtsbezeichnung %o: Speichern erlaubt = %o", async (wert, erlaubt) => {
		const bereich = await registered();
		bereich.model.setPending("amtsbezeichnung", wert);
		expect(bereich.isPatchAllowed).toBe(erlaubt);
	});

	test("die Lehrer werden mit Nachname und Vorname bezeichnet", async () => {
		expect((await registered()).model.bezeichnung(2)).toBe("Nachname2, Vorname2");
	});

});
