package de.svws_nrw.service.schule.schuldatei;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import de.svws_nrw.schulen.v1.data.SchuldateiEintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.utils.SchuldateiUtils;
import jakarta.validation.constraints.NotNull;

/**
 * Hilfsmethoden zur Auswertung der Adressen einer Organisationseinheit der Schuldatei für ein Schuljahr.
 */
final class SchuldateiOrganisationseinheitUtils {

	/**
	 * Prüft, ob ein Eintrag der Schuldatei in dem Schuljahr gültig ist. Ein Eintrag mit fehlerhafter Datumsangabe lässt sich keinem Schuljahr
	 * zuordnen und gilt als nicht gültig.
	 *
	 * @param eintrag     der Eintrag
	 * @param schuljahr   das Schuljahr
	 *
	 * @return true, wenn der Eintrag gültig ist
	 */
	static boolean isValid(final @NotNull SchuldateiEintrag eintrag, final int schuljahr) {
		try {
			return SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag);
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return false;
		}
	}


	/**
	 * Liefert die in dem Schuljahr gültigen Adressen der Organisationseinheit.
	 *
	 * @param oe          die Organisationseinheit
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die gültigen Adressen
	 */
	static @NotNull List<SchuldateiOrganisationseinheitAdresse> getValidAdressen(final @NotNull SchuldateiOrganisationseinheit oe, final int schuljahr) {
		final List<SchuldateiOrganisationseinheitAdresse> result = new ArrayList<>();
		for (final SchuldateiOrganisationseinheitAdresse adresse : oe.adressen) {
			if (isValid(adresse, schuljahr)) {
				result.add(adresse);
			}
		}
		return result;
	}


	/**
	 * Bestimmt den Hauptstandort unter den übergebenen, in dem Schuljahr gültigen Adressen. Der Hauptstandort ist die als Hauptstandort
	 * gekennzeichnete Adresse, deren Gültigkeit am längsten währt. Ist die Kennzeichnung fehlerhaft (keine Adresse ist gekennzeichnet,
	 * mehrere Adressen enden am selben Tag oder ein Datum ist fehlerhaft), so gibt es keinen Hauptstandort.
	 *
	 * @param adressen   die gültigen Adressen
	 *
	 * @return der Hauptstandort oder null
	 */
	static SchuldateiOrganisationseinheitAdresse findHauptstandort(final @NotNull List<SchuldateiOrganisationseinheitAdresse> adressen) {
		SchuldateiOrganisationseinheitAdresse result = null;
		boolean ambiguous = false;
		try {
			for (final SchuldateiOrganisationseinheitAdresse adresse : adressen) {
				if (!"1".equals(adresse.hauptstandortadresse)) {
					continue;
				}
				final int cmp = (result == null) ? 1 : SchuldateiUtils.compare(adresse.gueltigbis, result.gueltigbis);
				if (cmp > 0) {
					result = adresse;
					ambiguous = false;
				} else if (cmp == 0) {
					ambiguous = true;
				}
			}
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return null;
		}
		return ambiguous ? null : result;
	}


	/**
	 * Bestimmt die Adresse, die als Anschrift der Organisationseinheit dient: der Hauptstandort oder, falls dieser nicht bestimmt
	 * werden kann, die gültige Adresse mit der kleinsten Liegenschaftsnummer.
	 *
	 * @param adressen   die gültigen Adressen
	 *
	 * @return die Adresse oder null, wenn es keine gültige Adresse gibt
	 */
	static SchuldateiOrganisationseinheitAdresse findAnschrift(final @NotNull List<SchuldateiOrganisationseinheitAdresse> adressen) {
		final SchuldateiOrganisationseinheitAdresse hauptstandort = findHauptstandort(adressen);
		return (hauptstandort != null) ? hauptstandort
				: adressen.stream().min(Comparator.comparingInt((final SchuldateiOrganisationseinheitAdresse a) -> a.liegenschaft).thenComparingInt(a -> a.id)).orElse(null);
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiOrganisationseinheitUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
