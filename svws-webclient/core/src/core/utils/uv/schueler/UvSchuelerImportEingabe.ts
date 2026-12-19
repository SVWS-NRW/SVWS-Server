import { JavaObject } from '../../../../java/lang/JavaObject';
import { KlassenDaten } from '../../../../asd/data/klassen/KlassenDaten';
import { SchuelerListeEintrag } from '../../../../core/data/schueler/SchuelerListeEintrag';
import { ArrayList } from '../../../../java/util/ArrayList';
import { SchuelerLernabschnittsdatenMinimal } from '../../../../asd/data/schueler/SchuelerLernabschnittsdatenMinimal';
import type { List } from '../../../../java/util/List';
import { Class } from '../../../../java/lang/Class';
import { KlassenDatenMinimal } from '../../../../asd/data/klassen/KlassenDatenMinimal';

export class UvSchuelerImportEingabe extends JavaObject {

	/**
	 * Schuljahresabschnitt der Zielklassen.
	 */
	public idZielabschnitt: number = -1;

	/**
	 * Bei einem Schuljahreswechsel den Folgejahrgang ermitteln.
	 */
	public folgejahrgang: boolean = false;

	/**
	 * Versetzungsvermerke und individuelle Folgeklassen beim Übergang auswerten.
	 */
	public versetzungsvermerkeBeruecksichtigen: boolean = true;

	/**
	 * Eine Klasse zusätzlich zum Jahrgang vorschlagen.
	 */
	public klassenzuweisungenUebernehmen: boolean = true;

	/**
	 * Fehlende Klassen zur Anlage im UV-Plan vorschlagen.
	 */
	public createMissingKlassen: boolean = false;

	/**
	 * Schülerliste des Quellabschnitts.
	 */
	public schueler: List<SchuelerListeEintrag> = new ArrayList<SchuelerListeEintrag>();

	/**
	 * Lernabschnitte der Quelle.
	 */
	public lernabschnitte: List<SchuelerLernabschnittsdatenMinimal> = new ArrayList<SchuelerLernabschnittsdatenMinimal>();

	/**
	 * Lernabschnitte im abweichenden Zielabschnitt, sonst leer.
	 */
	public zielabschnitte: List<SchuelerLernabschnittsdatenMinimal> = new ArrayList<SchuelerLernabschnittsdatenMinimal>();

	/**
	 * Klassen der Quelle einschließlich ihrer Folgeklassenkürzel.
	 */
	public quellklassen: List<KlassenDaten> = new ArrayList<KlassenDaten>();

	/**
	 * Klassen des abweichenden Zielabschnitts, sonst leer.
	 */
	public folgeklassen: List<KlassenDatenMinimal> = new ArrayList<KlassenDatenMinimal>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportEingabe';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportEingabe'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerImportEingabe>('de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportEingabe');

}

export function cast_de_svws_nrw_core_utils_uv_schueler_UvSchuelerImportEingabe(obj: unknown): UvSchuelerImportEingabe {
	return obj as UvSchuelerImportEingabe;
}
