package de.svws_nrw.schulen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für den Zugriff auf Ressourcen, die in einer JAR-Datei liegen.
 */
@DisplayName("Teste den Zugriff auf Ressourcen in JAR-Dateien.")
class TestResourceUtils {

	/** Eine Ressource, die in einer JAR-Datei im Klassenpfad der Tests liegt */
	private static final String RESOURCE_IN_JAR = "org/junit/jupiter/api/Test.class";

	@Test
	@DisplayName("Mehrere Threads, die gleichzeitig auf eine Ressource in einer JAR-Datei zugreifen, bekommen alle denselben Pfad und keinen Fehler")
	void testConcurrentAccessToJarResource() throws Exception {
		assertEquals("jar", ResourceUtils.class.getClassLoader().getResource(RESOURCE_IN_JAR).getProtocol(), "Die Testressource muss in einer JAR-Datei liegen.");
		final int threads = 32;
		final CountDownLatch start = new CountDownLatch(1);
		final ExecutorService pool = Executors.newFixedThreadPool(threads);
		try {
			final List<Future<Path>> results = new ArrayList<>();
			for (int i = 0; i < threads; i++) {
				results.add(pool.submit(() -> {
					start.await();
					return ResourceUtils.getFile(RESOURCE_IN_JAR);
				}));
			}
			start.countDown();
			Path first = null;
			for (final Future<Path> future : results) {
				final Path path = future.get();
				assertNotNull(path);
				assertTrue(Files.isRegularFile(path));
				if (first == null) {
					first = path;
				}
				assertEquals(first.getFileSystem(), path.getFileSystem(), "Es wird dasselbe Dateisystem der JAR-Datei verwendet.");
			}
		} finally {
			pool.shutdownNow();
		}
	}

}
