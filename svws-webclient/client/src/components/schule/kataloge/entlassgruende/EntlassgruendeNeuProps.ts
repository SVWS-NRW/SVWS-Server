import type { KatalogEntlassgrund } from "@core/core/data/kataloge/KatalogEntlassgrund";
import type { EntlassgruendeListeManager } from "@ui/ui/manager/kataloge/EntlassgruendeListeManager";

export interface EntlassgruendeNeuProps {
	manager: () => EntlassgruendeListeManager;
	add: (patchObject: Partial<KatalogEntlassgrund>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
