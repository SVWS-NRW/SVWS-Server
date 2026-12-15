package de.svws_nrw.asd.types.schule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag;
import de.svws_nrw.asd.types.CoreType;
import de.svws_nrw.asd.utils.CoreTypeDataManager;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Der Core-Type für den Katalog der Ausbildungs- und Prüfungsordnungen. Die Historie eines Wertes
 * enthält die Fassungen der Verordnung mit den Schulformen, für die sie gilt.
 */
public enum Pruefungsordnung implements @NotNull CoreType<PruefungsordnungKatalogEintrag, Pruefungsordnung> {

	/** APO-BK: Verordnung über die Ausbildung und Prüfung in den Bildungsgängen des Berufskollegs */
	APO_BK,

	/** APO-GOSt: Verordnung über den Bildungsgang und die Abiturprüfung in der gymnasialen Oberstufe */
	APO_GOST,

	/** APO-GOSt(C)10: Fassung der APO-GOSt für den Eintritt in die gymnasiale Oberstufe im Schuljahr 2010/11 nach sechs Jahren Sekundarstufe I */
	APO_GOST_C10,

	/** APO-WbK: Verordnung über die Ausbildung und Prüfung in den Bildungsgängen des Weiterbildungskollegs */
	APO_WBK,

	/** AO-GS: Verordnung über den Bildungsgang in der Grundschule */
	AO_GS,

	/** AO-S I: Verordnung über die Ausbildung in der Sekundarstufe I */
	AO_SI,

	/** APO-S I: Verordnung über die Ausbildung und die Abschlussprüfungen in der Sekundarstufe I */
	APO_SI,

	/** APO-SI20: APO-S I mit den Änderungen der Vierten Änderungsverordnung für Gesamtschulen, Sekundarschulen und PRIMUS-Schulen */
	APO_SI20,

	/** AO-LB: Bildungsgang Schule für Lernbehinderte (bis AO-SF 2005) */
	AO_LB,

	/** AO-SF: Verordnung über die sonderpädagogische Förderung, den Hausunterricht und die Klinikschule */
	AOSF,

	/** PO-Waldorf-S I: Verordnung über den Erwerb von Abschlüssen der Sekundarstufe I an Waldorfschulen */
	PO_WALDORF_SI,

	/** PO-Waldorf: Verordnung über die Abiturprüfung für Schülerinnen und Schüler an Waldorfschulen */
	PO_WALDORF;


	/* ----- Die nachfolgenden Attribute werden nicht initialisiert und werden als Cache verwendet, um z.B. den Schuljahres-bezogenen Zugriff zu cachen ----- */

	private static final @NotNull Map<Integer, Map<Schulform, List<PruefungsordnungKatalogEintrag>>> _mapBySchuljahrAndSchulform = new HashMap<>();

	private static final @NotNull Map<String, @AllowNull Pruefungsordnung> _mapByKuerzelSchild = new HashMap<>();

	private static final @NotNull Map<String, @AllowNull PruefungsordnungKatalogEintrag> _mapEintragByKuerzelSchild = new HashMap<>();


	/**
	 * Initialisiert den Core-Type mit dem angegebenen Manager.
	 *
	 * @param manager   der Manager für die Daten des Core-Types
	 */
	public static void init(final @NotNull CoreTypeDataManager<PruefungsordnungKatalogEintrag, Pruefungsordnung> manager) {
		CoreTypeDataManager.putManager(Pruefungsordnung.class, manager);
		_mapBySchuljahrAndSchulform.clear();
		_mapByKuerzelSchild.clear();
		_mapEintragByKuerzelSchild.clear();
	}


	/**
	 * Gibt den Daten-Manager für den Zugriff auf die Core-Type-Daten zurück, sofern dieser initialisiert wurde.
	 *
	 * @return der Daten-Manager
	 */
	public static @NotNull CoreTypeDataManager<PruefungsordnungKatalogEintrag, Pruefungsordnung> data() {
		return CoreTypeDataManager.getManager(Pruefungsordnung.class);
	}


	/**
	 * Gibt alle Historien-Einträge zurück, die in dem angegebenen Schuljahr unter Berücksichtigung
	 * der Auslaufdauer bei der angegebenen Schulform zulässig sind.
	 *
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Liste der zulässigen Historien-Einträge
	 */
	public static synchronized @NotNull List<PruefungsordnungKatalogEintrag> getEintraegeWithAuslaufdauer(final int schuljahr,
			final @NotNull Schulform schulform) {
		final Map<Schulform, List<PruefungsordnungKatalogEintrag>> mapBySchulform =
				_mapBySchuljahrAndSchulform.computeIfAbsent(schuljahr, k -> new HashMap<Schulform, List<PruefungsordnungKatalogEintrag>>());
		if (mapBySchulform == null) {
			throw new NullPointerException("computeIfAbsent darf nicht null liefern");
		}
		List<PruefungsordnungKatalogEintrag> result = mapBySchulform.get(schulform);
		if (result == null) {
			result = new ArrayList<>();
			for (final @NotNull Pruefungsordnung po : Pruefungsordnung.values()) {
				for (final @NotNull PruefungsordnungKatalogEintrag eintrag : po.historie()) {
					if (data().isGueltigMitAuslaufdauer(eintrag.id, schuljahr)
							&& (eintrag.schulformen.isEmpty() || eintrag.schulformen.contains(schulform.name()))) {
						result.add(eintrag);
					}
				}
			}
			mapBySchulform.put(schulform, result);
		}
		return new ArrayList<>(result);
	}


	/**
	 * Ermittelt den Core-Type-Wert zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird
	 * (z.B. "GE/APO-SI20/5-10", "APO-GOSt(B)10/G8" oder "APO-WBK10-AG"). Dabei werden die durch "/" getrennten
	 * Teile des Kürzels mit den Schlüsseln der Historien-Einträge verglichen, zunächst vollständig und dann ohne
	 * einen ggf. vorhandenen Zusatz nach dem letzten "-".
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Core-Type-Wert oder null, wenn keiner zugeordnet werden kann
	 */
	public static synchronized Pruefungsordnung getByKuerzelSchild(final @NotNull String kuerzelSchild) {
		if (_mapByKuerzelSchild.containsKey(kuerzelSchild)) {
			return _mapByKuerzelSchild.get(kuerzelSchild);
		}
		final Pruefungsordnung result = findByKuerzelSchild(kuerzelSchild);
		_mapByKuerzelSchild.put(kuerzelSchild, result);
		return result;
	}


	/**
	 * Sucht den Core-Type-Wert zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird,
	 * ohne den Cache zu verwenden (siehe {@link #getByKuerzelSchild(String)}).
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Core-Type-Wert oder null, wenn keiner zugeordnet werden kann
	 */
	private static Pruefungsordnung findByKuerzelSchild(final @NotNull String kuerzelSchild) {
		for (final @NotNull String teil : kuerzelSchild.split("/")) {
			final Pruefungsordnung po = data().getWertBySchluessel(teil);
			if (po != null) {
				return po;
			}
			final int pos = teil.lastIndexOf('-');
			if (pos > 0) {
				final Pruefungsordnung poOhneZusatz = data().getWertBySchluessel(teil.substring(0, pos));
				if (poOhneZusatz != null) {
					return poOhneZusatz;
				}
			}
		}
		return null;
	}


	/**
	 * Ermittelt den Historien-Eintrag zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird. Das Kürzel
	 * bezeichnet eine bestimmte Fassung, daher hängt das Ergebnis nicht vom Schuljahr ab. Die Teile des Kürzels werden wie bei
	 * {@link #getByKuerzelSchild(String)} mit den Schlüsseln der Historien-Einträge verglichen. Gibt es mehrere Einträge mit
	 * demselben Schlüssel, so wird der letzte geliefert.
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Historien-Eintrag oder null, wenn keiner zugeordnet werden kann
	 */
	public static synchronized PruefungsordnungKatalogEintrag getEintragByKuerzelSchild(final @NotNull String kuerzelSchild) {
		if (_mapEintragByKuerzelSchild.containsKey(kuerzelSchild)) {
			return _mapEintragByKuerzelSchild.get(kuerzelSchild);
		}
		final PruefungsordnungKatalogEintrag result = findEintragByKuerzelSchild(kuerzelSchild);
		_mapEintragByKuerzelSchild.put(kuerzelSchild, result);
		return result;
	}


	/**
	 * Sucht den Historien-Eintrag zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird,
	 * ohne den Cache zu verwenden (siehe {@link #getEintragByKuerzelSchild(String)}).
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Historien-Eintrag oder null, wenn keiner zugeordnet werden kann
	 */
	private static PruefungsordnungKatalogEintrag findEintragByKuerzelSchild(final @NotNull String kuerzelSchild) {
		for (final @NotNull String teil : kuerzelSchild.split("/")) {
			final PruefungsordnungKatalogEintrag eintrag = findLetztenEintragBySchluessel(teil);
			if (eintrag != null) {
				return eintrag;
			}
			final int pos = teil.lastIndexOf('-');
			if (pos > 0) {
				final PruefungsordnungKatalogEintrag eintragOhneZusatz = findLetztenEintragBySchluessel(teil.substring(0, pos));
				if (eintragOhneZusatz != null) {
					return eintragOhneZusatz;
				}
			}
		}
		return null;
	}


	/**
	 * Sucht den letzten Historien-Eintrag mit dem angegebenen Schlüssel.
	 *
	 * @param schluessel   der Schlüssel des Historien-Eintrags
	 *
	 * @return der letzte Historien-Eintrag mit dem Schlüssel oder null, wenn es keinen gibt
	 */
	private static PruefungsordnungKatalogEintrag findLetztenEintragBySchluessel(final @NotNull String schluessel) {
		final Pruefungsordnung po = data().getWertBySchluessel(schluessel);
		if (po == null) {
			return null;
		}
		final @NotNull List<PruefungsordnungKatalogEintrag> historie = po.historie();
		for (int i = historie.size() - 1; i >= 0; i--) {
			final @NotNull PruefungsordnungKatalogEintrag eintrag = historie.get(i);
			if (schluessel.equals(eintrag.schluessel)) {
				return eintrag;
			}
		}
		return null;
	}

}
