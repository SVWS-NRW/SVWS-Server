package de.svws_nrw.core.utils.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.klassen.KlassenDatenMinimal;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal;
import de.svws_nrw.core.data.schueler.SchuelerListeEintrag;
import jakarta.validation.constraints.NotNull;

/** Lokal geladene Daten und Einstellungen für eine Berechnung der Schülervorschläge. */
public final class UvSchuelerImportEingabe {

	/** Schuljahresabschnitt der Zielklassen. */
	public long idZielabschnitt = -1;

	/** Bei einem Schuljahreswechsel den Folgejahrgang ermitteln. */
	public boolean folgejahrgang = false;

	/** Versetzungsvermerke und individuelle Folgeklassen beim Übergang auswerten. */
	public boolean versetzungsvermerkeBeruecksichtigen = true;

	/** Eine Klasse zusätzlich zum Jahrgang vorschlagen. */
	public boolean klassenzuweisungenUebernehmen = true;

	/** Fehlende Klassen zur Anlage im UV-Plan vorschlagen. */
	public boolean createMissingKlassen = false;

	/** Schülerliste des Quellabschnitts. */
	public @NotNull List<SchuelerListeEintrag> schueler = new ArrayList<>();

	/** Lernabschnitte der Quelle. */
	public @NotNull List<SchuelerLernabschnittsdatenMinimal> lernabschnitte = new ArrayList<>();

	/** Lernabschnitte im abweichenden Zielabschnitt, sonst leer. */
	public @NotNull List<SchuelerLernabschnittsdatenMinimal> zielabschnitte = new ArrayList<>();

	/** Klassen der Quelle einschließlich ihrer Folgeklassenkürzel. */
	public @NotNull List<KlassenDaten> quellklassen = new ArrayList<>();

	/** Klassen des abweichenden Zielabschnitts, sonst leer. */
	public @NotNull List<KlassenDatenMinimal> folgeklassen = new ArrayList<>();

}
