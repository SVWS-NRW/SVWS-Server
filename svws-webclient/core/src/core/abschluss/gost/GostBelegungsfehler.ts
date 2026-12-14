import { JavaEnum } from '../../../java/lang/JavaEnum';
import { JavaObject } from '../../../java/lang/JavaObject';
import { GostBelegpruefungsArt } from '../../../core/abschluss/gost/GostBelegpruefungsArt';
import { Class } from '../../../java/lang/Class';
import { GostBelegungsfehlerArt } from '../../../core/abschluss/gost/GostBelegungsfehlerArt';

export class GostBelegungsfehler extends JavaEnum<GostBelegungsfehler> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<GostBelegungsfehler> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, GostBelegungsfehler> = new Map<string, GostBelegungsfehler>();

	/**
	 * BelegungsfehlerArt ABI_10: Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.
	 */
	public static readonly GOST30_ABI_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_10", 0, "ABI_10", GostBelegungsfehlerArt.BELEGUNG, "Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.", null);

	/**
	 * BelegungsfehlerArt ABI_12
	 */
	public static readonly GOST30_ABI_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_12", 1, "ABI_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In Q2.2 muss das 3. Abiturfach schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt 	ABI_13
	 */
	public static readonly GOST30_ABI_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_13", 2, "ABI_13", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In Q2.2 muss das 4. Abiturfach mündlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_15
	 */
	public static readonly GOST30_ABI_15: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_15", 3, "ABI_15", GostBelegungsfehlerArt.BELEGUNG, "Sport kann nur als 2., 4. oder 5. Abiturfach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_16
	 */
	public static readonly GOST30_ABI_16: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_16", 4, "ABI_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Fächer, die keine Abiturfächer oder Projektkursfächer sind, müssen in Q2.2 mündlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_17
	 */
	public static readonly GOST30_ABI_17: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_17", 5, "ABI_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Das 3. Abiturfach muss von Q1.1 bis Q2.2 schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt
	 */
	public static readonly GOST30_ABI_18: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_18", 6, "ABI_18", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Das 4. Abiturfach muss von Q1.1 bis Q2.1 schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_19
	 */
	public static readonly GOST30_ABI_19: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_19", 7, "ABI_19", GostBelegungsfehlerArt.BELEGUNG, "Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_21: Es kann nur ein Fach 1. Abiturfach sein.
	 */
	public static readonly GOST30_ABI_21: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_21", 8, "ABI_21", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 1. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_22: Es kann nur ein Fach 2. Abiturfach sein.
	 */
	public static readonly GOST30_ABI_22: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_22", 9, "ABI_22", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 2. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_23: Es kann nur ein Fach 3. Abiturfach sein.
	 */
	public static readonly GOST30_ABI_23: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_23", 10, "ABI_23", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 3. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_24: Es kann nur ein Fach 4. Abiturfach sein.
	 */
	public static readonly GOST30_ABI_24: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_24", 11, "ABI_24", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 4. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_25: Es kann nur ein Fach 5. Abiturfach sein.
	 */
	public static readonly GOST30_ABI_25: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_25", 12, "ABI_25", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 5. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_26
	 */
	public static readonly GOST30_ABI_26: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_26", 13, "ABI_26", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach in der EF und Q1 belegt wurde.", null);

	/**
	 * BelegungsfehlerArt ABI_27
	 */
	public static readonly GOST30_ABI_27: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_27", 14, "ABI_27", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach in der Q1 schriftlich belegt wurde.", null);

	/**
	 * BelegungsfehlerArt ABI_28
	 */
	public static readonly GOST30_ABI_28: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_28", 15, "ABI_28", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach nicht bereits als Abiturfach gewählt wurde.", null);

	/**
	 * BelegungsfehlerArt ABI_29
	 */
	public static readonly GOST30_ABI_29: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_29", 16, "ABI_29", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Das 5. Abiturfach muss als Grundkurs von Q1.1 bis Q2.1 schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_30
	 */
	public static readonly GOST30_ABI_30: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_30", 17, "ABI_30", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In Q2.2 muss das 5. Abiturfach mündlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_31
	 */
	public static readonly GOST30_ABI_31: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ABI_31", 18, "ABI_31", GostBelegungsfehlerArt.BELEGUNG, "Das 5. Abiturfach muss von Q1.1 bis Q2.2 als Grundkurs belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_18: In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.
	 *   <br>In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt.
	 */
	public static readonly GOST30_ANZ_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ANZ_10", 19, "ANZ_10", GostBelegungsfehlerArt.BELEGUNG, "In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.", "In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt.");

	/**
	 * BelegungsfehlerArt ANZ_12
	 */
	public static readonly GOST30_ANZ_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ANZ_12", 20, "ANZ_12", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase müssen mindestens 36 in die Gesamtqualifikation einbringbare Kurse belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.", null);

	/**
	 * BelegungsfehlerArt ANZ_13
	 */
	public static readonly GOST30_ANZ_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ANZ_13", 21, "ANZ_13", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase sind genau 40 Kurse zu belegen.", null);

	/**
	 * BelegungsfehlerArt ANZ_20_INFO
	 */
	public static readonly GOST30_ANZ_20_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ANZ_20_INFO", 22, "ANZ_20_INFO", GostBelegungsfehlerArt.HINWEIS, "In der Qualifikationsphase können nur maximal zwei Kurse in dem Ersatzfach Literatur in die Gesamtqualifikation eingebracht werden.", null);

	/**
	 * BelegungsfehlerArt ANZ_24_INFO
	 */
	public static readonly GOST30_ANZ_24_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ANZ_24_INFO", 23, "ANZ_24_INFO", GostBelegungsfehlerArt.HINWEIS, "In der Qualifikationsphase gewählte Vertiefungskurse zählen zu den 40 zu belegenden Kursen, können aber nicht in die Gesamtqualifikation eingebracht werden.", null);

	/**
	 * BelegungsfehlerArt BIL_4_INFO
	 */
	public static readonly GOST30_BIL_4_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_4_INFO", 24, "BIL_4_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Soll ein bilinguales Sachfach zum Sprachenschwerpunkt beitragen, so muss es schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt BIL_10
	 */
	public static readonly GOST30_BIL_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_10", 25, "BIL_10", GostBelegungsfehlerArt.BELEGUNG, "Im bilingualen Bildungsgang muss die bilinguale Fremdsprache in EF.1 und EF.2 schriftlich und in Q1.1 bis Q2.2 als Leistungskurs belegt werden.", "Im bilingualen Bildungsgang muss die bilinguale Fremdsprache schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt BIL_11
	 */
	public static readonly GOST30_BIL_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_11", 26, "BIL_11", GostBelegungsfehlerArt.BELEGUNG, "Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt.", "Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt.");

	/**
	 * BelegungsfehlerArt BIL_12
	 */
	public static readonly GOST30_BIL_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_12", 27, "BIL_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Im bilingualen Bildungsgang muss ein bilinguales Sachfach durchgehend von Q1.1 bis Q2.1 schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt BIL_13
	 */
	public static readonly GOST30_BIL_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_13", 28, "BIL_13", GostBelegungsfehlerArt.BELEGUNG, "Ein bilinguales Sachfach muss unter den Abiturfächern sein.", null);

	/**
	 * BelegungsfehlerArt BIL_14
	 */
	public static readonly GOST30_BIL_14: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_14", 29, "BIL_14", GostBelegungsfehlerArt.BELEGUNG, "Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.", "Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.");

	/**
	 * BelegungsfehlerArt BIL_15
	 */
	public static readonly GOST30_BIL_15: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BIL_15", 30, "BIL_15", GostBelegungsfehlerArt.BELEGUNG, "Im bilingualen Bildungsgang muss in EF.1 und EF.2 mindestens ein bilinguales Sachfach belegt werden.", "Im bilingualen Bildungsgang muss mindestens ein bilinguales Sachfach belegt werden.");

	/**
	 * BelegungsfehlerArt D_10
	 */
	public static readonly GOST30_D_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_D_10", 31, "D_10", GostBelegungsfehlerArt.BELEGUNG, "Deutsch muss von EF.1 bis Q2.2 belegt werden.", "Deutsch muss in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt D_11
	 */
	public static readonly GOST30_D_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_D_11", 32, "D_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Deutsch muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.", "Deutsch muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt E1BEL_10
	 */
	public static readonly GOST30_E1BEL_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_E1BEL_10", 33, "E1BEL_10", GostBelegungsfehlerArt.BELEGUNG, "Bis auf Literatur, Zusatzkurse, Vertiefungskurse und Projektkurse können keine Fächer hinzugewählt werden, die nicht schon ab EF.1 belegt wurden.", null);

	/**
	 * BelegungsfehlerArt FS_10
	 */
	public static readonly GOST30_FS_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_10", 34, "FS_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 durchgehend belegt werden. Handelt es sich hierbei um eine neu einsetzende Fremdsprache, so muss zusätzlich mindestens eine aus der SI fortgeführte Fremdsprache von EF.1 bis EF.2 belegt werden.", "Da die gewählte Fremdsprache in der Oberstufe nicht durchgehend angeboten wird, muss entweder zusätzliche eine neu einsetzende Fremdsprache, oder eine andere in der Sekundarstufe I begonnene Fremdsprache belegt werden.");

	/**
	 * BelegungsfehlerArt FS_11
	 */
	public static readonly GOST30_FS_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_11", 35, "FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine durchgehend belegte Fremdsprache muss von EF.1 bis Q2.1 schriftlich belegt sein.", "Mindestens eine Fremdsprache, welche durchgehend angeboten wird, muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_12
	 */
	public static readonly GOST30_FS_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_12", 36, "FS_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 müssen alle gewählten Fremdsprachen schriftlich belegt werden.", "In EF.1 müssen alle belegten Fremdsprachen schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_13
	 */
	public static readonly GOST30_FS_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_13", 37, "FS_13", GostBelegungsfehlerArt.BELEGUNG, "Wurde die 2. Fremdsprache in der Sekundarstufe 1 erst nach der Jahrgangsstufe 7 begonnen, so muss diese in EF schriftlich oder eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.", "Wurde die 2. Fremdsprache in der Sekundarstufe 1 erst nach der Jahrgangsstufe 7 begonnen, so muss diese oder eine neu einsetzende Fremdsprache schriftlich in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt FS_14
	 */
	public static readonly GOST30_FS_14: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_14", 38, "FS_14", GostBelegungsfehlerArt.BELEGUNG, "Bei fehlender 2. Fremdsprache muss eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.", "Wurde bisher keine 2. Fremdsprache erlernt, muss eine neu einsetzende Fremdsprache in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_15
	 */
	public static readonly GOST30_FS_15: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_15", 39, "FS_15", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Kurse in neu einsetzenden Fremdsprachen müssen schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt FS_16
	 */
	public static readonly GOST30_FS_16: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_16", 40, "FS_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine fortgeführte Fremdsprache muss in EF.1 und EF.2 schriftlich belegt werden.", "Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_17
	 */
	public static readonly GOST30_FS_17: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_17", 41, "FS_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Neu einsetzende Fremdsprachen dürfen nicht als Leistungskurs belegt werden.", null);

	/**
	 * BelegungsfehlerArt FS_18
	 */
	public static readonly GOST30_FS_18: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_18", 42, "FS_18", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 belegt werden.", "Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_19_INFO
	 */
	public static readonly GOST30_FS_19_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_19_INFO", 43, "FS_19_INFO", GostBelegungsfehlerArt.HINWEIS, "Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.", "Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.");

	/**
	 * BelegungsfehlerArt FS_20
	 */
	public static readonly GOST30_FS_20: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_20", 44, "FS_20", GostBelegungsfehlerArt.BELEGUNG, "Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.", "Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.");

	/**
	 * BelegungsfehlerArt FS_21
	 */
	public static readonly GOST30_FS_21: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_21", 45, "FS_21", GostBelegungsfehlerArt.BELEGUNG, "Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.", "Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.");

	/**
	 * BelegungsfehlerArt FS_22_INFO
	 */
	public static readonly GOST30_FS_22_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_22_INFO", 46, "FS_22_INFO", GostBelegungsfehlerArt.HINWEIS, "Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.", "Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.");

	/**
	 * BelegungsfehlerArt FS_23
	 */
	public static readonly GOST30_FS_23: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_23", 47, "FS_23", GostBelegungsfehlerArt.BELEGUNG, "Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.", "Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.");

	/**
	 * BelegungsfehlerArt FS_24
	 */
	public static readonly GOST30_FS_24: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_24", 48, "FS_24", GostBelegungsfehlerArt.BELEGUNG, "Ist die Bedingung für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.", "Ist die Bedingung für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.");

	/**
	 * BelegungsfehlerArt FS_25
	 */
	public static readonly GOST30_FS_25: GostBelegungsfehler = new GostBelegungsfehler("GOST30_FS_25", 49, "FS_25", GostBelegungsfehlerArt.BELEGUNG, "Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.", "Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.");

	/**
	 * BelegungsfehlerArt
	 */
	public static readonly GOST30_GE_1_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GE_1_INFO", 50, "GE_1_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Wird Geschichte nicht in EF.1 belegt, so muss Geschichte in der Qualifikationsphase als Zusatzkurs gewählt werden.");

	/**
	 * BelegungsfehlerArt GE_1_INFO
	 */
	public static readonly GOST30_GE_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GE_10", 51, "GE_10", GostBelegungsfehlerArt.BELEGUNG, "Geschichte muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs belegt werden.", null);

	/**
	 * BelegungsfehlerArt GW_10
	 */
	public static readonly GOST30_GW_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GW_10", 52, "GW_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Gesellschaftswissenschaft muss von EF.1 bis Q2.2 durchgehend belegt werden.", "Mindestens eine Gesellschaftswissenschaft muss in EF.1 belegt werden und durchgängig belegbar sein.");

	/**
	 * BelegungsfehlerArt GW_11
	 */
	public static readonly GOST30_GW_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GW_11", 53, "GW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 muss jeweils mindestens eine Gesellschaftswissenschaft schriftlich belegt sein.", "Mindestens eine Gesellschaftswissenschaft muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt GW_12
	 */
	public static readonly GOST30_GW_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GW_12", 54, "GW_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine Gesellschaftswissenschaft oder Religionslehre muss von Q1.1 bis wenigstens Q2.1 für eine Belegung als Abiturfach schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt IGF_10
	 */
	public static readonly GOST30_IGF_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_IGF_10", 55, "IGF_10", GostBelegungsfehlerArt.BELEGUNG, "Inhaltsgleiche Fächer und Projektkurse dürfen in jedem Halbjahr nur einmal belegt werden.", "Inhaltsgleiche Fächer dürfen nur einmal belegt werden.");

	/**
	 * BelegungsfehlerArt KU_MU_10
	 */
	public static readonly GOST30_KU_MU_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_KU_MU_10", 56, "KU_MU_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eines der Fächer Kunst oder Musik muss von EF.1 bis wenigstens Q1.2 durchgehend belegt werden. In der Qualifikationsphase kann auch alternativ Literatur mit zwei aufeinander folgenden Kursen belegt werden.", "Mindestens eines der Fächer Kunst oder Musik muss in EF.1 belegt werden");

	/**
	 * BelegungsfehlerArt L_10_INFO
	 */
	public static readonly GOST30_L_10_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_L_10_INFO", 57, "L_10_INFO", GostBelegungsfehlerArt.HINWEIS, "Um das Latinum zu erlangen muss Latein in EF.1 und EF.2 belegt werden.", "Um das Latinum zu erlangen muss Latein in EF.1 schriftlich fortgeführt werden.");

	/**
	 * BelegungsfehlerArt L_11_INFO
	 */
	public static readonly GOST30_L_11_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_L_11_INFO", 58, "L_11_INFO", GostBelegungsfehlerArt.HINWEIS, "Um das Latinum zu erlangen muss Latein mindestens bis Q1.2, bei G8 je nach Stundenvolumen sogar bis Q2.2 belegt werden.", null);

	/**
	 * BelegungsfehlerArt LK_10
	 */
	public static readonly GOST30_LK_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_LK_10", 59, "LK_10", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase müssen zwei Fächer durchgehend in Leistungskursen belegt werden.", null);

	/**
	 * BelegungsfehlerArt LK_11
	 */
	public static readonly GOST30_LK_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_LK_11", 60, "LK_11", GostBelegungsfehlerArt.BELEGUNG, "Es dürfen nicht mehr als zwei Fächer als Leistungskurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt LK1_11
	 */
	public static readonly GOST30_LK1_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_LK1_11", 61, "LK1_11", GostBelegungsfehlerArt.BELEGUNG, "Das erste Leistungskursfach muss eine fortgeführte Fremdsprache, Mathematik, eine Naturwissenschaft (BI, CH, PH) oder Deutsch sein.", null);

	/**
	 * BelegungsfehlerArt LK1_12
	 */
	public static readonly GOST30_LK1_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_LK1_12", 62, "LK1_12", GostBelegungsfehlerArt.BELEGUNG, "Die Abiturfächer müssen alle drei Aufgabenfelder abdecken.", null);

	/**
	 * BelegungsfehlerArt LK1_13
	 */
	public static readonly GOST30_LK1_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_LK1_13", 63, "LK1_13", GostBelegungsfehlerArt.BELEGUNG, "Es sind insgesamt fünf Abiturfächer zu belegen.", null);

	/**
	 * BelegungsfehlerArt M_10
	 */
	public static readonly GOST30_M_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_M_10", 64, "M_10", GostBelegungsfehlerArt.BELEGUNG, "Mathematik muss von EF.1 bis Q2.2 belegt werden.", "Mathematik muss in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt M_11
	 */
	public static readonly GOST30_M_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_M_11", 65, "M_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mathematik muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.", "Mathematik muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_10
	 */
	public static readonly GOST30_NW_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_NW_10", 66, "NW_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss durchgehend von Q1.1 bis Q2.2 belegt werden.", "Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss in EF.1 belegt werden und durchgängig belegbar sein.");

	/**
	 * BelegungsfehlerArt NW_11
	 */
	public static readonly GOST30_NW_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_NW_11", 67, "NW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 muss mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) schriftlich belegt sein.", "Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_FS_10
	 */
	public static readonly GOST30_NW_FS_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_NW_FS_10", 68, "NW_FS_10", GostBelegungsfehlerArt.BELEGUNG, "Von EF.1 bis Q2.2 müssen entweder zwei naturwissenschaftlich-technische Fächer (mind. eines schriftlich) oder zwei Fremdsprachen (beide schriftlich) belegt werden. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.", "In EF.1 müssen entweder zwei naturwissenschaftlich-technische Fächer (mind. eines schriftlich) oder zwei Fremdsprachen (beide schriftlich) belegt werden. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.");

	/**
	 * BelegungsfehlerArt NW_FS_12_INFO
	 */
	public static readonly GOST30_NW_FS_12_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_NW_FS_12_INFO", 69, "NW_FS_12_INFO", GostBelegungsfehlerArt.HINWEIS, "Da von EF.1 bis Q2.2 weniger als zwei naturwissenschaftlich-technische Fächer durchgehend belegt wurden, oder kein naturwissenschaftlich-technisches Fach schriftlich belegt wurde, liegt ausschließlich ein Sprachenschwerpunkt vor.", "Da in EF.1 weniger als zwei naturwissenschaftlich-technische Fächer belegt, oder keine schriftlich belegt wurden, müssen zwei Fremdsprachen bis Q2.2 durchgehend schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_FS_13_INFO
	 */
	public static readonly GOST30_NW_FS_13_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_NW_FS_13_INFO", 70, "NW_FS_13_INFO", GostBelegungsfehlerArt.HINWEIS, "Da von EF.1 bis Q2.2 weniger als zwei Fremdsprachen schriftlich belegt wurden, liegt ausschließlich ein naturwissenschaftlich-technischer Schwerpunkt vor.", "Da in EF.1 weniger als zwei Fremdsprachen schriftlich belegt wurden, müssen zwei naturwissenschaftlich-technische Fächer bis Q2.2 belegt, davon mindestens eine durchgehend schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt PF_10
	 */
	public static readonly GOST30_PF_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_10", 71, "PF_10", GostBelegungsfehlerArt.BELEGUNG, "In der Einführungsphase können keine Projektkurse belegt werden.", "In EF.1 können keine Projektkurse belegt werden.");

	/**
	 * BelegungsfehlerArt PF_14
	 */
	public static readonly GOST30_PF_14: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_14", 72, "PF_14", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase kann maximal ein Projektkurs in zwei aufeinanderfolgenden Halbjahren belegt werden.", null);

	/**
	 * BelegungsfehlerArt PF_15
	 */
	public static readonly GOST30_PF_15: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_15", 73, "PF_15", GostBelegungsfehlerArt.BELEGUNG, "Es existiert kein Projektkurs, der als besondere Lernleistung eingebracht werden kann.", null);

	/**
	 * BelegungsfehlerArt PF_19
	 */
	public static readonly GOST30_PF_19: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_19", 74, "PF_19", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann als Referenzfach kein anderes Projektkursfach, ein Vertiefungskursfach oder ein Ersatzfach aus dem literarisch künstlerischen Bereich haben.", null);

	/**
	 * BelegungsfehlerArt PF_20
	 */
	public static readonly GOST30_PF_20: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_20", 75, "PF_20", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurses muss in den beiden Halbjahren der Q2 gewählt werden.", null);

	/**
	 * BelegungsfehlerArt PF_21
	 */
	public static readonly GOST30_PF_21: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_21", 76, "PF_21", GostBelegungsfehlerArt.BELEGUNG, "Es muss genau ein Projektkurs gewählt werden.", null);

	/**
	 * BelegungsfehlerArt PF_22
	 */
	public static readonly GOST30_PF_22: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_22", 77, "PF_22", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs muss ein Referenzfächer haben.", null);

	/**
	 * BelegungsfehlerArt PF_23
	 */
	public static readonly GOST30_PF_23: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_23", 78, "PF_23", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur belegt werden, wenn eines seiner Referenzfächer in der EF und Q1 gewählt wurde.", null);

	/**
	 * BelegungsfehlerArt PF_24
	 */
	public static readonly GOST30_PF_24: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_24", 79, "PF_24", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur belegt werden, wenn sein Referenzfach in der Q1 schriftlich gewählt wurde.", null);

	/**
	 * BelegungsfehlerArt PF_25
	 */
	public static readonly GOST30_PF_25: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_25", 80, "PF_25", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur belegt werden, wenn sein Referenzfach ein gültiges Fach in der gymnasialen Oberstufe ist.", null);

	/**
	 * BelegungsfehlerArt PF_26
	 */
	public static readonly GOST30_PF_26: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_26", 81, "PF_26", GostBelegungsfehlerArt.BELEGUNG, "Es muss für einen Projektkurs ein Referenzfach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt PF_27
	 */
	public static readonly GOST30_PF_27: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_27", 82, "PF_27", GostBelegungsfehlerArt.BELEGUNG, "Das aktuell gewählte Referenzfach ist für diesen Projektkurs nicht möglich. Wählen Sie das andere Referenzfach oder passen Sie ggf. die anderen Fachwahlen an.", null);

	/**
	 * BelegungsfehlerArt PF_28
	 */
	public static readonly GOST30_PF_28: GostBelegungsfehler = new GostBelegungsfehler("GOST30_PF_28", 83, "PF_28", GostBelegungsfehlerArt.BELEGUNG, "Der Projektkurs wurde als 5. Abiturfach gewählt, obwohl das aktuell gewählte Referenzfach bereits als Abiturfach gewählt ist. Beides zusammen ist nicht möglich.", null);

	/**
	 * BelegungsfehlerArt BLL_10
	 */
	public static readonly GOST30_BLL_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BLL_10", 84, "BLL_10", GostBelegungsfehlerArt.BELEGUNG, "Bei einer externen besonderen Lernleistung muss deren Fach und nicht ein Projektkurs als 5. Abiturfach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt BLL_11
	 */
	public static readonly GOST30_BLL_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_BLL_11", 85, "BLL_11", GostBelegungsfehlerArt.BELEGUNG, "Bei einer besonderen Lernleistung im Projektkurs muss der Projektkurs als 5. Abiturfach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt RE_10
	 */
	public static readonly GOST30_RE_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_RE_10", 86, "RE_10", GostBelegungsfehlerArt.BELEGUNG, "Religionslehre muss wenigstens von EF.1-Q1.2 durchgehend belegt werden. Als Ersatz kann Philosophie dienen, sofern Philosophie nicht die einzige von EF.1 bis Q2.2 durchgehend belegte Gesellschaftswissenschaft ist. In diesem Fall muss ein weiteres Fach der Gesellschaftswissenschaften als Religionsersatz dienen.", "Ein Religionskurs muss in EF.1 belegt werden. Als Ersatz kann Philosophie belegt werden, sofern eine weitere Gesellschaftswissenschaft bis zum Abitur belegt wird.");

	/**
	 * BelegungsfehlerArt SP_10
	 */
	public static readonly GOST30_SP_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_SP_10", 87, "SP_10", GostBelegungsfehlerArt.BELEGUNG, "Sport muss von EF.1 bis Q2.2 belegt werden.", "Sport muss in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt SW_1_INFO
	 */
	public static readonly GOST30_SW_1_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_SW_1_INFO", 88, "SW_1_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Wird Sozialwissenschaften nicht in EF.1 belegt, so muss Sozialwissenschaften in der Qualifikationsphase als Zusatzkurs gewählt werden.");

	/**
	 * BelegungsfehlerArt SW_10
	 */
	public static readonly GOST30_SW_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_SW_10", 89, "SW_10", GostBelegungsfehlerArt.BELEGUNG, "Sozialwissenschaften muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs belegt werden.", null);

	/**
	 * BelegungsfehlerArt VF_11
	 */
	public static readonly GOST30_VF_11: GostBelegungsfehler = new GostBelegungsfehler("GOST30_VF_11", 90, "VF_11", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase können maximal vier Vertiefungskurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_10
	 */
	public static readonly GOST30_ZK_10: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_10", 91, "ZK_10", GostBelegungsfehlerArt.BELEGUNG, "Ein Zusatzkurs in Geschichte oder Sozialwissenschaften kann nur angewählt werden, wenn das Fach in der Qualifikationsphase nicht mindestens im Umfang von zwei Kurshalbjahren belegt wurde.", null);

	/**
	 * BelegungsfehlerArt ZK_12
	 */
	public static readonly GOST30_ZK_12: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_12", 92, "ZK_12", GostBelegungsfehlerArt.BELEGUNG, "Zusatzkurse dürfen maximal in zwei aufeinanderfolgenden Halbjahren belegt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_13
	 */
	public static readonly GOST30_ZK_13: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_13", 93, "ZK_13", GostBelegungsfehlerArt.BELEGUNG, "Zusatzkurse dürfen nur einmal pro Fach belegt werden und können nicht in einem bilingualen Fach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_14
	 */
	public static readonly GOST30_ZK_14: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_14", 94, "ZK_14", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Zusatzkurse in Geschichte werden in diesem Jahrgang nicht angeboten.", null);

	/**
	 * BelegungsfehlerArt ZK_15
	 */
	public static readonly GOST30_ZK_15: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_15", 95, "ZK_15", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Zusatzkurse in Sozialwissenschaften werden in diesem Jahrgang nicht angeboten.", null);

	/**
	 * BelegungsfehlerArt ZK_16
	 */
	public static readonly GOST30_ZK_16: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_16", 96, "ZK_16", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Der Beginn des Zusatzkurses in Geschichte entspricht nicht der Einstellung in diesem Jahrgang.", null);

	/**
	 * BelegungsfehlerArt ZK_17
	 */
	public static readonly GOST30_ZK_17: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_17", 97, "ZK_17", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Der Beginn des Zusatzkurses in Sozialwissenschaften entspricht nicht der Einstellung in diesem Jahrgang.", null);

	/**
	 * BelegungsfehlerArt ZK_18
	 */
	public static readonly GOST30_ZK_18: GostBelegungsfehler = new GostBelegungsfehler("GOST30_ZK_18", 98, "ZK_18", GostBelegungsfehlerArt.BELEGUNG, "Im Anschluss an zwei Zusatzkursbelegungen darf das Fach nicht weiter belegt werden.", null);

	/**
	 * BelegungsfehlerArt EINBR_1
	 */
	public static readonly GOST30_EINBR_1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_EINBR_1", 99, "EINBR_1", GostBelegungsfehlerArt.BELEGUNG, "Die Anzahl der 36 einzubringenden Kurse wurde mit dieser Wahl überschritten.", null);

	/**
	 * BelegungsfehlerArt KOMBI_1
	 */
	public static readonly GOST30_KOMBI_1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_KOMBI_1", 100, "KOMBI_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.", "Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.");

	/**
	 * BelegungsfehlerArt KOMBI_2
	 */
	public static readonly GOST30_KOMBI_2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_KOMBI_2", 101, "KOMBI_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.", "Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_0
	 */
	public static readonly GOST30_WAEHLBARKEIT_0: GostBelegungsfehler = new GostBelegungsfehler("GOST30_WAEHLBARKEIT_0", 102, "WAEHLBARKEIT_0", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.", "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_1
	 */
	public static readonly GOST30_WAEHLBARKEIT_1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_WAEHLBARKEIT_1", 103, "WAEHLBARKEIT_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.", "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_2
	 */
	public static readonly GOST30_WAEHLBARKEIT_2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_WAEHLBARKEIT_2", 104, "WAEHLBARKEIT_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.", "Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_3
	 */
	public static readonly GOST30_WAEHLBARKEIT_3: GostBelegungsfehler = new GostBelegungsfehler("GOST30_WAEHLBARKEIT_3", 105, "WAEHLBARKEIT_3", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.", "Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.");

	/**
	 * BelegungsfehlerArt GKL_EF_AF1
	 */
	public static readonly GOST30_GKL_EF_AF1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_EF_AF1", 106, "GKL_EF_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Einführungsphase muss ein schriftlichs Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.", null);

	/**
	 * BelegungsfehlerArt GKL_EF_AF2
	 */
	public static readonly GOST30_GKL_EF_AF2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_EF_AF2", 107, "GKL_EF_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Einführungsphase muss ein schriftliches Fach des gesellschaftswissenschaftlichen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.", null);

	/**
	 * BelegungsfehlerArt GKL_EF_AF3
	 */
	public static readonly GOST30_GKL_EF_AF3: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_EF_AF3", 108, "GKL_EF_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Einführungsphase muss ein schriftliches Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF1
	 */
	public static readonly GOST30_GKL_Q_AF1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF1", 109, "GKL_Q_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Qualifikationsphase muss ein schriftliches Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF2
	 */
	public static readonly GOST30_GKL_Q_AF2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF2", 110, "GKL_Q_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Qualifikationsphase muss ein schriftliches Fach des gesellschaftswissenschaftlichen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF3
	 */
	public static readonly GOST30_GKL_Q_AF3: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF3", 111, "GKL_Q_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In der Qualifikationsphase muss ein schriftliches Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.", null);

	/**
	 * BelegungsfehlerArt GKL2_EF_AF1
	 */
	public static readonly GOST30_GKL2_EF_AF1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_EF_AF1", 112, "GKL2_EF_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im sprachlich-literarisch-künstlerischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL2_EF_AF2
	 */
	public static readonly GOST30_GKL2_EF_AF2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_EF_AF2", 113, "GKL2_EF_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im gesellschaftswissenschaftlichen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL2_EF_AF3
	 */
	public static readonly GOST30_GKL2_EF_AF3: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_EF_AF3", 114, "GKL2_EF_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL2_Q_AF1
	 */
	public static readonly GOST30_GKL2_Q_AF1: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_Q_AF1", 115, "GKL2_Q_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im sprachlich-literarisch-künstlerischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL2_Q_AF2
	 */
	public static readonly GOST30_GKL2_Q_AF2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_Q_AF2", 116, "GKL2_Q_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im gesellschaftswissenschaftlichen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL2_Q_AF3
	 */
	public static readonly GOST30_GKL2_Q_AF3: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL2_Q_AF3", 117, "GKL2_Q_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_INFO
	 */
	public static readonly GOST30_GKL_Q_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_INFO", 118, "GKL_Q_INFO", GostBelegungsfehlerArt.HINWEIS, "Für die Qualifikationsphase sind in der Klausurplanung noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF1_INFO
	 */
	public static readonly GOST30_GKL_Q_AF1_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF1_INFO", 119, "GKL_Q_AF1_INFO", GostBelegungsfehlerArt.HINWEIS, "Für die Qualifikationsphase sind in der Klausurplanung im sprachlich-literarisch-künstlerischen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF2_INFO
	 */
	public static readonly GOST30_GKL_Q_AF2_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF2_INFO", 120, "GKL_Q_AF2_INFO", GostBelegungsfehlerArt.HINWEIS, "Für die Qualifikationsphase sind in der Klausurplanung im gesellschaftswissenschaftlichen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF3_INFO
	 */
	public static readonly GOST30_GKL_Q_AF3_INFO: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF3_INFO", 121, "GKL_Q_AF3_INFO", GostBelegungsfehlerArt.HINWEIS, "Für die Qualifikationsphase sind in der Klausurplanung im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF1_INFO_2
	 */
	public static readonly GOST30_GKL_Q_AF1_INFO_2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF1_INFO_2", 122, "GKL_Q_AF1_INFO_2", GostBelegungsfehlerArt.HINWEIS, "Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF2_INFO_2
	 */
	public static readonly GOST30_GKL_Q_AF2_INFO_2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF2_INFO_2", 123, "GKL_Q_AF2_INFO_2", GostBelegungsfehlerArt.HINWEIS, "Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des gesellschaftswissenschaftlichen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt GKL_Q_AF3_INFO_2
	 */
	public static readonly GOST30_GKL_Q_AF3_INFO_2: GostBelegungsfehler = new GostBelegungsfehler("GOST30_GKL_Q_AF3_INFO_2", 124, "GKL_Q_AF3_INFO_2", GostBelegungsfehlerArt.HINWEIS, "Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.", null);

	/**
	 * BelegungsfehlerArt ABI_10: Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.
	 */
	public static readonly ABI_10: GostBelegungsfehler = new GostBelegungsfehler("ABI_10", 125, "ABI_10", GostBelegungsfehlerArt.BELEGUNG, "Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.", null);

	/**
	 * BelegungsfehlerArt ABI_11
	 */
	public static readonly ABI_11: GostBelegungsfehler = new GostBelegungsfehler("ABI_11", 126, "ABI_11", GostBelegungsfehlerArt.BELEGUNG, "Religionslehre und Sport dürfen nicht gleichzeitig Abiturfächer sein.", null);

	/**
	 * BelegungsfehlerArt ABI_12
	 */
	public static readonly ABI_12: GostBelegungsfehler = new GostBelegungsfehler("ABI_12", 127, "ABI_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In Q2.2 muss das 3. Abiturfach schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt 	ABI_13
	 */
	public static readonly ABI_13: GostBelegungsfehler = new GostBelegungsfehler("ABI_13", 128, "ABI_13", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In Q2.2 muss das 4. Abiturfach mündlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_15
	 */
	public static readonly ABI_15: GostBelegungsfehler = new GostBelegungsfehler("ABI_15", 129, "ABI_15", GostBelegungsfehlerArt.BELEGUNG, "Sport kann nur als 2. oder als 4. Abiturfach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_16
	 */
	public static readonly ABI_16: GostBelegungsfehler = new GostBelegungsfehler("ABI_16", 130, "ABI_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Fächer, die keine Abiturfächer sind, müssen in Q2.2 mündlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_17
	 */
	public static readonly ABI_17: GostBelegungsfehler = new GostBelegungsfehler("ABI_17", 131, "ABI_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Das 3. Abiturfach muss von Q1.1 bis Q2.2 schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt
	 */
	public static readonly ABI_18: GostBelegungsfehler = new GostBelegungsfehler("ABI_18", 132, "ABI_18", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Das 4. Abiturfach muss von Q1.1 bis Q2.1 schriftlich belegt sein.", null);

	/**
	 * BelegungsfehlerArt ABI_19: Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden.
	 */
	public static readonly ABI_19: GostBelegungsfehler = new GostBelegungsfehler("ABI_19", 133, "ABI_19", GostBelegungsfehlerArt.BELEGUNG, "Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden.", null);

	/**
	 * BelegungsfehlerArt ABI_21: Es kann nur ein Fach 1. Abiturfach sein.
	 */
	public static readonly ABI_21: GostBelegungsfehler = new GostBelegungsfehler("ABI_21", 134, "ABI_21", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 1. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_22: Es kann nur ein Fach 2. Abiturfach sein.
	 */
	public static readonly ABI_22: GostBelegungsfehler = new GostBelegungsfehler("ABI_22", 135, "ABI_22", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 2. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_23: Es kann nur ein Fach 3. Abiturfach sein.
	 */
	public static readonly ABI_23: GostBelegungsfehler = new GostBelegungsfehler("ABI_23", 136, "ABI_23", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 3. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_24: Es kann nur ein Fach 4. Abiturfach sein.
	 */
	public static readonly ABI_24: GostBelegungsfehler = new GostBelegungsfehler("ABI_24", 137, "ABI_24", GostBelegungsfehlerArt.BELEGUNG, "Es kann nur ein Fach 4. Abiturfach sein.", null);

	/**
	 * BelegungsfehlerArt ABI_18: In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.
	 *   <br>In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt.
	 */
	public static readonly ANZ_10: GostBelegungsfehler = new GostBelegungsfehler("ANZ_10", 138, "ANZ_10", GostBelegungsfehlerArt.BELEGUNG, "In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.", "In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt.");

	/**
	 * BelegungsfehlerArt ANZ_11_INFO
	 */
	public static readonly ANZ_11_INFO: GostBelegungsfehler = new GostBelegungsfehler("ANZ_11_INFO", 139, "ANZ_11_INFO", GostBelegungsfehlerArt.HINWEIS, "Die Stundenbandbreite sollte pro Halbjahr 32 bis 36 Stunden betragen, um eine gleichmäßige Stundenbelastung zu gewährleisten.", "Die Gesamtstundenzahl sollte 32 bis 36 Stunden betragen, um eine gleichmäßige Stundenbelastung in der Oberstufe zu gewährleisten.");

	/**
	 * BelegungsfehlerArt ANZ_12
	 */
	public static readonly ANZ_12: GostBelegungsfehler = new GostBelegungsfehler("ANZ_12", 140, "ANZ_12", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase müssen mindestens 38 anrechenbare Kurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt ANZ_13
	 */
	public static readonly ANZ_13: GostBelegungsfehler = new GostBelegungsfehler("ANZ_13", 141, "ANZ_13", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase müssen mindestens 32 anrechenbare Kurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt ANZ_20_INFO
	 */
	public static readonly ANZ_20_INFO: GostBelegungsfehler = new GostBelegungsfehler("ANZ_20_INFO", 142, "ANZ_20_INFO", GostBelegungsfehlerArt.HINWEIS, "In der Qualifikationsphase sind nur maximal zwei Kurse in einem Ersatzfach des literarisch-künstlerischen Fachbereichs anrechenbar.", null);

	/**
	 * BelegungsfehlerArt ANZ_21_INFO
	 */
	public static readonly ANZ_21_INFO: GostBelegungsfehler = new GostBelegungsfehler("ANZ_21_INFO", 143, "ANZ_21_INFO", GostBelegungsfehlerArt.HINWEIS, "Bei der Wahl eines Musik-Leistungskurse sind vokal- und instrumentalpraktische Kurse nicht in der Qualifikationsphase nicht anrechenbar.", null);

	/**
	 * BelegungsfehlerArt ANZ_22_INFO
	 */
	public static readonly ANZ_22_INFO: GostBelegungsfehler = new GostBelegungsfehler("ANZ_22_INFO", 144, "ANZ_22_INFO", GostBelegungsfehlerArt.HINWEIS, "Bei der Wahl eines Musik-Grundkurses als Abiturfach sind maximal 6 Kurse Musik-Kurse (Musik, vokal- oder instrumentalpraktischer Grundkurs) in der Qualifikationsphase anrechenbar.", null);

	/**
	 * BelegungsfehlerArt ANZ_23_INFO
	 */
	public static readonly ANZ_23_INFO: GostBelegungsfehler = new GostBelegungsfehler("ANZ_23_INFO", 145, "ANZ_23_INFO", GostBelegungsfehlerArt.HINWEIS, "In der Qualifikationsphase sind, wenn Musik nicht als Abiturfach gewählt wird, maximal 5 Kurse Musik-Kurse (Musik, vokal- oder instrumentalpraktischer Grundkurs) anrechenbar.", null);

	/**
	 * BelegungsfehlerArt BIL_4_INFO
	 */
	public static readonly BIL_4_INFO: GostBelegungsfehler = new GostBelegungsfehler("BIL_4_INFO", 146, "BIL_4_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Soll ein bilinguales Sachfach zum Sprachenschwerpunkt beitragen, so muss es schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt BIL_10
	 */
	public static readonly BIL_10: GostBelegungsfehler = new GostBelegungsfehler("BIL_10", 147, "BIL_10", GostBelegungsfehlerArt.BELEGUNG, "Im bilingualen Bildungsgang muss die bilinguale Fremdsprache in EF.1 und EF.2 schriftlich und in Q1.1 bis Q2.2 als Leistungskurs belegt werden.", "Im bilingualen Bildungsgang muss die bilinguale Fremdsprache schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt BIL_11_INFO
	 */
	public static readonly BIL_11_INFO: GostBelegungsfehler = new GostBelegungsfehler("BIL_11_INFO", 148, "BIL_11_INFO", GostBelegungsfehlerArt.HINWEIS, "Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt.", "Im bilingualen Bildungsgang sollten zwei bilinguale Sachfächer belegt werden.");

	/**
	 * BelegungsfehlerArt BIL_12
	 */
	public static readonly BIL_12: GostBelegungsfehler = new GostBelegungsfehler("BIL_12", 149, "BIL_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Im bilingualen Bildungsgang muss ein bilinguales Sachfach durchgehend von Q1.1 bis Q2.1 schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt BIL_13
	 */
	public static readonly BIL_13: GostBelegungsfehler = new GostBelegungsfehler("BIL_13", 150, "BIL_13", GostBelegungsfehlerArt.BELEGUNG, "Ein bilinguales Sachfach muss unter den Abiturfächern sein.", null);

	/**
	 * BelegungsfehlerArt BIL_14
	 */
	public static readonly BIL_14: GostBelegungsfehler = new GostBelegungsfehler("BIL_14", 151, "BIL_14", GostBelegungsfehlerArt.BELEGUNG, "Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.", "Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.");

	/**
	 * BelegungsfehlerArt BIL_15
	 */
	public static readonly BIL_15: GostBelegungsfehler = new GostBelegungsfehler("BIL_15", 152, "BIL_15", GostBelegungsfehlerArt.BELEGUNG, "Im bilingualen Bildungsgang muss in EF.1 und EF.2 mindestens ein bilinguales Sachfach belegt werden.", "Im bilingualen Bildungsgang muss mindestens ein bilinguales Sachfach belegt werden.");

	/**
	 * BelegungsfehlerArt D_10
	 */
	public static readonly D_10: GostBelegungsfehler = new GostBelegungsfehler("D_10", 153, "D_10", GostBelegungsfehlerArt.BELEGUNG, "Deutsch muss von EF.1 bis Q2.2 belegt werden.", "Deutsch muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt D_11
	 */
	public static readonly D_11: GostBelegungsfehler = new GostBelegungsfehler("D_11", 154, "D_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Deutsch muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.", "Deutsch muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt E1BEL_10
	 */
	public static readonly E1BEL_10: GostBelegungsfehler = new GostBelegungsfehler("E1BEL_10", 155, "E1BEL_10", GostBelegungsfehlerArt.BELEGUNG, "Bis auf Literatur, vokal- und instrumentalpraktische Kurse, Zusatzkurse, Vertiefungsfächer und Projektkurse können keine Fächer hinzugewählt werden, die nicht schon ab EF.1 belegt wurden.", null);

	/**
	 * BelegungsfehlerArt FS_10
	 */
	public static readonly FS_10: GostBelegungsfehler = new GostBelegungsfehler("FS_10", 156, "FS_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 durchgehend belegt werden. Handelt es sich hierbei um eine neu einsetzende Fremdsprache, so muss zusätzlich mindestens eine aus der SI fortgeführte Fremdsprache von EF.1 bis EF.2 belegt werden.", "Da die gewählte Fremdsprache in der Oberstufe nicht durchgehend angeboten wird, muss entweder zusätzliche eine neu einsetzende Fremdsprache, oder eine andere in der Sekundarstufe I begonnene Fremdsprache belegt werden.");

	/**
	 * BelegungsfehlerArt FS_11
	 */
	public static readonly FS_11: GostBelegungsfehler = new GostBelegungsfehler("FS_11", 157, "FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine durchgehend belegte Fremdsprache muss von EF.1 bis Q2.1 schriftlich belegt sein.", "Mindestens eine Fremdsprache muss in EF.1 schriftlich belegt werden. Die zu wählende Fremdsprache muss durchgehend angeboten werden.");

	/**
	 * BelegungsfehlerArt FS_12
	 */
	public static readonly FS_12: GostBelegungsfehler = new GostBelegungsfehler("FS_12", 158, "FS_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 müssen alle gewählten Fremdsprachenfächer schriftlich belegt werden.", "In EF.1 müssen alle belegten Fremdsprachen schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_13
	 */
	public static readonly FS_13: GostBelegungsfehler = new GostBelegungsfehler("FS_13", 159, "FS_13", GostBelegungsfehlerArt.BELEGUNG, "Bei unvollendeter 2. Fremdsprache, muss die in der Sekundarstufe 1 begonnene 2. Fremdsprache in EF schriftlich oder eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.", "Wurde die 2. Fremdsprache erst ab Klasse 8 erlernt, muss die in der Sekundarstufe 1 begonnene 2. Fremdsprache oder eine neu einsetzende Fremdsprache schriftlich in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt FS_14
	 */
	public static readonly FS_14: GostBelegungsfehler = new GostBelegungsfehler("FS_14", 160, "FS_14", GostBelegungsfehlerArt.BELEGUNG, "Bei fehlender 2. Fremdsprache muss eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.", "Wurde bisher keine 2. Fremdsprache erlernt, muss eine neu einsetzende Fremdsprache in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_15
	 */
	public static readonly FS_15: GostBelegungsfehler = new GostBelegungsfehler("FS_15", 161, "FS_15", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Kurse in neu einsetzenden Fremdsprachen müssen schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt FS_16
	 */
	public static readonly FS_16: GostBelegungsfehler = new GostBelegungsfehler("FS_16", 162, "FS_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine fortgeführte Fremdsprache muss in EF.1 und EF.2 schriftlich belegt werden.", "Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_17
	 */
	public static readonly FS_17: GostBelegungsfehler = new GostBelegungsfehler("FS_17", 163, "FS_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Neu einsetzende Fremdsprachen dürfen nicht als Leistungskurs belegt werden.", null);

	/**
	 * BelegungsfehlerArt FS_18
	 */
	public static readonly FS_18: GostBelegungsfehler = new GostBelegungsfehler("FS_18", 164, "FS_18", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 belegt werden.", "Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt FS_19_INFO
	 */
	public static readonly FS_19_INFO: GostBelegungsfehler = new GostBelegungsfehler("FS_19_INFO", 165, "FS_19_INFO", GostBelegungsfehlerArt.HINWEIS, "Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.", "Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.");

	/**
	 * BelegungsfehlerArt FS_20
	 */
	public static readonly FS_20: GostBelegungsfehler = new GostBelegungsfehler("FS_20", 166, "FS_20", GostBelegungsfehlerArt.BELEGUNG, "Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.", "Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.");

	/**
	 * BelegungsfehlerArt FS_21
	 */
	public static readonly FS_21: GostBelegungsfehler = new GostBelegungsfehler("FS_21", 167, "FS_21", GostBelegungsfehlerArt.BELEGUNG, "Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.", "Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.");

	/**
	 * BelegungsfehlerArt FS_22_INFO
	 */
	public static readonly FS_22_INFO: GostBelegungsfehler = new GostBelegungsfehler("FS_22_INFO", 168, "FS_22_INFO", GostBelegungsfehlerArt.HINWEIS, "Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.", "Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.");

	/**
	 * BelegungsfehlerArt FS_23
	 */
	public static readonly FS_23: GostBelegungsfehler = new GostBelegungsfehler("FS_23", 169, "FS_23", GostBelegungsfehlerArt.BELEGUNG, "Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.", "Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.");

	/**
	 * BelegungsfehlerArt FS_24
	 */
	public static readonly FS_24: GostBelegungsfehler = new GostBelegungsfehler("FS_24", 170, "FS_24", GostBelegungsfehlerArt.BELEGUNG, "Ist die Bedingungen für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.", "Ist die Bedingungen für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.");

	/**
	 * BelegungsfehlerArt FS_25
	 */
	public static readonly FS_25: GostBelegungsfehler = new GostBelegungsfehler("FS_25", 171, "FS_25", GostBelegungsfehlerArt.BELEGUNG, "Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.", "Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.");

	/**
	 * BelegungsfehlerArt
	 */
	public static readonly GE_1_INFO: GostBelegungsfehler = new GostBelegungsfehler("GE_1_INFO", 172, "GE_1_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Wird Geschichte nicht in EF.1 belegt, so muss Geschichte in der Qualifikationsphase als Zusatzkurs gewählt werden.");

	/**
	 * BelegungsfehlerArt GE_1_INFO
	 */
	public static readonly GE_10: GostBelegungsfehler = new GostBelegungsfehler("GE_10", 173, "GE_10", GostBelegungsfehlerArt.BELEGUNG, "Geschichte muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs (in der Regel von Q2.1 bis Q2.2) belegt werden.", null);

	/**
	 * BelegungsfehlerArt GKS_10
	 */
	public static readonly GKS_10: GostBelegungsfehler = new GostBelegungsfehler("GKS_10", 174, "GKS_10", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase sind pro Halbjahr mindestens 7 Fächer in Grundkursen zu wählen.", null);

	/**
	 * BelegungsfehlerArt GKS_11
	 */
	public static readonly GKS_11: GostBelegungsfehler = new GostBelegungsfehler("GKS_11", 175, "GKS_11", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase sind pro Halbjahr mindestens 6 Fächer in Grundkursen zu wählen.", null);

	/**
	 * BelegungsfehlerArt GW_10
	 */
	public static readonly GW_10: GostBelegungsfehler = new GostBelegungsfehler("GW_10", 176, "GW_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine Gesellschaftswissenschaft muss von Q1.1 bis Q2.2 durchgehend belegt werden.", "Mindestens eine Gesellschaftswissenschaft muss in EF.1 belegt werden und durchgängig belegbar sein.");

	/**
	 * BelegungsfehlerArt GW_11
	 */
	public static readonly GW_11: GostBelegungsfehler = new GostBelegungsfehler("GW_11", 177, "GW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 muss mindestens eine Gesellschaftswissenschaft schriftlich belegt sein.", "Mindestens eine Gesellschaftswissenschaft muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt GW_12
	 */
	public static readonly GW_12: GostBelegungsfehler = new GostBelegungsfehler("GW_12", 178, "GW_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mindestens eine Gesellschaftswissenschaft oder Religionslehre muss von Q1.1 bis wenigstens Q2.1 schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt IGF_10
	 */
	public static readonly IGF_10: GostBelegungsfehler = new GostBelegungsfehler("IGF_10", 179, "IGF_10", GostBelegungsfehlerArt.BELEGUNG, "Inhaltsgleiche Fächer und Projektkurse dürfen in jedem Halbjahr nur einmal belegt werden.", "Inhaltsgleiche Fächer dürfen nur einmal belegt werden.");

	/**
	 * BelegungsfehlerArt KU_MU_10
	 */
	public static readonly KU_MU_10: GostBelegungsfehler = new GostBelegungsfehler("KU_MU_10", 180, "KU_MU_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eines der Fächer Kunst oder Musik muss von EF.1 bis wenigstens Q1.2 durchgehend belegt werden. In der Qualifikationsphase kann auch alternativ Literatur, ein vokalpraktisches oder ein instrumentalpraktisches Fach mit zwei Kursen belegt werden.", "Mindestens eines der Fächer Kunst oder Musik muss in EF.1 belegt werden");

	/**
	 * BelegungsfehlerArt L_10_INFO
	 */
	public static readonly L_10_INFO: GostBelegungsfehler = new GostBelegungsfehler("L_10_INFO", 181, "L_10_INFO", GostBelegungsfehlerArt.HINWEIS, "Um das Latinum zu erlangen muss Latein in EF.1 und EF.2 belegt werden.", "Um das Latinum zu erlangen muss Latein in EF.1 schriftlich fortgeführt werden.");

	/**
	 * BelegungsfehlerArt L_11_INFO
	 */
	public static readonly L_11_INFO: GostBelegungsfehler = new GostBelegungsfehler("L_11_INFO", 182, "L_11_INFO", GostBelegungsfehlerArt.HINWEIS, "Um das Latinum zu erlangen muss Latein mindestens bis Q1.2, je nach Stundenvolumen sogar bis Q2.2 belegt werden.", null);

	/**
	 * BelegungsfehlerArt L_12_INFO
	 */
	public static readonly L_12_INFO: GostBelegungsfehler = new GostBelegungsfehler("L_12_INFO", 183, "L_12_INFO", GostBelegungsfehlerArt.HINWEIS, "Um das Latinum zu erlangen muss Latein mindestens bis EF.2, je nach Beginn und Stundenvolumen sogar bis Q2.2 belegt werden.", null);

	/**
	 * BelegungsfehlerArt LI_IV_10
	 */
	public static readonly LI_IV_10: GostBelegungsfehler = new GostBelegungsfehler("LI_IV_10", 184, "LI_IV_10", GostBelegungsfehlerArt.BELEGUNG, "Die Fächer Literatur, instrumentalpraktischer bzw. vokalpraktischer Grundkurs dürfen maximal in zwei aufeinanderfolgenden Halbjahren in der Qualifikationsphase belegt werden.", null);

	/**
	 * BelegungsfehlerArt LI_IV_11
	 */
	public static readonly LI_IV_11: GostBelegungsfehler = new GostBelegungsfehler("LI_IV_11", 185, "LI_IV_11", GostBelegungsfehlerArt.BELEGUNG, "Es darf nur eins der Fächer Literatur, IP oder VP belegt werden. (Schulen mit genehmigtem musisch-künstlerischem Schwerpunkt müssen betroffene Schüler in SchILD-NRW manuell zulassen).", null);

	/**
	 * BelegungsfehlerArt LK_10
	 */
	public static readonly LK_10: GostBelegungsfehler = new GostBelegungsfehler("LK_10", 186, "LK_10", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase müssen zwei Fächer durchgehend in Leistungskursen belegt werden.", null);

	/**
	 * BelegungsfehlerArt LK_11
	 */
	public static readonly LK_11: GostBelegungsfehler = new GostBelegungsfehler("LK_11", 187, "LK_11", GostBelegungsfehlerArt.BELEGUNG, "Es dürfen nicht mehr als zwei Fächer als Leistungskurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt LK1_10
	 */
	public static readonly LK1_10: GostBelegungsfehler = new GostBelegungsfehler("LK1_10", 188, "LK1_10", GostBelegungsfehlerArt.BELEGUNG, "Erstes Abiturfach nicht eindeutig identifizierbar.", null);

	/**
	 * BelegungsfehlerArt LK1_11
	 */
	public static readonly LK1_11: GostBelegungsfehler = new GostBelegungsfehler("LK1_11", 189, "LK1_11", GostBelegungsfehlerArt.BELEGUNG, "Das erste Leistungskursfach muss eine fortgeführte Fremdsprache, Mathematik, eine klassische Naturwissenschaft oder Deutsch sein.", null);

	/**
	 * BelegungsfehlerArt LK1_12
	 */
	public static readonly LK1_12: GostBelegungsfehler = new GostBelegungsfehler("LK1_12", 190, "LK1_12", GostBelegungsfehlerArt.BELEGUNG, "Ist Deutsch erstes Leistungskursfach, muss Mathematik oder eine Fremdsprache unter den vier Abiturfächern sein.", null);

	/**
	 * BelegungsfehlerArt LK1_13
	 */
	public static readonly LK1_13: GostBelegungsfehler = new GostBelegungsfehler("LK1_13", 191, "LK1_13", GostBelegungsfehlerArt.BELEGUNG, "Die Abiturfächer müssen alle drei Aufgabenfelder abdecken. Insgesamt sind vier Abiturfächer zu belegen.", null);

	/**
	 * BelegungsfehlerArt M_10
	 */
	public static readonly M_10: GostBelegungsfehler = new GostBelegungsfehler("M_10", 192, "M_10", GostBelegungsfehlerArt.BELEGUNG, "Mathematik muss von EF.1 bis Q2.2 belegt werden.", "Mathematik muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt M_11
	 */
	public static readonly M_11: GostBelegungsfehler = new GostBelegungsfehler("M_11", 193, "M_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Mathematik muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.", "Mathematik muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_10
	 */
	public static readonly NW_10: GostBelegungsfehler = new GostBelegungsfehler("NW_10", 194, "NW_10", GostBelegungsfehlerArt.BELEGUNG, "Mindestens eine klassische Naturwissenschaft (Physik, Biologie, Chemie) muss durchgehend von Q1.1 bis Q2.2 belegt werden.", "Mindestens eines der Fächer Physik, Chemie oder Biologie muss in EF.1 belegt werden und durchgängig belegbar sein.");

	/**
	 * BelegungsfehlerArt NW_11
	 */
	public static readonly NW_11: GostBelegungsfehler = new GostBelegungsfehler("NW_11", 195, "NW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "In EF.1 und EF.2 muss mindestens eine klassische Naturwissenschaft (Physik, Biologie, Chemie) schriftlich belegt sein.", "Mindestens eines der Fächer Physik, Chemie oder Biologie muss in EF.1 schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_FS_10
	 */
	public static readonly NW_FS_10: GostBelegungsfehler = new GostBelegungsfehler("NW_FS_10", 196, "NW_FS_10", GostBelegungsfehlerArt.BELEGUNG, "Von EF.1 bis Q2.2 müssen entweder zwei Naturwissenschaften oder zwei Fremdsprachen durchgehend gewählt werden. Hierbei sind eine Naturwissenschaft oder zwei Fremdsprachen schriftlich zu belegen. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.", "In EF.1 müssen entweder zwei Naturwissenschaften oder zwei Fremdsprachen belegt werden. Hierbei sind eine Naturwissenschaft oder zwei Fremdsprachen schriftlich zu belegen. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.");

	/**
	 * BelegungsfehlerArt NW_FS_11
	 */
	public static readonly NW_FS_11: GostBelegungsfehler = new GostBelegungsfehler("NW_FS_11", 197, "NW_FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT, "Zwei Fremdsprachen oder eines von mindestens zwei naturwissenschaftlichen Fächern muss von Q1.1 bis wenigstens Q2.1 schriftlich belegt werden.", null);

	/**
	 * BelegungsfehlerArt NW_FS_12_INFO
	 */
	public static readonly NW_FS_12_INFO: GostBelegungsfehler = new GostBelegungsfehler("NW_FS_12_INFO", 198, "NW_FS_12_INFO", GostBelegungsfehlerArt.HINWEIS, "Da von EF.1 bis Q2.2 weniger als zwei naturwissenschaftliche Fächer durchgehend belegt wurden, oder kein naturwissenschaftliches Fach schriftlich belegt wurde, liegt ausschließlich ein Sprachenschwerpunkt vor.", "Da in EF.1 weniger als zwei Naturwissenschaften belegt, oder keine schriftlich belegt wurden, müssen zwei Fremdsprachen bis Q2.2 durchgehend schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt NW_FS_13_INFO
	 */
	public static readonly NW_FS_13_INFO: GostBelegungsfehler = new GostBelegungsfehler("NW_FS_13_INFO", 199, "NW_FS_13_INFO", GostBelegungsfehlerArt.HINWEIS, "Da von EF.1 bis Q2.2 weniger als zwei Fremdsprachen schriftlich belegt wurden, liegt ausschließlich ein naturwissenschaftlicher Schwerpunkt vor.", "Da in EF.1 weniger als zwei Fremdsprachen schriftlich belegt wurden, müssen zwei Naturwissenschaften bis Q2.2 belegt, davon mindestens eine schriftlich belegt werden.");

	/**
	 * BelegungsfehlerArt PF_10
	 */
	public static readonly PF_10: GostBelegungsfehler = new GostBelegungsfehler("PF_10", 200, "PF_10", GostBelegungsfehlerArt.BELEGUNG, "In der Einführungsphase können keine Projektkurse belegt werden.", "In EF.1 können keine Projektkurse belegt werden.");

	/**
	 * BelegungsfehlerArt PF_11
	 */
	public static readonly PF_11: GostBelegungsfehler = new GostBelegungsfehler("PF_11", 201, "PF_11", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase kann maximal ein Projektkurs belegt werden.", null);

	/**
	 * BelegungsfehlerArt PF_12
	 */
	public static readonly PF_12: GostBelegungsfehler = new GostBelegungsfehler("PF_12", 202, "PF_12", GostBelegungsfehlerArt.BELEGUNG, "Projektkurse können nur dann belegt werden, wenn gleichzeitig oder maximal zwei Halbjahre vorher auch das Leitfach im gleichem Umfang belegt wurde.", null);

	/**
	 * BelegungsfehlerArt PF_13
	 */
	public static readonly PF_13: GostBelegungsfehler = new GostBelegungsfehler("PF_13", 203, "PF_13", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur belegt werden, wenn in der Qualifikationsphase zeitgleich oder vorab auch sein Leitfach zwei Halbjahre lang belegt wurde.", null);

	/**
	 * BelegungsfehlerArt PF_14
	 */
	public static readonly PF_14: GostBelegungsfehler = new GostBelegungsfehler("PF_14", 204, "PF_14", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase kann maximal ein Projektkurs in zwei aufeinanderfolgenden Halbjahren belegt werden.", null);

	/**
	 * BelegungsfehlerArt PF_15
	 */
	public static readonly PF_15: GostBelegungsfehler = new GostBelegungsfehler("PF_15", 205, "PF_15", GostBelegungsfehlerArt.BELEGUNG, "Es existiert kein Projektkurs, der als besondere Lernleistung eingebracht werden kann.", null);

	/**
	 * BelegungsfehlerArt PF_16_INFO
	 */
	public static readonly PF_16_INFO: GostBelegungsfehler = new GostBelegungsfehler("PF_16_INFO", 206, "PF_16_INFO", GostBelegungsfehlerArt.HINWEIS, "Wird der Projektkurs als besondere Lernleistung in das Abitur eingebracht, so zählt er nicht mehr zu den einbringungsfähigen Kursen in Block I.", null);

	/**
	 * BelegungsfehlerArt PF_17_INFO
	 */
	public static readonly PF_17_INFO: GostBelegungsfehler = new GostBelegungsfehler("PF_17_INFO", 207, "PF_17_INFO", GostBelegungsfehlerArt.HINWEIS, "Ein Projektkurs soll nur im Ausnahmefall abgewählt werden. Bei einem abgewählten Projektkurs werden lediglich die Wochenstunden auf die Laufbahn angerechnet.", null);

	/**
	 * BelegungsfehlerArt PF_18
	 */
	public static readonly PF_18: GostBelegungsfehler = new GostBelegungsfehler("PF_18", 208, "PF_18", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nicht in der Q2.2 beginnen.", null);

	/**
	 * BelegungsfehlerArt PF_19
	 */
	public static readonly PF_19: GostBelegungsfehler = new GostBelegungsfehler("PF_19", 209, "PF_19", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann als Leitfach kein anderes Projektkursfach, ein Vertiefungskursfach oder ein Ersatzfach aus dem literarisch künstlerischen Bereich haben.", null);

	/**
	 * BelegungsfehlerArt PF_25
	 */
	public static readonly PF_25: GostBelegungsfehler = new GostBelegungsfehler("PF_25", 210, "PF_25", GostBelegungsfehlerArt.BELEGUNG, "Ein Projektkurs kann nur belegt werden, wenn sein Leitfach ein gültiges Fach in der gymnasialen Oberstufe ist.", null);

	/**
	 * BelegungsfehlerArt RE_10
	 */
	public static readonly RE_10: GostBelegungsfehler = new GostBelegungsfehler("RE_10", 211, "RE_10", GostBelegungsfehlerArt.BELEGUNG, "Religionslehre muss wenigstens von EF.1-Q1.2 durchgehend belegt werden. Als Ersatz kann Philosophie dienen, sofern Philosophie nicht die einzige von EF.1 bis Q2.2 durchgehend belegte Gesellschaftswissenschaft ist. In diesem Fall muss ein weiteres Fach der Gesellschaftswissenschaften als Religionsersatz dienen.", "Ein Religionskurs muss in EF.1 belegt werden. Als Ersatz kann Philosophie belegt werden, sofern eine weitere Gesellschaftswissenschaft bis zum Abitur belegt wird.");

	/**
	 * BelegungsfehlerArt RE_11
	 */
	public static readonly RE_11: GostBelegungsfehler = new GostBelegungsfehler("RE_11", 212, "RE_11", GostBelegungsfehlerArt.BELEGUNG, "Philosophie darf nicht die einzige durchgehend von Q1.1 bis Q2.2 belegte Geisteswissenschaft sein.", null);

	/**
	 * BelegungsfehlerArt SP_10
	 */
	public static readonly SP_10: GostBelegungsfehler = new GostBelegungsfehler("SP_10", 213, "SP_10", GostBelegungsfehlerArt.BELEGUNG, "Sport muss von EF.1 bis Q2.2 belegt werden.", "Sport muss in EF.1 belegt werden.");

	/**
	 * BelegungsfehlerArt STD_10
	 */
	public static readonly STD_10: GostBelegungsfehler = new GostBelegungsfehler("STD_10", 214, "STD_10", GostBelegungsfehlerArt.BELEGUNG, "Der Pflichtunterricht darf 102 Stunden nicht unterschreiten.", null);

	/**
	 * BelegungsfehlerArt STD_11_INFO
	 */
	public static readonly STD_11_INFO: GostBelegungsfehler = new GostBelegungsfehler("STD_11_INFO", 215, "STD_11_INFO", GostBelegungsfehlerArt.HINWEIS, "Der Pflichtunterricht darf nur in begründeten Ausnahmefällen 102 Stunden unterschreiten.", null);

	/**
	 * BelegungsfehlerArt SW_1_INFO
	 */
	public static readonly SW_1_INFO: GostBelegungsfehler = new GostBelegungsfehler("SW_1_INFO", 216, "SW_1_INFO", GostBelegungsfehlerArt.HINWEIS, "Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!", "Wird Sozialwissenschaften nicht in EF.1 belegt, so muss Sozialwissenschaften in der Qualifikationsphase als Zusatzkurs gewählt werden.");

	/**
	 * BelegungsfehlerArt SW_10
	 */
	public static readonly SW_10: GostBelegungsfehler = new GostBelegungsfehler("SW_10", 217, "SW_10", GostBelegungsfehlerArt.BELEGUNG, "Sozialwissenschaften muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs (in der Regel von Q2.1 bis Q2.2) belegt werden.", null);

	/**
	 * BelegungsfehlerArt VF_10
	 */
	public static readonly VF_10: GostBelegungsfehler = new GostBelegungsfehler("VF_10", 218, "VF_10", GostBelegungsfehlerArt.BELEGUNG, "In der Einführungsphase können maximal vier Vertiefungskurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt VF_11
	 */
	public static readonly VF_11: GostBelegungsfehler = new GostBelegungsfehler("VF_11", 219, "VF_11", GostBelegungsfehlerArt.BELEGUNG, "In der Qualifikationsphase können maximal zwei Vertiefungskurse belegt werden.", null);

	/**
	 * BelegungsfehlerArt WST_10
	 */
	public static readonly WST_10: GostBelegungsfehler = new GostBelegungsfehler("WST_10", 220, "WST_10", GostBelegungsfehlerArt.BELEGUNG, "Die Summe der durchschnittlichen Jahreskursstunden von EF.1 bis Q2.2 darf 100 nicht unterschreiten.", null);

	/**
	 * BelegungsfehlerArt WST_20
	 */
	public static readonly WST_20: GostBelegungsfehler = new GostBelegungsfehler("WST_20", 221, "WST_20", GostBelegungsfehlerArt.BELEGUNG, "Die durchschnittliche Wochenstundenzahl muss in der Einführungsphase mindestens 34 Stunden betragen.", null);

	/**
	 * BelegungsfehlerArt WST_21
	 */
	public static readonly WST_21: GostBelegungsfehler = new GostBelegungsfehler("WST_21", 222, "WST_21", GostBelegungsfehlerArt.BELEGUNG, "Die durchschnittliche Wochenstundenzahl muss in der Qualifikationsphase mindestens 34 Stunden betragen.", null);

	/**
	 * BelegungsfehlerArt ZK_10
	 */
	public static readonly ZK_10: GostBelegungsfehler = new GostBelegungsfehler("ZK_10", 223, "ZK_10", GostBelegungsfehlerArt.BELEGUNG, "Ein Zusatzkurs in Geschichte oder Sozialwissenschaften kann nur angewählt werden, wenn das Fach im vorangegangenen Halbjahr nicht belegt wurde.", null);

	/**
	 * BelegungsfehlerArt ZK_11
	 */
	public static readonly ZK_11: GostBelegungsfehler = new GostBelegungsfehler("ZK_11", 224, "ZK_11", GostBelegungsfehlerArt.BELEGUNG, "Ein Zusatzkurs in Geschichte oder Sozialwissenschaften muss in zwei aufeinanderfolgenden Halbjahren belegt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_12
	 */
	public static readonly ZK_12: GostBelegungsfehler = new GostBelegungsfehler("ZK_12", 225, "ZK_12", GostBelegungsfehlerArt.BELEGUNG, "Zusatzkurse dürfen maximal in zwei aufeinanderfolgenden Halbjahren belegt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_13
	 */
	public static readonly ZK_13: GostBelegungsfehler = new GostBelegungsfehler("ZK_13", 226, "ZK_13", GostBelegungsfehlerArt.BELEGUNG, "Zusatzkurse dürfen nur einmal pro Fach belegt werden und können nicht in einem bilingualen Fach gewählt werden.", null);

	/**
	 * BelegungsfehlerArt ZK_14
	 */
	public static readonly ZK_14: GostBelegungsfehler = new GostBelegungsfehler("ZK_14", 227, "ZK_14", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Zusatzkurse in Geschichte werden in diesem Jahrgang nicht angeboten.", null);

	/**
	 * BelegungsfehlerArt ZK_15
	 */
	public static readonly ZK_15: GostBelegungsfehler = new GostBelegungsfehler("ZK_15", 228, "ZK_15", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Zusatzkurse in Sozialwissenschaften werden in diesem Jahrgang nicht angeboten.", null);

	/**
	 * BelegungsfehlerArt ZK_16
	 */
	public static readonly ZK_16: GostBelegungsfehler = new GostBelegungsfehler("ZK_16", 229, "ZK_16", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Der Beginn des Zusatzkurses in Geschichte entspricht nicht der Einstellung in diesem Jahrgang.", null);

	/**
	 * BelegungsfehlerArt ZK_17
	 */
	public static readonly ZK_17: GostBelegungsfehler = new GostBelegungsfehler("ZK_17", 230, "ZK_17", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Der Beginn des Zusatzkurses in Sozialwissenschaften entspricht nicht der Einstellung in diesem Jahrgang.", null);

	/**
	 * BelegungsfehlerArt ZK_18
	 */
	public static readonly ZK_18: GostBelegungsfehler = new GostBelegungsfehler("ZK_18", 231, "ZK_18", GostBelegungsfehlerArt.BELEGUNG, "Im Anschluss an zwei Zusatzkursbelegungen darf das Fach nicht weiter belegt werden.", null);

	/**
	 * BelegungsfehlerArt KOMBI_1
	 */
	public static readonly KOMBI_1: GostBelegungsfehler = new GostBelegungsfehler("KOMBI_1", 232, "KOMBI_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.", "Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.");

	/**
	 * BelegungsfehlerArt KOMBI_2
	 */
	public static readonly KOMBI_2: GostBelegungsfehler = new GostBelegungsfehler("KOMBI_2", 233, "KOMBI_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.", "Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_0
	 */
	public static readonly WAEHLBARKEIT_0: GostBelegungsfehler = new GostBelegungsfehler("WAEHLBARKEIT_0", 234, "WAEHLBARKEIT_0", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.", "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_1
	 */
	public static readonly WAEHLBARKEIT_1: GostBelegungsfehler = new GostBelegungsfehler("WAEHLBARKEIT_1", 235, "WAEHLBARKEIT_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.", "Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_2
	 */
	public static readonly WAEHLBARKEIT_2: GostBelegungsfehler = new GostBelegungsfehler("WAEHLBARKEIT_2", 236, "WAEHLBARKEIT_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.", "Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.");

	/**
	 * BelegungsfehlerArt WAEHLBARKEIT_3
	 */
	public static readonly WAEHLBARKEIT_3: GostBelegungsfehler = new GostBelegungsfehler("WAEHLBARKEIT_3", 237, "WAEHLBARKEIT_3", GostBelegungsfehlerArt.SCHULSPEZIFISCH, "Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.", "Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.");

	/**
	 * Der eindeutige Code des Belegungsfehlers
	 */
	public readonly code: string;

	/**
	 * Die Art des Fehlers
	 */
	public readonly art: GostBelegungsfehlerArt;

	/**
	 * Der Text des Fehlers, der bei einer Gesamtprüfung ausgegeben wird
	 */
	public readonly textGESAMT: string;

	/**
	 * Der alternative Text, der bei der eingeschränkten Prüfung für die EF.1 ausgegeben wird
	 */
	public readonly textEF1: string;

	/**
	 * Erstellt einen neuen Belegungsfehler für die Aufzählung (s.o.). Dabei wird ein
	 * Text für die Gesamtprüfung und die EF.1-Prüfung angegeben.
	 *
	 * @param code         der eindeutige Code des Belegungsfehlers
	 * @param art          die Fehlerart (Belegungsfehler, Schriftlichkeit oder Information)
	 * @param textGESAMT   der zugeordnete Text für die Gesamtbelegprüfung oder null
	 * @param textEF1      der zugeordnete Text für die EF.1-Prüfung oder null
	 */
	private constructor(name: string, ordinal: number, code: string, art: GostBelegungsfehlerArt, textGESAMT: string | null, textEF1: string | null) {
		super(name, ordinal);
		GostBelegungsfehler.all_values_by_ordinal.push(this);
		GostBelegungsfehler.all_values_by_name.set(name, this);
		this.code = code;
		this.art = art;
		this.textGESAMT = (textGESAMT !== null) ? textGESAMT : "Programmfehler: Diese Belegungsfehlerart ist für eine Gesamt-Prüfung nicht vorgesehen!";
		this.textEF1 = (textEF1 !== null) ? textEF1 : "Programmfehler: Diese Belegungsfehlerart ist für eine Prüfung eingeschränkt auf die EF.1 nicht vorgesehen!";
	}

	/**
	 * Gibt zurück, ob es sich bei dem Belegungsfehler nur um eine Information
	 * und nicht um einen "echten" Fehler handelt.
	 *
	 * @return true, falls es sich nur um eine Information handelt, sonst false
	 */
	public istInfo(): boolean {
		return (this.art as unknown === GostBelegungsfehlerArt.HINWEIS as unknown);
	}

	/**
	 * Gibt zurück, ob es sich bei dem Belegungsfehler um einen "echten" Fehler handelt
	 * und nicht nur um eine Information.
	 *
	 * @return true, falls es sich um einen "echten" Fehler handelt, sonst false
	 */
	public istFehler(): boolean {
		return (this.art as unknown !== GostBelegungsfehlerArt.HINWEIS as unknown);
	}

	/**
	 * Gibt die Art des Belegungsfehlers zurück.
	 *
	 * @return die Art des Belegungsfehlers
	 */
	public getArt(): GostBelegungsfehlerArt {
		return this.art;
	}

	/**
	 * Gibt je nach angegebenener Belegprüfungsart den zugehörigen Text für den Belegungsfehler
	 * zurück.
	 *
	 * @param pruefArt   die Belegprüfungsart
	 *
	 * @return der zugehörige Text des Belegungsfehlers
	 */
	public getText(pruefArt: GostBelegpruefungsArt): string {
		if (JavaObject.equalsTranspiler(pruefArt, (GostBelegpruefungsArt.EF1))) {
			return this.textEF1;
		}
		return this.textGESAMT;
	}

	public toString(): string {
		return this.code;
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<GostBelegungsfehler> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): GostBelegungsfehler | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gost.GostBelegungsfehler';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.gost.GostBelegungsfehler', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<GostBelegungsfehler>('de.svws_nrw.core.abschluss.gost.GostBelegungsfehler');

}

export function cast_de_svws_nrw_core_abschluss_gost_GostBelegungsfehler(obj: unknown): GostBelegungsfehler {
	return obj as GostBelegungsfehler;
}
