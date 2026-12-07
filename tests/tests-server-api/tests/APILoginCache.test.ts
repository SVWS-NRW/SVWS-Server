import { backendURL } from "@testUtils/APIUtils";
import * as http from "node:http";
import * as https from "node:https";
import { afterAll, beforeAll, describe, expect, test } from "vitest";

/*
 * Der Anmelde-Cache darf das Verhalten der Anmeldung nicht verändern: Diese Tests müssen mit und ohne Cache
 * gleich ausgehen. Sie prüfen insbesondere, dass Änderungen an Benutzern sofort wirken, obwohl die Anmeldung
 * bei Folge-Requests aus dem Cache bedient wird.
 */

const schema = "GymAbi01";
const base = `${backendURL}/db/${schema}`;
const suffix = Date.now().toString(36);
const createdUserIds: number[] = [];

interface Reply { status: number, headers: http.IncomingHttpHeaders, body: string }

function basic(name: string, password: string, encoding: BufferEncoding = "utf8"): string {
	return "Basic " + Buffer.from(`${name}:${password}`, encoding).toString("base64");
}

const adminBasic = basic("Admin", "");

/** Sendet einen Request mit node:http(s), damit die Header (z.B. Content-Length beim DELETE mit Body) vollständig kontrolliert sind. */
function send(method: string, path: string, authorization: string, body?: unknown): Promise<Reply> {
	const u = new URL(base + path);
	const client = (u.protocol === "https:") ? https : http;
	const data = (body === undefined) ? undefined : JSON.stringify(body);
	const headers: Record<string, string> = { Authorization: authorization };
	if (data !== undefined) {
		headers["Content-Type"] = "application/json";
		headers["Content-Length"] = String(Buffer.byteLength(data));
	}
	return new Promise((resolve, reject) => {
		const req = client.request(u, { method, headers, rejectUnauthorized: false }, res => {
			let text = "";
			res.setEncoding("utf8");
			res.on("data", (c: string) => text += c);
			res.on("end", () => resolve({ status: res.statusCode ?? 0, headers: res.headers, body: text }));
		});
		req.on("error", reject);
		if (data !== undefined) {
			req.write(data);
		}
		req.end();
	});
}

const ownData = "/benutzer/angemeldet/daten";
const userList = "/benutzer/";	// nur mit der Kompetenz ADMIN

async function createUser(name: string, password: string): Promise<number> {
	const a = await send("POST", "/benutzer/new", adminBasic, { anzeigename: name, benutzername: name, password: password });
	expect(a.status, a.body).toBe(200);
	const id = JSON.parse(a.body).id as number;
	createdUserIds.push(id);
	return id;
}

/** Meldet den Benutzer mehrfach an, damit Folge-Requests (bei aktivem Cache) aus dem Cache bedient werden. */
async function loginRepeatedly(authorization: string, count = 3): Promise<void> {
	for (let i = 0; i < count; i++) {
		expect((await send("GET", ownData, authorization)).status).toBe(200);
	}
}

afterAll(async () => {
	if (createdUserIds.length > 0) {
		await send("DELETE", "/benutzer/remove", adminBasic, createdUserIds);
	}
});

describe("Anmelde-Cache", () => {

	test("Wiederholte Anmeldung liefert jedes Mal den richtigen Benutzer und setzt kein Cookie", async () => {
		const name = `cache-a-${suffix}`;
		const id = await createUser(name, "geheim");
		for (let i = 0; i < 3; i++) {
			const a = await send("GET", ownData, basic(name, "geheim"));
			expect(a.status).toBe(200);
			expect(JSON.parse(a.body).id).toBe(id);
			expect(JSON.parse(a.body).name).toBe(name);
			expect(a.headers["set-cookie"]).toBeUndefined();
		}
	});

	test("Ein falsches Passwort wird auch nach erfolgreichen Anmeldungen abgewiesen", async () => {
		const name = `cache-b-${suffix}`;
		await createUser(name, "geheim");
		await loginRepeatedly(basic(name, "geheim"));
		expect((await send("GET", ownData, basic(name, "falsch"))).status).toBe(401);
		expect((await send("GET", ownData, basic(name, ""))).status).toBe(401);
		expect((await send("GET", ownData, basic(name, "geheim"))).status).toBe(200);
	});

	test("Groß- und Kleinschreibung des Anmeldenamens werden wie beim Login ignoriert", async () => {
		const name = `cache-c-${suffix}`;
		await createUser(name, "geheim");
		await loginRepeatedly(basic(name, "geheim"));
		await loginRepeatedly(basic(name.toUpperCase(), "geheim"));
		await loginRepeatedly(basic(name, "geheim"));
	});

	test("Eine Passwortänderung durch den Admin wirkt sofort", async () => {
		const name = `cache-d-${suffix}`;
		const id = await createUser(name, "alt");
		await loginRepeatedly(basic(name, "alt"));
		expect((await send("POST", `/benutzer/${id}/password`, adminBasic, "neu")).status).toBe(204);
		expect((await send("GET", ownData, basic(name, "alt"))).status).toBe(401);
		await loginRepeatedly(basic(name, "neu"));
	});

	test("Eine eigene Passwortänderung nach dem Setzen eines SMTP-Kennworts gelingt (AES-Schlüssel stimmt)", async () => {
		const name = `cache-e-${suffix}`;
		const id = await createUser(name, "alt");
		const oldCredentials = basic(name, "alt");
		await loginRepeatedly(oldCredentials);
		const p = await send("PATCH", "/benutzer/angemeldet/daten/email", oldCredentials, { address: "lehrer@example.org", passwordSMTP: "smtp-geheim" });
		expect(p.status, p.body).toBe(204);
		await loginRepeatedly(oldCredentials);
		// Beim Ändern des eigenen Kennworts wird das SMTP-Kennwort mit dem AES-Schlüssel der Anmeldung entschlüsselt
		const w = await send("POST", `/benutzer/${id}/password`, oldCredentials, "neu");
		expect(w.status, w.body).toBe(204);
		expect((await send("GET", ownData, oldCredentials)).status).toBe(401);
		await loginRepeatedly(basic(name, "neu"));
	});

	test("Das Löschen eines Benutzers wirkt sofort", async () => {
		const name = `cache-f-${suffix}`;
		const id = await createUser(name, "geheim");
		await loginRepeatedly(basic(name, "geheim"));
		expect((await send("DELETE", "/benutzer/remove", adminBasic, [id])).status).toBe(200);
		createdUserIds.splice(createdUserIds.indexOf(id), 1);
		expect((await send("GET", ownData, basic(name, "geheim"))).status).toBe(401);
	});

	test("Eine Umbenennung wirkt sofort: alter Name abgewiesen, neuer Name angemeldet", async () => {
		const name = `cache-g-${suffix}`;
		const id = await createUser(name, "geheim");
		await loginRepeatedly(basic(name, "geheim"));
		expect((await send("POST", `/benutzer/${id}/anmeldename`, adminBasic, `${name}-neu`)).status).toBe(204);
		expect((await send("GET", ownData, basic(name, "geheim"))).status).toBe(401);
		const a = await send("GET", ownData, basic(`${name}-neu`, "geheim"));
		expect(a.status).toBe(200);
		expect(JSON.parse(a.body).name).toBe(`${name}-neu`);
	});

	test("Das Erteilen und Entziehen des Admin-Rechts wirkt sofort", async () => {
		const name = `cache-h-${suffix}`;
		const id = await createUser(name, "geheim");
		const credentials = basic(name, "geheim");
		await loginRepeatedly(credentials);
		expect((await send("GET", userList, credentials)).status).toBe(403);
		expect((await send("POST", `/benutzer/${id}/addAdmin`, adminBasic)).status).toBe(200);
		expect((await send("GET", userList, credentials)).status).toBe(200);
		expect((await send("DELETE", `/benutzer/${id}/removeAdmin`, adminBasic)).status).toBe(200);
		expect((await send("GET", userList, credentials)).status).toBe(403);
	});

	describe("Zugangsdaten in ISO-8859-1 (z.B. Schild 3)", () => {
		const name = `cache-i-${suffix}`;

		beforeAll(async () => {
			await createUser(name, "gehäim");
		});

		test("Ein Passwort mit Umlaut wird in ISO-8859-1 und in UTF-8 wiederholt akzeptiert", async () => {
			await loginRepeatedly(basic(name, "gehäim", "latin1"));
			await loginRepeatedly(basic(name, "gehäim", "utf8"));
			await loginRepeatedly(basic(name, "gehäim", "latin1"));
		});

		test("Ein falsches Passwort mit Umlaut wird in ISO-8859-1 abgewiesen", async () => {
			expect((await send("GET", ownData, basic(name, "gehöim", "latin1"))).status).toBe(401);
			expect((await send("GET", ownData, basic(name, "gehaim", "latin1"))).status).toBe(401);
		});
	});

});
