package de.svws_nrw.base.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.base.ResourceUtils;

@DisplayName("AESCBC")
class AESCBCTest {

	private static final int IV_LENGTH = 16;
	private static final int BLOCK_LENGTH = 16;
	private static final byte[] PLAINTEXT = "client-secret".getBytes(StandardCharsets.UTF_8);

	/** "client-secret" mit dem Schlüssel 0x00..0x1F und dem IV 16 x 0x10, Format IV + Chiffrat */
	private static final String VECTOR = "EBAQEBAQEBAQEBAQEBAQEEd4d20JD1lROvr1KzgEzQk=";


	private static SecretKey createVectorKey() {
		final byte[] key = new byte[32];
		for (int i = 0; i < key.length; i++) {
			key[i] = (byte) i;
		}
		return AES.getKeyFromByteArray(key);
	}

	private static AESCBC createCipher() throws AESException {
		return new AESCBC(AES.getRandomKey256());
	}

	@Test
	@DisplayName("Schlüssel mit 128 Bit werden weiterhin akzeptiert")
	void constructor_key128Bit_roundtripSucceeds() throws Exception {
		final var aes = new AESCBC(AES.getKeyFromByteArray(new byte[16]));

		assertThat(aes.decrypt(aes.encrypt(PLAINTEXT))).isEqualTo(PLAINTEXT);
	}

	@Test
	@DisplayName("encrypt | IV und Chiffrat unterscheiden sich bei jeder Verschlüsselung")
	void encrypt_sameInputTwice_returnsDifferentResults() throws Exception {
		final var aes = createCipher();

		assertThat(aes.encrypt(PLAINTEXT)).isNotEqualTo(aes.encrypt(PLAINTEXT));
	}

	@Test
	@DisplayName("encrypt | Ergebnis besteht aus 16 Byte IV und auf Blockgröße aufgefülltem Chiffrat")
	void encrypt_input_returnsIvAndPaddedCiphertext() throws Exception {
		final int paddedLength = ((PLAINTEXT.length / BLOCK_LENGTH) + 1) * BLOCK_LENGTH;

		assertThat(createCipher().encrypt(PLAINTEXT)).hasSize(IV_LENGTH + paddedLength);
	}

	@Test
	@DisplayName("encrypt | ein ungültiger Schlüssel führt zu einer AESException")
	void encrypt_invalidKey_throwsAESException() {
		final var aes = new AESCBC(AES.getKeyFromByteArray(new byte[5]));

		assertThatThrownBy(() -> aes.encrypt(PLAINTEXT))
				.isInstanceOf(AESException.class)
				.hasMessage("Fehler beim Verschlüsseln der Daten.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "client-secret", "äöüß € Geheimnis", "" })
	@DisplayName("decrypt | Roundtrip liefert die Eingabe")
	void decrypt_encryptedInput_returnsInput(final String input) throws Exception {
		final var aes = createCipher();
		final byte[] data = input.getBytes(StandardCharsets.UTF_8);

		assertThat(aes.decrypt(aes.encrypt(data))).isEqualTo(data);
	}

	@Test
	@DisplayName("decrypt | der feste Testvektor wird entschlüsselt (Datenformat bleibt kompatibel)")
	void decrypt_knownVector_returnsPlaintext() throws Exception {
		assertThat(new AESCBC(createVectorKey()).decryptBase64(VECTOR)).isEqualTo(PLAINTEXT);
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 15 })
	@DisplayName("decrypt | Eingaben kürzer als der IV werden abgelehnt")
	void decrypt_inputTooShort_throwsAESException(final int length) throws Exception {
		final var aes = createCipher();

		assertThatThrownBy(() -> aes.decrypt(new byte[length]))
				.isInstanceOf(AESException.class)
				.hasMessage("Das übergebene Array ist zu klein für die Daten des Verfahrens.");
	}

	@Test
	@DisplayName("decrypt | ein abgeschnittenes Chiffrat wird erkannt")
	void decrypt_truncatedCiphertext_throwsAESException() throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT);

		assertThatThrownBy(() -> aes.decrypt(Arrays.copyOf(data, data.length - 1)))
				.isInstanceOf(AESException.class)
				.hasMessage("Fehler beim Entschlüsseln der Daten.");
	}

	@Test
	@DisplayName("encryptBase64/decryptBase64 | Roundtrip mit einer JSON-Datei liefert den Dateiinhalt, das Ergebnis ist Base64")
	void decryptBase64_encryptedJsonFile_returnsFileContent() throws Exception {
		final var aes = new AESCBC(AES.getKey256("Streng geheim", "Salz"));
		final byte[] original = Files.readAllBytes(ResourceUtils.getFile("de/svws_nrw/base/crypto/enm.json"));
		final String encrypted = aes.encryptBase64(original);

		assertThat(Base64.getDecoder().decode(encrypted)).isNotEmpty();
		assertThat(aes.decryptBase64(encrypted)).isEqualTo(original);
	}

	@Test
	@DisplayName("decryptBase64 | ungültiges Base64 wird abgelehnt")
	void decryptBase64_invalidBase64_throwsAESException() throws Exception {
		final var aes = createCipher();

		assertThatThrownBy(() -> aes.decryptBase64("%%%kein-base64%%%"))
				.isInstanceOf(AESException.class)
				.hasCauseInstanceOf(IllegalArgumentException.class);
	}

}
