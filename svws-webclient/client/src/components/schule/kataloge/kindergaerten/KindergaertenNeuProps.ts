import type { Kindergarten } from "@core/core/data/schule/Kindergarten";
import type { KindergaertenListeManager } from "@ui/ui/manager/kataloge/KindergaertenListeManager";

export interface KindergaertenNeuProps {
	manager: () => KindergaertenListeManager;
	add: (data: Partial<Kindergarten>) => Promise<void>;
	goToDefaultView: (id?: number | null) => Promise<void>;
}
