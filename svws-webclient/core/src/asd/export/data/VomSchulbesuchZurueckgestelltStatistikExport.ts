import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class VomSchulbesuchZurueckgestelltStatistikExport extends JavaObject {

	/**
	 * Die Anzahl der Schulanmeldungen nach § 35 SchulG
	 */
	public schulanmeldungen: number = 0;

	/**
	 * Die Anzahl der Zurückstellungsverfahren im Zuge der Anmeldungen
	 */
	public zurueckstellungsverfahren: number = 0;

	/**
	 * Die Anzahl der tatsächliche zurückgestellten Kinder insgesamt.
	 */
	public zurueckgestelltInsgesamtZusammen: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten Kinder insgesamt Weiblich.
	 */
	public zurueckgestelltInsgesamtWeiblich: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten ausländischen Kinder zusammen.
	 */
	public zurueckgestelltAuslaenderZusammen: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten ausländischen Kinder weiblich.
	 */
	public zurueckgestelltAuslaenderWeiblich: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten Kinder, die im 1. Quartal des Erhebungsjahres 6 Jahre alt geworden sind
	 */
	public zurueckstellungenInsgesamtQuartal1: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten Kinder, die im 2. Quartal des Erhebungsjahres 6 Jahre alt geworden sind
	 */
	public zurueckstellungenInsgesamtQuartal2: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten Kinder, die im 3. Quartal des Erhebungsjahres 6 Jahre alt geworden sind
	 */
	public zurueckstellungenInsgesamtQuartal3: number = 0;

	/**
	 * Die Anzahl der tatsächlich zurückgestellten Kinder, die im 4. Quartal des Erhebungsvorjahres 6 Jahre alt geworden sind
	 */
	public zurueckstellungenInsgesamtQuartal4: number = 0;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.export.data.VomSchulbesuchZurueckgestelltStatistikExport';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.export.data.VomSchulbesuchZurueckgestelltStatistikExport'].includes(name);
	}

	public static readonly class = new Class<VomSchulbesuchZurueckgestelltStatistikExport>('de.svws_nrw.asd.export.data.VomSchulbesuchZurueckgestelltStatistikExport');

	public static transpilerFromJSON(json: string): VomSchulbesuchZurueckgestelltStatistikExport {
		const obj = JSON.parse(json) as Partial<VomSchulbesuchZurueckgestelltStatistikExport>;
		const result = new VomSchulbesuchZurueckgestelltStatistikExport();
		if (obj.schulanmeldungen === undefined)
			throw new Error('invalid json format, missing attribute schulanmeldungen');
		result.schulanmeldungen = obj.schulanmeldungen;
		if (obj.zurueckstellungsverfahren === undefined)
			throw new Error('invalid json format, missing attribute zurueckstellungsverfahren');
		result.zurueckstellungsverfahren = obj.zurueckstellungsverfahren;
		if (obj.zurueckgestelltInsgesamtZusammen === undefined)
			throw new Error('invalid json format, missing attribute zurueckgestelltInsgesamtZusammen');
		result.zurueckgestelltInsgesamtZusammen = obj.zurueckgestelltInsgesamtZusammen;
		if (obj.zurueckgestelltInsgesamtWeiblich === undefined)
			throw new Error('invalid json format, missing attribute zurueckgestelltInsgesamtWeiblich');
		result.zurueckgestelltInsgesamtWeiblich = obj.zurueckgestelltInsgesamtWeiblich;
		if (obj.zurueckgestelltAuslaenderZusammen === undefined)
			throw new Error('invalid json format, missing attribute zurueckgestelltAuslaenderZusammen');
		result.zurueckgestelltAuslaenderZusammen = obj.zurueckgestelltAuslaenderZusammen;
		if (obj.zurueckgestelltAuslaenderWeiblich === undefined)
			throw new Error('invalid json format, missing attribute zurueckgestelltAuslaenderWeiblich');
		result.zurueckgestelltAuslaenderWeiblich = obj.zurueckgestelltAuslaenderWeiblich;
		if (obj.zurueckstellungenInsgesamtQuartal1 === undefined)
			throw new Error('invalid json format, missing attribute zurueckstellungenInsgesamtQuartal1');
		result.zurueckstellungenInsgesamtQuartal1 = obj.zurueckstellungenInsgesamtQuartal1;
		if (obj.zurueckstellungenInsgesamtQuartal2 === undefined)
			throw new Error('invalid json format, missing attribute zurueckstellungenInsgesamtQuartal2');
		result.zurueckstellungenInsgesamtQuartal2 = obj.zurueckstellungenInsgesamtQuartal2;
		if (obj.zurueckstellungenInsgesamtQuartal3 === undefined)
			throw new Error('invalid json format, missing attribute zurueckstellungenInsgesamtQuartal3');
		result.zurueckstellungenInsgesamtQuartal3 = obj.zurueckstellungenInsgesamtQuartal3;
		if (obj.zurueckstellungenInsgesamtQuartal4 === undefined)
			throw new Error('invalid json format, missing attribute zurueckstellungenInsgesamtQuartal4');
		result.zurueckstellungenInsgesamtQuartal4 = obj.zurueckstellungenInsgesamtQuartal4;
		return result;
	}

	public static transpilerToJSON(obj: VomSchulbesuchZurueckgestelltStatistikExport): string {
		let result = '{';
		result += '"schulanmeldungen" : ' + obj.schulanmeldungen.toString() + ',';
		result += '"zurueckstellungsverfahren" : ' + obj.zurueckstellungsverfahren.toString() + ',';
		result += '"zurueckgestelltInsgesamtZusammen" : ' + obj.zurueckgestelltInsgesamtZusammen.toString() + ',';
		result += '"zurueckgestelltInsgesamtWeiblich" : ' + obj.zurueckgestelltInsgesamtWeiblich.toString() + ',';
		result += '"zurueckgestelltAuslaenderZusammen" : ' + obj.zurueckgestelltAuslaenderZusammen.toString() + ',';
		result += '"zurueckgestelltAuslaenderWeiblich" : ' + obj.zurueckgestelltAuslaenderWeiblich.toString() + ',';
		result += '"zurueckstellungenInsgesamtQuartal1" : ' + obj.zurueckstellungenInsgesamtQuartal1.toString() + ',';
		result += '"zurueckstellungenInsgesamtQuartal2" : ' + obj.zurueckstellungenInsgesamtQuartal2.toString() + ',';
		result += '"zurueckstellungenInsgesamtQuartal3" : ' + obj.zurueckstellungenInsgesamtQuartal3.toString() + ',';
		result += '"zurueckstellungenInsgesamtQuartal4" : ' + obj.zurueckstellungenInsgesamtQuartal4.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<VomSchulbesuchZurueckgestelltStatistikExport>): string {
		let result = '{';
		if (obj.schulanmeldungen !== undefined) {
			result += '"schulanmeldungen" : ' + obj.schulanmeldungen.toString() + ',';
		}
		if (obj.zurueckstellungsverfahren !== undefined) {
			result += '"zurueckstellungsverfahren" : ' + obj.zurueckstellungsverfahren.toString() + ',';
		}
		if (obj.zurueckgestelltInsgesamtZusammen !== undefined) {
			result += '"zurueckgestelltInsgesamtZusammen" : ' + obj.zurueckgestelltInsgesamtZusammen.toString() + ',';
		}
		if (obj.zurueckgestelltInsgesamtWeiblich !== undefined) {
			result += '"zurueckgestelltInsgesamtWeiblich" : ' + obj.zurueckgestelltInsgesamtWeiblich.toString() + ',';
		}
		if (obj.zurueckgestelltAuslaenderZusammen !== undefined) {
			result += '"zurueckgestelltAuslaenderZusammen" : ' + obj.zurueckgestelltAuslaenderZusammen.toString() + ',';
		}
		if (obj.zurueckgestelltAuslaenderWeiblich !== undefined) {
			result += '"zurueckgestelltAuslaenderWeiblich" : ' + obj.zurueckgestelltAuslaenderWeiblich.toString() + ',';
		}
		if (obj.zurueckstellungenInsgesamtQuartal1 !== undefined) {
			result += '"zurueckstellungenInsgesamtQuartal1" : ' + obj.zurueckstellungenInsgesamtQuartal1.toString() + ',';
		}
		if (obj.zurueckstellungenInsgesamtQuartal2 !== undefined) {
			result += '"zurueckstellungenInsgesamtQuartal2" : ' + obj.zurueckstellungenInsgesamtQuartal2.toString() + ',';
		}
		if (obj.zurueckstellungenInsgesamtQuartal3 !== undefined) {
			result += '"zurueckstellungenInsgesamtQuartal3" : ' + obj.zurueckstellungenInsgesamtQuartal3.toString() + ',';
		}
		if (obj.zurueckstellungenInsgesamtQuartal4 !== undefined) {
			result += '"zurueckstellungenInsgesamtQuartal4" : ' + obj.zurueckstellungenInsgesamtQuartal4.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_export_data_VomSchulbesuchZurueckgestelltStatistikExport(obj: unknown): VomSchulbesuchZurueckgestelltStatistikExport {
	return obj as VomSchulbesuchZurueckgestelltStatistikExport;
}
