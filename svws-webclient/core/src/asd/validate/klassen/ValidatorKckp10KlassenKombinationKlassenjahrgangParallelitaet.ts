import { JavaObject } from '../../../java/lang/JavaObject';
import { KlassenStatistikGesamt } from '../../../asd/data/statistik/KlassenStatistikGesamt';
import type { JavaSet } from '../../../java/util/JavaSet';
import type { Supplier } from '../../../java/util/function/Supplier';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { HashSet } from '../../../java/util/HashSet';

export class ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet extends Validator {

	private readonly listKlassenDaten: Supplier<List<KlassenStatistikGesamt>>;

	private readonly idKlasse: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param listKlassenStatistikGesamt   die Liste aller Klassendaten
	 * @param idKlasse                     die ID der Klasse, deren Kombination geprüft wird, oder null, wenn alle Klassen
	 *                                     gegeneinander geprüft werden
	 * @param kontext                      der Kontext des Validators
	 */
	public constructor(listKlassenStatistikGesamt: Supplier<List<KlassenStatistikGesamt>>, idKlasse: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.listKlassenDaten = listKlassenStatistikGesamt;
		this.idKlasse = idKlasse;
	}

	protected pruefe(): boolean {
		const klassen: List<KlassenStatistikGesamt> | null = this.listKlassenDaten.get();
		const idZuPruefendeKlasse: number | null = this.idKlasse.get();
		if (idZuPruefendeKlasse === null) {
			return this.pruefeAlleKlassen(klassen);
		}
		return this.pruefeKlasse(klassen, idZuPruefendeKlasse);
	}

	/**
	 * Prüft, ob in der Liste der Klassen eine Kombination aus Jahrgang und Parallelität mehrfach vorkommt.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 *
	 * @return true, wenn keine Kombination mehrfach vorkommt, und ansonsten false
	 */
	private pruefeAlleKlassen(klassen: List<KlassenStatistikGesamt>): boolean {
		if (ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.hatDoppelteKombination(klassen)) {
			this.addFehler(0, "Es existieren mehrere Klassen mit derselben Kombination von Klassenjahrgang und Parallelitaet.");
			return false;
		}
		return true;
	}

	/**
	 * Prüft, ob die Kombination aus Jahrgang und Parallelität der Klasse mit der angegebenen ID mehrfach vorkommt.
	 *
	 * @param klassen   die Liste aller Klassendaten, inklusive der zu prüfenden Klasse
	 * @param idKlasse  die ID der zu prüfenden Klasse
	 *
	 * @return true, wenn die Kombination der Klasse nicht mehrfach vorkommt, und ansonsten false
	 */
	private pruefeKlasse(klassen: List<KlassenStatistikGesamt>, idKlasse: number): boolean {
		const kombinationKlasse: string | null = ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.getKombinationKlasse(klassen, idKlasse);
		if (kombinationKlasse === null) {
			return true;
		}
		if (ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.existiertKombination(klassen, idKlasse, kombinationKlasse)) {
			this.addFehler(0, "Die Kombination von Klassenjahrgang und Parallelitaet existiert bereits.");
			return false;
		}
		return true;
	}

	/**
	 * Prüft, ob eine Kombination aus Jahrgang und Parallelität in der Liste mehrfach vorkommt. Klassen ohne Jahrgang werden ausgelassen.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 *
	 * @return true, wenn eine Kombination mehrfach vorkommt, und ansonsten false
	 */
	private static hatDoppelteKombination(klassen: List<KlassenStatistikGesamt>): boolean {
		const kombinationen: JavaSet<string> = new HashSet<string>();
		for (const klasse of klassen) {
			const kombination: string | null = ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.getKombination(klasse);
			if ((kombination !== null) && !kombinationen.add(kombination)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Prüft, ob die Kombination aus Jahrgang und Parallelität einer Klasse bereits bei einer der anderen Klassen enthalten ist.
	 *
	 * @param klassen        die Liste aller Klassendaten
	 * @param idKlasse       die ID der Klasse, die beim Vergleich ausgelassen wird
	 * @param kombination    die Kombination der Klasse
	 *
	 * @return true, wenn eine andere Klasse dieselbe Kombination hat, und ansonsten false
	 */
	private static existiertKombination(klassen: List<KlassenStatistikGesamt>, idKlasse: number, kombination: string): boolean {
		for (const klassendaten of klassen) {
			if ((klassendaten.id !== idKlasse) && JavaObject.equalsTranspiler(kombination, (ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.getKombination(klassendaten)))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Gibt die Kombination aus Jahrgang und Parallelität der Klasse mit der angegebenen ID zurück.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 * @param idKlasse  die ID der Klasse
	 *
	 * @return die Kombination oder null, wenn die Klasse nicht in der Liste enthalten ist oder keinen Jahrgang hat
	 */
	private static getKombinationKlasse(klassen: List<KlassenStatistikGesamt>, idKlasse: number): string | null {
		for (const klassendaten of klassen) {
			if (klassendaten.id === idKlasse) {
				return ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet.getKombination(klassendaten);
			}
		}
		return null;
	}

	/**
	 * Gibt die Kombination aus Jahrgang und Parallelität einer Klasse zurück. Eine fehlende Parallelität wird als Leerstring verwendet.
	 *
	 * @param klasse   die Daten der Klasse
	 *
	 * @return die Kombination oder null, wenn die Klasse keinen Jahrgang hat
	 */
	private static getKombination(klasse: KlassenStatistikGesamt): string | null {
		if (klasse.idJahrgang === null) {
			return null;
		}
		return klasse.idJahrgang + ((klasse.parallelitaet === null) ? "" : klasse.parallelitaet);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.klassen.ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.klassen.ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet>('de.svws_nrw.asd.validate.klassen.ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet');

}

export function cast_de_svws_nrw_asd_validate_klassen_ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(obj: unknown): ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet {
	return obj as ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet;
}
