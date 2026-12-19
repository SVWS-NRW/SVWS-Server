package de.svws_nrw.core.utils.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotNull;

/** Vergleicht Quelldaten, Zuordnungsvorschlag und bisherigen UV-Planungsstand für einen Schüler. */
public final class UvSchuelerPlanvergleich {

	/** ID des Schülers. */
	public long idSchueler = -1;

	/** Status in der Schülerliste. */
	public int status = -1;

	/** Nachname des Schülers. */
	public @NotNull String nachname = "";

	/** Vorname des Schülers. */
	public @NotNull String vorname = "";

	/** Gibt an, ob der Schüler im Quellabschnitt geführt wird. */
	public boolean inQuelle = false;

	/** Gibt an, ob der Schüler bereits im Planungsabschnitt ist. */
	public boolean imPlan = false;

	/** Jahrgang im Plan vor der Bearbeitung. */
	public Long idUvJahrgang;

	/** Klasse im Plan vor der Bearbeitung. */
	public Long idUvKlasse;

	/** Abweichung zwischen Vorschlag und Plan vor der Bearbeitung. */
	public boolean abweichung = false;

	/** Jahrgang im Quellabschnitt. */
	public Long idQuelljahrgang;

	/** Klassenkürzel im Quellabschnitt. */
	public String quellklasse;

	/** Abschlussvermerk im Quellabschnitt. */
	public boolean abschluss = false;

	/** Vorgeschlagener Jahrgang im Zielplan. */
	public Long idZieljahrgang;

	/** Kürzel der vorgeschlagenen Klasse. */
	public String zielklasse;

	/** ID der eindeutig zugeordneten UV-Klasse. */
	public Long idZielklasse;

	/** Gibt an, ob bei Übernahme eine neue Klasse benötigt wird. */
	public boolean neueKlasse = false;

	/** Klassenstammdaten als Vorlage für eine neue UV-Klasse. */
	public Long idVorlagenklasse;

	/** Widerspruch oder ungeklärtes Ziel, auch bei übereinstimmender UV-Zuordnung. */
	public boolean zielkonflikt = false;

	/** Ursprünglicher Klärungsbedarf vor manuellen Korrekturen. */
	public boolean klaerungsfall = false;

	/** Hinweise zur vorgeschlagenen Zuordnung einschließlich geplanter Klassenanlagen. */
	public final @NotNull List<String> hinweise = new ArrayList<>();

	/**
	 * Ergänzt eine Information, ohne die fachliche Einstufung zu ändern.
	 *
	 * @param hinweis die Information für die Vorschau
	 */
	public void addHinweis(final @NotNull String hinweis) {
		hinweise.add(hinweis);
	}

	/**
	 * Kennzeichnet eine unvollständige Zuordnung, die bei übereinstimmenden Planungsdaten keine Abweichung begründet.
	 *
	 * @param hinweis der Grund für die erforderliche Prüfung
	 */
	public void addKlaerungsfall(final @NotNull String hinweis) {
		klaerungsfall = true;
		addHinweis(hinweis);
	}

	/**
	 * Kennzeichnet einen Klärungsfall, der auch bei übereinstimmenden Planungsdaten als Abweichung sichtbar sein soll.
	 *
	 * @param hinweis der Grund für den Zielkonflikt
	 */
	public void addZielkonflikt(final @NotNull String hinweis) {
		zielkonflikt = true;
		addKlaerungsfall(hinweis);
	}

}
