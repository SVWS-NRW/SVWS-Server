import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { OrteListeManager } from "@ui/ui/manager/kataloge/OrteListeManager";

export interface OrteNeuProps {
	manager: () => OrteListeManager;
	add: (patchObject: Partial<OrtKatalogEintrag>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
