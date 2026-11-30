import type { InjectionKey } from "vue";

import type { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für die Serververbindungen der Schule, also die OAuth2-Credentials je Domäne, und ihre API-Methoden
 */
export interface SerververbindungenState {
	getCredentials(domain: OAuthServiceDomain): OAuthCredentials | null;

	loadCredentials(): Promise<void>;

	addCredentials(domain: OAuthServiceDomain, clientId: string, clientSecret: string): Promise<void>;

	deleteCredentials(domain: OAuthServiceDomain): Promise<void>;
}

export const SerververbindungenStateKey: InjectionKey<SerververbindungenState> = Symbol('SerververbindungenState');

export function useSerververbindungenState(): SerververbindungenState {
	const state = AppContext.instance.inject(SerververbindungenStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des SerververbindungenState über provide in der main.ts eingebunden");
	}
	return state;
}
