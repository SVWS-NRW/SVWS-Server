import { describe, expect, test } from "vitest";

import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";

import { SerververbindungenModelProxy } from "~/components/einstellungen/serververbindungen/modelproxy/SerververbindungenModelProxy";

function createCredentials(clientId: string | null, clientSecret: string | null): OAuthCredentials {
	const credentials = new OAuthCredentials();
	credentials.clientId = clientId;
	credentials.clientSecret = clientSecret;
	return credentials;
}

function createModelProxy(clientId: string | null = "meine-id", clientSecret: string | null = "geheim"): SerververbindungenModelProxy {
	const credentials = createCredentials(clientId, clientSecret);
	return new SerververbindungenModelProxy(() => credentials);
}

/**
 * Prüft die Validierung des ModelProxys für OAuthCredentials.
 */
describe("OAuthCredentialsModelProxy", () => {

	test("Vollständige Credentials haben keine Fehler", () => {
		expect(createModelProxy().hatFehler()).toBe(false);
	});

	test.each([
		["clientId", null, null],
		["clientId", "", ""],
		["clientSecret", null, null],
		["clientSecret", "", ""],
	] as const)("Ein leeres Feld %s ist kein Fehler", (prop, clientId, clientSecret) => {
		const modelProxy = createModelProxy(clientId, clientSecret);

		expect(modelProxy.getFehler(prop).isEmpty()).toBe(true);
		expect(modelProxy.hatFehler()).toBe(false);
	});

	test.each([
		["clientId", " meine-id", "geheim"],
		["clientSecret", "meine-id", "geheim "],
	] as const)("Führende oder abschließende Leerzeichen in %s sind ein Fehler", (prop, clientId, clientSecret) => {
		expect(createModelProxy(clientId, clientSecret).getFehler(prop).isEmpty()).toBe(false);
	});

	test("Eingaben über den Proxy landen im Pending-State und werden neu validiert", () => {
		const modelProxy = createModelProxy(null, null);

		modelProxy.proxy.clientId = " meine-id";
		modelProxy.proxy.clientSecret = "geheim";

		expect(modelProxy.pending).toEqual({ clientId: " meine-id", clientSecret: "geheim" });
		expect(modelProxy.hatFehler()).toBe(true);

		modelProxy.proxy.clientId = "meine-id";

		expect(modelProxy.hatFehler()).toBe(false);
	});

});
