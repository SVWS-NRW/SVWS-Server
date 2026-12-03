import type { LehrerLernplattform } from "@core/core/data/lehrer/LehrerLernplattform";
import type { List } from "@core/java/util/List";


export interface LehrerLernplattformenProps {
	lehrerLernplattformen: () => List<LehrerLernplattform>;
	patch: (data: Partial<LehrerLernplattform>, idLernplattform: number) => Promise<boolean>;
}
