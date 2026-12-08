package de.svws_nrw.data.schueler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.schueler.Sprachendaten;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.mapper.schueler.sprachenfolge.SchuelerSprachenfolgeMapper;
import de.svws_nrw.mapper.schueler.sprachpruefung.SchuelerSprachpruefungMapper;


/**
 * Diese Klasse stellt Hilfsmethoden für den Zugriff auf Informationen
 * von Schülern zur Verfügung.
 */
public final class DBUtilsSchueler {

	private DBUtilsSchueler() {
		throw new IllegalStateException("Instantiation of " + DBUtilsSchueler.class.getName() + " not allowed");
	}

	private static Sprachendaten mapSprachendaten(final long idSchueler, final List<DTOSchuelerSprachenfolge> dtoSprachbelegungen,
			final List<DTOSchuelerSprachpruefungen> dtoSprachpruefungen) {
		final var sprachendaten = new Sprachendaten();
		sprachendaten.schuelerID = idSchueler;
		dtoSprachbelegungen.stream()
				.filter(dtoSprachbelegung -> dtoSprachbelegung.ASDJahrgangVon != null)
				.map(SchuelerSprachenfolgeMapper.INSTANCE::toApi)
				.forEach(sprachendaten.belegungen::add);
		dtoSprachpruefungen.stream()
				.filter(DBUtilsSchueler::isRelevanteSprachpruefung)
				.map(SchuelerSprachpruefungMapper.INSTANCE::toApi)
				.forEach(sprachendaten.pruefungen::add);
		return sprachendaten;
	}

	private static boolean isRelevanteSprachpruefung(final DTOSchuelerSprachpruefungen dtoSprachpruefung) {
		return (dtoSprachpruefung.Sprache != null) && (dtoSprachpruefung.Anspruchsniveau != null)
				&& (Boolean.TRUE.equals(dtoSprachpruefung.IstHSUPruefung) || Boolean.TRUE.equals(dtoSprachpruefung.IstFeststellungspruefung));
	}

	/**
	 * Bestimmt die Sprachbelegungen (Sprachenfolge) und die Sprachprüfungen für den Schüler mit der angegebenen ID aus
	 * den entsprechenden Tabellen in der Datenbank.
	 *
	 * @param conn   die Datenbank-Verbindung
	 * @param id     die ID des Schülers
	 *
	 * @return die Sprachendaten
	 */
	public static Sprachendaten getSchuelerSprachendaten(final DBEntityManager conn, final long id) {
		// Lese die Sprachbelegungen (Sprachenfolge) und die Sprachprüfungen aus der Datenbank ein
		final List<DTOSchuelerSprachenfolge> dtoSprachenfolge =
				conn.queryList(DTOSchuelerSprachenfolge.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, id);
		final List<DTOSchuelerSprachpruefungen> dtoSprachpruefungen =
				conn.queryList(DTOSchuelerSprachpruefungen.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachpruefungen.class, id);
		// ... und gibt sie als Sprachendaten-Objekt zurück.
		return mapSprachendaten(id, dtoSprachenfolge, dtoSprachpruefungen);
	}

	/**
	 * Bestimmt die Sprachbelegungen (Sprachenfolge) und die Sprachprüfungen für die Schüler mit der angegebenen IDs aus
	 * den entsprechenden Tabellen in der Datenbank.
	 *
	 * @param conn   die Datenbank-Verbindung
	 * @param ids    die IDs der Schüler
	 *
	 * @return die Sprachendaten der Schüler
	 */
	public static List<Sprachendaten> getSchuelerSprachendaten(final DBEntityManager conn, final List<Long> ids) {
		// Lese die Sprachbelegungen (Sprachenfolge) und die Sprachprüfungen aus der Datenbank ein
		final Map<Long, List<DTOSchuelerSprachenfolge>> mapSprachenfolgen =
				conn.queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, ids).stream()
						.collect(Collectors.groupingBy(f -> f.Schueler_ID, Collectors.toList()));
		final Map<Long, List<DTOSchuelerSprachpruefungen>> mapSprachpruefungen =
				conn.queryList(DTOSchuelerSprachpruefungen.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachpruefungen.class, ids).stream()
						.collect(Collectors.groupingBy(f -> f.Schueler_ID, Collectors.toList()));
		// ... und gibt sie als Sprachendaten-Objekte zurück.
		return ids.stream()
				.map(id -> mapSprachendaten(id, mapSprachenfolgen.getOrDefault(id, List.of()), mapSprachpruefungen.getOrDefault(id, List.of())))
				.collect(Collectors.toCollection(ArrayList::new));
	}

}
