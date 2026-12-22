import type { DOMWrapper, VueWrapper } from "@vue/test-utils";
import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import type { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import SvwsUiCheckbox from "@ui/ui/controls/SvwsUiCheckbox.vue";
import type { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
import SvwsUiTooltip from "@ui/ui/SvwsUiTooltip.vue";

import KurseSchuelerzuordnungGruppenprozesse from "~/components/kurse/schuelerzuordnung/KurseSchuelerzuordnungGruppenprozesse.vue";
import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { KurseSchuelerZuordnungBereich } from "~/states/kurse/KurseSchuelerZuordnungBereich";

const server = vi.hoisted(() => ({
	getKurseSchuelerZuordnung: vi.fn(),
	assignKurseSchueler: vi.fn(),
	removeKurseSchueler: vi.fn(),
	setKurseSchuelerKursart: vi.fn(),
	getKurs: vi.fn(),
	doRoute: vi.fn(),
}));
const context = vi.hoisted(() => ({ bereich: null as unknown, auswahl: {} as object, jahrgaenge: [] as unknown[], settings: new Map<string, boolean>(), hatKompetenzUpdate: true, liste: { idSchuljahresabschnitt: 7 } }));

vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});
vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2025 } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute: server.doRoute } }));
vi.mock("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen", () => ({
	routeSchuelerLernabschnittLeistungen: { getRoute: (params: object) => ({ name: "leistungen", params }) },
}));
vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => ({
		...context.auswahl,
		jahrgaenge: {
			list: () => context.jahrgaenge,
			get: (id: number) => (context.jahrgaenge as { id: number }[]).find(j => j.id === id) ?? null,
		},
		schuelerzuordnung: {
			getSetting: (setting: string) => context.settings.get(setting) ?? (setting !== "gruppierungKlassen"),
			setSetting: (setting: string, value: boolean) => context.settings.set(setting, value),
			get hatKompetenzUpdate() {
				return context.hatKompetenzUpdate;
			},
		},
		schuljahresabschnitt: { id: 7, schuljahr: 2025 },
		get idSchuljahresabschnitt() {
			return context.liste.idSchuljahresabschnitt;
		},
	}),
}));

/** Erzeugt einen Eintrag der Schülerzuordnung */
function entry(idSchueler: number, nachname: string, idJahrgang: number, values: Partial<KursSchuelerZuordnungEintrag> = {}): KursSchuelerZuordnungEintrag {
	return Object.assign(new KursSchuelerZuordnungEintrag(), { idSchueler, nachname, vorname: "Vorname", status: SchuelerStatus.AKTIV.daten(2025)!.id, klasse: "9a",
		idJahrgang, ...values });
}

/** Die IDs der Jahrgänge 9 und EF */
const ID_JG_9 = 9;
const ID_JG_EF = 11;

describe("KurseSchuelerzuordnungGruppenprozesse", () => {

	let kurse: Map<number, KursDaten>;
	let daten: Map<number, KursSchuelerZuordnung>;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.resetAllMocks();
		context.settings = reactive(new Map<string, boolean>());
		context.hatKompetenzUpdate = true;
		context.liste = reactive({ idSchuljahresabschnitt: 7 });
		context.jahrgaenge = [
			Object.assign(new JahrgangsDaten(), { id: ID_JG_9, kuerzel: "09", bezeichnung: "Jahrgang 9", idJahrgangStatistik: Jahrgaenge.JAHRGANG_09.daten(2025)!.id }),
			Object.assign(new JahrgangsDaten(), { id: ID_JG_EF, kuerzel: "EF", bezeichnung: "Einführungsphase", idJahrgangStatistik: Jahrgaenge.EF.daten(2025)!.id }),
		];
		kurse = new Map([
			[1, Object.assign(new KursDaten(), { id: 1, kuerzel: "E-WP1", sortierung: 1, idFach: 1, schienen: ArrayList.of(1, 2) })],
			[2, Object.assign(new KursDaten(), { id: 2, kuerzel: "D-GK1", sortierung: 2, idFach: 2 })],
		]);
		daten = new Map([
			[1, Object.assign(new KursSchuelerZuordnung(), { idKurs: 1, kursarten: ArrayList.of("E", "G"),
				schueler: ArrayList.of(entry(100, "Zander", ID_JG_9, { kursart: "E", hatErfassteDaten: true })),
				kandidaten: ArrayList.of(entry(101, "Albers", ID_JG_9)) })],
			[2, Object.assign(new KursSchuelerZuordnung(), { idKurs: 2, istGost: true, kursarten: ArrayList.of("GKM", "GKS"),
				schueler: ArrayList.of(entry(301, "Fuchs", ID_JG_EF, { klasse: "EF", kursart: "GKM" })),
				kandidaten: ArrayList.of(entry(300, "Ernst", ID_JG_EF, { klasse: "EF" })) })],
		]);
		server.getKurseSchuelerZuordnung.mockImplementation((ids: List<number>) => Promise.resolve(ArrayList.of(...[...ids].map(id => daten.get(id)!))));
		const host = { getEntry: (id: number) => kurse.get(id) ?? null, getMultiSelection: () => ArrayList.of(1, 2), commit: vi.fn() };
		const gruppenprozesse = new GenericGruppenprozessState<KursDaten>(host);
		context.auswahl = { ...host, gruppenprozesse, isAvailable: true };
		context.bereich = await gruppenprozesse.register(KurseSchuelerZuordnungBereich.SCHLUESSEL, () => new KurseSchuelerZuordnungBereich());
	});

	function mountComponent() {
		return mount(KurseSchuelerzuordnungGruppenprozesse, { global: { stubs: { teleport: true } } });
	}

	/** Die Anfragen des ersten Aufrufs mit Arrays statt Listen */
	function getRequests(mock: ReturnType<typeof vi.fn>): unknown[] {
		expect(mock).toHaveBeenCalledOnce();
		return [...(mock.mock.calls[0][0] as List<KursSchuelerZuordnungRequest>)].map(r => ({ idKurs: r.idKurs, idsSchueler: [...r.idsSchueler], kursart: r.kursart }));
	}

	/** Die Texte der Tabs mit der Angabe, ob der Tab gewählt ist */
	function getTabs(wrapper: VueWrapper): [string, boolean][] {
		return wrapper.findAll(".svws-ui-tab-button").map(tab => [tab.text(), tab.classes("svws-active")]);
	}

	/** Die Schlüssel der angezeigten Matrizen */
	function getMatrices(wrapper: VueWrapper): (string | undefined)[] {
		return wrapper.findAll("section[data-matrix]").map(section => section.attributes("data-matrix"));
	}

	test("Je Jahrgang ein Tab mit der Anzahl der Schüler; gewählt ist zunächst der erste und nur dessen Matrix wird gezeigt, der Hinweis zur Kursplanung erscheint in der Oberstufe", async () => {
		const wrapper = mountComponent();
		expect(getTabs(wrapper)).toEqual([["Jahrgang 9 (2)", true], ["Einführungsphase (2)", false]]);
		expect(getMatrices(wrapper)).toEqual(["jahrgang-9"]);
		expect(wrapper.text()).not.toContain("bevorzugt über die Kursplanung");
		await wrapper.findAll(".svws-ui-tab-button")[1].trigger("click");
		await flushPromises();
		expect(getTabs(wrapper)).toEqual([["Jahrgang 9 (2)", false], ["Einführungsphase (2)", true]]);
		expect(getMatrices(wrapper)).toEqual(["jahrgang-11"]);
		expect(wrapper.text()).toContain("bevorzugt über die Kursplanung");
		expect(wrapper.find("[data-matrix='jahrgang-11'] [data-cell='300-2-GKS']").exists()).toBe(true);
	});

	test("Der Hinweis zur Kursplanung in der Oberstufe erscheint wie ein Validator-Fehler der Art KANN mit dessen Symbol und Farbe", async () => {
		const wrapper = mountComponent();
		await wrapper.findAll(".svws-ui-tab-button")[1].trigger("click");
		await flushPromises();
		const hinweis = wrapper.findAll("[data-matrix='jahrgang-11'] div").find(div => div.text().includes("bevorzugt über die Kursplanung"))!;
		expect(hinweis.classes()).toContain("text-ui-caution");
		expect(hinweis.find(".icon-sm").classes()).toEqual(expect.arrayContaining(["i-ri-error-warning-fill", "icon-ui-caution"]));
	});

	test("Blendet der Filter den gewählten Jahrgang aus, ist der erste der verbleibenden gewählt; auch ein einzelner Jahrgang erscheint als Tab", async () => {
		const wrapper = mountComponent();
		await wrapper.findAll(".svws-ui-tab-button")[1].trigger("click");
		await flushPromises();
		(context.bereich as KurseSchuelerZuordnungBereich).setFilter({ search: "zander" });
		await flushPromises();
		expect(getTabs(wrapper)).toEqual([["Jahrgang 9 (1)", true]]);
		expect(wrapper.find(".svws-single-tab").exists()).toBe(false);
		expect(getMatrices(wrapper)).toEqual(["jahrgang-9"]);
	});

	test("Kopfzeilen: Kurs mit Anzahl der Schüler über seine Kursarten, darunter die Kursarten", () => {
		const wrapper = mountComponent();
		const header = wrapper.findAll("[data-matrix='jahrgang-9'] th").map(th => th.text()).filter(text => text !== "");
		expect(header).toEqual(["S1+2", "Schüler", "E-WP1(1)", "Name", "Klasse", "E", "G", "Hinweise"]);
		const kurs = wrapper.findAll("[data-matrix='jahrgang-9'] th").find(th => th.text() === "E-WP1(1)")!;
		expect(kurs.attributes("style")).toContain("grid-column: span 2");
		expect(kurs.attributes("title")).toBe("E-WP1: 1 Schüler, Schiene 1, 2");
	});

	test("Der Kurs steht im Kopf zweizeilig: oben das Kürzel, bei Platzmangel mit Ellipse gekürzt, darunter die Anzahl der Schüler in Klammern", () => {
		const wrapper = mountComponent();
		const kurs = wrapper.findAll("[data-matrix='jahrgang-9'] th").find(th => th.attributes("title") === "E-WP1: 1 Schüler, Schiene 1, 2")!;
		const lines = kurs.findAll(":scope > span");
		expect(lines.map(line => line.text())).toEqual(["E-WP1", "(1)"]);
		expect(lines[0].classes()).toEqual(expect.arrayContaining(["block", "truncate"]));
		expect(lines[1].classes()).toContain("block");
	});

	test("Klick auf eine Zelle ordnet mit der Kursart der Spalte zu, gesperrte Zellen sind nicht anklickbar", async () => {
		const wrapper = mountComponent();
		await wrapper.find("[data-cell='101-1-G']").trigger("click");
		await flushPromises();
		expect(getRequests(server.assignKurseSchueler)).toEqual([{ idKurs: 1, idsSchueler: [101], kursart: "G" }]);
		const locked = wrapper.find("[data-cell='100-1-E']");
		expect(locked.attributes("role")).toBe("button");
		expect(locked.attributes("aria-pressed")).toBe("true");
		expect(locked.attributes("aria-disabled")).toBe("true");
		await locked.trigger("click");
		await flushPromises();
		expect(server.removeKurseSchueler).not.toHaveBeenCalled();
	});

	test("Der Grund der Sperre erscheint beim Überfahren einer gesperrten Zelle in einem gemeinsamen Tooltip, ohne Tooltip je Zelle", async () => {
		const wrapper = mountComponent();
		expect(wrapper.find("[data-matrix='jahrgang-9']").findAllComponents(SvwsUiTooltip)).toHaveLength(0);
		expect(wrapper.find(".tooltip-content").exists()).toBe(false);
		await wrapper.find("[data-cell='100-1-E']").trigger("mouseover");
		expect(wrapper.find(".tooltip-content").text()).toBe("Entfernen gesperrt: Es sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.");
		await wrapper.find("[data-cell='101-1-G']").trigger("mouseover");
		expect(wrapper.find(".tooltip-content").exists()).toBe(false);
		await wrapper.find("[data-cell='100-1-E']").trigger("mouseover");
		await wrapper.find("[data-matrix='jahrgang-9'] [data-cells]").trigger("mouseleave");
		expect(wrapper.find(".tooltip-content").exists()).toBe(false);
	});

	test("Ohne Kompetenz zum Ändern erscheint beim Überfahren einer gesperrten Zelle kein Tooltip", async () => {
		context.hatKompetenzUpdate = false;
		const wrapper = mountComponent();
		await wrapper.find("[data-cell='100-1-E']").trigger("mouseover");
		expect(wrapper.find(".tooltip-content").exists()).toBe(false);
	});

	test("Vor dem Namen führt ein Verweis mit Link-Symbol zu den Leistungsdaten des Schülers, auch ohne Kompetenz zum Ändern", async () => {
		context.hatKompetenzUpdate = false;
		const wrapper = mountComponent();
		const link = wrapper.find("[data-matrix='jahrgang-9'] button[title='Zu den Leistungsdaten von Zander, Vorname']");
		expect(link.find(".i-ri-link").exists()).toBe(true);
		expect(link.text()).toBe("Zander, Vorname");
		await link.trigger("click");
		await flushPromises();
		expect(server.doRoute).toHaveBeenCalledExactlyOnceWith({ name: "leistungen", params: { id: 100, abschnitt: 7, wechselNr: 0 } });
	});

	test("Gruppenaktion: markierte Schüler einer Spalte zuordnen", async () => {
		const wrapper = mountComponent();
		const matrix = wrapper.find("[data-matrix='jahrgang-9']");
		expect(matrix.find("th button").exists()).toBe(false);
		await matrix.findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		const actions = matrix.findAll("th button");
		expect(actions.map(b => b.attributes("title"))).toEqual([
			"Die ausgewählten Schüler dem Kurs E-WP1 (Kursart E) zuordnen (1)",
			"Gesperrt: Für mindestens einen der ausgewählten Schüler ist die Aktion gesperrt.",
			"Die ausgewählten Schüler dem Kurs E-WP1 (Kursart G) zuordnen (2)",
			"Die ausgewählten Schüler aus dem Kurs E-WP1 (Kursart G) entfernen (0)",
		]);
		await actions[2].trigger("click");
		await flushPromises();
		expect(getRequests(server.assignKurseSchueler)).toEqual([{ idKurs: 1, idsSchueler: [101], kursart: "G" }]);
		expect(getRequests(server.setKurseSchuelerKursart)).toEqual([{ idKurs: 1, idsSchueler: [100], kursart: "G" }]);
	});

	test("Die Gruppenaktion wirkt nur auf die Schüler, die der Filter zeigt, auch wenn weitere markiert sind", async () => {
		const wrapper = mountComponent();
		await wrapper.find("[data-matrix='jahrgang-9']").findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		(context.bereich as KurseSchuelerZuordnungBereich).setFilter({ search: "albers" });
		await flushPromises();
		const assign = wrapper.findAll("[data-matrix='jahrgang-9'] th button")[2];
		expect(assign.attributes("title")).toBe("Die ausgewählten Schüler dem Kurs E-WP1 (Kursart G) zuordnen (1)");
		await assign.trigger("click");
		await flushPromises();
		expect(getRequests(server.assignKurseSchueler)).toEqual([{ idKurs: 1, idsSchueler: [101], kursart: "G" }]);
		expect(server.setKurseSchuelerKursart).not.toHaveBeenCalled();
	});

	test("Beim Wechsel des Schuljahresabschnitts wird die Auswahl der Schüler verworfen", async () => {
		const wrapper = mountComponent();
		const matrix = wrapper.find("[data-matrix='jahrgang-9']");
		await matrix.findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		expect(matrix.find("th button").exists()).toBe(true);
		context.liste.idSchuljahresabschnitt = 8;
		await flushPromises();
		expect(matrix.find("th button").exists()).toBe(false);
	});

	test("Die Einstellung zur Fachwahl erscheint, wenn ein gewählter Kurs zur gymnasialen Oberstufe gehört, unabhängig vom Filter", async () => {
		const wrapper = mountComponent();
		const hasFachwahl = () => wrapper.findAll("button").some(b => b.text().startsWith("Fachwahl:"));
		expect(hasFachwahl()).toBe(true);
		(context.bereich as KurseSchuelerZuordnungBereich).setFilter({ search: "zander" });
		await flushPromises();
		expect(hasFachwahl()).toBe(true);
		(await (context.bereich as KurseSchuelerZuordnungBereich).loadForMultiSelection(ArrayList.of(1)))();
		await flushPromises();
		expect(hasFachwahl()).toBe(false);
	});

	test("Ohne Kompetenz zum Ändern keine Auswahl und keine Aktionen", () => {
		context.hatKompetenzUpdate = false;
		const wrapper = mountComponent();
		const matrix = wrapper.find("[data-matrix='jahrgang-9']");
		expect(matrix.findAllComponents(SvwsUiCheckbox)).toHaveLength(0);
		const cells = matrix.findAll("[data-cell][role='button']");
		expect(cells.length).toBeGreaterThan(0);
		expect(cells.every(c => c.attributes("aria-disabled") === "true")).toBe(true);
	});

	test("Der Filter blendet Matrizen ohne Treffer aus", async () => {
		const wrapper = mountComponent();
		(context.bereich as KurseSchuelerZuordnungBereich).setFilter({ search: "ernst" });
		await flushPromises();
		expect(getTabs(wrapper)).toEqual([["Einführungsphase (1)", true]]);
	});

	test("Schienenmodus: Kopfzeile der Schienen und Filter nur im Modus „Konflikte auflösen“, umschaltbar in der SubNavBar", async () => {
		const wrapper = mountComponent();
		const schienen = wrapper.findAll("[data-matrix='jahrgang-9'] th").find(th => th.text() === "S1+2")!;
		expect(schienen.attributes("style")).toContain("grid-column: span 2");
		expect(wrapper.text()).toContain("Nur mit freier Schiene oder Konflikt");
		// Der Knopf wird beim Wechsel des Typs neu erzeugt und muss daher jeweils neu gesucht werden
		const button = () => wrapper.findAll("button").find(b => b.text().startsWith("Schienen:"))!;
		expect(button().text()).toBe("Schienen: Konflikte auflösen");
		await button().trigger("click");
		await flushPromises();
		expect(button().text()).toBe("Schienen: nicht beachten");
		expect(wrapper.findAll("[data-matrix='jahrgang-9'] th").some(th => th.text() === "S1+2")).toBe(false);
		expect(wrapper.text()).not.toContain("Nur mit freier Schiene oder Konflikt");
	});

	test("Trennlinien: nach der Klasse und nach der letzten Spalte jedes Kurses, im Schienenmodus an den Schienengrenzen kräftiger; in den Kopfzeilen und den Zeilen der Schüler", async () => {
		// F7 liegt wie E-WP1 in den Schienen 1 und 2, PL in Schiene 3; E-WP1 hat die Kursarten E und G
		kurse.set(3, Object.assign(new KursDaten(), { id: 3, kuerzel: "F7", sortierung: 3, idFach: 3, schienen: ArrayList.of(1, 2) }));
		kurse.set(4, Object.assign(new KursDaten(), { id: 4, kuerzel: "PL", sortierung: 4, idFach: 4, schienen: ArrayList.of(3) }));
		for (const id of [3, 4]) {
			daten.set(id, Object.assign(new KursSchuelerZuordnung(), { idKurs: id, kandidaten: ArrayList.of(entry(101, "Albers", ID_JG_9)) }));
		}
		(await (context.bereich as KurseSchuelerZuordnungBereich).loadForMultiSelection(ArrayList.of(1, 2, 3, 4)))();
		const wrapper = mountComponent();
		// Je Zelle: "" ohne Trennlinie, "d" mit einfacher und "s" mit kräftiger Trennlinie
		const dividers = (selector: string) => wrapper.findAll(`[data-matrix='jahrgang-9'] ${selector}`)
			.map(e => (e.classes("ui-divider") ? "d" : "") + (e.classes("ui-divider-strong") ? "s" : ""));
		// Auswahl, Schüler bzw. Name und Klasse, die Spalten und die Hinweise
		expect(dividers("thead tr:nth-child(1) > th")).toEqual(["", "d", "s", "s", ""]);
		expect(dividers("thead tr:nth-child(2) > th")).toEqual(["", "d", "d", "s", "s", ""]);
		expect(dividers("thead tr:nth-child(3) > th")).toEqual(["", "", "d", "", "d", "s", "s", ""]);
		expect(dividers("tbody tr:nth-child(1) > td")).toEqual(["", "", "d", "", "d", "s", "s", ""]);
		context.settings.set("schienenkonflikte", false);
		await flushPromises();
		expect(dividers("thead tr:nth-child(2) > th")).toEqual(["", "", "d", "", "d", "d", "d", ""]);
		expect(dividers("tbody tr:nth-child(1) > td")).toEqual(["", "", "d", "", "d", "d", "d", ""]);
	});


	/** Der Abstand vom linken Rand der Tabelle für feste Zellen, null für Zellen, die mitscrollen */
	function getFixedLeft(cell: DOMWrapper<Element>): string | null {
		return cell.classes("ui-table-grid-fixed-cell") ? (cell.element as HTMLElement).style.left : null;
	}

	/** Die Abstände der festen Zellen aller Zeilen zum Selektor, null für Zellen, die mitscrollen */
	function getFixedColumns(wrapper: VueWrapper, selector: string): (string | null)[][] {
		return wrapper.findAll(`[data-matrix='jahrgang-9'] ${selector}`).map(tr => tr.findAll(":scope > th, :scope > td").map(c => getFixedLeft(c)));
	}

	test("Auswahl, Name und Klasse bleiben beim horizontalen Scrollen fest stehen, die Namensspalte ist 14rem breit, die Kurse 4.5rem für übliche Kürzel wie SW-ZK3, die Hinweise mindestens 28rem", () => {
		const wrapper = mountComponent();
		const table = wrapper.find("[data-matrix='jahrgang-9'] table");
		expect(table.classes()).toContain("ui-table-grid--fixed-columns");
		const manager = (wrapper.findComponent({ name: "UiTableGrid" }).props("manager") as () => GridManager<string, unknown, unknown[]>)();
		expect(manager.getGridTemplateColumns()).toMatch(/^2rem 14rem 4\.5rem( 4\.5rem)+ minmax\(28rem, 1fr\)$/);
		expect(getFixedColumns(wrapper, "thead tr")).toEqual([
			// Auswahl, Schüler, Schiene bzw. Kurs, Hinweise
			["0px", "2rem", null, null],
			["0px", "2rem", null, null],
			// Auswahl, Name, Klasse, Kursarten E und G, Hinweise
			["0px", "2rem", "calc(2rem + 14rem)", null, null, null],
		]);
		expect(getFixedColumns(wrapper, "tbody tr")[0]).toEqual(["0px", "2rem", "calc(2rem + 14rem)", null, null, null]);
	});

	test("Ohne Kompetenz zum Ändern gibt es keine Auswahl, fest stehen dann Name und Klasse", () => {
		context.hatKompetenzUpdate = false;
		const wrapper = mountComponent();
		expect(getFixedColumns(wrapper, "thead tr:last-child")).toEqual([["0px", "14rem", null, null, null]]);
		expect(getFixedColumns(wrapper, "tbody tr")[0]).toEqual(["0px", "14rem", null, null, null]);
	});

	test("Gruppierung nach Klassen: eine Zeile je Klasse über alle Spalten, deren Auswahl alle Schüler der Klasse markiert", async () => {
		const wrapper = mountComponent();
		const button = wrapper.findAll("button").find(b => b.text().startsWith("Gruppierung:"))!;
		expect(button.text()).toBe("Gruppierung: keine");
		expect(wrapper.find("[data-klasse]").exists()).toBe(false);
		await button.trigger("click");
		await flushPromises();
		expect(button.text()).toBe("Gruppierung: Klassen");
		const klasse = wrapper.find("[data-matrix='jahrgang-9'] [data-klasse='9a']");
		expect(klasse.text()).toBe("9a (2)");
		// Die Klasse steht in den festen Spalten, der Rest der Zeile füllt die übrigen Spalten
		expect(getFixedLeft(klasse)).toBe("0px");
		expect(klasse.attributes("style")).toContain("grid-column: span 3");
		expect((klasse.element.nextElementSibling as HTMLElement).style.gridColumn).toBe("span 3 / span 3");
		await klasse.findComponent(SvwsUiCheckbox).vm.$emit("update:modelValue", true);
		const checkboxes = wrapper.find("[data-matrix='jahrgang-9']").findAllComponents(SvwsUiCheckbox);
		expect(checkboxes.map((c: VueWrapper) => (c.props() as { modelValue?: boolean }).modelValue)).toEqual([true, true, true, true]);
	});

});
