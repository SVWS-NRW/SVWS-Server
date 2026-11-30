package de.svws_nrw.service.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_MOCKS;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepositoryFactory;

/**
 * Tests für die Factory des {@link SchuldateiService}.
 */
@DisplayName("SchuldateiServiceFactory")
class SchuldateiServiceFactoryTest {

	/**
	 * Zählt die Threads, die der HttpClient des JDK für seinen Selector startet. Jeder erzeugte HttpClient startet einen solchen Thread,
	 * der erst endet, wenn der Garbage Collector den Client einsammelt.
	 *
	 * @return die Anzahl der Threads
	 */
	private static long countHttpClientThreads() {
		return Thread.getAllStackTraces().keySet().stream().filter(t -> t.getName().startsWith("HttpClient-") && t.getName().contains("SelectorManager")).count();
	}

	@Test
	@DisplayName("getService | erzeugt den Webservice (und damit den HttpClient mit seinem Thread) erst beim Abruf und nicht bei jeder Anfrage")
	void getService_createsNoHttpClientBeforeFetch() {
		final SchuldateiServiceFactory factory = SchuldateiServiceFactory.getNewInstance(mock(SchuldateiStateRepositoryFactory.class, RETURNS_MOCKS),
				mock(EigeneSchuleRepositoryFactory.class, RETURNS_MOCKS));
		final long before = countHttpClientThreads();

		for (int i = 0; i < 20; i++) {
			assertThat(factory.getService()).isNotNull();
		}

		// Ein fremder Test in derselben JVM kann einen HttpClient beenden, daher darf die Anzahl nur nicht steigen
		assertThat(countHttpClientThreads()).isLessThanOrEqualTo(before);
	}

}
