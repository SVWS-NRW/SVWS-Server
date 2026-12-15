package de.svws_nrw.core.types.reporting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.reporting.ReportingEMailDaten;
import de.svws_nrw.core.data.reporting.ReportingReportvorlageParameter;
import de.svws_nrw.core.data.reporting.ReportingReportvorlageParameterGruppe;
import de.svws_nrw.core.data.reporting.ReportingSortierungDefinitionGruppe;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.reporting.reportvorlagekonfiguration.ReportingReportvorlageSchulformen;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

class TestReportingReportvorlage {

	/** Erlaubtes Muster: nur ASCII-Buchstaben, Ziffern, Unterstriche und Bindestriche – keine Umlaute, kein ß. */
	private static final Pattern PATTERN_ERLAUBTE_ZEICHEN = Pattern.compile("^[a-zA-Z0-9_-]+$");

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	void testBezeichnungenSindEindeutigCaseInsensitive() {
		final Map<String, List<String>> bezeichnungToEnumNamen = new LinkedHashMap<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			final String key = normalize(reportvorlage.getBezeichnung());
			bezeichnungToEnumNamen.computeIfAbsent(key, k -> new ArrayList<>()).add(reportvorlage.name());
		}

		final List<String> konflikte = new ArrayList<>();
		for (final Map.Entry<String, List<String>> entry : bezeichnungToEnumNamen.entrySet()) {
			if (entry.getValue().size() > 1) {
				konflikte.add("Bezeichnung '" + entry.getKey() + "' mehrfach verwendet von: " + entry.getValue());
			}
		}

		if (!konflikte.isEmpty()) {
			fail("Nicht eindeutige Reportvorlagen-Bezeichnungen (case-insensitive):\n" + String.join("\n", konflikte));
		}
	}

	@Test
	void testGruppenUndParameterProEnumWertEindeutigCaseInsensitive() {
		final List<String> konflikte = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			final Map<String, List<String>> gruppenNamen = new LinkedHashMap<>();
			final Map<String, List<String>> parameterNamen = new LinkedHashMap<>();

			for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
				if (gruppe == null) {
					continue;
				}

				final String gruppenNameOriginal = (gruppe.name == null) ? "" : gruppe.name;
				final String gruppenNameNorm = normalize(gruppenNameOriginal);
				gruppenNamen.computeIfAbsent(gruppenNameNorm, k -> new ArrayList<>()).add(gruppenNameOriginal);

				if (gruppe.reportvorlageParameter == null) {
					continue;
				}

				for (final ReportingReportvorlageParameter parameter : gruppe.reportvorlageParameter) {
					if (parameter == null) {
						continue;
					}
					final String parameterNameOriginal = (parameter.name == null) ? "" : parameter.name;
					final String parameterNameNorm = normalize(parameterNameOriginal);
					parameterNamen.computeIfAbsent(parameterNameNorm, k -> new ArrayList<>())
							.add(parameterNameOriginal + " (Gruppe: " + gruppenNameOriginal + ")");
				}
			}

			for (final Map.Entry<String, List<String>> entry : gruppenNamen.entrySet()) {
				if (entry.getValue().size() > 1) {
					konflikte.add("[" + reportvorlage.name() + "] Gruppenname '" + entry.getKey() + "' mehrfach: " + entry.getValue());
				}
			}

			for (final Map.Entry<String, List<String>> entry : parameterNamen.entrySet()) {
				if (entry.getValue().size() > 1) {
					konflikte.add("[" + reportvorlage.name() + "] Parametername '" + entry.getKey()
							+ "' über alle Gruppen mehrfach: " + entry.getValue());
				}
			}
		}

		if (!konflikte.isEmpty()) {
			fail("Nicht eindeutige Gruppen-/Parameternamen pro Enum-Wert (case-insensitive):\n" + String.join("\n", konflikte));
		}
	}

	@Test
	void testGruppenUndParameternamenSindNichtLeer() {
		final List<String> fehler = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
				if (gruppe == null) {
					fehler.add("[" + reportvorlage.name() + "] Gruppe ist null");
					continue;
				}

				if ((gruppe.name == null) || gruppe.name.isBlank()) {
					fehler.add("[" + reportvorlage.name() + "] Gruppenname ist leer/null");
				}

				if (gruppe.reportvorlageParameter == null) {
					fehler.add("[" + reportvorlage.name() + "] Parameterliste der Gruppe '" + gruppe.name + "' ist null");
					continue;
				}

				for (final ReportingReportvorlageParameter parameter : gruppe.reportvorlageParameter) {
					if (parameter == null) {
						fehler.add("[" + reportvorlage.name() + "] Parameter in Gruppe '" + gruppe.name + "' ist null");
						continue;
					}
					if ((parameter.name == null) || parameter.name.isBlank()) {
						fehler.add("[" + reportvorlage.name() + "] Parametername ist leer/null (Gruppe: '" + gruppe.name + "')");
					}
				}
			}
		}

		if (!fehler.isEmpty()) {
			fail("Leere/ungültige Gruppen- oder Parameternamen gefunden:\n" + String.join("\n", fehler));
		}
	}

	@Test
	void testBezeichnungenEnthaltenNurErlaubteZeichen() {
		final List<String> fehler = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			final String bezeichnung = reportvorlage.getBezeichnung();

			if (bezeichnung.contains(" ")) {
				fehler.add("[" + reportvorlage.name() + "] Bezeichnung '" + bezeichnung + "' enthält Leerzeichen");
			}

			if (!bezeichnung.isEmpty() && !PATTERN_ERLAUBTE_ZEICHEN.matcher(bezeichnung).matches()) {
				fehler.add("[" + reportvorlage.name() + "] Bezeichnung '" + bezeichnung
						+ "' enthält unerlaubte Zeichen (erlaubt: a-zA-Z, 0-9, _, -)");
			}
		}

		if (!fehler.isEmpty()) {
			fail("Bezeichnungen mit unerlaubten Zeichen gefunden:\n" + String.join("\n", fehler));
		}
	}

	@Test
	void testGruppennamenEnthaltenNurErlaubteZeichen() {
		final List<String> fehler = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
				if ((gruppe == null) || (gruppe.name == null) || gruppe.name.isBlank()) {
					continue;
				}

				if (gruppe.name.contains(" ")) {
					fehler.add("[" + reportvorlage.name() + "] Gruppenname '" + gruppe.name + "' enthält Leerzeichen");
				}

				if (!PATTERN_ERLAUBTE_ZEICHEN.matcher(gruppe.name).matches()) {
					fehler.add("[" + reportvorlage.name() + "] Gruppenname '" + gruppe.name
							+ "' enthält unerlaubte Zeichen (erlaubt: a-zA-Z, 0-9, _, -)");
				}
			}
		}

		if (!fehler.isEmpty()) {
			fail("Gruppennamen mit unerlaubten Zeichen gefunden:\n" + String.join("\n", fehler));
		}
	}

	@Test
	void testParameternamenEnthaltenNurErlaubteZeichen() {
		final List<String> fehler = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
				if ((gruppe == null) || (gruppe.reportvorlageParameter == null)) {
					continue;
				}

				final String gruppenName = (gruppe.name == null) ? "<unbekannt>" : gruppe.name;

				for (final ReportingReportvorlageParameter parameter : gruppe.reportvorlageParameter) {
					if ((parameter == null) || (parameter.name == null) || parameter.name.isBlank()) {
						continue;
					}

					if (parameter.name.contains(" ")) {
						fehler.add("[" + reportvorlage.name() + "] Parametername '" + parameter.name
								+ "' (Gruppe: '" + gruppenName + "') enthält Leerzeichen");
					}

					if (!PATTERN_ERLAUBTE_ZEICHEN.matcher(parameter.name).matches()) {
						fehler.add("[" + reportvorlage.name() + "] Parametername '" + parameter.name
								+ "' (Gruppe: '" + gruppenName + "') enthält unerlaubte Zeichen (erlaubt: a-zA-Z, 0-9, _, -)");
					}
				}
			}
		}

		if (!fehler.isEmpty()) {
			fail("Parameternamen mit unerlaubten Zeichen gefunden:\n" + String.join("\n", fehler));
		}
	}

	/** Nennt eine Vorlage keine Schulform, so steht sie jeder Schule offen - auch ohne bekannte Schulform. */
	@Test
	void testEineVorlageOhneSchulformenGiltUeberall() {
		final ReportingReportvorlage reportvorlage = ersteVorlageMitSchulformen(false);

		for (final Schulform schulform : Schulform.values()) {
			assertTrue(reportvorlage.giltFuerSchulform(schulform), schulform.name());
		}
		assertTrue(reportvorlage.giltFuerSchulform(null));
	}

	/** Nennt eine Vorlage Schulformen, so gilt sie an diesen und sonst nirgends. */
	@Test
	void testEineVorlageMitSchulformenGiltNurAnDiesen() {
		final ReportingReportvorlage reportvorlage = ersteVorlageMitSchulformen(true);
		final List<Schulform> genannte = reportvorlage.getSchulformen();

		for (final Schulform schulform : genannte) {
			assertTrue(reportvorlage.giltFuerSchulform(schulform), schulform.name());
		}
		for (final Schulform schulform : Schulform.values()) {
			if (!genannte.contains(schulform)) {
				assertFalse(reportvorlage.giltFuerSchulform(schulform), schulform.name());
			}
		}
		assertFalse(reportvorlage.giltFuerSchulform(null));
	}

	/** Im ServerMode DEV wird jede Vorlage angeboten. */
	@Test
	void testImServerModeDevGiltJedeVorlage() {
		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			assertTrue(reportvorlage.giltFuerServerMode(ServerMode.DEV), reportvorlage.name());
		}
	}

	/** Eine Vorlage gilt in ihrem erforderlichen ServerMode; im ServerMode STABLE gilt sie nur, wenn sie STABLE verlangt. */
	@Test
	void testEineVorlageGiltAbIhremServerMode() {
		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			final ServerMode erforderlich = reportvorlage.getErforderlicherServerMode();
			assertTrue(reportvorlage.giltFuerServerMode(erforderlich), reportvorlage.name());
			assertEquals(erforderlich == ServerMode.STABLE, reportvorlage.giltFuerServerMode(ServerMode.STABLE), reportvorlage.name());
		}
	}

	/** Bindet die im Quelltext genannten GOSt-Schulformen an den Katalog: Die Liste führt genau die Schulformen, für die {@code hatGymOb} gilt. */
	@Test
	void testDieGostSchulformenEntsprechenDemKatalog() {
		assertEquals(Set.copyOf(Schulform.getListAllMitGymOb()), Set.copyOf(ReportingReportvorlageSchulformen.GOST));
	}

	/** E-Mails an Lehrkräfte gehen nur an die schulische Adresse; keine Vorlage mit Lehrkräften als Empfänger lässt die private Adresse zu. */
	@Test
	void testVorlagenAnLehrkraefteLassenKeinePrivateEmailZu() {
		final Set<ReportingEMailEmpfaengerTyp> lehrerTypen = Set.of(ReportingEMailEmpfaengerTyp.LEHRER, ReportingEMailEmpfaengerTyp.KLASSENLEHRER,
				ReportingEMailEmpfaengerTyp.KURSLEHRER, ReportingEMailEmpfaengerTyp.GOSTKURSPLANUNG_KURSLEHRER);
		final List<String> verstoesse = new ArrayList<>();

		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			final ReportingEMailDaten eMailDaten = reportvorlage.getReportingParameter().eMailDaten;
			if ((eMailDaten != null) && lehrerTypen.contains(ReportingEMailEmpfaengerTyp.getByID(eMailDaten.empfaengerTyp))
					&& eMailDaten.istPrivateEmailAlternativeZulaessig) {
				verstoesse.add(reportvorlage.name());
			}
		}

		assertTrue(verstoesse.isEmpty(), "Diese Vorlagen an Lehrkräfte lassen die private E-Mail-Adresse zu: " + verstoesse);
	}

	/**
	 * Jeder Optionsparameter einer Vorlage nutzt die UI-Komponente SELECT und hat als Vorgabe eine seiner Optionen, sonst erhält das Template ohne
	 * Auswahl einen unbekannten Wert. Die Werte sind eindeutig und mindestens zwei Zeichen lang, weil OGNL ein einzelnes Zeichen als Character liest.
	 */
	@Test
	void testOptionsParameterHabenGueltigeOptionen() {
		final List<String> verstoesse = new ArrayList<>();
		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
				for (final ReportingReportvorlageParameter parameter : gruppe.reportvorlageParameter) {
					final boolean istSelect = parameter.uiKomponentenTyp == ReportingUIKomponentenTyp.SELECT.getId();
					if (!istSelect && parameter.optionen.isEmpty()) {
						continue;
					}
					final List<String> werte = parameter.optionen.stream().map(o -> o.wert).toList();
					final String ort = reportvorlage.name() + "." + parameter.name;
					if (!istSelect) {
						verstoesse.add(ort + ": Optionen ohne UI-Komponente SELECT");
					}
					if (werte.isEmpty() || !werte.contains(parameter.wert)) {
						verstoesse.add(ort + ": Vorgabe '" + parameter.wert + "' ist keine Option");
					}
					if (Set.copyOf(werte).size() != werte.size()) {
						verstoesse.add(ort + ": Optionswerte nicht eindeutig");
					}
					if (werte.stream().anyMatch(w -> w.length() < 2)) {
						verstoesse.add(ort + ": Optionswert mit weniger als zwei Zeichen");
					}
				}
			}
		}
		assertTrue(verstoesse.isEmpty(), "Ungültige Optionsparameter:\n" + String.join("\n", verstoesse));
	}

	/** Die Suche nach einer Nutzung liefert genau die Vorlagen, die diese Nutzung nennen. */
	@Test
	void testGetByUiNutzungLiefertGenauDieVorlagenMitDieserNutzung() {
		for (final ReportingReportvorlageUiNutzung uiNutzung : ReportingReportvorlageUiNutzung.values()) {
			final List<ReportingReportvorlage> erwartet = new ArrayList<>();
			for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
				if (reportvorlage.getUiNutzungen().contains(uiNutzung)) {
					erwartet.add(reportvorlage);
				}
			}
			final List<ReportingReportvorlage> ergebnis = ReportingReportvorlage.getByUiNutzung(uiNutzung);
			assertEquals(erwartet.size(), ergebnis.size(), uiNutzung.name());
			assertEquals(Set.copyOf(erwartet), Set.copyOf(ergebnis), uiNutzung.name());
		}
	}

	/** Die Suche nach einer Nutzung liefert die Vorlagen nach Titel sortiert, ohne Beachtung der Groß- und Kleinschreibung. */
	@Test
	void testGetByUiNutzungSortiertNachTitel() {
		for (final ReportingReportvorlageUiNutzung uiNutzung : ReportingReportvorlageUiNutzung.values()) {
			final List<ReportingReportvorlage> ergebnis = ReportingReportvorlage.getByUiNutzung(uiNutzung);
			for (int i = 1; i < ergebnis.size(); i++) {
				final String vorher = ergebnis.get(i - 1).getUiTitel();
				final String nachher = ergebnis.get(i).getUiTitel();
				assertTrue(vorher.compareToIgnoreCase(nachher) <= 0, uiNutzung.name() + ": '" + vorher + "' steht vor '" + nachher + "'");
			}
		}
	}

	/** Eine Vorlage nennt jede Nutzung höchstens einmal, sonst erzeugt der Client die Card doppelt. */
	@Test
	void testUiNutzungenEinerVorlageSindEindeutig() {
		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			assertEquals(reportvorlage.getUiNutzungen().size(), Set.copyOf(reportvorlage.getUiNutzungen()).size(), reportvorlage.name());
		}
	}

	/**
	 * Jeder Bereich im Client liefert nur IDs bestimmter Art, z. B. der Bereich Klassen Klassen- und Schüler-IDs. Eine Vorlage passt nur in einen
	 * Bereich, dessen IDs ihr Datenaufbau erwartet.
	 */
	@Test
	void testVorlagenEinerUiNutzungHabenEinenPassendenDatenContext() {
		final Map<ReportingReportvorlageUiNutzung, Set<ReportingReportvorlageDatenContext>> zulaessig = new EnumMap<>(ReportingReportvorlageUiNutzung.class);
		zulaessig.put(ReportingReportvorlageUiNutzung.SCHUELER,
				Set.of(ReportingReportvorlageDatenContext.SCHUELER, ReportingReportvorlageDatenContext.STUNDENPLANUNG_SCHUELER));
		zulaessig.put(ReportingReportvorlageUiNutzung.KLASSEN,
				Set.of(ReportingReportvorlageDatenContext.KLASSEN, ReportingReportvorlageDatenContext.SCHUELER, ReportingReportvorlageDatenContext.STUNDENPLANUNG_KLASSEN));
		zulaessig.put(ReportingReportvorlageUiNutzung.KURSE, Set.of(ReportingReportvorlageDatenContext.KURSE));
		zulaessig.put(ReportingReportvorlageUiNutzung.LEHRER,
				Set.of(ReportingReportvorlageDatenContext.LEHRER, ReportingReportvorlageDatenContext.STUNDENPLANUNG_LEHRER));
		zulaessig.put(ReportingReportvorlageUiNutzung.FAECHER, Set.of(ReportingReportvorlageDatenContext.STUNDENPLANUNG_FACH));

		final List<String> verstoesse = new ArrayList<>();
		for (final ReportingReportvorlageUiNutzung uiNutzung : ReportingReportvorlageUiNutzung.values()) {
			final Set<ReportingReportvorlageDatenContext> contexte = zulaessig.get(uiNutzung);
			if (contexte == null) {
				verstoesse.add(uiNutzung.name() + ": keine zulässigen Daten-Contexte hinterlegt");
				continue;
			}
			for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.getByUiNutzung(uiNutzung)) {
				if (!contexte.contains(reportvorlage.getReportingReportvorlageDatenContext())) {
					verstoesse.add(uiNutzung.name() + ": " + reportvorlage.name() + " mit " + reportvorlage.getReportingReportvorlageDatenContext());
				}
			}
		}

		assertTrue(verstoesse.isEmpty(), "Vorlagen in Bereichen ohne passende IDs: " + verstoesse);
	}

	/**
	 * Liefert eine Vorlage mit oder ohne genannte Schulformen. Die Auswahl über diese Eigenschaft statt über den Namen hält die Tests unabhängig davon,
	 * welche Schulformen eine einzelne Vorlage nennt.
	 *
	 * @param mitSchulformen true für eine Vorlage mit genannten Schulformen, false für eine ohne.
	 *
	 * @return Die erste passende Vorlage.
	 */
	private static ReportingReportvorlage ersteVorlageMitSchulformen(final boolean mitSchulformen) {
		for (final ReportingReportvorlage reportvorlage : ReportingReportvorlage.values()) {
			if (reportvorlage.getSchulformen().isEmpty() != mitSchulformen) {
				return reportvorlage;
			}
		}
		return fail("Keine Reportvorlage " + (mitSchulformen ? "mit" : "ohne") + " genannte Schulformen vorhanden");
	}

	/**
	 * Die detaillierte Leistungsübersicht unter Schüler gibt jeden Schüler für sich aus: Sie steht nur im Bereich Schüler und nur im ServerMode DEV
	 * zur Verfügung, bietet dieselben Inhaltsoptionen wie die klassenweise Vorlage ohne den Seitenumbruch nach jedem Schüler und lässt die
	 * Schüler nach Name oder nach Klasse sortieren.
	 */
	@Test
	void testLeistungsuebersichtDetailliertUnterSchueler() {
		final ReportingReportvorlage schueler = ReportingReportvorlage.SCHUELER_V_LEISTUNGSUEBERSICHT_DETAILLIERT;
		final ReportingReportvorlage klassen = ReportingReportvorlage.KLASSEN_V_LISTE_SCHUELER_LEISTUNGSDATEN_DETAILLIERT;
		assertEquals(List.of(ReportingReportvorlageUiNutzung.SCHUELER), schueler.getUiNutzungen());
		assertEquals(ServerMode.DEV, schueler.getErforderlicherServerMode());

		final List<String> erwarteteInhaltsoptionen = new ArrayList<>(parameterNamen(klassen, "Inhaltsoptionen"));
		assertTrue(erwarteteInhaltsoptionen.remove("mitSeitenumbruch"));
		assertEquals(erwarteteInhaltsoptionen, parameterNamen(schueler, "Inhaltsoptionen"));

		final List<String> gruppen = new ArrayList<>();
		for (final ReportingSortierungDefinitionGruppe gruppe : schueler.getReportingParameter().sortierungDefinitionenGruppen) {
			gruppen.add(gruppe.bezeichnung + ":" + gruppe.sortierungDefinitionenOptionen.size());
		}
		assertEquals(List.of("Schülersortierung:2", "Leistungsdatensortierung:3"), gruppen);
	}

	private static List<String> parameterNamen(final ReportingReportvorlage reportvorlage, final String gruppenname) {
		final List<String> namen = new ArrayList<>();
		for (final ReportingReportvorlageParameterGruppe gruppe : reportvorlage.getReportingParameter().reportvorlageParameterGruppen) {
			if (gruppe.name.equals(gruppenname)) {
				for (final ReportingReportvorlageParameter parameter : gruppe.reportvorlageParameter) {
					namen.add(parameter.name);
				}
			}
		}
		return namen;
	}

	private static String normalize(final String value) {
		return value.trim().toLowerCase(Locale.ROOT);
	}
}
