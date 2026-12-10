import type { Betriebsart } from "@core/core/data/schule/Betriebsart";
import type { BetriebsartenListeManager } from "@ui/ui/manager/kataloge/BetriebsartenListeManager";

export interface BetriebsartenNeuProps {
	manager: () => BetriebsartenListeManager;
	add: (patchObject: Partial<Betriebsart>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
