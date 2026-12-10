import type { Beschaeftigungsart } from "@core/core/data/schule/Beschaeftigungsart";
import type { BeschaeftigungsartenListeManager } from "@ui/ui/manager/kataloge/BeschaeftigungsartenListeManager";

export interface BeschaeftigungsartenNeuProps {
	manager: () => BeschaeftigungsartenListeManager;
	add: (patchObject: Partial<Beschaeftigungsart>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
