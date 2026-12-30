package de.svws_nrw.db.utils.schema;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.dto.current.schema.DTOSchemaStatus;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import jakarta.persistence.PersistenceException;

/**
 * Diese Klasse stellt Methoden für den Export in eine SQLite-Datenbank und
 * den Import aus einer SQLite-Datenbank zur Verfügung.
 */
public class DBBackupManager {

	/** Der Schema-Manager, welcher für den Import bzw. Export verwendet wird */
	private final DBSchemaManager schemaManager;

	/** Ein Logger, um die Abläufe bei dem Update-Prozess zu loggen */
	private final Logger logger;

	/**
	 * Erzeugt einen neuen {@link DBBackupManager}.
	 *
	 * @param schemaManager   der Schema-Manager, welcher verwendet wird
	 */
	DBBackupManager(final DBSchemaManager schemaManager) {
		this.schemaManager = schemaManager;
		this.logger = schemaManager.getLogger();
	}


	/**
	 * Diese Methode führt einen import dieser SQLite-Datenbank
	 * in die SVWS-Datenbank aus. Das Schema in der Zieldatenbank wird dabei neu angelegt
	 *
	 * @param tgtConfig            die Datenbank-Konfiguration für den Zugriff auf die SVWS-Server-Datenbank
	 * @param tgtRootUser          der Benutzername des Benutzers der mit den benötigten root-Rechten zur Schema-Verwaltung ausgestattet ist
	 * @param tgtRootPW            das root-Kennwort für den Zugriff auf die Zieldatenbank
	 * @param maxUpdateRevision    die Revision, bis zu welcher die Zieldatenbank aktualisiert wird
	 * @param devMode              gibt an, ob auch Schema-Revision erlaubt werden, die nur für Entwickler zur Verfügung stehen
	 * @param logger               ein Logger, welcher den Export loggt.
	 *
	 * @return true, falls der Import erfolgreich durchgeführt wurde
	 *
	 * @throws DBSourceException   falls die Quell-Datenbank nicht verwendet werden kann. Das Ziel-Schema wurde dann nicht verändert.
	 */
	public boolean importDB(final DBConfig tgtConfig, final String tgtRootUser, final String tgtRootPW, final long maxUpdateRevision, final boolean devMode,
			final Logger logger) throws DBSourceException {
		final DBEntityManager conn = schemaManager.getConnection();
		boolean success = true;
		final long timeStart = System.currentTimeMillis();
		logger.logLn("Exportiere aus der SQLite-Datenbank " + conn.getDBLocation());
		logger.modifyIndent(2);
		final String tgtSchema = tgtConfig.getDBSchema();
		if ((tgtSchema == null) || "".equals(tgtSchema.trim())) {
			logger.logLn("-> Import fehlgeschlagen! (Schemaname darf nicht null oder leer sein)");
			logger.modifyIndent(-2);
			return false;
		}
		final long revision = readSourceRevision(conn, logger);
		if (!SVWSKonfiguration.get().lockSchema(tgtSchema)) {
			logger.logLn("-> Import fehlgeschlagen! (Schema ist aktuell gesperrt und kann daher nicht überschrieben werden)");
			logger.modifyIndent(-2);
			return false;
		}

		try {
			if (((tgtConfig.getDBDriver() == DBDriver.MARIA_DB) || (tgtConfig.getDBDriver() == DBDriver.MYSQL)) && ("root".equals(tgtConfig.getUsername()))) {
				throw new DBException("Der Benutzer \"root\" ist kein zulässiger SVWS-Admin-Benutzer für MYSQL / MARIA_DB");
			}

			if ((tgtConfig.getDBDriver() == DBDriver.MSSQL) && ("sa".equals(tgtConfig.getUsername()))) {
				throw new DBException("Der Benutzer \"sa\" ist kein zulässiger SVWS-Admin-Benutzer für MS SQL Server");
			}

			if (!DBRootManager.recreateDB(tgtConfig, tgtRootUser, tgtRootPW, logger)) {
				throw new DBException("Fehler beim Anlegen des Schemas und des Admin-Benutzers");
			}

			importDBInternal(conn, revision, tgtConfig, maxUpdateRevision, devMode, logger);

			logger.logLn("-> Speicherbelegung (frei/verfügbar/gesamt): " + (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G");
			logger.logLn("-> Import erfolgreich in " + ((System.currentTimeMillis() - timeStart) / 1000.0) + " Sekunden abgeschlossen.");
		} catch (final DBException e) {
			logger.logLn("-> Import fehlgeschlagen! (" + e.getMessage() + ")");
			success = false;
		} finally {
			if (!SVWSKonfiguration.get().unlockSchema(tgtSchema)) {
				logger.logLn("-> Fehler beim Freigeben des Datenbank-Schemas. Schema ist nicht gesperrt - dies wird an dieser Stelle nicht erwartet!");
				success = false;
			}
		}

		logger.modifyIndent(-2);
		return success;
	}


	/**
	 * Diese Methode führt einen import dieser SQLite-Datenbank in die SVWS-Datenbank aus.
	 * Das Schema in der Zieldatenbank wird dabei komplett geleert und die Tabellen, etc. werden
	 * neu angelegt.
	 *
	 * @param tgtConfig            die Datenbank-Konfiguration für den Zugriff auf die SVWS-Server-Datenbank
	 * @param maxUpdateRevision    die Revision, bis zu welcher die Zieldatenbank aktualisiert wird
	 * @param devMode              gibt an, ob auch Schema-Revision erlaubt werden, die nur für Entwickler zur Verfügung stehen
	 * @param logger               ein Logger, welcher den Export loggt.
	 *
	 * @return true, falls der Import erfolgreich durchgeführt wurde
	 *
	 * @throws DBSourceException   falls die Quell-Datenbank nicht verwendet werden kann. Das Ziel-Schema wurde dann nicht verändert.
	 */
	public boolean importDBInto(final DBConfig tgtConfig, final long maxUpdateRevision, final boolean devMode, final Logger logger)
			throws DBSourceException {
		final DBEntityManager conn = schemaManager.getConnection();
		boolean success = true;
		final long timeStart = System.currentTimeMillis();
		logger.logLn("Exportiere aus der SQLite-Datenbank " + conn.getDBLocation());
		logger.modifyIndent(2);
		final String tgtSchema = tgtConfig.getDBSchema();
		if ((tgtSchema == null) || "".equals(tgtSchema.trim())) {
			logger.logLn("-> Import fehlgeschlagen! (Schemaname darf nicht null oder leer sein)");
			logger.modifyIndent(-2);
			return false;
		}
		final long revision = readSourceRevision(conn, logger);
		if (!SVWSKonfiguration.get().lockSchema(tgtSchema)) {
			logger.logLn("-> Import fehlgeschlagen! (Schema ist aktuell gesperrt und kann daher nicht überschrieben werden)");
			logger.modifyIndent(-2);
			return false;
		}

		try (DBEntityManager tgtConn = Benutzer.create(tgtConfig).getEntityManager()) {
			final DBSchemaManager tgtManager = DBSchemaManager.create(tgtConn, true, logger);
			if (!tgtManager.dropSVWSSchema()) {
				throw new DBException("Fehler beim Leeren des Schemas der Ziel-Datenbank.");
			}

			importDBInternal(conn, revision, tgtConfig, maxUpdateRevision, devMode, logger);

			logger.logLn("-> Speicherbelegung (frei/verfügbar/gesamt): " + (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G");
			logger.logLn("-> Import erfolgreich in " + ((System.currentTimeMillis() - timeStart) / 1000.0) + " Sekunden abgeschlossen.");
		} catch (final DBException e) {
			logger.logLn("-> Import fehlgeschlagen! (" + e.getMessage() + ")");
			success = false;
		} finally {
			if (!SVWSKonfiguration.get().unlockSchema(tgtSchema)) {
				logger.logLn("-> Fehler beim Freigeben des Datenbank-Schemas. Schema ist nicht gesperrt - dies wird an dieser Stelle nicht erwartet!");
				success = false;
			}
		}

		logger.modifyIndent(-2);
		return success;
	}


	/**
	 * Bestimmt die Revision der Quell-Datenbank und prüft dabei, ob es sich um eine SVWS-Datenbank handelt, welche dieser Server verarbeiten kann.
	 *
	 * @param conn     die Verbindung zur Quell-Datenbank
	 * @param logger   ein Logger, welcher den Import loggt.
	 *
	 * @return die Revision der Quell-Datenbank
	 *
	 * @throws DBSourceException   falls die Quell-Datenbank nicht verwendet werden kann
	 */
	private static long readSourceRevision(final DBEntityManager conn, final Logger logger) throws DBSourceException {
		logger.logLn("-> Bestimme die Revision der QuellDatenbank...");
		DTOSchemaStatus version;
		try {
			version = conn.querySingle(DTOSchemaStatus.class);
		} catch (@SuppressWarnings("unused") final PersistenceException e) {
			version = null;
		}
		String error = null;
		if ((version == null) || (version.Revision < 0)) {
			error = "Die Quell-Datenbank ist keine SVWS-Datenbank.";
		} else if (version.Revision > SchemaRevisionen.maxDeveloperRevision.revision) {
			error = "Die Quell-Datenbank hat die Revision %d. Dieser Server unterstützt nur Revisionen bis %d."
					.formatted(version.Revision, SchemaRevisionen.maxDeveloperRevision.revision);
		}
		if (error != null) {
			logger.logLn("-> Import fehlgeschlagen! (" + error + " Das Ziel-Schema wurde nicht verändert.)");
			logger.modifyIndent(-2);
			throw new DBSourceException(error);
		}
		logger.logLn("   - Revision " + version.Revision);
		return version.Revision;
	}


	/**
	 * Diese Methode führt einen import dieser SQLite-Datenbank in die übergebene SVWS-Datenbank aus.
	 * Das Schema in der Zieldatenbank wird dabei neu angelegt und muss beim Aufruf dieser Methode leer sein!
	 * Das Zielschema sollte zudem bereits in der SVWS-Kofniguration gespert sein.
	 *
	 * @param conn                 die Verbindung zur Quell-Datenbank
	 * @param revision             die Revision der Quell-Datenbank
	 * @param tgtConfig            die Datenbank-Konfiguration für den Zugriff auf die SVWS-Server-Datenbank
	 * @param maxUpdateRevision    die Revision, bis zu welcher die Zieldatenbank aktualisiert wird
	 * @param devMode              gibt an, ob auch Schema-Revision erlaubt werden, die nur für Entwickler zur Verfügung stehen
	 * @param logger               ein Logger, welcher den Export loggt.
	 *
	 * @throws DBException falls ein Fehler beim Import auftritt
	 */
	private void importDBInternal(final DBEntityManager conn, final long revision, final DBConfig tgtConfig, final long maxUpdateRevision,
			final boolean devMode, final Logger logger) throws DBException {
		logger.log("-> Verbinde zum Ziel-Schema...");
		final Benutzer tgtUser = Benutzer.create(tgtConfig);
		try (DBEntityManager tgtConn = tgtUser.getEntityManager()) {
			if (tgtConn == null) {
				logger.logLn(0, " [Fehler]");
				logger.log(LogLevel.ERROR, "Fehler bei der Erstellung der Datenbank-Verbindung (driver='" + tgtConfig.getDBDriver() + "', schema='"
						+ tgtConfig.getDBSchema() + "', location='" + tgtConfig.getDBLocation() + "', user='" + tgtConfig.getUsername() + "')"
						+ System.lineSeparator());
				throw new DBException("Fehler beim Verbinden zur Zieldatenbank");
			}
			final DBSchemaManager tgtManager = DBSchemaManager.create(tgtConn, true, logger);
			if (tgtManager == null) {
				logger.logLn(0, " [Fehler]");
				throw new DBException("Fehler beim Verbinden zur Zieldatenbank");
			}
			logger.logLn(0, " [OK]");
			logger.logLn("  Datenbank-Verbindung erfolgreich aufgebaut (driver='" + tgtConfig.getDBDriver() + "', schema='" + tgtConfig.getDBSchema()
					+ "', location='" + tgtConfig.getDBLocation() + "', user='" + tgtConfig.getUsername() + "')");

			tgtManager.createSVWSSchema(tgtConn, revision, false, false);

			boolean result = true;
			logger.logLn("-> Kopiere die Daten aus der Quell-DB in die Ziel-DB...");
			logger.modifyIndent(2);
			expimpCopyFrom(tgtManager, revision);
			logger.modifyIndent(-2);
			logger.logLn("[OK]");

			logger.logLn("-> Erstelle die Trigger in der Ziel-DB bei der Revision " + revision);
			logger.modifyIndent(2);
			String error = "";
			try {
				tgtConn.transactionBegin();
				result = DBSchemaManager.createAllTrigger(tgtConn, logger, revision, true);
				if (result) {
					tgtConn.transactionCommit();
				}
			} catch (final Exception e) {
				error = "Fehler bei der Transaktion: " + e.getMessage();
				result = false;
			} finally {
				tgtConn.transactionRollback();
			}
			logger.modifyIndent(-2);
			if (!result) {
				logger.logLn(" [Fehler]");
				logger.logLn(error);
				throw new DBException("Fehler beim Erstellen der Trigger bei der Revision " + revision);
			}
			logger.logLn("[OK]");

			if (maxUpdateRevision != 0) {
				logger.logLn("-> Aktualisiere die Ziel-DB ggf. auf die " + ((maxUpdateRevision < 0) ? "neueste " : "") + "DB-Revision"
						+ ((maxUpdateRevision > 0) ? " " + maxUpdateRevision : "") + "...");
				logger.modifyIndent(2);
				result = tgtManager.updater.update(tgtConn, (maxUpdateRevision < 0) ? -1 : maxUpdateRevision, devMode, false);
				logger.modifyIndent(-2);
				if (!result) {
					logger.logLn("[Fehler]");
					throw new DBException("Fehler beim Aktualsieren der Ziel-DB");
				}
				logger.logLn("[OK]");
			}
		} catch (final Exception e) {
			final DBException result = (e instanceof final DBException de) ? de : new DBException("Unbekannter Fehler aufgetreten.");
			SVWSKonfiguration.get().deactivateSchema(SVWSKonfiguration.get().getSchemanameCaseConfig(tgtConfig.getDBSchema()));
			throw result;
		}
		// Falls das Schema deaktiviert wurde, dann hebe die Deaktivierung wieder auf
		SVWSKonfiguration.get().activateSchema(SVWSKonfiguration.get().getSchemanameCaseConfig(tgtConfig.getDBSchema()));
	}


	/**
	 * Diese Methode führt einen Export von der SVWS-Datenbank in die SQLite-Datenbank
	 * mit dem angegebenen Dateinamen aus.
	 *
	 * @param filename    der Dateiname für die SQLite-Datenbank
	 * @param logger      ein Logger, welcher den Export loggt.
	 *
	 * @return true, falls der Export erfolgreich durchgeführt wurde
	 */
	public boolean exportDB(final String filename, final Logger logger) {
		final DBEntityManager conn = schemaManager.getConnection();
		final DBConfig tgtConfig = new DBConfig(PersistenceUnits.SVWS_ROOT, DBDriver.SQLITE, filename, null, false, null, null, true, true);

		boolean success = true;
		final long timeStart = System.currentTimeMillis();
		logger.logLn("Exportiere von in die SQLite-Datenbank " + filename);
		logger.modifyIndent(2);
		DBSchemaManager tgtManager = null;
		try {
			if (!DBRootManager.recreateDB(tgtConfig, null, null, logger)) {
				throw new DBException("Fehler beim Anlegen des Schemas in der SQlite-Export-Datei");
			}

			logger.log("-> Verbinde zur SQLite-Export-Datenbank...");
			try (DBEntityManager tgtConn = Benutzer.create(tgtConfig).getEntityManager()) {
				if (tgtConn == null) {
					logger.logLn(0, " [Fehler]");
					logger.log(LogLevel.ERROR, "Fehler bei der Erstellung der Datenbank-Verbindung (driver='" + tgtConfig.getDBDriver() + "', location='"
							+ tgtConfig.getDBLocation() + "', user='" + tgtConfig.getUsername() + "')" + System.lineSeparator());
					throw new DBException("Fehler beim Verbinden zur SQLite-Export-Datenbank");
				}
				tgtManager = DBSchemaManager.create(tgtConn, true, logger);
				if (tgtManager == null) {
					logger.logLn(0, " [Fehler]");
					throw new DBException("Fehler beim Verbinden zur SQLite-Export-Datenbank");
				}
				logger.logLn(0, " [OK]");
				logger.logLn("  Datenbank-Verbindung erfolgreich aufgebaut (driver='" + tgtConfig.getDBDriver() + "', location='"
						+ tgtConfig.getDBLocation() + "', user='" + tgtConfig.getUsername() + "')");

				logger.logLn("-> Bestimme die Revision der QuellDatenbank...");
				logger.modifyIndent(2);
				final DTOSchemaStatus version = conn.querySingle(DTOSchemaStatus.class);
				logger.logLn(" - Revision " + version.Revision);
				logger.modifyIndent(-2);

				tgtManager.createSVWSSchema(tgtConn, version.Revision, false, false);

				boolean result = true;
				logger.logLn("-> Kopiere die Daten aus der Quell-DB in die Ziel-DB...");
				logger.modifyIndent(2);
				expimpCopyFrom(tgtManager, version.Revision);
				logger.modifyIndent(-2);
				logger.logLn("[OK]");

				logger.logLn("-> Erstelle die Trigger in der Ziel-DB bei der Revision " + version.Revision);
				logger.modifyIndent(2);
				String error = "";
				try {
					tgtConn.transactionBegin();
					result = DBSchemaManager.createAllTrigger(tgtConn, logger, version.Revision, true);
					if (result) {
						tgtConn.transactionCommit();
					}
				} catch (final Exception e) {
					error = "Fehler bei der Transaktion: " + e.getMessage();
					result = false;
				} finally {
					tgtConn.transactionRollback();
				}
				logger.modifyIndent(-2);
				if (!result) {
					logger.logLn(" [Fehler]");
					logger.logLn(error);
					throw new DBException("Fehler beim Erstellen der Trigger bei der Revision " + version.Revision);
				}
				logger.logLn("[OK]");

				logger.logLn("-> Speicherbelegung (frei/verfügbar/gesamt): " + (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
						+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
						+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G");
				logger.logLn("-> Export erfolgreich in " + ((System.currentTimeMillis() - timeStart) / 1000.0) + " Sekunden abgeschlossen.");
			}
		} catch (final DBException e) {
			logger.logLn("-> Export fehlgeschlagen! (" + e.getMessage() + ")");
			success = false;
		}
		logger.modifyIndent(-2);
		return success;
	}


	/**
	 * Schreibt mithilfe des Schema-Managers für die Ziel-Datenbank die übergebenen Datensätze in die angegebene Tabelle.
	 *
	 * @param tgtManager   der Schema-Manager für die Ziel-Datenbank
	 * @param entities     die zu schreibenden Datensätze
	 * @param tab          die Tabelle
	 * @param rev          die Revision der Tabelle
	 *
	 * @throws DBException   wenn ein Verbindungsfehler auftritt
	 */
	@SuppressWarnings("resource")
	private void writeEntities(final DBSchemaManager tgtManager, final List<Object[]> entities, final SchemaTabelle tab, final long rev) throws DBException {
		// Schreibe die Datensätze in die Zieltabelle
		logger.logLn("- Schreibe " + entities.size() + " Datensätze: ");
		logger.modifyIndent(2);
		final DBEntityManager tgtConn = tgtManager.getConnection();
		// Versuche zunächst in Blöcken von maxRangeSize Datensätzen zu schreiben, diese werden je nach Erfolg später noch unterteilt...
		int write_errors = 0;
		final LinkedList<Map.Entry<Integer, Integer>> ranges = new LinkedList<>();
		final int maxRangeSize = 100;
		for (int i = 0; i <= ((entities.size() - 1) / maxRangeSize); i++) {
			final int first = i * maxRangeSize;
			int last = ((i + 1) * maxRangeSize) - 1;
			if (last >= entities.size()) {
				last = entities.size() - 1;
			}
			ranges.add(Map.entry(first, last));
		}
		while (!ranges.isEmpty()) {
			final Map.Entry<Integer, Integer> range = ranges.removeFirst();
			final List<String> colnames = tab.getSpalten(rev).stream().map(col -> col.name()).toList();
			if (tgtConn.insertRangeNativeUnprepared(tab.name(), colnames, entities, range.getKey(), range.getValue(), 1000000)) {
				if (range.getKey().equals(range.getValue())) {
					logger.logLn("Datensatz " + range.getKey() + " erfolgreich geschrieben. (Freier Speicher: "
							+ (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
							+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
							+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G)");
				} else {
					logger.logLn("Datensätze " + range.getKey() + "-" + range.getValue() + " erfolgreich geschrieben. (Freier Speicher: "
							+ (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
							+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
							+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G)");
				}
			} else {
				if (range.getKey().equals(range.getValue())) {
					logger.logLn(LogLevel.ERROR, "Datensatz " + range.getKey() + " konnte nicht geschrieben werden - Datensatz wird übersprungen.");
					logger.logLn(LogLevel.ERROR, "[FEHLER] " + entities.get(range.getKey()));
					write_errors++;
				} else {
					logger.logLn("Datensätze " + range.getKey() + "-" + range.getValue()
							+ " konnten nicht geschrieben werden geschrieben - Teile den Block auf und versuche die Teilblöcke zu schreiben.");
					// Teile den Block auf
					int step = ((range.getValue() - range.getKey()) + 1) / 10;
					if (step < 1) {
						step = 1;
					}
					for (int last = range.getValue(); last >= range.getKey(); last -= step) {
						final int first = (last - step) + 1;
						ranges.addFirst(Map.entry((first >= range.getKey()) ? first : range.getKey(), last));
					}
				}
			}
		}
		logger.modifyIndent(-2);
		logger.logLn("" + (entities.size() - write_errors) + " Datensätze geschrieben, " + write_errors + " fehlerhafte Datensätze übersprungen.");
		logger.modifyIndent(-2);
	}


	/**
	 * Kopiert die Daten von dem Schema-Managers in das Schema des angegebenen Ziel-Schema-Managers.
	 * Die Schema-Revisionen von Quelle und Ziel müssen übereinstimmen.
	 *
	 * @param tgtManager   der Schema-Manager der Ziel-Datenbank
	 * @param rev          die gemeinsame Revision der beiden Schemata
	 *
	 * @throws DBException   wenn ein Verbindungsfehler auftritt
	 */
	private void expimpCopyFrom(final DBSchemaManager tgtManager, final long rev) throws DBException {
		// Durchwandere alle Tabellen in der geeigneten Reihenfolge, so dass Foreign-Key-Constraints erfüllt werden
		for (final SchemaTabelle tab : Schema.getTabellen(rev)) {
			// Prüfe, ob die Tabelle bei dem Import/Export beachtet werden soll, wenn nicht dann übespringe sie
			if (!tab.importExport()) {
				continue;
			}
			// Spezialfall vor Revision 34 - In Tabelle Kurs_Schueler gibt es in den Backups noch keine Spalte Leistung-ID... Der Inhalt wird aber in Revision rekonstruiert
			if (("Kurs_Schueler".equals(tab.name())) && (rev < 34)) {
				continue;
			}

			final DBEntityManager srcConn = schemaManager.getConnection();
			logger.logLn("Tabelle " + tab.name() + ":");
			logger.modifyIndent(2);

			// Lese alle Datensätze aus der Quell-Tabelle
			logger.log("- Lese Datensätze: ");
			final String sql;
			// Prüfe auf Spezialfall für Backups basierend auf frühen Migrationenn vor Implementierung von DB-Revision 43 im SVWS-Server
			if ((rev < 43) && (this.schemaManager.getConnection().getDBDriver() == DBDriver.SQLITE)
					&& (("LehrerLehramtFachr".equals(tab.name())) || ("LehrerLehramtLehrbef".equals(tab.name())))
					&& !this.schemaManager.getSchemaStatus().hasColumn(tab.name(), "LehramtKrz")) {
				sql = tab.getSpalten(rev).stream()
						.map(t -> {
							if ("LehramtKrz".equals(t.name())) {
								return "'' AS " + t.name();
							}
							return t.name();
						})
						.collect(Collectors.joining(", ", "SELECT ", " FROM " + tab.name()));
			} else {
				// Normaler Fall
				sql = tab.getSpalten(rev).stream()
						.map(t -> t.name())
						.collect(Collectors.joining(", ", "SELECT ", " FROM " + tab.name()));
			}
			final List<Object[]> entities = srcConn.query(sql);
			if (entities == null) {
				logger.logLn(LogLevel.ERROR, 0, "[FEHLER] - Kann die Datensätze nicht einlesen - Überspringe die Tabelle");
				continue;
			}
			logger.logLn(0, entities.size() + " Datensätze eingelesen (Freier Speicher: "
					+ (Math.round(Runtime.getRuntime().freeMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().totalMemory() / 10000000.0) / 100.0) + "G/"
					+ (Math.round(Runtime.getRuntime().maxMemory() / 10000000.0) / 100.0) + "G)");

			// Wenn keine Daten vorhanden sind, dann brauchen auch keine geschrieben zu werden...
			if (entities.isEmpty()) {
				logger.modifyIndent(-2);
				continue;
			}

			// Schreibe die Datensätze in die Zieltabelle
			writeEntities(tgtManager, entities, tab, rev);
		}
	}

}
