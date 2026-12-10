import type { Einwilligungsart } from "@core/core/data/schule/Einwilligungsart";
import type { EinwilligungsartenListeManager } from "@ui/ui/manager/kataloge/EinwilligungsartenListeManager";

export interface EinwilligungsartenNeuProps {
	manager: () => EinwilligungsartenListeManager;
	add: (einwilligungsart: Partial<Einwilligungsart>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
