package de.svws_nrw.service.utils;

import java.util.Optional;

import de.svws_nrw.asd.types.fach.BilingualeSprache;

/**
 * Rechnet zwischen dem in der Datenbank gespeicherten Schlüssel einer bilingualen Sachfachsprache
 * und der ID des zugehörigen Eintrags im Katalog {@link BilingualeSprache} um.
 */
public final class BilingualeSpracheUtils {

	/**
	 * Verhindert das Erzeugen von Instanzen dieser Hilfsklasse.
	 */
	private BilingualeSpracheUtils() {
		// leer
	}

	/**
	 * Ermittelt zum Schlüssel einer bilingualen Sachfachsprache die ID des Katalogeintrags, der im übergebenen Schuljahr gültig ist.
	 *
	 * @param schluessel   der Schlüssel der bilingualen Sachfachsprache, kann {@code null} sein
	 * @param schuljahr    das Schuljahr, für das der Katalogeintrag gültig sein muss
	 *
	 * @return die ID des Katalogeintrags oder {@code null}, wenn der Schlüssel leer ist oder im Schuljahr kein Katalogeintrag existiert
	 */
	public static Long mapSchluesselToId(final String schluessel, final int schuljahr) {
		if ((schluessel == null) || schluessel.isBlank()) {
			return null;
		}

		return Optional.ofNullable(BilingualeSprache.data().getEintragBySchuljahrUndSchluessel(schuljahr, schluessel))
				.map(e -> e.id)
				.orElse(null);
	}

}
