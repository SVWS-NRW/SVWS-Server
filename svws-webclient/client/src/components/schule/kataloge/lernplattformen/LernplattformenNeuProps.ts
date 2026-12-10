import type { Lernplattform } from "@core/core/data/schule/Lernplattform";
import type { LernplattformListeManager } from "@ui/ui/manager/kataloge/LernplattformListeManager";

export interface LernplattformenNeuProps {
	manager: () => LernplattformListeManager;
	add: (patchObject: Partial<Lernplattform>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
