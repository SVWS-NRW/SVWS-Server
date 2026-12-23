import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { StundentafelTransferRequest } from "@core/core/data/jahrgang/StundentafelTransferRequest";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useSchuleState } from "@ui/states/SchuleState";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { StundentafelnListeState } from "../StundentafelnListeState";
import { api } from "~/router/Api";
import { getKursartenSchulform } from "~/utils/helfer";

import type { JahrgaengeStundentafelDaten, JahrgaengeStundentafelState } from "./JahrgaengeStundentafelState";

/**
 * Die Implementierung des States der Stundentafeln eines Jahrgangs. Der State wird im Lazy-Modus betrieben, d.h. er lädt
 * seine Daten erst nach der Aktivierung durch den Reiter Stundentafel und folgt dann der Auswahl des Jahrgangs.
 */
export class JahrgaengeStundentafelStateImpl extends GenericDatenStateImpl<JahrgangsDaten, JahrgaengeStundentafelDaten> implements JahrgaengeStundentafelState {

	/**
	 * Erzeugt einen neuen State für die Stundentafeln der Jahrgänge.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<JahrgangsDaten>) {
		super(daten => daten.idJahrgang, auswahl, true);
	}

	public get idJahrgang(): number | null {
		return this.daten?.idJahrgang ?? null;
	}

	public get stundentafeln(): Stundentafel[] {
		const daten = this.daten;
		return (daten === null) ? [] : JahrgaengeStundentafelStateImpl.getStundentafelnSichtbar(daten);
	}

	public getStundentafelText(stundentafel: Stundentafel): string {
		return StundentafelUtils.getText(stundentafel);
	}

	public get transferBlockReason(): string | null {
		const stundentafel = this.stundentafel;
		if (stundentafel === null) {
			return null;
		}
		if (!stundentafel.istSichtbar) {
			return "Die Stundentafel ist nicht sichtbar.";
		}
		return null;
	}

	public get stundentafel(): Stundentafel | null {
		const idStundentafel = this.daten?.idStundentafel ?? null;
		return this.stundentafeln.find(s => s.id === idStundentafel) ?? null;
	}

	public get faecher(): StundentafelFach[] {
		const stundentafel = this.stundentafel;
		if (stundentafel === null) {
			return [];
		}
		return [...stundentafel.faecher].sort((a, b) => StundentafelUtils.comparatorFach.compare(a, b));
	}

	public get selectableFaecher(): FachDaten[] {
		return [...useFaecherState().faecher.list].filter(f => f.istSichtbar);
	}

	public get lehrer(): LehrerListeEintrag[] {
		return (this.daten?.lehrer ?? []).filter(l => l.istSichtbar);
	}

	public getLehrer(id: number | null): LehrerListeEintrag | null {
		return (id === null) ? null : ((this.daten?.lehrer ?? []).find(l => l.id === id) ?? null);
	}

	public get fachklassen(): FachklasseEintrag[] {
		return this.daten?.fachklassen ?? [];
	}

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

	public get defaultKursart(): string | null {
		const puk = ZulaessigeKursart.PUK.daten(useSchuleState().schuljahr)?.kuerzel ?? null;
		return ((puk !== null) && this.kursarten.has(puk)) ? puk : null;
	}

	public get klassen(): KlassenDatenMinimal[] {
		const klassen = this.daten?.klassen ?? [];
		const stundentafel = this.stundentafel;
		if (stundentafel === null) {
			return klassen;
		}
		// Wie beim Zuweisen in Klassen und Lernabschnitten zählen Fachklasse und Schulgliederung der Klasse, die Schulgliederung nur bei allgemeinen Stundentafeln
		// Eine unbekannte Schulgliederung (-1) passt dabei zu keiner Klasse
		const idSchulgliederung = (stundentafel.idJahrgang === null) ? stundentafel.idSchulgliederung : null;
		return klassen.filter(k => ((stundentafel.idFachklasse === null) || (k.idFachklasse === stundentafel.idFachklasse))
			&& ((idSchulgliederung === null) || ((k.idSchulgliederung >= 0) && (k.idSchulgliederung === idSchulgliederung))));
	}

	public hatKompetenzKlasse(idKlasse: number): boolean {
		return StundentafelnListeState.hatKompetenzKlasse(idKlasse);
	}

	public get hasGewichtungAndFachklasse(): boolean {
		return JahrgaengeStundentafelStateImpl.isSchulformWithGewichtung(useSchuleState().schulform);
	}

	public get hasUpdateKompetenz(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	public get hasDeleteKompetenz(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	public get hasTransferKompetenz(): boolean {
		const benutzerState = useBenutzerState();
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
			|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	/**
	 * Lädt die Stundentafeln und die benötigten Kataloge zu dem Jahrgang. Eine bereits ausgewählte Stundentafel bleibt
	 * ausgewählt, wenn sie auch beim neuen Jahrgang angezeigt wird, ansonsten wird die erste Stundentafel ausgewählt.
	 *
	 * @param idJahrgang   die ID des Jahrgangs
	 *
	 * @returns die Daten zu dem Jahrgang
	 */
	public async ladeDaten(idJahrgang: number): Promise<JahrgaengeStundentafelDaten> {
		const idSchuljahresabschnitt = useAbschnittState().auswahl.id;
		const withFachklassen = this.hasGewichtungAndFachklasse;
		const [stundentafeln, lehrer, fachklassen, klassen] = await Promise.all([
			api.server.getStundentafeln(api.schema),
			api.server.getLehrer(api.schema),
			withFachklassen ? api.server.getFachklassen(api.schema) : new ArrayList<FachklasseEintrag>(),
			api.server.getKlassenDatenMinimalBySchuljahresabschnitt(api.schema, idSchuljahresabschnitt),
			useFaecherState().init(),
		]);
		const daten: JahrgaengeStundentafelDaten = {
			idJahrgang,
			stundentafeln: JahrgaengeStundentafelStateImpl.sort([...stundentafeln]),
			idStundentafel: null,
			lehrer: [...lehrer].sort((a, b) => a.kuerzel.localeCompare(b.kuerzel, "de-DE")),
			fachklassen: [...fachklassen],
			klassen: [...klassen].filter(k => k.idJahrgang === idJahrgang).sort((a, b) => (a.kuerzel ?? "").localeCompare(b.kuerzel ?? "", "de-DE")),
		};
		const idVorher = this.daten?.idStundentafel ?? null;
		const visible = JahrgaengeStundentafelStateImpl.getStundentafelnSichtbar(daten);
		daten.idStundentafel = visible.find(s => s.id === idVorher)?.id ?? visible.at(0)?.id ?? null;
		return daten;
	}

	protected doPatch(): Promise<boolean> {
		throw new DeveloperNotificationException("Die Stundentafeln werden über die einzelnen Methoden des States angepasst.");
	}

	public select(id: number | null): void {
		this.update({ idStundentafel: id });
	}

	public async add(data: Partial<Stundentafel>, allgemein: boolean): Promise<void> {
		const idJahrgang = this.getIdJahrgangOrException();
		let request: Partial<Stundentafel>;
		if (allgemein) {
			request = { ...data, idJahrgang: null };
		} else {
			const { idSchulgliederung: _, ...rest } = data;
			request = { ...rest, idJahrgang };
		}
		const result = await api.server.addStundentafel(request, api.schema);
		this.update({ stundentafeln: JahrgaengeStundentafelStateImpl.sort([...this.datenOrException().stundentafeln, result]), idStundentafel: result.id });
	}

	public async patchStundentafel(data: Partial<Stundentafel>): Promise<void> {
		const stundentafel = this.getStundentafelOrException();
		const result = await api.server.patchStundentafel(data, api.schema, stundentafel.id);
		result.faecher = stundentafel.faecher;
		this.replaceStundentafel(result);
	}

	public async remove(): Promise<void> {
		const stundentafel = this.getStundentafelOrException();
		const ids = new ArrayList<number>();
		ids.add(stundentafel.id);
		const responses = await api.server.deleteStundentafeln(ids, api.schema);
		for (const response of responses) {
			if (!response.success) {
				throw new DeveloperNotificationException(`Die Stundentafel ${stundentafel.bezeichnung} konnte nicht gelöscht werden: ${[...response.log].join(" ")}`);
			}
		}
		this.update({ stundentafeln: this.datenOrException().stundentafeln.filter(s => s.id !== stundentafel.id) });
		this.update({ idStundentafel: this.stundentafeln.at(0)?.id ?? null });
	}

	public async addFach(data: Partial<StundentafelFach>): Promise<void> {
		const stundentafel = this.getStundentafelOrException();
		const result = await api.server.addStundentafelFach({ ...data, idStundentafel: stundentafel.id }, api.schema);
		stundentafel.faecher.add(result);
		this.replaceStundentafel(stundentafel);
	}

	public async patchFach(id: number, data: Partial<StundentafelFach>): Promise<void> {
		const stundentafel = this.getStundentafelOrException();
		const result = await api.server.patchStundentafelFach(data, api.schema, id);
		const faecher = new ArrayList<StundentafelFach>();
		for (const fach of stundentafel.faecher) {
			faecher.add((fach.id === id) ? result : fach);
		}
		stundentafel.faecher = faecher;
		this.replaceStundentafel(stundentafel);
	}

	public async removeFaecher(ids: number[]): Promise<void> {
		if (ids.length === 0) {
			return;
		}
		const stundentafel = this.getStundentafelOrException();
		const listIds = new ArrayList<number>();
		for (const id of ids) {
			listIds.add(id);
		}
		const responses = await api.server.deleteStundentafelFaecher(listIds, api.schema);
		const removed = new Set<number>();
		for (const response of responses) {
			if (response.success && (response.id !== null)) {
				removed.add(response.id);
			}
		}
		const faecher = new ArrayList<StundentafelFach>();
		for (const fach of stundentafel.faecher) {
			if (!removed.has(fach.id)) {
				faecher.add(fach);
			}
		}
		stundentafel.faecher = faecher;
		this.replaceStundentafel(stundentafel);
		if (removed.size !== ids.length) {
			throw new DeveloperNotificationException("Nicht alle ausgewählten Fächer konnten aus der Stundentafel entfernt werden.");
		}
	}

	public async transfer(idsKlassen: number[]): Promise<StundentafelTransferResponse> {
		const request = new StundentafelTransferRequest();
		request.idStundentafel = this.getStundentafelOrException().id;
		for (const id of idsKlassen) {
			request.idsKlassen.add(id);
		}
		return await api.server.transferStundentafel(request, api.schema, useAbschnittState().auswahl.id);
	}

	private getIdJahrgangOrException(): number {
		const daten = this.daten;
		if (daten === null) {
			throw new DeveloperNotificationException("Es sind keine Stundentafeln eines Jahrgangs geladen.");
		}
		return daten.idJahrgang;
	}

	private getStundentafelOrException(): Stundentafel {
		const stundentafel = this.stundentafel;
		if (stundentafel === null) {
			throw new DeveloperNotificationException("Es ist keine Stundentafel ausgewählt.");
		}
		return stundentafel;
	}

	private replaceStundentafel(stundentafel: Stundentafel): void {
		const stundentafeln = this.datenOrException().stundentafeln.map(s => (s.id === stundentafel.id) ? stundentafel : s);
		this.update({ stundentafeln: JahrgaengeStundentafelStateImpl.sort(stundentafeln) });
	}

	/**
	 * Übernimmt Änderungen in die Daten. Es wird ein neues Daten-Objekt gesetzt, damit die Änderung reaktiv sichtbar wird.
	 *
	 * @param patch   die Änderungen
	 */
	private update(patch: Partial<JahrgaengeStundentafelDaten>): void {
		this.setDaten({ ...this.datenOrException(), ...patch });
	}

	// Alle allgemeinen Stundentafeln werden angezeigt, damit sie auch nach einer Änderung der Schulgliederung bearbeitet werden können
	private static getStundentafelnSichtbar(daten: JahrgaengeStundentafelDaten): Stundentafel[] {
		const ofJahrgang = daten.stundentafeln.filter(s => (s.idJahrgang !== null) && (s.idJahrgang === daten.idJahrgang));
		const allgemein = daten.stundentafeln.filter(s => s.idJahrgang === null);
		return [...ofJahrgang, ...allgemein];
	}

	private static sort(stundentafeln: Stundentafel[]): Stundentafel[] {
		return stundentafeln.sort((a, b) => StundentafelUtils.comparator.compare(a, b));
	}

	private static isSchulformWithGewichtung(schulform: Schulform): boolean {
		return (schulform === Schulform.BK) || (schulform === Schulform.SB) || (schulform === Schulform.HI);
	}

}
