import { shallowRef } from "vue";

import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useSchuleState } from "@ui/states/SchuleState";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";
import { getKursartenSchulform } from "~/utils/helfer";

/**
 * Der State für die Daten und die Fächer der gewählten Stundentafel. Die Daten sind die des Eintrags der Auswahlliste, so dass
 * beim Wechsel der Auswahl keine weitere Anfrage an den Server erfolgt. Änderungen werden auch in den Eintrag der aktuellen
 * Auswahlliste übernommen.
 */
export class StundentafelnStammdatenState extends GenericDatenStateImpl<Stundentafel, Stundentafel> {

	/** Die Auswahl der Stundentafeln, deren Einträge zugleich die Daten sind */
	private readonly _stundentafeln: GenericAuswahlHost<Stundentafel>;

	/** Der Katalog der Lehrkräfte der Schule, auch der nicht sichtbaren */
	private readonly _lehrer: AuswahlKatalog<LehrerListeEintrag>;

	/** Die Anzahl der Änderungen, die gerade gespeichert werden */
	private readonly _savingCount = shallowRef<number>(0);

	/**
	 * Erzeugt einen neuen State für die Daten der Stundentafeln.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State anhängt
	 * @param lehrer    der Katalog der Lehrkräfte der Schule
	 */
	public constructor(auswahl: GenericAuswahlHost<Stundentafel>, lehrer: AuswahlKatalog<LehrerListeEintrag>) {
		super(daten => daten.id, auswahl);
		this._stundentafeln = auswahl;
		this._lehrer = lehrer;
	}

	public ladeDaten(id: number): Promise<Stundentafel> {
		return Promise.resolve(this.getEintragOrException(id));
	}

	/** Gibt an, ob gerade Änderungen an einer Stundentafel oder ihren Fächern gespeichert werden */
	public get isSaving(): boolean {
		return this._savingCount.value > 0;
	}

	/**
	 * Wartet auf das Speichern einer Änderung und berücksichtigt diese solange bei {@link isSaving}.
	 *
	 * @param request   die Promise zu dem Speichern
	 *
	 * @returns das Ergebnis des Speicherns
	 */
	private async trackSaving<T>(request: Promise<T>): Promise<T> {
		this._savingCount.value++;
		try {
			return await request;
		} finally {
			this._savingCount.value--;
		}
	}

	public override async patch(data: Partial<Stundentafel>): Promise<boolean> {
		return await this.trackSaving(super.patch(data));
	}

	protected async doPatch(data: Partial<Stundentafel>, id: number): Promise<boolean> {
		await api.server.patchStundentafel(data, api.schema, id);
		return true;
	}

	// Die Daten sind immer der Eintrag der aktuellen Auswahlliste. Nach einem erneuten Laden der Liste, z. B. beim Wechsel des
	// Schuljahresabschnitts, wären sie sonst noch der Eintrag der vorherigen Liste mit ggf. veralteten Werten.
	public override setDaten(daten: Stundentafel | null): void {
		super.setDaten((daten === null) ? null : this.getEintragOrException(daten.id));
	}

	/** Die Fächer der gewählten Stundentafel, sortiert nach der Sortierung */
	public get faecher(): StundentafelFach[] {
		return [...(this.daten?.faecher ?? [])].sort((a, b) => StundentafelUtils.comparatorFach.compare(a, b));
	}

	/** Die Fächer der Schule, die einer Stundentafel zugeordnet werden können */
	public get selectableFaecher(): FachDaten[] {
		return [...useFaecherState().faecher.list].filter(f => f.istSichtbar);
	}

	/** Die sichtbaren Lehrkräfte der Schule, die einem Fach neu zugeordnet werden können */
	public get lehrer(): LehrerListeEintrag[] {
		return [...this._lehrer.list()].filter(l => l.istSichtbar);
	}

	/**
	 * Gibt die Lehrkraft mit der ID zurück, auch wenn sie nicht sichtbar ist, damit bereits zugeordnete Lehrkräfte angezeigt werden.
	 *
	 * @param id   die ID der Lehrkraft oder null
	 *
	 * @returns die Lehrkraft oder null, wenn es keine Lehrkraft mit der ID gibt
	 */
	public getLehrer(id: number | null): LehrerListeEintrag | null {
		return (id === null) ? null : this._lehrer.get(id);
	}

	/**
	 * Die an der Schulform im Schuljahr der Schule zulässigen allgemeinen Kursarten (Kürzel → Bezeichnung), nach Kürzel sortiert.
	 * Wie bei den Kursen sind das die allgemeinen Kursarten (z. B. GK, LK, DK) und die Kursarten ohne allgemeine Kursart sowie
	 * E und G. Zusätzlich ist PUK enthalten. Spezielle Kursarten wie GKM oder LK1 sind nicht enthalten.
	 */
	public get kursarten(): Map<string, string> {
		const { schuljahr, schulform } = useSchuleState();
		const result = getKursartenSchulform(schuljahr, schulform);
		// Anders als ein Kurs kann ein Fach einer Stundentafel auch im Klassenverband unterrichtet werden
		const puk = ZulaessigeKursart.PUK.daten(schuljahr);
		if ((puk !== null) && ZulaessigeKursart.PUK.hatSchulform(schuljahr, schulform)) {
			result.set(puk.kuerzel, puk.text);
		}
		return new Map([...result.entries()].sort());
	}

	/** Die Kursart, mit der neue Fächer der Stundentafel vorbelegt werden: PUK, sofern an der Schulform zulässig, sonst null */
	public get defaultKursart(): string | null {
		const puk = ZulaessigeKursart.PUK.daten(useSchuleState().schuljahr)?.kuerzel ?? null;
		return ((puk !== null) && this.kursarten.has(puk)) ? puk : null;
	}

	/**
	 * Fügt der gewählten Stundentafel ein Fach hinzu.
	 *
	 * @param data   die Daten des Faches
	 */
	public async addFach(data: Partial<StundentafelFach>): Promise<void> {
		const idStundentafel = this.datenOrException().id;
		const result = await this.trackSaving(api.server.addStundentafelFach(data, api.schema, idStundentafel));
		this.updateFaecher(idStundentafel, faecher => [...faecher.filter(f => f.id !== result.id), result]);
	}

	/**
	 * Ändert ein Fach der gewählten Stundentafel.
	 *
	 * @param id     die ID des Fach-Eintrags
	 * @param data   die zu ändernden Daten
	 */
	public async patchFach(id: number, data: Partial<StundentafelFach>): Promise<void> {
		const idStundentafel = this.datenOrException().id;
		const result = await this.trackSaving(api.server.patchStundentafelFach(data, api.schema, id));
		this.updateFaecher(idStundentafel, faecher => faecher.map(f => (f.id === id) ? result : f));
	}

	/**
	 * Entfernt Fächer aus der gewählten Stundentafel.
	 *
	 * @param ids   die IDs der Fach-Einträge
	 */
	public async removeFaecher(ids: number[]): Promise<void> {
		if (ids.length === 0) {
			return;
		}
		const idStundentafel = this.datenOrException().id;
		const responses = await this.trackSaving(api.server.deleteStundentafelFaecher(ArrayList.of(...ids), api.schema));
		const removed = new Set<number>();
		for (const response of responses) {
			if (response.success && (response.id !== null)) {
				removed.add(response.id);
			}
		}
		this.updateFaecher(idStundentafel, faecher => faecher.filter(f => !removed.has(f.id)));
		if (removed.size !== ids.length) {
			throw new DeveloperNotificationException("Nicht alle ausgewählten Fächer konnten aus der Stundentafel entfernt werden.");
		}
	}

	/**
	 * Passt die Fächer einer Stundentafel nach der Antwort des Servers an. Maßgeblich ist der Eintrag der aktuellen Liste, da
	 * während der Anfrage die Liste neu geladen oder eine andere Stundentafel gewählt worden sein kann.
	 *
	 * @param id       die ID der Stundentafel, die bei der Anfrage gewählt war
	 * @param update   die Funktion, welche aus den bisherigen Fächern die neuen bestimmt
	 */
	private updateFaecher(id: number, update: (faecher: StundentafelFach[]) => StundentafelFach[]): void {
		const stundentafel = this._stundentafeln.getEntry(id);
		if (stundentafel === null) {
			return;
		}
		stundentafel.faecher = ArrayList.of(...update([...stundentafel.faecher]));
		if (this.id === id) {
			this.setDaten(stundentafel);
		}
	}

}
