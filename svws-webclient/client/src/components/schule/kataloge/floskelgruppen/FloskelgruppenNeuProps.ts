import type { Floskelgruppe } from "@core/core/data/schule/Floskelgruppe";
import type { FloskelgruppenListeManager } from "@ui/ui/manager/kataloge/FloskelgruppenListeManager";

export interface FloskelgruppenNeuProps {
	manager: () => FloskelgruppenListeManager;
	add: (patchObject: Partial<Floskelgruppe>) => Promise<void>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
