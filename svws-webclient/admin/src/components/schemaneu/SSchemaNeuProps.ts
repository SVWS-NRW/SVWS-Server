import type { ApiStatus } from "@admin/components/ApiStatus";

import type { BenutzerKennwort } from "@core/core/data/BenutzerKennwort";
import type { OperationResponse } from "@core/core/data/OperationResponse";

import type { SchemaMigrationQuelle } from "../schema/SchemaMigrationQuelle";

export interface SchemaNeuProps {
	apiStatus: ApiStatus;
	apiUsername: string;
	addSchema: (data: BenutzerKennwort, schema: string) => Promise<OperationResponse>;
	importSchema: (formData: FormData, schema: string) => Promise<OperationResponse>;
	migrateSchema: (data: FormData) => Promise<OperationResponse>;
	duplicateSchema: (formData: FormData, duplikat: string) => Promise<OperationResponse>;
	migrationQuellinformationen: () => SchemaMigrationQuelle;
	schema?: string;
}
