
import type { ApiFile } from "@core/api/BaseApi";
import type { SchemaListeEintrag } from "@core/core/data/db/SchemaListeEintrag";

export interface SchemagruppeProps {
	apiUsername: string;
	auswahlGruppe: SchemaListeEintrag[];
	removeSchemata: () => Promise<void>;
	backupSchemata: (format: "sqlite" | "zip") => Promise<void>;
	backupFiles: () => ApiFile[];
}
