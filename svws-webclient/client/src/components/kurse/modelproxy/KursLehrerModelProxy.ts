import { computed } from "vue";

import type { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import { ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft } from "@core/asd/validate/kurse/ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft";
import { ValidatorUzw00UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUzw00UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden";
import { ValidatorUzw10UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUzw10UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden";
import { ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

/**
 * Der spezielle ModelProxy für die Kurslehrer
 */
export class KursLehrerModelProxy extends ModelProxy<KursLehrer> {

	private readonly _kurseAuswahlState = useKurseAuswahlState();
	private readonly _schuleState = useSchuleState();
	private readonly _abschnittState = useAbschnittState();

	/**
	 * Erzeugt einen neuen Modelproxy für die Kurslehrer-Daten, registriert die Validatoren
	 * und führt eine erste Validierung durch.
	 *
	 * @param data           eine Funktion, welche das aktuelle {@link KursLehrer}-Objekt liefert
	 * @param idLehrerKurs   eine Funktion, welche die ID der Lehrkraft des Kurses liefert
	 * @param patch          eine Funktion, welche die geänderten Daten an den Server sendet und
	 *                       zurückgibt, ob das Patchen erfolgreich war
	 */
	constructor(
		data: () => KursLehrer,
		idLehrerKurs: () => number | null,
		patch?: (data: Partial<KursLehrer>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof KursLehrer> = [];
		super({ data, patch, listOfAutopatchProps });

		this.addValidatoren();
		this.addAsdValidatoren(idLehrerKurs);

		this.validate();
	}

	private addValidatoren() {
		// Lehrkraft (beim Neuanlegen ist idLehrer noch 0)
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.idLehrer <= 0) ? null : this.proxy.idLehrer), "idLehrer");

		// Wochenstunden
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.wochenstundenLehrer),
			[ValidatorUzw00UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden], "wochenstundenLehrer");
		this.addBlockingValidatorAsd(new ValidatorNumberRange(() => this.proxy.wochenstundenLehrer, 0, null),
			[ValidatorUzw10UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden], "wochenstundenLehrer");
	}

	// Die ASD-Validatoren der zusätzlichen Lehrkräfte. Sie blockieren das Speichern nicht. Ohne ausgewählte Lehrkraft wird UZL nicht geprüft.
	private addAsdValidatoren(idLehrerKurs: () => number | null) {
		const kontext = this._schuleState.validatorKontext;

		this.addValidator(new ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft(
			{ get: () => this.getIdsWeitereLehrer() },
			{ get: () => this.getIdsZulaessigeLehrer() },
			{ get: () => idLehrerKurs() },
			kontext
		), "idLehrer");

		this.addValidator(new ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden(
			{ get: () => this.proxy.wochenstundenLehrer },
			kontext
		), "wochenstundenLehrer");
	}

	// Die ausgewählte zusätzliche Lehrkraft, beim Neuanlegen ohne Auswahl eine leere Liste
	private getIdsWeitereLehrer(): List<number> {
		return (this.proxy.idLehrer <= 0) ? new ArrayList<number>() : ArrayList.of(this.proxy.idLehrer);
	}

	// Die Statistikrelevanz gibt nur den heutigen Stand der Lehrkraft wieder und wird daher nur im aktuellen Schuljahresabschnitt
	// der Schule geprüft. In anderen Abschnitten gilt die ausgewählte Lehrkraft als zulässig, geprüft wird nur, ob sie bereits Lehrkraft des Kurses ist.
	private getIdsZulaessigeLehrer(): List<number> {
		return this._abschnittState.istSchuljahresabschnittAktuell() ? this._kurseAuswahlState.getIdsStatistikrelevanteLehrer() : this.getIdsWeitereLehrer();
	}

	lehrer = computed<LehrerListeEintrag | null>({
		get: () => this._kurseAuswahlState.lehrer.get(this.proxy.idLehrer),
		set: (value) => this.proxy.idLehrer = value?.id ?? 0,
	});
}
