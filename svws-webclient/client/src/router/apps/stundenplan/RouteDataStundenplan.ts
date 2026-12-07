import type { RouteParamsRawGeneric } from "vue-router";

import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { Raum } from "@core/core/data/schule/Raum";
import { Stundenplan } from "@core/core/data/stundenplan/Stundenplan";
import { StundenplanAufsichtsbereich } from "@core/core/data/stundenplan/StundenplanAufsichtsbereich";
import { StundenplanJahrgang } from "@core/core/data/stundenplan/StundenplanJahrgang";
import type { StundenplanKalenderwochenzuordnung } from "@core/core/data/stundenplan/StundenplanKalenderwochenzuordnung";
import { StundenplanKonfiguration } from "@core/core/data/stundenplan/StundenplanKonfiguration";
import type { StundenplanListeEintrag } from "@core/core/data/stundenplan/StundenplanListeEintrag";
import { StundenplanPausenaufsicht } from "@core/core/data/stundenplan/StundenplanPausenaufsicht";
import type { StundenplanPausenaufsichtBereichUpdate } from "@core/core/data/stundenplan/StundenplanPausenaufsichtBereichUpdate";
import { StundenplanPausenzeit } from "@core/core/data/stundenplan/StundenplanPausenzeit";
import { StundenplanRaum } from "@core/core/data/stundenplan/StundenplanRaum";
import { StundenplanUnterricht } from "@core/core/data/stundenplan/StundenplanUnterricht";
import type { StundenplanZeitraster } from "@core/core/data/stundenplan/StundenplanZeitraster";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import type { Wochentag } from "@core/core/types/Wochentag";
import { StundenplanManager } from "@core/core/utils/stundenplan/StundenplanManager";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";
import { StundenplanListeManager } from "@ui/ui/manager/stundenplan/StundenplanListeManager";
import { StundenplanUnterrichtListeManager } from "@ui/ui/manager/stundenplan/StundenplanUnterrichtListeManager";
import { ViewType } from "@ui/ui/nav/ViewType";

import { api } from "~/router/Api";
import { routeStundenplan } from "~/router/apps/stundenplan/RouteStundenplan";
import { routeStundenplanNeu } from "~/router/apps/stundenplan/RouteStundenplanNeu";
import { RouteDataAuswahl, type RouteStateAuswahlInterface } from "~/router/RouteDataAuswahl";
import { RouteManager } from "~/router/RouteManager";
import { abschnittStateImpl } from "~/states/AbschnittStateImpl";
import { configStateImpl } from "~/states/ConfigStateImpl";
import { schuleStateImpl } from "~/states/SchuleStateImpl";

import { routeKatalogAufsichtsbereiche } from "./kataloge/RouteKatalogAufsichtsbereiche";
import { routeKatalogPausenzeiten } from "./kataloge/RouteKatalogPausenzeiten";
import { routeKatalogRaeume } from "./kataloge/RouteKatalogRaeume";
import { routeStundenplanDaten } from "./RouteStundenplanDaten";
import { routeStundenplanGruppenprozesse } from "./RouteStundenplanGruppenprozesse";

interface RouteStateStundenplan extends RouteStateAuswahlInterface<StundenplanListeManager> {
	stundenplanUnterrichtListeManager: StundenplanUnterrichtListeManager | undefined;
	listRaeume: List<Raum>;
	listPausenzeiten: List<StundenplanPausenzeit>;
	listAufsichtsbereiche: List<StundenplanAufsichtsbereich>;
	listJahrgaenge: List<JahrgangsDaten>;
	listLehrer: List<LehrerListeEintrag>;
	selected: Wochentag | number | StundenplanZeitraster | StundenplanPausenzeit | undefined;
}

const createDefaultState = (): RouteStateStundenplan => ({
	idSchuljahresabschnitt: -1,
	manager: undefined,
	stundenplanUnterrichtListeManager: undefined,
	listRaeume: new ArrayList(),
	listPausenzeiten: new ArrayList(),
	listAufsichtsbereiche: new ArrayList(),
	listJahrgaenge: new ArrayList(),
	listLehrer: new ArrayList(),
	selected: undefined,
	view: routeStundenplanDaten,
	activeViewType: ViewType.DEFAULT,
});

export class RouteDataStundenplan extends RouteDataAuswahl<StundenplanListeManager, RouteStateStundenplan> {

	public constructor() {
		super(createDefaultState, { gruppenprozesse: routeStundenplanGruppenprozesse, hinzufuegen: routeStundenplanNeu });
	}

	protected async createManager(idSchuljahresabschnitt: number): Promise<Partial<RouteStateStundenplan>> {
		const schuljahresabschnitt = abschnittStateImpl.getOrNull(idSchuljahresabschnitt);
		if (schuljahresabschnitt === null) {
			throw new DeveloperNotificationException('Es ist kein gültiger Schuljahresabschnitt ausgewählt');
		}
		// Lade die Kataloge und erstelle den Manager
		const listStundenplaene = await api.server.getStundenplanlisteFuerAbschnitt(api.schema, idSchuljahresabschnitt);
		const manager = new StundenplanListeManager(idSchuljahresabschnitt, abschnittStateImpl.auswahl.id, abschnittStateImpl.alle,
			schuleStateImpl.schulform, listStundenplaene, true);
		const auswahl = (listStundenplaene.size() > 0) ? listStundenplaene.get(0) : manager.getStundenplanVorlage();
		const katalogDaten = await this.ladeVorlagenInternal();
		const state = <Partial<RouteStateStundenplan>>{ manager, ...katalogDaten };
		manager.setDaten(await this.ladeDaten(auswahl, state));
		return state;
	}

	public addID(param: RouteParamsRawGeneric, id: number): void {
		param.id = id;
	}

	public async ladeDaten(auswahl: StundenplanListeEintrag | null, state: Partial<RouteStateStundenplan>): Promise<StundenplanManager | null> {
		if (auswahl === null) {
			return null;
		} else if (auswahl.id < 0) {
			const stundenplan = new Stundenplan();
			stundenplan.id = -1;
			stundenplan.raeume = this.listRaeume;
			stundenplan.pausenzeiten = this.listPausenzeiten;
			stundenplan.aufsichtsbereiche = this.listAufsichtsbereiche;
			stundenplan.gueltigAb = "1979-07-10";
			stundenplan.gueltigBis = "2050-09-29";
			const stundenplanManager = new StundenplanManager(stundenplan, new ArrayList(), new ArrayList(), null);
			stundenplanManager.stundenplanKonfigSet(this.settingsDefaults);
			return stundenplanManager;
		}
		const daten = await api.server.getStundenplan(api.schema, auswahl.id);
		const unterrichtsdaten = await api.server.getStundenplanUnterrichte(api.schema, auswahl.id);
		const pausenaufsichten = await api.server.getStundenplanPausenaufsichten(api.schema, auswahl.id);
		const unterrichtsverteilung = await api.server.getStundenplanUnterrichtsverteilung(api.schema, auswahl.id);
		const stundenplanManager = new StundenplanManager(daten, unterrichtsdaten, pausenaufsichten, unterrichtsverteilung);
		stundenplanManager.stundenplanKonfigSet(this.settingsDefaults);
		const stundenplanUnterrichtListeManager = new StundenplanUnterrichtListeManager(schuleStateImpl.schulform, stundenplanManager, abschnittStateImpl.alle, daten.idSchuljahresabschnitt);
		if (this._state.value.stundenplanUnterrichtListeManager !== undefined) {
			stundenplanUnterrichtListeManager.useFilter(this._state.value.stundenplanUnterrichtListeManager);
		}
		state.stundenplanUnterrichtListeManager = stundenplanUnterrichtListeManager;
		return stundenplanManager;
	}

	public async reloadVorlagen(): Promise<void> {
		const katalogDaten = await this.ladeVorlagenInternal();
		this.setPatchedState(katalogDaten);
	}

	private async ladeVorlagenInternal(): Promise<{ listRaeume: List<Raum>;
		listPausenzeiten: List<StundenplanPausenzeit>;
		listAufsichtsbereiche: List<StundenplanAufsichtsbereich>;
		listJahrgaenge: List<JahrgangsDaten>;
		listLehrer: List<LehrerListeEintrag> }> {
		const listRaeume = await api.server.getRaeume(api.schema);
		const listPausenzeiten = await api.server.getPausenzeiten(api.schema);
		const listAufsichtsbereiche = await api.server.getAufsichtsbereiche(api.schema);
		const listJahrgaenge = await api.server.getJahrgaenge(api.schema);
		const listLehrer = await api.server.getLehrer(api.schema);
		return { listRaeume, listPausenzeiten, listAufsichtsbereiche, listJahrgaenge, listLehrer };
	}

	protected async doPatch(data: Partial<any>, id: number): Promise<boolean> {
		await api.server.patchStundenplan(data, api.schema, this.manager.auswahl().id);
		const daten = this.manager.daten().getStundenplan();
		Object.assign(daten, data);
		this.manager.daten().setStundenplan(daten);
		if (data.wochenTypModell !== undefined) {
			this.manager.daten().stundenplanSetWochenTypModell(data.wochenTypModell);
		}
		if (data.bezeichnungStundenplan !== undefined) {
			this.manager.auswahl().bezeichnung = data.bezeichnungStundenplan;
		}
		if (data.gueltigAb !== undefined) {
			this.manager.auswahl().gueltigAb = data.gueltigAb;
		}
		if (data.gueltigBis !== undefined) {
			this.manager.auswahl().gueltigBis = data.gueltigBis;
		}
		if (data.aktiv !== undefined) {
			this.manager.auswahl().aktiv = data.aktiv;
		}
		if (!this.manager.daten().kalenderwochenzuordnungGetMengeUngueltige().isEmpty()) {
			const ids = new ArrayList<number>();
			for (const z of this.manager.daten().kalenderwochenzuordnungGetMengeUngueltige()) {
				ids.add(z.id);
			}
			const res = await api.server.deleteStundenplanKalenderwochenzuordnungen(ids, api.schema, this.manager.auswahl().id);
			this.manager.daten().kalenderwochenzuordnungRemoveAll(res);
		}
		this.commit();
		return true;
	}
	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return await api.server.deleteStundenplaene(ids, api.schema);
	}
	protected deleteMessage(id: number, stundenplan: StundenplanListeEintrag): string {
		return `Stundenplan ${stundenplan.bezeichnung} (ID: ${id}) wurde erfolgreich gelöscht.`;
	}

	get stundenplanUnterrichtListeManager(): StundenplanUnterrichtListeManager {
		if (this._state.value.stundenplanUnterrichtListeManager === undefined) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: stundenplanUnterrichtListeManager nicht initialisiert");
		}
		return this._state.value.stundenplanUnterrichtListeManager;
	}

	private updateStundenplanUnterrichtListeManager(): void {
		if (!this.manager.hasDaten()) {
			this._state.value.stundenplanUnterrichtListeManager = undefined;
			return;
		}
		const stundenplanUnterrichtListeManager = new StundenplanUnterrichtListeManager(schuleStateImpl.schulform, this.manager.daten(), abschnittStateImpl.alle, this.manager.daten().getIDSchuljahresabschnitt());
		if (this._state.value.stundenplanUnterrichtListeManager !== undefined) {
			stundenplanUnterrichtListeManager.useFilter(this._state.value.stundenplanUnterrichtListeManager);
		}
		this._state.value.stundenplanUnterrichtListeManager = stundenplanUnterrichtListeManager;
	}

	get listRaeume(): List<Raum> {
		return this._state.value.listRaeume;
	}

	get listPausenzeiten(): List<StundenplanPausenzeit> {
		return this._state.value.listPausenzeiten;
	}

	get listAufsichtsbereiche(): List<StundenplanAufsichtsbereich> {
		return this._state.value.listAufsichtsbereiche;
	}

	get listJahrgaenge(): List<JahrgangsDaten> {
		return this._state.value.listJahrgaenge;
	}

	get listLehrer(): List<LehrerListeEintrag> {
		return this._state.value.listLehrer;
	}

	get selected(): Wochentag | number | StundenplanZeitraster | StundenplanPausenzeit | undefined {
		return this._state.value.selected;
	}

	get settingsDefaults(): StundenplanKonfiguration {
		const json = configStateImpl.config.getValue("stundenplan.settings.defaults");
		return StundenplanKonfiguration.transpilerFromJSON(json);
	}

	setSettingsDefaults = async (value: StundenplanKonfiguration) => {
		const json = StundenplanKonfiguration.transpilerToJSON(value);
		await configStateImpl.config.setValue('stundenplan.settings.defaults', json);
	};

	get doppelstundenmodus(): boolean {
		return configStateImpl.config.getValue("stundenplan.klassen.doppelstundenmodus") === 'true';
	}

	setDoppelstundenmodus = async (value: boolean) => {
		await configStateImpl.config.setValue('stundenplan.klassen.doppelstundenmodus', value ? 'true' : 'false');
	};

	public setSelection = (selected: Wochentag | number | StundenplanZeitraster | StundenplanPausenzeit | undefined) => {
		this.setPatchedState({ selected });
	};

	add = async (partial: Partial<Stundenplan>): Promise<void> => {
		const neu = await api.server.addStundenplan({ ...partial, idSchuljahresabschnitt: abschnittStateImpl.auswahl.id }, api.schema);
		await this.loadAfterAdd(neu.id);
	};

	getStundenplanListeEintragVorgaengerabschnitt = async () => {
		if ((abschnittStateImpl.auswahl.abschnitt < 2) || (abschnittStateImpl.auswahl.idVorigerAbschnitt === null)) {
			return new ArrayList<StundenplanListeEintrag>();
		}
		return new ArrayList<StundenplanListeEintrag>(await api.server.getStundenplanlisteFuerAbschnitt(api.schema, abschnittStateImpl.auswahl.idVorigerAbschnitt));
	};

	addAsCopy = async (partial: Partial<Stundenplan>, idFromStundenplan: number): Promise<LongIdOperationResponse> => {
		return await api.server.addStundenplanAsCopy({ ...partial, idSchuljahresabschnitt: abschnittStateImpl.auswahl.id }, api.schema, idFromStundenplan);
	};

	loadAfterAdd = async (idNeu: number): Promise<void> => {
		await this.setSchuljahresabschnitt(this._state.value.idSchuljahresabschnitt, true);
		await this.gotoDefaultView(idNeu);
	};


	deleteKalenderwochenzuordnungen = async () => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			if (!this.manager.daten().kalenderwochenzuordnungGetMengeUngueltige().isEmpty()) {
				const ids = new ArrayList<number>();
				for (const z of this.manager.daten().kalenderwochenzuordnungGetMengeUngueltige()) {
					ids.add(z.id);
				}
				const res = await api.server.deleteStundenplanKalenderwochenzuordnungen(ids, api.schema, this.manager.auswahl().id);
				this.manager.daten().kalenderwochenzuordnungRemoveAll(res);
			}
		});
	};

	patchKalenderwochenzuordnungen = async (data: List<StundenplanKalenderwochenzuordnung>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listHinzuzufuegen = new ArrayList<Partial<StundenplanKalenderwochenzuordnung>>();
			const listPatch = new ArrayList<StundenplanKalenderwochenzuordnung>();
			for (const e of data) {
				if (e.id < 0) {
					const ee = e.clone() as Partial<StundenplanKalenderwochenzuordnung>;
					delete ee.id;
					listHinzuzufuegen.add(ee);
				} else {
					listPatch.add(e);
				}
			}
			if (!listPatch.isEmpty()) {
				await api.server.patchStundenplanKalenderwochenzuordnungen(listPatch, api.schema, this.manager.auswahl().id);
				this.manager.daten().kalenderwochenzuordnungPatchAll(listPatch);
			}
			if (!listHinzuzufuegen.isEmpty()) {
				const resHinzufuegen = await api.server.addStundenplanKalenderwochenzuordnungen(listHinzuzufuegen, api.schema, this.manager.auswahl().id);
				this.manager.daten().kalenderwochenzuordnungAddAll(resHinzufuegen);
			}
			this.commit();
		});
	};

	addRaum = async (raum: Partial<StundenplanRaum>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		if ((raum.kuerzel === undefined) || this.manager.daten().raumExistsByKuerzel(raum.kuerzel)) {
			throw new UserNotificationException('Ein Raum mit diesem Kürzel existiert bereits');
		}
		await useApiStatusState().call(async () => {
			delete raum.id;
			const _raum = await api.server.addStundenplanRaum(raum, api.schema, this.manager.auswahl().id);
			this.manager.daten().raumAdd(_raum);
			this.commit();
		});
	};

	patchRaum = async (data: Partial<StundenplanRaum>, id: number) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		if ((data.groesse !== undefined) && (data.groesse < 1)) {
			throw new UserNotificationException("Ein Raum muss mindestens eine Größe von 1 haben.");
		}
		await useApiStatusState().call(async () => {
			const raum = this.manager.daten().raumGetByIdOrException(id);
			// setze das Kürzel auf das bisherige, damit kein Fehler geworfen wird.
			data.kuerzel ??= raum.kuerzel;
			delete data.id;
			await api.server.patchStundenplanRaum(data, api.schema, id);
			this.manager.daten().raumPatchAttributes(Object.assign(raum, data));
			this.commit();
		});
	};

	removeRaeume = async (raeume: Iterable<StundenplanRaum>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listID = new ArrayList<number>();
			for (const raum of raeume) {
				listID.add(raum.id);
			}
			const list = await api.server.deleteStundenplanRaeume(listID, api.schema, this.manager.auswahl().id);
			this.manager.daten().raumRemoveAll(list);
			if (this.selected instanceof StundenplanRaum && list.contains(this.selected)) {
				this._state.value.selected = undefined;
			}
			this.commit();
		});
	};

	raeumeSyncToVorlage = async (raeume: Iterable<StundenplanRaum>) => {
		const neu = new ArrayList<Partial<Raum>>();
		outer: for (const r of raeume) {
			const { id, ...partial } = r;
			for (const kr of this.listRaeume) {
				if (kr.kuerzel === r.kuerzel) {
					await api.server.patchRaum({ beschreibung: partial.beschreibung, groesse: partial.groesse }, api.schema, kr.id);
					Object.assign(kr, partial);
					break outer;
				}
			}
			neu.add(partial);
		}
		const liste = await api.server.addRaeume(neu, api.schema);
		this.listRaeume.addAll(liste);
		this.commit();
	};

	raeumeSyncToStundenplan = async (raeume: Iterable<Raum>) => {
		const stundenplanId = this.manager.auswahlID();
		if (stundenplanId === null) {
			return;
		}
		const neu = new ArrayList<Partial<Raum>>();
		for (const r of raeume) {
			const { id, ...partial } = r;
			const kr = this.manager.daten().raumGetByKuerzelOrNull(r.kuerzel);
			if (kr !== null) {
				await api.server.patchStundenplanRaum({ beschreibung: partial.beschreibung, groesse: partial.groesse }, api.schema, kr.id);
				Object.assign(kr, partial);
				this.manager.daten().raumPatchAttributes(kr);
				break;
			}
			neu.add(partial);
		}
		const liste = await api.server.addStundenplanRaeume(neu, api.schema, stundenplanId);
		this.manager.daten().raumAddAll(liste);
		this.commit();
	};

	addPausenzeiten = async (pausenzeiten: Iterable<Partial<StundenplanPausenzeit>>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const list = new ArrayList<Partial<StundenplanPausenzeit>>();
			for (const p of pausenzeiten) {
				if ((p.wochentag !== undefined) && (p.beginn !== undefined) && (p.ende !== undefined)) {
					delete p.id;
					list.add(p);
				}
			}
			const _pausenzeiten = await api.server.addStundenplanPausenzeiten(list, api.schema, this.manager.auswahl().id);
			this.manager.daten().pausenzeitAddAll(_pausenzeiten);
			this.commit();
		});
	};

	patchPausenzeit = async (pausenzeit: Partial<StundenplanPausenzeit>, id: number) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			await api.server.patchStundenplanPausenzeit(pausenzeit, api.schema, id);
			const _pausenzeit = this.manager.daten().pausenzeitGetByIdOrException(id);
			this.manager.daten().pausenzeitPatchAttributes(Object.assign(_pausenzeit, pausenzeit));
			this.commit();
		});
	};

	removePausenzeiten = async (pausenzeiten: Iterable<StundenplanPausenzeit>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listID = new ArrayList<number>();
			for (const pausenzeit of pausenzeiten) {
				listID.add(pausenzeit.id);
			}
			if (!listID.isEmpty()) {
				const list = await api.server.deleteStundenplanPausenzeiten(listID, api.schema, this.manager.auswahl().id);
				this.manager.daten().pausenzeitRemoveAll(list);
				if (this.selected instanceof StundenplanPausenzeit && list.contains(this.selected)) {
					this._state.value.selected = undefined;
				}
				this.commit();
			}
		});
	};

	pausenzeitenSyncToVorlage = async (pausenzeiten: Iterable<StundenplanPausenzeit>) => {
		const neu = new ArrayList<Partial<StundenplanPausenzeit>>();
		for (const { id, ...partial } of pausenzeiten) {
			neu.add(partial);
		}
		const liste = await api.server.addPausenzeiten(neu, api.schema);
		this.listPausenzeiten.addAll(liste);
		this.commit();
	};

	pausenzeitenSyncToStundenplan = async (pausenzeiten: Iterable<StundenplanPausenzeit>) => {
		const stundenplanId = this.manager.auswahlID();
		if (stundenplanId === null) {
			return;
		}
		const neu = new ArrayList<Partial<StundenplanPausenzeit>>();
		for (const { id, ...partial } of pausenzeiten) {
			neu.add(partial);
		}
		const liste = await api.server.addStundenplanPausenzeiten(neu, api.schema, stundenplanId);
		this.manager.daten().pausenzeitAddAll(liste);
		this.commit();
	};

	updateAufsichtBereich = async (update: StundenplanPausenaufsichtBereichUpdate, idPausenzeit?: number, idLehrer?: number) => {
		if (update.listEntfernen.isEmpty() && update.listHinzuzufuegen.isEmpty()) {
			return;
		}
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			/** Der folgende Teil ist falsch, weil von einer einzigen Pausenzeit und einem einzigen Lehrer ausgegangen wird. Daher ist auch nur ein Element in der List zulässig. */
			const listAdd = new ArrayList<Partial<StundenplanPausenaufsicht>>();
			for (const aufsichtsbereich of update.listHinzuzufuegen) {
				if ((aufsichtsbereich.idPausenaufsicht < 0) && (idPausenzeit !== undefined) && (idLehrer !== undefined)) {
					const aufsichtNeu: Partial<StundenplanPausenaufsicht> = new StundenplanPausenaufsicht();
					aufsichtNeu.idPausenzeit = idPausenzeit;
					aufsichtNeu.idLehrer = idLehrer;
					delete aufsichtNeu.id;
					listAdd.add(aufsichtNeu);
					// Abbrechen, damit nicht zu viele gleiche angelegt werden.
					break;
				}
			}
			if (!listAdd.isEmpty()) {
				const res = await api.server.addStundenplanPausenaufsichten(listAdd, api.schema, this.manager.auswahl().id);
				this.manager.daten().pausenaufsichtAddAll(res);
				if (res.size() > 0) {
					const aufsichtErstellt = res.get(0);
					for (const aufsichtsbereich of update.listHinzuzufuegen) {
						if (aufsichtsbereich.idPausenaufsicht < 0) {
							aufsichtsbereich.idPausenaufsicht = aufsichtErstellt.id;
						}
					}
				}
			}
			const res = await api.server.updateStundenplanPausenaufsichtenBereiche(update, api.schema, this.manager.auswahl().id);
			this.manager.daten().pausenaufsichtbereichRemoveAll(update.listEntfernen);
			this.manager.daten().pausenaufsichtbereichAddAll(res);
			const listRemove = new ArrayList<number>();
			for (const aufsicht of this.manager.daten().pausenaufsichtGetMengeAsList()) {
				if (aufsicht.bereiche.isEmpty()) {
					listRemove.add(aufsicht.id);
				}
			}
			await api.server.deleteStundenplanPausenaufsichten(listRemove, api.schema, this.manager.auswahl().id);
			this.manager.daten().pausenaufsichtRemoveAllById(listRemove);
			this.commit();
		});
	};

	addAufsicht = async (data: Partial<StundenplanPausenaufsicht>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const pausenaufsicht = await api.server.addStundenplanPausenaufsicht(data, api.schema, this.manager.auswahl().id);
			this.manager.daten().pausenaufsichtAdd(pausenaufsicht);
			this.commit();
		});
	};

	removeAufsicht = async (aufsichtID: number) => {
		await useApiStatusState().call(async () => {
			const pausenaufsicht = await api.server.deleteStundenplanPausenaufsicht(api.schema, aufsichtID);
			this.manager.daten().pausenaufsichtRemoveById(pausenaufsicht.id);
			this.commit();
		});
	};

	patchAufsicht = async (aufsicht: Partial<StundenplanPausenaufsicht>, id: number) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const _aufsicht = this.manager.daten().pausenaufsichtGetByIdOrException(id);
			await api.server.patchStundenplanPausenaufsicht(aufsicht, api.schema, this.manager.auswahl().id, id);
			this.manager.daten().pausenaufsichtPatchAttributes(Object.assign(_aufsicht, aufsicht));
			this.commit();
		});
	};

	addAufsichtsbereich = async (aufsichtsbereich: Partial<StundenplanAufsichtsbereich>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		if ((aufsichtsbereich.kuerzel === undefined) || this.manager.daten().aufsichtsbereichExistsByKuerzel(aufsichtsbereich.kuerzel)) {
			throw new UserNotificationException('Eine Aufsichtsbereich mit diesem Kürzel existiert bereits');
		}
		await useApiStatusState().call(async () => {
			delete aufsichtsbereich.id;
			const _aufsichtsbereich = await api.server.addStundenplanAufsichtsbereich(aufsichtsbereich, api.schema, this.manager.auswahl().id);
			this.manager.daten().aufsichtsbereichAdd(_aufsichtsbereich);
			this.commit();
		});
	};

	patchAufsichtsbereich = async (aufsichtsbereich: Partial<StundenplanAufsichtsbereich>, id: number) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const _aufsichtsbereich = this.manager.daten().aufsichtsbereichGetByIdOrException(id);
			aufsichtsbereich.kuerzel ??= _aufsichtsbereich.kuerzel;
			await api.server.patchStundenplanAufsichtsbereich(aufsichtsbereich, api.schema, id);
			this.manager.daten().aufsichtsbereichPatchAttributes(Object.assign(_aufsichtsbereich, aufsichtsbereich));
			this.commit();
		});
	};

	removeAufsichtsbereiche = async (aufsichtsbereiche: Iterable<StundenplanAufsichtsbereich>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listID = new ArrayList<number>();
			for (const aufsichtsbereich of aufsichtsbereiche) {
				listID.add(aufsichtsbereich.id);
			}
			const list = await api.server.deleteStundenplanAufsichtsbereiche(listID, api.schema, this.manager.auswahl().id);
			this.manager.daten().aufsichtsbereichRemoveAll(list);
			if (this.selected instanceof StundenplanAufsichtsbereich && list.contains(this.selected)) {
				this._state.value.selected = undefined;
			}
			this.commit();
		});
	};

	aufsichtsbereicheSyncToVorlage = async (aufsichtsbereiche: Iterable<StundenplanAufsichtsbereich>) => {
		const neu = new ArrayList<Partial<StundenplanAufsichtsbereich>>();
		outer: for (const a of aufsichtsbereiche) {
			const { id, ...partial } = a;
			for (const ka of this.listAufsichtsbereiche) {
				if (ka.kuerzel === a.kuerzel) {
					await api.server.patchAufsichtsbereich({ beschreibung: partial.beschreibung }, api.schema, ka.id);
					Object.assign(ka, partial);
					break outer;
				}
			}
			neu.add(partial);
		}
		const liste = await api.server.addAufsichtsbereiche(neu, api.schema);
		this.listAufsichtsbereiche.addAll(liste);
		this.commit();
	};

	aufsichtsbereicheSyncToStundenplan = async (aufsichtsbereiche: Iterable<StundenplanAufsichtsbereich>) => {
		const stundenplanId = this.manager.auswahlID();
		if (stundenplanId === null) {
			return;
		}
		const neu = new ArrayList<Partial<StundenplanAufsichtsbereich>>();
		for (const a of aufsichtsbereiche) {
			const { id, ...partial } = a;
			const ka = this.manager.daten().aufsichtsbereichGetByKuerzelOrNull(a.kuerzel);
			if (ka !== null) {
				await api.server.patchStundenplanAufsichtsbereich({ beschreibung: partial.beschreibung }, api.schema, ka.id);
				Object.assign(ka, partial);
				this.manager.daten().aufsichtsbereichPatchAttributes(ka);
				break;
			}
			neu.add(partial);
		}
		const liste = await api.server.addStundenplanAufsichtsbereiche(neu, api.schema, stundenplanId);
		this.manager.daten().aufsichtsbereichAddAll(liste);
		this.commit();
	};

	addZeitraster = async (zeitraster: Iterable<Partial<StundenplanZeitraster>>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const list = new ArrayList<Partial<StundenplanZeitraster>>();
			for (const z of zeitraster) {
				delete z.id;
				list.add(z);
			}
			const res = await api.server.addStundenplanZeitrasterEintraege(list, api.schema, this.manager.auswahl().id);
			this.manager.daten().zeitrasterAddAll(res);
			this.updateStundenplanUnterrichtListeManager();
			this.commit();
		});
	};

	patchZeitraster = async (zeitraster: Iterable<StundenplanZeitraster>) => {
		await useApiStatusState().call(async () => {
			const list: List<StundenplanZeitraster> = new ArrayList();
			for (const z of zeitraster) {
				list.add(z);
			}
			await api.server.patchStundenplanZeitrasterEintraege(list, api.schema);
			this.manager.daten().zeitrasterPatchAttributesAll(list);
			this.updateStundenplanUnterrichtListeManager();
			this.commit();
		});
	};

	removeZeitraster = async (multi: Iterable<StundenplanZeitraster>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listID = new ArrayList<number>();
			for (const zeitraster of multi) {
				listID.add(zeitraster.id);
			}
			if (!listID.isEmpty()) {
				const list = await api.server.deleteStundenplanZeitrasterEintraege(listID, api.schema, this.manager.auswahl().id);
				this.manager.daten().zeitrasterRemoveAll(list);
				this.updateStundenplanUnterrichtListeManager();
				// remove?
				// if ((this.selected instanceof StundenplanZeitraster && list.contains(this.selected))
				// 	|| (typeof this.selected === 'number')
				// 	|| (this.selected instanceof Wochentag)) {
				// 	this._state.value.selected = undefined;
				// }
				this._state.value.selected = undefined;
				this.commit();
			}
		});
	};

	importZeitraster = async () => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listKatalogeintraege: List<Partial<StundenplanZeitraster>> = await api.server.getZeitraster(api.schema);
			for (const item of listKatalogeintraege) {
				delete item.id;
			}
			const zeitraster = await api.server.addStundenplanZeitrasterEintraege(listKatalogeintraege, api.schema, this.manager.auswahl().id);
			this.manager.daten().zeitrasterAddAll(zeitraster);
			this.updateStundenplanUnterrichtListeManager();
			this.commit();
		});
	};

	addUnterrichte = async (data: Iterable<Partial<StundenplanUnterricht>>) => {
		await useApiStatusState().call(async () => {
			const list = new ArrayList<Partial<StundenplanUnterricht>>();
			for (const datum of data) {
				list.add(datum);
			}
			const unterrichte = await api.server.addStundenplanUnterrichte(list, api.schema);
			this.manager.daten().unterrichtAddAll(unterrichte);
			this.updateStundenplanUnterrichtListeManager();
			this.commit();
		});
	};

	patchUnterrichte = async (data: Iterable<StundenplanUnterricht>, zeitraster?: StundenplanZeitraster, wochentyp?: number) => {
		await useApiStatusState().call(async () => {
			const list: List<StundenplanUnterricht> = new ArrayList();
			if ((zeitraster !== undefined) && (wochentyp !== undefined)) {
				loop: for (const datum of data) {
					if (!this.manager.daten().unterrichtIstVerschiebenErlaubtNach(datum, zeitraster, wochentyp)) {
						continue loop;
					}
					datum.idZeitraster = zeitraster.id;
					datum.wochentyp = wochentyp;
					list.add(datum);
				}
			} else {
				for (const datum of data) {
					list.add(datum);
				}
			}
			await api.server.patchStundenplanUnterrichte(list, api.schema);
			this.manager.daten().unterrichtPatchAttributesAll(list);
			this.updateStundenplanUnterrichtListeManager();
			this.commit();
		});
	};

	removeUnterrichte = async (unterrichte: Iterable<StundenplanUnterricht>) => {
		if (!this.manager.hasDaten()) {
			throw new DeveloperNotificationException('Kein gültiger Stundenplan ausgewählt');
		}
		await useApiStatusState().call(async () => {
			const listID = new ArrayList<number>();
			for (const item of unterrichte) {
				listID.add(item.id);
			}
			const list = await api.server.deleteStundenplanUnterrichte(listID, api.schema, this.manager.auswahl().id);
			this.manager.daten().unterrichtRemoveAll(list);
			this.updateStundenplanUnterrichtListeManager();
			if ((this.selected instanceof StundenplanUnterricht) && listID.contains(this.selected.id)) {
				this._state.value.selected = undefined;
			}
			this.commit();
		});
	};

	mergeUnterrichte = async (list: Iterable<List<StundenplanUnterricht>>) => {
		await useApiStatusState().call(async () => {
			const listRemove = new ArrayList<StundenplanUnterricht>();
			const listAdd = new ArrayList<Partial<StundenplanUnterricht>>();
			for (const unterricht of list) {
				if (unterricht.isEmpty()) {
					continue;
				}
				const add = <Partial<StundenplanUnterricht>>unterricht.get(0).clone();
				delete add.id;
				add.wochentyp = 0;
				listAdd.add(add);
				listRemove.addAll(unterricht);
			}
			await this.removeUnterrichte(listRemove);
			await this.addUnterrichte(listAdd);
		});
	};

	addJahrgang = async (id: number) => {
		await useApiStatusState().call(async () => {
			const stundenplanJahrgang = new StundenplanJahrgang();
			for (const j of this.listJahrgaenge) {
				if (j.id === id) {
					const jahrgang = Jahrgaenge.data().getEintragByID(j.idJahrgangStatistik ?? -1);
					stundenplanJahrgang.kuerzel = j.kuerzel ?? jahrgang?.kuerzel ?? '';
					stundenplanJahrgang.id = j.id;
				}
			}
			this.manager.daten().jahrgangAdd(stundenplanJahrgang);
			this.commit();
		});
	};

	removeJahrgang = async (id: number) => {
		await useApiStatusState().call(async () => {
			this.manager.daten().jahrgangRemoveById(id);
			this.commit();
		});
	};

	gotoKatalog = async (katalog: 'raeume' | 'aufsichtsbereiche' | 'pausenzeiten') => {
		switch (katalog) {
			case 'aufsichtsbereiche':
				return await RouteManager.doRoute(routeKatalogAufsichtsbereiche.getRoute({ id: -1 }));
			case 'pausenzeiten':
				return await RouteManager.doRoute(routeKatalogPausenzeiten.getRoute({ id: -1 }));
			case 'raeume':
				return await RouteManager.doRoute(routeKatalogRaeume.getRoute({ id: -1 }));
		}
	};

	get ganzerStundenplanRaum(): boolean {
		return configStateImpl.config.getValue("stundenplan.raeume.ganzerStundenplan") === 'true';
	}

	setGanzerStundenplanRaum = async (value: boolean) => {
		await configStateImpl.config.setValue("stundenplan.raeume.ganzerStundenplan", value ? "true" : "false");
	};

	gotoEintrag = async (eintrag?: StundenplanListeEintrag) => await RouteManager.doRoute(routeStundenplan.getRoute({ id: eintrag?.id }));

}
