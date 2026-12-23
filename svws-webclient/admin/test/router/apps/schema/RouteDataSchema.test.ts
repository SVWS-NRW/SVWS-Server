import "@admin/router/RouteManager";

import type { RouteDataSchema } from "@admin/router/apps/schema/RouteDataSchema";
import { routeSchema } from "@admin/router/apps/schema/RouteSchema";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";

vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});

const { exportSQLiteFrom, exportZipFrom } = vi.hoisted(() => ({
	exportSQLiteFrom: vi.fn(async (schema: string) => ({ name: `${schema}.sqlite`, data: new Blob() })),
	exportZipFrom: vi.fn(async (schema: string) => ({ name: `${schema}.zip`, data: new Blob() })),
}));

vi.mock("@admin/router/Api", () => ({ api: { privileged: { exportSQLiteFrom, exportZipFrom } } }));

function createSchema(name: string): SchemaListeEintrag {
	const schema = new SchemaListeEintrag();
	schema.name = name;
	return schema;
}

/**
 * Prüft das Backup der per Checkbox ausgewählten Schemata: Je Schema wird eine eigene Datei im gewählten Format erstellt.
 */
describe("RouteDataSchema.backupSchemata", () => {

	let data: RouteDataSchema;

	beforeEach(async () => {
		vi.clearAllMocks();
		data = routeSchema.data;
		await data.setAuswahlGruppe([createSchema("schule1"), createSchema("schule2")]);
	});

	test("SQLite erstellt je Schema eine SQLite-Datei", async () => {
		await data.backupSchemata("sqlite");
		expect(data.backupFiles.map(f => f.name)).toEqual(["schule1.sqlite", "schule2.sqlite"]);
		expect(exportZipFrom).not.toHaveBeenCalled();
	});

	test("ZIP erstellt je Schema eine ZIP-Datei", async () => {
		await data.backupSchemata("zip");
		expect(data.backupFiles.map(f => f.name)).toEqual(["schule1.zip", "schule2.zip"]);
		expect(exportSQLiteFrom).not.toHaveBeenCalled();
	});

});
