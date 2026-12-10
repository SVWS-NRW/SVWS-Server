import type { Fahrschuelerart } from "@core/core/data/schule/Fahrschuelerart";
import type { FahrschuelerartenListeManager } from "@ui/ui/manager/kataloge/FahrschuelerartenListeManager";

export interface FahrschuelerartenNeuProps {
	manager: () => FahrschuelerartenListeManager;
	add: (data: Partial<Fahrschuelerart>) => Promise<void>;
	goToDefaultView: (id?: number | null) => Promise<void>;
}
