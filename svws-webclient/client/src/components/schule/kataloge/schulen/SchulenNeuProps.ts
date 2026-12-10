import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { SchulenListeManager } from "@ui/ui/manager/kataloge/SchulenListeManager";

export interface SchulenNeuProps {
	manager: () => SchulenListeManager;
	add: (patchObject: Partial<SchulEintrag>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
