package de.svws_nrw.service.crypto.secret;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKey;

import de.svws_nrw.base.crypto.AES;
import de.svws_nrw.base.crypto.AESCBC;
import de.svws_nrw.base.crypto.AESGCM;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("SecretCipher")
class SecretCipherTest {

	private static final String PREFIX = SecretCipher.PREFIX;
	/** Länge des IV bei AES-GCM in Byte */
	private static final int IV_LENGTH = 12;
	/** Länge des Authentifizierungs-Tags bei AES-GCM in Byte */
	private static final int TAG_LENGTH = 16;
	private static final String FEHLER_ENTSCHLUESSELN = "Das Secret konnte nicht entschlüsselt werden. Die Zugangsdaten müssen neu hinterlegt werden.";
	/** Der Verwendungszweck des Secrets */
	private static final String PURPOSE = "Test";
	/** Die Bestandteile des Kontexts, an den das Secret gebunden wird */
	private static final String DOMAIN = "IT_NRW";
	private static final String CLIENT_ID = "client-id";

	private SecretKey key;
	private SecretCipher cut;

	@BeforeEach
	void setUp() throws Exception {
		key = AES.getRandomKey256();
		cut = new SecretCipher(() -> key);
	}

	@ParameterizedTest
	@ValueSource(strings = { "client-secret", "äöüß € Geheimnis", "" })
	@DisplayName("encrypt/decrypt | Roundtrip liefert den Klartext")
	void roundtrip(final String klartext) {
		assertThat(cut.decrypt(cut.encrypt(klartext, PURPOSE, DOMAIN, CLIENT_ID), PURPOSE, DOMAIN, CLIENT_ID)).isEqualTo(klartext);
	}

	@Test
	@DisplayName("encrypt/decrypt | Roundtrip mit langem Secret (4096 Zeichen)")
	void roundtrip_LangesSecret() {
		final String klartext = "x".repeat(4096);

		assertThat(cut.decrypt(cut.encrypt(klartext, PURPOSE, DOMAIN, CLIENT_ID), PURPOSE, DOMAIN, CLIENT_ID)).isEqualTo(klartext);
	}

	@Test
	@DisplayName("encrypt | gleicher Klartext ergibt wegen zufälligem IV unterschiedliche Chiffrate")
	void encrypt_ZufaelligerIV() {
		final String erstes = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);
		final String zweites = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertThat(erstes).isNotEqualTo(zweites).doesNotContain("client-secret");
	}

	@Test
	@DisplayName("encrypt | Ergebnis ist Präfix + Base64 aus 12 Byte IV, Chiffrat und 16 Byte Tag")
	void encrypt_Format() {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertThat(encrypted).startsWith(PREFIX);
		assertThat(decode(encrypted)).hasSize(IV_LENGTH + "client-secret".length() + TAG_LENGTH);
	}

	@Test
	@DisplayName("encrypt | die ersten 12 Byte (IV) unterscheiden sich bei jeder Verschlüsselung")
	void encrypt_IVIsRandom() {
		final byte[] first = Arrays.copyOf(decode(cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID)), IV_LENGTH);
		final byte[] second = Arrays.copyOf(decode(cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID)), IV_LENGTH);

		assertThat(first).isNotEqualTo(second);
	}

	@ParameterizedTest
	@ValueSource(strings = { "client-secret", "abcd", "%%%kein-base64%%%", "gcm1:", "gcm1:%%%kein-base64%%%", "gcm1:AAAA", "GCM1:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA" })
	@DisplayName("decrypt | Klartext-Altdaten bzw. ungültige Eingaben -> 500 mit Hinweis auf Neu-Hinterlegen")
	void decrypt_UngueltigeEingabe_WirftFehler(final String eingabe) {
		assertDecryptionFails(() -> cut.decrypt(eingabe, PURPOSE, DOMAIN, CLIENT_ID));
	}

	@Test
	@DisplayName("decrypt | mit falschem Schlüssel -> 500 mit Hinweis auf Neu-Hinterlegen")
	void decrypt_WrongKey_Throws() throws Exception {
		final SecretKey otherKey = AES.getRandomKey256();
		final SecretCipher otherCipher = new SecretCipher(() -> otherKey);
		final String ciphertext = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertDecryptionFails(() -> otherCipher.decrypt(ciphertext, PURPOSE, DOMAIN, CLIENT_ID));
	}

	@Test
	@DisplayName("decrypt | mit AES-CBC verschlüsselte Altdaten werden abgelehnt, auch mit gleichem Schlüssel")
	void decrypt_LegacyCBC_Throws() throws Exception {
		final String cbc = new AESCBC(key).encryptBase64("client-secret".getBytes(StandardCharsets.UTF_8));

		assertDecryptionFails(() -> cut.decrypt(cbc, PURPOSE, DOMAIN, CLIENT_ID));
		assertDecryptionFails(() -> cut.decrypt(PREFIX + cbc, PURPOSE, DOMAIN, CLIENT_ID));
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, IV_LENGTH, IV_LENGTH + 3, -1 })
	@DisplayName("decrypt | ein verändertes Byte in IV, Chiffrat oder Tag wird erkannt")
	void decrypt_TamperedByte_Throws(final int position) {
		final byte[] data = decode(cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID));
		final int index = (position < 0) ? (data.length - 1) : position;
		data[index] ^= 0x01;

		assertDecryptionFails(() -> cut.decrypt(encode(data), PURPOSE, DOMAIN, CLIENT_ID));
	}

	@Test
	@DisplayName("decrypt | ein abgeschnittenes Chiffrat wird erkannt")
	void decrypt_TruncatedCiphertext_Throws() {
		final byte[] data = decode(cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID));

		assertDecryptionFails(() -> cut.decrypt(encode(Arrays.copyOf(data, data.length - 1)), PURPOSE, DOMAIN, CLIENT_ID));
	}

	@Test
	@DisplayName("decrypt | ein für einen anderen Kontext verschlüsseltes Secret wird abgelehnt")
	void decrypt_OtherContext_Throws() {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertDecryptionFails(() -> cut.decrypt(encrypted, PURPOSE, "WENOM", CLIENT_ID));
		assertDecryptionFails(() -> cut.decrypt(encrypted, PURPOSE, DOMAIN, "andere-client-id"));
		assertDecryptionFails(() -> cut.decrypt(encrypted, "Anderer-Zweck", DOMAIN, CLIENT_ID));
	}

	@Test
	@DisplayName("encrypt | Verwendungszweck, Präfix und Kontext bilden die Associated Data der AES-GCM-Verschlüsselung")
	void encrypt_PurposePrefixAndContextAreAAD() throws Exception {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertThat(new AESGCM(key).decryptBase64(encrypted.substring(PREFIX.length()), PURPOSE, PREFIX, DOMAIN, CLIENT_ID))
				.isEqualTo("client-secret".getBytes(StandardCharsets.UTF_8));
	}

	@ParameterizedTest
	@NullAndEmptySource
	@DisplayName("encrypt/decrypt | ohne Verwendungszweck wird mit IllegalArgumentException abgelehnt")
	void missingPurpose_Throws(final String purpose) {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertThatThrownBy(() -> cut.encrypt("client-secret", purpose, DOMAIN, CLIENT_ID)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> cut.decrypt(encrypted, purpose, DOMAIN, CLIENT_ID)).isInstanceOf(IllegalArgumentException.class);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@DisplayName("encrypt/decrypt | fehlende oder leere Bestandteile des Kontexts werden mit IllegalArgumentException abgelehnt")
	void invalidContext_Throws(final String clientId) {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);

		assertThatThrownBy(() -> cut.encrypt("client-secret", PURPOSE, DOMAIN, clientId)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> cut.decrypt(encrypted, PURPOSE, DOMAIN, clientId)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("encrypt/decrypt | Fehler des SecretKeyProvider werden unverändert durchgereicht")
	void providerFehler_WirdDurchgereicht() {
		final ApiOperationException fehler = new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Keystore kaputt");
		final SecretCipher cipher = new SecretCipher(() -> {
			throw fehler;
		});

		assertThatThrownBy(() -> cipher.encrypt("x", PURPOSE, DOMAIN, CLIENT_ID)).isSameAs(fehler);
		assertThatThrownBy(() -> cipher.decrypt(PREFIX + "x", PURPOSE, DOMAIN, CLIENT_ID)).isSameAs(fehler);
	}

	@Test
	@DisplayName("decrypt | ohne Präfix -> Hinweis auf Neu-Hinterlegen, auch wenn der SecretKeyProvider fehlschlägt")
	void decrypt_WithoutPrefix_ProviderNotCalled() {
		final SecretCipher cipher = new SecretCipher(() -> {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Keystore kaputt");
		});

		assertDecryptionFails(() -> cipher.decrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID));
	}

	@ParameterizedTest
	@ValueSource(ints = { 5, 16 })
	@DisplayName("encrypt/decrypt | ein Schlüssel mit einer anderen Länge als 256 Bit wird mit IllegalArgumentException abgelehnt")
	void keyNot256Bit_Throws(final int lengthBytes) {
		final String encrypted = cut.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID);
		final SecretKey invalidKey = AES.getKeyFromByteArray(new byte[lengthBytes]);
		final SecretCipher cipher = new SecretCipher(() -> invalidKey);

		assertThatThrownBy(() -> cipher.encrypt("client-secret", PURPOSE, DOMAIN, CLIENT_ID)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> cipher.decrypt(encrypted, PURPOSE, DOMAIN, CLIENT_ID)).isInstanceOf(IllegalArgumentException.class);
	}

	private static byte[] decode(final String encrypted) {
		return Base64.getDecoder().decode(encrypted.substring(PREFIX.length()));
	}

	private static String encode(final byte[] data) {
		return PREFIX + Base64.getEncoder().encodeToString(data);
	}

	private static void assertDecryptionFails(final ThrowingCallable call) {
		assertThatThrownBy(call)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage(FEHLER_ENTSCHLUESSELN)
				.extracting("status")
				.isEqualTo(Status.INTERNAL_SERVER_ERROR);
	}
}
