import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";
import { ServerMode } from "@core/core/types/ServerMode";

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

const benutzer = vi.hoisted(() => ({
	benutzerHatKompetenz: vi.fn<(kompetenz: BenutzerKompetenz) => boolean>(),
}));

const serverState = vi.hoisted(() => ({ mode: null as unknown as ServerMode }));

vi.mock("@ui/states/ServerState", () => ({
	useServerState: () => serverState,
}));

vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => benutzer,
}));

vi.mock("@ui/states/SerververbindungenState", () => ({
	useSerververbindungenState: () => state,
}));

vi.mock("@ui/states/NotificationsState", () => ({
	useNotificationsState: () => notificationsState,
}));

function setKompetenzen(...kompetenzen: BenutzerKompetenz[]) {
	benutzer.benutzerHatKompetenz.mockImplementation((kompetenz: BenutzerKompetenz) => kompetenzen.includes(kompetenz));
}

function mountView(existingDomain: OAuthServiceDomain | null = null) {
	state.getCredentials.mockImplementation((domain: OAuthServiceDomain) => (domain === existingDomain) ? new OAuthCredentials() : null);
	return mount(SerververbindungenApp);
}

/**
 * Prüft die Seite für die Serververbindungen: Sie zeigt die Karten für IT.NRW und schulbewerbung.de
 * (je nach Kompetenz) und reicht Anlegen und Löschen mit der passenden Domäne an den State weiter.
 */
describe("SerververbindungenApp", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		setKompetenzen(BenutzerKompetenz.IT_NRW_ADMINISTRIEREN, BenutzerKompetenz.ADMIN);
		serverState.mode = ServerMode.DEV;
	});

	test("zeigt die Überschrift und die Verbindungen zu IT.NRW und schulbewerbung.de an", () => {
		const wrapper = mountView();

		expect(wrapper.find(".svws-headline").text()).toBe("Serververbindungen");
		expect(wrapper.findAll(".content-card--headline").map(h => h.text())).toEqual(["IT.NRW", "schulbewerbung.de"]);
	});

	test("blendet schulbewerbung.de für Benutzer ohne die Kompetenz ADMIN aus", () => {
		setKompetenzen(BenutzerKompetenz.IT_NRW_ADMINISTRIEREN);

		const wrapper = mountView();

		expect(wrapper.findAll(".content-card--headline").map(h => h.text())).toEqual(["IT.NRW"]);
	});

	test("blendet IT.NRW für Benutzer ohne die Kompetenz IT_NRW_ADMINISTRIEREN aus", () => {
		setKompetenzen(BenutzerKompetenz.ADMIN);

		const wrapper = mountView();

		expect(wrapper.findAll(".content-card--headline").map(h => h.text())).toEqual(["schulbewerbung.de"]);
	});

	test.each([ServerMode.STABLE, ServerMode.BETA, ServerMode.ALPHA])("blendet die Verbindungen im Server-Modus %s aus, da sie erst ab DEV angeboten werden", (mode: ServerMode) => {
		serverState.mode = mode;

		const wrapper = mountView();

		expect(wrapper.findAllComponents(CardSerververbindung)).toHaveLength(0);
		expect(wrapper.find(".content-card--headline").text()).toBe("Keine administrierbaren Serververbindungen vorhanden");
	});

	test("zeigt Benutzern ohne passende Kompetenz keine Verbindung an", () => {
		setKompetenzen();

		const wrapper = mountView();

		expect(wrapper.findAllComponents(CardSerververbindung)).toHaveLength(0);
	});

	test("übergibt nur der Domäne mit vorhandenen Credentials diese an die Karte", () => {
		const wrapper = mountView(OAuthServiceDomain.IT_NRW);

		expect(wrapper.findAllComponents(CardSerververbindung).map(c => c.props("credentials") !== null)).toEqual([true, false]);
	});

	test("übergibt der Karte schulbewerbung.de ihre Credentials, wenn nur für diese Domäne welche vorhanden sind", () => {
		const wrapper = mountView(OAuthServiceDomain.SCHULBEWERBUNG);

		expect(wrapper.findAllComponents(CardSerververbindung).map(c => c.props("credentials") !== null)).toEqual([false, true]);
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

	test("reicht Anlegen und Löschen der Karte schulbewerbung.de mit der Domäne SCHULBEWERBUNG weiter", async () => {
		const cards = mountView().findAllComponents(CardSerververbindung);

		cards[1].vm.$emit("create", "meine-id", "geheim");
		cards[1].vm.$emit("delete");
		await flushPromises();

		expect(state.addCredentials).toHaveBeenCalledWith(OAuthServiceDomain.SCHULBEWERBUNG, "meine-id", "geheim");
		expect(state.deleteCredentials).toHaveBeenCalledWith(OAuthServiceDomain.SCHULBEWERBUNG);
		expect(notificationsState.success).toHaveBeenCalledWith("Gespeichert", "Die Verbindung zu schulbewerbung.de wurde angelegt.");
		expect(notificationsState.success).toHaveBeenCalledWith("Gelöscht", "Die Verbindung zu schulbewerbung.de wurde gelöscht.");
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
