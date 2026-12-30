import { beforeAll, describe, expect, test, vi } from "vitest";

import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import { SchuleStammdaten } from "@core/asd/data/schule/SchuleStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { Betrieb } from "@core/core/data/schule/Betrieb";
import { Kindergarten } from "@core/core/data/schule/Kindergarten";
import { ArrayList } from "@core/java/util/ArrayList";
import type { ModelProxy } from "@ui/model/ModelProxy";
import type { BetriebeListeManager } from "@ui/ui/manager/kataloge/BetriebeListeManager";

import { LehrerIndividualdatenModelProxy } from "~/components/lehrer/individualdaten/modelproxy/LehrerIndividualdatenModelProxy";
import { ErzieherStammdatenModelProxy } from "~/components/schueler/erziehungsberechtigte/modelproxy/ErzieherStammdatenModelProxy";
import { SchuelerIndividualdatenModelProxy } from "~/components/schueler/individualdaten/modelproxy/SchuelerIndividualdatenModelProxy";
import { BetriebModelProxy } from "~/components/schule/kataloge/betriebe/modelproxy/BetriebModelProxy";
import { KindergaertenModelProxy } from "~/components/schule/kataloge/kindergaerten/modelproxy/KindergaertenModelProxy";
import { SchuleModelProxy } from "~/components/schule/kataloge/schulen/modelproxy/SchuleModelProxy";
import { SchuleStammdatenModelProxy } from "~/components/schule/stammdaten/adressdaten/modelproxy/SchuleStammdatenModelProxy";

const STRASSENNAME_ZU_LANG = "x".repeat(56);
const HAUSNUMMER_ZU_LANG = "Musterweg 12345678901";
const ZUSATZ_ZU_LANG = `Musterweg 4${"a".repeat(31)}`;

vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 1, schuljahr: 2020, abschnitt: 1 }, getOrNull: () => null }) }));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get schulform() {
			return Schulform.GY;
		},
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));
vi.mock("@ui/states/kataloge/OrteState", () => ({ useOrteState: () => ({ orte: { byId: new Map() }, ortsteile: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/FahrschuelerartenState", () => ({ useFahrschuelerartenState: () => ({}) }));
vi.mock("@ui/states/kataloge/ReligionenState", () => ({ useReligionenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HaltestellenState", () => ({ useHaltestellenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({}) }));
vi.mock("@ui/states/kataloge/BetriebsartenState", () => ({ useBetriebsartenState: () => ({ betriebsarten: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/ErzieherartenState", () => ({ useErzieherartenState: () => ({ erzieherarten: { byId: new Map() } }) }));

/** Der gemeinsame Zugriff der Tests auf einen ModelProxy mit kombiniertem Feld für die Straße */
interface StrasseTestfall {
	/** Der ModelProxy */
	model: Pick<ModelProxy<object>, "patch">;
	/** Das kombinierte Feld für die Straße */
	strasse: { value: string | null };
	/** Gibt die Anzahl der Fehler zurück, die am kombinierten Feld angezeigt werden */
	countFehler: () => number;
}

type PatchMock = (data: object) => Promise<boolean>;

const STRASSE = { strassenname: "Musterweg", hausnummer: "4", hausnummerZusatz: "" };

function createSchuleStammdaten(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new SchuleStammdaten(), STRASSE);
	const model = new SchuleStammdatenModelProxy(() => daten, patch);
	return { model, strasse: model.strasse, countFehler: () => model.getFehler("strassenname").size() };
}

function createSchueler(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new SchuelerStammdaten(), STRASSE);
	const model = new SchuelerIndividualdatenModelProxy(() => daten, patch);
	return { model, strasse: model.strasse, countFehler: () => model.getFehler("strassenname").size() };
}

function createErzieher(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new ErzieherStammdaten(), STRASSE);
	const model = new ErzieherStammdatenModelProxy(() => daten, patch);
	return { model, strasse: model.adresse, countFehler: () => model.getFehler("strassenname").size() };
}

function createLehrer(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new LehrerStammdaten(), STRASSE);
	const model = new LehrerIndividualdatenModelProxy(() => daten, () => new ArrayList<LehrerListeEintrag>(), patch);
	return { model, strasse: model.adresse, countFehler: () => model.getFehler("strassenname").size() };
}

function createKindergarten(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new Kindergarten(), { strassenname: "Musterweg", hausNr: "4", hausNrZusatz: "" });
	const model = new KindergaertenModelProxy(() => daten, () => [], patch);
	return { model, strasse: model.adresse, countFehler: () => model.getFehler("strassenname").size() };
}

function createBetrieb(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new Betrieb(), { strasse: "Musterweg", hausnummer: "4", hausnummerZusatz: "" });
	const manager = { liste: { list: () => new ArrayList<Betrieb>() } } as unknown as BetriebeListeManager;
	const model = new BetriebModelProxy(() => daten, () => manager, patch);
	return { model, strasse: model.adresse, countFehler: () => model.getFehler("strasse").size() };
}

function createSchule(patch: PatchMock): StrasseTestfall {
	const daten = Object.assign(new SchulEintrag(), { strassenname: "Musterweg", hausnummer: "4", zusatzHausnummer: "" });
	const model = new SchuleModelProxy(() => daten, () => [], patch);
	return { model, strasse: model.adresse, countFehler: () => model.getFehler("strassenname").size() };
}

describe.each([
	{ name: "SchuleStammdatenModelProxy", create: createSchuleStammdaten },
	{ name: "SchuelerIndividualdatenModelProxy", create: createSchueler },
	{ name: "ErzieherStammdatenModelProxy", create: createErzieher },
	{ name: "LehrerIndividualdatenModelProxy", create: createLehrer },
	{ name: "KindergaertenModelProxy", create: createKindergarten },
	{ name: "BetriebModelProxy", create: createBetrieb },
	{ name: "SchuleModelProxy", create: createSchule },
])("Kombiniertes Feld für die Straße: $name", ({ create }) => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test.each([
		{ fall: "Straßenname zu lang, ohne Hausnummer", eingabe: STRASSENNAME_ZU_LANG },
		{ fall: "Hausnummer zu lang", eingabe: HAUSNUMMER_ZU_LANG },
		{ fall: "Hausnummerzusatz zu lang", eingabe: ZUSATZ_ZU_LANG },
	])("patch_invalidStrasse_sendsNothing: $fall", async ({ eingabe }) => {
		const patch = vi.fn<PatchMock>().mockResolvedValue(true);
		const { model, strasse, countFehler } = create(patch);
		strasse.value = eingabe;

		const success = await model.patch();

		expect(success).toBe(false);
		expect(patch).not.toHaveBeenCalled();
		expect(countFehler()).toBe(1);
	});

	test("patch_strasseCorrected_sendsAllChangedParts", async () => {
		const patch = vi.fn<PatchMock>().mockResolvedValue(true);
		const { model, strasse, countFehler } = create(patch);
		strasse.value = HAUSNUMMER_ZU_LANG;
		strasse.value = "Neuer Weg 12b";

		const success = await model.patch();

		expect(success).toBe(true);
		expect(patch).toHaveBeenCalledTimes(1);
		expect(Object.values(patch.mock.calls[0][0]).sort()).toEqual(["12", "Neuer Weg", "b"]);
		expect(countFehler()).toBe(0);
	});

});
