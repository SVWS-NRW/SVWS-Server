import type { SchulinterneFunktion } from "@core/core/data/schule/SchulinterneFunktion";
import type { SchulinterneFunktionenListeManager } from "@ui/ui/manager/kataloge/SchulinterneFunktionenListeManager";

export interface SchulinterneFunktionenNeuProps {
	manager: () => SchulinterneFunktionenListeManager;
	add: (patchObject: Partial<SchulinterneFunktion>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
