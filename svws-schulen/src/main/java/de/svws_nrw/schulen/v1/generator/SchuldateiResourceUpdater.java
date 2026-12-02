package de.svws_nrw.schulen.v1.generator;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.data.SchuldateiState;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFetchResult;
import de.svws_nrw.schulen.v1.webservice.SchuldateiWebservice;
import jakarta.validation.constraints.NotNull;

/**
 * Dieses Programm aktualisiert die mit dem Server ausgelieferten Dateien der Schuldatei (Kataloge, Datenstand sowie die Dateien der einzelnen
 * Organisationseinheiten mit dem Verweis-Index) mit den aktuellen Daten des Webservices des Landes NRW. Es wird manuell über den Gradle-Task
 * updateSchuldatei gestartet und ist nur für den Build gedacht, die Klasse wird nicht transpiliert.
 *
 * <p>Die Dateien werden nur ersetzt, wenn der Webservice erreichbar ist, die Daten zu den Datentypen des Moduls passen und die Prüfung
 * der Konsistenz ({@link SchuldateiConsistencyChecker}) keine Abweichungen findet. Ansonsten wird eine Exception geworfen bzw. das Programm mit einem
 * Fehler beendet und die Dateien bleiben unverändert. Scheitert das Ersetzen selbst, werden die vorhandenen Dateien wiederhergestellt. Gelingt
 * auch das nicht, bleibt die Sicherung im Arbeitsverzeichnis erhalten und der Fehler nennt sie. Die gesamte JSON-Datei der Schuldatei wird nicht abgelegt, die Organisationseinheiten
 * liegen nur einzeln vor.</p>
 */
public final class SchuldateiResourceUpdater {

	/** Das Ergebnis des Aktualisierens */
	public enum Result {

		/** Die Dateien wurden durch neue Daten ersetzt */
		UPDATED,

		/** Die abgerufenen Daten entsprechen den vorhandenen Dateien, es wurde nichts geändert */
		UNCHANGED

	}

	/** Das Verschieben einer Datei oder eines Verzeichnisses. Es ist nur ersetzbar, damit Tests Fehler beim Ersetzen der Dateien simulieren können. */
	@FunctionalInterface
	interface Mover {

		/**
		 * Verschiebt eine Datei oder ein Verzeichnis.
		 *
		 * @param source   die Quelle
		 * @param target   das Ziel, das noch nicht existieren darf
		 *
		 * @throws IOException   falls das Verschieben nicht möglich ist
		 */
		void move(Path source, Path target) throws IOException;

	}

	/** Der Name des Unterverzeichnisses im Arbeitsverzeichnis, in dem die neuen Dateien vorbereitet werden */
	static final String DIR_NEW = "neu";

	/** Der Name des Unterverzeichnisses im Arbeitsverzeichnis, in das die vorhandenen Dateien für den Rückfall gesichert werden */
	static final String DIR_OLD = "alt";


	/** Der Fehler, wenn nach einem Fehler beim Ersetzen auch das Zurückrollen nicht vollständig möglich war. Die Sicherung bleibt dann erhalten. */
	private static final class RollbackFailedException extends IOException {

		private static final long serialVersionUID = 1L;

		private RollbackFailedException(final String message, final Throwable cause) {
			super(message, cause);
		}

	}


	/**
	 * Ruft die Schuldatei beim Webservice ab, prüft sie und ersetzt die Dateien im Verzeichnis.
	 *
	 * @param webservice   der Webservice
	 * @param dir          das Verzeichnis mit den Dateien SchuldateiKataloge.json, SchuldateiState.json, verweise.csv und dem Unterverzeichnis oe
	 * @param workDir      das Arbeitsverzeichnis für die vorbereiteten und die gesicherten Dateien. Es muss im selben Dateisystem wie das Verzeichnis
	 *                     der Dateien liegen (z.B. im Verzeichnis build), da die Dateien nur verschoben werden, und nicht unter den Ressourcen, damit
	 *                     nichts davon im JAR landet.
	 * @param out          die Ausgabe für Meldungen
	 *
	 * @return das Ergebnis
	 *
	 * @throws IOException   falls der Webservice nicht erreichbar ist, die Daten nicht passen oder die Dateien nicht geschrieben werden können
	 */
	public static @NotNull Result update(final @NotNull SchuldateiWebservice webservice, final @NotNull Path dir, final @NotNull Path workDir,
			final @NotNull PrintStream out) throws IOException {
		return update(webservice, dir, workDir, out, Files::move);
	}


	/**
	 * Ruft die Schuldatei beim Webservice ab, prüft sie und ersetzt die Dateien im Verzeichnis.
	 *
	 * @param webservice   der Webservice
	 * @param dir          das Verzeichnis mit den Dateien SchuldateiKataloge.json, SchuldateiState.json, verweise.csv und dem Unterverzeichnis oe
	 * @param workDir      das Arbeitsverzeichnis für die vorbereiteten und die gesicherten Dateien
	 * @param out          die Ausgabe für Meldungen
	 * @param mover        das Verschieben von Dateien beim Ersetzen
	 *
	 * @return das Ergebnis
	 *
	 * @throws IOException   falls der Webservice nicht erreichbar ist, die Daten nicht passen oder die Dateien nicht geschrieben werden können
	 */
	static @NotNull Result update(final @NotNull SchuldateiWebservice webservice, final @NotNull Path dir, final @NotNull Path workDir,
			final @NotNull PrintStream out, final @NotNull Mover mover) throws IOException {
		final Path dirNew = workDir.resolve(DIR_NEW);
		final Path dirOld = workDir.resolve(DIR_OLD);
		if (Files.exists(dirOld)) {
			try (Stream<Path> inhalt = Files.list(dirOld)) {
				if (inhalt.findAny().isPresent()) {
					throw new IOException("Im Arbeitsverzeichnis liegt noch die Sicherung eines fehlgeschlagenen Laufs (" + dirOld + "). Bitte die Dateien in "
							+ dir + " prüfen (z.B. mit git status) und das Verzeichnis der Sicherung löschen. Achtung: gradlew clean löscht die Sicherung, daher zuerst die Dateien prüfen.");
				}
			}
		}
		out.println("Rufe die Schuldatei beim Webservice ab ...");
		final SchuldateiFetchResult fetchResult = webservice.fetchSchuldatei();
		final List<String> deviations = SchuldateiConsistencyChecker.check(fetchResult, out);
		if (!deviations.isEmpty()) {
			throw new IOException("Die abgerufenen Daten der Schuldatei sind nicht konsistent, die Dateien wurden nicht aktualisiert:\n- " + String.join("\n- ", deviations));
		}
		final Path fileState = dir.resolve(fileName(SchuldateiReader.filenameSchuldateiState));
		if (Files.exists(fileState)) {
			final SchuldateiState current = SchuldateiReader.readState(Files.readString(fileState, StandardCharsets.UTF_8));
			if (current.hashSchuldatei.equals(fetchResult.state().hashSchuldatei) && current.hashSchuldateiKataloge.equals(fetchResult.state().hashSchuldateiKataloge)) {
				out.println("Die Dateien entsprechen bereits dem Stand des Webservices (Abruf vom " + current.timestamp + " UTC), es wurde nichts geändert.");
				return Result.UNCHANGED;
			}
		}
		// Alle Dateien werden zuerst vollständig im Arbeitsverzeichnis vorbereitet und erst danach ersetzt.
		deleteRecursively(dirNew);
		deleteRecursively(dirOld);
		Files.createDirectories(dirNew);
		// Die Sicherung wird nur nach einem Erfolg oder nach einem vollständigen Zurückrollen gelöscht, bei jedem anderen Abbruch bleibt sie erhalten
		boolean keepBackup = false;
		try {
			final int count = SchuldateiResourceGenerator.generate(fetchResult.jsonKonten(), dirNew);
			Files.writeString(dirNew.resolve(fileName(SchuldateiReader.filenameSchuldateiKataloge)), fetchResult.jsonKatalog(), StandardCharsets.UTF_8);
			Files.writeString(dirNew.resolve(fileName(SchuldateiReader.filenameSchuldateiState)),
					SchuldateiReader.createObjectMapper().writeValueAsString(fetchResult.state()), StandardCharsets.UTF_8);
			keepBackup = true;
			replace(dir, dirNew, dirOld, mover);
			keepBackup = false;
			out.println(count + " Organisationseinheiten geschrieben.");
		} finally {
			cleanUp(dirNew, out);
			if (!keepBackup) {
				cleanUp(dirOld, out);
			}
		}
		out.println("Die Dateien der Schuldatei wurden aktualisiert (Abruf vom " + fetchResult.state().timestamp + " UTC).");
		return Result.UPDATED;
	}


	/**
	 * Ersetzt die Dateien im Verzeichnis durch die vorbereiteten Dateien. Dazu werden zuerst alle vorhandenen Dateien gesichert und danach die neuen
	 * eingesetzt, der Datenstand zuletzt. Schlägt ein Schritt fehl, werden die bereits eingesetzten neuen Dateien entfernt und alle vorhandenen
	 * Dateien wiederhergestellt. Die Methode ist nicht privat, damit Tests das Zurückrollen ohne Abruf und Generierung der Schuldatei prüfen können.
	 *
	 * @param dir      das Verzeichnis mit den vorhandenen Dateien
	 * @param dirNew   das Verzeichnis mit den vorbereiteten Dateien
	 * @param dirOld   das Verzeichnis für die Sicherung der vorhandenen Dateien
	 * @param mover    das Verschieben von Dateien
	 *
	 * @throws IOException   falls die Dateien nicht ersetzt werden können. Ist auch das Zurückrollen nicht vollständig gelungen, ist es eine
	 *                       {@link RollbackFailedException}, und die Sicherung bleibt erhalten. Nach einem vollständigen Zurückrollen wird
	 *                       die Sicherung gelöscht.
	 */
	static void replace(final @NotNull Path dir, final @NotNull Path dirNew, final @NotNull Path dirOld, final @NotNull Mover mover) throws IOException {
		final List<String> names = List.of(SchuldateiResourceGenerator.DIR_ORGANISATIONSEINHEITEN, SchuldateiResourceGenerator.FILE_VERWEISE,
				fileName(SchuldateiReader.filenameSchuldateiKataloge), fileName(SchuldateiReader.filenameSchuldateiState));
		final List<String> saved = new ArrayList<>();
		final List<String> installed = new ArrayList<>();
		Files.createDirectories(dirOld);
		try {
			for (final String name : names) {
				if (Files.exists(dir.resolve(name))) {
					mover.move(dir.resolve(name), dirOld.resolve(name));
					saved.add(name);
				}
			}
			for (final String name : names) {
				mover.move(dirNew.resolve(name), dir.resolve(name));
				installed.add(name);
			}
		} catch (final IOException | RuntimeException | Error e) {
			// Auch bei einem Error wird zurückgerollt, damit nicht ein Teil der Dateien ersetzt bleibt
			rollback(dir, dirOld, saved, installed, mover, e);
			// Nur nach einem vollständigen Zurückrollen wird die Sicherung gelöscht, sonst bleibt sie für die manuelle Wiederherstellung erhalten
			cleanUp(dirOld, null);
			throw e;
		}
	}


	/**
	 * Löscht ein Verzeichnis mit seinem Inhalt. Schlägt das Löschen fehl, wird dies nur gemeldet, da z.B. nach einem erfolgreichen
	 * Ersetzen der Dateien kein Fehler gemeldet werden soll. Eine verbleibende Sicherung verhindert aber den nächsten Lauf.
	 *
	 * @param path   das Verzeichnis
	 * @param out    die Ausgabe für die Meldung oder null, wenn nichts ausgegeben werden soll
	 */
	private static void cleanUp(final @NotNull Path path, final PrintStream out) {
		try {
			deleteRecursively(path);
		} catch (final IOException | RuntimeException e) {
			if (out != null) {
				out.println("WARNUNG: Das Verzeichnis " + path + " konnte nicht gelöscht werden (" + e.getMessage() + "). Es kann manuell gelöscht werden, vor dem nächsten Lauf muss es entfernt sein.");
			}
		}
	}


	/**
	 * Macht ein fehlgeschlagenes Ersetzen rückgängig: Die bereits eingesetzten neuen Dateien werden entfernt und die gesicherten
	 * Dateien zurückgeschoben. Dabei wird nach einem Fehler weitergemacht, damit so viel wie möglich wiederhergestellt wird.
	 *
	 * @param dir         das Verzeichnis der Dateien
	 * @param dirOld      das Verzeichnis mit der Sicherung
	 * @param saved       die Namen der gesicherten Dateien
	 * @param installed   die Namen der bereits eingesetzten neuen Dateien
	 * @param mover       das Verschieben von Dateien
	 * @param cause       der Fehler, der zum Zurückrollen geführt hat. Fehler beim Zurückrollen werden an ihn angehängt.
	 *
	 * @throws RollbackFailedException   falls nicht alle Dateien wiederhergestellt werden konnten
	 */
	private static void rollback(final @NotNull Path dir, final @NotNull Path dirOld, final @NotNull List<String> saved, final @NotNull List<String> installed,
			final @NotNull Mover mover, final @NotNull Throwable cause) throws RollbackFailedException {
		final List<String> failed = new ArrayList<>();
		for (final String name : installed.reversed()) {
			try {
				deleteRecursively(dir.resolve(name));
			} catch (final IOException | RuntimeException e) {
				cause.addSuppressed(e);
				failed.add(name);
			}
		}
		for (final String name : saved.reversed()) {
			try {
				if (Files.exists(dir.resolve(name))) {
					throw new IOException("Das Ziel " + dir.resolve(name) + " existiert bereits, die Sicherung wird nicht zurückgeschoben.");
				}
				mover.move(dirOld.resolve(name), dir.resolve(name));
			} catch (final IOException | RuntimeException e) {
				cause.addSuppressed(e);
				failed.add(name);
			}
		}
		if (!failed.isEmpty()) {
			throw new RollbackFailedException(cause.getMessage() + " Das Zurückrollen der Dateien " + failed + " ist fehlgeschlagen. Die vorhandenen Dateien liegen in der Sicherung "
					+ dirOld + " (nicht mit gradlew clean löschen, bevor die Dateien wiederhergestellt sind).", cause);
		}
	}


	private static void deleteRecursively(final @NotNull Path path) throws IOException {
		if (!Files.exists(path)) {
			return;
		}
		try (Stream<Path> walk = Files.walk(path)) {
			for (final Path p : (Iterable<Path>) walk.sorted(Comparator.reverseOrder())::iterator) {
				Files.deleteIfExists(p);
			}
		}
	}


	private static String fileName(final String resourcePath) {
		return resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
	}


	/**
	 * Startet das Aktualisieren der Dateien. Bei einem Fehler wird das Programm mit dem Exit-Code 1 beendet.
	 *
	 * @param args   das Verzeichnis, in dem die Dateien der Schuldatei liegen, und das Arbeitsverzeichnis
	 */
	public static void main(final String[] args) {
		if (args.length != 2) {
			System.err.println("Es werden das Verzeichnis der Dateien der Schuldatei und das Arbeitsverzeichnis erwartet.");
			System.exit(1);
		}
		try {
			update(new SchuldateiWebservice(), Paths.get(args[0]), Paths.get(args[1]), System.out);
		} catch (final IOException e) {
			System.err.println("FEHLER: " + e.getMessage());
			System.exit(1);
		}
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiResourceUpdater() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
