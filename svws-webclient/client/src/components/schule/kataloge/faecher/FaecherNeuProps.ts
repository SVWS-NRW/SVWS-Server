import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { FaecherListeManager } from "@ui/ui/manager/kataloge/FaecherListeManager";

export interface FaecherNeuProps {
	manager: () => FaecherListeManager;
	add: (patchObject: Partial<FachDaten>) => Promise<void>;
	gotoDefaultView: (idEintrag?: number | null) => Promise<void>;
}
