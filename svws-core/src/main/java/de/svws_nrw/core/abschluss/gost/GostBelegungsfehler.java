package de.svws_nrw.core.abschluss.gost;

import jakarta.validation.constraints.NotNull;

/**
 * Diese Aufzählung beinhaltet die Fehlercodes, die bei einer Belegprüfung auftreten können.
 * Die Aufzählungsobjekte enthalten zusätzlich die Textnachrichten für die unterschiedlichen
 * Belegprüfungsarten (EF.1 und GESAMT), die durchgeführt werden könnten.
 */
public enum GostBelegungsfehler {

	// ------------------------------------ APO-GOSt (2027), ab dem Abitur 2030

	/** BelegungsfehlerArt ABI_10: Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. */
	GOST30_ABI_10("ABI_10", GostBelegungsfehlerArt.BELEGUNG,
			"Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.",
			null),

	/** BelegungsfehlerArt ABI_12 */
	GOST30_ABI_12("ABI_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In Q2.2 muss das 3. Abiturfach schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt 	ABI_13 */
	GOST30_ABI_13("ABI_13", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In Q2.2 muss das 4. Abiturfach mündlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_15 */
	GOST30_ABI_15("ABI_15", GostBelegungsfehlerArt.BELEGUNG,
			"Sport kann nur als 2., 4. oder 5. Abiturfach gewählt werden.",
			null),

	/** BelegungsfehlerArt ABI_16 */
	GOST30_ABI_16("ABI_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Fächer, die keine Abiturfächer oder Projektkursfächer sind, müssen in Q2.2 mündlich belegt werden.",
			null),

	/** BelegungsfehlerArt ABI_17 */
	GOST30_ABI_17("ABI_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Das 3. Abiturfach muss von Q1.1 bis Q2.2 schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt  */
	GOST30_ABI_18("ABI_18", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Das 4. Abiturfach muss von Q1.1 bis Q2.1 schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_19 */
	GOST30_ABI_19("ABI_19", GostBelegungsfehlerArt.BELEGUNG,
			"Unter den fünf Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden.",
			null),

	/** BelegungsfehlerArt ABI_21: Es kann nur ein Fach 1. Abiturfach sein. */
	GOST30_ABI_21("ABI_21", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 1. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_22: Es kann nur ein Fach 2. Abiturfach sein. */
	GOST30_ABI_22("ABI_22", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 2. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_23: Es kann nur ein Fach 3. Abiturfach sein. */
	GOST30_ABI_23("ABI_23", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 3. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_24: Es kann nur ein Fach 4. Abiturfach sein. */
	GOST30_ABI_24("ABI_24", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 4. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_25: Es kann nur ein Fach 5. Abiturfach sein. */
	GOST30_ABI_25("ABI_25", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 5. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_26 */
	GOST30_ABI_26("ABI_26", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach in der EF und Q1 belegt wurde.",
			null),

	/** BelegungsfehlerArt ABI_27 */
	GOST30_ABI_27("ABI_27", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach in der Q1 schriftlich belegt wurde.",
			null),

	/** BelegungsfehlerArt ABI_28 */
	GOST30_ABI_28("ABI_28", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, wenn sein Referenzfach nicht bereits als Abiturfach gewählt wurde.",
			null),

	/** BelegungsfehlerArt ABI_29 */
	GOST30_ABI_29("ABI_29", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Das 5. Abiturfach muss als Grundkurs von Q1.1 bis Q2.1 schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_30 */
	GOST30_ABI_30("ABI_30", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In Q2.2 muss das 5. Abiturfach mündlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_31 */
	GOST30_ABI_31("ABI_31", GostBelegungsfehlerArt.BELEGUNG,
			"Das 5. Abiturfach muss von Q1.1 bis Q2.2 als Grundkurs belegt sein.",
			null),


	/** BelegungsfehlerArt ABI_18: In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.
	 *  <br>In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt. */
	GOST30_ANZ_10("ANZ_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.",
			"In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt."),

	/** BelegungsfehlerArt ANZ_12 */
	GOST30_ANZ_12("ANZ_12", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase müssen mindestens 36 in die Gesamtqualifikation einbringbare Kurse belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.",
			null),

	/** BelegungsfehlerArt ANZ_13 */
	GOST30_ANZ_13("ANZ_13", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase sind genau 40 Kurse zu belegen.",
			null),

	/** BelegungsfehlerArt ANZ_20_INFO */
	GOST30_ANZ_20_INFO("ANZ_20_INFO", GostBelegungsfehlerArt.HINWEIS,
			"In der Qualifikationsphase können nur maximal zwei Kurse in dem Ersatzfach Literatur in die Gesamtqualifikation eingebracht werden.",
			null),

	/** BelegungsfehlerArt ANZ_24_INFO */
	GOST30_ANZ_24_INFO("ANZ_24_INFO", GostBelegungsfehlerArt.HINWEIS,
			"In der Qualifikationsphase gewählte Vertiefungskurse zählen zu den 40 zu belegenden Kursen, können aber nicht in die Gesamtqualifikation eingebracht werden.",
			null),

	/** BelegungsfehlerArt BIL_4_INFO */
	GOST30_BIL_4_INFO("BIL_4_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Soll ein bilinguales Sachfach zum Sprachenschwerpunkt beitragen, so muss es schriftlich belegt werden."),

	/** BelegungsfehlerArt BIL_10 */
	GOST30_BIL_10("BIL_10", GostBelegungsfehlerArt.BELEGUNG,
			"Im bilingualen Bildungsgang muss die bilinguale Fremdsprache in EF.1 und EF.2 schriftlich und in Q1.1 bis Q2.2 als Leistungskurs belegt werden.",
			"Im bilingualen Bildungsgang muss die bilinguale Fremdsprache schriftlich belegt werden."),

	/** BelegungsfehlerArt BIL_11 */
	GOST30_BIL_11("BIL_11", GostBelegungsfehlerArt.BELEGUNG,
			"Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt.",
			"Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt."),

	/** BelegungsfehlerArt BIL_12 */
	GOST30_BIL_12("BIL_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Im bilingualen Bildungsgang muss ein bilinguales Sachfach durchgehend von Q1.1 bis Q2.1 schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt BIL_13 */
	GOST30_BIL_13("BIL_13", GostBelegungsfehlerArt.BELEGUNG,
			"Ein bilinguales Sachfach muss unter den Abiturfächern sein.",
			null),

	/** BelegungsfehlerArt BIL_14 */
	GOST30_BIL_14("BIL_14", GostBelegungsfehlerArt.BELEGUNG,
			"Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.",
			"Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde."),

	/** BelegungsfehlerArt BIL_15 */
	GOST30_BIL_15("BIL_15", GostBelegungsfehlerArt.BELEGUNG,
			"Im bilingualen Bildungsgang muss in EF.1 und EF.2 mindestens ein bilinguales Sachfach belegt werden.",
			"Im bilingualen Bildungsgang muss mindestens ein bilinguales Sachfach belegt werden."),

	/** BelegungsfehlerArt D_10 */
	GOST30_D_10("D_10", GostBelegungsfehlerArt.BELEGUNG,
			"Deutsch muss von EF.1 bis Q2.2 belegt werden.",
			"Deutsch muss in EF.1 belegt werden."),

	/** BelegungsfehlerArt D_11 */
	GOST30_D_11("D_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Deutsch muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			"Deutsch muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt E1BEL_10 */
	GOST30_E1BEL_10("E1BEL_10", GostBelegungsfehlerArt.BELEGUNG,
			"Bis auf Literatur, Zusatzkurse, Vertiefungskurse und Projektkurse können keine Fächer hinzugewählt werden, die nicht schon ab EF.1 belegt wurden.",
			null),

	/** BelegungsfehlerArt FS_10 */
	GOST30_FS_10("FS_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 durchgehend belegt werden. Handelt es sich hierbei um eine neu einsetzende Fremdsprache, so muss zusätzlich mindestens eine aus der SI fortgeführte Fremdsprache von EF.1 bis EF.2 belegt werden.",
			"Da die gewählte Fremdsprache in der Oberstufe nicht durchgehend angeboten wird, muss entweder zusätzliche eine neu einsetzende Fremdsprache, oder eine andere in der Sekundarstufe I begonnene Fremdsprache belegt werden."),

	/** BelegungsfehlerArt FS_11 */
	GOST30_FS_11("FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine durchgehend belegte Fremdsprache muss von EF.1 bis Q2.1 schriftlich belegt sein.",
			"Mindestens eine Fremdsprache, welche durchgehend angeboten wird, muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_12 */
	GOST30_FS_12("FS_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 müssen alle gewählten Fremdsprachen schriftlich belegt werden.",
			"In EF.1 müssen alle belegten Fremdsprachen schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_13 */
	GOST30_FS_13("FS_13", GostBelegungsfehlerArt.BELEGUNG,
			"Wurde die 2. Fremdsprache in der Sekundarstufe 1 erst nach der Jahrgangsstufe 7 begonnen, so muss diese in EF schriftlich oder eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.",
			"Wurde die 2. Fremdsprache in der Sekundarstufe 1 erst nach der Jahrgangsstufe 7 begonnen, so muss diese oder eine neu einsetzende Fremdsprache schriftlich in EF.1 belegt werden."),

	/** BelegungsfehlerArt FS_14 */
	GOST30_FS_14("FS_14", GostBelegungsfehlerArt.BELEGUNG,
			"Bei fehlender 2. Fremdsprache muss eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.",
			"Wurde bisher keine 2. Fremdsprache erlernt, muss eine neu einsetzende Fremdsprache in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_15 */
	GOST30_FS_15("FS_15", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Kurse in neu einsetzenden Fremdsprachen müssen schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt FS_16 */
	GOST30_FS_16("FS_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine fortgeführte Fremdsprache muss in EF.1 und EF.2 schriftlich belegt werden.",
			"Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_17 */
	GOST30_FS_17("FS_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Neu einsetzende Fremdsprachen dürfen nicht als Leistungskurs belegt werden.",
			null),

	/** BelegungsfehlerArt FS_18 */
	GOST30_FS_18("FS_18", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 belegt werden.",
			"Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_19_INFO */
	GOST30_FS_19_INFO("FS_19_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.",
			"Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen."),

	/** BelegungsfehlerArt FS_20 */
	GOST30_FS_20("FS_20", GostBelegungsfehlerArt.BELEGUNG,
			"Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.",
			"Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft."),

	/** BelegungsfehlerArt FS_21 */
	GOST30_FS_21("FS_21", GostBelegungsfehlerArt.BELEGUNG,
			"Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.",
			"Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft."),

	/** BelegungsfehlerArt FS_22_INFO */
	GOST30_FS_22_INFO("FS_22_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.",
			"Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit."),

	/** BelegungsfehlerArt FS_23 */
	GOST30_FS_23("FS_23", GostBelegungsfehlerArt.BELEGUNG,
			"Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.",
			"Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen."),

	/** BelegungsfehlerArt FS_24 */
	GOST30_FS_24("FS_24", GostBelegungsfehlerArt.BELEGUNG,
			"Ist die Bedingung für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.",
			"Ist die Bedingung für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden."),

	/** BelegungsfehlerArt FS_25 */
	GOST30_FS_25("FS_25", GostBelegungsfehlerArt.BELEGUNG,
			"Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.",
			"Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge."),

	/** BelegungsfehlerArt  */
	GOST30_GE_1_INFO("GE_1_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Wird Geschichte nicht in EF.1 belegt, so muss Geschichte in der Qualifikationsphase als Zusatzkurs gewählt werden."),

	/** BelegungsfehlerArt GE_1_INFO */
	GOST30_GE_10("GE_10", GostBelegungsfehlerArt.BELEGUNG,
			"Geschichte muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs belegt werden.",
			null),

	/** BelegungsfehlerArt GW_10 */
	GOST30_GW_10("GW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Gesellschaftswissenschaft muss von EF.1 bis Q2.2 durchgehend belegt werden.",
			"Mindestens eine Gesellschaftswissenschaft muss in EF.1 belegt werden und durchgängig belegbar sein."),

	/** BelegungsfehlerArt GW_11 */
	GOST30_GW_11("GW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 muss jeweils mindestens eine Gesellschaftswissenschaft schriftlich belegt sein.",
			"Mindestens eine Gesellschaftswissenschaft muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt GW_12 */
	GOST30_GW_12("GW_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine Gesellschaftswissenschaft oder Religionslehre muss von Q1.1 bis wenigstens Q2.1 für eine Belegung als Abiturfach schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt IGF_10 */
	GOST30_IGF_10("IGF_10", GostBelegungsfehlerArt.BELEGUNG,
			"Inhaltsgleiche Fächer und Projektkurse dürfen in jedem Halbjahr nur einmal belegt werden.",
			"Inhaltsgleiche Fächer dürfen nur einmal belegt werden."),

	/** BelegungsfehlerArt KU_MU_10 */
	GOST30_KU_MU_10("KU_MU_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eines der Fächer Kunst oder Musik muss von EF.1 bis wenigstens Q1.2 durchgehend belegt werden. In der Qualifikationsphase kann auch alternativ Literatur mit zwei aufeinander folgenden Kursen belegt werden.",
			"Mindestens eines der Fächer Kunst oder Musik muss in EF.1 belegt werden"),

	/** BelegungsfehlerArt L_10_INFO */
	GOST30_L_10_INFO("L_10_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Um das Latinum zu erlangen muss Latein in EF.1 und EF.2 belegt werden.",
			"Um das Latinum zu erlangen muss Latein in EF.1 schriftlich fortgeführt werden."),

	/** BelegungsfehlerArt L_11_INFO */
	GOST30_L_11_INFO("L_11_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Um das Latinum zu erlangen muss Latein mindestens bis Q1.2, bei G8 je nach Stundenvolumen sogar bis Q2.2 belegt werden.",
			null),

	/** BelegungsfehlerArt LK_10 */
	GOST30_LK_10("LK_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase müssen zwei Fächer durchgehend in Leistungskursen belegt werden.",
			null),

	/** BelegungsfehlerArt LK_11 */
	GOST30_LK_11("LK_11", GostBelegungsfehlerArt.BELEGUNG,
			"Es dürfen nicht mehr als zwei Fächer als Leistungskurse belegt werden.",
			null),

	/** BelegungsfehlerArt LK1_11 */
	GOST30_LK1_11("LK1_11", GostBelegungsfehlerArt.BELEGUNG,
			"Das erste Leistungskursfach muss eine fortgeführte Fremdsprache, Mathematik, eine Naturwissenschaft (BI, CH, PH) oder Deutsch sein.",
			null),

	/** BelegungsfehlerArt LK1_12 */
	GOST30_LK1_12("LK1_12", GostBelegungsfehlerArt.BELEGUNG,
			"Die Abiturfächer müssen alle drei Aufgabenfelder abdecken.",
			null),

	/** BelegungsfehlerArt LK1_13 */
	GOST30_LK1_13("LK1_13", GostBelegungsfehlerArt.BELEGUNG,
			"Es sind insgesamt fünf Abiturfächer zu belegen.",
			null),

	/** BelegungsfehlerArt M_10 */
	GOST30_M_10("M_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mathematik muss von EF.1 bis Q2.2 belegt werden.",
			"Mathematik muss in EF.1 belegt werden."),

	/** BelegungsfehlerArt M_11 */
	GOST30_M_11("M_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mathematik muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			"Mathematik muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_10 */
	GOST30_NW_10("NW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss durchgehend von Q1.1 bis Q2.2 belegt werden.",
			"Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss in EF.1 belegt werden und durchgängig belegbar sein."),

	/** BelegungsfehlerArt NW_11 */
	GOST30_NW_11("NW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 muss mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) schriftlich belegt sein.",
			"Mindestens eine Naturwissenschaft (Physik, Biologie, Chemie) muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_FS_10 */
	GOST30_NW_FS_10("NW_FS_10", GostBelegungsfehlerArt.BELEGUNG,
			"Von EF.1 bis Q2.2 müssen entweder zwei naturwissenschaftlich-technische Fächer (mind. eines schriftlich) oder zwei Fremdsprachen (beide schriftlich) belegt werden. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.",
			"In EF.1 müssen entweder zwei naturwissenschaftlich-technische Fächer (mind. eines schriftlich) oder zwei Fremdsprachen (beide schriftlich) belegt werden. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer."),

	/** BelegungsfehlerArt NW_FS_12_INFO */
	GOST30_NW_FS_12_INFO("NW_FS_12_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Da von EF.1 bis Q2.2 weniger als zwei naturwissenschaftlich-technische Fächer durchgehend belegt wurden, oder kein naturwissenschaftlich-technisches Fach schriftlich belegt wurde, liegt ausschließlich ein Sprachenschwerpunkt vor.",
			"Da in EF.1 weniger als zwei naturwissenschaftlich-technische Fächer belegt, oder keine schriftlich belegt wurden, müssen zwei Fremdsprachen bis Q2.2 durchgehend schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_FS_13_INFO */
	GOST30_NW_FS_13_INFO("NW_FS_13_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Da von EF.1 bis Q2.2 weniger als zwei Fremdsprachen schriftlich belegt wurden, liegt ausschließlich ein naturwissenschaftlich-technischer Schwerpunkt vor.",
			"Da in EF.1 weniger als zwei Fremdsprachen schriftlich belegt wurden, müssen zwei naturwissenschaftlich-technische Fächer bis Q2.2 belegt, davon mindestens eine durchgehend schriftlich belegt werden."),

	/** BelegungsfehlerArt PF_10 */
	GOST30_PF_10("PF_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Einführungsphase können keine Projektkurse belegt werden.",
			"In EF.1 können keine Projektkurse belegt werden."),

	/** BelegungsfehlerArt PF_14 */
	GOST30_PF_14("PF_14", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase kann maximal ein Projektkurs in zwei aufeinanderfolgenden Halbjahren belegt werden.",
			null),

	/** BelegungsfehlerArt PF_15 */
	GOST30_PF_15("PF_15", GostBelegungsfehlerArt.BELEGUNG,
			"Es existiert kein Projektkurs, der als besondere Lernleistung eingebracht werden kann.",
			null),

	/** BelegungsfehlerArt PF_19 */
	GOST30_PF_19("PF_19", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann als Referenzfach kein anderes Projektkursfach, ein Vertiefungskursfach oder ein Ersatzfach aus dem literarisch künstlerischen Bereich haben.",
			null),

	/** BelegungsfehlerArt PF_20 */
	GOST30_PF_20("PF_20", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurses muss in den beiden Halbjahren der Q2 gewählt werden.",
			null),

	/** BelegungsfehlerArt PF_21 */
	GOST30_PF_21("PF_21", GostBelegungsfehlerArt.BELEGUNG,
			"Es muss genau ein Projektkurs gewählt werden.",
			null),

	/** BelegungsfehlerArt PF_22 */
	GOST30_PF_22("PF_22", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs muss ein Referenzfächer haben.",
			null),

	/** BelegungsfehlerArt PF_23 */
	GOST30_PF_23("PF_23", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur belegt werden, wenn eines seiner Referenzfächer in der EF und Q1 gewählt wurde.",
			null),

	/** BelegungsfehlerArt PF_24 */
	GOST30_PF_24("PF_24", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur belegt werden, wenn sein Referenzfach in der Q1 schriftlich gewählt wurde.",
			null),

	/** BelegungsfehlerArt PF_25 */
	GOST30_PF_25("PF_25", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur belegt werden, wenn sein Referenzfach ein gültiges Fach in der gymnasialen Oberstufe ist.",
			null),

	/** BelegungsfehlerArt PF_26 */
	GOST30_PF_26("PF_26", GostBelegungsfehlerArt.BELEGUNG,
			"Es muss für einen Projektkurs ein Referenzfach gewählt werden.",
			null),

	/** BelegungsfehlerArt PF_27 */
	GOST30_PF_27("PF_27", GostBelegungsfehlerArt.BELEGUNG,
			"Das aktuell gewählte Referenzfach ist für diesen Projektkurs nicht möglich. Wählen Sie das andere Referenzfach oder passen Sie ggf. die anderen Fachwahlen an.",
			null),

	/** BelegungsfehlerArt PF_28 */
	GOST30_PF_28("PF_28", GostBelegungsfehlerArt.BELEGUNG,
			"Der Projektkurs wurde als 5. Abiturfach gewählt, obwohl das aktuell gewählte Referenzfach bereits als Abiturfach gewählt ist. Beides zusammen ist nicht möglich.",
			null),

	/** BelegungsfehlerArt BLL_10 */
	GOST30_BLL_10("BLL_10", GostBelegungsfehlerArt.BELEGUNG,
			"Bei einer externen besonderen Lernleistung muss deren Fach und nicht ein Projektkurs als 5. Abiturfach gewählt werden.",
			null),

	/** BelegungsfehlerArt BLL_11 */
	GOST30_BLL_11("BLL_11", GostBelegungsfehlerArt.BELEGUNG,
			"Bei einer besonderen Lernleistung im Projektkurs muss der Projektkurs als 5. Abiturfach gewählt werden.",
			null),

	/** BelegungsfehlerArt RE_10 */
	GOST30_RE_10("RE_10", GostBelegungsfehlerArt.BELEGUNG,
			"Religionslehre muss wenigstens von EF.1-Q1.2 durchgehend belegt werden. Als Ersatz kann Philosophie dienen, sofern Philosophie nicht die einzige von EF.1 bis Q2.2 durchgehend belegte Gesellschaftswissenschaft ist. In diesem Fall muss ein weiteres Fach der Gesellschaftswissenschaften als Religionsersatz dienen.",
			"Ein Religionskurs muss in EF.1 belegt werden. Als Ersatz kann Philosophie belegt werden, sofern eine weitere Gesellschaftswissenschaft bis zum Abitur belegt wird."),

	/** BelegungsfehlerArt SP_10 */
	GOST30_SP_10("SP_10", GostBelegungsfehlerArt.BELEGUNG,
			"Sport muss von EF.1 bis Q2.2 belegt werden.",
			"Sport muss in EF.1 belegt werden."),

	/** BelegungsfehlerArt SW_1_INFO */
	GOST30_SW_1_INFO("SW_1_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Wird Sozialwissenschaften nicht in EF.1 belegt, so muss Sozialwissenschaften in der Qualifikationsphase als Zusatzkurs gewählt werden."),

	/** BelegungsfehlerArt SW_10 */
	GOST30_SW_10("SW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Sozialwissenschaften muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs belegt werden.",
			null),

	/** BelegungsfehlerArt VF_11 */
	GOST30_VF_11("VF_11", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase können maximal vier Vertiefungskurse belegt werden.",
			null),

	/** BelegungsfehlerArt ZK_10 */
	GOST30_ZK_10("ZK_10", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Zusatzkurs in Geschichte oder Sozialwissenschaften kann nur angewählt werden, wenn das Fach in der Qualifikationsphase nicht mindestens im Umfang von zwei Kurshalbjahren belegt wurde.",
			null),

	/** BelegungsfehlerArt ZK_12 */
	GOST30_ZK_12("ZK_12", GostBelegungsfehlerArt.BELEGUNG,
			"Zusatzkurse dürfen maximal in zwei aufeinanderfolgenden Halbjahren belegt werden.",
			null),

	/** BelegungsfehlerArt ZK_13 */
	GOST30_ZK_13("ZK_13", GostBelegungsfehlerArt.BELEGUNG,
			"Zusatzkurse dürfen nur einmal pro Fach belegt werden und können nicht in einem bilingualen Fach gewählt werden.",
			null),

	/** BelegungsfehlerArt ZK_14 */
	GOST30_ZK_14("ZK_14", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Zusatzkurse in Geschichte werden in diesem Jahrgang nicht angeboten.",
			null),

	/** BelegungsfehlerArt ZK_15 */
	GOST30_ZK_15("ZK_15", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Zusatzkurse in Sozialwissenschaften werden in diesem Jahrgang nicht angeboten.",
			null),

	/** BelegungsfehlerArt ZK_16 */
	GOST30_ZK_16("ZK_16", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Der Beginn des Zusatzkurses in Geschichte entspricht nicht der Einstellung in diesem Jahrgang.",
			null),

	/** BelegungsfehlerArt ZK_17 */
	GOST30_ZK_17("ZK_17", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Der Beginn des Zusatzkurses in Sozialwissenschaften entspricht nicht der Einstellung in diesem Jahrgang.",
			null),

	/** BelegungsfehlerArt ZK_18 */
	GOST30_ZK_18("ZK_18", GostBelegungsfehlerArt.BELEGUNG,
			"Im Anschluss an zwei Zusatzkursbelegungen darf das Fach nicht weiter belegt werden.",
			null),

	/** BelegungsfehlerArt EINBR_1 */
	GOST30_EINBR_1("EINBR_1", GostBelegungsfehlerArt.BELEGUNG,
			"Die Anzahl der 36 einzubringenden Kurse wurde mit dieser Wahl überschritten.",
			null),

	/** BelegungsfehlerArt KOMBI_1 */
	GOST30_KOMBI_1("KOMBI_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.",
			"Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt."),

	/** BelegungsfehlerArt KOMBI_2 */
	GOST30_KOMBI_2("KOMBI_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.",
			"Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt."),

	/** BelegungsfehlerArt WAEHLBARKEIT_0 */
	GOST30_WAEHLBARKEIT_0("WAEHLBARKEIT_0", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.",
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_1 */
	GOST30_WAEHLBARKEIT_1("WAEHLBARKEIT_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.",
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_2 */
	GOST30_WAEHLBARKEIT_2("WAEHLBARKEIT_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.",
			"Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_3 */
	GOST30_WAEHLBARKEIT_3("WAEHLBARKEIT_3", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.",
			"Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist."),

	/** BelegungsfehlerArt GKL_EF_AF1 */
	GOST30_GKL_EF_AF1("GKL_EF_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Einführungsphase muss ein schriftlichs Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.",
			null),

	/** BelegungsfehlerArt GKL_EF_AF2 */
	GOST30_GKL_EF_AF2("GKL_EF_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Einführungsphase muss ein schriftliches Fach des gesellschaftswissenschaftlichen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.",
			null),

	/** BelegungsfehlerArt GKL_EF_AF3 */
	GOST30_GKL_EF_AF3("GKL_EF_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Einführungsphase muss ein schriftliches Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden",
			null),

	/** BelegungsfehlerArt GKL_Q_AF1 */
	GOST30_GKL_Q_AF1("GKL_Q_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Qualifikationsphase muss ein schriftliches Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF2 */
	GOST30_GKL_Q_AF2("GKL_Q_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Qualifikationsphase muss ein schriftliches Fach des gesellschaftswissenschaftlichen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF3 */
	GOST30_GKL_Q_AF3("GKL_Q_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In der Qualifikationsphase muss ein schriftliches Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes zur Erbringung eines gleichwertigen komplexen Leistungsnachweises festgelegt werden.",
			null),

	/** BelegungsfehlerArt GKL2_EF_AF1 */
	GOST30_GKL2_EF_AF1("GKL2_EF_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im sprachlich-literarisch-künstlerischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL2_EF_AF2 */
	GOST30_GKL2_EF_AF2("GKL2_EF_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im gesellschaftswissenschaftlichen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL2_EF_AF3 */
	GOST30_GKL2_EF_AF3("GKL2_EF_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Einführungsphase im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL2_Q_AF1 */
	GOST30_GKL2_Q_AF1("GKL2_Q_AF1", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im sprachlich-literarisch-künstlerischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL2_Q_AF2 */
	GOST30_GKL2_Q_AF2("GKL2_Q_AF2", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im gesellschaftswissenschaftlichen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL2_Q_AF3 */
	GOST30_GKL2_Q_AF3("GKL2_Q_AF3", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Die Festlegung des gleichwertigen komplexen Leistungsnachweises in der Qualifikationsphase im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld ist fehlerhaft. Korrigieren Sie die Festlegung zum Leistungsnachweis.",
			null),

	/** BelegungsfehlerArt GKL_Q_INFO */
	GOST30_GKL_Q_INFO("GKL_Q_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Für die Qualifikationsphase sind in der Klausurplanung noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF1_INFO */
	GOST30_GKL_Q_AF1_INFO("GKL_Q_AF1_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Für die Qualifikationsphase sind in der Klausurplanung im sprachlich-literarisch-künstlerischen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF2_INFO */
	GOST30_GKL_Q_AF2_INFO("GKL_Q_AF2_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Für die Qualifikationsphase sind in der Klausurplanung im gesellschaftswissenschaftlichen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF3_INFO */
	GOST30_GKL_Q_AF3_INFO("GKL_Q_AF3_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Für die Qualifikationsphase sind in der Klausurplanung im mathematisch-naturwissenschaftlich-technischen Aufgabenfeld noch keine gleichwertigen komplexen Leistungsnachweise festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF1_INFO_2 */
	GOST30_GKL_Q_AF1_INFO_2("GKL_Q_AF1_INFO_2", GostBelegungsfehlerArt.HINWEIS,
			"Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des sprachlich-literarisch-künstlerischen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF2_INFO_2 */
	GOST30_GKL_Q_AF2_INFO_2("GKL_Q_AF2_INFO_2", GostBelegungsfehlerArt.HINWEIS,
			"Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des gesellschaftswissenschaftlichen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	/** BelegungsfehlerArt GKL_Q_AF3_INFO_2 */
	GOST30_GKL_Q_AF3_INFO_2("GKL_Q_AF3_INFO_2", GostBelegungsfehlerArt.HINWEIS,
			"Für mindestens ein in der Qualifikationsphase schriftlich belegtes Fach des mathematisch-naturwissenschaftlich-technischen Aufgabenfeldes ist in der Klausurplanung kein gleichwertiger komplexer Leistungsnachweis festgelegt. Die Prüfung der gleichwertigen komplexen Leistungsnachweise ist für dieses Aufgabenfeld deshalb unvollständig.",
			null),

	// ------------------------------------ APO-Gost bis Abi 2029

	/** BelegungsfehlerArt ABI_10: Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. */
	ABI_10("ABI_10", GostBelegungsfehlerArt.BELEGUNG,
			"Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein.",
			null),

	/** BelegungsfehlerArt ABI_11 */
	ABI_11("ABI_11", GostBelegungsfehlerArt.BELEGUNG,
			"Religionslehre und Sport dürfen nicht gleichzeitig Abiturfächer sein.",
			null),

	/** BelegungsfehlerArt ABI_12 */
	ABI_12("ABI_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In Q2.2 muss das 3. Abiturfach schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt 	ABI_13 */
	ABI_13("ABI_13", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In Q2.2 muss das 4. Abiturfach mündlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_15 */
	ABI_15("ABI_15", GostBelegungsfehlerArt.BELEGUNG,
			"Sport kann nur als 2. oder als 4. Abiturfach gewählt werden.",
			null),

	/** BelegungsfehlerArt ABI_16 */
	ABI_16("ABI_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Fächer, die keine Abiturfächer sind, müssen in Q2.2 mündlich belegt werden.",
			null),

	/** BelegungsfehlerArt ABI_17 */
	ABI_17("ABI_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Das 3. Abiturfach muss von Q1.1 bis Q2.2 schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt  */
	ABI_18("ABI_18", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Das 4. Abiturfach muss von Q1.1 bis Q2.1 schriftlich belegt sein.",
			null),

	/** BelegungsfehlerArt ABI_19: Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden. */
	ABI_19("ABI_19", GostBelegungsfehlerArt.BELEGUNG,
			"Unter den vier Abiturfächern müssen zwei der Fächer Deutsch, Mathematik oder Fremdsprache sein. Dies kann nicht durch zwei Fremdsprachen erfüllt werden.",
			null),

	/** BelegungsfehlerArt ABI_21: Es kann nur ein Fach 1. Abiturfach sein. */
	ABI_21("ABI_21", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 1. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_22: Es kann nur ein Fach 2. Abiturfach sein. */
	ABI_22("ABI_22", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 2. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_23: Es kann nur ein Fach 3. Abiturfach sein. */
	ABI_23("ABI_23", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 3. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_24: Es kann nur ein Fach 4. Abiturfach sein. */
	ABI_24("ABI_24", GostBelegungsfehlerArt.BELEGUNG,
			"Es kann nur ein Fach 4. Abiturfach sein.",
			null),

	/** BelegungsfehlerArt ABI_18: In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.
	 *  <br>In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt. */
	ANZ_10("ANZ_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Einführungsphase müssen in jedem Halbjahr mindestens 10 Fächer belegt werden. Vertiefungskurse werden bei der Zählung nicht berücksichtigt.",
			"In EF.1 müssen mindestens 10 Kurse belegt werden. Bei der Kurszählung werden Vertiefungskurse nicht mitgezählt."),

	/** BelegungsfehlerArt ANZ_11_INFO */
	ANZ_11_INFO("ANZ_11_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Die Stundenbandbreite sollte pro Halbjahr 32 bis 36 Stunden betragen, um eine gleichmäßige Stundenbelastung zu gewährleisten.",
			"Die Gesamtstundenzahl sollte 32 bis 36 Stunden betragen, um eine gleichmäßige Stundenbelastung in der Oberstufe zu gewährleisten."),

	/** BelegungsfehlerArt ANZ_12 */
	ANZ_12("ANZ_12", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase müssen mindestens 38 anrechenbare Kurse belegt werden.",
			null),

	/** BelegungsfehlerArt ANZ_13 */
	ANZ_13("ANZ_13", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase müssen mindestens 32 anrechenbare Kurse belegt werden.",
			null),

	/** BelegungsfehlerArt ANZ_20_INFO */
	ANZ_20_INFO("ANZ_20_INFO", GostBelegungsfehlerArt.HINWEIS,
			"In der Qualifikationsphase sind nur maximal zwei Kurse in einem Ersatzfach des literarisch-künstlerischen Fachbereichs anrechenbar.",
			null),

	/** BelegungsfehlerArt ANZ_21_INFO */
	ANZ_21_INFO("ANZ_21_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Bei der Wahl eines Musik-Leistungskurse sind vokal- und instrumentalpraktische Kurse nicht in der Qualifikationsphase nicht anrechenbar.",
			null),

	/** BelegungsfehlerArt ANZ_22_INFO */
	ANZ_22_INFO("ANZ_22_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Bei der Wahl eines Musik-Grundkurses als Abiturfach sind maximal 6 Kurse Musik-Kurse (Musik, vokal- oder instrumentalpraktischer Grundkurs) in der Qualifikationsphase anrechenbar.",
			null),

	/** BelegungsfehlerArt ANZ_23_INFO */
	ANZ_23_INFO("ANZ_23_INFO", GostBelegungsfehlerArt.HINWEIS,
			"In der Qualifikationsphase sind, wenn Musik nicht als Abiturfach gewählt wird, maximal 5 Kurse Musik-Kurse (Musik, vokal- oder instrumentalpraktischer Grundkurs) anrechenbar.",
			null),

	/** BelegungsfehlerArt BIL_4_INFO */
	BIL_4_INFO("BIL_4_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Soll ein bilinguales Sachfach zum Sprachenschwerpunkt beitragen, so muss es schriftlich belegt werden."),

	/** BelegungsfehlerArt BIL_10 */
	BIL_10("BIL_10", GostBelegungsfehlerArt.BELEGUNG,
			"Im bilingualen Bildungsgang muss die bilinguale Fremdsprache in EF.1 und EF.2 schriftlich und in Q1.1 bis Q2.2 als Leistungskurs belegt werden.",
			"Im bilingualen Bildungsgang muss die bilinguale Fremdsprache schriftlich belegt werden."),

	/** BelegungsfehlerArt BIL_11_INFO */
	BIL_11_INFO("BIL_11_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Im bilingualen Bildungsgang werden in EF.1 und EF.2 in der Regel zwei bilinguale Sachfächer belegt.",
			"Im bilingualen Bildungsgang sollten zwei bilinguale Sachfächer belegt werden."),

	/** BelegungsfehlerArt BIL_12 */
	BIL_12("BIL_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Im bilingualen Bildungsgang muss ein bilinguales Sachfach durchgehend von Q1.1 bis Q2.1 schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt BIL_13 */
	BIL_13("BIL_13", GostBelegungsfehlerArt.BELEGUNG,
			"Ein bilinguales Sachfach muss unter den Abiturfächern sein.",
			null),

	/** BelegungsfehlerArt BIL_14 */
	BIL_14("BIL_14", GostBelegungsfehlerArt.BELEGUNG,
			"Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde.",
			"Es können nur bilinguale Sachfächer belegt werden, deren Sprache in der Sekundarstufe erlernt wurde."),

	/** BelegungsfehlerArt BIL_15 */
	BIL_15("BIL_15", GostBelegungsfehlerArt.BELEGUNG,
			"Im bilingualen Bildungsgang muss in EF.1 und EF.2 mindestens ein bilinguales Sachfach belegt werden.",
			"Im bilingualen Bildungsgang muss mindestens ein bilinguales Sachfach belegt werden."),

	/** BelegungsfehlerArt D_10 */
	D_10("D_10", GostBelegungsfehlerArt.BELEGUNG,
			"Deutsch muss von EF.1 bis Q2.2 belegt werden.",
			"Deutsch muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt D_11 */
	D_11("D_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Deutsch muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			"Deutsch muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt E1BEL_10 */
	E1BEL_10("E1BEL_10", GostBelegungsfehlerArt.BELEGUNG,
			"Bis auf Literatur, vokal- und instrumentalpraktische Kurse, Zusatzkurse, Vertiefungsfächer und Projektkurse können keine Fächer hinzugewählt werden, die nicht schon ab EF.1 belegt wurden.",
			null),

	/** BelegungsfehlerArt FS_10 */
	FS_10("FS_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 durchgehend belegt werden. Handelt es sich hierbei um eine neu einsetzende Fremdsprache, so muss zusätzlich mindestens eine aus der SI fortgeführte Fremdsprache von EF.1 bis EF.2 belegt werden.",
			"Da die gewählte Fremdsprache in der Oberstufe nicht durchgehend angeboten wird, muss entweder zusätzliche eine neu einsetzende Fremdsprache, oder eine andere in der Sekundarstufe I begonnene Fremdsprache belegt werden."),

	/** BelegungsfehlerArt FS_11 */
	FS_11("FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine durchgehend belegte Fremdsprache muss von EF.1 bis Q2.1 schriftlich belegt sein.",
			"Mindestens eine Fremdsprache muss in EF.1 schriftlich belegt werden. Die zu wählende Fremdsprache muss durchgehend angeboten werden."),

	/** BelegungsfehlerArt FS_12 */
	FS_12("FS_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 müssen alle gewählten Fremdsprachenfächer schriftlich belegt werden.",
			"In EF.1 müssen alle belegten Fremdsprachen schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_13 */
	FS_13("FS_13", GostBelegungsfehlerArt.BELEGUNG,
			"Bei unvollendeter 2. Fremdsprache, muss die in der Sekundarstufe 1 begonnene 2. Fremdsprache in EF schriftlich oder eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.",
			"Wurde die 2. Fremdsprache erst ab Klasse 8 erlernt, muss die in der Sekundarstufe 1 begonnene 2. Fremdsprache oder eine neu einsetzende Fremdsprache schriftlich in EF.1 belegt werden."),

	/** BelegungsfehlerArt FS_14 */
	FS_14("FS_14", GostBelegungsfehlerArt.BELEGUNG,
			"Bei fehlender 2. Fremdsprache muss eine neu einsetzende Fremdsprache durchgehend schriftlich belegt werden.",
			"Wurde bisher keine 2. Fremdsprache erlernt, muss eine neu einsetzende Fremdsprache in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_15 */
	FS_15("FS_15", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Kurse in neu einsetzenden Fremdsprachen müssen schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt FS_16 */
	FS_16("FS_16", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine fortgeführte Fremdsprache muss in EF.1 und EF.2 schriftlich belegt werden.",
			"Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_17 */
	FS_17("FS_17", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Neu einsetzende Fremdsprachen dürfen nicht als Leistungskurs belegt werden.",
			null),

	/** BelegungsfehlerArt FS_18 */
	FS_18("FS_18", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Fremdsprache muss von EF.1 bis Q2.2 belegt werden.",
			"Mindestens eine in der Sekundarstufe I begonnene Fremdsprache muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt FS_19_INFO */
	FS_19_INFO("FS_19_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen.",
			"Die Teilnahme an einer Feststellungsprüfung in der Herkunftssprache am Ende der Sekundarstufe I und eine bestandene Feststellungsprüfung am Ende von EF.2 sind notwendig, um die Pflicht in der fortgeführten Fremdsprache zu erfüllen."),

	/** BelegungsfehlerArt FS_20 */
	FS_20("FS_20", GostBelegungsfehlerArt.BELEGUNG,
			"Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft.",
			"Eine neu einsetzende Fremdsprache kann nur gewählt werden, wenn diese nicht zuvor in der Sekundarstaufe I belegt wurde. Die Sprachenfolge ist fehlerhaft."),

	/** BelegungsfehlerArt FS_21 */
	FS_21("FS_21", GostBelegungsfehlerArt.BELEGUNG,
			"Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft.",
			"Eine fortgeführte Fremdsprache wurde in der Sprachenfolge als neu einsetzend eingetragen. Die Sprachenfolge ist fehlerhaft."),

	/** BelegungsfehlerArt FS_22_INFO */
	FS_22_INFO("FS_22_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit.",
			"Englisch wurde nicht in der Sprachenfolge eingetragen. Bitte Prüfen Sie die Sprachenfolge auf Korrektheit."),

	/** BelegungsfehlerArt FS_23 */
	FS_23("FS_23", GostBelegungsfehlerArt.BELEGUNG,
			"Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen.",
			"Es wird das Fach einer fortgeführten Fremdsprache belegt, zu dem es keine entsprechende Eintragung einer Belegung oder Sprachprüfung in der Sekundarstufe I gibt. Bitte die Sprachenfolge und Sprachprüfungen prüfen."),

	/** BelegungsfehlerArt FS_24 */
	FS_24("FS_24", GostBelegungsfehlerArt.BELEGUNG,
			"Ist die Bedingungen für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden.",
			"Ist die Bedingungen für die Belegung einer zweiten Fremdsprache in der Sekundarstufe I noch nicht erfüllt worden, so müssen in der Einführungsphase zwei Fremdsprachen belegt werden."),

	/** BelegungsfehlerArt FS_25 */
	FS_25("FS_25", GostBelegungsfehlerArt.BELEGUNG,
			"Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge.",
			"Es wurde keine fortführbare Fremdsprache in der Sprachbelegung gefunden. Bitte prüfen Sie die Sprachenfolge."),

	/** BelegungsfehlerArt  */
	GE_1_INFO("GE_1_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Wird Geschichte nicht in EF.1 belegt, so muss Geschichte in der Qualifikationsphase als Zusatzkurs gewählt werden."),

	/** BelegungsfehlerArt GE_1_INFO */
	GE_10("GE_10", GostBelegungsfehlerArt.BELEGUNG,
			"Geschichte muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs (in der Regel von Q2.1 bis Q2.2) belegt werden.",
			null),

	/** BelegungsfehlerArt GKS_10 */
	GKS_10("GKS_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase sind pro Halbjahr mindestens 7 Fächer in Grundkursen zu wählen.",
			null),

	/** BelegungsfehlerArt GKS_11 */
	GKS_11("GKS_11", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase sind pro Halbjahr mindestens 6 Fächer in Grundkursen zu wählen.",
			null),

	/** BelegungsfehlerArt GW_10 */
	GW_10("GW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine Gesellschaftswissenschaft muss von Q1.1 bis Q2.2 durchgehend belegt werden.",
			"Mindestens eine Gesellschaftswissenschaft muss in EF.1 belegt werden und durchgängig belegbar sein."),

	/** BelegungsfehlerArt GW_11 */
	GW_11("GW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 muss mindestens eine Gesellschaftswissenschaft schriftlich belegt sein.",
			"Mindestens eine Gesellschaftswissenschaft muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt GW_12 */
	GW_12("GW_12", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mindestens eine Gesellschaftswissenschaft oder Religionslehre muss von Q1.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt IGF_10 */
	IGF_10("IGF_10", GostBelegungsfehlerArt.BELEGUNG,
			"Inhaltsgleiche Fächer und Projektkurse dürfen in jedem Halbjahr nur einmal belegt werden.",
			"Inhaltsgleiche Fächer dürfen nur einmal belegt werden."),

	/** BelegungsfehlerArt KU_MU_10 */
	KU_MU_10("KU_MU_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eines der Fächer Kunst oder Musik muss von EF.1 bis wenigstens Q1.2 durchgehend belegt werden. In der Qualifikationsphase kann auch alternativ Literatur, ein vokalpraktisches oder ein instrumentalpraktisches Fach mit zwei Kursen belegt werden.",
			"Mindestens eines der Fächer Kunst oder Musik muss in EF.1 belegt werden"),

	/** BelegungsfehlerArt L_10_INFO */
	L_10_INFO("L_10_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Um das Latinum zu erlangen muss Latein in EF.1 und EF.2 belegt werden.",
			"Um das Latinum zu erlangen muss Latein in EF.1 schriftlich fortgeführt werden."),

	/** BelegungsfehlerArt L_11_INFO */
	L_11_INFO("L_11_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Um das Latinum zu erlangen muss Latein mindestens bis Q1.2, je nach Stundenvolumen sogar bis Q2.2 belegt werden.",
			null),

	/** BelegungsfehlerArt L_12_INFO */
	L_12_INFO("L_12_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Um das Latinum zu erlangen muss Latein mindestens bis EF.2, je nach Beginn und Stundenvolumen sogar bis Q2.2 belegt werden.",
			null),

	/** BelegungsfehlerArt LI_IV_10 */
	LI_IV_10("LI_IV_10", GostBelegungsfehlerArt.BELEGUNG,
			"Die Fächer Literatur, instrumentalpraktischer bzw. vokalpraktischer Grundkurs dürfen maximal in zwei aufeinanderfolgenden Halbjahren in der Qualifikationsphase belegt werden.",
			null),

	/** BelegungsfehlerArt LI_IV_11 */
	LI_IV_11("LI_IV_11", GostBelegungsfehlerArt.BELEGUNG,
			"Es darf nur eins der Fächer Literatur, IP oder VP belegt werden. (Schulen mit genehmigtem musisch-künstlerischem Schwerpunkt müssen betroffene Schüler in SchILD-NRW manuell zulassen).",
			null),

	/** BelegungsfehlerArt LK_10 */
	LK_10("LK_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase müssen zwei Fächer durchgehend in Leistungskursen belegt werden.",
			null),

	/** BelegungsfehlerArt LK_11 */
	LK_11("LK_11", GostBelegungsfehlerArt.BELEGUNG,
			"Es dürfen nicht mehr als zwei Fächer als Leistungskurse belegt werden.",
			null),

	/** BelegungsfehlerArt LK1_10 */
	LK1_10("LK1_10", GostBelegungsfehlerArt.BELEGUNG,
			"Erstes Abiturfach nicht eindeutig identifizierbar.",
			null),

	/** BelegungsfehlerArt LK1_11 */
	LK1_11("LK1_11", GostBelegungsfehlerArt.BELEGUNG,
			"Das erste Leistungskursfach muss eine fortgeführte Fremdsprache, Mathematik, eine klassische Naturwissenschaft oder Deutsch sein.",
			null),

	/** BelegungsfehlerArt LK1_12 */
	LK1_12("LK1_12", GostBelegungsfehlerArt.BELEGUNG,
			"Ist Deutsch erstes Leistungskursfach, muss Mathematik oder eine Fremdsprache unter den vier Abiturfächern sein.",
			null),

	/** BelegungsfehlerArt LK1_13 */
	LK1_13("LK1_13", GostBelegungsfehlerArt.BELEGUNG,
			"Die Abiturfächer müssen alle drei Aufgabenfelder abdecken. Insgesamt sind vier Abiturfächer zu belegen.",
			null),

	/** BelegungsfehlerArt M_10 */
	M_10("M_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mathematik muss von EF.1 bis Q2.2 belegt werden.",
			"Mathematik muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt M_11 */
	M_11("M_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Mathematik muss von EF.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			"Mathematik muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_10 */
	NW_10("NW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Mindestens eine klassische Naturwissenschaft (Physik, Biologie, Chemie) muss durchgehend von Q1.1 bis Q2.2 belegt werden.",
			"Mindestens eines der Fächer Physik, Chemie oder Biologie muss in EF.1 belegt werden und durchgängig belegbar sein."),

	/** BelegungsfehlerArt NW_11 */
	NW_11("NW_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"In EF.1 und EF.2 muss mindestens eine klassische Naturwissenschaft (Physik, Biologie, Chemie) schriftlich belegt sein.",
			"Mindestens eines der Fächer Physik, Chemie oder Biologie muss in EF.1 schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_FS_10 */
	NW_FS_10("NW_FS_10", GostBelegungsfehlerArt.BELEGUNG,
			"Von EF.1 bis Q2.2 müssen entweder zwei Naturwissenschaften oder zwei Fremdsprachen durchgehend gewählt werden. Hierbei sind eine Naturwissenschaft oder zwei Fremdsprachen schriftlich zu belegen. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer.",
			"In EF.1 müssen entweder zwei Naturwissenschaften oder zwei Fremdsprachen belegt werden. Hierbei sind eine Naturwissenschaft oder zwei Fremdsprachen schriftlich zu belegen. Zu den Fremdsprachen zählen auch in einer weiteren Fremdsprache unterrichtete Sachfächer."),

	/** BelegungsfehlerArt NW_FS_11 */
	NW_FS_11("NW_FS_11", GostBelegungsfehlerArt.SCHRIFTLICHKEIT,
			"Zwei Fremdsprachen oder eines von mindestens zwei naturwissenschaftlichen Fächern muss von Q1.1 bis wenigstens Q2.1 schriftlich belegt werden.",
			null),

	/** BelegungsfehlerArt NW_FS_12_INFO */
	NW_FS_12_INFO("NW_FS_12_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Da von EF.1 bis Q2.2 weniger als zwei naturwissenschaftliche Fächer durchgehend belegt wurden, oder kein naturwissenschaftliches Fach schriftlich belegt wurde, liegt ausschließlich ein Sprachenschwerpunkt vor.",
			"Da in EF.1 weniger als zwei Naturwissenschaften belegt, oder keine schriftlich belegt wurden, müssen zwei Fremdsprachen bis Q2.2 durchgehend schriftlich belegt werden."),

	/** BelegungsfehlerArt NW_FS_13_INFO */
	NW_FS_13_INFO("NW_FS_13_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Da von EF.1 bis Q2.2 weniger als zwei Fremdsprachen schriftlich belegt wurden, liegt ausschließlich ein naturwissenschaftlicher Schwerpunkt vor.",
			"Da in EF.1 weniger als zwei Fremdsprachen schriftlich belegt wurden, müssen zwei Naturwissenschaften bis Q2.2 belegt, davon mindestens eine schriftlich belegt werden."),

	/** BelegungsfehlerArt PF_10 */
	PF_10("PF_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Einführungsphase können keine Projektkurse belegt werden.",
			"In EF.1 können keine Projektkurse belegt werden."),

	/** BelegungsfehlerArt PF_11 */
	PF_11("PF_11", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase kann maximal ein Projektkurs belegt werden.",
			null),

	/** BelegungsfehlerArt PF_12 */
	PF_12("PF_12", GostBelegungsfehlerArt.BELEGUNG,
			"Projektkurse können nur dann belegt werden, wenn gleichzeitig oder maximal zwei Halbjahre vorher auch das Leitfach im gleichem Umfang belegt wurde.",
			null),

	/** BelegungsfehlerArt PF_13 */
	PF_13("PF_13", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur belegt werden, wenn in der Qualifikationsphase zeitgleich oder vorab auch sein Leitfach zwei Halbjahre lang belegt wurde.",
			null),

	/** BelegungsfehlerArt PF_14 */
	PF_14("PF_14", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase kann maximal ein Projektkurs in zwei aufeinanderfolgenden Halbjahren belegt werden.",
			null),

	/** BelegungsfehlerArt PF_15 */
	PF_15("PF_15", GostBelegungsfehlerArt.BELEGUNG,
			"Es existiert kein Projektkurs, der als besondere Lernleistung eingebracht werden kann.",
			null),

	/** BelegungsfehlerArt PF_16_INFO */
	PF_16_INFO("PF_16_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Wird der Projektkurs als besondere Lernleistung in das Abitur eingebracht, so zählt er nicht mehr zu den einbringungsfähigen Kursen in Block I.",
			null),

	/** BelegungsfehlerArt PF_17_INFO */
	PF_17_INFO("PF_17_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Ein Projektkurs soll nur im Ausnahmefall abgewählt werden. Bei einem abgewählten Projektkurs werden lediglich die Wochenstunden auf die Laufbahn angerechnet.",
			null),

	/** BelegungsfehlerArt PF_18 */
	PF_18("PF_18", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nicht in der Q2.2 beginnen.",
			null),

	/** BelegungsfehlerArt PF_19 */
	PF_19("PF_19", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann als Leitfach kein anderes Projektkursfach, ein Vertiefungskursfach oder ein Ersatzfach aus dem literarisch künstlerischen Bereich haben.",
			null),

	/** BelegungsfehlerArt PF_25 */
	PF_25("PF_25", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Projektkurs kann nur belegt werden, wenn sein Leitfach ein gültiges Fach in der gymnasialen Oberstufe ist.",
			null),

	/** BelegungsfehlerArt RE_10 */
	RE_10("RE_10", GostBelegungsfehlerArt.BELEGUNG,
			"Religionslehre muss wenigstens von EF.1-Q1.2 durchgehend belegt werden. Als Ersatz kann Philosophie dienen, sofern Philosophie nicht die einzige von EF.1 bis Q2.2 durchgehend belegte Gesellschaftswissenschaft ist. In diesem Fall muss ein weiteres Fach der Gesellschaftswissenschaften als Religionsersatz dienen.",
			"Ein Religionskurs muss in EF.1 belegt werden. Als Ersatz kann Philosophie belegt werden, sofern eine weitere Gesellschaftswissenschaft bis zum Abitur belegt wird."),

	/** BelegungsfehlerArt RE_11 */
	RE_11("RE_11", GostBelegungsfehlerArt.BELEGUNG,
			"Philosophie darf nicht die einzige durchgehend von Q1.1 bis Q2.2 belegte Geisteswissenschaft sein.",
			null),

	/** BelegungsfehlerArt SP_10 */
	SP_10("SP_10", GostBelegungsfehlerArt.BELEGUNG,
			"Sport muss von EF.1 bis Q2.2 belegt werden.",
			"Sport muss in EF.1 belegt werden."),

	/** BelegungsfehlerArt STD_10 */
	STD_10("STD_10", GostBelegungsfehlerArt.BELEGUNG,
			"Der Pflichtunterricht darf 102 Stunden nicht unterschreiten.",
			null),

	/** BelegungsfehlerArt STD_11_INFO */
	STD_11_INFO("STD_11_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Der Pflichtunterricht darf nur in begründeten Ausnahmefällen 102 Stunden unterschreiten.",
			null),

	/** BelegungsfehlerArt SW_1_INFO */
	SW_1_INFO("SW_1_INFO", GostBelegungsfehlerArt.HINWEIS,
			"Programmfehler: Dieser Hinweis ist für eine Gesamtbelegprüfung der Sek II nicht vorgesehen!",
			"Wird Sozialwissenschaften nicht in EF.1 belegt, so muss Sozialwissenschaften in der Qualifikationsphase als Zusatzkurs gewählt werden."),

	/** BelegungsfehlerArt SW_10 */
	SW_10("SW_10", GostBelegungsfehlerArt.BELEGUNG,
			"Sozialwissenschaften muss von EF.1 bis wenigstens Q1.2 oder als Zusatzkurs (in der Regel von Q2.1 bis Q2.2) belegt werden.",
			null),

	/** BelegungsfehlerArt VF_10 */
	VF_10("VF_10", GostBelegungsfehlerArt.BELEGUNG,
			"In der Einführungsphase können maximal vier Vertiefungskurse belegt werden.",
			null),

	/** BelegungsfehlerArt VF_11 */
	VF_11("VF_11", GostBelegungsfehlerArt.BELEGUNG,
			"In der Qualifikationsphase können maximal zwei Vertiefungskurse belegt werden.",
			null),

	/** BelegungsfehlerArt WST_10 */
	WST_10("WST_10", GostBelegungsfehlerArt.BELEGUNG,
			"Die Summe der durchschnittlichen Jahreskursstunden von EF.1 bis Q2.2 darf 100 nicht unterschreiten.",
			null),

	/** BelegungsfehlerArt WST_20 */
	WST_20("WST_20", GostBelegungsfehlerArt.BELEGUNG,
			"Die durchschnittliche Wochenstundenzahl muss in der Einführungsphase mindestens 34 Stunden betragen.",
			null),

	/** BelegungsfehlerArt WST_21 */
	WST_21("WST_21", GostBelegungsfehlerArt.BELEGUNG,
			"Die durchschnittliche Wochenstundenzahl muss in der Qualifikationsphase mindestens 34 Stunden betragen.",
			null),

	/** BelegungsfehlerArt ZK_10 */
	ZK_10("ZK_10", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Zusatzkurs in Geschichte oder Sozialwissenschaften kann nur angewählt werden, wenn das Fach im vorangegangenen Halbjahr nicht belegt wurde.",
			null),

	/** BelegungsfehlerArt ZK_11 */
	ZK_11("ZK_11", GostBelegungsfehlerArt.BELEGUNG,
			"Ein Zusatzkurs in Geschichte oder Sozialwissenschaften muss in zwei aufeinanderfolgenden Halbjahren belegt werden.",
			null),

	/** BelegungsfehlerArt ZK_12 */
	ZK_12("ZK_12", GostBelegungsfehlerArt.BELEGUNG,
			"Zusatzkurse dürfen maximal in zwei aufeinanderfolgenden Halbjahren belegt werden.",
			null),

	/** BelegungsfehlerArt ZK_13 */
	ZK_13("ZK_13", GostBelegungsfehlerArt.BELEGUNG,
			"Zusatzkurse dürfen nur einmal pro Fach belegt werden und können nicht in einem bilingualen Fach gewählt werden.",
			null),

	/** BelegungsfehlerArt ZK_14 */
	ZK_14("ZK_14", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Zusatzkurse in Geschichte werden in diesem Jahrgang nicht angeboten.",
			null),

	/** BelegungsfehlerArt ZK_15 */
	ZK_15("ZK_15", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Zusatzkurse in Sozialwissenschaften werden in diesem Jahrgang nicht angeboten.",
			null),

	/** BelegungsfehlerArt ZK_16 */
	ZK_16("ZK_16", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Der Beginn des Zusatzkurses in Geschichte entspricht nicht der Einstellung in diesem Jahrgang.",
			null),

	/** BelegungsfehlerArt ZK_17 */
	ZK_17("ZK_17", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Der Beginn des Zusatzkurses in Sozialwissenschaften entspricht nicht der Einstellung in diesem Jahrgang.",
			null),

	/** BelegungsfehlerArt ZK_18 */
	ZK_18("ZK_18", GostBelegungsfehlerArt.BELEGUNG,
			"Im Anschluss an zwei Zusatzkursbelegungen darf das Fach nicht weiter belegt werden.",
			null),

	/** BelegungsfehlerArt KOMBI_1 */
	KOMBI_1("KOMBI_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt.",
			"Es wurde eine in diesem Jahrgang nicht erlaubte Fächerkombination gewählt."),

	/** BelegungsfehlerArt KOMBI_2 */
	KOMBI_2("KOMBI_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt.",
			"Es wurde eine in diesem Jahrgang geforderte Fächerkombination nicht erfüllt."),

	/** BelegungsfehlerArt WAEHLBARKEIT_0 */
	WAEHLBARKEIT_0("WAEHLBARKEIT_0", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist.",
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht als Fach der gymnasialen Oberstufe vorhanden ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_1 */
	WAEHLBARKEIT_1("WAEHLBARKEIT_1", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist.",
			"Es wurde ein Fach gewählt, welches in diesem Jahrgang nicht wählbar ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_2 */
	WAEHLBARKEIT_2("WAEHLBARKEIT_2", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist.",
			"Es wurde ein Fach als Grundkurs im Abitur gewählt, welches in diesem Jahrgang nicht als Grundkurs im Abitur wählbar ist."),

	/** BelegungsfehlerArt WAEHLBARKEIT_3 */
	WAEHLBARKEIT_3("WAEHLBARKEIT_3", GostBelegungsfehlerArt.SCHULSPEZIFISCH,
			"Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.",
			"Es wurde ein Fach als Leistungskurs im Abitur gewählt, welches in diesem Jahrgang nicht als Leistungskurs im Abitur wählbar ist.");


	/** Der eindeutige Code des Belegungsfehlers */
	public final @NotNull String code;

	/** Die Art des Fehlers */
	public final @NotNull GostBelegungsfehlerArt art;

	/** Der Text des Fehlers, der bei einer Gesamtprüfung ausgegeben wird */
	public final @NotNull String textGESAMT;

	/** Der alternative Text, der bei der eingeschränkten Prüfung für die EF.1 ausgegeben wird */
	public final @NotNull String textEF1;



	/**
	 * Erstellt einen neuen Belegungsfehler für die Aufzählung (s.o.). Dabei wird ein
	 * Text für die Gesamtprüfung und die EF.1-Prüfung angegeben.
	 *
	 * @param code         der eindeutige Code des Belegungsfehlers
	 * @param art          die Fehlerart (Belegungsfehler, Schriftlichkeit oder Information)
	 * @param textGESAMT   der zugeordnete Text für die Gesamtbelegprüfung oder null
	 * @param textEF1      der zugeordnete Text für die EF.1-Prüfung oder null
	 */
	GostBelegungsfehler(final @NotNull String code, final @NotNull GostBelegungsfehlerArt art, final String textGESAMT, final String textEF1) {
		this.code = code;
		this.art = art;
		this.textGESAMT = (textGESAMT != null) ? textGESAMT : "Programmfehler: Diese Belegungsfehlerart ist für eine Gesamt-Prüfung nicht vorgesehen!";
		this.textEF1 =
				(textEF1 != null) ? textEF1 : "Programmfehler: Diese Belegungsfehlerart ist für eine Prüfung eingeschränkt auf die EF.1 nicht vorgesehen!";
	}


	/**
	 * Gibt zurück, ob es sich bei dem Belegungsfehler nur um eine Information
	 * und nicht um einen "echten" Fehler handelt.
	 *
	 * @return true, falls es sich nur um eine Information handelt, sonst false
	 */
	public boolean istInfo() {
		return (this.art == GostBelegungsfehlerArt.HINWEIS);
	}


	/**
	 * Gibt zurück, ob es sich bei dem Belegungsfehler um einen "echten" Fehler handelt
	 * und nicht nur um eine Information.
	 *
	 * @return true, falls es sich um einen "echten" Fehler handelt, sonst false
	 */
	public boolean istFehler() {
		return (this.art != GostBelegungsfehlerArt.HINWEIS);
	}


	/**
	 * Gibt die Art des Belegungsfehlers zurück.
	 *
	 * @return die Art des Belegungsfehlers
	 */
	public @NotNull GostBelegungsfehlerArt getArt() {
		return art;
	}


	/**
	 * Gibt je nach angegebenener Belegprüfungsart den zugehörigen Text für den Belegungsfehler
	 * zurück.
	 *
	 * @param pruefArt   die Belegprüfungsart
	 *
	 * @return der zugehörige Text des Belegungsfehlers
	 */
	public @NotNull String getText(final @NotNull GostBelegpruefungsArt pruefArt) {
		if (pruefArt.equals(GostBelegpruefungsArt.EF1)) {
			return textEF1;
		}
		return textGESAMT;
	}


	@Override
	public @NotNull String toString() {
		return code;
	}

}
