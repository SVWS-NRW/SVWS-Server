import SSchemagruppe from "@admin/components/schemagruppe/SSchemagruppe.vue";
import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";

vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});

function createSchema(name: string): SchemaListeEintrag {
	const schema = new SchemaListeEintrag();
	schema.name = name;
	return schema;
}

function mountView() {
	const backupSchemata = vi.fn(async () => {});
	const wrapper = mount(SSchemagruppe, {
		props: {
			apiUsername: "root",
			auswahlGruppe: [createSchema("schule1")],
			removeSchemata: vi.fn(),
			backupSchemata,
			backupFiles: () => [],
		},
		global: { stubs: { teleport: true } },
	});
	return { wrapper, backupSchemata };
}

/** Öffnet die Karte „Backup“ und liefert die Buttons zum Erstellen der Backups */
async function openBackup(wrapper: ReturnType<typeof mountView>["wrapper"]) {
	const card = wrapper.findAll(".ui-card").find(c => c.text().includes("Ausgewählte Schemata als Backup sichern."));
	await card!.find(".ui-card--header").trigger("click");
	return wrapper.findAll("button").filter(b => b.text().startsWith("Backup erstellen"));
}

/**
 * Prüft das Backup in der Checkbox-Auswahl (auch mit nur einem ausgewählten Schema): Wie in der Einzelansicht
 * kann das Backup als SQLite- oder als ZIP-Datei erstellt werden.
 */
describe("SSchemagruppe: Backup", () => {

	test("Es gibt je einen Button für SQLite und ZIP", async () => {
		const { wrapper } = mountView();
		expect((await openBackup(wrapper)).map(b => b.text())).toEqual(["Backup erstellen (.sqlite)", "Backup erstellen (.zip)"]);
	});

	test("Der SQLite-Button erstellt SQLite-Backups", async () => {
		const { wrapper, backupSchemata } = mountView();
		await (await openBackup(wrapper))[0].trigger("click");
		expect(backupSchemata).toHaveBeenCalledWith("sqlite");
	});

	test("Der ZIP-Button erstellt ZIP-Backups", async () => {
		const { wrapper, backupSchemata } = mountView();
		await (await openBackup(wrapper))[1].trigger("click");
		expect(backupSchemata).toHaveBeenCalledWith("zip");
	});

});
