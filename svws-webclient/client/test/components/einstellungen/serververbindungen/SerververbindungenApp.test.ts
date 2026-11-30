import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";

import CardSerververbindung from "~/components/einstellungen/serververbindungen/CardSerververbindung.vue";
import SerververbindungenApp from "~/components/einstellungen/serververbindungen/SerververbindungenApp.vue";

const state = vi.hoisted(() => ({
	getCredentials: vi.fn(),
	addCredentials: vi.fn(async () => { /* Der Server wird nicht gebraucht. */ }),
	deleteCredentials: vi.fn(async () => { /* Der Server wird nicht gebraucht. */ }),
}));

const notificationsState = vi.hoisted(() => ({
	success: vi.fn(),
}));

vi.mock("@ui/states/SerververbindungenState", () => ({
	useSerververbindungenState: () => state,
}));

vi.mock("@ui/states/NotificationsState", () => ({
	useNotificationsState: () => notificationsState,
}));

function mountView(existingDomain: OAuthServiceDomain | null = null) {
	state.getCredentials.mockImplementation((domain: OAuthServiceDomain) => (domain === existingDomain) ? new OAuthCredentials() : null);
	return mount(SerververbindungenApp);
}

/**
 * Prüft die Seite für die Serververbindungen: Sie zeigt die Karte für IT.NRW
 * und reicht Anlegen und Löschen mit der passenden Domäne an den State weiter.
 */
describe("SerververbindungenApp", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("zeigt die Überschrift und die Verbindung zu IT.NRW an", () => {
		const wrapper = mountView();

		expect(wrapper.find(".svws-headline").text()).toBe("Serververbindungen");
		expect(wrapper.findAll(".content-card--headline").map(h => h.text())).toEqual(["IT.NRW"]);
	});

	test("übergibt nur der Domäne mit vorhandenen Credentials diese an die Karte", () => {
		const wrapper = mountView(OAuthServiceDomain.IT_NRW);

		expect(wrapper.findAllComponents(CardSerververbindung).map(c => c.props("credentials") !== null)).toEqual([true]);
	});

	test("reicht das Anlegen mit der Domäne der Karte weiter und meldet den Erfolg", async () => {
		const cards = mountView().findAllComponents(CardSerververbindung);

		cards[0].vm.$emit("create", "meine-id", "geheim");
		await flushPromises();

		expect(state.addCredentials).toHaveBeenCalledWith(OAuthServiceDomain.IT_NRW, "meine-id", "geheim");
		expect(notificationsState.success).toHaveBeenCalledWith("Gespeichert", "Die Verbindung zu IT.NRW wurde angelegt.");
	});

	test("reicht das Löschen mit der Domäne der Karte weiter und meldet den Erfolg", async () => {
		const cards = mountView().findAllComponents(CardSerververbindung);

		cards[0].vm.$emit("delete");
		await flushPromises();

		expect(state.deleteCredentials).toHaveBeenCalledWith(OAuthServiceDomain.IT_NRW);
		expect(notificationsState.success).toHaveBeenCalledWith("Gelöscht", "Die Verbindung zu IT.NRW wurde gelöscht.");
	});

	test("meldet keinen Erfolg, wenn das Anlegen fehlschlägt", async () => {
		state.addCredentials.mockRejectedValueOnce(new Error("Es existiert bereits ein Datensatz zu dieser Domäne"));
		const wrapper = mountView();
		wrapper.vm.$.appContext.config.errorHandler = () => { /* Der Fehler wird hier erwartet. */ };

		wrapper.findAllComponents(CardSerververbindung)[0].vm.$emit("create", "meine-id", "geheim");
		await flushPromises();

		expect(notificationsState.success).not.toHaveBeenCalled();
	});

});
