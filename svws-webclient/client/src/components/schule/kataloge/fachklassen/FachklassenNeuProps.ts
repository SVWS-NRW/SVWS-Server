import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import type { FachklassenListeManager } from "@ui/ui/manager/kataloge/FachklassenListeManager";

export interface FachklassenNeuProps {
	manager: () => FachklassenListeManager;
	add: (patchObject: Partial<FachklasseEintrag>) => Promise<void>;
	gotoDefaultView: (idEintrag?: number | null) => Promise<void>;
}
