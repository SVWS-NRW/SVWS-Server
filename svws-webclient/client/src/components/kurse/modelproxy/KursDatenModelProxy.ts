import { computed } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { LehrerStatistikGesamt } from "@core/asd/data/statistik/LehrerStatistikGesamt";
import { Fach } from "@core/asd/types/fach/Fach";
import { ValidatorUf00UnterrichtsverteilungsdatenFach } from "@core/asd/validate/kurse/ValidatorUf00UnterrichtsverteilungsdatenFach";
import { ValidatorUfUnterrichtsverteilungsdatenFach } from "@core/asd/validate/kurse/ValidatorUfUnterrichtsverteilungsdatenFach";
import { ValidatorUk00UnterrichtsverteilungsdatenKursart } from "@core/asd/validate/kurse/ValidatorUk00UnterrichtsverteilungsdatenKursart";
import { ValidatorUkUnterrichtsverteilungsdatenKursart } from "@core/asd/validate/kurse/ValidatorUkUnterrichtsverteilungsdatenKursart";
import { ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft } from "@core/asd/validate/kurse/ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft";
import { ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUw00UnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUw00UnterrichtsverteilungsdatenWochenstunden";
import { ValidatorUw10UnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUw10UnterrichtsverteilungsdatenWochenstunden";
import { ValidatorUwUnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUwUnterrichtsverteilungsdatenWochenstunden";
import { ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft } from "@core/asd/validate/kurse/ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft";
import { ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import { Arrays } from "@core/java/util/Arrays";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringIsUniqueInList } from "@ui/validation/common/ValidatorStringIsUniqueInList";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";
import { ValidationResult } from "@ui/validation/ValidationResult";

import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

/**
 *ModelProxy für Kurse
 */
export class KursDatenModelProxy extends ModelProxy<KursDaten> {

	/** Die ID für ein Fach, dessen Statistik-Kürzel keinem Fach des Core-Types zugeordnet werden kann. Der ASD-Validator UF meldet es als unzulässig. */
	private static readonly ID_FACH_STATISTIK_UNBEKANNT = -1;

	private readonly _kurseAuswahlState = useKurseAuswahlState();
	private readonly _schuleState = useSchuleState();
	private readonly _abschnittState = useAbschnittState();

	/**
	 * ModelProxy für Kurse
	 *
	 * @param data Lambda für den Zugriff auf die Original-Daten
	 * @param patch Methode zum Patchen einzelner Attribute. Liefert sie false, so wurde die Übernahme in die Leistungsdaten abgelehnt
	 */
	constructor(
		data: () => KursDaten,
		patch?: (data: Partial<KursDaten>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof KursDaten> = ["kursartAllg", "idFach", "idJahrgaenge", "schienen", "idKursFortschreibungsart",
			"idLehrer", "istSichtbar", "istEpochalunterricht", "schulnummer"];
		super({ data, patch: (patch === undefined) ? undefined : async (patchData) => {
			const isPatched = await patch(patchData);
			if (!isPatched) {
				this.discardFolgeaenderungen(patchData);
			}
			return isPatched;
		}, listOfAutopatchProps });

		this.addValidatoren();
		this.addAsdValidatoren();
		this.setInactiveValidators();

		this.validate();
	}

	/**
	 * Setzt das Proxy-Objekt zurück und passt anschließend an, ob die Wochenstunden der Lehrkraft
	 * geprüft werden. Wird auch beim Wechsel auf einen anderen Kurs aufgerufen.
	 */
	public override reset(): void {
		super.reset();
		this.setInactiveValidators();
	}

	// Nimmt die Änderungen zurück, deren Übernahme in die Leistungsdaten abgelehnt wurde. Andere ausstehende Änderungen bleiben erhalten
	private discardFolgeaenderungen(patchData: Partial<KursDaten>): void {
		const { idFach, kursartAllg, idLehrer, schulnummer, ...pending } = this.pending;
		if (patchData.idLehrer !== undefined) {
			// Beim Entfernen der Lehrkraft wurden auch deren Wochenstunden geändert
			delete pending.wochenstundenLehrer;
		}
		this.pending = pending;
		this.setInactiveValidators();
	}

	// Bestimmt die Kurse, unter denen das Kürzel eindeutig sein muss. Ein Kurs ohne Jahrgang ist jahrgangsübergreifend und zählt zu allen Jahrgängen
	private getKurseMitGemeinsamemJahrgang(): KursDaten[] {
		const idJahrgaenge = this.proxy.idJahrgaenge;
		return [...this._kurseAuswahlState.liste.list()].filter(kurs =>
			idJahrgaenge.isEmpty() || kurs.idJahrgaenge.isEmpty() || [...kurs.idJahrgaenge].some(id => idJahrgaenge.contains(id)));
	}

	private addValidatoren(): void {
		// Kürzel
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.kuerzel), "kuerzel");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.kuerzel, null, 20), "kuerzel");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.kuerzel, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "kuerzel");
		this.addBlockingValidator(new ValidatorStringIsUniqueInList<KursDaten>(
			() => this.proxy,
			(data: KursDaten) => data.id,
			(data: KursDaten) => data.kuerzel,
			() => this.getKurseMitGemeinsamemJahrgang(),
			false
		), "kuerzel", "idJahrgaenge");
		// Fach
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => (this.proxy.idFach === 0) ? null : this.proxy.idFach),
			[ValidatorUf00UnterrichtsverteilungsdatenFach], "idFach");
		// Kursart
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.kursartAllg),
			[ValidatorUk00UnterrichtsverteilungsdatenKursart], "kursartAllg");
		// Wochenstunden
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.wochenstunden),
			[ValidatorUw00UnterrichtsverteilungsdatenWochenstunden], "wochenstunden");
		this.addBlockingValidatorAsd(new ValidatorNumberRange(() => this.proxy.wochenstunden, 0, 40),
			[ValidatorUw10UnterrichtsverteilungsdatenWochenstunden], "wochenstunden");
		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
		// Zeugnisbezeichnung
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.bezeichnungZeugnis, null, 130), "bezeichnungZeugnis");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.bezeichnungZeugnis, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "bezeichnungZeugnis");
		// Fortschreibungsart
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idKursFortschreibungsart), "idKursFortschreibungsart");
		// Wochenstunden Lehrkraft (nur prüfen, wenn eine Lehrkraft gesetzt ist)
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.wochenstundenLehrer),
			[ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden], "wochenstundenLehrer", "idLehrer");
		this.addBlockingValidatorAsd(new ValidatorNumberRange(() => this.proxy.wochenstundenLehrer, 0, null),
			[ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden], "wochenstundenLehrer");
	}

	// Die ASD-Validatoren der Unterrichtsverteilungsdaten. Sie blockieren das Speichern nicht.
	private addAsdValidatoren(): void {
		const kontext = this._schuleState.validatorKontext;

		this.addValidator(new ValidatorUfUnterrichtsverteilungsdatenFach(
			{ get: () => this.getIdFachStatistik() },
			kontext
		), "idFach");
		this.addValidator(new ValidatorUkUnterrichtsverteilungsdatenKursart(
			{ get: () => this._kurseAuswahlState.schuljahresabschnitt.id },
			{ get: () => this.proxy.kursartAllg },
			kontext
		), "kursartAllg");
		this.addValidator(new ValidatorUwUnterrichtsverteilungsdatenWochenstunden(
			{ get: () => this.proxy.wochenstunden },
			kontext
		), "wochenstunden");
		this.addValidator(new ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft(
			{ get: () => this.proxy.idLehrer },
			{ get: () => this.getZulaessigeLehrerUll() },
			kontext
		), "idLehrer");
		this.addValidator(new ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden(
			{ get: () => this.proxy.wochenstundenLehrer },
			kontext
		), "wochenstundenLehrer");
	}

	/**
	 * Bestimmt die ID des Faches im Core-Type Fach anhand des Statistik-Kürzels des Faches der Schule, so wie sie der ASD-Validator UF
	 * erwartet. Verwendet wird der Eintrag, der im Schuljahr des Kurses gültig ist, sonst der letzte Eintrag, damit der ASD-Validator ein
	 * nicht mehr gültiges Fach erkennt.
	 *
	 * @returns die ID des Faches im Core-Type, null, wenn kein Fach gesetzt ist
	 */
	private getIdFachStatistik(): number | null {
		const fach = this._kurseAuswahlState.faecher.get(this.proxy.idFach);
		if (fach === null) {
			return null;
		}
		const eintrag = Fach.data().getEintragBySchuljahrUndSchluessel(this._kurseAuswahlState.schuljahresabschnitt.schuljahr, fach.kuerzelStatistik)
			?? Fach.data().getLastEintragBySchluesselOrNull(fach.kuerzelStatistik);
		return eintrag?.id ?? KursDatenModelProxy.ID_FACH_STATISTIK_UNBEKANNT;
	}

	/**
	 * Liefert die Lehrkräfte, gegen die der ASD-Validator ULL die Lehrkraft des Kurses prüft. Da die Statistikrelevanz nur den heutigen
	 * Stand der Lehrkraft wiedergibt, sind dies nur im aktuellen Schuljahresabschnitt der Schule die statistikrelevanten Lehrkräfte. In
	 * anderen Abschnitten gilt die Lehrkraft des Kurses als zulässig, geprüft wird dann nur, ob eine Lehrkraft eingetragen ist. Gesetzt
	 * ist jeweils nur die ID, da der Validator nur diese prüft.
	 *
	 * @returns die Liste der Lehrkräfte
	 */
	private getZulaessigeLehrerUll(): List<LehrerStatistikGesamt> {
		const ids = this._abschnittState.istSchuljahresabschnittAktuell()
			? [...this._kurseAuswahlState.getIdsStatistikrelevanteLehrer()]
			: [this.proxy.idLehrer];
		return ArrayList.of(...ids
			.filter(id => id !== null)
			.map(id => Object.assign(new LehrerStatistikGesamt(), { id })));
	}

	/**
	 * Prüft eine zusätzliche Lehrkraft des Kurses mit dem ASD-Validator UZL, d.h. ob die Lehrkraft zu den statistikrelevanten
	 * Lehrkräften der Schule gehört und nicht bereits die Lehrkraft des Kurses ist. Da die Statistikrelevanz nur den heutigen Stand
	 * der Lehrkraft wiedergibt, wird sie nur im aktuellen Schuljahresabschnitt der Schule geprüft.
	 *
	 * @param idLehrer   die ID der zusätzlichen Lehrkraft
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public getWeitereLehrkraftValidation(idLehrer: number): ValidationResult {
		const idsWeitereLehrer = ArrayList.of(idLehrer);
		const idsZulaessigeLehrer = this._abschnittState.istSchuljahresabschnittAktuell()
			? this._kurseAuswahlState.getIdsStatistikrelevanteLehrer()
			: idsWeitereLehrer;
		const validator = new ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft(
			{ get: () => idsWeitereLehrer },
			{ get: () => idsZulaessigeLehrer },
			{ get: () => this.proxy.idLehrer },
			this._schuleState.validatorKontext
		);
		validator.run();
		return new ValidationResult(validator.getFehler());
	}

	/**
	 * Prüft die Wochenstunden einer zusätzlichen Lehrkraft des Kurses mit dem ASD-Validator UZW.
	 *
	 * @param wochenstunden   die Wochenstunden der zusätzlichen Lehrkraft
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public getWochenstundenWeitereLehrkraftValidation(wochenstunden: number | null): ValidationResult {
		const validator = new ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden({ get: () => wochenstunden },
			this._schuleState.validatorKontext);
		validator.run();
		return new ValidationResult(validator.getFehler());
	}

	// Wochenstunden der Lehrkraft werden nur geprüft, wenn eine Lehrkraft gesetzt ist
	private setInactiveValidators(): void {
		if (this.proxy.idLehrer === null) {
			this.disableValidation("wochenstundenLehrer");
		} else {
			this.enableValidation("wochenstundenLehrer");
		}
	}

	// computeds

	schuelerListe = computed(() => this._kurseAuswahlState.schuelerstatus.filter(this.proxy.schueler));

	lehrer = computed<LehrerListeEintrag | null>({
		get: () => {
			const idLehrer = this.proxy.idLehrer;
			return (idLehrer === null) ? null : this._kurseAuswahlState.lehrer.get(idLehrer);
		},
		set: (value) => {
			const idLehrer = value?.id ?? null;
			if (idLehrer === null) {
				this.proxy.wochenstundenLehrer = 0;
			}
			this.proxy.idLehrer = idLehrer;
			this.setInactiveValidators();
		},
	});

	fach = computed<FachDaten | null>({
		get: () => this._kurseAuswahlState.faecher.get(this.proxy.idFach),
		set: (value) => this.proxy.idFach = value?.id ?? 0,
	});

	schule = computed<SchulEintrag | null>({
		get: () => (this.proxy.schulnummer === null) ? null : this._kurseAuswahlState.schulen.get(this.proxy.schulnummer),
		set: (value) => this.proxy.schulnummer = (value === null) ? null : Number(value.schulnummerIntern),
	});

	jahrgaenge = computed<JahrgangsDaten[]>({
		get: () => Array.from(this.proxy.idJahrgaenge, id => this._kurseAuswahlState.jahrgaenge.get(id)).filter(j => j !== null),
		set: (value) => this.proxy.idJahrgaenge = ArrayList.of(...value.map(j => j.id)),
	});

	kursartAllg = computed({
		get: () => (this.proxy.kursartAllg === "") ? null : this.proxy.kursartAllg,
		set: (v: string | null) => this.proxy.kursartAllg = v ?? "",
	});

	schienenArray = computed<number[]>({
		get: () => this.proxy.schienen.toArray(new Array<number>),
		set: (value) => this.proxy.schienen = Arrays.asList([...value].sort((a, b) => a - b)),
	});

	fortschreibungsart = computed<KursFortschreibungsart | null>({
		get: () => KursFortschreibungsart.fromID(this.proxy.idKursFortschreibungsart),
		set: (value) => {
			if (value === null) {
				return;
			}
			this.proxy.idKursFortschreibungsart = value.id;
		},
	});
}
