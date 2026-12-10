import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { Stundenplan } from "@core/core/data/stundenplan/Stundenplan";
import type { StundenplanListeEintrag } from "@core/core/data/stundenplan/StundenplanListeEintrag";
import type { ArrayList } from "@core/java/util/ArrayList";
import type { StundenplanListeManager } from "@ui/ui/manager/stundenplan/StundenplanListeManager";

export interface StundenplanNeuProps {
	manager: () => StundenplanListeManager;
	add: (partial: Partial<Stundenplan>) => Promise<void>;
	addAsCopy: (patchObject: Partial<Stundenplan>, idFromStundenplan: number) => Promise<LongIdOperationResponse>;
	loadAfterAdd: (eintragId: number) => Promise<void>;
	gotoDefaultView: (eintragId?: number | null) => Promise<void>;
	getStundenplanListeEintragVorgaengerabschnitt: () => Promise<ArrayList<StundenplanListeEintrag>>;
}
