import type { ApiStatus } from "@admin/components/ApiStatus";

import type { ApiFile } from "@core/api/BaseApi";
import type { SchuleStammdaten } from "@core/asd/data/schule/SchuleStammdaten";
import type { BenutzerListeEintrag } from "@core/core/data/benutzer/BenutzerListeEintrag";
import type { BenutzerKennwort } from "@core/core/data/BenutzerKennwort";
import type { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";
import type { OperationResponse } from "@core/core/data/OperationResponse";
import type { SchuleInfo } from "@core/core/data/schule/SchuleInfo";
import type { SchulenKatalogEintrag } from "@core/core/data/schule/SchulenKatalogEintrag";
import type { List } from "@core/java/util/List";

import type { SchemaMigrationQuelle } from "../SchemaMigrationQuelle";

export interface SchemaUebersichtProps {
	data: () => SchemaListeEintrag | undefined;
	admins: () => List<BenutzerListeEintrag>;
	backupSchema: () => Promise<ApiFile>;
	backupSchemaZip: () => Promise<ApiFile>;
	restoreSchema: (data: FormData) => Promise<OperationResponse>;
	migrateSchema: (data: FormData) => Promise<OperationResponse>;
	upgradeSchema: () => Promise<OperationResponse>;
	initSchema: (schulnummer: number) => Promise<SchuleStammdaten>;
	createEmptySchema: () => Promise<OperationResponse>;
	addExistingSchemaToConfig: (data: BenutzerKennwort, schema: string) => Promise<void>;
	revision: number | null;
	schuleInfo: () => SchuleInfo | undefined;
	schulen: () => List<SchulenKatalogEintrag>;
	migrationQuellinformationen: () => SchemaMigrationQuelle;
	apiStatus: ApiStatus;
}
