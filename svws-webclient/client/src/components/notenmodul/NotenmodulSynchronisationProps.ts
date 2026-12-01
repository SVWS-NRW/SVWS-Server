import type { OperationResponse } from "@core/core/data/OperationResponse";
import type { WenomAuswahlListeManager } from "@ui/components/enm/WenomAuswahlListeManager";

export interface NotenmodulSynchronisationProps {
	manager: () => WenomAuswahlListeManager;
	synchronize: () => Promise<OperationResponse>;
	download: () => Promise<OperationResponse>;
	upload: () => Promise<OperationResponse>;
	truncate: () => Promise<OperationResponse>;
	reset: () => Promise<OperationResponse>;
}
