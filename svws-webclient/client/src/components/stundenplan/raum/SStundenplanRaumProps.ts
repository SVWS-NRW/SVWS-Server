import type { StundenplanManager } from "@core/core/utils/stundenplan/StundenplanManager";


export interface StundenplanRaumProps {
	stundenplanManager: () => StundenplanManager;
	ganzerStundenplanRaeume: () => boolean;
	setGanzerStundenplanRaeume: (value: boolean) => Promise<void>;
}