import type { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import type { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { DateUtils } from "@core/core/utils/DateUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { MultiModelProxy, MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { useApiStatusState } from "@ui/states/ApiStatusState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { ValidatorDateStartEnd } from "@ui/validation/common/ValidatorDateStartEnd";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { GruppenprozessListe } from "../GruppenprozessListe";
import { api } from "~/router/Api";

import { SchuelerSchulbesuchMultiModelProxy } from "./SchuelerSchulbesuchMultiModelProxy";

/** Die Angaben zu einer bisher besuchten Schule, die für alle Schüler gesetzt werden können (wie in der Einzelansicht) */
type BisherigeSchuleAttribut = "datumVon" | "datumBis" | "jahrgangVon" | "jahrgangBis" | "schluesselSchulgliederung";

/** Die ausstehenden Ergänzungen der bisher besuchten Schulen, der Katalogwert ist die ID der Schule */
export type BisherigeSchulenListe = GruppenprozessListe<SchuelerSchulbesuchSchule, BisherigeSchuleAttribut>;

/**
 * Der Bereich der Gruppenprozesse für die Schulbesuchsdaten der Schüler der Mehrfachauswahl.
 */
export class SchuelerSchulbesuchBereich extends GruppenprozessBereich<SchuelerListeEintrag, SchuelerSchulbesuchsdaten, SchuelerSchulbesuchMultiModelProxy> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<SchuelerSchulbesuchBereich>("Gruppenprozesse der Schüler: Schulbesuch");

	/** Die bisher besuchten Schulen. Sie können nur ergänzt werden, vorhandene Einträge bleiben unverändert */
	public readonly bisherigeSchulen: BisherigeSchulenListe = new GruppenprozessListe<SchuelerSchulbesuchSchule, BisherigeSchuleAttribut>({
		bezeichnung: "Bisher besuchte Schulen",
		data: () => new Map([...this.mapDaten.values()].map(daten => [daten.id, daten.bisherBesuchteSchulen])),
		commit: () => this.commit(),
		getIdDatensatz: eintrag => eintrag.idSchueler ?? undefined,
		getIdKatalog: eintrag => eintrag.idSchule,
		getText: id => {
			const schule = useHerkunftschulenState().herkunftschulen.byId.get(id);
			return (schule === undefined) ? "—" : `${schule.schulnummerStatistik}: ${schule.name}`;
		},
		defaultValues: { datumVon: null, datumBis: null, jahrgangVon: null, jahrgangBis: null, schluesselSchulgliederung: null },
		bezeichnungDatensatz: id => this.model.bezeichnung(id),
		// Wie im Server, damit das Anlegen nicht erst nach dem Speichern der übrigen Änderungen scheitert
		validateValues: ({ datumVon = null, datumBis = null }) => {
			const validator = new ValidatorDateStartEnd(() => datumVon, () => datumBis);
			return validator.run() ? null : (validator.getFehler().get(0).getFehlermeldung() ?? null);
		},
		remove: async () => {
			throw new DeveloperNotificationException("Bisher besuchte Schulen können nur ergänzt werden.");
		},
		create: async creates => {
			const dtos = ArrayList.of(...creates.map(({ idDatensatz, idKatalog, values }) => ({ idSchueler: idDatensatz, idSchule: idKatalog, ...values })));
			return await api.server.addBisherigeSchulen(dtos, api.schema);
		},
	});

	/** Die Angaben, die vom Start bzw. Ende des Schulbesuchs abhängen, mit der Prüfung, ob es sie im Schuljahr gibt */
	private static readonly ABHAENGIG_VOM_DATUM: Record<"datumVon" | "datumBis", [BisherigeSchuleAttribut, (schuljahr: number, schluessel: string) => boolean][]> = {
		datumVon: [["jahrgangVon", (schuljahr, schluessel) => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(schuljahr, schluessel) !== null]],
		datumBis: [
			["jahrgangBis", (schuljahr, schluessel) => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(schuljahr, schluessel) !== null],
			["schluesselSchulgliederung", (schuljahr, schluessel) => Schulgliederung.data().getEintragBySchuljahrUndSchluessel(schuljahr, schluessel) !== null],
		],
	};

	/**
	 * Erzeugt einen neuen Bereich für die Schulbesuchsdaten der Schüler der Mehrfachauswahl.
	 */
	public constructor() {
		super(daten => daten.id);
	}

	/**
	 * Merkt den Start bzw. das Ende des Schulbesuchs einer bisher besuchten Schule vor. Die davon abhängigen Angaben (Jahrgang
	 * bzw. Schulgliederung) werden verworfen, wenn das Datum geleert wird oder es sie im Schuljahr des neuen Datums nicht gibt,
	 * da sich die Kataloge nach diesem Schuljahr richten.
	 *
	 * @param idKatalog   die ID der Schule
	 * @param attr        der Start oder das Ende des Schulbesuchs
	 * @param value       das neue Datum oder null
	 */
	public setDatumBisherigeSchule(idKatalog: number, attr: "datumVon" | "datumBis", value: string | null): void {
		this.bisherigeSchulen.setValue(idKatalog, attr, value);
		const schuljahr = (value === null) ? null : DateUtils.getSchuljahrFromDateISO8601(value);
		for (const [abhaengig, gibtEs] of SchuelerSchulbesuchBereich.ABHAENGIG_VOM_DATUM[attr]) {
			const schluessel = this.bisherigeSchulen.getValue(idKatalog, abhaengig);
			if ((schluessel !== null) && ((schuljahr === null) || !gibtEs(schuljahr, schluessel))) {
				this.bisherigeSchulen.setValue(idKatalog, abhaengig, null);
			}
		}
	}

	public get schluessel(): GruppenprozessBereichSchluessel<SchuelerSchulbesuchBereich> {
		return SchuelerSchulbesuchBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Schulbesuch";

	protected override createModel(config: MultiModelProxyConfiguration<SchuelerSchulbesuchsdaten>): SchuelerSchulbesuchMultiModelProxy {
		return new SchuelerSchulbesuchMultiModelProxy(config);
	}

	protected override get models(): (MultiModelProxy<any> | GruppenprozessListe<any, any>)[] {
		return [this.model, this.bisherigeSchulen];
	}

	public override istBerechtigt(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}

	protected override bezeichnungDatensatz(id: number): string | null {
		if (!this.istAngemeldet) {
			return null;
		}
		const eintrag = this.getEintragOrException(id);
		return `${eintrag.nachname}, ${eintrag.vorname}`;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<SchuelerSchulbesuchsdaten> | null> {
		if (ids.isEmpty()) {
			return null;
		}
		return await api.server.getSchuelerSchulbesuchMultiple(ids, api.schema);
	}

	/**
	 * Sendet die Teilobjekte an den Server und übernimmt die Daten aus dessen Antwort, da der Server weitere Werte anpasst,
	 * z.B. die Schulform und Schulgliederung bei einer Änderung der vorherigen Schule.
	 *
	 * @param partials   die Teilobjekte, je Schüler eines
	 */
	protected override async patchAndMerge(partials: List<Partial<SchuelerSchulbesuchsdaten>>): Promise<void> {
		const result = await useApiStatusState().call(async () => await api.server.patchSchuelerSchulbesuchMultiple(partials, api.schema));
		for (const daten of result) {
			this.mapDaten.put(daten.id, daten);
		}
		this.commit();
	}

}
