import type { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import type { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { SerververbindungenState } from "@ui/states/SerververbindungenState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";

/**
 * Platzhalter für die Token-URL. Der Server verlangt sie beim Anlegen noch, sie wird aber bald nicht mehr benötigt.
 * Die URL muss für die Validierung des Servers mit https beginnen und einen Host haben.
 */
const PLACEHOLDER_TOKEN_URL = "https://platzhalter.invalid/token";

/** Platzhalter für den angefragten Scope, der bald nicht mehr benötigt wird. */
const PLACEHOLDER_REQUESTED_SCOPE = "platzhalter";

interface SerververbindungenReactiveState {
	credentials: List<OAuthCredentials>;
}

/**
 * Der State für die Serververbindungen der Schule: die OAuth2-Credentials je Domäne und ihre API-Methoden
 */
export class SerververbindungenStateImpl extends StateManager<SerververbindungenReactiveState> implements SerververbindungenState {

	public constructor() {
		super({
			credentials: new ArrayList<OAuthCredentials>(),
		});
	}

	/**
	 * Gibt die OAuth2-Credentials für die übergebene Domäne zurück.
	 *
	 * @param domain   die Domäne
	 *
	 * @returns die OAuth2-Credentials oder null, wenn für die Domäne keine Verbindung existiert
	 */
	public getCredentials(domain: OAuthServiceDomain): OAuthCredentials | null {
		return [...this.state.credentials].find(c => c.domain === domain.name()) ?? null;
	}

	/** Lädt die OAuth2-Credentials der Schule vom Server. */
	public async loadCredentials(): Promise<void> {
		const credentials = await api.server.getOAuthClientCredentials(api.schema);
		this.setPatchedState({ credentials });
	}

	/**
	 * Legt OAuth2-Credentials für die übergebene Domäne an und lädt die Credentials danach neu.
	 *
	 * @param domain         die Domäne
	 * @param clientId       die Client-ID
	 * @param clientSecret   das Client-Secret
	 */
	public async addCredentials(domain: OAuthServiceDomain, clientId: string, clientSecret: string): Promise<void> {
		const data: Partial<OAuthCredentials> = {
			clientId,
			clientSecret,
			domain: domain.name(),
			tokenUrl: PLACEHOLDER_TOKEN_URL,
			requestedScope: PLACEHOLDER_REQUESTED_SCOPE,
		};
		await api.server.addClientCredential(data, api.schema);
		await this.loadCredentials();
	}

	/**
	 * Löscht die OAuth2-Credentials der übergebenen Domäne und lädt die Credentials danach neu.
	 *
	 * @param domain   die Domäne
	 */
	public async deleteCredentials(domain: OAuthServiceDomain): Promise<void> {
		const credentials = this.getCredentials(domain);
		if (credentials === null) {
			return;
		}
		await api.server.deleteOAuthCredential(api.schema, credentials.id);
		await this.loadCredentials();
	}

}

export const serververbindungenStateImpl = new SerververbindungenStateImpl();
