package de.svws_nrw.core.utils.kataloge.jahrgaenge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt Hilfsmethoden in Bezug auf Stundentafeln zur Verfügung.
 */
public final class StundentafelUtils {

	private StundentafelUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/** Ein Default-Comparator für den Vergleich von Stundentafeln nach der Sortierung und der ID. */
	public static final @NotNull Comparator<Stundentafel> comparator =
			(final @NotNull Stundentafel a, final @NotNull Stundentafel b) -> {
				final int cmp = Integer.compare(a.sortierung, b.sortierung);
				return (cmp == 0) ? Long.compare(a.id, b.id) : cmp;
			};


	/** Ein Default-Comparator für den Vergleich der Fächer einer Stundentafel nach der Sortierung und der ID. */
	public static final @NotNull Comparator<StundentafelFach> comparatorFach =
			(final @NotNull StundentafelFach a, final @NotNull StundentafelFach b) -> {
				final int cmp = Integer.compare(a.sortierung, b.sortierung);
				return (cmp == 0) ? Long.compare(a.id, b.id) : cmp;
			};


	/**
	 * Gibt den Anzeigetext der Stundentafel zurück, bei allgemeinen Stundentafeln ohne Jahrgang mit dem Zusatz „(allgemein)“.
	 *
	 * @param stundentafel   die Stundentafel
	 *
	 * @return der Anzeigetext
	 */
	public static @NotNull String getText(final @NotNull Stundentafel stundentafel) {
		return (stundentafel.idJahrgang == null) ? (stundentafel.bezeichnung + " (allgemein)") : stundentafel.bezeichnung;
	}


	/**
	 * Gibt die sichtbaren Stundentafeln zurück, die zu dem Jahrgang, der Schulgliederung und der Fachklasse passen: zuerst die
	 * Stundentafeln des Jahrgangs, danach die allgemeinen Stundentafeln ohne Jahrgang, jeweils sortiert. Eine Stundentafel des
	 * Jahrgangs passt, wenn ihre Fachklasse leer ist oder übereinstimmt. Eine allgemeine Stundentafel passt, wenn Schulgliederung
	 * und Fachklasse jeweils leer sind oder übereinstimmen.
	 *
	 * @param stundentafeln       die Stundentafeln, aus denen ausgewählt wird
	 * @param idJahrgang          die ID des Jahrgangs oder null
	 * @param idSchulgliederung   die ID der Schulgliederung oder null
	 * @param idFachklasse        die ID der Fachklasse oder null
	 *
	 * @return die passenden Stundentafeln
	 */
	public static @NotNull List<Stundentafel> getMatchingStundentafeln(final @NotNull List<Stundentafel> stundentafeln, final Long idJahrgang,
			final Long idSchulgliederung, final Long idFachklasse) {
		final @NotNull List<Stundentafel> ofJahrgang = new ArrayList<>();
		final @NotNull List<Stundentafel> allgemein = new ArrayList<>();
		for (final @NotNull Stundentafel stundentafel : stundentafeln) {
			if (!stundentafel.istSichtbar || !isEmptyOrEqual(stundentafel.idFachklasse, idFachklasse)) {
				continue;
			}
			if (stundentafel.idJahrgang == null) {
				if (isMatchingSchulgliederung(stundentafel.idSchulgliederung, idSchulgliederung)) {
					allgemein.add(stundentafel);
				}
			} else if ((idJahrgang != null) && stundentafel.idJahrgang.equals(idJahrgang)) {
				ofJahrgang.add(stundentafel);
			}
		}
		ofJahrgang.sort(comparator);
		allgemein.sort(comparator);
		ofJahrgang.addAll(allgemein);
		return ofJahrgang;
	}


	/**
	 * Prüft, ob die Schulgliederung einer allgemeinen Stundentafel leer ist oder mit der Schulgliederung übereinstimmt. Eine
	 * Schulgliederung kann je nach Schuljahr verschiedene IDs haben, daher wird bei verschiedenen IDs der Core-Type verglichen.
	 *
	 * @param idStundentafel      die ID der Schulgliederung der Stundentafel oder null
	 * @param idSchulgliederung   die ID der Schulgliederung, mit der verglichen wird, oder null
	 *
	 * @return true, wenn die Schulgliederung der Stundentafel leer ist oder übereinstimmt
	 */
	public static boolean isMatchingSchulgliederung(final Long idStundentafel, final Long idSchulgliederung) {
		if (isEmptyOrEqual(idStundentafel, idSchulgliederung)) {
			return true;
		}
		if ((idStundentafel == null) || (idSchulgliederung == null)) {
			return false;
		}
		final Schulgliederung schulgliederung = Schulgliederung.data().getWertByIDOrNull(idStundentafel);
		return (schulgliederung != null) && (schulgliederung == Schulgliederung.data().getWertByIDOrNull(idSchulgliederung));
	}


	/**
	 * Gibt die sichtbaren Fächer der Stundentafel sortiert zurück, d.h. die Fächer, die bei einer Zuweisung übernommen werden.
	 *
	 * @param stundentafel   die Stundentafel
	 *
	 * @return die sichtbaren Fächer
	 */
	public static @NotNull List<StundentafelFach> getVisibleFaecher(final @NotNull Stundentafel stundentafel) {
		final @NotNull List<StundentafelFach> result = new ArrayList<>();
		for (final @NotNull StundentafelFach fach : stundentafel.faecher) {
			if (fach.istSichtbar) {
				result.add(fach);
			}
		}
		result.sort(comparatorFach);
		return result;
	}


	/**
	 * Prüft, ob der Wert leer ist oder mit der ID übereinstimmt.
	 *
	 * @param value   der Wert der Stundentafel
	 * @param id      die ID, mit der verglichen wird
	 *
	 * @return true, wenn der Wert leer ist oder übereinstimmt
	 */
	private static boolean isEmptyOrEqual(final Long value, final Long id) {
		return (value == null) || value.equals(id);
	}

}
