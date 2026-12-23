import SSchemaUebersicht from "@admin/components/schema/uebersicht/SSchemaUebersicht.vue";
import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

function createSchema(): SchemaListeEintrag {
	const schema = new SchemaListeEintrag();
	schema.name = "schule1";
	schema.isSVWS = true;
	schema.isInConfig = true;
	schema.revision = 1;
	return schema;
}

function mountView() {
	const backupSchema = vi.fn(async () => ({ name: "schule1.sqlite", data: new Blob() }));
	const backupSchemaZip = vi.fn(async () => ({ name: "schule1.zip", data: new Blob() }));
	const wrapper = mount(SSchemaUebersicht, {
		props: {
			data: () => createSchema(),
			admins: () => new ArrayList(),
			backupSchema,
			backupSchemaZip,
			restoreSchema: vi.fn(),
			migrateSchema: vi.fn(),
			upgradeSchema: vi.fn(),
			initSchema: vi.fn(),
			createEmptySchema: vi.fn(),
			addExistingSchemaToConfig: vi.fn(),
			revision: 1,
			schuleInfo: () => undefined,
			schulen: () => new ArrayList(),
			migrationQuellinformationen: () => ({}) as any,
		},
		global: { stubs: { teleport: true, LogBox: true, SvwsUiTable: true, SSchemaUebersichtMigrate: true } },
	});
	return { wrapper, backupSchema, backupSchemaZip };
}

/** Liefert die Karte „Backup“ und öffnet sie */
async function openBackup(wrapper: ReturnType<typeof mountView>["wrapper"]) {
	const card = wrapper.findAll(".ui-card").find(c => c.find(".ui-card--header").text().startsWith("Backup"))!;
	await card.find(".ui-card--header").trigger("click");
	return card;
}

/**
 * Prüft das Backup in der Einzelansicht eines Schemas (Klick auf eine Zeile): Die Backups als SQLite- und als ZIP-Datei
 * werden gleichwertig nebeneinander angeboten.
 */
describe("SSchemaUebersicht: Backup", () => {

	test("Der Untertitel nennt beide Dateiformate", async () => {
		const { wrapper } = mountView();
		const card = await openBackup(wrapper);
		expect(card.find(".ui-card--header").text()).toContain("SQLite-Backup (.sqlite oder .zip)");
	});

	test("Beide Buttons stehen nebeneinander im Inhalt der Karte", async () => {
		const { wrapper } = mountView();
		const card = await openBackup(wrapper);
		const buttons = card.findAll("button").filter(b => b.text().startsWith("Backup starten"));
		expect(buttons.map(b => b.text())).toEqual(["Backup starten (.sqlite)", "Backup starten (.zip)"]);
		expect(buttons[0].element.parentElement).toBe(buttons[1].element.parentElement);
		expect(card.find(".ui-card--body--footer").exists()).toBe(false);
	});

	test("Die Buttons erstellen das Backup im jeweiligen Format", async () => {
		const { wrapper, backupSchema, backupSchemaZip } = mountView();
		const card = await openBackup(wrapper);
		// Der Download über einen Link wird im Test nicht ausgelöst
		vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
		const buttons = card.findAll("button").filter(b => b.text().startsWith("Backup starten"));
		await buttons[0].trigger("click");
		expect(backupSchema).toHaveBeenCalledOnce();
		expect(backupSchemaZip).not.toHaveBeenCalled();
		await buttons[1].trigger("click");
		expect(backupSchemaZip).toHaveBeenCalledOnce();
	});

});
