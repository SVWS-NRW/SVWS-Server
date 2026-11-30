import type { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";
import { ModelProxy } from "@ui/model/ModelProxy";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

/**
 * Der ModelProxy für das Core-DTO OAuthCredentials, z. B. für das Anlegen einer Serververbindung.
 */
export class SerververbindungenModelProxy extends ModelProxy<OAuthCredentials> {

	/**
	 * Erstellt einen ModelProxy für das Core-DTO OAuthCredentials.
	 *
	 * @param data   ein Lambda für den Zugriff auf die "Original"-Daten
	 */
	constructor(data: () => OAuthCredentials) {
		super({ data });
		this.addValidators();
		this.validate();
	}

	private addValidators() {
		// Client-ID
		this.addValidator(new ValidatorStringMatchesPattern(() => this.proxy.clientId, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "clientId");

		// Client-Secret
		this.addValidator(new ValidatorStringMatchesPattern(() => this.proxy.clientSecret, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "clientSecret");
	}

}
