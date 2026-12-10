import type { Teilleistungsart } from "@core/core/data/kataloge/Teilleistungsart";

import type { TeilleistungsartenListeManager } from "~/states/teilleistungsarten/TeilleistungsartenListeManager";

export interface TeilleistungsartenNeuProps {
	manager: () => TeilleistungsartenListeManager;
	add: (patchObject: Partial<Teilleistungsart>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
