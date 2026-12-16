package de.svws_nrw.service.kurse;

import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;

/**
 * Die Repositories für den {@link KursSchuelerZuordnungService}.
 *
 * @param kurseRepository                   das Repository für die Kurse
 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
 * @param schuelerRepository                das Repository für die Schüler
 * @param klassenRepository                 das Repository für die Klassen
 * @param jahrgangRepository                das Repository für die Jahrgänge
 * @param fachRepository                    das Repository für die Fächer
 * @param fachbelegungenRepository          das Repository für die Fachwahlen der Laufbahnplanung in der gymnasialen Oberstufe
 */
public record KursSchuelerZuordnungRepositories(
		KurseRepository kurseRepository,
		SchuljahresabschnitteRepository schuljahresabschnitteRepository,
		SchuelerLernabschnittRepository lernabschnittRepository,
		SchuelerLeistungsdatenRepository leistungsdatenRepository,
		SchuelerRepository schuelerRepository,
		KlassenRepository klassenRepository,
		JahrgangRepository jahrgangRepository,
		FachRepository fachRepository,
		GostSchuelerFachbelegungenRepository fachbelegungenRepository
) { }
