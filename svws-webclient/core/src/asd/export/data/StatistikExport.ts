import { JavaObject } from '../../../java/lang/JavaObject';
import { VomSchulbesuchZurueckgestelltStatistikExport } from '../../../asd/export/data/VomSchulbesuchZurueckgestelltStatistikExport';
import { AbgaengerStatistikExport } from '../../../asd/export/data/AbgaengerStatistikExport';
import { KlassenStatistikExport } from '../../../asd/export/data/KlassenStatistikExport';
import { ArrayList } from '../../../java/util/ArrayList';
import { KlinikschuleStatistikExport } from '../../../asd/export/data/KlinikschuleStatistikExport';
import { ReligionszugehoerigkeitenStatistikExport } from '../../../asd/export/data/ReligionszugehoerigkeitenStatistikExport';
import { AbiturpruefungsergebnisseStatistikExport } from '../../../asd/export/data/AbiturpruefungsergebnisseStatistikExport';
import { UnterrichtsverteilungStatistikExport } from '../../../asd/export/data/UnterrichtsverteilungStatistikExport';
import { InternatsplaetzeStatistikExport } from '../../../asd/export/data/InternatsplaetzeStatistikExport';
import { SchuleStatistikExport } from '../../../asd/export/data/SchuleStatistikExport';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AnsprechpartnerStatistikExport } from '../../../asd/export/data/AnsprechpartnerStatistikExport';
import { SchuelerZahlenStatistikExport } from '../../../asd/export/data/SchuelerZahlenStatistikExport';
import { LehrerStatistikExport } from '../../../asd/export/data/LehrerStatistikExport';

export class StatistikExport extends JavaObject {

	/**
	 * Die Daten der Schule (B01).
	 */
	public schuleStatistikExport: SchuleStatistikExport = new SchuleStatistikExport();

	/**
	 * Die Religionszugehörigkeiten der Schüler (S42).
	 */
	public religionszugehoerigkeitenStatistikExport: List<ReligionszugehoerigkeitenStatistikExport> = new ArrayList<ReligionszugehoerigkeitenStatistikExport>();

	/**
	 * Vom Schulbesuch zurückgestellte Kinder (S43).
	 */
	public vomSchulbesuchZurueckgestelltStatistikExport: VomSchulbesuchZurueckgestelltStatistikExport = new VomSchulbesuchZurueckgestelltStatistikExport();

	/**
	 * Die Summen der Abgänger (V51).
	 */
	public abgaengerStatistikExport: List<AbgaengerStatistikExport> = new ArrayList<AbgaengerStatistikExport>();

	/**
	 * Die Daten der Lehrer (L61).
	 */
	public lehrerStatistikExport: List<LehrerStatistikExport> = new ArrayList<LehrerStatistikExport>();

	/**
	 * Die Daten zum Unterricht (U71).
	 */
	public unterrichtsverteilungStatistikExport: List<UnterrichtsverteilungStatistikExport> = new ArrayList<UnterrichtsverteilungStatistikExport>();

	/**
	 * Die Daten der (Teil-) Klassen (K81).
	 */
	public klassenStatistikExport: List<KlassenStatistikExport> = new ArrayList<KlassenStatistikExport>();

	/**
	 * Die Summendaten der Schüler (K84).
	 */
	public schuelerZahlenStatistikExport: SchuelerZahlenStatistikExport = new SchuelerZahlenStatistikExport();

	/**
	 * Die durchschnittlichen Schülerzahlen der Klinikschule (K89).
	 */
	public klinikschuleStatistikExport: KlinikschuleStatistikExport = new KlinikschuleStatistikExport();

	/**
	 * Die Abiturprüfungsergebnisse (X93).
	 */
	public abiturpruefungsergebnisseStatistikExport: List<AbiturpruefungsergebnisseStatistikExport> = new ArrayList<AbiturpruefungsergebnisseStatistikExport>();

	/**
	 * Die Daten zu den Internatsplätzen der Schule (X97).
	 */
	public internatsplaetzeStatistikExport: InternatsplaetzeStatistikExport = new InternatsplaetzeStatistikExport();

	/**
	 * Die Daten der Ansprechpartner der Schule (N05).
	 */
	public ansprechpartnerStatistikExport: AnsprechpartnerStatistikExport = new AnsprechpartnerStatistikExport();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.export.data.StatistikExport';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.export.data.StatistikExport'].includes(name);
	}

	public static readonly class = new Class<StatistikExport>('de.svws_nrw.asd.export.data.StatistikExport');

	public static transpilerFromJSON(json: string): StatistikExport {
		const obj = JSON.parse(json) as Partial<StatistikExport>;
		const result = new StatistikExport();
		if (obj.schuleStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute schuleStatistikExport');
		result.schuleStatistikExport = SchuleStatistikExport.transpilerFromJSON(JSON.stringify(obj.schuleStatistikExport));
		if (obj.religionszugehoerigkeitenStatistikExport !== undefined) {
			for (const elem of obj.religionszugehoerigkeitenStatistikExport) {
				result.religionszugehoerigkeitenStatistikExport.add(ReligionszugehoerigkeitenStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.vomSchulbesuchZurueckgestelltStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute vomSchulbesuchZurueckgestelltStatistikExport');
		result.vomSchulbesuchZurueckgestelltStatistikExport = VomSchulbesuchZurueckgestelltStatistikExport.transpilerFromJSON(JSON.stringify(obj.vomSchulbesuchZurueckgestelltStatistikExport));
		if (obj.abgaengerStatistikExport !== undefined) {
			for (const elem of obj.abgaengerStatistikExport) {
				result.abgaengerStatistikExport.add(AbgaengerStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.lehrerStatistikExport !== undefined) {
			for (const elem of obj.lehrerStatistikExport) {
				result.lehrerStatistikExport.add(LehrerStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.unterrichtsverteilungStatistikExport !== undefined) {
			for (const elem of obj.unterrichtsverteilungStatistikExport) {
				result.unterrichtsverteilungStatistikExport.add(UnterrichtsverteilungStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.klassenStatistikExport !== undefined) {
			for (const elem of obj.klassenStatistikExport) {
				result.klassenStatistikExport.add(KlassenStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.schuelerZahlenStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute schuelerZahlenStatistikExport');
		result.schuelerZahlenStatistikExport = SchuelerZahlenStatistikExport.transpilerFromJSON(JSON.stringify(obj.schuelerZahlenStatistikExport));
		if (obj.klinikschuleStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute klinikschuleStatistikExport');
		result.klinikschuleStatistikExport = KlinikschuleStatistikExport.transpilerFromJSON(JSON.stringify(obj.klinikschuleStatistikExport));
		if (obj.abiturpruefungsergebnisseStatistikExport !== undefined) {
			for (const elem of obj.abiturpruefungsergebnisseStatistikExport) {
				result.abiturpruefungsergebnisseStatistikExport.add(AbiturpruefungsergebnisseStatistikExport.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.internatsplaetzeStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute internatsplaetzeStatistikExport');
		result.internatsplaetzeStatistikExport = InternatsplaetzeStatistikExport.transpilerFromJSON(JSON.stringify(obj.internatsplaetzeStatistikExport));
		if (obj.ansprechpartnerStatistikExport === undefined)
			throw new Error('invalid json format, missing attribute ansprechpartnerStatistikExport');
		result.ansprechpartnerStatistikExport = AnsprechpartnerStatistikExport.transpilerFromJSON(JSON.stringify(obj.ansprechpartnerStatistikExport));
		return result;
	}

	public static transpilerToJSON(obj: StatistikExport): string {
		let result = '{';
		result += '"schuleStatistikExport" : ' + SchuleStatistikExport.transpilerToJSON(obj.schuleStatistikExport) + ',';
		result += '"religionszugehoerigkeitenStatistikExport" : [ ';
		for (let i = 0; i < obj.religionszugehoerigkeitenStatistikExport.size(); i++) {
			const elem = obj.religionszugehoerigkeitenStatistikExport.get(i);
			result += ReligionszugehoerigkeitenStatistikExport.transpilerToJSON(elem);
			if (i < obj.religionszugehoerigkeitenStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"vomSchulbesuchZurueckgestelltStatistikExport" : ' + VomSchulbesuchZurueckgestelltStatistikExport.transpilerToJSON(obj.vomSchulbesuchZurueckgestelltStatistikExport) + ',';
		result += '"abgaengerStatistikExport" : [ ';
		for (let i = 0; i < obj.abgaengerStatistikExport.size(); i++) {
			const elem = obj.abgaengerStatistikExport.get(i);
			result += AbgaengerStatistikExport.transpilerToJSON(elem);
			if (i < obj.abgaengerStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"lehrerStatistikExport" : [ ';
		for (let i = 0; i < obj.lehrerStatistikExport.size(); i++) {
			const elem = obj.lehrerStatistikExport.get(i);
			result += LehrerStatistikExport.transpilerToJSON(elem);
			if (i < obj.lehrerStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"unterrichtsverteilungStatistikExport" : [ ';
		for (let i = 0; i < obj.unterrichtsverteilungStatistikExport.size(); i++) {
			const elem = obj.unterrichtsverteilungStatistikExport.get(i);
			result += UnterrichtsverteilungStatistikExport.transpilerToJSON(elem);
			if (i < obj.unterrichtsverteilungStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"klassenStatistikExport" : [ ';
		for (let i = 0; i < obj.klassenStatistikExport.size(); i++) {
			const elem = obj.klassenStatistikExport.get(i);
			result += KlassenStatistikExport.transpilerToJSON(elem);
			if (i < obj.klassenStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"schuelerZahlenStatistikExport" : ' + SchuelerZahlenStatistikExport.transpilerToJSON(obj.schuelerZahlenStatistikExport) + ',';
		result += '"klinikschuleStatistikExport" : ' + KlinikschuleStatistikExport.transpilerToJSON(obj.klinikschuleStatistikExport) + ',';
		result += '"abiturpruefungsergebnisseStatistikExport" : [ ';
		for (let i = 0; i < obj.abiturpruefungsergebnisseStatistikExport.size(); i++) {
			const elem = obj.abiturpruefungsergebnisseStatistikExport.get(i);
			result += AbiturpruefungsergebnisseStatistikExport.transpilerToJSON(elem);
			if (i < obj.abiturpruefungsergebnisseStatistikExport.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"internatsplaetzeStatistikExport" : ' + InternatsplaetzeStatistikExport.transpilerToJSON(obj.internatsplaetzeStatistikExport) + ',';
		result += '"ansprechpartnerStatistikExport" : ' + AnsprechpartnerStatistikExport.transpilerToJSON(obj.ansprechpartnerStatistikExport) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<StatistikExport>): string {
		let result = '{';
		if (obj.schuleStatistikExport !== undefined) {
			result += '"schuleStatistikExport" : ' + SchuleStatistikExport.transpilerToJSON(obj.schuleStatistikExport) + ',';
		}
		if (obj.religionszugehoerigkeitenStatistikExport !== undefined) {
			result += '"religionszugehoerigkeitenStatistikExport" : [ ';
			for (let i = 0; i < obj.religionszugehoerigkeitenStatistikExport.size(); i++) {
				const elem = obj.religionszugehoerigkeitenStatistikExport.get(i);
				result += ReligionszugehoerigkeitenStatistikExport.transpilerToJSON(elem);
				if (i < obj.religionszugehoerigkeitenStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.vomSchulbesuchZurueckgestelltStatistikExport !== undefined) {
			result += '"vomSchulbesuchZurueckgestelltStatistikExport" : ' + VomSchulbesuchZurueckgestelltStatistikExport.transpilerToJSON(obj.vomSchulbesuchZurueckgestelltStatistikExport) + ',';
		}
		if (obj.abgaengerStatistikExport !== undefined) {
			result += '"abgaengerStatistikExport" : [ ';
			for (let i = 0; i < obj.abgaengerStatistikExport.size(); i++) {
				const elem = obj.abgaengerStatistikExport.get(i);
				result += AbgaengerStatistikExport.transpilerToJSON(elem);
				if (i < obj.abgaengerStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.lehrerStatistikExport !== undefined) {
			result += '"lehrerStatistikExport" : [ ';
			for (let i = 0; i < obj.lehrerStatistikExport.size(); i++) {
				const elem = obj.lehrerStatistikExport.get(i);
				result += LehrerStatistikExport.transpilerToJSON(elem);
				if (i < obj.lehrerStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.unterrichtsverteilungStatistikExport !== undefined) {
			result += '"unterrichtsverteilungStatistikExport" : [ ';
			for (let i = 0; i < obj.unterrichtsverteilungStatistikExport.size(); i++) {
				const elem = obj.unterrichtsverteilungStatistikExport.get(i);
				result += UnterrichtsverteilungStatistikExport.transpilerToJSON(elem);
				if (i < obj.unterrichtsverteilungStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.klassenStatistikExport !== undefined) {
			result += '"klassenStatistikExport" : [ ';
			for (let i = 0; i < obj.klassenStatistikExport.size(); i++) {
				const elem = obj.klassenStatistikExport.get(i);
				result += KlassenStatistikExport.transpilerToJSON(elem);
				if (i < obj.klassenStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.schuelerZahlenStatistikExport !== undefined) {
			result += '"schuelerZahlenStatistikExport" : ' + SchuelerZahlenStatistikExport.transpilerToJSON(obj.schuelerZahlenStatistikExport) + ',';
		}
		if (obj.klinikschuleStatistikExport !== undefined) {
			result += '"klinikschuleStatistikExport" : ' + KlinikschuleStatistikExport.transpilerToJSON(obj.klinikschuleStatistikExport) + ',';
		}
		if (obj.abiturpruefungsergebnisseStatistikExport !== undefined) {
			result += '"abiturpruefungsergebnisseStatistikExport" : [ ';
			for (let i = 0; i < obj.abiturpruefungsergebnisseStatistikExport.size(); i++) {
				const elem = obj.abiturpruefungsergebnisseStatistikExport.get(i);
				result += AbiturpruefungsergebnisseStatistikExport.transpilerToJSON(elem);
				if (i < obj.abiturpruefungsergebnisseStatistikExport.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.internatsplaetzeStatistikExport !== undefined) {
			result += '"internatsplaetzeStatistikExport" : ' + InternatsplaetzeStatistikExport.transpilerToJSON(obj.internatsplaetzeStatistikExport) + ',';
		}
		if (obj.ansprechpartnerStatistikExport !== undefined) {
			result += '"ansprechpartnerStatistikExport" : ' + AnsprechpartnerStatistikExport.transpilerToJSON(obj.ansprechpartnerStatistikExport) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_export_data_StatistikExport(obj: unknown): StatistikExport {
	return obj as StatistikExport;
}
