import { JavaObject } from '../../../../java/lang/JavaObject';
import { UvSchuelerPlanvergleich } from '../../../../core/utils/uv/schueler/UvSchuelerPlanvergleich';
import { ArrayList } from '../../../../java/util/ArrayList';
import { UvManager } from '../../../../core/utils/uv/UvManager';
import type { List } from '../../../../java/util/List';
import { Class } from '../../../../java/lang/Class';

export class UvSchuelerZielauswahl extends JavaObject {

	/**
	 * ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Gibt an, ob die Zuordnung im Plan bereits existiert.
	 */
	public imPlan: boolean = false;

	/**
	 * Ausgewählter Zieljahrgang.
	 */
	public idJahrgang: number | null = null;

	/**
	 * ID einer bestehenden Zielklasse.
	 */
	public idKlasse: number | null = null;

	/**
	 * Kürzel einer neu anzulegenden Zielklasse.
	 */
	public kuerzelNeueKlasse: string | null = null;

	/**
	 * Vorlage für die Neuanlage der Klasse.
	 */
	public idVorlagenklasse: number | null = null;

	/**
	 * Jahrgangsbeschränkung der ausgewählten Klasse.
	 */
	public idsJahrgaengeErlaubt: List<number> = new ArrayList<number>();


	public constructor() {
		super();
	}

	/**
	 * Prüft die aktuelle Auswahl unabhängig vom ursprünglichen Klärungsbedarf.
	 *
	 * @return true, wenn ein Jahrgang gewählt ist und die optionale Klasse dazu passt
	 */
	public istGueltig(): boolean {
		return (this.idJahrgang !== null) && UvManager.istJahrgangInSchuelergruppeZulaessig(this.idsJahrgaengeErlaubt, this.idJahrgang);
	}

	/**
	 * Vergleicht die bearbeitete Zuordnung mit dem ursprünglichen Stand im Plan.
	 *
	 * @param vergleich der ursprüngliche Vergleich für diesen Schüler
	 * @return true, wenn eine Abweichung manuell bearbeitet wurde und sich der Plan dadurch ändert
	 */
	public hatUvAenderung(vergleich: UvSchuelerPlanvergleich): boolean {
		if (!vergleich.abweichung) {
			return false;
		}
		if ((this.kuerzelNeueKlasse !== null) || (this.idJahrgang === null) || !JavaObject.equalsTranspiler(this.idJahrgang, (vergleich.idUvJahrgang))) {
			return true;
		}
		return (this.idKlasse === null) ? (vergleich.idUvKlasse !== null) : !JavaObject.equalsTranspiler(this.idKlasse, (vergleich.idUvKlasse));
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.uv.schueler.UvSchuelerZielauswahl';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.uv.schueler.UvSchuelerZielauswahl'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerZielauswahl>('de.svws_nrw.core.utils.uv.schueler.UvSchuelerZielauswahl');

}

export function cast_de_svws_nrw_core_utils_uv_schueler_UvSchuelerZielauswahl(obj: unknown): UvSchuelerZielauswahl {
	return obj as UvSchuelerZielauswahl;
}
