import SSchemaNeuRestore from "@admin/components/schemaneu/SSchemaNeuRestore.vue";
import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

function mountView() {
	return mount(SSchemaNeuRestore, {
		props: {
			importSchema: vi.fn(),
			setStatus: vi.fn(),
			loading: false,
			validatorUsername: () => true,
			isOpen: true,
		},
		global: { stubs: { teleport: true } },
	});
}

/**
 * Prüft das Anlegen eines neuen Schemas aus einem Backup: Neben einer SQLite-Datei kann auch eine
 * ZIP-Datei mit einer SQLite-Datei hochgeladen werden, wie beim Wiederherstellen in ein vorhandenes Schema.
 */
describe("SSchemaNeuRestore", () => {

	test("Der Datei-Dialog erlaubt SQLite- und ZIP-Dateien", () => {
		expect(mountView().find("input[type='file']").attributes("accept")).toBe(".sqlite,.zip");
	});

	test("Der Hinweis nennt beide Dateiformate", () => {
		expect(mountView().text()).toContain("SQLite-Datenbank (.sqlite oder .zip) hochladen");
	});

});
