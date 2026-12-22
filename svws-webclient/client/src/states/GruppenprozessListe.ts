import type { ComputedRef, ShallowRef } from "vue";
import { computed, shallowRef } from "vue";

import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

/** Die Werte eines Eintrags, die für alle Datensätze gesetzt werden können. Ein Wert ist null, solange die Eingabe leer ist */
export type GruppenprozessListeValues<TEintrag, TAttr extends keyof TEintrag> = { [K in TAttr]: TEintrag[K] | null };

/** Ein Eintrag, der beim Speichern für einen Datensatz der Mehrfachauswahl angelegt wird */
export interface GruppenprozessListeCreate<TEintrag, TAttr extends keyof TEintrag> {

	/** Die ID des Datensatzes der Mehrfachauswahl, z.B. die ID des Lehrers */
	idDatensatz: number;

	/** Die ID des Katalogwertes, z.B. die ID der Funktion */
	idKatalog: number;

	/** Die weiteren Werte des Eintrags, z.B. die Anzahl der Stunden */
	values: Pick<TEintrag, TAttr>;

}

/** Die Änderung eines vorhandenen Eintrags beim Speichern */
export interface GruppenprozessListePatch<TEintrag, TAttr extends keyof TEintrag> {

	/** Der Eintrag mit den bisherigen Werten */
	eintrag: TEintrag;

	/** Die geänderten Werte */
	values: Partial<Pick<TEintrag, TAttr>>;

}

/**
 * Die Konfiguration einer {@link GruppenprozessListe}. Die Methoden zum Speichern enthalten nur die Aufrufe des Servers, die
 * Daten passt die Liste danach selbst an.
 *
 * @typeParam TEintrag   der Typ der Einträge in den Listen der Datensätze
 * @typeParam TAttr      die Attribute eines Eintrags, die für alle Datensätze gesetzt werden können
 */
export interface GruppenprozessListeConfiguration<TEintrag, TAttr extends keyof TEintrag> {

	/** Die Bezeichnung der Liste für Hinweise, z.B. "Funktionen" */
	bezeichnung: string;

	/** Liefert die Listen der Datensätze der Mehrfachauswahl, zugeordnet zur ID des Datensatzes */
	data: () => Map<number, List<TEintrag>>;

	/** Löst nach dem Anpassen der Daten die Reaktivität aus */
	commit: () => void;

	/** Bestimmt die ID des Datensatzes, zu dem ein neu angelegter Eintrag gehört */
	getIdDatensatz: (eintrag: TEintrag) => number | undefined;

	/** Bestimmt die ID des Katalogwertes eines Eintrags. Einträge ohne Katalogwert (null) werden nicht berücksichtigt */
	getIdKatalog: (eintrag: TEintrag) => number | null;

	/** Bestimmt den Text eines Katalogwertes für die Anzeige */
	getText: (idKatalog: number) => string;

	/** Bestimmt die Reihenfolge der Katalogwerte anhand ihrer IDs (Default: nach ihrem Text) */
	compare?: (idKatalogA: number, idKatalogB: number) => number;

	/** Die weiteren Werte, mit denen ein Katalogwert zunächst ergänzt wird */
	defaultValues: Pick<TEintrag, TAttr>;

	/** Bestimmt die Bezeichnung eines Datensatzes für die Anzeige */
	bezeichnungDatensatz: (id: number) => string;

	/** Prüft geänderte Werte und liefert eine Meldung, wenn sie nicht gespeichert werden dürfen (Default: alle Werte sind zulässig) */
	validateValues?: (values: Partial<GruppenprozessListeValues<TEintrag, TAttr>>) => string | null;

	/** Löscht Einträge auf dem Server */
	remove: (eintraege: TEintrag[]) => Promise<unknown>;

	/** Ändert Einträge auf dem Server (nur nötig, wenn es weitere Werte gibt) */
	patch?: (patches: GruppenprozessListePatch<TEintrag, TAttr>[]) => Promise<unknown>;

	/** Legt Einträge auf dem Server an und gibt sie zurück */
	create: (creates: GruppenprozessListeCreate<TEintrag, TAttr>[]) => Promise<Iterable<TEintrag>>;

}

/** Die ausstehende Änderung zu einem Katalogwert */
type GruppenprozessListePending<TValues> =
	| { type: "add", values: TValues }
	| { type: "patch", values: Partial<TValues> }
	| { type: "remove" };

/** Eine Zeile der Übersicht: ein Katalogwert, der bei mindestens einem Datensatz vorkommt oder ergänzt werden soll */
export interface GruppenprozessListeRow<TEintrag> {

	/** Die ID des Katalogwertes */
	idKatalog: number;

	/** Der Text des Katalogwertes */
	text: string;

	/** Die Einträge mit dem Katalogwert */
	eintraege: TEintrag[];

	/** Die IDs der Datensätze, bei denen der Katalogwert vorhanden ist */
	idsPresent: number[];

	/** Die IDs der Datensätze, bei denen der Katalogwert fehlt */
	idsMissing: number[];

}

/**
 * Die ausstehenden Änderungen an den Listen mehrerer Datensätze (z.B. den schulinternen Funktionen der ausgewählten
 * Lehrer). Je Katalogwert gibt es höchstens eine ausstehende Änderung: Er wird bei allen Datensätzen ergänzt, bei denen er
 * fehlt, bei allen entfernt, oder weitere Werte (z.B. Stunden) werden bei allen geändert, die ihn haben. Beim Ergänzen
 * bleiben vorhandene Einträge unverändert. Beim Speichern werden die nötigen Operationen aus den aktuellen Daten
 * bestimmt, sodass es nach einem Fehler wiederholt werden kann.
 *
 * @typeParam TEintrag   der Typ der Einträge in den Listen der Datensätze
 * @typeParam TAttr      die Attribute eines Eintrags, die für alle Datensätze gesetzt werden können (Default: keine)
 */
export class GruppenprozessListe<TEintrag extends object, TAttr extends keyof TEintrag = never> {

	/** Die Konfiguration */
	private readonly _config: GruppenprozessListeConfiguration<TEintrag, TAttr>;

	/** Die ausstehenden Änderungen je Katalogwert; die Map wird bei Änderungen ersetzt, damit die Reaktivität erhalten bleibt */
	private readonly _pending: ShallowRef<ReadonlyMap<number, GruppenprozessListePending<GruppenprozessListeValues<TEintrag, TAttr>>>> = shallowRef(new Map());

	/** Die Zeilen der Übersicht */
	private readonly _rows: ComputedRef<GruppenprozessListeRow<TEintrag>[]>;


	/**
	 * Erzeugt eine Liste ohne ausstehende Änderungen.
	 *
	 * @param config   die Konfiguration
	 */
	public constructor(config: GruppenprozessListeConfiguration<TEintrag, TAttr>) {
		this._config = config;
		this._rows = computed(() => this.createRows());
	}

	/** Erzeugt die Zeilen aus den aktuellen Daten und den zu ergänzenden Katalogwerten in deren Reihenfolge */
	private createRows(): GruppenprozessListeRow<TEintrag>[] {
		const data = this._config.data();
		const eintraege = new Map<number, { id: number, eintrag: TEintrag }[]>();
		for (const [id, liste] of data) {
			for (const eintrag of liste) {
				const idKatalog = this._config.getIdKatalog(eintrag);
				if (idKatalog !== null) {
					eintraege.set(idKatalog, [...(eintraege.get(idKatalog) ?? []), { id, eintrag }]);
				}
			}
		}
		for (const idKatalog of this._pending.value.keys()) {
			if (!eintraege.has(idKatalog)) {
				eintraege.set(idKatalog, []);
			}
		}
		const rows = [...eintraege].map(([idKatalog, matches]) => {
			const idsPresent = new Set(matches.map(match => match.id));
			return {
				idKatalog,
				text: this.getText(idKatalog),
				eintraege: matches.map(match => match.eintrag),
				idsPresent: [...idsPresent],
				idsMissing: [...data.keys()].filter(id => !idsPresent.has(id)),
			};
		});
		return rows.sort((a, b) => this.compare(a.idKatalog, b.idKatalog));
	}

	/** Setzt oder entfernt (null) die ausstehende Änderung zu einem Katalogwert */
	private setPending(idKatalog: number, pending: GruppenprozessListePending<GruppenprozessListeValues<TEintrag, TAttr>> | null): void {
		const newPending = new Map(this._pending.value);
		if (pending === null) {
			newPending.delete(idKatalog);
		} else {
			newPending.set(idKatalog, pending);
		}
		this._pending.value = newPending;
	}

	/**
	 * Gibt die Zeilen der Übersicht zurück.
	 *
	 * @returns die Zeilen in der Reihenfolge der Katalogwerte
	 */
	public get rows(): GruppenprozessListeRow<TEintrag>[] {
		return this._rows.value;
	}

	/**
	 * Gibt den Text eines Katalogwertes für die Anzeige zurück.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 *
	 * @returns der Text
	 */
	public getText(idKatalog: number): string {
		return this._config.getText(idKatalog);
	}

	/**
	 * Vergleicht zwei Katalogwerte für die Reihenfolge in der Anzeige.
	 *
	 * @param idKatalogA   die ID des ersten Katalogwertes
	 * @param idKatalogB   die ID des zweiten Katalogwertes
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	public compare(idKatalogA: number, idKatalogB: number): number {
		return this._config.compare?.(idKatalogA, idKatalogB) ?? this.getText(idKatalogA).localeCompare(this.getText(idKatalogB), "de");
	}

	/**
	 * Gibt die Anzahl der Datensätze der Mehrfachauswahl zurück.
	 *
	 * @returns die Anzahl
	 */
	public get count(): number {
		return this._config.data().size;
	}

	/**
	 * Gibt zurück, ob ausstehende Änderungen vorliegen.
	 *
	 * @returns true, wenn es ausstehende Änderungen gibt
	 */
	public get hasPending(): boolean {
		return this._pending.value.size > 0;
	}

	/**
	 * Beschreibt die ausstehenden Änderungen für die Anzeige, je Art eine Zeile mit den Katalogwerten in ihrer Reihenfolge,
	 * z.B. "Funktionen hinzufügen: A, B".
	 *
	 * @returns die Beschreibungen (hinzufügen, entfernen, ändern), leer wenn es keine ausstehenden Änderungen gibt
	 */
	public get pendingSummary(): string[] {
		const ids = [...this._pending.value.keys()].sort((a, b) => this.compare(a, b));
		const result: string[] = [];
		for (const [type, text] of [["add", "hinzufügen"], ["remove", "entfernen"], ["patch", "ändern"]] as const) {
			const texte = ids.filter(id => this.getPendingType(id) === type).map(id => this.getText(id));
			if (texte.length > 0) {
				result.push(`${this._config.bezeichnung} ${text}: ${texte.join(", ")}`);
			}
		}
		return result;
	}

	/**
	 * Gibt die Art der ausstehenden Änderung zu einem Katalogwert zurück.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 *
	 * @returns die Art oder null, wenn keine Änderung aussteht
	 */
	public getPendingType(idKatalog: number): GruppenprozessListePending<GruppenprozessListeValues<TEintrag, TAttr>>["type"] | null {
		return this._pending.value.get(idKatalog)?.type ?? null;
	}

	/**
	 * Merkt vor, dass der Katalogwert bei allen Datensätzen ergänzt wird, bei denen er fehlt. Fehlt er bei keinem, so wird
	 * nur eine ausstehende Änderung zurückgenommen.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 */
	public add(idKatalog: number): void {
		const row = this.rows.find(row => row.idKatalog === idKatalog);
		const isMissing = (row === undefined) ? (this.count > 0) : (row.idsMissing.length > 0);
		this.setPending(idKatalog, isMissing ? { type: "add", values: { ...this._config.defaultValues } } : null);
	}

	/**
	 * Merkt vor, dass der Katalogwert bei allen Datensätzen entfernt wird. Ist er bei keinem vorhanden, so wird nur eine
	 * ausstehende Änderung zurückgenommen.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 */
	public remove(idKatalog: number): void {
		const isPresent = this.rows.some(row => (row.idKatalog === idKatalog) && (row.idsPresent.length > 0));
		this.setPending(idKatalog, isPresent ? { type: "remove" } : null);
	}

	/**
	 * Nimmt die ausstehende Änderung zu einem Katalogwert zurück.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 */
	public removePending(idKatalog: number): void {
		this.setPending(idKatalog, null);
	}

	/**
	 * Gibt einen weiteren Wert zu einem Katalogwert für die Anzeige zurück: den ausstehenden Wert oder, wenn es keinen gibt,
	 * den gemeinsamen Wert aller vorhandenen Einträge.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 * @param attr        der Name des Wertes
	 *
	 * @returns der Wert oder null, wenn die Einträge verschiedene Werte haben
	 */
	public getValue<K extends TAttr>(idKatalog: number, attr: K): TEintrag[K] | null {
		const pending = this._pending.value.get(idKatalog);
		const values: Partial<GruppenprozessListeValues<TEintrag, TAttr>> = ((pending === undefined) || (pending.type === "remove")) ? {} : pending.values;
		const value = values[attr];
		return (value === undefined) ? this.getCommonValue(idKatalog, attr) : value;
	}

	/** Bestimmt den gemeinsamen Wert aller vorhandenen Einträge zu einem Katalogwert oder null, wenn es keinen gibt */
	private getCommonValue<K extends TAttr>(idKatalog: number, attr: K): TEintrag[K] | null {
		const eintraege = this.rows.find(row => row.idKatalog === idKatalog)?.eintraege ?? [];
		const values = new Set(eintraege.map(eintrag => eintrag[attr]));
		return (values.size === 1) ? [...values][0] : null;
	}

	/**
	 * Merkt einen weiteren Wert zu einem Katalogwert vor. Wird dieser gerade ergänzt, so gilt der Wert für die neuen
	 * Einträge, ansonsten für alle vorhandenen Einträge. Haben diese verschiedene Werte, so ist das Eingabefeld ohne Änderung
	 * leer, und eine geleerte Eingabe (null) nimmt die Änderung zurück.
	 *
	 * @param idKatalog   die ID des Katalogwertes
	 * @param attr        der Name des Wertes
	 * @param value       der neue Wert oder null, wenn die Eingabe leer ist
	 *
	 * @throws DeveloperNotificationException   wenn der Katalogwert entfernt werden soll
	 */
	public setValue<K extends TAttr>(idKatalog: number, attr: K, value: TEintrag[K] | null): void {
		const pending = this._pending.value.get(idKatalog);
		if (pending?.type === "remove") {
			throw new DeveloperNotificationException("Die Werte eines Eintrags, der entfernt werden soll, können nicht geändert werden.");
		}
		if (pending?.type === "add") {
			this.setPending(idKatalog, { type: "add", values: { ...pending.values, [attr]: value } });
			return;
		}
		const values = new Map<string, unknown>(Object.entries({ ...pending?.values, [attr]: value }));
		if ((value === null) && (this.getCommonValue(idKatalog, attr) === null)) {
			values.delete(attr as string);
		}
		this.setPending(idKatalog, (values.size === 0) ? null : { type: "patch", values: Object.fromEntries(values) as Partial<GruppenprozessListeValues<TEintrag, TAttr>> });
	}

	/**
	 * Gibt die Bezeichnungen von Datensätzen für die Anzeige zurück. Es werden höchstens zehn genannt.
	 *
	 * @param ids   die IDs der Datensätze
	 *
	 * @returns die Bezeichnungen
	 */
	public getBezeichnungen(ids: number[]): string {
		const maxCount = 10;
		const names = ids.slice(0, maxCount).map(id => this._config.bezeichnungDatensatz(id)).join("; ");
		return (ids.length > maxCount) ? `${names} und ${ids.length - maxCount} weitere` : names;
	}

	/**
	 * Gibt die Hinweise zu unzulässigen Werten zurück.
	 *
	 * @returns die Hinweise, leer wenn das Speichern möglich ist
	 */
	public get patchHinweise(): string[] {
		const hinweise: string[] = [];
		for (const [idKatalog, pending] of this._pending.value) {
			const message = (pending.type === "remove") ? null : (this._config.validateValues?.(pending.values) ?? null);
			if (message !== null) {
				hinweise.push(`${this._config.bezeichnung} - ${this.getText(idKatalog)}: ${message}`);
			}
		}
		return hinweise;
	}

	/**
	 * Gibt zurück, ob unzulässige Werte das Speichern verhindern.
	 *
	 * @returns true, wenn es unzulässige Werte gibt
	 */
	public hatBlockierendeFehler(): boolean {
		return this.patchHinweise.length > 0;
	}

	/**
	 * Verwirft alle ausstehenden Änderungen.
	 */
	public clearPending(): void {
		this._pending.value = new Map();
	}

	/**
	 * Speichert die ausstehenden Änderungen: zuerst wird gelöscht, dann geändert und zuletzt ergänzt. Bei Erfolg werden sie
	 * verworfen, bei einem Fehler bleiben sie erhalten und der Fehler wird weitergegeben.
	 *
	 * @throws DeveloperNotificationException   wenn unzulässige Werte vorliegen
	 */
	public async patchMultiple(): Promise<void> {
		if (!this.hasPending) {
			return;
		}
		if (this.hatBlockierendeFehler()) {
			throw new DeveloperNotificationException("Die ausstehenden Änderungen dürfen wegen unzulässiger Werte nicht gespeichert werden.");
		}
		await useApiStatusState().call(async () => {
			await this.doRemove();
			await this.doPatch();
			await this.doCreate();
		});
		this.clearPending();
	}

	/** Löscht die Einträge der zu entfernenden Katalogwerte */
	private async doRemove(): Promise<void> {
		const eintraege = this.rows.filter(row => this.getPendingType(row.idKatalog) === "remove").flatMap(row => row.eintraege);
		if (eintraege.length === 0) {
			return;
		}
		await this._config.remove(eintraege);
		for (const liste of this._config.data().values()) {
			for (const eintrag of eintraege) {
				liste.remove(eintrag);
			}
		}
		this._config.commit();
	}

	/** Ändert die Werte der vorhandenen Einträge */
	private async doPatch(): Promise<void> {
		const patches: GruppenprozessListePatch<TEintrag, TAttr>[] = [];
		for (const { idKatalog, eintraege } of this.rows) {
			const pending = this._pending.value.get(idKatalog);
			if (pending?.type === "patch") {
				patches.push(...eintraege.map(eintrag => ({ eintrag, values: pending.values as Partial<Pick<TEintrag, TAttr>> })));
			}
		}
		if (patches.length === 0) {
			return;
		}
		if (this._config.patch === undefined) {
			throw new DeveloperNotificationException("Das Ändern der Werte vorhandener Einträge wird nicht unterstützt.");
		}
		await this._config.patch(patches);
		for (const { eintrag, values } of patches) {
			Object.assign(eintrag, values);
		}
		this._config.commit();
	}

	/** Legt die zu ergänzenden Katalogwerte bei den Datensätzen an, bei denen sie fehlen */
	private async doCreate(): Promise<void> {
		const creates: GruppenprozessListeCreate<TEintrag, TAttr>[] = [];
		for (const { idKatalog, idsMissing } of this.rows) {
			const pending = this._pending.value.get(idKatalog);
			if (pending?.type === "add") {
				creates.push(...idsMissing.map(idDatensatz => ({ idDatensatz, idKatalog, values: pending.values as Pick<TEintrag, TAttr> })));
			}
		}
		if (creates.length === 0) {
			return;
		}
		const eintraege = await this._config.create(creates);
		// Die Daten werden erst hier gelesen, da das Anlegen sie ersetzen kann, z.B. durch neue Abschnittsdaten
		const data = this._config.data();
		for (const eintrag of eintraege) {
			data.get(this._config.getIdDatensatz(eintrag) ?? -1)?.add(eintrag);
		}
		this._config.commit();
	}

}
