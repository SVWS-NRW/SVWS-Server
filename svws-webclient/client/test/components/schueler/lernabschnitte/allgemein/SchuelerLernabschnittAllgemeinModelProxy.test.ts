import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerLernabschnittAllgemeinModelProxy } from "~/components/schueler/lernabschnitte/allgemein/modelproxy/SchuelerLernabschnittAllgemeinModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schulform: Schulform.GY,
		abschnitt: { schuljahr: 2025 },
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(123456, Schulform.GY, ArrayList.of(abschnitt), 1, false);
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
		klassen = [
			Object.assign(new KlassenDaten(), { id: 1, kuerzel: "EFa", idKlassenart: idRegelklasse }),
			Object.assign(new KlassenDaten(), { id: 2, kuerzel: "EFp", idKlassenart: idProfilklasse }),
		];
		const lernabschnitt = Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, klassenID: 1, idKlassenart: idRegelklasse });
		model = new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => klassen, () => [], () => []);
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
			return new SchuelerLernabschnittAllgemeinModelProxy(() => lernabschnitt, () => [], () => [], () => [], () => [], patch);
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

});
