import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class ReportingReportvorlageParameterOption extends JavaObject {

	/**
	 * Der Wert der Option, wie ihn das HTML-Template erhält.
	 */
	public wert: string = "";

	/**
	 * Die Bezeichnung der Option, wie sie in der GUI angezeigt wird.
	 */
	public bezeichnung: string = "";


	/**
	 * Konstruktor für die Klasse.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.reporting.ReportingReportvorlageParameterOption';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.reporting.ReportingReportvorlageParameterOption'].includes(name);
	}

	public static readonly class = new Class<ReportingReportvorlageParameterOption>('de.svws_nrw.core.data.reporting.ReportingReportvorlageParameterOption');

	public static transpilerFromJSON(json: string): ReportingReportvorlageParameterOption {
		const obj = JSON.parse(json) as Partial<ReportingReportvorlageParameterOption>;
		const result = new ReportingReportvorlageParameterOption();
		if (obj.wert === undefined)
			throw new Error('invalid json format, missing attribute wert');
		result.wert = obj.wert;
		if (obj.bezeichnung === undefined)
			throw new Error('invalid json format, missing attribute bezeichnung');
		result.bezeichnung = obj.bezeichnung;
		return result;
	}

	public static transpilerToJSON(obj: ReportingReportvorlageParameterOption): string {
		let result = '{';
		result += '"wert" : ' + JSON.stringify(obj.wert) + ',';
		result += '"bezeichnung" : ' + JSON.stringify(obj.bezeichnung) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<ReportingReportvorlageParameterOption>): string {
		let result = '{';
		if (obj.wert !== undefined) {
			result += '"wert" : ' + JSON.stringify(obj.wert) + ',';
		}
		if (obj.bezeichnung !== undefined) {
			result += '"bezeichnung" : ' + JSON.stringify(obj.bezeichnung) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_reporting_ReportingReportvorlageParameterOption(obj: unknown): ReportingReportvorlageParameterOption {
	return obj as ReportingReportvorlageParameterOption;
}
