package de.svws_nrw.core.abschluss.sek1;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import de.svws_nrw.core.data.abschluss.AbschlussFach;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält die Fächer einer Fächergruppe für die Abschlussberechnung in der Sekundarstufe I.
 */
public class Sek1AbschlussFaecherGruppe {

	/** Eine Liste mit allen Fächern dieser Fächergruppe */
	private final @NotNull List<AbschlussFach> faecher = new ArrayList<>();


	/**
	 * Erzeugt eine Fächergruppe aus den angegebenen Fächern und den vorgegebenen Kriterien. Die Fächer werden dabei kopiert.
	 *
	 * @param faecherAlle       eine Liste aller vorhandenen Leistungen
	 * @param faecherNutzen     nur die gelisteten Fächer nutzen, null bedeutet grundsätzlich alle Fächer nutzen (außer den gefilterten)
	 * @param faecherFiltern    null bedeutet keinen Filter verwenden, ansonsten werden die gelisteten Fächer gefiltert
	 */
	public Sek1AbschlussFaecherGruppe(final @NotNull List<AbschlussFach> faecherAlle, final List<String> faecherNutzen,
			final List<String> faecherFiltern) {
		for (final @NotNull AbschlussFach fach : faecherAlle) {
			if ((faecherFiltern != null) && faecherFiltern.contains(fach.kuerzel)) {
				continue;
			}
			if ((faecherNutzen != null) && !faecherNutzen.contains(fach.kuerzel)) {
				continue;
			}
			faecher.add(Sek1AbschlussManager.kopiere(fach, fach.note));
		}
	}


	/**
	 * Entfernt alle Fächer aus der Fächergruppe, die dem übergebenen Filter entsprechen.
	 *
	 * @param filter   die Funktion, um die zu entfernenden Fächer zu bestimmen
	 *
	 * @return die Liste der tatsächlich entfernten Fächer
	 */
	public @NotNull List<AbschlussFach> entferneFaecher(final @NotNull Predicate<AbschlussFach> filter) {
		final @NotNull List<AbschlussFach> selected = getFaecher(filter);
		faecher.removeAll(selected);
		return selected;
	}


	/**
	 * Bestimmt das erste Fach, welches dem übergebenen Filter entspricht.
	 *
	 * @param filter   die Funktion, die das Kriterium für das gesuchte Fach angibt.
	 *
	 * @return das Fach, sofern eines gefunden wurde, ansonsten null
	 */
	public AbschlussFach getFach(final @NotNull Predicate<AbschlussFach> filter) {
		for (final @NotNull AbschlussFach fach : faecher) {
			if (filter.test(fach)) {
				return fach;
			}
		}
		return null;
	}


	/**
	 * Bestimmt alle Fächer, welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return eine Liste der Fächer, die dem Filterkriterium entsprechen
	 */
	public @NotNull List<AbschlussFach> getFaecher(final @NotNull Predicate<AbschlussFach> filter) {
		final @NotNull List<AbschlussFach> result = new ArrayList<>();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (filter.test(fach)) {
				result.add(fach);
			}
		}
		return result;
	}


	/**
	 * Gibt die Anzahl der Fächer zurück, welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return die Anzahl der Fächer
	 */
	public int getFaecherAnzahl(final @NotNull Predicate<AbschlussFach> filter) {
		return getFaecher(filter).size();
	}


	/**
	 * Erstellt eine Zeichenkette mit einer Komma-separierten Liste der Kürzel aller Fächer,
	 * welche dem übergebenen Filterkriterium entsprechen.
	 *
	 * @param filter   die Funktion, die das Kriterium für die gesuchten Fächer angibt.
	 *
	 * @return die Zeichenkette mit einer Komma-separierten Liste der Fächerkürzel
	 */
	public @NotNull String getKuerzelListe(final @NotNull Predicate<AbschlussFach> filter) {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final @NotNull AbschlussFach fach : getFaecher(filter)) {
			if (!sb.isEmpty()) {
				sb.append(", ");
			}
			sb.append(Sek1AbschlussManager.getKuerzelLog(fach));
		}
		return sb.toString();
	}


	/**
	 * Gibt eine Komma-separierte Liste der Fächer mit ihren Noten aus.
	 */
	@Override
	public @NotNull String toString() {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (!sb.isEmpty()) {
				sb.append(", ");
			}
			sb.append(Sek1AbschlussManager.getKuerzelLog(fach) + ": " + fach.note);
		}
		return sb.toString();
	}

}
