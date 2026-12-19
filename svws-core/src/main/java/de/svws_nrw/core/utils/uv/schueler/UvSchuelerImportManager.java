package de.svws_nrw.core.utils.uv.schueler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.klassen.KlassenDatenMinimal;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal;
import de.svws_nrw.asd.data.schueler.SchuelerStatusKatalogEintrag;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.core.data.jahrgang.JahrgangsDaten;
import de.svws_nrw.core.data.schueler.SchuelerListeEintrag;
import de.svws_nrw.core.data.uv.UvKlasse;
import de.svws_nrw.core.data.uv.UvPlanungsabschnitt;
import de.svws_nrw.core.data.uv.UvPlanungsabschnittSchueler;
import de.svws_nrw.core.data.uv.UvSchuelergruppe;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncAenderungen;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncZielzuordnung;
import de.svws_nrw.core.exceptions.DeveloperNotificationException;
import de.svws_nrw.core.utils.uv.UvManager;
import jakarta.validation.constraints.NotNull;

/** Berechnet aus den Lernabschnitten und dem UV-Plan die Vorschläge für einen Schülerimport. */
public final class UvSchuelerImportManager {

	private final @NotNull UvManager uv;
	private final long idPlan;
	private final long idQuelle;
	private final SchuelerStatusKatalogEintrag aktiv;
	private final @NotNull Map<Long, JahrgangsDaten> jahrgaenge = new HashMap<>();
	private final @NotNull Map<Long, SchuelerLernabschnittsdatenMinimal> quelle = new HashMap<>();
	private final @NotNull Map<Long, SchuelerLernabschnittsdatenMinimal> ziel = new HashMap<>();
	private final @NotNull Map<Long, KlassenDaten> quellklassen = new HashMap<>();
	private final @NotNull Map<Long, KlassenDatenMinimal> zielklassen = new HashMap<>();
	private final @NotNull Map<String, KlassenDatenMinimal> vorlagen = new HashMap<>();
	private final @NotNull Map<String, UvKlasse> planklassen = new HashMap<>();
	private final @NotNull Set<String> mehrdeutigeKuerzel = new HashSet<>();

	/** Vergleich aller Schüler aus Quellabschnitt und Zielplan. */
	public final @NotNull List<UvSchuelerPlanvergleich> planvergleiche = new ArrayList<>();

	/**
	 * Berechnet die Vorschläge für einen Schülerimport ohne Änderungen am Zielplan.
	 *
	 * @param uv          die UV-Daten
	 * @param plan        der Zielplan
	 * @param abschnitt   der Quellabschnitt
	 * @param eingabe     geladene Daten und Einstellungen für diesen Import
	 */
	public UvSchuelerImportManager(final @NotNull UvManager uv, final @NotNull UvPlanungsabschnitt plan,
			final @NotNull Schuljahresabschnitt abschnitt, final @NotNull UvSchuelerImportEingabe eingabe) {
		this.uv = uv;
		idPlan = plan.id;
		idQuelle = abschnitt.id;
		aktiv = SchuelerStatus.AKTIV.daten(abschnitt.schuljahr);
		for (final @NotNull JahrgangsDaten jahrgang : uv.jahrgangsdatenGetMenge()) {
			jahrgaenge.put(jahrgang.id, jahrgang);
		}
		for (final @NotNull UvKlasse klasse : uv.klasseGetMengeByPlanungsabschnitt(plan)) {
			if (klasse.idSchuljahresabschnitt == eingabe.idZielabschnitt) {
				final @NotNull String key = UvManager.normalisiereKlassenkuerzel(klasse.kuerzel);
				if (planklassen.put(key, klasse) != null) {
					mehrdeutigeKuerzel.add(key);
				}
			}
		}
		for (final @NotNull SchuelerLernabschnittsdatenMinimal daten : eingabe.lernabschnitte) {
			if (daten.wechselNr == 0) {
				quelle.put(daten.schuelerID, daten);
			}
		}
		for (final @NotNull SchuelerLernabschnittsdatenMinimal daten : eingabe.zielabschnitte) {
			if (daten.wechselNr == 0) {
				ziel.put(daten.schuelerID, daten);
			}
		}
		for (final @NotNull KlassenDaten klasse : eingabe.quellklassen) {
			quellklassen.put(klasse.id, klasse);
		}
		for (final @NotNull KlassenDatenMinimal klasse : eingabe.folgeklassen) {
			zielklassen.put(klasse.id, klasse);
			if (klasse.kuerzel != null) {
				vorlagen.put(UvManager.normalisiereKlassenkuerzel(klasse.kuerzel), klasse);
			}
		}
		berechneVorschlaege(eingabe);
		vergleicheMitPlan(plan, eingabe.klassenzuweisungenUebernehmen);
	}

	/* Ergänzt den bisherigen Planungsstand und nimmt auch Schüler ohne eigenen Vorschlag in die Vorschau auf. */
	private void vergleicheMitPlan(final @NotNull UvPlanungsabschnitt plan, final boolean klassenUebernehmen) {
		final @NotNull Map<Long, UvSchuelerPlanvergleich> nachSchueler = new HashMap<>();
		for (final @NotNull UvSchuelerPlanvergleich vergleich : planvergleiche) {
			vergleich.inQuelle = true;
			nachSchueler.put(vergleich.idSchueler, vergleich);
		}

		for (final @NotNull UvPlanungsabschnittSchueler person : uv.planungsabschnittSchuelerGetMengeByPlanungsabschnitt(plan)) {
			UvSchuelerPlanvergleich vergleich = nachSchueler.get(person.idSchueler);
			if (vergleich == null) {
				vergleich = new UvSchuelerPlanvergleich();
				vergleich.idSchueler = person.idSchueler;
				vergleich.status = person.daten.status;
				vergleich.nachname = person.daten.nachname;
				vergleich.vorname = person.daten.vorname;
				vergleich.inQuelle = quelle.containsKey(person.idSchueler);
				planvergleiche.add(vergleich);
			} else if (!vergleich.abschluss) {
				vergleich.abweichung = vergleich.zielkonflikt || (vergleich.idZieljahrgang == null)
						|| (vergleich.idZieljahrgang != person.idJahrgang) || (klassenUebernehmen && weichtKlasseAb(vergleich, person.idKlasse));
			}
			vergleich.imPlan = true;
			vergleich.idUvJahrgang = person.idJahrgang;
			vergleich.idUvKlasse = person.idKlasse;
		}
	}

	/* Ohne konkreten Klassenvorschlag darf eine zum Zieljahrgang passende UV-Klasse bestehen bleiben. */
	private boolean weichtKlasseAb(final @NotNull UvSchuelerPlanvergleich vergleich, final Long idKlasse) {
		if (vergleich.idZielklasse != null) {
			return !vergleich.idZielklasse.equals(idKlasse);
		}
		if (vergleich.zielklasse != null) {
			return true;
		}
		if (idKlasse == null) {
			return false;
		}
		final UvKlasse klasse = uv.klasseGetByIdOrNull(idKlasse);
		if ((klasse == null) || (vergleich.idZieljahrgang == null)) {
			return true;
		}
		final @NotNull UvSchuelergruppe gruppe = uv.schuelergruppeGetByKlasse(klasse);
		return !UvManager.istJahrgangInSchuelergruppeZulaessig(gruppe.idsJahrgaengeErlaubt, vergleich.idZieljahrgang);
	}

	private void berechneVorschlaege(final @NotNull UvSchuelerImportEingabe eingabe) {
		for (final @NotNull SchuelerListeEintrag person : eingabe.schueler) {
			final SchuelerLernabschnittsdatenMinimal daten = quelle.get(person.id);
			if ((daten == null) && (person.idSchuljahresabschnittSchueler != idQuelle)) {
				continue;
			}
			final @NotNull UvSchuelerPlanvergleich vergleich = erstelleVorschlag(person, daten, eingabe);
			pruefePlanklasse(vergleich, eingabe.createMissingKlassen);
			if (vergleich.neueKlasse) {
				vergleich.addHinweis("Zielklasse ist zur Neuanlage vorgesehen.");
			}
			planvergleiche.add(vergleich);
		}
	}

	private @NotNull UvSchuelerPlanvergleich erstelleVorschlag(final @NotNull SchuelerListeEintrag person, final SchuelerLernabschnittsdatenMinimal daten,
			final @NotNull UvSchuelerImportEingabe eingabe) {
		final boolean folgejahrgang = eingabe.folgejahrgang;
		final boolean klassen = eingabe.klassenzuweisungenUebernehmen;
		final @NotNull UvSchuelerPlanvergleich vergleich = new UvSchuelerPlanvergleich();
		vergleich.idSchueler = person.id;
		vergleich.nachname = person.nachname;
		vergleich.vorname = person.vorname;
		vergleich.status = person.status;

		final KlassenDaten klasse = (daten == null) ? null : quellklassen.get(daten.klassenID);
		vergleich.quellklasse = (klasse == null) ? null : klasse.kuerzel;
		vergleich.idQuelljahrgang = (daten == null) ? null : daten.jahrgangID;
		final Versetzungsvermerk eintrag = (daten == null) ? null : Versetzungsvermerk.data().getWertByIDOrNull(daten.idVersetzungsvermerk);
		vergleich.abschluss = eintrag == Versetzungsvermerk.ABSCHLUSS;

		final boolean individuell = folgejahrgang && eingabe.versetzungsvermerkeBeruecksichtigen;
		final Versetzungsvermerk vermerk = individuell ? eintrag : null;
		final Long idFolgeklasse = (individuell && (daten != null)) ? daten.folgeklassenID : null;
		final KlassenDatenMinimal folgeklasse = zielklassen.get(idFolgeklasse);
		final boolean verbleib = bleibtImJahrgang(vermerk);
		final boolean vorversetzt = vermerk == Versetzungsvermerk.VORVERSETZT;
		vergleich.idZieljahrgang = (folgejahrgang)
				? ermittleFolgejahrgang(vergleich.idQuelljahrgang, folgeklasse, verbleib, vorversetzt)
				: vergleich.idQuelljahrgang;
		if (klassen) {
			if ((folgeklasse != null) && (folgeklasse.kuerzel != null)) {
				vergleich.zielklasse = kuerzel(folgeklasse.kuerzel);
			} else if (!verbleib && !vorversetzt && (klasse != null)) {
				vergleich.zielklasse = kuerzel(folgejahrgang ? klasse.kuerzelFolgeklasse : klasse.kuerzel);
			}
		}

		final KlassenDatenMinimal zielklasse = uebernehmeZielabschnitt(vergleich, klassen);
		pruefeZuordnung(vergleich, daten, vorversetzt, klassen);
		if ((idFolgeklasse != null) && (folgeklasse == null)) {
			vergleich.addZielkonflikt("Individuelle Folgeklasse nicht gefunden.");
		} else if (!vorversetzt && klassen && (vergleich.zielklasse == null)) {
			if (verbleib && (folgeklasse == null)) {
				vergleich.addKlaerungsfall("Der Versetzungsvermerk sieht einen Verbleib im Jahrgang vor. Eine individuelle Folgeklasse fehlt.");
			} else if (folgejahrgang && (klasse != null) && (folgeklasse == null)) {
				vergleich.addKlaerungsfall("Für die bisherige Klasse ist keine Folgeklasse hinterlegt.");
			} else {
				vergleich.addKlaerungsfall("Zielklasse fehlt.");
			}
		}
		if (vergleich.zielklasse != null) {
			vergleich.idVorlagenklasse = ermittleVorlage(vergleich.zielklasse, zielklasse, folgeklasse, klasse);
		}
		return vergleich;
	}

	private Long ermittleVorlage(final @NotNull String kuerzel, final KlassenDatenMinimal zielklasse,
			final KlassenDatenMinimal folgeklasse, final KlassenDaten quellklasse) {
		final @NotNull String schluessel = UvManager.normalisiereKlassenkuerzel(kuerzel);
		if (planklassen.containsKey(schluessel)) {
			return null;
		}
		if (zielklasse != null) {
			return zielklasse.id;
		}
		if (folgeklasse != null) {
			return folgeklasse.id;
		}
		final KlassenDatenMinimal vorlage = vorlagen.get(schluessel);
		if (vorlage != null) {
			return vorlage.id;
		}
		return (quellklasse == null) ? null : quellklasse.id;
	}

	private void pruefeZuordnung(final @NotNull UvSchuelerPlanvergleich vergleich, final SchuelerLernabschnittsdatenMinimal daten,
			final boolean vorversetzt, final boolean klassen) {
		final boolean jahrgangFehlt = (vergleich.idZieljahrgang == null) || !jahrgaenge.containsKey(vergleich.idZieljahrgang);
		if (vorversetzt && (jahrgangFehlt || (klassen && (vergleich.zielklasse == null)))) {
			vergleich.addZielkonflikt("Vorversetzung ohne eindeutige Zielzuordnung. Bitte das Ziel prüfen.");
		}
		if (!vergleich.abschluss && ((aktiv == null) || (vergleich.status != aktiv.id))
				&& (uv.planungsabschnittSchuelerGetByIdOrNull(idPlan, vergleich.idSchueler) == null)) {
			vergleich.addKlaerungsfall("Der Schüler hat keinen aktiven Status.");
		}
		if (daten == null) {
			vergleich.addKlaerungsfall("Kein aktueller Lernabschnitt in der Quelle.");
		} else if (!vorversetzt && jahrgangFehlt) {
			vergleich.addKlaerungsfall("Zieljahrgang fehlt.");
		}
	}

	private static String kuerzel(final String wert) {
		return ((wert == null) || wert.trim().isEmpty()) ? null : wert.trim();
	}

	private static boolean bleibtImJahrgang(final Versetzungsvermerk vermerk) {
		return (vermerk == Versetzungsvermerk.FREIWILLIG_ZURUECK)
				|| (vermerk == Versetzungsvermerk.NICHT_VERSETZT)
				|| (vermerk == Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG)
				|| (vermerk == Versetzungsvermerk.VERBLEIB_SCHULEINGANGSPHASE)
				|| (vermerk == Versetzungsvermerk.VERBLEIB_STUFE);
	}

	private Long ermittleFolgejahrgang(final Long idQuelleJahrgang, final KlassenDatenMinimal klasse, final boolean verbleib, final boolean vorversetzt) {
		if ((klasse != null) && (klasse.idJahrgang != null)) {
			return klasse.idJahrgang;
		}
		if (verbleib) {
			return idQuelleJahrgang;
		}
		final JahrgangsDaten jahrgang = jahrgaenge.get(idQuelleJahrgang);
		return (vorversetzt || (jahrgang == null)) ? null : jahrgang.idFolgejahrgang;
	}

	private @NotNull String jahrgangText(final long id) {
		final JahrgangsDaten jahrgang = jahrgaenge.get(id);
		return ((jahrgang == null) || (jahrgang.kuerzel == null)) ? ("" + id) : jahrgang.kuerzel;
	}

	/* Bereits vollzogene Wechsel haben Vorrang. Abweichende Prognosen bleiben zur Prüfung sichtbar. */
	private KlassenDatenMinimal uebernehmeZielabschnitt(final @NotNull UvSchuelerPlanvergleich vergleich, final boolean klassen) {
		final SchuelerLernabschnittsdatenMinimal daten = ziel.get(vergleich.idSchueler);
		if (daten == null) {
			return null;
		}
		final KlassenDatenMinimal klasse = zielklassen.get(daten.klassenID);
		Long jahrgang = daten.jahrgangID;
		if ((jahrgang == null) && (klasse != null)) {
			jahrgang = klasse.idJahrgang;
		}
		if (jahrgang != null) {
			if ((vergleich.idZieljahrgang != null) && !jahrgang.equals(vergleich.idZieljahrgang)) {
				vergleich.addZielkonflikt("Ziel-Lernabschnitt: Jahrgang " + jahrgangText(jahrgang)
						+ ". Aus den Quelldaten ergibt sich Jahrgang " + jahrgangText(vergleich.idZieljahrgang) + ".");
				if (daten.klassenID == null) {
					vergleich.zielklasse = null;
				}
			}
			vergleich.idZieljahrgang = jahrgang;
		}
		if (!klassen || (daten.klassenID == null)) {
			return null;
		}
		final String name = (klasse == null) ? null : kuerzel(klasse.kuerzel);
		if (name == null) {
			vergleich.addZielkonflikt("Die Klasse des Ziel-Lernabschnitts wurde nicht gefunden.");
		} else if ((vergleich.zielklasse != null)
				&& !UvManager.normalisiereKlassenkuerzel(name).equals(UvManager.normalisiereKlassenkuerzel(vergleich.zielklasse))) {
			vergleich.addZielkonflikt("Ziel-Lernabschnitt: Klasse " + name + ". Aus den Quelldaten ergibt sich Klasse " + vergleich.zielklasse + ".");
		}
		if ((klasse != null) && (klasse.idJahrgang != null) && !klasse.idJahrgang.equals(jahrgang)) {
			vergleich.addZielkonflikt("Jahrgang und Klasse im Ziel-Lernabschnitt widersprechen sich.");
		}
		vergleich.zielklasse = name;
		return klasse;
	}

	private void pruefePlanklasse(final @NotNull UvSchuelerPlanvergleich vergleich, final boolean neueKlassen) {
		if (vergleich.zielklasse == null) {
			return;
		}
		final @NotNull String key = UvManager.normalisiereKlassenkuerzel(vergleich.zielklasse);
		if (mehrdeutigeKuerzel.contains(key)) {
			vergleich.addZielkonflikt("Mehrere Zielklassen mit diesem Kürzel vorhanden.");
			return;
		}
		final UvKlasse klasse = planklassen.get(key);
		if (klasse == null) {
			vergleich.neueKlasse = neueKlassen && (vergleich.zielklasse.length() <= 15);
			if (!vergleich.neueKlasse) {
				vergleich.idVorlagenklasse = null;
				vergleich.addKlaerungsfall("Zielklasse fehlt im UV-Plan.");
			}
			return;
		}
		vergleich.idZielklasse = klasse.id;
		final @NotNull UvSchuelergruppe gruppe = uv.schuelergruppeGetByKlasse(klasse);
		if ((vergleich.idZieljahrgang != null)
				&& !UvManager.istJahrgangInSchuelergruppeZulaessig(gruppe.idsJahrgaengeErlaubt, vergleich.idZieljahrgang)) {
			vergleich.addZielkonflikt("Zielklasse und Zieljahrgang passen nicht zusammen.");
		}
	}

	/**
	 * Erstellt aus den ausgewählten Zuordnungen und Löschungen den zu bestätigenden Auftrag.
	 *
	 * @param idZielplan       der zu synchronisierende Plan
	 * @param idZielabschnitt  der Schuljahresabschnitt neuer Klassen
	 * @param zuordnungen      die ausgewählten Anlagen und Änderungen
	 * @param idsZuEntfernen   die aus dem Plan zu entfernenden Schüler
	 * @return der vollständige Auftrag mit temporären Referenzen für neue Klassen
	 */
	public static @NotNull UvSchuelerSyncAenderungen erstelleSyncAuftrag(final long idZielplan, final long idZielabschnitt,
			final @NotNull List<UvSchuelerZielauswahl> zuordnungen, final @NotNull List<Long> idsZuEntfernen) {
		final @NotNull UvSchuelerSyncAenderungen auftrag = new UvSchuelerSyncAenderungen();
		auftrag.idsZuEntfernen.addAll(idsZuEntfernen);
		final @NotNull Map<String, UvSchuelerSyncKlassenanlage> klassen = new HashMap<>();
		final @NotNull Set<String> vorlagenkonflikte = new HashSet<>();
		for (final @NotNull UvSchuelerZielauswahl auswahl : zuordnungen) {
			if ((auswahl.idJahrgang == null) || !auswahl.istGueltig()) {
				throw new DeveloperNotificationException("Zieljahrgang und Zielklasse prüfen.");
			}
			final @NotNull UvSchuelerSyncZielzuordnung daten = new UvSchuelerSyncZielzuordnung();
			daten.idPlanungsabschnitt = idZielplan;
			daten.idSchueler = auswahl.idSchueler;
			daten.idJahrgang = auswahl.idJahrgang;
			if (auswahl.kuerzelNeueKlasse == null) {
				daten.idKlasse = auswahl.idKlasse;
			} else {
				daten.idKlasse = erfasseKlasse(auftrag.neueKlassen, klassen, vorlagenkonflikte, idZielabschnitt,
						auswahl.kuerzelNeueKlasse, auswahl.idVorlagenklasse, auswahl.idsJahrgaengeErlaubt);
			}
			if (auswahl.imPlan) {
				auftrag.aenderungen.add(daten);
			} else {
				auftrag.anlagen.add(daten);
			}
		}
		return auftrag;
	}

	/**
	 * Ermittelt neue Klassen aus der gesamten Vorschau, damit auch Teilimporte alle Jahrgänge berücksichtigen.
	 *
	 * @param idZielabschnitt      der Schuljahresabschnitt der neuen Klassen
	 * @param vergleiche           alle Schüler der Vorschau
	 * @param vorlagenkonflikte    nimmt die normalisierten Kürzel mit widersprüchlichen Vorlagen auf
	 * @return die Klassen in der Reihenfolge ihres ersten Auftretens
	 */
	public static @NotNull List<UvSchuelerSyncKlassenanlage> erstelleKlassenvorschlaege(final long idZielabschnitt,
			final @NotNull List<UvSchuelerPlanvergleich> vergleiche, final @NotNull Set<String> vorlagenkonflikte) {
		final @NotNull List<UvSchuelerSyncKlassenanlage> neueKlassen = new ArrayList<>();
		final @NotNull Map<String, UvSchuelerSyncKlassenanlage> klassen = new HashMap<>();
		for (final @NotNull UvSchuelerPlanvergleich vergleich : vergleiche) {
			if (vergleich.neueKlasse && (vergleich.zielklasse != null) && (vergleich.idZieljahrgang != null)) {
				erfasseKlasse(neueKlassen, klassen, vorlagenkonflikte, idZielabschnitt,
						vergleich.zielklasse, vergleich.idVorlagenklasse, List.of(vergleich.idZieljahrgang));
			}
		}
		return neueKlassen;
	}

	/* Vergibt pro normalisiertem Kürzel eine temporäre ID und bündelt Jahrgänge und Vorlagen aller Verweise. */
	private static long erfasseKlasse(final @NotNull List<UvSchuelerSyncKlassenanlage> neueKlassen,
			final @NotNull Map<String, UvSchuelerSyncKlassenanlage> klassenByKuerzel, final @NotNull Set<String> vorlagenkonflikte,
			final long idZielabschnitt, final @NotNull String kuerzel, final Long idVorlagenklasse, final @NotNull List<Long> idsJahrgaengeErlaubt) {
		final @NotNull String schluessel = UvManager.normalisiereKlassenkuerzel(kuerzel);
		UvSchuelerSyncKlassenanlage klasse = klassenByKuerzel.get(schluessel);
		final boolean ersteAngabe = klasse == null;
		if (klasse == null) {
			klasse = new UvSchuelerSyncKlassenanlage();
			klasse.id = -(neueKlassen.size() + 2L);
			klasse.idSchuljahresabschnitt = idZielabschnitt;
			klasse.kuerzel = kuerzel;
			klassenByKuerzel.put(schluessel, klasse);
			neueKlassen.add(klasse);
		}
		vereinigeJahrgaenge(klasse, idsJahrgaengeErlaubt, ersteAngabe);
		beruecksichtigeVorlage(klasse, schluessel, idVorlagenklasse, vorlagenkonflikte);
		return klasse.id;
	}

	/* Eine leere Liste erlaubt alle Jahrgänge und bleibt auch bei weiteren eingeschränkten Angaben uneingeschränkt. */
	private static void vereinigeJahrgaenge(final @NotNull UvSchuelerSyncKlassenanlage klasse, final @NotNull List<Long> ids, final boolean ersteAngabe) {
		if (ids.isEmpty()) {
			klasse.idsJahrgaengeErlaubt.clear();
		} else if (ersteAngabe || !klasse.idsJahrgaengeErlaubt.isEmpty()) {
			for (final @NotNull Long id : ids) {
				if (!klasse.idsJahrgaengeErlaubt.contains(id)) {
					klasse.idsJahrgaengeErlaubt.add(id);
				}
			}
		}
	}

	/* Nach einem Widerspruch darf auch eine spätere Angabe keine Vorlage mehr festlegen. */
	private static void beruecksichtigeVorlage(final @NotNull UvSchuelerSyncKlassenanlage klasse, final @NotNull String schluessel, final Long idVorlagenklasse,
			final @NotNull Set<String> vorlagenkonflikte) {
		if ((idVorlagenklasse == null) || vorlagenkonflikte.contains(schluessel)) {
			return;
		}
		if ((klasse.idVorlagenklasse != null) && !idVorlagenklasse.equals(klasse.idVorlagenklasse)) {
			klasse.idVorlagenklasse = null;
			vorlagenkonflikte.add(schluessel);
		} else {
			klasse.idVorlagenklasse = idVorlagenklasse;
		}
	}

}
