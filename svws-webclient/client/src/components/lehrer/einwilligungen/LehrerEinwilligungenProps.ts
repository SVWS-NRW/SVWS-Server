import type { LehrerEinwilligung } from "@core/core/data/lehrer/LehrerEinwilligung";
import type { List } from "@core/java/util/List";


export interface LehrerEinwilligungenProps {
	einwilligungen: () => List<LehrerEinwilligung>;
	patch: (data: Partial<LehrerEinwilligung>, idEinwilligungsart: number) => Promise<boolean>;
}
