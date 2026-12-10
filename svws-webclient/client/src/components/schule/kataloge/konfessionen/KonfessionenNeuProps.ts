import type { ReligionEintrag } from "@core/core/data/schule/ReligionEintrag";
import type { KonfessionenListeManager } from "@ui/ui/manager/kataloge/KonfessionenListeManager";

export interface KonfessionenNeuProps {
	manager: () => KonfessionenListeManager;
	add: (patchObject: Partial<ReligionEintrag>) => Promise<void>;
	gotoDefaultView: (id?: number | null) => Promise<void>;
}
