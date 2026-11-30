package de.svws_nrw.schulen.v1.webservice;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse prüft, ob die JSON-Dateien des Webservices der Schuldatei zu den Datentypen dieses Moduls passen.
 * Dies ist strenger als das fehlertolerante Einlesen durch den {@link SchuldateiReader}, denn dieser würde eine
 * Änderung des Formats (z.B. umbenannte Felder) nicht bemerken, sondern die Daten stillschweigend leer einlesen.
 *
 * <p>Die Daten gelten als kompatibel, wenn</p>
 * <ul>
 *   <li>der Text gültiges JSON ist und die Wurzel ein Objekt mit einer nicht leeren Liste von Datensätzen ist,</li>
 *   <li>jedes Feld der Datentypen, deren Objekte in den Daten vorkommen, in mindestens einem Datensatz vorkommt
 *       (so fallen z.B. umbenannte oder entfernte Felder auf),</li>
 *   <li>die Struktur (Objekt, Liste, einfacher Wert) zu den Datentypen passt und Zahlenfelder Zahlen (auch als Text) enthalten,</li>
 *   <li>sich die Daten mit dem {@link SchuldateiReader} in die Datentypen einlesen lassen.</li>
 * </ul>
 *
 * <p>Zusätzliche Felder in den Daten, die in den Datentypen nicht vorkommen, stören nicht und werden ignoriert. Sie lassen sich mit
 * {@link #findAdditionalFieldsSchuldatei(String, String)} und {@link #findAdditionalFieldsKataloge(String, String)}
 * ermitteln, um auf ein erweitertes Datenformat des Webservices hinzuweisen.</p>
 */
public final class SchuldateiJsonChecker {

	/** Das Package der Datentypen der Schuldatei */
	private static final String PACKAGE_DATEN = Schuldatei.class.getPackageName();

	/** Der Mapper zum Lesen des JSON-Baums */
	private static final ObjectMapper MAPPER = new ObjectMapper();


	/** Die URL, von der die Daten stammen, für die Meldungen */
	private final String url;

	/** Die gefundenen Probleme mit der Anzahl, wie oft sie aufgetreten sind (in der Reihenfolge des ersten Auftretens) */
	private final Map<String, Integer> problems = new LinkedHashMap<>();

	/** Die zusätzlichen Felder in den Daten, die in den Datentypen nicht vorkommen, mit der Anzahl, wie oft sie aufgetreten sind */
	private final Map<String, Integer> additional = new LinkedHashMap<>();

	/** Die Namen der Felder, die in den Daten je Datentyp vorkommen */
	private final Map<Class<?>, Set<String>> gesehen = new HashMap<>();


	/**
	 * Erstellt einen neuen Prüfer.
	 *
	 * @param url   die URL, von der die Daten stammen, für die Meldungen
	 */
	private SchuldateiJsonChecker(final String url) {
		this.url = url;
	}


	/**
	 * Prüft den übergebenen JSON-Text mit den Konten (Organisationseinheiten) der Schuldatei auf Kompatibilität
	 * und liest ihn ein.
	 *
	 * @param json     der JSON-Text
	 * @param url   die URL, von der die Daten stammen, für die Meldungen
	 *
	 * @return die eingelesene Schuldatei
	 *
	 * @throws SchuldateiFormatException   falls die Daten nicht kompatibel sind
	 */
	public static Schuldatei checkAndReadSchuldatei(final String json, final String url) throws SchuldateiFormatException {
		new SchuldateiJsonChecker(url).check(json, Schuldatei.class, "organisationseinheit");
		try {
			return SchuldateiReader.readSchuldatei(json);
		} catch (final IOException e) {
			throw new SchuldateiFormatException(url, List.of("Die Daten lassen sich nicht in die Datentypen einlesen: " + e.getMessage()), e);
		}
	}


	/**
	 * Prüft den übergebenen JSON-Text mit den Katalogen der Schuldatei auf Kompatibilität und liest ihn ein.
	 *
	 * @param json     der JSON-Text
	 * @param url   die URL, von der die Daten stammen, für die Meldungen
	 *
	 * @return die eingelesenen Kataloge
	 *
	 * @throws SchuldateiFormatException   falls die Daten nicht kompatibel sind
	 */
	public static SchuldateiKataloge checkAndReadKataloge(final String json, final String url) throws SchuldateiFormatException {
		new SchuldateiJsonChecker(url).check(json, SchuldateiKataloge.class, "katalog");
		try {
			return SchuldateiReader.readKataloge(json);
		} catch (final IOException e) {
			throw new SchuldateiFormatException(url, List.of("Die Daten lassen sich nicht in die Datentypen einlesen: " + e.getMessage()), e);
		}
	}


	/**
	 * Ermittelt die Felder in dem übergebenen JSON-Text mit den Konten (Organisationseinheiten), die in den Datentypen
	 * dieses Moduls nicht vorkommen. Solche zusätzlichen Felder machen die Daten nicht inkompatibel, sie weisen aber
	 * darauf hin, dass das Datenformat des Webservices erweitert wurde und die neuen Felder in die Datentypen
	 * aufgenommen werden sollten.
	 *
	 * @param json     der JSON-Text
	 * @param url   die URL, von der die Daten stammen, für die Meldungen
	 *
	 * @return die zusätzlichen Felder mit Pfad, Datentyp und Anzahl (leer, wenn es keine gibt)
	 *
	 * @throws SchuldateiFormatException   falls der Text kein gültiges JSON ist
	 */
	public static List<String> findAdditionalFieldsSchuldatei(final String json, final String url) throws SchuldateiFormatException {
		return new SchuldateiJsonChecker(url).collectAdditionalFields(json, Schuldatei.class);
	}


	/**
	 * Ermittelt die Felder in dem übergebenen JSON-Text mit den Katalogen, die in den Datentypen dieses Moduls nicht
	 * vorkommen. Solche zusätzlichen Felder machen die Daten nicht inkompatibel, sie weisen aber darauf hin, dass das
	 * Datenformat des Webservices erweitert wurde und die neuen Felder in die Datentypen aufgenommen werden sollten.
	 *
	 * @param json     der JSON-Text
	 * @param url   die URL, von der die Daten stammen, für die Meldungen
	 *
	 * @return die zusätzlichen Felder mit Pfad, Datentyp und Anzahl (leer, wenn es keine gibt)
	 *
	 * @throws SchuldateiFormatException   falls der Text kein gültiges JSON ist
	 */
	public static List<String> findAdditionalFieldsKataloge(final String json, final String url) throws SchuldateiFormatException {
		return new SchuldateiJsonChecker(url).collectAdditionalFields(json, SchuldateiKataloge.class);
	}


	/**
	 * Liest den JSON-Text als Baum ein.
	 *
	 * @param json   der JSON-Text
	 *
	 * @return der Wurzelknoten
	 *
	 * @throws SchuldateiFormatException   falls der Text kein gültiges JSON ist
	 */
	private JsonNode readTree(final String json) throws SchuldateiFormatException {
		final JsonNode root;
		try {
			root = MAPPER.readTree(json);
		} catch (final JsonProcessingException e) {
			throw new SchuldateiFormatException(url, List.of("Der Text ist kein gültiges JSON: " + e.getOriginalMessage()), e);
		}
		if (root == null) {
			throw new SchuldateiFormatException(url, List.of("Der Text enthält kein JSON."));
		}
		return root;
	}


	/**
	 * Durchläuft die Daten und sammelt die Felder, die in den Datentypen nicht vorkommen.
	 *
	 * @param json     der JSON-Text
	 * @param wurzel   der Datentyp der Wurzel
	 *
	 * @return die zusätzlichen Felder mit Pfad, Datentyp und Anzahl
	 *
	 * @throws SchuldateiFormatException   falls der Text kein gültiges JSON ist
	 */
	private List<String> collectAdditionalFields(final String json, final Class<?> wurzel) throws SchuldateiFormatException {
		checkObject(readTree(json), wurzel, "$");
		final List<String> result = new ArrayList<>();
		for (final Map.Entry<String, Integer> e : additional.entrySet()) {
			result.add(e.getKey() + (e.getValue() > 1 ? " (" + e.getValue() + "-mal)" : ""));
		}
		return result;
	}


	/**
	 * Führt die Prüfung der Struktur durch und wirft eine Exception, falls Probleme gefunden wurden.
	 *
	 * @param json          der JSON-Text
	 * @param wurzel        der Datentyp der Wurzel
	 * @param nameListe     der Name des Feldes der Wurzel mit der Liste der Datensätze
	 *
	 * @throws SchuldateiFormatException   falls die Daten nicht kompatibel sind
	 */
	private void check(final String json, final Class<?> wurzel, final String nameListe) throws SchuldateiFormatException {
		final JsonNode root = readTree(json);
		checkObject(root, wurzel, "$");
		final JsonNode liste = root.path(nameListe);
		if (liste.isArray() && liste.isEmpty()) {
			report("$." + nameListe + ": Die Liste enthält keine Datensätze.");
		}
		checkMissingFields();
		if (!problems.isEmpty()) {
			final List<String> messages = new ArrayList<>();
			for (final Map.Entry<String, Integer> e : problems.entrySet()) {
				messages.add(e.getKey() + (e.getValue() > 1 ? " (" + e.getValue() + "-mal)" : ""));
			}
			throw new SchuldateiFormatException(url, messages);
		}
	}


	/**
	 * Merkt sich ein Problem. Gleiche Probleme werden zusammengefasst und gezählt.
	 *
	 * @param message   die Beschreibung des Problems
	 */
	private void report(final String message) {
		problems.merge(message, 1, Integer::sum);
	}


	/**
	 * Gibt zurück, ob das Feld ein Pflichtfeld ist, also mit {@link NotNull} gekennzeichnet ist. Alle anderen Felder dürfen null sein,
	 * z.B. der Beginn und das Ende der Gültigkeit eines Eintrages.
	 *
	 * @param field   das Feld
	 *
	 * @return true, wenn das Feld ein Pflichtfeld ist
	 */
	private static boolean isRequired(final Field field) {
		return field.isAnnotationPresent(NotNull.class) || field.getAnnotatedType().isAnnotationPresent(NotNull.class);
	}


	/**
	 * Gibt die öffentlichen Felder des Datentyps (auch die geerbten) zurück.
	 *
	 * @param klasse   der Datentyp
	 *
	 * @return die Felder anhand ihres Namens
	 */
	private static Map<String, Field> fields(final Class<?> klasse) {
		final Map<String, Field> result = new TreeMap<>();
		for (final Field field : klasse.getFields()) {
			if (!Modifier.isStatic(field.getModifiers())) {
				result.put(field.getName(), field);
			}
		}
		return result;
	}


	/**
	 * Prüft ein JSON-Objekt gegen den Datentyp.
	 *
	 * @param node    der JSON-Knoten
	 * @param klasse  der Datentyp
	 * @param pfad    der Pfad des Knotens für die Meldungen
	 */
	private void checkObject(final JsonNode node, final Class<?> klasse, final String pfad) {
		if (!node.isObject()) {
			report(pfad + ": Es wird ein Objekt erwartet, gefunden wurde " + typeName(node) + ".");
			return;
		}
		final Map<String, Field> fields = fields(klasse);
		final Set<String> namen = gesehen.computeIfAbsent(klasse, k -> new HashSet<>());
		for (final Map.Entry<String, JsonNode> e : node.properties()) {
			final Field field = fields.get(e.getKey());
			if (field == null) {
				// Zusätzliche Felder, die in dem Datentyp nicht vorkommen, sind kein Problem, werden aber gesammelt
				additional.merge(pfad + ": Das Feld '" + e.getKey() + "' ist im Datentyp " + klasse.getSimpleName() + " nicht vorhanden.", 1, Integer::sum);
			} else {
				namen.add(e.getKey());
				checkValue(e.getValue(), field.getGenericType(), pfad + "." + e.getKey(), !isRequired(field));
			}
		}
	}


	/**
	 * Prüft einen JSON-Wert gegen den Typ eines Feldes.
	 *
	 * @param node          der JSON-Knoten
	 * @param typ           der Typ des Feldes
	 * @param pfad          der Pfad des Knotens für die Meldungen
	 * @param nullErlaubt   gibt an, ob der Wert null sein darf
	 */
	private void checkValue(final JsonNode node, final Type typ, final String pfad, final boolean nullErlaubt) {
		if (node.isNull()) {
			if (!nullErlaubt) {
				// Jackson würde sonst den Vorgabewert des Feldes mit null überschreiben, was erst später zu einer NullPointerException führt
				report(pfad + ": Der Wert null ist nicht zulässig.");
			}
			return;
		}
		if ((typ instanceof final ParameterizedType parameterized) && (parameterized.getRawType() == List.class)) {
			if (!node.isArray()) {
				report(pfad + ": Es wird eine Liste erwartet, gefunden wurde " + typeName(node) + ".");
				return;
			}
			for (final JsonNode element : node) {
				checkValue(element, parameterized.getActualTypeArguments()[0], pfad + "[]", false);
			}
			return;
		}
		if (!(typ instanceof final Class<?> klasse)) {
			report(pfad + ": Der Typ " + typ.getTypeName() + " wird nicht unterstützt.");
			return;
		}
		if (klasse.getPackageName().equals(PACKAGE_DATEN)) {
			checkObject(node, klasse, pfad);
		} else if (klasse == String.class) {
			if (!node.isValueNode()) {
				report(pfad + ": Es wird ein einfacher Wert erwartet, gefunden wurde " + typeName(node) + ".");
			}
		} else if ((klasse == int.class) || (klasse == long.class) || (klasse == Integer.class) || (klasse == Long.class)) {
			if (!isInteger(node)) {
				report(pfad + ": Es wird eine Zahl erwartet, gefunden wurde " + typeName(node) + " '" + node.asText() + "'.");
			}
		} else {
			report(pfad + ": Der Typ " + klasse.getSimpleName() + " wird nicht unterstützt.");
		}
	}


	/**
	 * Prüft, ob der Knoten eine Ganzzahl oder ein Text mit einer Ganzzahl ist. Ein leerer Text gilt als leerer Wert.
	 *
	 * @param node   der JSON-Knoten
	 *
	 * @return true, falls der Knoten als Ganzzahl gelesen werden kann
	 */
	private static boolean isInteger(final JsonNode node) {
		if (node.isIntegralNumber()) {
			return true;
		}
		if (node.isTextual()) {
			final String text = node.asText().trim();
			if (text.isEmpty()) {
				return true;
			}
			try {
				Long.parseLong(text);
				return true;
			} catch (@SuppressWarnings("unused") final NumberFormatException e) {
				return false;
			}
		}
		return false;
	}


	/**
	 * Meldet alle Felder der Datentypen, deren Objekte in den Daten vorkamen, die aber in keinem Datensatz vorkommen.
	 */
	private void checkMissingFields() {
		for (final Map.Entry<Class<?>, Set<String>> e : gesehen.entrySet()) {
			for (final String name : fields(e.getKey()).keySet()) {
				if (!e.getValue().contains(name)) {
					report("Das Feld '" + name + "' des Datentyps " + e.getKey().getSimpleName() + " fehlt in allen Datensätzen.");
				}
			}
		}
	}


	/**
	 * Gibt eine Bezeichnung des Typs des JSON-Knotens für die Meldungen zurück.
	 *
	 * @param node   der JSON-Knoten
	 *
	 * @return die Bezeichnung
	 */
	private static String typeName(final JsonNode node) {
		return switch (node.getNodeType()) {
			case ARRAY -> "eine Liste";
			case OBJECT -> "ein Objekt";
			case STRING -> "ein Text";
			case NUMBER -> "eine Zahl";
			case BOOLEAN -> "ein Wahrheitswert";
			default -> "ein anderer Wert";
		};
	}

}
