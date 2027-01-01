import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { VersetzungsvermerkKatalogEintrag } from "@core/asd/data/schueler/VersetzungsvermerkKatalogEintrag";
import type { SchulabschlussAllgemeinbildendKatalogEintrag } from "@core/asd/data/schule/SchulabschlussAllgemeinbildendKatalogEintrag";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { GYAbschlussManager } from "@core/core/abschluss/gy/GYAbschlussManager";
import { ServiceGYAbschlussberechnung } from "@core/core/abschluss/gy/ServiceGYAbschlussberechnung";
import { HSAbschlussManager } from "@core/core/abschluss/hs/HSAbschlussManager";
import { ServiceHSAbschlussberechnung } from "@core/core/abschluss/hs/ServiceHSAbschlussberechnung";
import { RSAbschlussManager } from "@core/core/abschluss/rs/RSAbschlussManager";
import { ServiceRSAbschlussberechnung } from "@core/core/abschluss/rs/ServiceRSAbschlussberechnung";
import type { ServiceSek1Abschlussberechnung } from "@core/core/abschluss/sek1/ServiceSek1Abschlussberechnung";
import type { Abschlussberechnung } from "@core/core/data/abschluss/Abschlussberechnung";
import type { Abschlussdaten } from "@core/core/data/abschluss/Abschlussdaten";
import type { AbschlussFach } from "@core/core/data/abschluss/AbschlussFach";
import type { AbschlussFaecher } from "@core/core/data/abschluss/AbschlussFaecher";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import { KlassenUtils } from "@core/core/utils/klassen/KlassenUtils";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useSchuleState } from "@ui/states/SchuleState";
import { useServerState } from "@ui/states/ServerState";
import { FaecherListeManager } from "@ui/ui/manager/kataloge/FaecherListeManager";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";
import { StundentafelnListeState } from "~/states/StundentafelnListeState";

import type { SchuelerLernabschnitteState } from "./SchuelerLernabschnitteState";

/** Die Bildungsgänge, für die es eine eigene Ansicht der Versetzungs- und Abschlussberechnung gibt */
export type SchuelerAbschlussBereich = "Hauptschule" | "Realschule" | "Gymnasium";

/** Der reaktive State der Abschlussdaten */
interface SchuelerAbschlussReactiveState {

	/** Die Abschlussdaten des Lernabschnitts oder null, wenn keine geladen sind */
	daten: Abschlussdaten | null;

	/** Die aus den Leistungsdaten aggregierten Fächer für die Berechnung oder null, wenn für den Lernabschnitt keine Berechnung vorgesehen ist */
	faecher: AbschlussFaecher | null;

	/** Die sortierten Klassen des Schuljahresabschnittes, welcher auf den des Lernabschnitts folgt, oder null, wenn keine geladen sind */
	folgeklassen: { idSchuljahresabschnitt: number, klassen: KlassenDaten[] } | null;

}

/**
 * Der State für die Versetzung und den Abschluss zu dem ausgewählten Lernabschnitt eines Schülers. Die Daten gehören zu dem
 * ausgewählten Lernabschnitt (siehe {@link SchuelerLernabschnitteState}) und werden nur geladen, solange die zugehörige Ansicht
 * aktiv ist. Die Berechnung erfolgt im Client anhand der vom Server aggregierten Fächer.
 */
export class SchuelerAbschlussState extends StateManager<SchuelerAbschlussReactiveState> {

	/** Die Prüfungsordnung, nach der in der Sekundarstufe I Abschlüsse vergeben werden */
	private static readonly PRUEFUNGSORDNUNG = "APO-SI05";

	/** Der State der Lernabschnitte mit dem ausgewählten Lernabschnitt */
	private readonly _lernabschnitte: SchuelerLernabschnitteState;

	/**
	 * Erzeugt einen neuen State für die Abschlussdaten.
	 *
	 * @param lernabschnitte   der State der Lernabschnitte mit dem ausgewählten Lernabschnitt
	 */
	public constructor(lernabschnitte: SchuelerLernabschnitteState) {
		super(() => ({ daten: null, faecher: null, folgeklassen: null }));
		this._lernabschnitte = lernabschnitte;
	}

	/**
	 * Gibt an, nach welchen Regeln die Versetzung und der Abschluss des ausgewählten Lernabschnitts bestimmt werden. Danach richtet
	 * sich, welche Ansicht angezeigt wird und welche Berechnung verwendet wird. Am Gymnasium ist dies nur in der Sekundarstufe I möglich.
	 *
	 * @returns der Bereich oder null, wenn dieser noch nicht unterstützt wird
	 */
	public get bereich(): SchuelerAbschlussBereich | null {
		switch (useSchuleState().schulform) {
			case Schulform.H: return "Hauptschule";
			case Schulform.R: return "Realschule";
			case Schulform.GY: return (this._lernabschnitte.statistikJahrgang?.istGymOb() ?? false) ? null : "Gymnasium";
			default: return null;
		}
	}

	/**
	 * Gibt an, ob für den Bereich eine Berechnung zur Verfügung steht. Diese ist nur im Entwicklungsmodus freigegeben.
	 *
	 * @returns true, wenn eine Berechnung zur Verfügung steht
	 */
	public get hatBerechnung(): boolean {
		return (this.bereich !== null) && useServerState().hasDev;
	}

	/**
	 * Gibt die Abschlussdaten des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Abschlussdaten oder null, wenn zu diesem keine geladen sind
	 */
	public get daten(): Abschlussdaten | null {
		const daten = this._state.value.daten;
		return ((daten !== null) && this._lernabschnitte.hatAuswahl && (daten.idLernabschnitt === this._lernabschnitte.lernabschnitt.id)) ? daten : null;
	}

	/**
	 * Gibt den Versetzungsvermerk des ausgewählten Lernabschnitts zurück. Dieser ist bei allen Schulformen verfügbar. Fehlt der Vermerk,
	 * so gibt der Server bei den Lernabschnittsdaten die ID -1 an.
	 *
	 * @returns der Katalogeintrag des Versetzungsvermerks oder null, wenn keiner eingetragen ist
	 */
	public get versetzungsvermerk(): VersetzungsvermerkKatalogEintrag | null {
		return Versetzungsvermerk.data().getEintragByID(this._lernabschnitte.lernabschnitt.idVersetzungsvermerk);
	}

	/**
	 * Gibt die Klassen zurück, die als Folgeklasse eingetragen werden können. Dies sind die Klassen des Schuljahresabschnittes, welcher
	 * auf den des ausgewählten Lernabschnitts folgt.
	 *
	 * @returns die sortierten Klassen, leer, wenn es keinen folgenden Schuljahresabschnitt gibt
	 */
	public get folgeklassen(): KlassenDaten[] {
		const folgeklassen = this._state.value.folgeklassen;
		return ((folgeklassen !== null) && (folgeklassen.idSchuljahresabschnitt === this._lernabschnitte.schuljahresabschnitt.idFolgeAbschnitt))
			? folgeklassen.klassen : [];
	}

	/**
	 * Gibt die bei dem ausgewählten Lernabschnitt eingetragene Folgeklasse zurück.
	 *
	 * @returns die Folgeklasse oder null, wenn keine eingetragen ist oder diese nicht zu dem folgenden Schuljahresabschnitt gehört
	 */
	public get folgeklasse(): KlassenDaten | null {
		return this.folgeklassen.find(k => k.id === this._lernabschnitte.lernabschnitt.folgeklassenID) ?? null;
	}

	/**
	 * Gibt die Fächer zurück, die in die Berechnung eingehen.
	 *
	 * @returns die Fächer oder null, wenn für den Lernabschnitt keine Berechnung vorgesehen ist
	 */
	public get faecher(): AbschlussFaecher | null {
		return (this.daten === null) ? null : this._state.value.faecher;
	}

	private get faecherSchule(): FachDaten[] {
		return [...useFaecherState().faecher.list].sort((a, b) => FaecherListeManager.comparator.compare(a, b));
	}

	/**
	 * Gibt die Kürzel der Fächer zurück, die als Nachprüfungsfächer eingetragen werden können. Dies sind die Fächer der Leistungsdaten
	 * des ausgewählten Lernabschnitts und bereits eingetragene Fächer, auch wenn es zu diesen keine Leistungsdaten (mehr) gibt.
	 *
	 * @returns die Kürzel der Fächer
	 */
	public get nachpruefungsfaecher(): string[] {
		const idsFaecher = new Set([...this._lernabschnitte.lernabschnitt.leistungsdaten].map(l => l.fachID));
		const kuerzel = this.faecherSchule.filter(f => idsFaecher.has(f.id)).map(f => f.kuerzel);
		return [...new Set([...kuerzel, ...this.daten?.npFaecher ?? []])];
	}

	/** Die Kürzel der Fächer der Fächergruppe 1 in dem Jahrgang des Lernabschnitts */
	private get kuerzelFaechergruppe1(): string[] {
		const faecher = this.faecher;
		if (faecher === null) {
			return [];
		}
		switch (this.bereich) {
			case "Hauptschule": return [...HSAbschlussManager.getFaecherFG1(faecher.jahrgang, faecher.typKlasse10)];
			case "Gymnasium": return [...GYAbschlussManager.getFaecherFG1(faecher.faecher)];
			default: return [...RSAbschlussManager.getFaecherFG1(faecher.jahrgang, faecher.schulgliederung)];
		}
	}

	/**
	 * Gibt die Fächer für die Anzeige zurück. Zuerst kommen die Fächer der Fächergruppe 1 in der Reihenfolge der Regelungen, danach die
	 * übrigen Fächer nach der Sortierung der Fächer der Schule und zuletzt die Lernbereichsnoten.
	 *
	 * @returns die sortierten Fächer
	 */
	public get faecherSortiert(): AbschlussFach[] {
		const kuerzelFG1 = this.kuerzelFaechergruppe1;
		const faecherSchule = this.faecherSchule.map(f => f.kuerzel);
		const getIndex = (liste: string[], kuerzel: string | null) => {
			const index = liste.findIndex(k => k === kuerzel);
			return (index < 0) ? liste.length : index;
		};
		return [...this.faecher?.faecher ?? []].sort((a, b) => {
			const vergleich = getIndex(kuerzelFG1, a.kuerzel) - getIndex(kuerzelFG1, b.kuerzel);
			return (vergleich === 0) ? (getIndex(faecherSchule, a.kuerzelSchule) - getIndex(faecherSchule, b.kuerzelSchule)) : vergleich;
		});
	}

	/**
	 * Gibt an, ob das Fach in dem Jahrgang des Lernabschnitts bei der Versetzung bzw. beim Abschluss zur Fächergruppe 1 gehört.
	 *
	 * @param fach   das Fach
	 *
	 * @returns true, wenn das Fach zur Fächergruppe 1 gehört
	 */
	public istFaechergruppe1(fach: AbschlussFach): boolean {
		return this.kuerzelFaechergruppe1.includes(fach.kuerzel);
	}

	/**
	 * Gibt den Typ der Klasse 10 an der Hauptschule zurück. Dieser ergibt sich aus der Prüfungsordnung des ausgewählten Lernabschnitts.
	 *
	 * @returns der Typ oder null, wenn sich aus der Prüfungsordnung keiner ergibt
	 */
	private get typKlasse10(): string | null {
		switch (this._lernabschnitte.lernabschnitt.pruefungsOrdnung) {
			case "H/APO-SI05/10A": return HSAbschlussManager.TYP_A;
			case "H/APO-SI05/10B": return HSAbschlussManager.TYP_B;
			default: return null;
		}
	}

	/**
	 * Gibt an, ob bei dem ausgewählten Lernabschnitt an der Hauptschule in der Klasse 10 noch die Prüfungsordnung mit dem Typ der Klasse
	 * fehlt. Ohne diese können dort weder ein Abschluss noch eine Berechnung gespeichert werden.
	 *
	 * @returns true, wenn der Typ der Klasse 10 fehlt
	 */
	public get fehltTypKlasse10(): boolean {
		return (this.bereich === "Hauptschule") && (this._lernabschnitte.statistikJahrgang === Jahrgaenge.JAHRGANG_10) && (this.typKlasse10 === null);
	}

	private getAbschluesseJahrgang(jahrgang: string | null, gliederung: string | null): Iterable<SchulabschlussAllgemeinbildend> {
		switch (this.bereich) {
			case "Hauptschule": return HSAbschlussManager.getAbschluesse(jahrgang, this.typKlasse10);
			case "Gymnasium": return GYAbschlussManager.getAbschluesse(jahrgang);
			default: return RSAbschlussManager.getAbschluesse(jahrgang, gliederung);
		}
	}

	/**
	 * Gibt die Abschlüsse zurück, die für den ausgewählten Lernabschnitt eingetragen werden können. Dies sind die Abschlüsse, die in dem
	 * Jahrgang erworben werden können, und ein bereits eingetragener Abschluss.
	 *
	 * @returns die Katalogeinträge der Abschlüsse
	 */
	public get abschluesse(): SchulabschlussAllgemeinbildendKatalogEintrag[] {
		if (this.bereich === null) {
			return [];
		}
		const { schuljahr, statistikJahrgang, gliederung } = this._lernabschnitte;
		const jahrgang = statistikJahrgang?.daten(schuljahr)?.schluessel ?? null;
		const abschluesse = [...this.getAbschluesseJahrgang(jahrgang, gliederung?.daten(schuljahr)?.kuerzel ?? null)].map(abschluss => abschluss.daten(schuljahr));
		const idAbschluss = this.daten?.idAbschluss ?? null;
		if ((idAbschluss !== null) && !abschluesse.some(eintrag => eintrag?.id === idAbschluss)) {
			abschluesse.push(SchulabschlussAllgemeinbildend.data().getEintragByID(idAbschluss));
		}
		return abschluesse.filter(eintrag => eintrag !== null);
	}

	/**
	 * Gibt an, ob der Abschluss des ausgewählten Lernabschnitts eine Prognose sein kann. Eine Prognose ist ab der Klasse 9 an der
	 * Gesamtschule und an der Sekundarschule vorgesehen (VV 8.1 zu § 8 Abs. 1 APO-S I) und wird entsprechend auch an der PRIMUS-Schule
	 * verwendet. Ausgenommen ist die kooperative Sekundarschule mit drei Bildungsgängen, für die die Regelungen der Hauptschule, der
	 * Realschule bzw. des Gymnasiums gelten (§ 20 Abs. 8 Nr. 1 APO-S I).
	 *
	 * @returns true, wenn eine Prognose vorgesehen ist
	 */
	public get hatPrognose(): boolean {
		const { statistikJahrgang, gliederung } = this._lernabschnitte;
		if ((statistikJahrgang !== Jahrgaenge.JAHRGANG_09) && (statistikJahrgang !== Jahrgaenge.JAHRGANG_10)) {
			return false;
		}
		const schulform = useSchuleState().schulform;
		if (schulform === Schulform.SK) {
			return (gliederung !== Schulgliederung.H) && (gliederung !== Schulgliederung.R) && (gliederung !== Schulgliederung.GY);
		}
		return (schulform === Schulform.GE) || (schulform === Schulform.PS);
	}

	/**
	 * Gibt an, ob der Benutzer die Daten des ausgewählten Lernabschnitts ändern darf.
	 *
	 * @returns true, wenn der Benutzer die Kompetenz für die Klasse des Lernabschnitts hat
	 */
	public get hatKompetenzUpdate(): boolean {
		return StundentafelnListeState.hatKompetenzKlasse(this._lernabschnitte.lernabschnitt.klassenID);
	}

	/**
	 * Gibt an, ob bei dem Lernabschnitt eine Prüfungsordnung eingetragen ist, zu der in dieser Ansicht kein Abschluss eingetragen werden kann.
	 *
	 * @returns true, wenn die Prüfungsordnung nicht unterstützt wird
	 */
	public get hatAnderePruefungsordnung(): boolean {
		return (this.daten !== null) && (this.daten.pruefungsordnung === null) && (this._lernabschnitte.lernabschnitt.pruefungsOrdnung !== null);
	}

	/**
	 * Gibt an, ob bei einer Berechnung bereits vorhandene Angaben überschrieben werden.
	 *
	 * @returns true, wenn ein Abschluss, eine Abschlussart, Nachprüfungsfächer, ein Versetzungsvermerk oder eine andere Prüfungsordnung
	 * eingetragen ist
	 */
	public get hatEintraege(): boolean {
		return ((this.daten?.idAbschluss ?? null) !== null) || ((this.daten?.kuerzelAbschlussNichtZugeordnet ?? null) !== null)
			|| ((this.daten?.idAbschlussart ?? null) !== null) || !(this.daten?.npFaecher.isEmpty() ?? true)
			|| (this.versetzungsvermerk !== null) || this.hatAnderePruefungsordnung;
	}

	/**
	 * Lädt die möglichen Folgeklassen und, sofern der Bereich unterstützt wird, die Abschlussdaten zu dem ausgewählten Lernabschnitt und
	 * die Fächer für die Berechnung, wenn diese zur Verfügung steht.
	 * Die Fächer sind nur zu dem aktuellen Lernabschnitt eines Schuljahresabschnittes verfügbar, nicht zu früheren vor einem Wechsel.
	 */
	public async load(): Promise<void> {
		if (this.bereich === null) {
			this.setPatchedState({ daten: null, faecher: null, folgeklassen: await this.ladeFolgeklassen() });
			return;
		}
		const { id, schuelerID, schuljahresabschnitt, wechselNr } = this._lernabschnitte.lernabschnitt;
		const [daten, faecher, folgeklassen] = await Promise.all([
			api.server.getSchuelerAbschlussinformationenByLernabschnittID(api.schema, id),
			(this.hatBerechnung && (wechselNr === 0)) ? api.server.getSchuelerAbschlussFaecher(api.schema, schuelerID, schuljahresabschnitt) : null,
			this.ladeFolgeklassen(),
		]);
		this.setPatchedState({ daten, faecher, folgeklassen });
	}

	private async ladeFolgeklassen(): Promise<SchuelerAbschlussReactiveState["folgeklassen"]> {
		const idSchuljahresabschnitt = this._lernabschnitte.schuljahresabschnitt.idFolgeAbschnitt;
		if (idSchuljahresabschnitt === null) {
			return null;
		}
		const bisherige = this._state.value.folgeklassen;
		if (bisherige?.idSchuljahresabschnitt === idSchuljahresabschnitt) {
			return bisherige;
		}
		const klassen = await api.server.getListKlassenDatenBySchuljahresabschnitt(api.schema, idSchuljahresabschnitt);
		return { idSchuljahresabschnitt, klassen: [...klassen].sort((a, b) => KlassenUtils.comparator.compare(a, b)) };
	}

	/**
	 * Passt die Abschlussdaten des ausgewählten Lernabschnitts an. Da diese auch Teil der Lernabschnittsdaten sind, werden jene danach
	 * neu geladen.
	 *
	 * @param data   die Änderungen
	 */
	public patch = async (data: Partial<Abschlussdaten>): Promise<void> => {
		const daten = this.daten;
		if (daten === null) {
			return;
		}
		// Ein Abschluss kann nur zusammen mit einer Prüfungsordnung gespeichert werden
		const istOhnePruefungsordnung = (daten.pruefungsordnung === null) && !this.hatAnderePruefungsordnung;
		const patch = ((data.idAbschluss ?? null) !== null) && istOhnePruefungsordnung
			? { pruefungsordnung: SchuelerAbschlussState.PRUEFUNGSORDNUNG, ...data } : data;
		this.setPatchedState({ daten: await api.server.patchSchuelerAbschlussinformationen(patch, api.schema, daten.idLernabschnitt) });
		await this._lernabschnitte.reloadLernabschnitt();
	};

	private createBerechnung(): ServiceSek1Abschlussberechnung {
		switch (this.bereich) {
			case "Hauptschule": return new ServiceHSAbschlussberechnung();
			case "Gymnasium": return new ServiceGYAbschlussberechnung();
			default: return new ServiceRSAbschlussberechnung();
		}
	}

	/**
	 * Führt die Versetzungs- und Abschlussberechnung durch und speichert das Ergebnis, sofern eine Berechnung möglich war. Der
	 * Versetzungsvermerk bleibt unverändert, wenn die Berechnung keinen ergeben hat, d.h. vor dem Ende des Schuljahres.
	 *
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen bei der Versetzung unberücksichtigt bleiben können
	 *
	 * @returns das Ergebnis der Berechnung oder null, wenn für den Lernabschnitt keine Berechnung vorgesehen ist
	 */
	public berechne = async (mahnungen: boolean): Promise<Abschlussberechnung | null> => {
		const faecher = this.faecher;
		if (faecher === null) {
			return null;
		}
		const anzahlAbschnitte = useSchuleState().stammdaten.schuleAbschnitte.anzahlAbschnitte;
		const ergebnis = this.createBerechnung().berechne(faecher, mahnungen, anzahlAbschnitte);
		if (ergebnis.istBerechnet) {
			const { pruefungsordnung, idAbschluss, idAbschlussart, istAbschlussPrognose, idVersetzungsvermerk, npFaecher, textErgebnisPruefungsalgorithmus } = ergebnis.daten;
			const patch: Partial<Abschlussdaten> = { pruefungsordnung, idAbschluss, idAbschlussart, istAbschlussPrognose, npFaecher, textErgebnisPruefungsalgorithmus };
			if (idVersetzungsvermerk !== null) {
				patch.idVersetzungsvermerk = idVersetzungsvermerk;
			}
			await this.patch(patch);
		}
		return ergebnis;
	};

}
