package de.svws_nrw.service.enm;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import de.svws_nrw.asd.data.schule.FloskelgruppenartKatalogEintrag;
import de.svws_nrw.asd.types.Note;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schule.Floskelgruppenart;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.abschluss.gost.AbiturdatenManager;
import de.svws_nrw.core.data.enm.ENMLehrerFunktion;
import de.svws_nrw.core.data.enm.v2.ENMv2Ankreuzkompetenz;
import de.svws_nrw.core.data.enm.v2.ENMv2Daten;
import de.svws_nrw.core.data.enm.v2.ENMv2Fach;
import de.svws_nrw.core.data.enm.v2.ENMv2Floskel;
import de.svws_nrw.core.data.enm.v2.ENMv2Floskelgruppe;
import de.svws_nrw.core.data.enm.v2.ENMv2Jahrgang;
import de.svws_nrw.core.data.enm.v2.ENMv2Klasse;
import de.svws_nrw.core.data.enm.v2.ENMv2Leistung;
import de.svws_nrw.core.data.enm.v2.ENMv2Lerngruppe;
import de.svws_nrw.core.data.enm.v2.ENMv2Schueler;
import de.svws_nrw.core.data.enm.v2.ENMv2Teilleistungsart;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.db.dto.current.notenmodul.DTONotenmodulCredentials;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOSchuelerZuweisung;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOAnkreuzkompetenz;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOSchuelerAnkreuzfloskeln;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrer;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerPSFachBemerkungen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerTeilleistung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerZP10;
import de.svws_nrw.db.dto.current.schild.schueler.DTOTeilleistungsarten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsNotenmodulCredentials;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsSchuelerTeilleistungen;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsSchuelerZP10;
import de.svws_nrw.db.dto.current.svws.timestamps.DTOTimestampsSchuelerZuweisungen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.db.utils.TimestampUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für den Zugriff auf die ENM-Daten
 */
public final class EnmV2GetService {

	/** Der Daten-Kontext für diesen Service */
	private final EnmV2GetServiceKontext kontext;


	/**
	 * Erstellt einen neuen Service mit dem angegebenen Daten-Kontext.
	 *
	 * @param kontext   der Daten-Kontext
	 */
	public EnmV2GetService(final EnmV2GetServiceKontext kontext) {
		this.kontext = kontext;
	}

	/**
	 * Füge Lehrer-Credentials zu den ENM-Daten hinzu, sofern die ENM-Daten diesen nicht bereits enthalten
	 *
	 * @param idLehrer   die ID des hinzuzufügenden Lehrers
	 */
	private void addLehrerIfNotExists(final long idLehrer) {
		// Prüfe, ob die Lehrer-Daten bereits enthalten sind.
		if (kontext.manager.getLehrer(idLehrer) != null) {
			return;
		}

		final DTOLehrer lehrer = kontext.getLehrer(idLehrer);
		if (lehrer == null) {
			return;
		}

		// Ermittle ggf. Credentials, lasse bei aus Lehrer eingeschränkten ENM-Daten aber die Credentials leer
		DTONotenmodulCredentials creds = null;
		DTOTimestampsNotenmodulCredentials tsCreds = null;
		if (!kontext.istLehrerSpezifisch() || (kontext.getLehrerSpezfisch().ID == lehrer.ID)) {
			creds = kontext.getCredentials(lehrer.ID);
			tsCreds = kontext.getTimestampCredentials(lehrer.ID);
		}

		// Füge den Lehrer hinzu
		kontext.manager.addLehrer(lehrer, creds, tsCreds);
	}


	/**
	 * Prüft, ob die ENM-Daten den Jahrgang aus dem Lernabschnitt bereits enthalten. Ist dies nicht der Fall,
	 * so wird der Jahrgang hinzugefügt.
	 * Liefert die ENM-Daten zur Klasse aus dem Manager. Fügt die Klasse aus dem Lernabschnitt zu den ENM-Daten hinzu,
	 * sofern sie nicht bereits in den Daten existiert
	 *
	 * @param idJahrgang   die ID des Jahrgangs
	 */
	private void addJahrgangIfNotExists(final Long idJahrgang) {
		// Ist die ID nicht vorhanden, so braucht kein Jahrgang geprüft werden
		if (idJahrgang == null) {
			return;
		}

		// Prüfe ob der Jahrgang bereits vorhanden ist.
		final ENMv2Jahrgang enmJahrgang = kontext.manager.getJahrgang(idJahrgang);
		if (enmJahrgang != null) {
			return;
		}

		// Wenn nicht, dann füge ihn hinzu ...
		final DTOJahrgang dtoJahrgang = kontext.getJahrgang(idJahrgang);
		if (dtoJahrgang == null) {
			throw new NullPointerException("Kein Jahrgang zu der Jahrgangs-ID gefunden.");
		}
		kontext.manager.addJahrgang(dtoJahrgang.ID, dtoJahrgang.ASDJahrgang, dtoJahrgang.InternKrz,
				dtoJahrgang.ASDBezeichnung, dtoJahrgang.Sekundarstufe, (dtoJahrgang.Sortierung == null) ? 32000 : dtoJahrgang.Sortierung);
	}


	/**
	 * Liefert die ENM-Daten zur Klasse aus dem Manager. Fügt die Klasse aus dem Lernabschnitt zu den ENM-Daten hinzu,
	 * sofern sie nicht bereits in den Daten existiert
	 *
	 * @param lernabschnitt   der zu integrierende Lernabschnitt
	 *
	 * @return die Daten der ENM-Klasse oder null, wenn die Klasse nicht zum Schuljahresabschnitt der ENM-Daten gehört
	 */
	private ENMv2Klasse addKlasseIfNotExists(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		// Lese die Klasse aus dem Kontext aus. Dort sind nur die Klassen des Schuljahresabschnitts enthalten. Verweist der Lernabschnitt
		// (aufgrund inkonsistenter Daten) auf eine Klasse eines anderen Abschnittes, so wird er nicht in die ENM-Daten übernommen.
		final DTOKlassen dtoKlasse = kontext.getKlasse(lernabschnitt.Klassen_ID);
		if (dtoKlasse == null) {
			return null;
		}

		// Prüfe, ob die Klasse bereits zu den ENM-Daten hinzugefügt wurde
		ENMv2Klasse enmKlasse = kontext.manager.getKlasse(dtoKlasse.ID);
		if (enmKlasse != null) {
			return enmKlasse;
		}

		// Sie existiert noch nicht in den ENM-Daten. Füge sie hinzu...
		addJahrgangIfNotExists(dtoKlasse.Jahrgang_ID);

		kontext.manager.addKlasse(dtoKlasse.ID, dtoKlasse.ASDKlasse, dtoKlasse.Klasse, dtoKlasse.Jahrgang_ID,
				(dtoKlasse.Sortierung == null) ? 32000 : dtoKlasse.Sortierung);
		enmKlasse = kontext.manager.getKlasse(dtoKlasse.ID);
		final List<Long> idsKlassenleitungen = kontext.getKlassenleitungen(dtoKlasse.ID);
		if (idsKlassenleitungen != null) {
			for (final Long idKlassenleitung : idsKlassenleitungen) {
				if (kontext.manager.getLehrer(idKlassenleitung) == null) {
					addLehrerIfNotExists(idKlassenleitung);
				}
				enmKlasse.klassenlehrer.add(idKlassenleitung);
			}
		}
		return enmKlasse;
	}


	/**
	 * Liefert die ENM-Daten zur Klasse aus dem Manager. Fügt die Klasse aus dem Lernabschnitt zu den ENM-Daten hinzu,
	 * sofern sie nicht bereits in den Daten existiert
	 *
	 * @param lernabschnitt   der zu integrierende Lernabschnitt
	 * @param enmKlasse       die Klassendaten aus den ENM-Daten
	 *
	 * @return die Daten des ENM-Schülers
	 */
	private ENMv2Schueler addSchuelerIfNotExists(final DTOSchuelerLernabschnittsdaten lernabschnitt, final ENMv2Klasse enmKlasse) {
		ENMv2Schueler enmSchueler = kontext.manager.getSchueler(lernabschnitt.Schueler_ID);
		if (enmSchueler != null) {
			return enmSchueler;
		}

		addJahrgangIfNotExists(lernabschnitt.Jahrgang_ID);

		final var dtoSchueler = kontext.getSchueler(lernabschnitt.Schueler_ID);
		kontext.manager.addSchueler(dtoSchueler.ID, lernabschnitt.Jahrgang_ID, enmKlasse.id, dtoSchueler.Nachname, dtoSchueler.Vorname,
				dtoSchueler.Geschlecht, lernabschnitt.BilingualerZweig, lernabschnitt.ZieldifferentesLernen,
				dtoSchueler.Lernstandsbericht);  // Deutsch als Fremdsprache liegt vor, wenn für den Schüler Lernstandsberichte geschrieben werden...

		final DTOSchuelerPSFachBemerkungen bemerkungen = kontext.getBemerkungen(lernabschnitt.ID);
		final DTOTimestampsSchuelerLernabschnittsdaten tsLernabschnitt = kontext.getLernabschnittTimestamps(lernabschnitt.ID);
		enmSchueler = kontext.manager.getSchueler(lernabschnitt.Schueler_ID);
		enmSchueler.lernabschnitt.id = lernabschnitt.ID;
		enmSchueler.lernabschnitt.fehlstundenGesamt = lernabschnitt.SumFehlStd;
		enmSchueler.lernabschnitt.tsFehlstundenGesamt = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsSumFehlStd);
		enmSchueler.lernabschnitt.fehlstundenGesamtUnentschuldigt = lernabschnitt.SumFehlStdU;
		enmSchueler.lernabschnitt.tsFehlstundenGesamtUnentschuldigt = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsSumFehlStdU);
		enmSchueler.lernabschnitt.pruefungsordnung = lernabschnitt.PruefOrdnung;
		final Note noteLB1 = Note.fromNoteSekI(lernabschnitt.Gesamtnote_GS);
		final Note noteLB2 = Note.fromNoteSekI(lernabschnitt.Gesamtnote_NW);
		enmSchueler.lernabschnitt.lernbereich1note = (noteLB1 == null) ? null : noteLB1.daten(kontext.getSchuljahr()).kuerzel;
		enmSchueler.lernabschnitt.lernbereich2note = (noteLB2 == null) ? null : noteLB2.daten(kontext.getSchuljahr()).kuerzel;
		enmSchueler.lernabschnitt.foerderschwerpunkt1 = kontext.getFoerderschwerpunktKuerzel(lernabschnitt.Foerderschwerpunkt_ID);
		enmSchueler.lernabschnitt.foerderschwerpunkt2 = kontext.getFoerderschwerpunktKuerzel(lernabschnitt.Foerderschwerpunkt2_ID);
		enmSchueler.bemerkungen.ASV = (bemerkungen == null) ? null : bemerkungen.ASV;
		enmSchueler.bemerkungen.tsASV = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsASV);
		enmSchueler.bemerkungen.AUE = (bemerkungen == null) ? null : bemerkungen.AUE;
		enmSchueler.bemerkungen.tsAUE = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsAUE);
		enmSchueler.bemerkungen.ZB = lernabschnitt.ZeugnisBem;
		enmSchueler.bemerkungen.tsZB = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsZeugnisBem);
		enmSchueler.bemerkungen.LELS = (bemerkungen == null) ? null : bemerkungen.LELS;
		enmSchueler.bemerkungen.tsLELS = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsLELS);
		enmSchueler.bemerkungen.schulformEmpf = (bemerkungen == null) ? null : bemerkungen.ESF;
		enmSchueler.bemerkungen.tsSchulformEmpf = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsESF);
		enmSchueler.bemerkungen.individuelleVersetzungsbemerkungen = (bemerkungen == null) ? null : bemerkungen.BemerkungVersetzung;
		enmSchueler.bemerkungen.tsIndividuelleVersetzungsbemerkungen = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsBemerkungVersetzung);
		enmSchueler.bemerkungen.foerderbemerkungen = (bemerkungen == null) ? null : bemerkungen.BemerkungFSP;
		enmSchueler.bemerkungen.tsFoerderbemerkungen = TimestampUtils.convertUtcToLocal(tsLernabschnitt.tsBemerkungFSP);
		return enmSchueler;
	}


	/**
	 * Liefert die ENM-Daten zur Lerngruppe aus dem Manager. Fügt die Lerngruppe zu den ENM-Daten hinzu,
	 * sofern sie nicht bereits in den Daten existiert
	 *
	 * @param lernabschnitt   der aktuelle Lernabschnitt
	 * @param leistung        die aktuellen Leistungsdaten
	 * @param kursart         die Kursart zu den aktuellen Leistungsdaten
	 * @param kursartAllg     die allgemeine Kursart
	 * @param enmKlasse       die Klassendaten aus den ENM-Daten
	 *
	 * @return die Daten der ENM-Lerngruppe oder null, wenn der Kurs nicht zum Schuljahresabschnitt der ENM-Daten gehört
	 */
	private ENMv2Lerngruppe addLerngruppeIfNotExists(final DTOSchuelerLernabschnittsdaten lernabschnitt, final DTOSchuelerLeistungsdaten leistung,
			final ZulaessigeKursart kursart, final String kursartAllg, final ENMv2Klasse enmKlasse) {

		// Erstelle eine temporäre LerngruppenID: Dient zur Kurs- und Klassenübergreifenden Identifikation der Lerngruppe.
		// Der Fachlehrer gehört dazu, da Schüler einer Klasse im selben Fach bzw. eines Kurses verschiedene Fachlehrer haben können.
		final String strLerngruppenID = (leistung.Kurs_ID == null)
				? ("Klasse:" + lernabschnitt.Klassen_ID + "/" + leistung.Fach_ID + "/" + leistung.Fachlehrer_ID)
				: ("Kurs:" + leistung.Kurs_ID + "/" + leistung.Fachlehrer_ID);

		// Prüfe, ob die Lerngruppe bereits vorhanden ist.
		ENMv2Lerngruppe lerngruppe = kontext.manager.getLerngruppe(strLerngruppenID);
		if (lerngruppe != null) {
			return lerngruppe;
		}

		// Bei einem Kurs: Der Kontext enthält nur die Kurse des Schuljahresabschnitts. Verweisen die Leistungsdaten (aufgrund inkonsistenter Daten)
		// auf einen Kurs eines anderen Abschnittes, so werden sie nicht übernommen (und auch das Fach nicht unnötig hinzugefügt).
		final DTOKurs kurs = (leistung.Kurs_ID == null) ? null : kontext.getKurs(leistung.Kurs_ID);
		if ((leistung.Kurs_ID != null) && (kurs == null)) {
			return null;
		}

		// Ermittle das Fach und füge es ggf. zu den ENM-Daten hinzu
		final DTOFach fach = kontext.getFach(leistung.Fach_ID);
		kontext.manager.addFach(fach);

		// Unterscheidung zwischen den beiden Lerngruppen-Typen und füge die Lerngruppe hinzu...
		if (leistung.Kurs_ID == null) {  // es ist eine Klasse
			kontext.manager.addLerngruppe(strLerngruppenID, enmKlasse.id, leistung.Fach_ID, null, fach.Kuerzel, kursartAllg,
					fach.schluesselBilingualeSprache, (leistung.Wochenstunden == null) ? 0 : leistung.Wochenstunden);
		} else {  // es ist ein Kurs
			final var tmpKursartEintrag = (kursart == null) ? null : kursart.daten(kontext.getSchuljahr());
			kontext.manager.addLerngruppe(strLerngruppenID, leistung.Kurs_ID, leistung.Fach_ID,
					(tmpKursartEintrag == null) ? -1 : Integer.parseInt(tmpKursartEintrag.nummer), kurs.KurzBez, kursartAllg,
					fach.schluesselBilingualeSprache, (kurs.WochenStd == null) ? 0 : kurs.WochenStd);
		}
		lerngruppe = kontext.manager.getLerngruppe(strLerngruppenID);
		lerngruppe.idsLehrer.add(leistung.Fachlehrer_ID);
		if (kontext.manager.getLehrer(leistung.Fachlehrer_ID) == null) {
			addLehrerIfNotExists(leistung.Fachlehrer_ID);
		}
		return lerngruppe;
	}


	/**
	 * Prüft, ob die ENM-Daten die Teilleistungart bereits enthält. Ist dies nicht der Fall, so wird sie hinzugefügt.
	 *
	 * @param idArt     die ID der Teilleistungart
	 */
	private void addTeilleistungsartIfNotExists(final long idArt) {
		final ENMv2Teilleistungsart enmTeilleistungsart = kontext.manager.getTeilleistungsart(idArt);
		if (enmTeilleistungsart == null) {
			final DTOTeilleistungsarten dtoArt = kontext.getTeilleistungsart(idArt);
			if (dtoArt == null) { // DB-Error -> should not happen
				throw new NullPointerException();
			}
			kontext.manager.addTeilleistungsart(dtoArt.ID, dtoArt.Bezeichnung,
					(dtoArt.Sortierung == null) ? 32000 : dtoArt.Sortierung,
					(dtoArt.Gewichtung == null) ? 1.0 : dtoArt.Gewichtung);
		}
	}

	/**
	 * Durchwandert die Teilleistungen und ergänzt die ENM-Daten um fehlende Einträge.
	 *
	 * @param enmLeistung     die Leistungsdaten aus den ENM-Daten
	 */
	private void processSchuelerTeilleistungen(final ENMv2Leistung enmLeistung) {

		// Ermittle die Teilleistungen zu den Leistungsdaten
		final List<DTOSchuelerTeilleistung> teilleistungen = kontext.getTeilleistungen(enmLeistung.id);
		if (teilleistungen == null) {
			return;
		}

		for (final DTOSchuelerTeilleistung teilleistung : teilleistungen) {
			if (teilleistung.Art_ID == null) {
				continue;
			}

			addTeilleistungsartIfNotExists(teilleistung.Art_ID);

			// Füge die Teilleistung hinzu
			final DTOTimestampsSchuelerTeilleistungen teilleistungTimestamps = kontext.getTeilleistungTimestamps(teilleistung.ID);
			if (teilleistungTimestamps == null) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
						"Es konnten keine Zeitstempel für die Teilleistungen ausgelesen werden. Dies deutet auf einen Fehler in der Datenbank hin.");
			}
			kontext.manager.addSchuelerTeilleistung(enmLeistung, teilleistung.ID,
					teilleistung.Art_ID, TimestampUtils.convertUtcToLocal(teilleistungTimestamps.tsArt_ID),
					teilleistung.Datum, TimestampUtils.convertUtcToLocal(teilleistungTimestamps.tsDatum),
					teilleistung.Bemerkung, TimestampUtils.convertUtcToLocal(teilleistungTimestamps.tsBemerkung),
					teilleistung.NotenKrz, TimestampUtils.convertUtcToLocal(teilleistungTimestamps.tsNotenKrz));
		}
	}


	/**
	 * Prüft die Schriftlichkeit eines Kurses an der
	 *
	 * @param idKurs    die ID des Kurses oder null, wenn es sich nicht um einen Kurs handelt
	 * @param kursart   die Kursart des Kurses
	 * @param klasse    das ASD-Kürzel der Klasse
	 * @param halbjahr  das Halbjahr des Kurses
	 * @param schuljahr das Schuljahr des Lernabschnitts
	 *
	 * @return true, wenn der Kurs sicher schriftlich ist.
	 */
	static boolean pruefeKursSchriftlichkeit(final Long idKurs, final ZulaessigeKursart kursart, final String klasse, final int halbjahr,
			final int schuljahr) {
		// Wenn es sich bei den Leistungsdaten nicht um eine Kurs handelt, so wird die Schriftlichkeit hier nicht geprüft
		if ((idKurs == null) || (kursart == null)) {
			return false;
		}

		// Ein LK und das 1.-3. Abiturfach sind in der Qualifikationsphase immer schriftlich
		if (Set.of(ZulaessigeKursart.LK1, ZulaessigeKursart.LK2, ZulaessigeKursart.GKS, ZulaessigeKursart.AB3).contains(kursart)) {
			return true;
		}

		// Das 4. und das 5. Abiturfach (GK) sind schriftlich, außer im letzten Halbjahr der Q2 (mündliche Prüfung)
		if ((kursart == ZulaessigeKursart.AB4) || (kursart == ZulaessigeKursart.AB5)) {
			return !("Q2".equals(klasse) && halbjahr == 2);
		}

		// Ein Projektkurs ist ab dem Abitur 2030 schriftlich (Produkte im Beurteilungsbereich „Schriftliche Arbeiten“, § 14 APO-GOSt)
		if (kursart == ZulaessigeKursart.PJK) {
			return AbiturdatenManager.istAbitur2030(schuljahr + ("Q2".equals(klasse) ? 1 : 2));
		}

		return false;
	}


	/**
	 * Fügt die ENM-Leistungsdaten hinzu.
	 *
	 * @param leistung        die aktuellen Leistungsdaten
	 * @param kursart         die Kursart zu den aktuellen Leistungsdaten
	 * @param enmKlasse       die Klasse aus den ENM-Daten
	 * @param enmSchueler     der Schüler aus den ENM-Daten
	 * @param enmLerngruppe   die Lerngruppe aus den ENM-Daten
	 *
	 * @return die erstellten Leistungsdaten der ENM-Daten
	 */
	private ENMv2Leistung addSchuelerLeistungsdaten(final DTOSchuelerLeistungsdaten leistung,
			final ZulaessigeKursart kursart, final ENMv2Klasse enmKlasse, final ENMv2Schueler enmSchueler, final ENMv2Lerngruppe enmLerngruppe) {
		final boolean istSchriftlich = pruefeKursSchriftlichkeit(leistung.Kurs_ID, kursart, enmKlasse.kuerzel, kontext.getHalbjahr(), kontext.getSchuljahr());

		final Integer abiFach = Optional.ofNullable(leistung.AbiFach).filter(s -> s.matches("[1-5]")).map(Integer::valueOf).orElse(null);
		final boolean istGemahnt = (leistung.Warnung != null) && leistung.Warnung;
		final boolean istDifferenzierungkursErweitert = (ZulaessigeKursart.E == ZulaessigeKursart.data().getWertBySchluessel(leistung.Kursart));
		final String mahndatum = leistung.Warndatum;
		final DTOTimestampsSchuelerLeistungsdaten tsLeistung = kontext.getLeistungsdatenTimestamps(leistung.ID);

		// E- und G-Kursart-Zuweisungen an Gesamtschulen, etc.
		DTOSchuelerZuweisung neueZuweisungKursart = null;
		DTOTimestampsSchuelerZuweisungen tsNeueZuweisungKursart = null;
		final Schulform sf = kontext.getSchulform();
		if ((sf == Schulform.GE) || (sf == Schulform.PS) || (sf == Schulform.SK)) {
			neueZuweisungKursart = kontext.getKursartZuweisung(leistung.Abschnitt_ID, leistung.Fach_ID);
			tsNeueZuweisungKursart = kontext.getKursartZuweisungTimestamp(leistung.Abschnitt_ID, leistung.Fach_ID);
		}

		return kontext.manager.addSchuelerLeistungsdaten(enmSchueler, enmLerngruppe.id, leistung, tsLeistung,
				istSchriftlich, abiFach, istDifferenzierungkursErweitert, istGemahnt, mahndatum, neueZuweisungKursart, tsNeueZuweisungKursart);
	}


	/**
	 * Durchwandert die Leistungsdaten und ergänzt die ENM-Daten um fehlende Einträge.
	 *
	 * @param lernabschnitt   der zu integrierende Lernabschnitt
	 * @param enmKlasse       die Daten der aktuellen Klasse aus den ENM-Daten
	 * @param enmSchueler     die Daten des aktuellen Schülers aus den ENM-Daten
	 *
	 * @return gibt die Liste der Fach-IDs zurück, die bei den Schülerleistungsdaten vorkommen, um diese bei den Ankreuzkompetenzen zu kennen,
	 *         wenn die ENM-Daten Lehrer-Spezifisch erstellt werden.
	 */
	private Set<Long> processSchuelerLeistungen(final DTOSchuelerLernabschnittsdaten lernabschnitt, final ENMv2Klasse enmKlasse,
			final ENMv2Schueler enmSchueler) {
		final Set<Long> leistungenFachIDs = new HashSet<>();
		final List<DTOSchuelerLeistungsdaten> leistungen = kontext.getLeistungsdaten(lernabschnitt.ID);
		if (leistungen == null) {
			return leistungenFachIDs;
		}

		for (final DTOSchuelerLeistungsdaten leistung : leistungen) {
			if (leistung.Fachlehrer_ID == null) {
				continue;
			}

			final ZulaessigeKursart kursart = (leistung.Kurs_ID == null) ? null : ZulaessigeKursart.data().getWertByKuerzel(leistung.Kursart);
			final var tmpKursart = ZulaessigeKursart.getByAllgemeinerKursart(kontext.getSchuljahr(), leistung.KursartAllg);
			// Fehlt die allgemeine Kursart oder ist sie im Schuljahr nicht zulässig, so wird PUK (Klassenverband) bzw. PUT (Teile von Klassen) verwendet
			final String kursartAllgFallback = (leistung.Kurs_ID == null) ? "PUK" : "PUT";
			final String kursartAllg = ((leistung.KursartAllg == null) || tmpKursart.isEmpty()) ? kursartAllgFallback : leistung.KursartAllg;
			final ENMv2Lerngruppe lerngruppe = addLerngruppeIfNotExists(lernabschnitt, leistung, kursart, kursartAllg, enmKlasse);
			if (lerngruppe == null) {
				continue;
			}

			if (kontext.istLehrerSpezifisch() && (leistung.Fachlehrer_ID == kontext.getLehrerSpezfisch().ID)) {
				leistungenFachIDs.add(lerngruppe.fachID);
			}

			final ENMv2Leistung enmLeistung = addSchuelerLeistungsdaten(leistung, kursart, enmKlasse, enmSchueler, lerngruppe);

			processSchuelerTeilleistungen(enmLeistung);
		}
		return leistungenFachIDs;
	}


	private boolean hatKompetenzFuerSchuelerAnkreuzkompetenzen(final ENMv2Klasse enmKlasse, final DTOAnkreuzkompetenz dtoAnkreuzkompetenz,
			final Set<Long> fachIDs) {
		// Bei einer allgemeinen Erstellung der ENM-Daten müssen alle Ankreuzkompetenzen übertragen werden
		if (!kontext.istLehrerSpezifisch()) {
			return true;
		}

		// Bei einem Zugriff über die Schulleitungsfunktion auch
		final var lehrerFunktion = kontext.getLehrerFunktion();
		if (lehrerFunktion == ENMLehrerFunktion.SCHULLEITUNG) {
			return true;
		}

		// Bei einer Fachlehrer-Abfrage muss Fach-Lehrer-spezifisch geprüft werden
		if ((lehrerFunktion == null) || (lehrerFunktion == ENMLehrerFunktion.FACHLEHRER)) {
			if (dtoAnkreuzkompetenz.idFach == null) {
				return enmKlasse.klassenlehrer.contains(kontext.getLehrerSpezfisch().ID);
			}
			return fachIDs.contains(dtoAnkreuzkompetenz.idFach);
		}

		// Bei Klassenleitungen und Abteilungsleitungen wird die Klasse überprüft, in fremden Klassen zählt der eigene Unterricht im Fach
		return kontext.istKlassenleitungOderAbteilungsleitung(enmKlasse.id, kontext.getLehrerSpezfisch().ID)
				|| ((dtoAnkreuzkompetenz.idFach != null) && fachIDs.contains(dtoAnkreuzkompetenz.idFach));
	}


	/**
	 * Durchwandert die Ankreuzkompetenzen eine Schüler-Lernabschnittes und ergänzt die ENM-Daten um fehlende Einträge.
	 *
	 * @param lernabschnitt   der zu integrierende Lernabschnitt
	 * @param enmKlasse       die Daten der aktuellen Klasse aus den ENM-Daten
	 * @param enmSchueler     die Daten des aktuellen Schülers aus den ENM-Daten
	 * @param fachIDs         die Fach-IDs aus den Leistungsdaten, um erkennen zu können bei welchen Fächern der Lehrer unterrichtet
	 */
	private void processSchuelerAnkreuzkompetenzenOfLernabschnitt(final DTOSchuelerLernabschnittsdaten lernabschnitt, final ENMv2Klasse enmKlasse,
			final ENMv2Schueler enmSchueler, final Set<Long> fachIDs) {
		final List<DTOSchuelerAnkreuzfloskeln> ankreuzkompetenzen = kontext.getSchuelerAnkreuzkompetenzen(lernabschnitt.ID);
		if (ankreuzkompetenzen == null) {
			return;
		}
		for (final DTOSchuelerAnkreuzfloskeln ankreuzkompetenz : ankreuzkompetenzen) {
			final DTOAnkreuzkompetenz dtoAnkreuzkompetenz = kontext.getKatalogeintragAnkreuzkompetenz(ankreuzkompetenz.Floskel_ID);
			if (dtoAnkreuzkompetenz == null) { // DB-Error -> should not happen
				throw new NullPointerException();
			}

			// Überspringe bei Lehrer-Spezifischen Daten die Ankreuzkompetezen, falls die Kompetenz für die Lehrerfunktion nicht vorliegt
			if (!hatKompetenzFuerSchuelerAnkreuzkompetenzen(enmKlasse, dtoAnkreuzkompetenz, fachIDs)) {
				continue;
			}

			// Prüfe die Ankreuzfloskel und ergänze sie ggf.
			final List<Long> jahrgaenge = kontext.getAnkreuzkompetenzJahrgaenge(ankreuzkompetenz.Floskel_ID);
			final ENMv2Ankreuzkompetenz enmAnkreuzkompetenz = kontext.manager.getAnkreuzkompetenz(ankreuzkompetenz.Floskel_ID);
			if (enmAnkreuzkompetenz == null) {
				kontext.manager.addAnkreuzkompetenz(dtoAnkreuzkompetenz.id, (dtoAnkreuzkompetenz.istASV == 0), dtoAnkreuzkompetenz.idFach,
						jahrgaenge, dtoAnkreuzkompetenz.floskelText, (dtoAnkreuzkompetenz.sortierung == null) ? 32000 : dtoAnkreuzkompetenz.sortierung);
			}
			// Füge die Schueler-Ankreuzkompetenz hinzu
			final var ankreuzkompetenzTimestamps = kontext.getSchuelerAnkreuzkompetenzenTimestamps(ankreuzkompetenz.ID);
			if (ankreuzkompetenzTimestamps == null) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
						"Es konnten keine Zeitstempel für die Ankreuzkompetenzen ausgelesen werden. Dies deutet auf einen Fehler in der Datenbank hin.");
			}
			final boolean[] stufen = { ankreuzkompetenz.Stufe1, ankreuzkompetenz.Stufe2, ankreuzkompetenz.Stufe3, ankreuzkompetenz.Stufe4,
					ankreuzkompetenz.Stufe5 };
			kontext.manager.addSchuelerAnkreuzkompetenz(enmSchueler, ankreuzkompetenz.ID, ankreuzkompetenz.Floskel_ID, stufen,
					ankreuzkompetenzTimestamps.tsStufe);
		}
	}


	/**
	 * Integriert die ZP10-Daten des übergebenen Schülers - sofern welche vorhanden sind - in die ENM-Daten. Bei
	 * lehrerspezifischen ENM-Daten erhält eine Lehrkraft nur die eigenen ZP10-Daten, eine Leitungsrolle für die Klasse alle.
	 *
	 * @param enmKlasse     die Klasse des Schülers
	 * @param enmSchueler   der Schüler
	 */
	private void processSchuelerZP10(final ENMv2Klasse enmKlasse, final ENMv2Schueler enmSchueler) {
		final boolean alleZP10 = !kontext.istLehrerSpezifisch() || (kontext.getLehrerFunktion() == ENMLehrerFunktion.SCHULLEITUNG)
				|| kontext.istKlassenleitungOderAbteilungsleitung(enmKlasse.id, kontext.getLehrerSpezfisch().ID);
		// Durchwandere alle ZP10-Daten, die im Kontext für den Schüler zu dem Schuljahresabschnitt hinterlegt sind
		for (final DTOSchuelerZP10 zp10 : kontext.getZP10Daten(enmSchueler.id)) {
			// TODO prüfen, ob hier für den Fall null nicht einfach die ID des Lehrers für die Leistungsdaten des Faches bestimmt werden sollte...
			if (zp10.Fachlehrer_ID == null) {
				continue;
			}
			if (!alleZP10 && (zp10.Fachlehrer_ID.longValue() != kontext.getLehrerSpezfisch().ID)) {
				continue;
			}
			// Prüfung, ob die Lehrer-ID gültig ist, ist aufgrund eines fehlendes Foreign-Keys in der Datenbank aktuelle nötig
			// TODO ggf. FK-Constraint in der DB bei den ZP10-Daten ergänzen
			if (kontext.getLehrer(zp10.Fachlehrer_ID) == null) {
				continue;
			}
			this.addLehrerIfNotExists(zp10.Fachlehrer_ID);

			// zugehörige Zeitstempelinformationen zu den ZP10-Daten im Kontext laden und auch hier übergeben...
			final DTOTimestampsSchuelerZP10 tsZP10 = kontext.getZP10Timestamps(zp10.ID);
			kontext.manager.addSchuelerZP10(enmSchueler, zp10, tsZP10);
		}
	}


	/**
	 * Integriert die Daten des Schüler-Lernabschnitts in die ENM-Daten
	 *
	 * @param lernabschnitt   der zu integrierende Lernabschnitt
	 */
	private void processSchuelerLernabschnitt(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		if ((lernabschnitt.Klassen_ID == null) || (lernabschnitt.Jahrgang_ID == null)) {
			return;
		}

		final ENMv2Klasse enmKlasse = addKlasseIfNotExists(lernabschnitt);
		if (enmKlasse == null) {
			return;
		}
		final ENMv2Schueler enmSchueler = addSchuelerIfNotExists(lernabschnitt, enmKlasse);
		final Set<Long> idsFaecher = processSchuelerLeistungen(lernabschnitt, enmKlasse, enmSchueler);
		processSchuelerAnkreuzkompetenzenOfLernabschnitt(lernabschnitt, enmKlasse, enmSchueler, idsFaecher);
		processSchuelerZP10(enmKlasse, enmSchueler);
		// TODO check and add BKAbschluss - Data
	}


	/**
	 * Ermittelt die ENM-Daten des aktuellen Schuljahresabschnitts zu dem Lehrer mit der angegebenen ID.
	 * Ist die ID null so werden die ENM-Daten für alle Lehrer generiert.
	 *
	 * @param id        die ID des Lehrers oder null
	 * @param funktion  die Funktion des Lehres, in welcher die Abfrage ausgeführt wird oder null
	 *
	 * @return die ENMDaten
	 */
	public ENMv2Daten get(final Long id, final ENMLehrerFunktion funktion) {
		return transactional(() -> {
			// Allgemeine ENM-Daten (Kontextdaten -  Schule, Kataloge, Lehrer, etc.) laden
			kontext.fetchData(id, funktion);

			// Erstelle einen ENM-Daten-Manager und füge ggf. den Lehrer hinzu für welchen die ENM-Daten erzeugt werden
			if (kontext.istLehrerSpezifisch()) {
				addLehrerIfNotExists(kontext.getLehrerSpezfisch().ID);
			}
			initManager();

			// Durchwandere die Lernabschnitte der Schüler...
			for (final DTOSchuelerLernabschnittsdaten lernabschnitt : kontext.getLernabschnitte()) {
				processSchuelerLernabschnitt(lernabschnitt);
			}

			// Ergänze den Floskelkatalog
			processFloskeln();

			return kontext.manager.daten;
		});
	}


	private void initManager() {
		// Setze die grundlegenden Schuldaten
		final var schule = kontext.getSchuldaten();

		kontext.manager.setSchuldaten(schule.SchulNr, kontext.getSchuljahr(), kontext.getAnzahlAbschnitte(), kontext.getHalbjahr(),
				schule.SchulformKuerzel,
				kontext.getSchulleitung(), kontext.getSchulleitungStv());

		// Sorge dafür, dass die Schulleitungen immer im Lehrer-Katalog vorhanden sind
		if (kontext.getSchulleitung() != null) {
			addLehrerIfNotExists(kontext.getSchulleitung());
		}
		if (kontext.getSchulleitungStv() != null) {
			addLehrerIfNotExists(kontext.getSchulleitungStv());
		}

		// Füge die Abteilungen hinzu
		for (final var abteilung : kontext.getAbteilungen()) {
			kontext.manager.addAbteilung(abteilung);
			for (final var idKlasse : kontext.getAbteilungsKlassen(abteilung.ID)) {
				kontext.manager.addAbteilungKlasse(abteilung.ID, idKlasse);
			}
			if (abteilung.AbteilungsLeiter_ID != null) {
				addLehrerIfNotExists(abteilung.AbteilungsLeiter_ID);
			}
		}

		// Setze die Informationen zu den Stufen der Ankreuzkompetenzen
		kontext.getKonfigurationAnkreuzkompetenzen().ifPresentOrElse(
				cfg -> kontext.manager.setAnkreuzkompetenzenStufen(cfg.TextStufe1, cfg.TextStufe2, cfg.TextStufe3, cfg.TextStufe4, cfg.TextStufe5,
						cfg.BezeichnungSONST),
				() -> kontext.manager.setAnkreuzkompetenzenStufen(null, null, null, null, null, null));
		// Kopiere den Noten-Katalog aus dem Core-type in die ENM-Daten
		kontext.manager.addNoten(kontext.getSchuljahr());
		// Kopiere den Förderschwerpunkt-Katalog aus dem Core-type in die ENM-Daten
		kontext.manager.addFoerderschwerpunkte(kontext.getSchuljahr(), kontext.getSchulform());
	}


	private HashMap<Long, ENMv2Floskelgruppe> addFloskelgruppen() {
		final HashMap<Long, ENMv2Floskelgruppe> map = new HashMap<>();
		for (final DTOFloskelgruppen dto : kontext.getFloskelgruppen()) {
			final ENMv2Floskelgruppe enmFG = new ENMv2Floskelgruppe();
			enmFG.kuerzel = dto.kuerzel;
			enmFG.bezeichnung = dto.bezeichnung;
			final FloskelgruppenartKatalogEintrag eintrag = Floskelgruppenart.data().getEintragByID(dto.idFloskelgruppenart);
			enmFG.hauptgruppe = (eintrag == null) ? null : eintrag.schluessel;
			map.put(dto.id, enmFG);
			kontext.manager.daten.floskelgruppen.add(enmFG);
		}
		return map;
	}


	private static void addFloskel(final DTOFloskeln floskel, final ENMv2Floskelgruppe enmFloskelGruppe, final Long idJahrgang,
			final ENMv2Fach fach, final Long niveau) {
		final ENMv2Floskel enmFl = new ENMv2Floskel();
		enmFl.kuerzel = floskel.kuerzel;
		enmFl.text = floskel.text;
		enmFl.fachID = (fach == null) ? null : fach.id;
		enmFl.niveau = niveau;
		enmFl.jahrgangID = idJahrgang;
		enmFloskelGruppe.floskeln.add(enmFl);
	}


	/**
	 * Füllt die Datenstruktur für die Floskelgruppen des ENM mit den in der SVWS-DB hinterlegten
	 * Floskelgruppen und den zugehörigen Floskeln.
	 */
	private void processFloskeln() {
		// Ergänze zuerst die Floskelgruppen bei den ENM-Daten
		final HashMap<Long, ENMv2Floskelgruppe> mapFloskelgruppen = addFloskelgruppen();

		// Durchwandere die Floskel und füge diese den jeweiligen Floskelgruppen zu
		for (final DTOFloskeln floskel : kontext.getFloskeln()) {
			// Prüfe, ob die Floskel eine Gruppe zugeordnet hat - Wenn keine zugeordnet ist, wird die Floskel ignoriert
			final ENMv2Floskelgruppe enmFloskelGruppe = mapFloskelgruppen.get(floskel.idFloskelgruppe);
			if (enmFloskelGruppe == null) {
				continue;
			}

			// Bestimme Fach und Niveau der Floskel
			ENMv2Fach fach = null;
			if (floskel.idFach != null) {
				fach = kontext.manager.getFach(floskel.idFach);
				if (fach == null) {
					// Wurde das Fach nicht hinzugefügt, so braucht die Floskel im Client auch nicht zur Verfügung stehen
					continue;
				}
			}
			final Long niveau = (floskel.niveau == null) ? null : floskel.niveau.longValue();

			// Füge die Floskel entweder allgemein (idJahrgang = null) oder für alle Jahrgänge hinzu
			final List<Long> idsJahrgaenge = kontext.getFloskelJahrgaenge(floskel.id);
			if (idsJahrgaenge.isEmpty()) {
				addFloskel(floskel, enmFloskelGruppe, null, fach, niveau);
			} else {
				for (final Long idJahrgang : idsJahrgaenge) {
					addFloskel(floskel, enmFloskelGruppe, idJahrgang, fach, niveau);
				}
			}
		}
	}

}
