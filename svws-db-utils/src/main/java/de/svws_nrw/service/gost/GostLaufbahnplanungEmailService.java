package de.svws_nrw.service.gost;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import de.svws_nrw.base.compression.CompressionException;
import de.svws_nrw.base.email.EmailJobAttachment;
import de.svws_nrw.base.email.EmailJobRecipient;
import de.svws_nrw.base.email.EmailUtils;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag;
import de.svws_nrw.core.data.gost.laufbahnplanung.v2.GostLaufbahnplanungExportV2;
import de.svws_nrw.core.data.gost.laufbahnplanung.v2.GostLaufbahnplanungExportV2Schueler;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.data.Responses;
import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für den Versand der Laufbahnplanungs-Dateien per E-Mail an die schulische Adresse der Schüler. Jeder Schüler erhält eine eigene
 * E-Mail mit seiner Datei. Teilen sich mehrere Schüler eine Adresse, erhält keiner von ihnen eine E-Mail, weil der Versand sonst ihre Dateien
 * in einer E-Mail bündelt.
 */
public class GostLaufbahnplanungEmailService {

	/** Der MIME-Type einer Laufbahnplanungs-Datei, die GZip-komprimiertes JSON enthält. */
	private static final String MIMETYPE_LAUFBAHNPLANUNG = "application/gzip";

	/** Der Hinweis im Log auf einen Schüler ohne gültige schulische Adresse */
	private static final String HINWEIS_OHNE_ADRESSE = "- %s: Es ist keine gültige schulische E-Mail-Adresse hinterlegt.";

	/** Der Hinweis im Log auf einen Schüler, dessen Adresse auch ein anderer ausgewählter Schüler hat */
	private static final String HINWEIS_GEMEINSAME_ADRESSE = "- %s: Die schulische E-Mail-Adresse ist auch bei einem anderen ausgewählten Schüler hinterlegt.";

	/** Das Repository für den Zugriff auf die schulischen E-Mail-Adressen der Schüler */
	private final SchuelerRepository schuelerRepository;

	/** Der Service für die Prüfung der Kompetenzen des angemeldeten Benutzers */
	private final BenutzerKompetenzService benutzerKompetenzService;

	/** Der Service für die Abiturjahrgänge der Schüler */
	private final GostSchuelerService gostSchuelerService;

	/** Der Service für den Export der Laufbahnplanungsdaten */
	private final GostLaufbahnplanungExportV2Service gostLaufbahnplanungExportV2Service;

	/** Der E-Mail-Versand des angemeldeten Benutzers */
	private final DataEmailSend dataEmailSend;


	/**
	 * Die vorbereiteten Empfänger mit ihren Anhängen und die Hinweise auf übersprungene Schüler.
	 *
	 * @param empfaenger      die Empfänger mit je einer Laufbahnplanungs-Datei
	 * @param uebersprungen   die Hinweise auf Schüler, die keine E-Mail erhalten
	 */
	private record Versand(List<EmailJobRecipient> empfaenger, List<String> uebersprungen) {
	}


	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuelerRepository                   das Repository für den Zugriff auf die Schülerdaten
	 * @param benutzerKompetenzService             der Service für die Prüfung der Kompetenzen des angemeldeten Benutzers
	 * @param gostSchuelerService                  der Service für die Abiturjahrgänge der Schüler
	 * @param gostLaufbahnplanungExportV2Service   der Service für den Export der Laufbahnplanungsdaten
	 * @param dataEmailSend                        der E-Mail-Versand des angemeldeten Benutzers
	 */
	public GostLaufbahnplanungEmailService(final SchuelerRepository schuelerRepository, final BenutzerKompetenzService benutzerKompetenzService,
			final GostSchuelerService gostSchuelerService, final GostLaufbahnplanungExportV2Service gostLaufbahnplanungExportV2Service,
			final DataEmailSend dataEmailSend) {
		this.schuelerRepository = schuelerRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
		this.gostSchuelerService = gostSchuelerService;
		this.gostLaufbahnplanungExportV2Service = gostLaufbahnplanungExportV2Service;
		this.dataEmailSend = dataEmailSend;
	}


	/**
	 * Versendet die Laufbahnplanungs-Dateien der Schüler aus dem Auftrag. Alle Datenbankzugriffe laufen in einer Transaktion, damit Export und
	 * Adressen zusammenpassen. Der Job startet erst nach dem Commit, sonst enthielte eine verschickte Datei womöglich einen nicht gespeicherten
	 * Schlüssel.
	 *
	 * @param auftrag   der Auftrag mit den IDs der Schüler, dem Betreff und dem Text
	 *
	 * @return die Response mit der Job-ID (HTTP 202) oder, wenn niemand eine E-Mail erhalten kann, mit den Gründen ohne Job (HTTP 200)
	 */
	public Response send(final GostLaufbahnplanungEmailAuftrag auftrag) {
		final Set<Long> idsSchueler = getIdsSchueler(auftrag);
		DataEmailSend.checkSubjectAndText(auftrag.betreff, auftrag.text);
		dataEmailSend.checkFreeJobSlot();
		final Versand versand = transactional(() -> prepareVersand(idsSchueler));
		if (versand.empfaenger().isEmpty()) {
			return Responses.ok(createResponseWithoutJob(versand.uebersprungen()));
		}
		return dataEmailSend.send(auftrag.betreff, auftrag.text, versand.empfaenger(), versand.uebersprungen(), true);
	}


	/**
	 * Liefert die IDs der Schüler aus dem Auftrag ohne Duplikate und ohne null.
	 *
	 * @param auftrag   der Auftrag
	 *
	 * @return die IDs in der Reihenfolge des Auftrags
	 *
	 * @throws ApiOperationException   mit BAD_REQUEST, wenn der Auftrag keine Schüler enthält
	 */
	private static Set<Long> getIdsSchueler(final GostLaufbahnplanungEmailAuftrag auftrag) {
		final Set<Long> result = new LinkedHashSet<>();
		if ((auftrag != null) && (auftrag.idsSchueler != null)) {
			auftrag.idsSchueler.stream().filter(Objects::nonNull).forEach(result::add);
		}
		if (result.isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Für den Versand per E-Mail wurden keine Schüler angegeben.");
		}
		return result;
	}


	/**
	 * Prüft den Absender und bildet die Empfänger mit ihren Anhängen. Die Kompetenz für die Laufbahnplanung wird für alle Schüler vor dem Export
	 * geprüft, damit kein Hinweis Auskunft über einen Schüler außerhalb der eigenen Jahrgänge gibt und kein Schlüssel für ihn entsteht.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Empfänger und die Hinweise auf übersprungene Schüler
	 */
	private Versand prepareVersand(final Set<Long> idsSchueler) {
		dataEmailSend.checkSenderAndSmtpConfig();
		checkKompetenzLaufbahnplanung(idsSchueler);
		final List<GostLaufbahnplanungExportV2> laufbahnplanungen = gostLaufbahnplanungExportV2Service.getList(idsSchueler);
		final Map<Long, String> mapSchulEmail = getMapSchulEmail(idsSchueler);
		final List<String> uebersprungen = new ArrayList<>();
		final Map<String, List<GostLaufbahnplanungExportV2>> mapNachAdresse = groupBySchulEmail(laufbahnplanungen, mapSchulEmail, uebersprungen);
		return new Versand(createRecipients(mapNachAdresse, uebersprungen), uebersprungen);
	}


	/**
	 * Prüft für jeden Schüler die Kompetenz für die Laufbahnplanung in seinen Abiturjahrgängen. Der Export prüft nur die Kompetenzen der
	 * Oberstufe insgesamt und lässt daher mit einer allgemeinen Kompetenz für die Kurs- oder Klausurplanung jeden Jahrgang zu.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @throws ApiOperationException   mit FORBIDDEN, wenn der Benutzer für einen der Schüler keine Kompetenz hat
	 */
	private void checkKompetenzLaufbahnplanung(final Set<Long> idsSchueler) {
		for (final List<Integer> abiturjahrgaenge : gostSchuelerService.getMapAbiturjahrgaenge(idsSchueler).values()) {
			benutzerKompetenzService.pruefeKompetenzLaufbahnplanung(abiturjahrgaenge);
		}
	}


	/**
	 * Liefert die schulischen E-Mail-Adressen der Schüler. Die private Adresse zählt nicht.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Map von der Schüler-ID auf die schulische Adresse; ein Schüler ohne Adresse fehlt in der Map
	 */
	private Map<Long, String> getMapSchulEmail(final Collection<Long> idsSchueler) {
		final Map<Long, String> result = new HashMap<>();
		for (final DTOSchueler schueler : schuelerRepository.findMapByIds(idsSchueler).values()) {
			if ((schueler.SchulEmail != null) && !schueler.SchulEmail.isBlank()) {
				result.put(schueler.ID, schueler.SchulEmail);
			}
		}
		return result;
	}


	/**
	 * Ordnet die Export-Daten der schulischen Adresse ihres Schülers zu. Der Schlüssel entspricht dem des Versands, sonst bliebe eine
	 * gemeinsame Adresse in anderer Schreibweise unerkannt.
	 *
	 * @param laufbahnplanungen   die Export-Daten der Schüler
	 * @param mapSchulEmail       die schulischen Adressen zu den Schüler-IDs
	 * @param uebersprungen       die Liste, in die Schüler ohne gültige schulische Adresse eingetragen werden
	 *
	 * @return die Export-Daten je Adresse in der Reihenfolge des Exports
	 */
	private static Map<String, List<GostLaufbahnplanungExportV2>> groupBySchulEmail(final List<GostLaufbahnplanungExportV2> laufbahnplanungen,
			final Map<Long, String> mapSchulEmail, final List<String> uebersprungen) {
		final Map<String, List<GostLaufbahnplanungExportV2>> result = new LinkedHashMap<>();
		for (final GostLaufbahnplanungExportV2 daten : laufbahnplanungen) {
			final String adresse = EmailUtils.normalizeAddress(mapSchulEmail.get(daten.schueler.getFirst().id));
			if (!EmailUtils.isValidEmail(adresse) || EmailUtils.isBlockedDomain(adresse)) {
				uebersprungen.add(HINWEIS_OHNE_ADRESSE.formatted(getSchuelerBezeichnung(daten)));
			} else {
				result.computeIfAbsent(EmailUtils.toAsciiDomain(adresse), k -> new ArrayList<>()).add(daten);
			}
		}
		return result;
	}


	/**
	 * Bildet je Adresse mit genau einem Schüler einen Empfänger mit dessen Datei. Schüler mit gemeinsamer Adresse kommen in die Liste der
	 * übersprungenen Schüler.
	 *
	 * @param mapNachAdresse   die Export-Daten je Adresse
	 * @param uebersprungen    die Liste, in die Schüler mit gemeinsamer Adresse eingetragen werden
	 *
	 * @return die Empfänger in der Reihenfolge des Exports
	 */
	private static List<EmailJobRecipient> createRecipients(final Map<String, List<GostLaufbahnplanungExportV2>> mapNachAdresse,
			final List<String> uebersprungen) {
		final List<EmailJobRecipient> result = new ArrayList<>();
		for (final Map.Entry<String, List<GostLaufbahnplanungExportV2>> eintrag : mapNachAdresse.entrySet()) {
			if (eintrag.getValue().size() == 1) {
				result.add(createRecipient(eintrag.getKey(), eintrag.getValue().getFirst()));
			} else {
				eintrag.getValue().forEach(daten -> uebersprungen.add(HINWEIS_GEMEINSAME_ADRESSE.formatted(getSchuelerBezeichnung(daten))));
			}
		}
		return result;
	}


	/**
	 * Bildet einen Empfänger mit der Laufbahnplanungs-Datei eines Schülers als Anhang.
	 *
	 * @param adresse   die Adresse des Empfängers
	 * @param daten     die Export-Daten des Schülers
	 *
	 * @return der Empfänger
	 */
	private static EmailJobRecipient createRecipient(final String adresse, final GostLaufbahnplanungExportV2 daten) {
		final GostLaufbahnplanungExportV2Schueler schueler = daten.schueler.getFirst();
		final String dateiname =
				"Laufbahnplanung_%d_%s_%s_%s_%d.lp".formatted(daten.abiturjahr, daten.jahrgang, schueler.nachname, schueler.vorname, schueler.id);
		try {
			final EmailJobRecipient result = new EmailJobRecipient(adresse);
			result.attachments.add(new EmailJobAttachment(DataEmailSend.cleanFilename(dateiname), JSONMapper.gzipByteArrayFromObject(daten),
					MIMETYPE_LAUFBAHNPLANUNG));
			return result;
		} catch (final CompressionException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim GZIP-Komprimieren der Daten.");
		}
	}


	/**
	 * Erstellt die Antwort für den Fall, dass keiner der Schüler eine E-Mail erhalten kann.
	 *
	 * @param uebersprungen   die Hinweise auf die übersprungenen Schüler
	 *
	 * @return die Antwort ohne Job-ID
	 */
	private static LongIdOperationResponse createResponseWithoutJob(final List<String> uebersprungen) {
		final LongIdOperationResponse result = new LongIdOperationResponse();
		result.success = false;
		result.log.add("Es wurde kein E-Mail-Versand-Job gestartet, da keiner der ausgewählten Schüler eine E-Mail erhalten kann.");
		result.log.addAll(uebersprungen);
		return result;
	}


	/**
	 * Bezeichnet einen Schüler im Log des E-Mail-Versands mit Name und ID, damit die Lehrkraft ihn ohne Nachschlagen findet.
	 *
	 * @param daten   die Export-Daten des Schülers
	 *
	 * @return die Bezeichnung
	 */
	private static String getSchuelerBezeichnung(final GostLaufbahnplanungExportV2 daten) {
		final GostLaufbahnplanungExportV2Schueler schueler = daten.schueler.getFirst();
		return "%s, %s (ID %d)".formatted(schueler.nachname, schueler.vorname, schueler.id);
	}

}
