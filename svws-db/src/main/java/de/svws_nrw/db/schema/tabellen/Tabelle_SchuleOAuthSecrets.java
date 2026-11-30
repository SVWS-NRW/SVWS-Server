package de.svws_nrw.db.schema.tabellen;

import de.svws_nrw.db.converter.current.Boolean01Converter;
import de.svws_nrw.db.converter.current.OAuthServiceDomainConverter;
import de.svws_nrw.db.schema.SchemaDatentypen;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.SchemaTabelle;
import de.svws_nrw.db.schema.SchemaTabelleSpalte;

/**
 * Diese Klasse beinhaltet die Schema-Definition für die Tabelle SchuleOAuthSecrets.
 */
public class Tabelle_SchuleOAuthSecrets extends SchemaTabelle {

	/** Die Definition der Tabellenspalte ID */
	public final SchemaTabelleSpalte col_ID = add("ID", SchemaDatentypen.BIGINT, true)
			.setJavaName("id")
			.setNotNull()
			.setJavaComment("ID des OAuth-Datensatzes");

	/** Die Definition der Tabellenspalte AuthServer */
	public final SchemaTabelleSpalte col_AuthServer = add("AuthServer", SchemaDatentypen.VARCHAR, false).setDatenlaenge(255)
			.setJavaName("authServerUrl")
			.setNotNull()
			.setVeraltet(SchemaRevisionen.REV_91)
			.setJavaComment("Der Authorization Server");

	/** Die Definition der Tabellenspalte ClientID */
	public final SchemaTabelleSpalte col_ClientID = add("ClientID", SchemaDatentypen.TEXT, false)
			.setJavaName("clientId")
			.setNotNull()
			.setJavaComment("Die ID des Clients");

	/** Die Definition der Tabellenspalte ClientSecret */
	public final SchemaTabelleSpalte col_ClientSecret = add("ClientSecret", SchemaDatentypen.TEXT, false)
			.setJavaName("clientSecret")
			.setNotNull()
			.setJavaComment("Das Secret des Clients");

	/** Die Definition der Tabellenspalte TokenType */
	public final SchemaTabelleSpalte col_TokenType = add("TokenType", SchemaDatentypen.VARCHAR, false).setDatenlaenge(255)
			.setJavaName("tokenType")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Der Typ des Tokens");

	/** Die Definition der Tabellenspalte TokenTimestamp */
	public final SchemaTabelleSpalte col_TokenTimestamp = add("TokenTimestamp", SchemaDatentypen.BIGINT, false)
			.setJavaName("tokenTimestamp")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Ankunftzeitpunkt des Tokens als Zeitstempel in Millisekungen");

	/** Die Definition der Tabellenspalte TokenExpiresIn */
	public final SchemaTabelleSpalte col_TokenExpiresIn = add("TokenExpiresIn", SchemaDatentypen.BIGINT, false)
			.setJavaName("tokenExpiresIn")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Lebensdauer des Tokens in Sekunden");

	/** Die Definition der Tabellenspalte TokenScope */
	public final SchemaTabelleSpalte col_TokenScope = add("TokenScope", SchemaDatentypen.VARCHAR, false).setDatenlaenge(255)
			.setJavaName("tokenScope")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Der Gültigkeitsbereich des Tokens");

	/** Die Definition der Tabellenspalte Token */
	public final SchemaTabelleSpalte col_Token = add("Token", SchemaDatentypen.VARCHAR, false).setDatenlaenge(255)
			.setJavaName("token")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Das Token");

	/** Die Definition der Tabellenspalte TLSCert */
	public final SchemaTabelleSpalte col_TLSCert = add("TLSCert", SchemaDatentypen.TEXT, false)
			.setJavaName("tlsCert")
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Das TLS Zertifikat des OAuth2-Servers");

	/** Die Definition der Tabellenspalte TLSCertIsKnown */
	public final SchemaTabelleSpalte col_TLSCertIsKnown = add("TLSCertIsKnown", SchemaDatentypen.INT, false)
			.setJavaName("tlsCertIsKnown")
			.setDefault("0")
			.setConverter(Boolean01Converter.class)
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Gibt an, ob das Zertifikat über den Keystore validiert werden kann.");

	/** Die Definition der Tabellenspalte TLSCertIsTrusted */
	public final SchemaTabelleSpalte col_TLSCertIsTrusted = add("TLSCertIsTrusted", SchemaDatentypen.INT, false)
			.setJavaName("tlsCertIsTrusted")
			.setDefault("0")
			.setConverter(Boolean01Converter.class)
			.setRevision(SchemaRevisionen.REV_32)
			.setJavaComment("Gibt an, ob dem TLS-Zertifikat vertraut werden darf, entweder weil es bekannt ist oder weil der Benutzer zugestimmt hat.");

	/** Die Definition der Tabellenspalte Token */
	public final SchemaTabelleSpalte col_ServerTyp = add("ServiceDomain", SchemaDatentypen.VARCHAR, false).setDatenlaenge(32)
			.setJavaName("serviceDomain")
			.setRevision(SchemaRevisionen.REV_73)
			.setConverter(OAuthServiceDomainConverter.class)
			.setConverterRevision(SchemaRevisionen.REV_73)
			.setJavaComment("Die zugehörige fachliche/technische Service Domäne");

	/** Die Definition der Tabellenspalte Token */
	public final SchemaTabelleSpalte col_Scope = add("RequestedScope", SchemaDatentypen.VARCHAR, false).setDatenlaenge(255)
			.setJavaName("requestedScope")
			.setRevision(SchemaRevisionen.REV_73)
			.setVeraltet(SchemaRevisionen.REV_91)
			.setJavaComment("Das angeforderte Scope");


	/**
	 * Erstellt die Schema-Defintion für die Tabelle SchuleOAuthSecrets.
	 */
	public Tabelle_SchuleOAuthSecrets() {
		super("SchuleOAuthSecrets", SchemaRevisionen.REV_1);
		setMigrate(false);
		setImportExport(true);
		setJavaSubPackage("svws.auth");
		setJavaClassName("DTOSchuleOAuthSecrets");
		setJavaComment("Tabelle für die Credentials bei der OAuth-Authentifizierung durch die Schule");
		setPKAutoIncrement();
	}

}
