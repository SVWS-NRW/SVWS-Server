package de.svws_nrw.service.kurse;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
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

	/**
	 * Gibt die Kursart zurück, die sich bei einem Grund- oder Leistungskurs aus der passenden Fachwahl im Halbjahr des Lernabschnitts
	 * ergibt: beim Leistungskurs LK2 für das zweite Abiturfach, sonst LK1, beim Grundkurs siehe {@link #getGrundkursart}.
	 *
	 * @param context   die Daten des Kurses
	 * @param la        der Lernabschnitt
	 *
	 * @return die Kursart oder null ohne passende Fachwahl oder bei den übrigen Kursen
	 */
	ZulaessigeKursart getKursart(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la) {
		if (!Boolean.TRUE.equals(matchesKursart(context, la))) {
			return null;
		}
		final KursSchuelerZuordnungFachwahl fachwahl = get(context, la);
		final Integer abiturfach = fachwahl.abiturfach();
		final GostKursart kursart = GostKursart.fromKuerzel(context.kurs().KursartAllg);
		if (kursart == GostKursart.LK) {
			return Integer.valueOf(2).equals(abiturfach) ? ZulaessigeKursart.LK2 : ZulaessigeKursart.LK1;
		}
		if (kursart != GostKursart.GK) {
			return null;
		}
		return getGrundkursart(context, la, fachwahl.kursart(), abiturfach);
	}

	/**
	 * Gibt die Kursart in einem Grundkurs wie bei der Blockung zurück: GKS bei schriftlicher Wahl und sonst GKM. Ein drittes bis fünftes
	 * Abiturfach ergibt erst in der Q2 AB3, AB4 bzw. AB5 (AB5 nur, sofern im Schuljahr gültig), in der Q2.1 nur bei schriftlicher und in
	 * der Q2.2 auch bei mündlicher Wahl. Sonst gälte z. B. ein in der EF mündlich gewähltes drittes Abiturfach als schriftlich belegt.
	 *
	 * @param context      die Daten des Kurses
	 * @param la           der Lernabschnitt
	 * @param kursart      die Fachwahl im Halbjahr: M, S oder AT
	 * @param abiturfach   das Abiturfach oder null
	 *
	 * @return die Kursart
	 */
	static ZulaessigeKursart getGrundkursart(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la, final String kursart,
			final Integer abiturfach) {
		final boolean schriftlich = "S".equals(kursart);
		final ZulaessigeKursart ohneAbiturfach = schriftlich ? ZulaessigeKursart.GKS : ZulaessigeKursart.GKM;
		final boolean mitAbiturfach = context.isQ2(la)
				&& (schriftlich || ("M".equals(kursart) && (context.getHalbjahr(la) == GostHalbjahr.Q22)));
		if ((abiturfach == null) || !mitAbiturfach) {
			return ohneAbiturfach;
		}
		final ZulaessigeKursart result = switch (abiturfach) {
			case 3 -> ZulaessigeKursart.AB3;
			case 4 -> ZulaessigeKursart.AB4;
			case 5 -> ZulaessigeKursart.AB5;
			default -> ohneAbiturfach;
		};
		return (result.daten(context.schuljahr()) == null) ? ohneAbiturfach : result;
	}

}
