import { beforeEach, describe, expect, test, vi } from "vitest";

import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";
import { ArrayList } from "@core/java/util/ArrayList";

import { SerververbindungenStateImpl } from "~/states/serververbindungen/SerververbindungenStateImpl";

const server = vi.hoisted(() => ({
	getOAuthClientCredentials: vi.fn(),
	addClientCredential: vi.fn(async () => { /* Der Server wird nicht gebraucht. */ }),
	deleteOAuthCredential: vi.fn(async () => { /* Der Server wird nicht gebraucht. */ }),
}));

vi.mock("~/router/Api", () => ({ api: { schema: "test", server } }));

function createCredentials(id: number, domain: OAuthServiceDomain): OAuthCredentials {
	return Object.assign(new OAuthCredentials(), { id, clientId: `client-${id}`, clientSecret: "*******", domain: domain.name() });
}

function createList(...entries: OAuthCredentials[]): ArrayList<OAuthCredentials> {
	const result = new ArrayList<OAuthCredentials>();
	entries.forEach(e => result.add(e));
	return result;
}

async function createLoadedState(...entries: OAuthCredentials[]): Promise<SerververbindungenStateImpl> {
	server.getOAuthClientCredentials.mockResolvedValue(createList(...entries));
	const state = new SerververbindungenStateImpl();
	await state.loadCredentials();
	return state;
}

/**
 * Prüft das Laden, Anlegen und Löschen der OAuth2-Credentials für die Serververbindungen.
 */
describe("SerververbindungenStateImpl", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Liefert die geladenen Credentials je Domäne und null, wenn keine Verbindung existiert", async () => {
		const itNrw = createCredentials(2, OAuthServiceDomain.IT_NRW);
		const state = await createLoadedState(createCredentials(1, OAuthServiceDomain.WENOM), itNrw);

		expect(server.getOAuthClientCredentials).toHaveBeenCalledWith("test");
		expect(state.getCredentials(OAuthServiceDomain.IT_NRW)).toBe(itNrw);
		expect(state.getCredentials(OAuthServiceDomain.SCHULBEWERBUNG)).toBeNull();
	});

	test("Legt Credentials mit Domäne und Platzhaltern für Token-URL und Scope an und lädt danach neu", async () => {
		const state = await createLoadedState();

		await state.addCredentials(OAuthServiceDomain.SCHULBEWERBUNG, "meine-id", "geheim");

		expect(server.addClientCredential).toHaveBeenCalledWith({
			clientId: "meine-id",
			clientSecret: "geheim",
			domain: "SCHULBEWERBUNG",
			tokenUrl: "https://platzhalter.invalid/token",
			requestedScope: "platzhalter",
		}, "test");
		expect(server.getOAuthClientCredentials).toHaveBeenCalledTimes(2);
	});

	test("Löscht die Credentials der Domäne über ihre ID und lädt danach neu", async () => {
		const state = await createLoadedState(createCredentials(5, OAuthServiceDomain.IT_NRW));

		await state.deleteCredentials(OAuthServiceDomain.IT_NRW);

		expect(server.deleteOAuthCredential).toHaveBeenCalledWith("test", 5);
		expect(server.getOAuthClientCredentials).toHaveBeenCalledTimes(2);
	});

	test("Löscht nichts, wenn für die Domäne keine Verbindung existiert", async () => {
		const state = await createLoadedState();

		await state.deleteCredentials(OAuthServiceDomain.IT_NRW);

		expect(server.deleteOAuthCredential).not.toHaveBeenCalled();
		expect(server.getOAuthClientCredentials).toHaveBeenCalledTimes(1);
	});

});
