import type { BenutzerKennwort } from "@core/core/data/BenutzerKennwort";
import type { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";
import type { OperationResponse } from "@core/core/data/OperationResponse";

import type { ApiStatus } from "../ApiStatus";

import type { SchemaMigrationQuelle } from "./SchemaMigrationQuelle";

export interface SchemaAuswahlProps {
	hasRootPrivileges: boolean;
	auswahl: SchemaListeEintrag | undefined;
	auswahlGruppe: SchemaListeEintrag[];
	migrationQuellinformationen: () => SchemaMigrationQuelle;
	mapSchema: () => Map<string, SchemaListeEintrag>;
	gotoSchema: (value: SchemaListeEintrag | undefined) => Promise<void>;
	gotoSchemaNeu: () => Promise<void>;
	setAuswahlGruppe: (value: SchemaListeEintrag[]) => Promise<void>;
	addSchema: (data: BenutzerKennwort, schema: string) => Promise<OperationResponse>;
	importSchema: (formData: FormData, schema: string) => Promise<OperationResponse>;
	migrateSchema: (data: FormData) => Promise<OperationResponse>;
	duplicateSchema: (formData: FormData, duplikat: string) => Promise<OperationResponse>;
	refresh: () => Promise<void>;
	apiStatus: ApiStatus;
	revision: number | null;
}

