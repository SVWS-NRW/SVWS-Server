package de.svws_nrw.service.kurse;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.db.dto.current.gost.DTOGostSchuelerFachbelegungen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;

/**
 * Die Fachwahlen der Schüler in den Fächern der Kurse. Sie werden mit einer Abfrage für alle Kurse geladen, aber nur für Kurse der
 * gymnasialen Oberstufe und nur für Schüler, deren Lernabschnitt in einem Halbjahr der gymnasialen Oberstufe liegt.
 */
final class KursSchuelerZuordnungFachwahlen {

	private final HashMap2D<Long, Long, DTOGostSchuelerFachbelegungen> belegungen;

	/**
	 * Lädt die Fachwahlen.
	 *
	 * @param repository       das Repository für die Fachbelegungen der Laufbahnplanung
	 * @param lernabschnitte   die Lernabschnitte der Schüler, zugeordnet zu den Daten ihres Kurses
	 */
	KursSchuelerZuordnungFachwahlen(final GostSchuelerFachbelegungenRepository repository,
			final Map<KursSchuelerZuordnungContext, ? extends Collection<DTOSchuelerLernabschnittsdaten>> lernabschnitte) {
		final List<Long> idsSchueler = lernabschnitte.entrySet().stream()
				.filter(e -> e.getKey().isGost())
				.flatMap(e -> e.getValue().stream().filter(la -> e.getKey().getHalbjahr(la) != null))
				.map(la -> la.Schueler_ID)
				.distinct()
				.toList();
		this.belegungen = idsSchueler.isEmpty() ? new HashMap2D<>() : repository.getMap2DBySchuelerIDAndFachID(idsSchueler);
	}

	/**
	 * Gibt die Fachwahl im Fach des Kurses im Halbjahr des Lernabschnitts zurück.
	 *
	 * @param context   die Daten des Kurses
	 * @param la        der Lernabschnitt
	 *
	 * @return die Fachwahl oder null, wenn der Lernabschnitt nicht in einem Halbjahr der gymnasialen Oberstufe liegt
	 */
	KursSchuelerZuordnungFachwahl get(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la) {
		final GostHalbjahr halbjahr = context.getHalbjahr(la);
		if (halbjahr == null) {
			return null;
		}
		final DTOGostSchuelerFachbelegungen fb = belegungen.getOrNull(la.Schueler_ID, context.kurs().Fach_ID);
		if (fb == null) {
			return new KursSchuelerZuordnungFachwahl(null, null);
		}
		final String kursart = switch (halbjahr) {
			case EF1 -> fb.EF1_Kursart;
			case EF2 -> fb.EF2_Kursart;
			case Q11 -> fb.Q11_Kursart;
			case Q12 -> fb.Q12_Kursart;
			case Q21 -> fb.Q21_Kursart;
			case Q22 -> fb.Q22_Kursart;
		};
		return new KursSchuelerZuordnungFachwahl(kursart, fb.AbiturFach);
	}

	/**
	 * Prüft, ob die Fachwahl im Halbjahr des Lernabschnitts zur Kursart des Kurses passt. Zu einem Leistungskurs passt eine Wahl als
	 * Leistungskurs, zu einem Zusatzkurs eine Wahl als Zusatzkurs, zu den übrigen Kursarten eine mündliche oder schriftliche Wahl oder
	 * ein Attest.
	 *
	 * @param context   die Daten des Kurses
	 * @param la        der Lernabschnitt
	 *
	 * @return true oder false bzw. null, wenn es kein Kurs bzw. Halbjahr der gymnasialen Oberstufe ist
	 */
	Boolean matchesKursart(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la) {
		if (!context.isGost()) {
			return null;
		}
		final KursSchuelerZuordnungFachwahl fachwahl = get(context, la);
		if (fachwahl == null) {
			return null;
		}
		if (fachwahl.kursart() == null) {
			return false;
		}
		final GostKursart kursart = GostKursart.fromKuerzel(context.kurs().KursartAllg);
		if (kursart == GostKursart.LK) {
			return "LK".equals(fachwahl.kursart());
		}
		if (kursart == GostKursart.ZK) {
			return "ZK".equals(fachwahl.kursart());
		}
		return "M".equals(fachwahl.kursart()) || "S".equals(fachwahl.kursart()) || "AT".equals(fachwahl.kursart());
	}

}
