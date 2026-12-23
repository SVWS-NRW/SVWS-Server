<?php

namespace wenom;

/**
 * Ein Fehler bei der Anmeldung über OpenID Connect. Der Fehlercode wird an den Client weitergegeben,
 * die Nachricht nur in das Fehlerprotokoll des Servers geschrieben.
 */
class OidcException extends \RuntimeException {

    // Ein kurzer Fehlercode für den Client, z.B. 'state', 'idp', 'token', 'not_allowed', 'unknown_user'
    public string $errorCode;

    /**
     * Erstellt einen neuen Fehler.
     *
     * @param string $errorCode   der Fehlercode für den Client
     * @param string $message     die Beschreibung für das Fehlerprotokoll
     */
    public function __construct(string $errorCode, string $message) {
        parent::__construct($message);
        $this->errorCode = $errorCode;
    }

}
