package de.svws_nrw.base;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;

/**
 * Diese Klasse beinhaltet allgemeine Hilfsmethoden für den Zugriff auf Dateien
 */
public final class FileUtils {

	private static final Set<PosixFilePermission> OWNER_ONLY = Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);

	private FileUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Diese Methode liest die angegebene UTF8-kodierte Text-Datei aus und speichert die
	 * Daten in einem String.
	 *
	 * @param file   die Datei
	 *
	 * @return der UTF-kodierte Text als String
	 */
	public static String file2UTF8(final File file) {
		try (InputStream istream = new BufferedInputStream(new FileInputStream(file))) {
			final ByteArrayOutputStream result = new ByteArrayOutputStream();
			final byte[] buffer = new byte[1024];
			int length;
			while ((length = istream.read(buffer)) != -1) {
				result.write(buffer, 0, length);
			}
			return result.toString(StandardCharsets.UTF_8);
		} catch (@SuppressWarnings("unused") NullPointerException | SecurityException | IOException | IndexOutOfBoundsException e) {
			return null;
		}
	}


	/**
	 * Diese Methode liest die angegebene UTF8-kodierte Text-Datei aus und speichert die
	 * Daten in einem String.
	 *
	 * @param filename   der Dateiname
	 *
	 * @return der UTF-kodierte Text als String
	 */
	public static String file2UTF8(final String filename) {
		try {
			final File file = new File(filename);
			return file2UTF8(file);
		} catch (@SuppressWarnings("unused") final NullPointerException e) {
			return null;
		}
	}



	/**
	 * Diese Methode liest die angegebene Datei aus und speichert die
	 * Daten in einem Byte-Array.
	 *
	 * @param file   die Datei
	 *
	 * @return das Byte-Array
	 *
	 * @throws IOException falls ein Fehler beim lesenden Zugriff auf die Datei aufgetreten ist
	 */
	public static byte[] file2ByteArray(final File file) throws IOException {
		try (InputStream istream = new BufferedInputStream(new FileInputStream(file))) {
			final ByteArrayOutputStream result = new ByteArrayOutputStream();
			final byte[] buffer = new byte[1024];
			int length;
			while ((length = istream.read(buffer)) != -1) {
				result.write(buffer, 0, length);
			}
			return result.toByteArray();
		} catch (NullPointerException | SecurityException | IOException | IndexOutOfBoundsException e) {
			throw new IOException("Fehler beim Lesen der Datei " + file.getName(), e);
		}
	}


	/**
	 * Diese Methode liest die angegebene Datei aus und speichert die
	 * Daten in einem Byte-Array.
	 *
	 * @param filename   der Dateiname
	 *
	 * @return das Byte-Array
	 *
	 * @throws IOException falls ein Fehler beim lesenden Zugriff auf die Datei aufgetreten ist
	 */
	public static byte[] file2ByteArray(final String filename) throws IOException {
		final File file;
		try {
			file = new File(filename);
		} catch (final NullPointerException e) {
			throw new IOException("filename darf nicht null sein.", e);
		}
		return file2ByteArray(file);
	}



	/**
	 * Verschiebt die Daten aus der Datei in den {@link OutputStream} und löscht anschließend
	 * die Quell-Datei.
	 *
	 * @param file      die zu lesende Datei und anschließend zu löschende Datei
	 * @param ostream   der {@link OutputStream}, in den die Daten geschrieben werden sollen.
	 *
	 * @throws IOException   diese Exception tritt auf, wenn beim Lesen der Datei oder
	 *                       beim Schreiben in den {@link OutputStream} ein Fehler auftritt
	 */
	public static void move(final File file, final OutputStream ostream) throws IOException {
		try (InputStream istream = new BufferedInputStream(new FileInputStream(file))) {
			final byte[] buf = new byte[65536];
			int bytesGelesen = -1;
			while ((bytesGelesen = istream.read(buf)) > -1) {
				ostream.write(buf, 0, bytesGelesen);
			}
		}
		Files.delete(file.toPath());
	}


	/**
	 * Verschiebt die Daten aus der Datei in den {@link OutputStream} und löscht anschließend
	 * die Quell-Datei.
	 *
	 * @param filename   der Name der zu lesenden Datei und anschließend zu löschenden Datei
	 * @param ostream    der {@link OutputStream}, in den die Daten geschrieben werden sollen.
	 *
	 * @throws IOException   diese Exception tritt auf, wenn beim Lesen der Datei oder
	 *                       beim Schreiben in den {@link OutputStream} ein Fehler auftritt
	 */
	public static void move(final String filename, final OutputStream ostream) throws IOException {
		final File file = new File(filename);
		move(file, ostream);
	}


	/**
	 * Kopiert die Daten aus der Datei direkt in den {@link OutputStream}.
	 *
	 * @param file      die zu lesende Datei
	 * @param ostream   der {@link OutputStream}, in den die Daten geschrieben werden sollen.
	 *
	 * @throws IOException   diese Exception tritt auf, wenn beim Lesen der Datei oder
	 *                       beim Schreiben in den {@link OutputStream} ein Fehler auftritt
	 */
	public static void copy(final File file, final OutputStream ostream) throws IOException {
		try (InputStream istream = new BufferedInputStream(new FileInputStream(file))) {
			final byte[] buf = new byte[65536];
			int bytesGelesen = -1;
			while ((bytesGelesen = istream.read(buf)) > -1) {
				ostream.write(buf, 0, bytesGelesen);
			}
		}
	}


	/**
	 * Kopiert die Daten aus der Datei direkt in den {@link OutputStream}.
	 *
	 * @param filename   der name der zu lesenden Datei
	 * @param ostream    der {@link OutputStream}, in den die Daten geschrieben werden sollen.
	 *
	 * @throws IOException   diese Exception tritt auf, wenn beim Lesen der Datei oder
	 *                       beim Schreiben in den {@link OutputStream} ein Fehler auftritt
	 */
	public static void copy(final String filename, final OutputStream ostream) throws IOException {
		final File file = new File(filename);
		copy(file, ostream);
	}


	/**
	 * Erstellt eine neue, leere Datei. Auf POSIX-Dateisystemen hat nur der Besitzer Zugriff auf die Datei. Auf anderen Dateisystemen (z. B. NTFS)
	 * gelten die Rechte des Verzeichnisses.
	 *
	 * @param path   der Pfad der Datei
	 *
	 * @return der Pfad der Datei
	 *
	 * @throws IOException   wenn die Datei bereits existiert oder nicht erstellt werden kann
	 */
	public static Path createPrivateFile(final Path path) throws IOException {
		if (isPosix(path)) {
			return Files.createFile(path, PosixFilePermissions.asFileAttribute(OWNER_ONLY));
		}
		return Files.createFile(path);
	}


	/**
	 * Schreibt den Text in die angegebene Datei. Existiert die Datei noch nicht, so hat auf POSIX-Dateisystemen nur der Besitzer Zugriff auf diese.
	 * Eine vorhandene Datei behält ihre Rechte und wird auf POSIX-Dateisystemen nach Möglichkeit atomar ersetzt, sodass nie eine unvollständige
	 * Datei entsteht. Ist dies nicht möglich, z. B. weil das Verzeichnis schreibgeschützt oder die Datei einzeln in einen Docker-Container
	 * eingebunden ist, so wird die Datei direkt überschrieben.
	 *
	 * @param path   der Pfad der Datei
	 * @param text   der Text
	 *
	 * @throws IOException   wenn die Datei nicht geschrieben werden kann
	 */
	public static void writePrivateFile(final Path path, final String text) throws IOException {
		if (!Files.exists(path)) {
			Files.writeString(createPrivateFile(path), text);
			return;
		}
		// Bei einem symbolischen Link wird die Datei ersetzt, auf die er verweist
		final Path target = path.toRealPath();
		if (!isPosix(target) || !replaceAtomic(target, text)) {
			Files.writeString(target, text, StandardOpenOption.TRUNCATE_EXISTING);
		}
	}


	private static boolean replaceAtomic(final Path target, final String text) {
		Path tmp = null;
		try {
			tmp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
			Files.writeString(tmp, text);
			final PosixFileAttributes attributes = Files.readAttributes(target, PosixFileAttributes.class);
			final PosixFileAttributeView view = Files.getFileAttributeView(tmp, PosixFileAttributeView.class);
			if (!attributes.owner().equals(view.getOwner())) {
				return false;
			}
			view.setGroup(attributes.group());
			view.setPermissions(attributes.permissions());
			Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (@SuppressWarnings("unused") final IOException e) {
			return false;
		} finally {
			deleteQuietly(tmp);
		}
	}


	private static void deleteQuietly(final Path path) {
		try {
			if (path != null) {
				Files.deleteIfExists(path);
			}
		} catch (@SuppressWarnings("unused") final IOException e) {
			// Die temporäre Datei kann nicht gelöscht werden, dies ist für das Ergebnis unerheblich
		}
	}


	private static boolean isPosix(final Path path) {
		return path.getFileSystem().supportedFileAttributeViews().contains("posix");
	}

}
