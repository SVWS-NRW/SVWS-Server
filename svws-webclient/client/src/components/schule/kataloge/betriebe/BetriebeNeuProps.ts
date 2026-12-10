import type { Betrieb } from "@core/core/data/schule/Betrieb";
import type { BetriebeListeManager } from "@ui/ui/manager/kataloge/BetriebeListeManager";

export interface BetriebeNeuProps {
	manager: () => BetriebeListeManager;
	add: (betrieb: Partial<Betrieb>) => Promise<void>;
	goToDefaultView: (idBetrieb?: number | null) => Promise<void>;
}
