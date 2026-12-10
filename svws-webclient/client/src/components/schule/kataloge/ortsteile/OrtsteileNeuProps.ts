import type { OrtsteilKatalogEintrag } from "@core/core/data/kataloge/OrtsteilKatalogEintrag";
import type { OrtsteileListeManager } from "@ui/ui/manager/kataloge/OrtsteileListeManager";

export interface OrtsteileNeuProps {
	manager: () => OrtsteileListeManager;
	add: (ortsteil: Partial<OrtsteilKatalogEintrag>) => Promise<void>;
	goToDefaultView: (idortsteil?: number | null) => Promise<void>;
}
