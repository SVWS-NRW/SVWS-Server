import type { Floskel } from "@core/core/data/schule/Floskel";
import type { FloskelnListeManager } from "@ui/ui/manager/kataloge/FloskelnListeManager";

export interface FloskelnNeuProps {
	manager: () => FloskelnListeManager;
	add: (patchObject: Partial<Floskel>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
