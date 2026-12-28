import type { DOMWrapper } from "@vue/test-utils";
import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import type { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import UiSelectMulti from "@ui/ui/controls/select/UiSelectMulti.vue";
import SvwsUiCheckbox from "@ui/ui/controls/SvwsUiCheckbox.vue";
import type { GridManager } from "@ui/ui/controls/tablegrid/GridManager";
import UiTableGrid from "@ui/ui/controls/tablegrid/UiTableGrid.vue";

import KursSchuelerzuordnung from "~/components/kurse/schuelerzuordnung/KursSchuelerzuordnung.vue";
import { KursSchuelerZuordnungState } from "~/states/kurse/KursSchuelerZuordnungState";

const server = vi.hoisted(() => ({
	assignKursSchueler: vi.fn(),
	removeKursSchueler: vi.fn(),
	setKursSchuelerKursart: vi.fn(),
	getKurs: vi.fn(),
}));
const context = vi.hoisted(() => ({ kompetenzen: new Set<unknown>(), state: null as unknown }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2025 } }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }),
}));
vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => ({ schuelerzuordnung: context.state, schuljahresabschnitt: { schuljahr: 2025 } }),
}));

/** Erzeugt einen Eintrag der Schülerzuordnung */
function createEintrag(idSchueler: number, nachname: string, status: SchuelerStatus, kursart: string | null = null): KursSchuelerZuordnungEintrag {
	return Object.assign(new KursSchuelerZuordnungEintrag(), { idSchueler, nachname, vorname: "Vorname", status: status.daten(2025)!.id, klasse: "9a", jahrgang: "09", kursart });
}

/** Erzeugt die Schülerzuordnung zu Kurs 1, einem Differenzierungskurs */
function createZuordnung(): KursSchuelerZuordnung {
	return Object.assign(new KursSchuelerZuordnung(), {
		idKurs: 1,
		istDifferenzierungskurs: true,
		schueler: ArrayList.of(createEintrag(100, "Imkurs", SchuelerStatus.AKTIV, "E")),
		kandidaten: ArrayList.of(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), createEintrag(102, "Abgang", SchuelerStatus.ABGANG)),
	});
}

describe("KursSchuelerzuordnung", () => {

	let state: KursSchuelerZuordnungState;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.clearAllMocks();
		context.kompetenzen = new Set([BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN]);
		const kurs = Object.assign(new KursDaten(), { id: 1 });
		state = new KursSchuelerZuordnungState({ onSelect: () => () => undefined, getEntry: () => kurs, updateEntry: (_, update) => update(kurs) });
		state.setDaten(createZuordnung());
		context.state = state;
		for (const endpoint of [server.assignKursSchueler, server.removeKursSchueler, server.setKursSchuelerKursart]) {
			endpoint.mockResolvedValue(createZuordnung());
		}
		server.getKurs.mockResolvedValue(Object.assign(new KursDaten(), { id: 1 }));
		for (const setting of ["kurswechsel", "nurMitFachwahl", "sperreBeiErfasstenDaten"] as const) {
			await state.setSetting(setting, true);
		}
	});

	function mountComponent() {
		return mount(KursSchuelerzuordnung, { global: { stubs: { teleport: true } } });
	}

	function findButton(wrapper: ReturnType<typeof mountComponent>, text: string) {
		const result = wrapper.findAll("button").find(b => b.text().trim() === text);
		if (result === undefined) {
			throw new Error("Knopf nicht gefunden: " + text);
		}
		return result;
	}

	/** Öffnet den Tooltip (svws-ui-tooltip), der das Element umgibt, und gibt dessen Inhalt zurück oder null ohne Tooltip */
	async function openTooltip(wrapper: ReturnType<typeof mountComponent>, element: DOMWrapper<Element>): Promise<DOMWrapper<Element> | null> {
		const trigger = wrapper.findAll(".tooltip-trigger").find(t => t.element.contains(element.element));
		if (trigger === undefined) {
			return null;
		}
		await trigger.trigger("mouseenter");
		return wrapper.find(".tooltip-content");
	}

	function findButtonStartingWith(wrapper: ReturnType<typeof mountComponent>, text: string) {
		const result = wrapper.findAll("button").find(b => b.text().trim().startsWith(text));
		if (result === undefined) {
			throw new Error("Knopf nicht gefunden: " + text);
		}
		return result;
	}

	function getIds(call: unknown[]): number[] {
		return [...(call[0] as KursSchuelerZuordnungRequest).idsSchueler];
	}

	test("links stehen die Schüler im Kurs, rechts die aktiven und externen Schüler, die nicht im Kurs sind", () => {
		const wrapper = mountComponent();
		expect(wrapper.text()).toContain("Imkurs, Vorname");
		expect(wrapper.text()).toContain("Aktiv, Vorname");
		expect(wrapper.text()).not.toContain("Abgang, Vorname");
	});

	test("die Überschriften lauten „Im Kurs“ und „Nicht im Kurs“ mit der Anzahl der Schüler", () => {
		const headings = mountComponent().findAll(".text-headline-sm").map(h => h.text());
		expect(headings).toEqual(["Im Kurs (1)", "Nicht im Kurs (1)"]);
	});

	test("ein Klick auf einen Schüler, der nicht im Kurs ist, ordnet ihn dem Kurs zu", async () => {
		const wrapper = mountComponent();
		await findButton(wrapper, "Aktiv, Vorname").trigger("click");
		await flushPromises();
		expect(server.assignKursSchueler).toHaveBeenCalledOnce();
		expect(getIds(server.assignKursSchueler.mock.calls[0])).toEqual([101]);
	});

	test("ein Klick auf einen Schüler im Kurs entfernt ihn aus dem Kurs", async () => {
		const wrapper = mountComponent();
		await findButton(wrapper, "Imkurs, Vorname").trigger("click");
		await flushPromises();
		expect(server.removeKursSchueler).toHaveBeenCalledOnce();
		expect(getIds(server.removeKursSchueler.mock.calls[0])).toEqual([100]);
	});

	test("ein Klick auf die Kursart wechselt zwischen Kursart E und G", async () => {
		const wrapper = mountComponent();
		await findButton(wrapper, "E").trigger("click");
		await flushPromises();
		const request = server.setKursSchuelerKursart.mock.calls[0][0] as KursSchuelerZuordnungRequest;
		expect(request.kursart).toBe("G");
		expect([...request.idsSchueler]).toEqual([100]);
	});

	test("die über die Auswahl markierten Schüler werden gemeinsam zugeordnet", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			kandidaten: ArrayList.of(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), createEintrag(103, "Extern", SchuelerStatus.EXTERN), createEintrag(104, "Dritter", SchuelerStatus.AKTIV)),
		}));
		const wrapper = mountComponent();
		const table = wrapper.findAll("table")[1];
		const checkboxes = table.findAllComponents(SvwsUiCheckbox);
		// Die erste Checkbox steht im Tabellenkopf und wählt alle Schüler aus
		checkboxes[1].vm.$emit("update:modelValue", true);
		checkboxes[2].vm.$emit("update:modelValue", true);
		await flushPromises();
		await findButton(wrapper, "Zuordnen").trigger("click");
		await flushPromises();
		expect(getIds(server.assignKursSchueler.mock.calls[0])).toEqual([101, 103]);
	});

	test("die Checkbox im Tabellenkopf wählt alle Schüler aus, die nicht im Kurs sind", async () => {
		const wrapper = mountComponent();
		wrapper.findAll("table")[1].findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		await flushPromises();
		await findButton(wrapper, "Zuordnen").trigger("click");
		await flushPromises();
		expect(getIds(server.assignKursSchueler.mock.calls[0])).toEqual([101]);
	});

	/** Markiert links den Schüler im Kurs und rechts den ersten Schüler, der nicht im Kurs ist, und prüft, dass beide Knöpfe aktiv sind */
	async function selectInBothTables(wrapper: ReturnType<typeof mountComponent>): Promise<void> {
		for (const table of wrapper.findAll("table")) {
			// Die erste Checkbox steht im Tabellenkopf
			table.findAllComponents(SvwsUiCheckbox)[1].vm.$emit("update:modelValue", true);
		}
		await flushPromises();
		expect(findButton(wrapper, "Entfernen").attributes("disabled")).toBeUndefined();
		expect(findButton(wrapper, "Zuordnen").attributes("disabled")).toBeUndefined();
	}

	test("nach dem Laden neuer Daten ist in beiden Tabellen nichts mehr ausgewählt", async () => {
		const wrapper = mountComponent();
		await selectInBothTables(wrapper);

		state.setDaten(createZuordnung());
		await flushPromises();

		expect(findButton(wrapper, "Entfernen").attributes("disabled")).toBeDefined();
		expect(findButton(wrapper, "Zuordnen").attributes("disabled")).toBeDefined();
	});

	test("nach dem Ändern des Filters ist in beiden Tabellen nichts mehr ausgewählt, auch wenn der Schüler sichtbar bleibt", async () => {
		const wrapper = mountComponent();
		await selectInBothTables(wrapper);

		state.setFilter({ search: "Akt" });
		await flushPromises();

		expect(wrapper.text()).toContain("Aktiv, Vorname");
		expect(findButton(wrapper, "Entfernen").attributes("disabled")).toBeDefined();
		expect(findButton(wrapper, "Zuordnen").attributes("disabled")).toBeDefined();
	});

	test.each([
		["Anderer Kurs im Fach:", "kurswechsel", "Anderer Kurs im Fach: Kurswechsel", "Anderer Kurs im Fach: zusätzlich anlegen"],
		["Erfasste Daten:", "sperreBeiErfasstenDaten", "Erfasste Daten: Entfernen gesperrt", "Erfasste Daten: Entfernen erlaubt"],
	] as const)("der Knopf „%s“ zeigt den Modus an und wechselt ihn per Klick", async (label, setting, textDefault, textChanged) => {
		const wrapper = mountComponent();
		const button = findButtonStartingWith(wrapper, label);
		expect(button.text().trim()).toBe(textDefault);
		expect(button.classes()).not.toContain("button--danger");

		await button.trigger("click");
		await flushPromises();

		expect(state.getSetting(setting)).toBe(false);
		expect(findButtonStartingWith(wrapper, label).text().trim()).toBe(textChanged);
		expect(findButtonStartingWith(wrapper, label).classes()).toContain("button--danger");
	});

	test("der Modus zur Fachwahl wird nur in der gymnasialen Oberstufe angeboten", async () => {
		const wrapper = mountComponent();
		expect(wrapper.text()).not.toContain("Fachwahl:");
		state.setDaten(Object.assign(createZuordnung(), { istGost: true }));
		await flushPromises();
		const button = findButtonStartingWith(wrapper, "Fachwahl:");
		expect(button.text().trim()).toBe("Fachwahl: muss passen");
		await button.trigger("click");
		await flushPromises();
		expect(state.getSetting("nurMitFachwahl")).toBe(false);
		expect(findButtonStartingWith(wrapper, "Fachwahl:").text().trim()).toBe("Fachwahl: nicht prüfen");
	});

	test("die Spaltenüberschriften nutzen die Ausrichtung von UiTableGrid, Name und Hinweise sind linksbündig", () => {
		for (const table of mountComponent().findAll("table")) {
			for (const th of table.findAll("th").filter(th => th.text() !== "")) {
				expect(th.classes()).not.toContain("flex");
				expect(th.classes().includes("text-left")).toBe(["Name", "Hinweise"].includes(th.text()));
			}
		}
	});

	test("Klasse, Jahrgang, Status, Kursart und Daten sind in beiden Tabellen zentriert", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istDifferenzierungskurs: true,
			schueler: ArrayList.of(Object.assign(createEintrag(100, "ImKurs", SchuelerStatus.AKTIV, "E"), { hatErfassteDaten: true })),
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { andererKurs: "M-G1", hatErfassteDaten: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		for (const table of wrapper.findAll("table")) {
			const headers = table.findAll("th").map(th => th.text());
			const cells = table.findAll("td");
			for (const kuerzel of ["Klasse", "Jg.", "Status", "Kursart", "Daten"].filter(k => headers.includes(k))) {
				const cell = cells[headers.indexOf(kuerzel)];
				// Zellen von UiTableGrid sind zentrierte Blöcke: Text ohne Flex-Klassen, Elemente in einem zentrierten Flex-Container
				expect(cell.classes(), kuerzel).not.toContain("flex");
				if (cell.element.children.length > 0) {
					expect(cell.element.children[0].classList.contains("justify-center"), kuerzel).toBe(true);
				}
			}
		}
	});

	test("die Spalte Jahrgang der Schüler, die nicht im Kurs sind, ist mit „Jg.“ überschrieben", () => {
		const headers = mountComponent().findAll("table")[1].findAll("th").map(th => th.text());
		expect(headers).toContain("Jg.");
		expect(headers).not.toContain("Jahrgang");
	});

	test("bei erfassten Daten ist das Entfernen per Klick gesperrt, solange der Modus „Entfernen gesperrt“ aktiv ist", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			schueler: ArrayList.of(Object.assign(createEintrag(100, "Imkurs", SchuelerStatus.AKTIV, "E"), { hatErfassteDaten: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const name = findButton(wrapper, "Imkurs, Vorname");
		expect(name.attributes("disabled")).toBeDefined();
		expect(name.attributes("title")).toBeUndefined();
		expect((await openTooltip(wrapper, name))?.text()).toBe("Entfernen gesperrt: Es sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.");
		await name.trigger("click");
		await flushPromises();
		expect(server.removeKursSchueler).not.toHaveBeenCalled();

		await findButtonStartingWith(wrapper, "Erfasste Daten:").trigger("click");
		await flushPromises();
		expect(findButton(wrapper, "Imkurs, Vorname").attributes("disabled")).toBeUndefined();
	});

	test("sind unter den markierten Schülern solche mit erfassten Daten, so ist der Knopf Entfernen gesperrt, die Kursart bleibt setzbar", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			schueler: ArrayList.of(Object.assign(createEintrag(100, "Imkurs", SchuelerStatus.AKTIV, "E"), { hatErfassteDaten: true }),
				createEintrag(105, "Frei", SchuelerStatus.AKTIV, "G")),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		wrapper.findAll("table")[0].findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		await flushPromises();
		expect(findButtonStartingWith(wrapper, "Entfernen").attributes("disabled")).toBeDefined();
		expect(findButton(wrapper, "Kursart E").attributes("disabled")).toBeUndefined();
	});

	test("bei unpassender Fachwahl ist das Zuordnen per Klick gesperrt, solange der Modus „Fachwahl: muss passen“ aktiv ist", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istGost: true,
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { hatFachwahl: false })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const name = findButton(wrapper, "Aktiv, Vorname");
		expect(name.attributes("disabled")).toBeDefined();
		expect((await openTooltip(wrapper, name))?.text()).toBe("Zuordnen gesperrt: Keine passende Fachwahl in der Laufbahnplanung.");
		await name.trigger("click");
		await flushPromises();
		expect(server.assignKursSchueler).not.toHaveBeenCalled();

		await findButtonStartingWith(wrapper, "Fachwahl:").trigger("click");
		await flushPromises();
		const unlocked = findButton(wrapper, "Aktiv, Vorname");
		expect(unlocked.attributes("disabled")).toBeUndefined();
		expect(unlocked.attributes("title")).toBe("Dem Kurs zuordnen");
		expect(await openTooltip(wrapper, unlocked)).toBeNull();
	});

	test("deaktivierte Tooltips ohne Sperre oder Hinweis erzeugen keine Vue-Warnung zu nicht übernommenen Attributen", async () => {
		const warn = vi.spyOn(console, "warn").mockImplementation(() => undefined);
		try {
			mountComponent();
			await flushPromises();
			const warnings = warn.mock.calls.map(c => String(c[0])).filter(text => text.includes("Extraneous non-props attributes"));
			expect(warnings).toEqual([]);
		} finally {
			warn.mockRestore();
		}
	});

	test("aktive Tooltips nehmen in den Zellen die volle Breite ein", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istGost: true,
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { hatFachOhneKurs: true, hatFachwahl: false })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const cells = wrapper.findAll("table")[1].findAll("td");
		const trigger = cells[cells.length - 1].find(".tooltip-trigger");
		expect(trigger.classes()).toEqual(expect.arrayContaining(["w-full", "min-w-0"]));
		const locked = findButton(wrapper, "Aktiv, Vorname");
		expect(wrapper.findAll(".tooltip-trigger").find(t => t.element.contains(locked.element))?.classes()).toContain("w-full");
	});

	test("ohne passende Fachwahl steht in den Hinweisen „Keine passende Fachwahl“", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istGost: true,
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { hatFachwahl: false })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const cells = wrapper.findAll("table")[1].findAll("td");
		expect(cells[cells.length - 1].text()).toContain("Keine passende Fachwahl");
	});

	test("mehrere Hinweise stehen kommagetrennt in einer gekürzten Zeile, der Tooltip zeigt jeden Hinweis mit Erklärung", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istGost: true,
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { hatFachOhneKurs: true, hatFachwahl: false })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const cells = wrapper.findAll("table")[1].findAll("td");
		// Zellen von UiTableGrid sind Block-Elemente mit zentriertem Text, daher liegen Symbol und Text linksbündig in einem eigenen Flex-Container
		const container = cells[cells.length - 1].find("div.flex.text-left");
		expect(container.find(".i-ri-error-warning-line").exists()).toBe(true);
		const text = container.find(".truncate");
		expect(text.text().replace(/\s+/g, " ")).toBe("ohne Kurs, Keine passende Fachwahl");
		const lines = (await openTooltip(wrapper, container))!.findAll("div").map(line => line.text());
		expect(lines).toEqual(["ohne Kurs: Das Fach ist ohne Kurs in den Leistungsdaten eingetragen.",
			"Keine passende Fachwahl: In der Laufbahnplanung ist das Fach im Halbjahr nicht oder nicht passend zur Kursart gewählt."]);
	});

	test("der Toggle „Nur mit passender Fachwahl“ wird nur in der gymnasialen Oberstufe angeboten und setzt den Filter", async () => {
		const findToggle = (wrapper: ReturnType<typeof mountComponent>) => wrapper.findAllComponents(SvwsUiCheckbox)
			.find(c => c.text().includes("Nur mit passender Fachwahl"));
		const wrapper = mountComponent();
		expect(findToggle(wrapper)).toBeUndefined();
		state.setDaten(Object.assign(createZuordnung(), { istGost: true }));
		await flushPromises();
		const toggle = findToggle(wrapper);
		expect(toggle?.props("type")).toBe("toggle");
		toggle!.vm.$emit("update:modelValue", true);
		await flushPromises();
		expect(state.filter.onlyWithFachwahl).toBe(true);
	});

	test("sind unter den markierten Schülern solche mit unpassender Fachwahl, so ist der Knopf Zuordnen gesperrt", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			istGost: true,
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { hatFachwahl: false }),
				Object.assign(createEintrag(103, "Passend", SchuelerStatus.AKTIV), { hatFachwahl: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		wrapper.findAll("table")[1].findAllComponents(SvwsUiCheckbox)[0].vm.$emit("update:modelValue", true);
		await flushPromises();
		const button = findButton(wrapper, "Zuordnen");
		expect(button.attributes("disabled")).toBeDefined();
		expect((await openTooltip(wrapper, button))?.text()).toContain("Zuordnen gesperrt");
	});

	test("sind im anderen Kurs Daten erfasst, ist der Kurswechsel per Klick gesperrt, bis „zusätzlich anlegen“ gewählt ist", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { andererKurs: "M-G1", hatErfassteDaten: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const name = findButton(wrapper, "Aktiv, Vorname");
		expect(name.attributes("disabled")).toBeDefined();
		expect((await openTooltip(wrapper, name))?.text()).toBe("Kurswechsel gesperrt: Im Kurs M-G1 sind bereits Noten, Teilleistungen, Mahnungen, "
			+ "Bemerkungen oder Fehlstunden erfasst.");
		expect(wrapper.findAll("table")[1].find(".i-ri-file-list-3-line").exists()).toBe(true);

		await findButtonStartingWith(wrapper, "Anderer Kurs im Fach:").trigger("click");
		await flushPromises();
		expect(findButton(wrapper, "Aktiv, Vorname").attributes("disabled")).toBeUndefined();
	});

	test("Klasse, Jahrgang und Status sind Mehrfachauswahlen, der Toggle „ohne Kurszuordnung“ setzt den Filter", async () => {
		const wrapper = mountComponent();
		const labels = wrapper.findAllComponents(UiSelectMulti).map(c => (c.props() as { label?: string }).label);
		expect(labels).toEqual(["Status", "Jahrgang", "Klasse"]);

		const toggle = wrapper.findAllComponents(SvwsUiCheckbox).find(c => c.text().includes("ohne Kurszuordnung"));
		expect(toggle?.props("type")).toBe("toggle");
		toggle!.vm.$emit("update:modelValue", true);
		await flushPromises();
		expect(state.filter.onlyWithoutKurszuordnung).toBe(true);
	});

	test("der Knopf „Filter“ neben der Suche blendet Status, Kurszuordnung, Jahrgang und Klasse aus und wieder ein, die Suche bleibt", async () => {
		const wrapper = mountComponent();
		expect(wrapper.findAllComponents(UiSelectMulti)).toHaveLength(3);

		await findButton(wrapper, "Filter").trigger("click");
		expect(wrapper.findAllComponents(UiSelectMulti)).toHaveLength(0);
		expect(wrapper.findAllComponents(SvwsUiCheckbox).some(c => c.text().includes("ohne Kurszuordnung"))).toBe(false);
		expect(wrapper.find("input[type=search]").exists()).toBe(true);

		await findButton(wrapper, "Filter").trigger("click");
		expect(wrapper.findAllComponents(UiSelectMulti)).toHaveLength(3);
	});

	test.each([
		[0, { Klasse: "4.5rem", Status: "7rem", Kursart: "5rem", Daten: "3.5rem" }],
		[1, { Klasse: "4.5rem", "Jg.": "3rem", Status: "7rem", Daten: "3.5rem" }],
	])("Tabelle %i: Klasse, Jahrgang, Status, Kursart und Daten haben feste Breiten, die übrige Breite bekommen Name und Hinweise", (index, expected) => {
		const wrapper = mountComponent();
		const manager = (wrapper.findAllComponents(UiTableGrid)[index].props() as { manager: () => GridManager<number, KursSchuelerZuordnungEintrag, KursSchuelerZuordnungEintrag[]> }).manager;
		const widths = Object.fromEntries([...manager().cols.values()].map(col => [col.kuerzel, col.width]));
		expect(widths).toMatchObject(expected);
	});

	test("das Symbol für erfasste Daten steht in beiden Tabellen zentriert in einem eigenen Flex-Container", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			schueler: ArrayList.of(Object.assign(createEintrag(100, "ImKurs", SchuelerStatus.AKTIV), { hatErfassteDaten: true })),
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { andererKurs: "M-G1", hatErfassteDaten: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		for (const table of wrapper.findAll("table")) {
			const icon = table.find("div.flex.justify-center .i-ri-file-list-3-line");
			expect(icon.exists()).toBe(true);
			expect((await openTooltip(wrapper, icon))?.text()).toContain("bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst");
		}
	});

	test("rechts steht vor den Hinweisen eine Spalte „Daten“ mit dem Symbol für erfasste Daten im anderen Kurs", async () => {
		state.setDaten(Object.assign(createZuordnung(), {
			kandidaten: ArrayList.of(Object.assign(createEintrag(101, "Aktiv", SchuelerStatus.AKTIV), { andererKurs: "M-G1", hatErfassteDaten: true })),
		}));
		const wrapper = mountComponent();
		await flushPromises();
		const table = wrapper.findAll("table")[1];
		const headers = table.findAll("th").map(th => th.text());
		expect(headers.indexOf("Daten")).toBe(headers.indexOf("Hinweise") - 1);
		const cells = table.findAll("td");
		const index = headers.indexOf("Daten");
		expect(cells[index].find(".i-ri-file-list-3-line").exists()).toBe(true);
		expect(cells[index + 1].find(".i-ri-file-list-3-line").exists()).toBe(false);
	});

	test("ohne Kompetenz zum Ändern ist die Zuordnung nur lesbar", async () => {
		context.kompetenzen = new Set([BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN]);
		const wrapper = mountComponent();
		expect(findButton(wrapper, "Aktiv, Vorname").attributes("disabled")).toBeDefined();
		expect(findButton(wrapper, "E").attributes("disabled")).toBeDefined();
		expect(findButtonStartingWith(wrapper, "Anderer Kurs im Fach:").attributes("disabled")).toBeDefined();
		expect(findButtonStartingWith(wrapper, "Erfasste Daten:").attributes("disabled")).toBeDefined();
		expect(wrapper.findAll("table")).toHaveLength(2);
		for (const table of wrapper.findAll("table")) {
			expect(table.findAllComponents(SvwsUiCheckbox)).toHaveLength(0);
		}
		expect(wrapper.text()).not.toContain("Zuordnen");
		await findButton(wrapper, "Aktiv, Vorname").trigger("click");
		await flushPromises();
		expect(server.assignKursSchueler).not.toHaveBeenCalled();
	});

});
