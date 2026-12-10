import type { Abteilung } from "@core/core/data/schule/Abteilung";
import type { List } from "@core/java/util/List";
import type { AbteilungenListeManager } from "@ui/ui/manager/kataloge/AbteilungenListeManager";

export interface AbteilungenNeuProps {
	manager: () => AbteilungenListeManager;
	add: (abteilung: Partial<Abteilung>, assignedKlassenIds: List<number>, addAbteilungFolgeAbschnitt: boolean) => Promise<number>;
	goToDefaultView: (idEintrag?: number | null) => Promise<void>;
}
