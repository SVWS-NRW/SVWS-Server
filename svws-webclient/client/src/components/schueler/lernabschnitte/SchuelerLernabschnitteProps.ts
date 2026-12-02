import type { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import type { TabManager } from "@ui/ui/nav/TabManager";

export interface SchuelerLernabschnitteProps {
	gotoLernabschnitt: (value: SchuelerLernabschnittListeEintrag) => Promise<void>;
	tabManager: () => TabManager;
}
