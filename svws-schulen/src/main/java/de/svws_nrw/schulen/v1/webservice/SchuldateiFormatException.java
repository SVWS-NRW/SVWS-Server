package de.svws_nrw.schulen.v1.webservice;

import java.io.Serial;
import java.util.List;

/**
 * Diese Exception wird geworfen, wenn die vom Webservice der Schuldatei gelieferten Daten nicht zu den Datentypen
 * dieses Moduls passen, z.B. weil der Webservice sein Format geändert hat oder gar kein JSON liefert. Die
 * festgestellten Probleme sind einzeln abrufbar. Kann der Text nicht als JSON gelesen werden, so ist die
 * zugrundeliegende Exception als Ursache enthalten.
 */
public class SchuldateiFormatException extends SchuldateiWebserviceException {

	/** Die Serialisierungs-ID */
	@Serial
	private static final long serialVersionUID = 4083391846692717529L;

	/** Die maximale Anzahl an Problemen, die in der Fehlermeldung genannt werden */
	private static final int MAX_PROBLEMS_IN_MESSAGE = 5;

	/** Die URL, von der die Daten stammen */
	private final String url;

	/** Die festgestellten Probleme */
	private final List<String> problems;


	/**
	 * Erstellt eine neue Exception mit den festgestellten Problemen ohne zugrundeliegende Ursache.
	 *
	 * @param url        die URL, von der die Daten stammen
	 * @param problems   die festgestellten Probleme
	 */
	public SchuldateiFormatException(final String url, final List<String> problems) {
		super(createMessage(url, problems));
		this.url = url;
		this.problems = List.copyOf(problems);
	}


	/**
	 * Erstellt eine neue Exception mit den festgestellten Problemen.
	 *
	 * @param url     die URL, von der die Daten stammen
	 * @param problems   die festgestellten Probleme
	 * @param cause      die zugrundeliegende Ursache
	 */
	public SchuldateiFormatException(final String url, final List<String> problems, final Throwable cause) {
		super(createMessage(url, problems), cause);
		this.url = url;
		this.problems = List.copyOf(problems);
	}


	/**
	 * Erzeugt die Fehlermeldung aus der URL und den Problemen.
	 *
	 * @param url     die URL, von der die Daten stammen
	 * @param problems   die festgestellten Probleme
	 *
	 * @return die Fehlermeldung
	 */
	private static String createMessage(final String url, final List<String> problems) {
		final StringBuilder sb = new StringBuilder("Die Daten der Schuldatei (").append(url).append(") sind nicht kompatibel zu den Datentypen des Moduls: ");
		sb.append(problems.size()).append(problems.size() == 1 ? " Problem" : " Probleme");
		for (int i = 0; (i < problems.size()) && (i < MAX_PROBLEMS_IN_MESSAGE); i++) {
			sb.append(i == 0 ? ": " : "; ").append(problems.get(i));
		}
		if (problems.size() > MAX_PROBLEMS_IN_MESSAGE) {
			sb.append("; ...");
		}
		return sb.toString();
	}


	/**
	 * Gibt die URL zurück, von der die Daten stammen.
	 *
	 * @return die URL
	 */
	public String getUrl() {
		return url;
	}


	/**
	 * Gibt die festgestellten Probleme zurück.
	 *
	 * @return die unveränderliche Liste der Probleme
	 */
	public List<String> getProblems() {
		return problems;
	}

}
