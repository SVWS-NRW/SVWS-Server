import { flushPromises, mount } from "@vue/test-utils";
import { describe, expect, test } from "vitest";

import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";
import SvwsUiTextInput from "@ui/ui/controls/SvwsUiTextInput.vue";

import CardSerververbindung from "~/components/einstellungen/serververbindungen/CardSerververbindung.vue";

function createCredentials(): OAuthCredentials {
	return Object.assign(new OAuthCredentials(), { id: 1, clientId: "gespeicherte-id", clientSecret: "*******" });
}

function mountCard(credentials: OAuthCredentials | null) {
	return mount(CardSerververbindung, { props: { title: "IT.NRW", credentials } });
}

async function enterValue(wrapper: ReturnType<typeof mountCard>, placeholder: string, value: string) {
	const field = wrapper.findAllComponents(SvwsUiTextInput).find(c => c.props("placeholder") === placeholder);
	if (field === undefined) {
		throw new Error(`Feld ${placeholder} nicht gefunden`);
	}
	await field.find("input").setValue(value);
}

/**
 * Prüft die Karte einer Serververbindung: Eingabefelder für Client-ID und Client-Secret sowie den passenden Button
 * zum Anlegen oder Löschen der Verbindung.
 */
describe("CardSerververbindung", () => {

	test("zeigt Client-ID als Textfeld und Client-Secret als Passwortfeld an", () => {
		const wrapper = mountCard(null);

		const fields = wrapper.findAllComponents(SvwsUiTextInput);
		expect(fields.map(f => f.props("placeholder"))).toEqual(["Client-ID", "Client-Secret"]);
		expect(fields.map(f => f.props("type"))).toEqual(["text", "password"]);
		expect(fields.map(f => f.props("reveal"))).toEqual([false, true]);
	});

	test("bietet ohne Verbindung das Anlegen an und sperrt den Button bei fehlenden Eingaben", async () => {
		const wrapper = mountCard(null);
		const button = wrapper.findComponent(SvwsUiButton);

		expect(button.text()).toBe("Verbindung anlegen");
		expect(button.props("disabled")).toBe(true);

		await enterValue(wrapper, "Client-ID", "meine-id");
		expect(button.props("disabled")).toBe(true);

		await enterValue(wrapper, "Client-Secret", "geheim");
		expect(button.props("disabled")).toBe(false);
	});

	test("meldet beim Anlegen Client-ID und Client-Secret", async () => {
		const wrapper = mountCard(null);
		await enterValue(wrapper, "Client-ID", "meine-id");
		await enterValue(wrapper, "Client-Secret", "geheim");

		await wrapper.findComponent(SvwsUiButton).trigger("click");

		expect(wrapper.emitted("create")).toEqual([["meine-id", "geheim"]]);
	});

	test("zeigt bei vorhandener Verbindung nur die Client-ID schreibgeschützt und bietet das Löschen an", async () => {
		const wrapper = mountCard(createCredentials());
		const button = wrapper.findComponent(SvwsUiButton);

		const fields = wrapper.findAllComponents(SvwsUiTextInput);
		expect(fields).toHaveLength(1);
		expect(fields[0].props()).toMatchObject({ placeholder: "Client-ID", readonly: true, modelValue: "gespeicherte-id" });
		expect(button.text()).toBe("Verbindung löschen");

		await button.trigger("click");

		expect(wrapper.emitted("delete")).toHaveLength(1);
	});

	test("verwirft die Eingaben nach dem Anlegen, damit sie nach dem Löschen nicht wieder erscheinen", async () => {
		const wrapper = mountCard(null);
		await enterValue(wrapper, "Client-ID", "meine-id");
		await enterValue(wrapper, "Client-Secret", "geheim");

		await wrapper.setProps({ credentials: createCredentials() });
		await wrapper.setProps({ credentials: null });
		await flushPromises();

		const fields = wrapper.findAllComponents(SvwsUiTextInput);
		expect(fields.map(f => f.find("input").element.value)).toEqual(["", ""]);
		expect(wrapper.findComponent(SvwsUiButton).props("disabled")).toBe(true);
	});

});
