package de.svws_nrw.module.reporting.factories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import de.svws_nrw.base.email.EmailJobAttachment;
import de.svws_nrw.base.email.EmailJobRecipient;
import de.svws_nrw.base.email.EmailUtils;
import de.svws_nrw.core.data.SimpleOperationResponse;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.reporting.ReportingEMailEmpfaengerTyp;
import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.module.reporting.builders.ReportBuilderPdf;
import de.svws_nrw.module.reporting.parameter.ReportingParameterTypisiert;
import de.svws_nrw.module.reporting.repositories.ReportingContext;
import de.svws_nrw.module.reporting.types.gost.kursplanung.ReportingGostKursplanungKurs;
import de.svws_nrw.module.reporting.types.lehrer.ReportingLehrer;
import de.svws_nrw.module.reporting.types.lerngruppen.ReportingKlasse;
import de.svws_nrw.module.reporting.types.lerngruppen.ReportingKurs;
import de.svws_nrw.module.reporting.types.person.ReportingPerson;
import de.svws_nrw.module.reporting.types.schueler.ReportingSchueler;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Versendet Report-Ergebnisse in Form von PDF-Dateien per E-Mail an die zugehörigen Personen. Empfänger und PDFs ermittelt das Reporting.
 * Die Prüfung der Adressen und den Versand übernimmt der E-Mail-Versand des Cores.
 */
public final class EmailFactory {

	/** Context mit Parametern, Logger und Daten-Cache zur Report-Generierung. */
	private final ReportingContext reportingContext;

	/**
	 * Erstelle eine neue Instanz von EmailFactory.
	 *
	 * @param reportingContext das Repository für Reporting-Daten
	 */
	public EmailFactory(final ReportingContext reportingContext) {
		this.reportingContext = reportingContext;
	}

	/**
	 * Prüft, ob der Benutzer Berichte per E-Mail versenden darf und kann. Die Prüfung läuft vor der Erzeugung der PDFs, damit ein fehlendes Recht,
	 * fehlerhafte E-Mail-Daten, ein fehlender SMTP-Zugang oder ein voll belegter Versand auffallen, bevor der Server Daten lädt und Dokumente erzeugt.
	 *
	 * @throws ApiOperationException FORBIDDEN ohne das Recht zum Versand im Rahmen des Druckens, BAD_REQUEST bei fehlenden oder zu langen E-Mail-Daten,
	 *                               TOO_MANY_REQUESTS, wenn bereits zu viele Versand-Jobs des Benutzers warten oder laufen, sonst bei fehlender
	 *                               Absenderadresse oder fehlendem SMTP-Zugang
	 */
	public void pruefeVersandMoeglich() throws ApiOperationException {
		if (!reportingContext.benutzer().pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))) {
			throw new ApiOperationException(Status.FORBIDDEN, "### FEHLER: Für den Versand per E-Mail fehlt die Berechtigung '%s'."
					.formatted(BenutzerKompetenz.EMAIL_VERSAND_REPORTING.daten.bezeichnung));
		}
		pruefeParameter();
		final DataEmailSend emailVersand = reportingContext.repositorySchule().emailVersand();
		emailVersand.checkSenderAndSmtpConfig();
		emailVersand.checkFreeJobSlot();
	}

	/**
	 * Startet den E-Mail-Versand als Job im Hintergrund. Enthält die Auswahl keinen Datensatz, startet kein Job.
	 *
	 * @param pdfFactory die PdfFactory, die die zu versendenden PDF-Dokumente bereitstellt
	 *
	 * @return die Response mit der Job-ID (HTTP 202 Accepted) oder bei leerer Auswahl ohne Job (HTTP 200 OK)
	 *
	 * @throws ApiOperationException BAD_REQUEST bei fehlerhaften E-Mail-Daten, TOO_MANY_REQUESTS, wenn bereits zu viele Versand-Jobs des Benutzers
	 *                               warten oder laufen, sonst INTERNAL_SERVER_ERROR
	 */
	public Response sendEmails(final PdfFactory pdfFactory) throws ApiOperationException {
		try {
			reportingContext.logger().logLn(LogLevel.DEBUG, 0, ">>> Beginne den Job für den asynchronen E-Mail-Versand zu starten.");

			final ReportingParameterTypisiert parameter = pruefeParameter();
			reportingContext.logger().logLn(LogLevel.DEBUG, 4, "Parameter wurden geprüft und erfolgreich ermittelt.");

			// Ohne Datensatz gibt es nichts zu versenden. Die Prüfung steht nach der Parameterprüfung, denn eine fehlerhafte Anfrage bleibt eine fehlerhafte
			// Anfrage.
			if (pdfFactory.leereAusgabeZulaessig()) {
				return antwortOhneJob();
			}

			final ReportingEMailEmpfaengerTyp empfaengerTyp = ermittleEmpfaengerTyp();
			reportingContext.logger().logLn(LogLevel.DEBUG, 4, "Empfänger-Typ der E-Mail ermittelt.");

			final Map<Long, List<ReportBuilderPdf>> mapGruppiertePdfs = pdfFactory.getPdfBuildersById();
			reportingContext.logger().logLn(LogLevel.DEBUG, 4, "PDF-Builder in gruppierter Form erhalten.");

			final List<String> listUebersprungen = new ArrayList<>();
			final List<EmailJobRecipient> empfaenger = sammleEmpfaengerUndAnhaenge(parameter, empfaengerTyp, mapGruppiertePdfs, listUebersprungen);
			reportingContext.logger().logLn(LogLevel.DEBUG, 4, "Empfänger und ihre Anhänge wurden zusammengestellt.");

			// Keine E-Mails ohne Anhang: Ein Empfänger ohne PDF erhielte sonst nur den Text.
			final Response response = reportingContext.repositorySchule().emailVersand()
					.send(parameter.eMailDaten().betreff, parameter.eMailDaten().text, empfaenger, listUebersprungen, true);
			reportingContext.logger().logLn(LogLevel.DEBUG, 0, "<<< Job für den asynchronen E-Mail-Versand wurde gestartet.");
			return response;
		} catch (final ApiOperationException aoe) {
			// Validierungs-Statuscodes (z. B. BAD_REQUEST aus pruefeParameter oder dem Versand des Cores) unverändert durchreichen.
			throw aoe;
		} catch (final Exception e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "### FEHLER: Der E-Mail-Versand konnte nicht gestartet werden.");
		}
	}


	/**
	 * Erzeugt die Startantwort für eine Auswahl, die bewusst keinen Datensatz enthält: Es wird kein Job eingereiht, denn ein Job ohne Anhänge sähe erfolgreich
	 * aus, ohne etwas zu versenden. Die Antwort meldet Erfolg ohne Job-ID - die Anfrage ist ordnungsgemäß bearbeitet, und ihr Ergebnis ist, dass es nichts zu
	 * versenden gab. Ein Fehlerstatus wäre falsch, weil eine leere Auswahl eine gewollte Auswahlentscheidung ist.
	 *
	 * @return Die Startantwort ohne Job-ID.
	 */
	private Response antwortOhneJob() {
		final String meldung = "Es wurde kein E-Mail-Versand-Job gestartet, da die Auswahl keinen Datensatz enthält und damit keine Anhänge entstehen.";
		reportingContext.logger().logLn(LogLevel.DEBUG, 0, "<<< " + meldung);

		final SimpleOperationResponse simple = new SimpleOperationResponse();
		simple.success = true;
		simple.log.add(meldung);
		return Response.ok(simple, MediaType.APPLICATION_JSON).build();
	}

	/**
	 * Prüft, ob die notwendigen Parameter und E-Mail-Daten für den E-Mail-Versand vorhanden und korrekt gesetzt sind, und liest diese aus. Sollte eine der
	 * notwendigen Informationen fehlen oder nicht valide sein, wird eine Ausnahme ausgelöst.
	 *
	 * @return Das ReportingParameter-Objekt, das die nötigen Parameter und E-Mail-Daten enthält
	 *
	 * @throws ApiOperationException Fehler werfen, falls die benötigten Parameter oder E-Mail-Daten nicht vorhanden sind, unvollständig oder ungültig sind.
	 */
	private ReportingParameterTypisiert pruefeParameter() throws ApiOperationException {
		if ((this.reportingContext.reportingParameter() == null) || (this.reportingContext.reportingParameter().eMailDaten() == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "### FEHLER: Für den E-Mail-Versand wurden keine E-Mail-Daten übergeben.");
		}
		final ReportingParameterTypisiert parameter = this.reportingContext.reportingParameter();
		DataEmailSend.checkSubjectAndText(parameter.eMailDaten().betreff, parameter.eMailDaten().text);
		return parameter;
	}

	/**
	 * Ermittelt den aktuellen E-Mail-Empfänger-Typ aus den Reporting-Parametern.
	 * Falls kein gültiger Empfängertyp definiert ist, wird eine ApiOperationException ausgelöst.
	 *
	 * @return Der ermittelte Empfänger-Typ vom Typ {@link ReportingEMailEmpfaengerTyp}.
	 *
	 * @throws ApiOperationException Wenn kein gültiger Empfängertyp definiert ist, wird ein Fehler geworfen.
	 */
	private ReportingEMailEmpfaengerTyp ermittleEmpfaengerTyp() throws ApiOperationException {
		final ReportingParameterTypisiert parameter = this.reportingContext.reportingParameter();
		final ReportingEMailEmpfaengerTyp empfaengerTyp = ((parameter == null) || (parameter.eMailDaten() == null))
				? ReportingEMailEmpfaengerTyp.UNDEFINED
				: ReportingEMailEmpfaengerTyp.getByID(parameter.eMailDaten().empfaengerTyp);
		if (empfaengerTyp == ReportingEMailEmpfaengerTyp.UNDEFINED) {
			throw new ApiOperationException(Status.BAD_REQUEST, "### FEHLER: Der angegebene Empfängertyp für den E-Mail-Versand ist nicht bekannt.");
		}
		reportingContext.logger().logLn(LogLevel.DEBUG, 4, "Der E-Mail-Empfänger-Typ wurde ermittelt: %s".formatted(empfaengerTyp.name()));
		return empfaengerTyp;
	}


	/**
	 * Sammelt E-Mail-Empfänger und ihre zugehörigen Anhänge anhand der bereitgestellten Parameter. Diese Methode verarbeitet eine Gruppierung von PDFs und
	 * weist sie den jeweiligen Empfängern zu, um so die vollständigen Daten für den E-Mail-Versand vorzubereiten. Nicht zuordenbare oder ungültige Einträge
	 * werden in einer separaten Liste aufgeführt.
	 *
	 * @param parameter           Die Reporting-Parameter, die unter anderem Informationen zu E-Mail-Daten enthalten.
	 * @param empfaengerTyp       Der Typ der Empfänger, der für die Ermittlung der E-Mail-Adressen benutzt wird.
	 * @param mapGruppiertePdfs   Eine Zuordnung von IDs zu einer Liste von PdfBuilder-Objekten, die die PDFs repräsentieren.
	 * @param listUebersprungen   Die Liste, in der Informationen über übersprungene Datensätze gesammelt werden.
	 *
	 * @return Die Empfänger mit ihren Anhängen. Eine Adresse kann mehrfach vorkommen, der Versand des Cores fasst sie zusammen.
	 *
	 * @throws ApiOperationException Wenn beim Prozessieren der Daten ein Fehler auftritt, wird diese Exception geworfen.
	 */
	private List<EmailJobRecipient> sammleEmpfaengerUndAnhaenge(final ReportingParameterTypisiert parameter,
			final ReportingEMailEmpfaengerTyp empfaengerTyp, final Map<Long, List<ReportBuilderPdf>> mapGruppiertePdfs, final List<String> listUebersprungen)
			throws ApiOperationException {

		final List<EmailJobRecipient> empfaenger = new ArrayList<>();

		for (final Map.Entry<Long, List<ReportBuilderPdf>> entry : mapGruppiertePdfs.entrySet()) {
			zuweisenGruppiertePdf(entry.getKey(), entry.getValue(), parameter, empfaengerTyp, empfaenger, listUebersprungen);
		}

		return empfaenger;
	}

	/**
	 * Verarbeitet einen einzelnen Eintrag aus der PDF-Gruppierung und ordnet ihn den Empfängern zu.
	 *
	 * @param id                         Die ID
	 * @param pdfBuilders                Die Liste der PDF-Builder zur ID
	 * @param parameter                  Die Reporting-Parameter
	 * @param empfaengerTyp              Der Typ der Empfänger
	 * @param empfaenger                 Die Liste, in die die Empfänger mit ihren Anhängen eingetragen werden
	 * @param listUebersprungen          Die Liste übersprungener IDs
	 *
	 * @throws ApiOperationException Wenn beim Generieren der PDFs ein Fehler auftritt
	 */
	private void zuweisenGruppiertePdf(final Long id, final List<ReportBuilderPdf> pdfBuilders, final ReportingParameterTypisiert parameter,
			final ReportingEMailEmpfaengerTyp empfaengerTyp, final List<EmailJobRecipient> empfaenger, final List<String> listUebersprungen)
			throws ApiOperationException {

		if (id == null) {
			return;
		}

		if (id < 0) {
			listUebersprungen.add("- HINWEIS: Es gab PDF-Dateien, die keinem Empfänger zugeordnet werden konnten. Diese werden nicht versendet.");
			return;
		}

		if ((pdfBuilders == null) || pdfBuilders.isEmpty()) {
			listUebersprungen.add("- Für die ID %d konnten keine PDFs gefunden werden und damit kein E-Mail-Versand erfolgen.".formatted(id));
			return;
		}

		final List<ReportingPerson> empfaengerPersonen = ermittleEmpfaengerPersonen(id, empfaengerTyp);
		if (empfaengerPersonen.isEmpty()) {
			listUebersprungen.add("- Für die ID %d konnten keine Empfänger ermittelt werden. Sie wird beim E-Mail-Versand übersprungen.".formatted(id));
			return;
		}

		final List<EmailJobAttachment> attachments = new ArrayList<>();
		for (final ReportBuilderPdf pdfBuilder : pdfBuilders) {
			try {
				// Der Name stammt aus der Dateinamensvorlage und damit aus Daten. Er wird bereinigt statt abgelehnt, weil die Druckausgabe keinen
				// technischen Fehler zeigen soll.
				attachments.add(new EmailJobAttachment(DataEmailSend.cleanFilename(pdfBuilder.getDateinameMitEndung()), pdfBuilder.generate(),
						"application/pdf"));
			} catch (final ApiOperationException e) {
				// Der Builder klassifiziert den Fehler bereits nach seiner Quelle; ohne diesen Zweig macht der Anhangaufbau daraus einen Serverfehler.
				// Protokolliert werden allein Dateiname und ID als Zuordnung zum Empfänger; die Meldung selbst reist mit der Exception.
				reportingContext.logger().logLn(LogLevel.ERROR, 4, "Anhang für die ID %d: %s".formatted(id, pdfBuilder.getDateiname()));
				throw e;
			} catch (final Exception e) {
				// Die Meldung nennt den Dateinamen; allein die fachliche ID zur Zuordnung des Anhangs fehlt ihr und steht in keiner Ursachenkette.
				reportingContext.logger().logLn(LogLevel.ERROR, 4, "Anhang für die ID %d.".formatted(id));
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e,
						"### FEHLER: Die PDF-Datei '%s' konnte nicht erzeugt werden.".formatted(pdfBuilder.getDateiname()));
			}
		}

		for (final ReportingPerson empfaengerPerson : empfaengerPersonen) {
			zuweisenEmailAnhaenge(id, empfaengerPerson, parameter.eMailDaten().istPrivateEmailAlternative, attachments, empfaenger, listUebersprungen);
		}
	}

	/**
	 * Trägt die Person mit ihrer E-Mail-Adresse und den Anhängen als Empfänger ein. Gesperrte Domains und mehrfach vorkommende Adressen behandelt der
	 * Versand des Cores.
	 *
	 * @param id                            die ID
	 * @param empfaengerPerson              das Personen-Objekt für den Empfänger
	 * @param nutzeAlternativPrivateEmail   gibt an, ob von der Person auch die private E-Mail-Adresse genutzt werden kann
	 * @param attachments                   die Anhänge, die der Empfänger-Person zugeordnet werden können
	 * @param empfaenger                    die Liste, in die der Empfänger eingetragen wird
	 * @param listUebersprungen             die Liste, in der Informationen über übersprungene Datensätze gesammelt werden
	 */
	private static void zuweisenEmailAnhaenge(final long id, final ReportingPerson empfaengerPerson, final boolean nutzeAlternativPrivateEmail,
			final List<EmailJobAttachment> attachments, final List<EmailJobRecipient> empfaenger, final List<String> listUebersprungen) {

		final String empfaengerEmail = ermittleEMailAdresseZurPerson(empfaengerPerson, nutzeAlternativPrivateEmail);

		if (empfaengerEmail.isEmpty()) {
			listUebersprungen
					.add("- Für die ID %d konnte keine gültige E-Mail-Adresse des Empfängers ermittelt werden. Sie wird beim E-Mail-Versand übersprungen."
							.formatted(id));
			return;
		}

		final EmailJobRecipient emailEmpfaenger = new EmailJobRecipient(empfaengerEmail);
		emailEmpfaenger.attachments.addAll(attachments);
		empfaenger.add(emailEmpfaenger);
	}

	/**
	 * Ermittelt eine Liste von Empfänger-Personen basierend auf der angegebenen ID und dem spezifizierten Typ.
	 * Die Methode verarbeitet verschiedene Modi und gibt die entsprechenden Daten aus dem Reporting-Context zurück.
	 *
	 * @param id    Die ID, anhand der die zu ermittelnden Personen identifiziert werden
	 * @param typ   Der Typ, der den Typ der zu ermittelnden Empfänger vorgibt.
	 *
	 * @return Eine Liste von ReportingPerson-Objekten, die die ermittelten Empfänger darstellen.
	 */
	private List<ReportingPerson> ermittleEmpfaengerPersonen(final long id, final ReportingEMailEmpfaengerTyp typ) throws ApiOperationException {
		return switch (typ) {
			case SCHUELER -> {
				final ReportingSchueler schueler = reportingContext.repositorySchueler().schueler(id);
				yield (schueler == null) ? new ArrayList<>() : List.of(schueler);
			}
			case LEHRER -> {
				final ReportingLehrer lehrer = reportingContext.repositoryLehrer().lehrer(id);
				yield (lehrer == null) ? new ArrayList<>() : List.of(lehrer);
			}
			case KLASSENLEHRER -> {
				final ReportingKlasse klasse = reportingContext.repositoryLerngruppen().klasse(id);
				if (klasse == null) {
					yield new ArrayList<>();
				}
				final List<ReportingLehrer> lehrer = (klasse.klassenlehrer() == null) ? new ArrayList<>() : klasse.klassenlehrer();
				yield new ArrayList<>(lehrer);
			}
			case KURSLEHRER -> {
				final ReportingKurs kurs = reportingContext.repositoryLerngruppen().kurs(id);
				if (kurs == null) {
					yield new ArrayList<>();
				}
				final List<ReportingLehrer> lehrer = (kurs.kurslehrer() == null) ? new ArrayList<>() : kurs.kurslehrer();
				yield new ArrayList<>(lehrer);
			}
			case GOSTKURSPLANUNG_KURSLEHRER -> {
				final ReportingGostKursplanungKurs kurs = reportingContext.repositoryGostKursplanung().kurs(id);
				if (kurs == null) {
					yield new ArrayList<>();
				}
				final List<ReportingLehrer> lehrer = (kurs.lehrkraefte() == null) ? new ArrayList<>() : kurs.lehrkraefte();
				yield new ArrayList<>(lehrer);
			}
			// UNDEFINED wird vor dem Switch abgewiesen; alle aktuellen Empfängertypen sind einzeln behandelt. Der Zweig sichert künftig
			// ergänzte Enum-Werte ab.
			default -> throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"### FEHLER: Der Empfängertyp für den E-Mail-Versand wird vom Server nicht unterstützt.");
		};
	}


	// ##### Hilfsmethoden #####

	/**
	 * Liefert die E-Mail-Adresse einer angegebenen Person. Falls die Schul-E-Mail-Adresse nicht vorhanden oder ungültig ist, wird die private E-Mail-Adresse
	 * verwendet, sofern diese als Alternative erlaubt ist. Gibt einen leeren String zurück, wenn keine gültige E-Mail-Adresse gefunden wurde.
	 *
	 * @param reportingPerson              Die Person, von der die E-Mail-Adresse abgerufen werden soll.
	 * @param istPrivateEmailAlternative   Gibt an, ob auch die private E-Mail-Adresse der Person berücksichtigt werden soll.
	 *
	 * @return Die gültige E-Mail-Adresse der Person oder ein leerer String, wenn keine gültige E-Mail-Adresse gefunden wurde.
	 */
	private static String ermittleEMailAdresseZurPerson(final ReportingPerson reportingPerson, final boolean istPrivateEmailAlternative) {
		if (reportingPerson == null) {
			return "";
		}

		String eMailAddress = validatedEmailOrEmpty(reportingPerson.emailSchule());

		if (eMailAddress.isBlank() && istPrivateEmailAlternative) {
			eMailAddress = validatedEmailOrEmpty(reportingPerson.emailPrivat());
		}

		return eMailAddress;
	}

	/**
	 * Gibt die Adresse bereinigt zurück, wenn sie nach der Adressprüfung des Cores gültig ist. Die Prüfung läuft schon hier, damit bei einer ungültigen
	 * schulischen Adresse die private Adresse greifen kann.
	 *
	 * @param emailAddress Die zu prüfende E-Mail-Adresse.
	 *
	 * @return Die bereinigte E-Mail-Adresse in Kleinbuchstaben oder ein leerer String, wenn sie ungültig ist.
	 */
	private static String validatedEmailOrEmpty(final String emailAddress) {
		final String address = EmailUtils.normalizeAddress(emailAddress);
		return EmailUtils.isValidEmail(address) ? address : "";
	}

}
