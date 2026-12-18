import { computed, type ComputedRef, type Ref, ref } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import type { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import type { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { ConfigElement } from "@ui/utils/Config";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { SchuelerStatusFilter } from "../SchuelerStatusFilter";
import { api } from "~/router/Api";
import { configStateImpl } from "~/states/ConfigStateImpl";

/** Die Einstellungen der Schülerzuordnung, die für die Dauer der Sitzung erhalten bleiben */
export type KursSchuelerZuordnungSetting = "kurswechsel" | "nurMitFachwahl" | "sperreBeiErfasstenDaten" | "schienenkonflikte" | "gruppierungKlassen";

/** Ein Hinweis zu einem Schüler, der nicht im Kurs ist */
export interface KursSchuelerZuordnungHinweis {
	/** Der Text des Hinweises */
	text: string;
	/** Die Erklärung des Hinweises für den Tooltip */
	description: string;
	/** Gibt an, ob der Hinweis als Warnung hervorgehoben wird */
	isWarning: boolean;
}

/** Der Filter der Schüler, die nicht im Kurs sind, nach Name, Klassen, Jahrgängen, Kurszuordnung im Fach und Fachwahl */
export interface KursSchuelerZuordnungFilter {
	/** Der Suchtext für Nachname und Vorname */
	search: string;
	/** Die Klassen, eine leere Liste für alle Klassen */
	klassen: string[];
	/** Die Jahrgänge, eine leere Liste für alle Jahrgänge */
	jahrgaenge: string[];
	/** Gibt an, ob nur Schüler gezeigt werden, die im Fach keinem anderen Kurs zugeordnet sind */
	onlyWithoutKurszuordnung: boolean;
	/** Gibt an, ob in der gymnasialen Oberstufe nur Schüler gezeigt werden, deren Fachwahl zum Kurs passt */
	onlyWithFachwahl: boolean;
}

/**
 * Der State für die Schülerzuordnung eines Kurses: die Schüler im Kurs und die Schüler, die dem Kurs zugeordnet werden können.
 * Der State wird im Lazy-Modus betrieben, d.h. die Daten werden nur geladen, solange die Ansicht aktiv ist.
 */
export class KursSchuelerZuordnungState extends GenericDatenStateImpl<KursDaten, KursSchuelerZuordnung> {

	/** Das Präfix der Schlüssel für die Einstellungen in der nicht persistenten Konfiguration */
	private static readonly configPrefix = "kurse.schuelerzuordnung.";

	/** Der Auswahl-State der Kurse, in dessen Eintrag die Schüler nach einer Änderung übernommen werden */
	private readonly _kurseAuswahl: GenericAuswahlHost<KursDaten>;

	/** Der Filter nach dem Schüler-Status für die Schüler, die nicht im Kurs sind */
	private readonly _statusFilter = new SchuelerStatusFilter([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN]);

	/** Der Filter der Schüler, die nicht im Kurs sind, nach Name, Klassen, Jahrgängen und Kurszuordnung */
	private readonly _filter: Ref<KursSchuelerZuordnungFilter> = ref(KursSchuelerZuordnungState.createFilter());

	/** Die gefilterten Schüler, die nicht im Kurs sind */
	private readonly _kandidatenFiltered: ComputedRef<KursSchuelerZuordnungEintrag[]>;

	/**
	 * Erzeugt einen neuen State für die Schülerzuordnung.
	 *
	 * @param auswahl   der Auswahl-State der Kurse, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<KursDaten>) {
		super(daten => daten.idKurs, auswahl, true);
		this._kurseAuswahl = auswahl;
		configStateImpl.nonPersistentConfig.addElements([
			new ConfigElement(`${KursSchuelerZuordnungState.configPrefix}kurswechsel`, "user", "true"),
			new ConfigElement(`${KursSchuelerZuordnungState.configPrefix}nurMitFachwahl`, "user", "true"),
			new ConfigElement(`${KursSchuelerZuordnungState.configPrefix}sperreBeiErfasstenDaten`, "user", "true"),
			// Nur für die Schülerzuordnung mehrerer Kurse in den Gruppenprozessen
			new ConfigElement(`${KursSchuelerZuordnungState.configPrefix}schienenkonflikte`, "user", "true"),
			new ConfigElement(`${KursSchuelerZuordnungState.configPrefix}gruppierungKlassen`, "user", "false"),
		]);
		this._kandidatenFiltered = computed(() => {
			const daten = this._state.value.daten;
			if (daten === null) {
				return [];
			}
			const filteredByStatus = [...this._statusFilter.filter(daten.kandidaten)];
			return KursSchuelerZuordnungState.filterEntries(filteredByStatus, this._filter.value);
		});
	}

	/**
	 * Erzeugt den Filter ohne Einschränkungen.
	 *
	 * @returns der Filter
	 */
	private static createFilter(): KursSchuelerZuordnungFilter {
		return { search: "", klassen: [], jahrgaenge: [], onlyWithoutKurszuordnung: false, onlyWithFachwahl: false };
	}

	/**
	 * Filtert die Schüler nach Name, Klassen, Jahrgängen, Kurszuordnung im Fach und Fachwahl. Außerhalb der gymnasialen Oberstufe ist
	 * die Fachwahl null, der Filter nach der Fachwahl wirkt dort also nicht.
	 *
	 * @param entries   die Schüler
	 * @param filter    der Filter
	 *
	 * @returns die gefilterten Schüler
	 */
	private static filterEntries(entries: KursSchuelerZuordnungEintrag[], filter: KursSchuelerZuordnungFilter): KursSchuelerZuordnungEintrag[] {
		const search = filter.search.trim().toLocaleLowerCase("de-DE");
		return entries.filter(e => ((filter.klassen.length === 0) || ((e.klasse !== null) && filter.klassen.includes(e.klasse)))
			&& ((filter.jahrgaenge.length === 0) || ((e.jahrgang !== null) && filter.jahrgaenge.includes(e.jahrgang)))
			&& (!filter.onlyWithoutKurszuordnung || (e.andererKurs === null))
			&& (!filter.onlyWithFachwahl || (e.hatFachwahl !== false))
			&& ((search === "") || `${e.nachname}, ${e.vorname}`.toLocaleLowerCase("de-DE").includes(search)));
	}

	/**
	 * Gibt die Werte zurück, die in den Einträgen vorkommen, sortiert und ohne leere Werte.
	 *
	 * @param entries    die Einträge
	 * @param getValue   die Funktion, die den Wert eines Eintrags liefert
	 *
	 * @returns die Werte
	 */
	private static getValues(entries: Iterable<KursSchuelerZuordnungEintrag>, getValue: (e: KursSchuelerZuordnungEintrag) => string | null): string[] {
		const values = new Set<string>();
		for (const e of entries) {
			const value = getValue(e);
			if ((value !== null) && (value !== "")) {
				values.add(value);
			}
		}
		return [...values].sort((a, b) => a.localeCompare(b, "de-DE", { numeric: true }));
	}

	public async ladeDaten(id: number): Promise<KursSchuelerZuordnung> {
		return await api.server.getKursSchuelerZuordnung(api.schema, id);
	}

	protected doPatch(): Promise<boolean> {
		throw new Error("Die Schülerzuordnung wird nur über das Zuordnen und Entfernen von Schülern geändert.");
	}

	/**
	 * Gibt die Schüler im Kurs zurück.
	 *
	 * @returns die Schüler
	 */
	public get schueler(): KursSchuelerZuordnungEintrag[] {
		return [...(this._state.value.daten?.schueler ?? [])];
	}

	/**
	 * Gibt die Schüler zurück, die nicht im Kurs sind, gefiltert nach Status, Name, Klassen, Jahrgängen und Kurszuordnung.
	 *
	 * @returns die Schüler
	 */
	public get kandidaten(): KursSchuelerZuordnungEintrag[] {
		return this._kandidatenFiltered.value;
	}

	/**
	 * Gibt zurück, ob der Kurs ein Differenzierungskurs ist und die Kursart E oder G der Schüler daher umgeschaltet werden kann.
	 *
	 * @returns true bei einem Differenzierungskurs
	 */
	public get istDifferenzierungskurs(): boolean {
		return this._state.value.daten?.istDifferenzierungskurs ?? false;
	}

	/**
	 * Gibt zurück, ob der Kurs ein Kurs der gymnasialen Oberstufe ist und die Fachwahlen berücksichtigt werden.
	 *
	 * @returns true bei einem Kurs der gymnasialen Oberstufe
	 */
	public get istGost(): boolean {
		return this._state.value.daten?.istGost ?? false;
	}

	/**
	 * Gibt den Filter nach dem Schüler-Status für die Schüler zurück, die nicht im Kurs sind.
	 *
	 * @returns der Filter
	 */
	public get statusFilter(): SchuelerStatusFilter {
		return this._statusFilter;
	}

	/**
	 * Gibt den Filter der Schüler, die nicht im Kurs sind, nach Name, Klassen, Jahrgängen und Kurszuordnung zurück.
	 *
	 * @returns der Filter
	 */
	public get filter(): KursSchuelerZuordnungFilter {
		return this._filter.value;
	}

	/**
	 * Setzt den Filter der Schüler, die nicht im Kurs sind, nach Name, Klassen, Jahrgängen und Kurszuordnung.
	 *
	 * @param filter   die geänderten Werte des Filters
	 */
	public setFilter(filter: Partial<KursSchuelerZuordnungFilter>): void {
		this._filter.value = { ...this._filter.value, ...filter };
	}

	/**
	 * Gibt die Klassen der Schüler, die nicht im Kurs sind, für den Filter zurück.
	 *
	 * @returns die Klassen
	 */
	public get klassen(): string[] {
		return KursSchuelerZuordnungState.getValues(this._state.value.daten?.kandidaten ?? [], e => e.klasse);
	}

	/**
	 * Gibt die Jahrgänge der Schüler, die nicht im Kurs sind, für den Filter zurück.
	 *
	 * @returns die Jahrgänge
	 */
	public get jahrgaenge(): string[] {
		return KursSchuelerZuordnungState.getValues(this._state.value.daten?.kandidaten ?? [], e => e.jahrgang);
	}

	/**
	 * Gibt den Wert einer Einstellung der Schülerzuordnung zurück. Die Einstellungen bleiben für die Dauer der Sitzung erhalten.
	 *
	 * @param setting   die Einstellung
	 *
	 * @returns der Wert der Einstellung
	 */
	public getSetting(setting: KursSchuelerZuordnungSetting): boolean {
		return configStateImpl.nonPersistentConfig.getValue(`${KursSchuelerZuordnungState.configPrefix}${setting}`) !== "false";
	}

	/**
	 * Setzt den Wert einer Einstellung der Schülerzuordnung für die Dauer der Sitzung.
	 *
	 * @param setting   die Einstellung
	 * @param value     der neue Wert
	 */
	public async setSetting(setting: KursSchuelerZuordnungSetting, value: boolean): Promise<void> {
		await configStateImpl.nonPersistentConfig.setValue(`${KursSchuelerZuordnungState.configPrefix}${setting}`, value ? "true" : "false");
	}

	/**
	 * Gibt an, ob der Benutzer die Schülerzuordnung ändern darf. Dazu sind die Kompetenzen zum Ändern der Unterrichtsverteilung
	 * und der Leistungsdaten nötig. Bei funktionsbezogener Kompetenz prüft der Server zusätzlich die Zuständigkeit für die Klassen.
	 *
	 * @returns true, wenn der Benutzer die Schülerzuordnung ändern darf
	 */
	public get hatKompetenzUpdate(): boolean {
		const benutzerState = useBenutzerState();
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)
			&& (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
				|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN));
	}

	/**
	 * Gibt zurück, ob das Entfernen des Schülers aus dem Kurs gesperrt ist. Das ist der Fall, wenn bereits Daten erfasst sind und
	 * der Modus „Entfernen gesperrt“ aktiv ist. Der Server würde das Entfernen dann ablehnen.
	 *
	 * @param entry   der Schüler im Kurs
	 *
	 * @returns true, wenn das Entfernen gesperrt ist
	 */
	public isRemoveLocked(entry: KursSchuelerZuordnungEintrag): boolean {
		return entry.hatErfassteDaten && this.getSetting("sperreBeiErfasstenDaten");
	}

	/**
	 * Gibt zurück, ob das Entfernen für mindestens einen der Schüler im Kurs gesperrt ist.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns true, wenn das Entfernen für mindestens einen der Schüler gesperrt ist
	 */
	public hasRemoveLocked(idsSchueler: Iterable<number>): boolean {
		const ids = new Set(idsSchueler);
		return this.schueler.some(entry => ids.has(entry.idSchueler) && this.isRemoveLocked(entry));
	}

	/**
	 * Gibt die Hinweise zu einem Schüler zurück, der nicht im Kurs ist, jeweils mit Erklärung: der andere Kurs im Fach oder das Fach
	 * ohne Kurs, die Kursart des Vorjahres und als Warnung eine fehlende passende Fachwahl.
	 *
	 * @param entry   der Schüler, der nicht im Kurs ist
	 *
	 * @returns die Hinweise
	 */
	public getHinweise(entry: KursSchuelerZuordnungEintrag): KursSchuelerZuordnungHinweis[] {
		const result: KursSchuelerZuordnungHinweis[] = [];
		if (entry.andererKurs !== null) {
			result.push({ text: entry.andererKurs, description: `Im Fach bereits im Kurs ${entry.andererKurs}.`, isWarning: false });
		} else if (entry.hatFachOhneKurs) {
			result.push({ text: "ohne Kurs", description: "Das Fach ist ohne Kurs in den Leistungsdaten eingetragen.", isWarning: false });
		}
		if (entry.kursartVorjahr !== null) {
			result.push({ text: `Vorjahr ${entry.kursartVorjahr}`, description: `Die Kursart im Vorjahr war ${entry.kursartVorjahr}.`, isWarning: false });
		}
		if (entry.hatFachwahl === false) {
			result.push({ text: "Keine passende Fachwahl",
				description: "In der Laufbahnplanung ist das Fach im Halbjahr nicht oder nicht passend zur Kursart gewählt.", isWarning: true });
		}
		return result;
	}

	/**
	 * Gibt zurück, ob das Zuordnen des Schülers zum Kurs wegen der Fachwahl gesperrt ist. Das ist in der gymnasialen Oberstufe der Fall,
	 * wenn die Fachwahl nicht zur Kursart passt und der Modus „Fachwahl: muss passen“ aktiv ist.
	 *
	 * @param entry   der Schüler, der nicht im Kurs ist
	 *
	 * @returns true, wenn das Zuordnen wegen der Fachwahl gesperrt ist
	 */
	public isFachwahlLocked(entry: KursSchuelerZuordnungEintrag): boolean {
		return this.istGost && (entry.hatFachwahl === false) && this.getSetting("nurMitFachwahl");
	}

	/**
	 * Gibt zurück, ob der Kurswechsel des Schülers gesperrt ist. Das ist der Fall, wenn im anderen Kurs des Fachs bereits Daten erfasst
	 * sind und sowohl der Modus „Kurswechsel“ als auch „Entfernen gesperrt“ aktiv ist.
	 *
	 * @param entry   der Schüler, der nicht im Kurs ist
	 *
	 * @returns true, wenn der Kurswechsel gesperrt ist
	 */
	public isKurswechselLocked(entry: KursSchuelerZuordnungEintrag): boolean {
		return entry.hatErfassteDaten && this.getSetting("kurswechsel") && this.getSetting("sperreBeiErfasstenDaten");
	}

	/**
	 * Gibt zurück, ob das Zuordnen des Schülers zum Kurs gesperrt ist, weil die Fachwahl nicht passt oder der Kurswechsel gesperrt ist.
	 * Der Server würde das Zuordnen dann ablehnen.
	 *
	 * @param entry   der Schüler, der nicht im Kurs ist
	 *
	 * @returns true, wenn das Zuordnen gesperrt ist
	 */
	public isAssignLocked(entry: KursSchuelerZuordnungEintrag): boolean {
		return this.isFachwahlLocked(entry) || this.isKurswechselLocked(entry);
	}

	/**
	 * Gibt zurück, ob das Zuordnen für mindestens einen der Schüler gesperrt ist, die nicht im Kurs sind.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns true, wenn das Zuordnen für mindestens einen der Schüler gesperrt ist
	 */
	public hasAssignLocked(idsSchueler: Iterable<number>): boolean {
		const ids = new Set(idsSchueler);
		return [...(this._state.value.daten?.kandidaten ?? [])].some(entry => ids.has(entry.idSchueler) && this.isAssignLocked(entry));
	}

	/**
	 * Ordnet die Schüler dem Kurs zu.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async assign(idsSchueler: Iterable<number>): Promise<void> {
		const idKurs = this.getIdKursOrException();
		await this.applyDaten(idKurs, await api.server.assignKursSchueler(this.createRequest(idsSchueler), api.schema, idKurs));
	}

	/**
	 * Entfernt die Schüler aus dem Kurs. Die Leistungsdaten bleiben erhalten, nur der Kurs wird gelöst.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async remove(idsSchueler: Iterable<number>): Promise<void> {
		const idKurs = this.getIdKursOrException();
		await this.applyDaten(idKurs, await api.server.removeKursSchueler(this.createRequest(idsSchueler), api.schema, idKurs));
	}

	/**
	 * Setzt bei einem Differenzierungskurs die Kursart der Schüler.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 * @param kursart       die Kursart E oder G
	 */
	public async setKursart(idsSchueler: Iterable<number>, kursart: "E" | "G"): Promise<void> {
		const idKurs = this.getIdKursOrException();
		const request = this.createRequest(idsSchueler);
		request.kursart = kursart;
		this.setDaten(await api.server.setKursSchuelerKursart(request, api.schema, idKurs));
	}

	/**
	 * Erstellt die Anfrage mit den Schülern und den Einstellungen der Sitzung.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns die Anfrage
	 */
	private createRequest(idsSchueler: Iterable<number>): KursSchuelerZuordnungRequest {
		const request = new KursSchuelerZuordnungRequest();
		for (const id of idsSchueler) {
			request.idsSchueler.add(id);
		}
		request.kurswechsel = this.getSetting("kurswechsel");
		request.nurMitFachwahl = this.getSetting("nurMitFachwahl");
		request.sperreBeiErfasstenDaten = this.getSetting("sperreBeiErfasstenDaten");
		return request;
	}

	/**
	 * Übernimmt die geänderte Schülerzuordnung und aktualisiert die Schüler im Eintrag der Kursliste, die in den Kursdaten und
	 * der Kursliste angezeigt werden.
	 *
	 * @param idKurs   die ID des Kurses
	 * @param daten    die geänderte Schülerzuordnung
	 */
	private async applyDaten(idKurs: number, daten: KursSchuelerZuordnung): Promise<void> {
		const kurs = await api.server.getKurs(api.schema, idKurs);
		this._kurseAuswahl.updateEntry(idKurs, entry => {
			entry.schueler = kurs.schueler;
		});
		this.setDaten(daten);
	}

	/**
	 * Gibt die ID des Kurses der geladenen Schülerzuordnung zurück.
	 *
	 * @returns die ID des Kurses
	 */
	private getIdKursOrException(): number {
		return this.datenOrException().idKurs;
	}

	public override reset(): void {
		super.reset();
		this._statusFilter.reset();
		this._filter.value = KursSchuelerZuordnungState.createFilter();
	}

}
