import type { ENMServerConnection } from "@core/core/data/enm/ENMServerConnection";
import type { WenomAuswahlListeManager } from "@ui/components/enm/WenomAuswahlListeManager";

export interface NotenmodulVerbindungNeuProps {
	manager: () => WenomAuswahlListeManager;
	addCredentials: (data: Partial<ENMServerConnection>) => Promise<void>;
	gotoDefaultView: (idEintrag?: number | null) => Promise<void>;
}
