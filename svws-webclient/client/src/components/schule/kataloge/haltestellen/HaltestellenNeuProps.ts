import type { Haltestelle } from "@core/core/data/schule/Haltestelle";
import type { HaltestellenListeManager } from "@ui/ui/manager/kataloge/HaltestellenListeManager";

export interface HaltestellenNeuProps {
	manager: () => HaltestellenListeManager;
	add: (patchObject: Partial<Haltestelle>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
