import type { OperationResponse } from "@core/core/data/OperationResponse";
import type { SchulenKatalogEintrag } from "@core/core/data/schule/SchulenKatalogEintrag";
import type { List } from "@core/java/util/List";

export interface InitProps {
	listSchulkatalog: List<SchulenKatalogEintrag>;
	initSchule: (schule: SchulenKatalogEintrag) => Promise<boolean>;
	migrateDB: (data: FormData, restore: boolean, db: string | undefined) => Promise<OperationResponse>;
	importSQLite: (data: FormData) => Promise<OperationResponse>;
}