import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { JahrgaengeListeManager } from "@ui/ui/manager/kataloge/JahrgaengeListeManager";

export interface JahrgaengeNeuProps {
	manager: () => JahrgaengeListeManager;
	add: (patchObject: Partial<JahrgangsDaten>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
