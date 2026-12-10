import type { SchuelerSchwerpunkt } from "@core/core/data/kataloge/SchuelerSchwerpunkt";
import type { SchwerpunkteListeManager } from "@ui/ui/manager/kataloge/SchwerpunkteListeManager";

export interface SchwerpunkteNeuProps {
	manager: () => SchwerpunkteListeManager;
	add: (patchObject: Partial<SchuelerSchwerpunkt>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
