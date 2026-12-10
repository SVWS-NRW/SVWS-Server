import type { Telefonart } from "@core/core/data/schule/Telefonart";
import type { TelefonartenListeManager } from "@ui/ui/manager/kataloge/TelefonartenListeManager";

export interface TelefonartenNeuProps {
	manager: () => TelefonartenListeManager;
	add: (patchObject: Partial<Telefonart>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
