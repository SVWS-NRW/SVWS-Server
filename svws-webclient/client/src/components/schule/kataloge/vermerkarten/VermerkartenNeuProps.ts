import type { VermerkartEintrag } from "@core/core/data/schule/VermerkartEintrag";
import type { VermerkartenListeManager } from "@ui/ui/manager/kataloge/VermerkartenListeManager";

export interface VermerkartenNeuProps {
	manager: () => VermerkartenListeManager;
	add: (patchObject: Partial<VermerkartEintrag>) => Promise<void>;
	goToDefaultView: (eintragId?: number | null) => Promise<void>;
}
