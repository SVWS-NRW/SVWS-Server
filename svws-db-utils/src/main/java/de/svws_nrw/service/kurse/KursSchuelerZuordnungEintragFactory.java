package de.svws_nrw.service.kurse;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungEintrag;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenRecordedData;

/**
 * Erzeugt die Einträge der Schülerzuordnung. Die Zusatzdaten werden je Typ mit einer Abfrage für alle Schüler aller Kurse geladen.
 * Kurse, deren Daten bereits geladen sind, werden für die Angabe des anderen Kurses nicht erneut abgefragt.
 */
final class KursSchuelerZuordnungEintragFactory {

	private final Map<Long, DTOSchueler> schueler;
	private final Map<Long, DTOKlassen> klassen;
	private final Map<Long, DTOJahrgang> jahrgaenge;
	private final Map<Long, DTOKurs> otherKurse;
	private final Set<Long> idsRecordedData;
	private final KursSchuelerZuordnungFachwahlen fachwahlen;
	private final KursSchuelerZuordnungKursartenPreviousYear kursartenPreviousYear;

	/**
	 * Lädt die Zusatzdaten für die Einträge.
	 *
	 * @param repositories     die Repositories für den Zugriff auf die Datenbank
	 * @param recordedData     die Prüfung auf erfasste Daten in den Leistungsdaten
	 * @param lernabschnitte   die Lernabschnitte der Schüler im Kurs und der Kandidaten, zugeordnet zu den Daten ihres Kurses
	 */
	KursSchuelerZuordnungEintragFactory(final KursSchuelerZuordnungRepositories repositories, final SchuelerLeistungsdatenRecordedData recordedData,
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte) {
		final List<DTOSchuelerLernabschnittsdaten> all = lernabschnitte.values().stream().flatMap(Collection::stream).toList();
		this.schueler = all.isEmpty() ? Map.of() : repositories.schuelerRepository().findMapByIds(all.stream().map(la -> la.Schueler_ID).distinct().toList());
		final List<Long> idsKlassen = all.stream().map(la -> la.Klassen_ID).filter(Objects::nonNull).distinct().toList();
		this.klassen = idsKlassen.isEmpty() ? Map.of() : repositories.klassenRepository().findMapByIds(idsKlassen);
		final Set<Long> idsJahrgaenge = all.stream().map(la -> la.Jahrgang_ID).filter(Objects::nonNull).collect(Collectors.toSet());
		this.jahrgaenge = idsJahrgaenge.isEmpty() ? Map.of() : repositories.jahrgangRepository().findMapByIds(idsJahrgaenge);
		this.otherKurse = loadOtherKurse(repositories, lernabschnitte);
		this.idsRecordedData = recordedData.getIdsWithRecordedData(lernabschnitte.entrySet().stream()
				.flatMap(e -> e.getValue().stream().map(la -> e.getKey().isInKurs(la) ? e.getKey().getLeistungInKurs(la) : e.getKey().getLeistungForKurswechsel(la)))
				.filter(Objects::nonNull)
				.toList());
		this.fachwahlen = new KursSchuelerZuordnungFachwahlen(repositories.fachbelegungenRepository(), lernabschnitte);
		this.kursartenPreviousYear = new KursSchuelerZuordnungKursartenPreviousYear(repositories.leistungsdatenRepository(),
				lernabschnitte.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
						e -> e.getValue().stream().filter(la -> !e.getKey().isInKurs(la)).toList())));
	}

	private static Map<Long, DTOKurs> loadOtherKurse(final KursSchuelerZuordnungRepositories repositories,
			final Map<KursSchuelerZuordnungContext, List<DTOSchuelerLernabschnittsdaten>> lernabschnitte) {
		final Map<Long, DTOKurs> result = new HashMap<>();
		lernabschnitte.keySet().forEach(context -> result.put(context.kurs().ID, context.kurs()));
		final List<Long> idsMissing = lernabschnitte.entrySet().stream()
				.flatMap(e -> e.getValue().stream().flatMap(la -> e.getKey().getLeistungen(la).stream()))
				.map(ld -> ld.Kurs_ID)
				.filter(id -> (id != null) && !result.containsKey(id))
				.distinct()
				.toList();
		if (!idsMissing.isEmpty()) {
			result.putAll(repositories.kurseRepository().findMapByIds(idsMissing));
		}
		return result;
	}

	/**
	 * Erzeugt die Einträge zu den Lernabschnitten, sortiert nach Nachname, Vorname und ID. Schüler mit Löschvermerk werden übergangen.
	 *
	 * @param context          die Daten des Kurses
	 * @param lernabschnitte   die Lernabschnitte
	 * @param inKurs           true für die Schüler im Kurs, false für die Kandidaten
	 *
	 * @return die Einträge
	 */
	List<KursSchuelerZuordnungEintrag> create(final KursSchuelerZuordnungContext context, final List<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final boolean inKurs) {
		return lernabschnitte.stream()
				.filter(la -> isNotDeleted(schueler.get(la.Schueler_ID)))
				.map(la -> create(context, la, inKurs))
				.sorted(Comparator.comparing((final KursSchuelerZuordnungEintrag e) -> e.nachname).thenComparing(e -> e.vorname)
						.thenComparingLong(e -> e.idSchueler))
				.toList();
	}

	private KursSchuelerZuordnungEintrag create(final KursSchuelerZuordnungContext context, final DTOSchuelerLernabschnittsdaten la, final boolean inKurs) {
		final DTOSchueler dto = schueler.get(la.Schueler_ID);
		final KursSchuelerZuordnungEintrag e = new KursSchuelerZuordnungEintrag();
		e.idSchueler = dto.ID;
		e.nachname = Objects.requireNonNullElse(dto.Nachname, "");
		e.vorname = Objects.requireNonNullElse(dto.Vorname, "");
		e.status = dto.idStatus;
		e.idLernabschnitt = la.ID;
		e.idKlasse = la.Klassen_ID;
		final DTOKlassen klasse = (la.Klassen_ID == null) ? null : klassen.get(la.Klassen_ID);
		e.klasse = (klasse == null) ? null : klasse.Klasse;
		e.idJahrgang = la.Jahrgang_ID;
		final DTOJahrgang jahrgang = (la.Jahrgang_ID == null) ? null : jahrgaenge.get(la.Jahrgang_ID);
		e.jahrgang = (jahrgang == null) ? null : jahrgang.InternKrz;
		final List<DTOSchuelerLeistungsdaten> leistungen = context.getLeistungen(la);
		final DTOSchuelerLeistungsdaten ld = inKurs ? context.getLeistungInKurs(la)
				: leistungen.stream().filter(l -> l.Kurs_ID == null).findFirst().orElse(leistungen.stream().findFirst().orElse(null));
		if (ld != null) {
			e.idLeistungsdaten = ld.ID;
			e.kursart = ld.Kursart;
			e.abiturfach = ld.AbiFach;
		}
		final DTOSchuelerLeistungsdaten ldWithData = inKurs ? ld : context.getLeistungForKurswechsel(la);
		e.hatErfassteDaten = (ldWithData != null) && idsRecordedData.contains(ldWithData.ID);
		e.hatFachOhneKurs = leistungen.stream().anyMatch(l -> l.Kurs_ID == null);
		final DTOSchuelerLeistungsdaten other = leistungen.stream()
				.filter(l -> (l.Kurs_ID != null) && (l.Kurs_ID != context.kurs().ID))
				.findFirst().orElse(null);
		if (other != null) {
			e.idAndererKurs = other.Kurs_ID;
			final DTOKurs kurs = otherKurse.get(other.Kurs_ID);
			e.andererKurs = (kurs == null) ? null : kurs.KurzBez;
		}
		e.hatFachwahl = fachwahlen.matchesKursart(context, la);
		final KursSchuelerZuordnungFachwahl fachwahl = fachwahlen.get(context, la);
		if ((e.abiturfach == null) && (fachwahl != null) && (fachwahl.abiturfach() != null) && !KursSchuelerZuordnungContext.isEF(la)) {
			e.abiturfach = String.valueOf(fachwahl.abiturfach());
		}
		final ZulaessigeKursart kursartFachwahl = fachwahlen.getKursart(context, la);
		e.kursartFachwahl = (kursartFachwahl == null) ? null : kursartFachwahl.daten(context.schuljahr()).kuerzel;
		e.kursartVorjahr = inKurs ? null : kursartenPreviousYear.get(context, la.Schueler_ID);
		return e;
	}

	private static boolean isNotDeleted(final DTOSchueler dto) {
		return (dto != null) && !Boolean.TRUE.equals(dto.hatLoeschvermerk);
	}

}
