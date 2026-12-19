import { JavaObject } from '../../../../java/lang/JavaObject';
import { ArrayList } from '../../../../java/util/ArrayList';
import type { List } from '../../../../java/util/List';
import { Class } from '../../../../java/lang/Class';

export class UvSchuelerPlanvergleich extends JavaObject {

	/**
	 * ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Status in der Schülerliste.
	 */
	public status: number = -1;

	/**
	 * Nachname des Schülers.
	 */
	public nachname: string = "";

	/**
	 * Vorname des Schülers.
	 */
	public vorname: string = "";

	/**
	 * Gibt an, ob der Schüler im Quellabschnitt geführt wird.
	 */
	public inQuelle: boolean = false;

	/**
	 * Gibt an, ob der Schüler bereits im Planungsabschnitt ist.
	 */
	public imPlan: boolean = false;

	/**
	 * Jahrgang im Plan vor der Bearbeitung.
	 */
	public idUvJahrgang: number | null = null;

	/**
	 * Klasse im Plan vor der Bearbeitung.
	 */
	public idUvKlasse: number | null = null;

	/**
	 * Abweichung zwischen Vorschlag und Plan vor der Bearbeitung.
	 */
	public abweichung: boolean = false;

	/**
	 * Jahrgang im Quellabschnitt.
	 */
	public idQuelljahrgang: number | null = null;

	/**
	 * Klassenkürzel im Quellabschnitt.
	 */
	public quellklasse: string | null = null;

	/**
	 * Abschlussvermerk im Quellabschnitt.
	 */
	public abschluss: boolean = false;

	/**
	 * Vorgeschlagener Jahrgang im Zielplan.
	 */
	public idZieljahrgang: number | null = null;

	/**
	 * Kürzel der vorgeschlagenen Klasse.
	 */
	public zielklasse: string | null = null;

	/**
	 * ID der eindeutig zugeordneten UV-Klasse.
	 */
	public idZielklasse: number | null = null;

	/**
	 * Gibt an, ob bei Übernahme eine neue Klasse benötigt wird.
	 */
	public neueKlasse: boolean = false;

	/**
	 * Klassenstammdaten als Vorlage für eine neue UV-Klasse.
	 */
	public idVorlagenklasse: number | null = null;

	/**
	 * Widerspruch oder ungeklärtes Ziel, auch bei übereinstimmender UV-Zuordnung.
	 */
	public zielkonflikt: boolean = false;

	/**
	 * Ursprünglicher Klärungsbedarf vor manuellen Korrekturen.
	 */
	public klaerungsfall: boolean = false;

	/**
	 * Hinweise zur vorgeschlagenen Zuordnung einschließlich geplanter Klassenanlagen.
	 */
	public readonly hinweise: List<string> = new ArrayList<string>();


	public constructor() {
		super();
	}

	/**
	 * Ergänzt eine Information, ohne die fachliche Einstufung zu ändern.
	 *
	 * @param hinweis die Information für die Vorschau
	 */
	public addHinweis(hinweis: string): void {
		this.hinweise.add(hinweis);
	}

	/**
	 * Kennzeichnet eine unvollständige Zuordnung, die bei übereinstimmenden Planungsdaten keine Abweichung begründet.
	 *
	 * @param hinweis der Grund für die erforderliche Prüfung
	 */
	public addKlaerungsfall(hinweis: string): void {
		this.klaerungsfall = true;
		this.addHinweis(hinweis);
	}

	/**
	 * Kennzeichnet einen Klärungsfall, der auch bei übereinstimmenden Planungsdaten als Abweichung sichtbar sein soll.
	 *
	 * @param hinweis der Grund für den Zielkonflikt
	 */
	public addZielkonflikt(hinweis: string): void {
		this.zielkonflikt = true;
		this.addKlaerungsfall(hinweis);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.uv.schueler.UvSchuelerPlanvergleich';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.uv.schueler.UvSchuelerPlanvergleich'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerPlanvergleich>('de.svws_nrw.core.utils.uv.schueler.UvSchuelerPlanvergleich');

}

export function cast_de_svws_nrw_core_utils_uv_schueler_UvSchuelerPlanvergleich(obj: unknown): UvSchuelerPlanvergleich {
	return obj as UvSchuelerPlanvergleich;
}
