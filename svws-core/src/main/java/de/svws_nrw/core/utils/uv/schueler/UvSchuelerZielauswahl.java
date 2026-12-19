package de.svws_nrw.core.utils.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.core.utils.uv.UvManager;
import jakarta.validation.constraints.NotNull;

/** Aktuelle, gegebenenfalls noch unvollständige Auswahl von Zieljahrgang und Klasse im Assistenten. */
public final class UvSchuelerZielauswahl {

	/** ID des Schülers. */
	public long idSchueler = -1;

	/** Gibt an, ob die Zuordnung im Plan bereits existiert. */
	public boolean imPlan = false;

	/** Ausgewählter Zieljahrgang. */
	public Long idJahrgang;

	/** ID einer bestehenden Zielklasse. */
	public Long idKlasse;

	/** Kürzel einer neu anzulegenden Zielklasse. */
	public String kuerzelNeueKlasse;

	/** Vorlage für die Neuanlage der Klasse. */
	public Long idVorlagenklasse;

	/** Jahrgangsbeschränkung der ausgewählten Klasse. */
	public @NotNull List<Long> idsJahrgaengeErlaubt = new ArrayList<>();

	/**
	 * Prüft die aktuelle Auswahl unabhängig vom ursprünglichen Klärungsbedarf.
	 *
	 * @return true, wenn ein Jahrgang gewählt ist und die optionale Klasse dazu passt
	 */
	public boolean istGueltig() {
		return (idJahrgang != null) && UvManager.istJahrgangInSchuelergruppeZulaessig(idsJahrgaengeErlaubt, idJahrgang);
	}

	/**
	 * Vergleicht die bearbeitete Zuordnung mit dem ursprünglichen Stand im Plan.
	 *
	 * @param vergleich der ursprüngliche Vergleich für diesen Schüler
	 * @return true, wenn eine Abweichung manuell bearbeitet wurde und sich der Plan dadurch ändert
	 */
	public boolean hatUvAenderung(final @NotNull UvSchuelerPlanvergleich vergleich) {
		if (!vergleich.abweichung) {
			return false;
		}
		if ((kuerzelNeueKlasse != null) || (idJahrgang == null) || !idJahrgang.equals(vergleich.idUvJahrgang)) {
			return true;
		}
		return (idKlasse == null) ? (vergleich.idUvKlasse != null) : !idKlasse.equals(vergleich.idUvKlasse);
	}

}
