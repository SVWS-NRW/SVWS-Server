package de.svws_nrw.oauth;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import de.svws_nrw.oauth.config.OAuthResourceType;

public interface OAuthHttpClient {

	/**
	 * Sendet einen HTTP-Request an einen OAuth-gesicherten Endpunkt.
	 *
	 * <p>Das aktive Schema wird automatisch ueber den {@link SchemaService} aufgeloest.
	 * Der Bearer-Token wird transparent gesetzt. Bei HTTP 401 wird der gecachte Token
	 * einmalig invalidiert und der Request wiederholt. Der Scope fuer den Token-Request
	 * ergibt sich aus der Konfiguration des Resource Servers zum {@code resourceType}.
	 * Setzt der Request keinen eigenen Timeout, gilt ein Default-Request-Timeout. Eine
	 * Zeitüberschreitung wird als ApiOperationException mit Status 504 gemeldet.
	 *
	 * @param <T>          Typ des Response-Body
	 * @param baseRequest  der fachliche Request ohne Authorization-Header
	 * @param resourceType die Art des Resource Servers, an den der Request gerichtet ist
	 * @param bodyHandler  JDK-BodyHandler fuer den Response-Typ
	 * @return die HTTP-Response des Endpunkts
	 */
	<T> HttpResponse<T> send(HttpRequest baseRequest, OAuthResourceType resourceType, HttpResponse.BodyHandler<T> bodyHandler);

	/**
	 * Wie {@link #send(HttpRequest, OAuthResourceType, HttpResponse.BodyHandler)},
	 * deserialisiert den Response-Body jedoch direkt nach {@code T} via Jackson.
	 *
	 * @param <T>          Zieltyp der Jackson-Deserialisierung
	 * @param baseRequest  der fachliche Request ohne Authorization-Header
	 * @param resourceType die Art des Resource Servers, an den der Request gerichtet ist
	 * @param type         Zieltyp der Jackson-Deserialisierung
	 * @return die HTTP-Response mit deserialisiertem Body
	 */
	<T> HttpResponse<T> send(HttpRequest baseRequest, OAuthResourceType resourceType, Class<T> type);
}
