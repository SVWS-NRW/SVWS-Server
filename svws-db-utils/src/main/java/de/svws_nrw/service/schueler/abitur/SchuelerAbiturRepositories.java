package de.svws_nrw.service.schueler.abitur;

import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturFachRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;

/**
 * Die Repositories, die der {@link SchuelerAbiturService} benötigt.
 *
 * @param benutzer         das Repository für den angemeldeten Benutzer mit den Informationen zur Schule
 * @param schueler         das Repository für die Schüler
 * @param lernabschnitte   das Repository für die Lernabschnitte der Schüler
 * @param abitur           das Repository für die Abiturdaten der Schüler
 * @param abiturFaecher    das Repository für die Abiturdaten zu den Fächern
 * @param faecher          das Repository für die Fächer
 * @param kurse            das Repository für die Kurse
 * @param lehrer           das Repository für die Lehrer
 */
public record SchuelerAbiturRepositories(
		BenutzerAllgemeinRepository benutzer,
		SchuelerRepository schueler,
		SchuelerLernabschnittRepository lernabschnitte,
		SchuelerAbiturRepository abitur,
		SchuelerAbiturFachRepository abiturFaecher,
		FachRepository faecher,
		KurseRepository kurse,
		LehrerRepository lehrer) {
}
