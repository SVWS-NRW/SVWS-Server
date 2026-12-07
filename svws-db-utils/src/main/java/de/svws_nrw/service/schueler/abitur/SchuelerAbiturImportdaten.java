package de.svws_nrw.service.schueler.abitur;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;

/**
 * Die gespeicherten Daten, die für den Import von Abiturdaten benötigt werden. Sie werden für alle Schüler gemeinsam geladen, damit
 * die Anzahl der Datenbankabfragen nicht von der Anzahl der Schüler abhängt.
 *
 * @param idsSchueler      die IDs der vorhandenen Schüler
 * @param lernabschnitte   die aktuellen Lernabschnitte zugeordnet zur ID des Schülers
 * @param faecher          die vorhandenen Fächer zugeordnet zu ihrer ID
 * @param idsKurse         die IDs der vorhandenen Kurse
 * @param idsLehrer        die IDs der vorhandenen Lehrer
 * @param abitur           die bisherigen Abiturdaten zugeordnet zur ID des Schülers
 * @param abiturFaecher    die bisherigen Abiturdaten zu den Fächern zugeordnet zur ID des Schülers
 */
record SchuelerAbiturImportdaten(
		Set<Long> idsSchueler,
		Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte,
		Map<Long, DTOFach> faecher,
		Set<Long> idsKurse,
		Set<Long> idsLehrer,
		Map<Long, DTOSchuelerAbitur> abitur,
		Map<Long, List<DTOSchuelerAbiturFach>> abiturFaecher) {

	/**
	 * Lädt die Daten zu den Requests.
	 *
	 * @param repos      die benötigten Repositories
	 * @param requests   die Requests
	 *
	 * @return die geladenen Daten
	 */
	static SchuelerAbiturImportdaten load(final SchuelerAbiturRepositories repos, final Collection<SchuelerAbiturPutRequest> requests) {
		final List<Long> idsSchueler = requests.stream().map(r -> r.idSchueler).toList();
		return new SchuelerAbiturImportdaten(
				repos.schueler().findMapByIds(idsSchueler).keySet(),
				repos.lernabschnitte().getMapAktuelleBySchuelerIDs(idsSchueler),
				repos.faecher().findMapByIds(getIds(requests, f -> f.idFach)),
				repos.kurse().findMapByIds(getIds(requests, f -> f.idKurs)).keySet(),
				repos.lehrer().existsByIds(getIds(requests, f -> f.idFachlehrer)),
				repos.abitur().getListBySchuelerIds(idsSchueler).stream().collect(Collectors.toMap(a -> a.Schueler_ID, a -> a)),
				repos.abiturFaecher().getListBySchuelerIds(idsSchueler).stream().collect(Collectors.groupingBy(f -> f.Schueler_ID)));
	}

	private static List<Long> getIds(final Collection<SchuelerAbiturPutRequest> requests, final Function<SchuelerAbiturFachPutRequest, Long> getId) {
		return requests.stream().flatMap(r -> r.faecher.stream()).map(getId).filter(Objects::nonNull).distinct().toList();
	}

}
