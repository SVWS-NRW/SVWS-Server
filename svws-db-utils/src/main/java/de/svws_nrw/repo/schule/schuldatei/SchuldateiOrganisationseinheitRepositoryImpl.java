package de.svws_nrw.repo.schule.schuldatei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.repo.RepositoryBaseImpl;
import de.svws_nrw.repo.RepositoryException;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Organisationseinheiten des von der Schule abgerufenen Standes der Schuldatei.
 * Da der Schlüssel die Schulnummer ist, wird beim Anlegen keine neue ID vergeben.
 */
public final class SchuldateiOrganisationseinheitRepositoryImpl extends RepositoryBaseImpl<DTOSchuldateiOrganisationseinheit, String>
		implements SchuldateiOrganisationseinheitRepository {

	/**
	 * Die Anzahl der Zeilen je INSERT-Anweisung. Eine Messung mit MariaDB 10.7 ergab, dass die Dauer bis etwa 250 Zeilen je Anweisung deutlich sinkt
	 * und danach fast gleich bleibt. 250 Zeilen mit 6 Spalten sind 1500 Parameter und liegen damit weit unter der Grenze von MariaDB (65535).
	 */
	public static final int BLOCK_SIZE = 250;

	/**
	 * Die ungefähre maximale Länge des Textes (JSON) je INSERT-Anweisung in Zeichen. Eine Zeile hat im Mittel 3,5 KB und höchstens etwa 12 KB, die
	 * Grenze verhindert bei ungewöhnlich großen Zeilen eine Anweisung, die die maximale Paketgröße von MariaDB (max_allowed_packet, Standard 16 MB)
	 * überschreitet, auch wenn der Administrator den Wert verkleinert hat.
	 */
	private static final long BLOCK_MAX_LENGTH = 1_000_000L;

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuldateiOrganisationseinheitRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuldateiOrganisationseinheit.class);
	}

	@Override
	protected Object[] mapIdToParameter(final String schulnummer) {
		return new Object[] { schulnummer };
	}

	@Override
	public List<DTOSchuldateiOrganisationseinheit> findByArt(final long art) {
		return conn.queryList(DTOSchuldateiOrganisationseinheit.QUERY_BY_ART, DTOSchuldateiOrganisationseinheit.class, art);
	}

	@Override
	public void insertAll(final Collection<DTOSchuldateiOrganisationseinheit> entities) {
		if (entities.isEmpty()) {
			return;
		}
		// Der Name der Tabelle und der Spalten kommt aus dem Schema der Datenbank und wird in die SQL-Anweisung übernommen, alle Werte werden
		// als Parameter eines PreparedStatements übergeben. Es gibt keine Eingabe, die in die Anweisung selbst gelangt.
		final String table = Schema.tab_Schuldatei_Organisationseinheiten.name();
		final List<String> columns = List.of(Schema.tab_Schuldatei_Organisationseinheiten.col_schulnummer.name(), Schema.tab_Schuldatei_Organisationseinheiten.col_art.name(),
				Schema.tab_Schuldatei_Organisationseinheiten.col_schulnummerSchulaufsicht.name(), Schema.tab_Schuldatei_Organisationseinheiten.col_schulnummerObereSchulaufsicht.name(),
				Schema.tab_Schuldatei_Organisationseinheiten.col_schulnummerTraeger.name(), Schema.tab_Schuldatei_Organisationseinheiten.col_json.name());
		final List<Object[]> rows = new ArrayList<>(entities.size());
		for (final DTOSchuldateiOrganisationseinheit entity : entities) {
			rows.add(new Object[] { entity.schulnummer, entity.art, entity.schulnummerSchulaufsicht, entity.schulnummerObereSchulaufsicht, entity.schulnummerTraeger, entity.json });
		}
		int first = 0;
		long length = 0;
		for (int i = 0; i < rows.size(); i++) {
			final long rowLength = ((String) rows.get(i)[5]).length();
			// Ein Block endet bei der maximalen Anzahl an Zeilen oder bevor der Text der Anweisung die maximale Größe überschreitet
			if ((i > first) && (((i - first) >= BLOCK_SIZE) || ((length + rowLength) > BLOCK_MAX_LENGTH))) {
				insertBlock(table, columns, rows, first, i - 1);
				first = i;
				length = 0;
			}
			length += rowLength;
		}
		insertBlock(table, columns, rows, first, rows.size() - 1);
	}

	/**
	 * Legt die Zeilen eines Blocks mit einer einzigen mehrzeiligen INSERT-Anweisung an.
	 *
	 * @param table     der Name der Tabelle
	 * @param columns   die Namen der Spalten
	 * @param rows      alle Zeilen
	 * @param first     der Index der ersten Zeile des Blocks
	 * @param last      der Index der letzten Zeile des Blocks
	 *
	 * @throws RepositoryException   falls die Zeilen nicht angelegt werden können
	 */
	private void insertBlock(final String table, final List<String> columns, final List<Object[]> rows, final int first, final int last) {
		try {
			conn.transactionInsertRangeNativeOrThrow(table, columns, rows, first, last);
		} catch (final DBException e) {
			throw new RepositoryException("Fehler beim Anlegen der Organisationseinheiten der Schuldatei (Zeilen " + (first + 1) + " bis " + (last + 1) + " von " + rows.size() + ")", e);
		}
	}

	@Override
	public void deleteAll() {
		if (conn.transactionExecuteDelete("DELETE FROM DTOSchuldateiOrganisationseinheit") == Integer.MIN_VALUE) {
			throw new RepositoryException("Fehler beim Löschen der Entitäten vom Typ " + entityClass.getCanonicalName());
		}
	}

}
