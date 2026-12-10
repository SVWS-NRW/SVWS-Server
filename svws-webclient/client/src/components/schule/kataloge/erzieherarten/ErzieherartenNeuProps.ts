import type { Erzieherart } from "@core/core/data/erzieher/Erzieherart";
import type { ErzieherartListeManager } from "@ui/ui/manager/kataloge/ErzieherartListeManager";

export interface ErzieherartenNeuProps {
	manager: () => ErzieherartListeManager;
	add: (patchObject: Partial<Erzieherart>) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
}
