import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class AnsprechpartnerStatistikExport extends JavaObject {

	/**
	 * Name des Statistik-Ansprechpartners für IT.NRW
	 */
	public statistikAnsprechpartnerName: string | null = "";

	/**
	 * Telefonnummer des Statistik-Ansprechpartners für IT.NRW
	 */
	public statistikAnsprechpartnerTelefon: string | null = "";

	/**
	 * Email des Statistik-Ansprechpartners für IT.NRW
	 */
	public statistikAnsprechpartnerEmail: string | null = "";


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.export.data.AnsprechpartnerStatistikExport';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.export.data.AnsprechpartnerStatistikExport'].includes(name);
	}

	public static readonly class = new Class<AnsprechpartnerStatistikExport>('de.svws_nrw.asd.export.data.AnsprechpartnerStatistikExport');

	public static transpilerFromJSON(json: string): AnsprechpartnerStatistikExport {
		const obj = JSON.parse(json) as Partial<AnsprechpartnerStatistikExport>;
		const result = new AnsprechpartnerStatistikExport();
		result.statistikAnsprechpartnerName = (obj.statistikAnsprechpartnerName === undefined) ? null : obj.statistikAnsprechpartnerName === null ? null : obj.statistikAnsprechpartnerName;
		result.statistikAnsprechpartnerTelefon = (obj.statistikAnsprechpartnerTelefon === undefined) ? null : obj.statistikAnsprechpartnerTelefon === null ? null : obj.statistikAnsprechpartnerTelefon;
		result.statistikAnsprechpartnerEmail = (obj.statistikAnsprechpartnerEmail === undefined) ? null : obj.statistikAnsprechpartnerEmail === null ? null : obj.statistikAnsprechpartnerEmail;
		return result;
	}

	public static transpilerToJSON(obj: AnsprechpartnerStatistikExport): string {
		let result = '{';
		result += '"statistikAnsprechpartnerName" : ' + ((obj.statistikAnsprechpartnerName === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerName)) + ',';
		result += '"statistikAnsprechpartnerTelefon" : ' + ((obj.statistikAnsprechpartnerTelefon === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerTelefon)) + ',';
		result += '"statistikAnsprechpartnerEmail" : ' + ((obj.statistikAnsprechpartnerEmail === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerEmail)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<AnsprechpartnerStatistikExport>): string {
		let result = '{';
		if (obj.statistikAnsprechpartnerName !== undefined) {
			result += '"statistikAnsprechpartnerName" : ' + ((obj.statistikAnsprechpartnerName === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerName)) + ',';
		}
		if (obj.statistikAnsprechpartnerTelefon !== undefined) {
			result += '"statistikAnsprechpartnerTelefon" : ' + ((obj.statistikAnsprechpartnerTelefon === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerTelefon)) + ',';
		}
		if (obj.statistikAnsprechpartnerEmail !== undefined) {
			result += '"statistikAnsprechpartnerEmail" : ' + ((obj.statistikAnsprechpartnerEmail === null) ? 'null' : JSON.stringify(obj.statistikAnsprechpartnerEmail)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_export_data_AnsprechpartnerStatistikExport(obj: unknown): AnsprechpartnerStatistikExport {
	return obj as AnsprechpartnerStatistikExport;
}
