package de.svws_nrw.service.kurse;

/**
 * Die Fachwahl eines Schülers in der Laufbahnplanung der gymnasialen Oberstufe im Halbjahr seines Lernabschnitts.
 *
 * @param kursart       die Kursart der Fachwahl im Halbjahr (M, S, LK, ZK oder AT) oder null
 * @param abiturfach    das Abiturfach oder null
 */
record KursSchuelerZuordnungFachwahl(String kursart, Integer abiturfach) {
	// nur Datenhaltung
}
