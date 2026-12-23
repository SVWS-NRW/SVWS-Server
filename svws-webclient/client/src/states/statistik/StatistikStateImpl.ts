
import { computed } from "vue";

import { OpenApiError } from "@core/api/OpenApiError";
import type { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import type { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
import { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";
import type { ZusatzerhebungenStatistikGesamt } from "@core/asd/data/statistik/ZusatzerhebungenStatistikGesamt";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { ValidatorGesamt } from "@core/asd/validate/ValidatorGesamt";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { OperationResponse } from "@core/core/data/OperationResponse";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { useApiStatusState } from "@ui/states/ApiStatusState";
import type { StatistikState } from "@ui/states/statistik/StatistikState";
import { StatistikSchuelerFilter } from "@ui/states/statistik/StatistikState";
import { StateManager } from "@ui/ui/StateManager";

import { klassenAuswahlStateImpl } from "../klassen/KlassenAuswahlStateImpl";
import { kurseAuswahlStateImpl } from "../kurse/KurseAuswahlStateImpl";
import { lehrerAuswahlStateImpl } from "../lehrer/LehrerAuswahlStateImpl";
import { useSchuelerAuswahlState } from "../schueler/SchuelerAuswahlState";
import { schuelerAuswahlStateImpl } from "../schueler/SchuelerAuswahlStateImpl";
import { schuleStateImpl } from "../SchuleStateImpl";
import { api } from "~/router/Api";
import { RouteManager } from "~/router/RouteManager";


interface StatistikReactiveState {
	statistikGesamt: StatistikGesamt;
	mapLehrer: Map<number, LehrerListeEintrag>;
	mapSchueler: Map<number, SchuelerListeEintrag>;
	mapStatistikSchueler: Map<number, SchuelerStatistikGesamt>
	schuelerLernabschnitteGeladen: boolean;
	schuelerLernabschnittVorher: SchuelerLernabschnittsdaten | null;
	schuelerFilter: StatistikSchuelerFilter;
}

/**
 * Die Schnittstelle für den Zustand des Servers
 */
export class StatistikStateImpl extends StateManager<StatistikReactiveState> implements StatistikState {

	/** Der Name des Vorgangs beim Aktualisieren der Statistikdaten im ApiStatusState */
	private static readonly PENDING_RELOAD = "statistik:Reload";

	/**
	 * Gibt die IDs der Schüler-Status zur Auswahl der Schülermenge zurück, bei „Alle“ wird nicht gefiltert. Beurlaubte zählen zu
	 * den Aktiven. Die IDs werden erst beim Aufruf bestimmt, da die Core-Types beim Laden des Moduls noch nicht eingelesen sind.
	 *
	 * @param filter   die Auswahl der Schülermenge
	 *
	 * @returns die IDs der Status oder null, wenn nicht gefiltert wird
	 */
	private static getStatusIDs(filter: StatistikSchuelerFilter): Set<number> | null {
		let status: SchuelerStatus[];
		switch (filter) {
			case StatistikSchuelerFilter.AKTIVE:
				status = [SchuelerStatus.AKTIV, SchuelerStatus.EXTERN, SchuelerStatus.BEURLAUBT];
				break;
			case StatistikSchuelerFilter.ABGAENGER:
				status = [SchuelerStatus.ABSCHLUSS, SchuelerStatus.ABGANG];
				break;
			default:
				return null;
		}
		return new Set(status.map(s => s.historie().getLast().id));
	}

	public constructor() {
		super(() => ({
			statistikGesamt: new StatistikGesamt(),
			mapLehrer: new Map<number, LehrerListeEintrag>(),
			mapSchueler: new Map<number, SchuelerListeEintrag>(),
			mapStatistikSchueler: new Map<number, SchuelerStatistikGesamt>(),
			schuelerLernabschnitteGeladen: false,
			schuelerLernabschnittVorher: null,
			schuelerFilter: StatistikSchuelerFilter.ALLE,
		}));
	}

	/**
	 * Initialisiert den State beim Betreten der Statistik. Die Auswahl der Schülermenge wird dabei auf „Alle“ zurückgesetzt.
	 */
	public async init(): Promise<void> {
		this.setPatchedState({ schuelerFilter: StatistikSchuelerFilter.ALLE });
		await this.laden();
	}

	/**
	 * Lädt die Statistikdaten und initialisiert die Auswahl-States.
	 */
	private async laden(): Promise<void> {
		const statistikGesamt = await api.server.getStatistikGesamt(api.schema);
		const listeSchueler = await api.server.getSchuelerAuswahllisteFuerAbschnitt(api.schema, schuleStateImpl.abschnitt.id);
		const listeLehrer = await api.server.getLehrerFuerAbschnitt(api.schema, schuleStateImpl.abschnitt.id);

		// Lehrer-State
		await lehrerAuswahlStateImpl.init(schuleStateImpl.abschnitt.id, true);

		// Schüler-State
		await schuelerAuswahlStateImpl.init(schuleStateImpl.abschnitt.id, true);

		// Kurse-State
		await kurseAuswahlStateImpl.init(schuleStateImpl.abschnitt.id, true);

		// Klassen-State
		await klassenAuswahlStateImpl.init(schuleStateImpl.abschnitt.id, true);

		const mapLehrer = new Map<number, LehrerListeEintrag>();
		const mapSchueler = new Map<number, SchuelerListeEintrag>();
		const mapStatistikSchueler = new Map<number, SchuelerStatistikGesamt>();
		for (const s of listeSchueler.schueler) {
			mapSchueler.set(s.id, s);
		}
		for (const l of listeLehrer) {
			mapLehrer.set(l.id, l);
		}
		for (const s of statistikGesamt.schueler) {
			mapStatistikSchueler.set(s.id, s);
		}

		this.setPatchedState({ mapLehrer, mapSchueler, statistikGesamt, mapStatistikSchueler });
	}

	public get hasPendingReload(): boolean {
		return useApiStatusState().isPending(StatistikStateImpl.PENDING_RELOAD);
	}

	public async reload(): Promise<void> {
		// Ein laufendes Aktualisieren wird nicht erneut gestartet, da sonst die Auswahl-States parallel neu initialisiert würden
		if (this.hasPendingReload) {
			return;
		}
		await useApiStatusState().call(async () => await this.laden(), StatistikStateImpl.PENDING_RELOAD);
	}

	public get statistikGesamt(): StatistikGesamt {
		return this.state.statistikGesamt;
	}

	public get mapLehrer(): Map<number, LehrerListeEintrag> {
		return this.state.mapLehrer;
	}

	public get mapSchueler(): Map<number, SchuelerListeEintrag> {
		return this.state.mapSchueler;
	}

	public get mapSchuelerStatistik(): Map<number, SchuelerStatistikGesamt> {
		return this.state.mapStatistikSchueler;
	}

	public get schuelerFilter(): StatistikSchuelerFilter {
		return this.state.schuelerFilter;
	}

	public set schuelerFilter(value: StatistikSchuelerFilter) {
		this.setPatchedState({ schuelerFilter: value });
	}

	private readonly _schuelerGefiltert = computed<SchuelerStatistikGesamt[]>(() => {
		const status = StatistikStateImpl.getStatusIDs(this.schuelerFilter);
		const schueler = [...this.statistikGesamt.schueler];
		return (status === null) ? schueler : schueler.filter(s => status.has(s.status));
	});

	public get schuelerGefiltert(): SchuelerStatistikGesamt[] {
		return this._schuelerGefiltert.value;
	}

	private readonly _validatorGesamt = computed<ValidatorGesamt>(() => {
		const v = new ValidatorGesamt({ get: () => this.statistikGesamt }, schuleStateImpl.validatorKontext);
		v.run();
		return v;
	});

	public get validatorGesamt(): ValidatorGesamt {
		return this._validatorGesamt.value;
	}

	public setLehrer = async (id: number) => {
		const eintrag = lehrerAuswahlStateImpl.getEntry(id);
		await lehrerAuswahlStateImpl.setDaten(eintrag);
	};

	public setSchueler = async (id: number) => {
		const eintrag = schuelerAuswahlStateImpl.getEntry(id);
		await schuelerAuswahlStateImpl.setDaten(eintrag);
		if (this.state.schuelerLernabschnitteGeladen) {
			await this.waehleSchuelerLernabschnitte();
		}
	};

	public loadSchuelerLernabschnitte = async () => {
		await useSchuelerAuswahlState().loadLernabschnitte();
		this.setPatchedState({ schuelerLernabschnitteGeladen: true });
		await this.waehleSchuelerLernabschnitte();
	};

	public unloadSchuelerLernabschnitte = async () => {
		await useSchuelerAuswahlState().unloadLernabschnitte();
		this.setPatchedState({ schuelerLernabschnitteGeladen: false, schuelerLernabschnittVorher: null });
	};

	public get schuelerLernabschnittVorher(): SchuelerLernabschnittsdaten | null {
		return this.state.schuelerLernabschnittVorher;
	}

	/**
	 * Wählt in den Lernabschnitten des ausgewählten Schülers den aktuellen Lernabschnitt der Statistik aus und lädt den vorigen
	 * Lernabschnitt der Statistik. Die Statistik enthält zuerst ggf. den Lernabschnitt der letzten Versetzung und zuletzt den
	 * aktuellen Lernabschnitt.
	 */
	private async waehleSchuelerLernabschnitte(): Promise<void> {
		const schuelerAuswahlState = useSchuelerAuswahlState();
		const idSchueler = schuelerAuswahlState.idSelected;
		const lernabschnitte = (idSchueler === null) ? null : (this.mapSchuelerStatistik.get(idSchueler)?.lernabschnitte ?? null);
		if ((lernabschnitte === null) || lernabschnitte.isEmpty()) {
			this.setPatchedState({ schuelerLernabschnittVorher: null });
			return;
		}
		await schuelerAuswahlState.lernabschnitte.setLernabschnittByID(lernabschnitte.get(lernabschnitte.size() - 1).id);
		const schuelerLernabschnittVorher = (lernabschnitte.size() < 2) ? null
			: await api.server.getSchuelerLernabschnittsdatenByID(api.schema, lernabschnitte.get(0).id);
		this.setPatchedState({ schuelerLernabschnittVorher });
	}

	public setKurs = async (id: number) => {
		const eintrag = kurseAuswahlStateImpl.getEntry(id);
		await kurseAuswahlStateImpl.setDaten(eintrag);
	};

	public setKlasse = async (id: number) => {
		const eintrag = klassenAuswahlStateImpl.getEntry(id);
		await klassenAuswahlStateImpl.setDaten(eintrag);
	};

	/**
	 * Patcht die Daten der Zusatzerhebungen für den Schuljahresabschnitt der Statistik und übernimmt
	 * die vom Server zurückgegebenen Daten in die Gesamtstatistik.
	 *
	 * @param data   die zu ändernden Daten
	 *
	 * @returns true, wenn der Patch erfolgreich war
	 */
	public patchZusatzerhebungen = async (data: Partial<ZusatzerhebungenStatistikGesamt>): Promise<boolean> => {
		const idSchuljahresabschnitt = this.statistikGesamt.zusatzerhebungen.idSchuljahresabschnitt;
		this.statistikGesamt.zusatzerhebungen = await api.server.patchStatistikZusatzerhebungen(data, api.schema, idSchuljahresabschnitt);
		this.commit();
		return true;
	};

	public gotoTab = async (name: string) => {
		await RouteManager.doRoute({ name });
	};

	public async sendStatistik(): Promise<OperationResponse> {
		try {
			return await api.server.sendStatistik(api.schema);
		} catch (e) {
			return await this.getSendeFehler(e);
		}
	}

	/**
	 * Bestimmt das Ergebnis einer fehlgeschlagenen Übermittlung. Enthält die Antwort des Servers keine
	 * OperationResponse (z. B. bei fehlenden Rechten), so wird eine allgemeine Fehlermeldung erzeugt.
	 *
	 * @param error   der aufgetretene Fehler
	 *
	 * @returns das Ergebnis mit der Fehlermeldung
	 */
	private async getSendeFehler(error: unknown): Promise<OperationResponse> {
		if ((error instanceof OpenApiError) && (error.response !== null)) {
			try {
				return OperationResponse.transpilerFromJSON(await error.response.text());
			} catch { /* Die Antwort enthält keine OperationResponse */ }
		}
		const result = new OperationResponse();
		result.success = false;
		result.log.add(`Unerwarteter Fehler bei der Statistikabgabe: ${error instanceof Error ? error.message : 'unbekannt'}`);
		return result;
	}
}

export const statistikStateImpl = new StatistikStateImpl();
