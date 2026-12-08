package de.svws_nrw.asd.export.aggregation;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.data.statistik.LehrerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuelerLernabschnittStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuelerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuleStatistikGesamt;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.jahrgang.PrimarstufeSchuleingangsphaseBesuchsjahre;
import de.svws_nrw.asd.types.klassen.Klassenart;
import de.svws_nrw.asd.types.schule.AllgemeinbildendOrganisationsformen;
import de.svws_nrw.asd.types.schule.BerufskollegOrganisationsformen;
import de.svws_nrw.asd.types.schule.Foerderschwerpunkt;
import de.svws_nrw.asd.types.schule.Reformpaedagogik;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.WeiterbildungskollegOrganisationsformen;


/**
 *Sortier und Vergleichsobjekt für die Klassen
 */
public class TeilKlassenKey {
	/**
	 * Bei A-Schulen bestehend aus Jahrgang und Parallelität und bei BK-Schulen das Kürzel.
	 */
	String klassenKuerzel = "";
	/**
	 *
	 */
	String gliederung = "";
	/**
	 *
	 */
	String klassenart = "";
	/**
	 * Organisationsform
	 */
	String orgForm = "";
	/**
	 *
	 */
	String aktJahrgang = "";
	/**
	 *
	 */
	String foerderschwerp = "";
	/**
	 *
	 */
	boolean schwerstbeh;
	/**
	 *	Lehrername-Abkürzung
	 */
	String labk = "";
	/**
	 * Reformpädagogik
	 */
	String reformpdg = "";
	/**
	 *
	 */
	String foerderschwerp2 = "";
	/**
	 *
	 */
	String adressmerkmal = "";

	/**
	 *
	 */
	String jvaKlasse;
	/**
	 *
	 */
	String fachklasse = "";
	/**
	 * Die bisherige Anzahl der Jahre in der Schuleingangssphase.
	 */
	String epJahre = "";



	/**
	 * @param schule
	 * @param schueler
	 * @param klassenStatistikGesamt
	 * @param lehrerStatistikGesamt
	 * @param idSchuljahresabschnitt
	 * @param jahrgangIds
	 * @param schulform
	 * @param foerderschwerpunktIdMap
	 * @param fehlermeldungen
	 */
	public TeilKlassenKey(final SchuleStatistikGesamt schule, final SchuelerStatistikGesamt schueler,
			final Map<Long, KlassenStatistikGesamt> klassenStatistikGesamt,
			final Map<Long, LehrerStatistikGesamt> lehrerStatistikGesamt, final long idSchuljahresabschnitt, final Map<Long, Long> jahrgangIds,
			final Schulform schulform, final Map<Long, Long> foerderschwerpunktIdMap, final List<String> fehlermeldungen) {
		final SchuelerLernabschnittStatistikGesamt lernabschnitt = AggregationUtils.ermittelnLernabschnitt(schueler, idSchuljahresabschnitt);
		final KlassenStatistikGesamt klasse = klassenStatistikGesamt.get(lernabschnitt.idKlasse);
		aktJahrgang = Jahrgaenge.data().getSchluesselByIDOrNull(jahrgangIds.get(lernabschnitt.idJahrgang));

		if (aktJahrgang == null) {
			aktJahrgang = "";
			fehlermeldungen.add("Bei folgendem Schüler konnte kein Jahrgang ermittelt werden: " + schueler.id + " JahrgangsID: " + lernabschnitt.idJahrgang);
		}

		if ((Schulform.BK.equals(schulform)) || (Schulform.SB.equals(schulform))) {
			if ((klasse != null) && (klasse.kuerzel != null)) {
				klassenKuerzel = klasse.kuerzel;
			} else {
				klassenKuerzel = "";
				fehlermeldungen
						.add("Beim Schüler mit der ID: " + schueler.id + " konnte zu folgender Klasse kein Kürzel ermittelt werden: " + lernabschnitt.idKlasse);
			}
		} else {
			epJahre = PrimarstufeSchuleingangsphaseBesuchsjahre.data().getSchluesselByIDOrNull(lernabschnitt.idEpJahre);

			if (epJahre == null) {
				epJahre = "";
			}
			final String parallelitaet = ((klasse != null) && (klasse.parallelitaet != null))
					? klasse.parallelitaet
					: "";
			klassenKuerzel = AggregationKlassenStatistikExport.ermittelnJahrgang(klasse, schulform, jahrgangIds, fehlermeldungen).concat(parallelitaet);
		}

		gliederung = AggregationUtils.getSchulgliederungById(lernabschnitt.idSchulgliederung, schulform);

		klassenart = Klassenart.data().getSchluesselByIDOrNull(lernabschnitt.idKlassenart) == null ? ""
				: Klassenart.data().getSchluesselByIDOrNull(lernabschnitt.idKlassenart);
		if (Schulform.WB == schulform) {
			orgForm = WeiterbildungskollegOrganisationsformen.data().getSchluesselByIDOrNull(lernabschnitt.idOrganisationsform);
		} else if (Schulform.BK == schulform) {
			orgForm = BerufskollegOrganisationsformen.data().getSchluesselByIDOrNull(lernabschnitt.idOrganisationsform);
		} else {
			orgForm = AllgemeinbildendOrganisationsformen.data().getSchluesselByIDOrNull(lernabschnitt.idOrganisationsform);
		}

		if (orgForm == null) {
			orgForm = "";
			fehlermeldungen.add(this.getClass().getSimpleName() + " Beim Schüler mit der ID: " + schueler.id + " konnte für die Organisationsform mit der ID: "
					+ lernabschnitt.idOrganisationsform
					+ " kein passender Schlüssel gefunden werden.");
		}

		foerderschwerp = Foerderschwerpunkt.data().getSchluesselByIDOrNull(foerderschwerpunktIdMap.get(lernabschnitt.idFoerderschwerpunkt1)) == null ? ""
				: Foerderschwerpunkt.data().getSchluesselByIDOrNull(foerderschwerpunktIdMap.get(lernabschnitt.idFoerderschwerpunkt1));
		schwerstbeh = lernabschnitt.hatSchwerbehinderungsNachweis;

		labk = "";
		if (klassenStatistikGesamt.get(lernabschnitt.idKlasse).klassenLeitungen.isEmpty()) {
			fehlermeldungen
					.add(this.getClass().getSimpleName() + " Beim Schüler mit der ID: " + schueler.id
							+ " existieren zu folgender Klasse keine Klassenleitungen - ID: " + lernabschnitt.idKlasse);
		} else {
			final LehrerStatistikGesamt lehrer = lehrerStatistikGesamt.get(klassenStatistikGesamt.get(lernabschnitt.idKlasse).klassenLeitungen.getFirst());
			if (lehrer == null) {
				labk = "";
				fehlermeldungen
						.add(this.getClass().getSimpleName() + " Beim Schüler mit der ID: " + schueler.id
								+ " existieren zu folgender Klasse keine Klassenleitungen - ID: "
								+ lernabschnitt.idKlasse);
			} else {
				labk = lehrer.kuerzelStatistik == null ? "" : lehrer.kuerzelStatistik;
			}


		}
		reformpdg = getReformpdg(schule, schulform, klasse);
		foerderschwerp2 = Foerderschwerpunkt.data().getSchluesselByIDOrNull(foerderschwerpunktIdMap.get(lernabschnitt.idFoerderschwerpunkt2)) == null ? ""
				: Foerderschwerpunkt.data().getSchluesselByIDOrNull(foerderschwerpunktIdMap.get(lernabschnitt.idFoerderschwerpunkt2));
		adressmerkmal =
				klassenStatistikGesamt.get(lernabschnitt.idKlasse).teilstandort;

		if (adressmerkmal == null) {
			adressmerkmal = "";
			fehlermeldungen.add(
					"Beim Schüler mit der ID: " + schueler.id + " konnte zu folgender Klasse kein Adressmerkmal ermittelt werden: " + lernabschnitt.idKlasse);
		}

		jvaKlasse = getJvaKlasse(schulform, schueler);
		fachklasse = AggregationUtils.getFachklasseById(lernabschnitt.idFachklasse);
	}

	private static String getJvaKlasse(final Schulform schulform, final SchuelerStatistikGesamt schueler) {

		if (AggregationUtils.istBK(schulform)) {
			if (schueler.istJvaSchueler) {
				return "1";
			}
		}
		return "0";
	}

	private static String getReformpdg(final SchuleStatistikGesamt schule, final Schulform schulform, final KlassenStatistikGesamt klasse) {
		final String[] schulformen = { "G", "H", "V", "S", "R", "PS", "SK", "GE", "GY", "SR", "SG", "KS" };
		String reformpdg = "";
		if (Arrays.asList(schulformen).contains(schulform.name())) {
			if (klasse.istReformpaedagogik) {
				final String schluessel = Reformpaedagogik.data().getSchluesselByIDOrNull(schule.idReformpaedagogik);
				reformpdg = (schluessel == null) || schluessel.equals("*") ? "" : schluessel;
				return reformpdg;
			}
		}
		return reformpdg;
	}




	@Override
	public final String toString() {
		return "TeilKlassenKey [klassenKuerzel=" + klassenKuerzel + ", gliederung=" + gliederung + ", klassenart=" + klassenart + ", orgForm=" + orgForm
				+ ", aktJahrgang=" + aktJahrgang + ", epJahre=" + epJahre + ", foerderschwerp=" + foerderschwerp + ", schwerstbeh=" + schwerstbeh + ", labk="
				+ labk + ", reformpdg=" + reformpdg + ", foerderschwerp2=" + foerderschwerp2 + ", adressmerkmal=" + adressmerkmal + ", jvaKlasse=" + jvaKlasse
				+ ", fachklasse=" + fachklasse + "]";
	}

	@Override
	public final int hashCode() {
		return Objects.hash(adressmerkmal, aktJahrgang, epJahre, fachklasse, foerderschwerp, foerderschwerp2, gliederung, jvaKlasse, klassenKuerzel, klassenart,
				labk, orgForm, reformpdg, Boolean.valueOf(schwerstbeh));
	}

	@Override
	public final boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final TeilKlassenKey other = (TeilKlassenKey) obj;
		return Objects.equals(adressmerkmal, other.adressmerkmal) && Objects.equals(aktJahrgang, other.aktJahrgang) && Objects.equals(epJahre, other.epJahre)
				&& Objects.equals(fachklasse, other.fachklasse) && Objects.equals(foerderschwerp, other.foerderschwerp)
				&& Objects.equals(foerderschwerp2, other.foerderschwerp2) && Objects.equals(gliederung, other.gliederung)
				&& Objects.equals(jvaKlasse, other.jvaKlasse) && Objects.equals(klassenKuerzel, other.klassenKuerzel)
				&& Objects.equals(klassenart, other.klassenart) && Objects.equals(labk, other.labk) && Objects.equals(orgForm, other.orgForm)
				&& Objects.equals(reformpdg, other.reformpdg) && (schwerstbeh == other.schwerstbeh);
	}



}
