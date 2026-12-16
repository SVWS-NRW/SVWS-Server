package de.svws_nrw.base.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.stream.Stream;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("AESGCM")
class AESGCMTest {

	private static final int IV_LENGTH = 12;
	private static final int TAG_LENGTH = 16;
	private static final byte[] PLAINTEXT = "client-secret".getBytes(StandardCharsets.UTF_8);
	private static final String PURPOSE = "Test";
	private static final String CONTEXT = "kontext";
	private static final String FEHLER_PURPOSE = "Für AES-GCM muss ein Verwendungszweck angegeben werden.";
	private static final String FEHLER_AAD = "Die Associated Data (AAD) für AES-GCM dürfen keine fehlenden oder leeren Bestandteile enthalten.";

	/**
	 * "client-secret" mit dem Schlüssel 0x00..0x1F, dem IV 12 x 0x20 und der AAD aus Verwendungszweck "Test" und
	 * Bestandteil "kontext" (je 4 Byte Länge big-endian + UTF-8), Format IV + Chiffrat + Tag
	 */
	private static final String VECTOR = "ICAgICAgICAgICAggKfBp7qeNVxUlBrnTYlJte1dwo8/pQxbABRXBpI=";


	private static SecretKey createVectorKey() {
		final byte[] key = new byte[32];
		for (int i = 0; i < key.length; i++) {
			key[i] = (byte) i;
		}
		return AES.getKeyFromByteArray(key);
	}

	private static AESGCM createCipher() throws AESException {
		return new AESGCM(AES.getRandomKey256());
	}

	@ParameterizedTest
	@ValueSource(ints = { 5, 16, 24, 33 })
	@DisplayName("Konstruktor | Schlüssel mit einer anderen Länge als 256 Bit werden abgelehnt")
	void constructor_keyNot256Bit_throwsIllegalArgumentException(final int lengthBytes) {
		final SecretKey invalid = AES.getKeyFromByteArray(new byte[lengthBytes]);

		assertThatThrownBy(() -> new AESGCM(invalid))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Der AES-Schlüssel muss eine Länge von 256 Bit haben.");
	}

	@Test
	@DisplayName("encrypt | IV und Chiffrat unterscheiden sich bei jeder Verschlüsselung")
	void encrypt_sameInputTwice_returnsDifferentResults() throws Exception {
		final var aes = createCipher();

		assertThat(aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT)).isNotEqualTo(aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT));
	}

	@Test
	@DisplayName("encrypt | Ergebnis besteht aus 12 Byte IV, Chiffrat und 16 Byte Tag")
	void encrypt_input_returnsIvCiphertextAndTag() throws Exception {
		assertThat(createCipher().encrypt(PLAINTEXT, PURPOSE, CONTEXT)).hasSize(IV_LENGTH + PLAINTEXT.length + TAG_LENGTH);
	}

	@Test
	@DisplayName("encrypt | ein beim Verschlüsseln ungültiger Schlüssel führt zu einer AESException")
	void encrypt_keyInvalidAtEncryption_throwsAESException() {
		final SecretKey key = mock(SecretKey.class);
		when(key.getAlgorithm()).thenReturn("AES");
		when(key.getFormat()).thenReturn("RAW");
		when(key.getEncoded()).thenReturn(new byte[32], new byte[5]);
		final var aes = new AESGCM(key);

		assertThatThrownBy(() -> aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT))
				.isInstanceOf(AESException.class)
				.hasMessage("Fehler beim Verschlüsseln der Daten.")
				.hasCauseInstanceOf(GeneralSecurityException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "client-secret", "äöüß € Geheimnis", "" })
	@DisplayName("decrypt | Roundtrip liefert die Eingabe")
	void decrypt_encryptedInput_returnsInput(final String input) throws Exception {
		final var aes = createCipher();
		final byte[] data = input.getBytes(StandardCharsets.UTF_8);

		assertThat(aes.decrypt(aes.encrypt(data, PURPOSE, CONTEXT), PURPOSE, CONTEXT)).isEqualTo(data);
	}

	@Test
	@DisplayName("decrypt | der feste Testvektor wird entschlüsselt (Datenformat bleibt kompatibel)")
	void decrypt_knownVector_returnsPlaintext() throws Exception {
		assertThat(new AESGCM(createVectorKey()).decryptBase64(VECTOR, PURPOSE, CONTEXT)).isEqualTo(PLAINTEXT);
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 27 })
	@DisplayName("decrypt | Eingaben kürzer als IV und Tag werden abgelehnt")
	void decrypt_inputTooShort_throwsAESException(final int length) throws Exception {
		final var aes = createCipher();

		assertThatThrownBy(() -> aes.decrypt(new byte[length], PURPOSE, CONTEXT))
				.isInstanceOf(AESException.class)
				.hasMessage("Das übergebene Array ist zu klein für die Daten des Verfahrens.");
	}

	@Test
	@DisplayName("decrypt | ein abgeschnittenes Chiffrat wird erkannt")
	void decrypt_truncatedCiphertext_throwsAESException() throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> aes.decrypt(Arrays.copyOf(data, data.length - 1), PURPOSE, CONTEXT))
				.isInstanceOf(AESException.class)
				.hasMessage("Fehler beim Entschlüsseln der Daten.");
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, IV_LENGTH, IV_LENGTH + 3, -1 })
	@DisplayName("decrypt | ein verändertes Byte in IV, Chiffrat oder Tag wird erkannt")
	void decrypt_tamperedByte_throwsAESException(final int position) throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);
		data[(position < 0) ? (data.length - 1) : position] ^= 0x01;

		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE, CONTEXT)).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("decrypt | mit falschem Schlüssel wird ein Fehler geworfen")
	void decrypt_wrongKey_throwsAESException() throws Exception {
		final byte[] data = createCipher().encrypt(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> createCipher().decrypt(data, PURPOSE, CONTEXT)).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("decrypt | mit AES-CBC verschlüsselte Daten werden abgelehnt, auch mit gleichem Schlüssel")
	void decrypt_cbcEncryptedData_throwsAESException() throws Exception {
		final SecretKey key = AES.getRandomKey256();
		final byte[] cbc = new AESCBC(key).encrypt(PLAINTEXT);

		assertThatThrownBy(() -> new AESGCM(key).decrypt(cbc, PURPOSE, CONTEXT)).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("decrypt | mit anderen Bestandteilen der Associated Data wird ein Fehler geworfen, auch mit gleichem Schlüssel")
	void decrypt_otherAAD_throwsAESException() throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE, "anderer-kontext"))
				.isInstanceOf(AESException.class)
				.hasMessage("Fehler beim Entschlüsseln der Daten.");
		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE)).isInstanceOf(AESException.class);
		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE, CONTEXT, "zusatz")).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("decrypt | mit anderem Verwendungszweck wird ein Fehler geworfen, auch mit gleichem Schlüssel")
	void decrypt_otherPurpose_throwsAESException() throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> aes.decrypt(data, "Anderer-Zweck", CONTEXT)).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("decrypt | der Testvektor lässt sich ohne die passenden Associated Data nicht entschlüsseln")
	void decrypt_knownVectorOtherAAD_throwsAESException() {
		final var aes = new AESGCM(createVectorKey());

		assertThatThrownBy(() -> aes.decryptBase64(VECTOR, PURPOSE, "Kontext")).isInstanceOf(AESException.class);
		assertThatThrownBy(() -> aes.decryptBase64(VECTOR, "test", CONTEXT)).isInstanceOf(AESException.class);
	}

	static Stream<Arguments> sameConcatenation() {
		return Stream.of(
				Arguments.of(new String[] { "a:b", "c" }, new String[] { "a", "b:c" }),
				Arguments.of(new String[] { "ab" }, new String[] { "a", "b" }),
				Arguments.of(new String[] { "IT_NRW", "client:id" }, new String[] { "IT_NRW:client", "id" }));
	}

	@ParameterizedTest
	@MethodSource("sameConcatenation")
	@DisplayName("decrypt | Bestandteile mit gleicher Verkettung, aber anderer Aufteilung ergeben andere Associated Data")
	void decrypt_otherSplitOfAAD_throwsAESException(final String[] split, final String[] otherSplit) throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, split);

		assertThat(aes.decrypt(data, PURPOSE, split)).isEqualTo(PLAINTEXT);
		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE, otherSplit)).isInstanceOf(AESException.class);
	}

	@Test
	@DisplayName("encrypt/decrypt | ein Verwendungszweck ohne weitere Bestandteile ist zulässig")
	void decrypt_purposeOnly_returnsInput() throws Exception {
		final var aes = createCipher();

		assertThat(aes.decrypt(aes.encrypt(PLAINTEXT, PURPOSE), PURPOSE)).isEqualTo(PLAINTEXT);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@DisplayName("encrypt/decrypt | ohne oder mit leerem Verwendungszweck wird mit IllegalArgumentException abgelehnt")
	void encryptDecrypt_missingPurpose_throwsIllegalArgumentException(final String purpose) throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);
		final String base64 = aes.encryptBase64(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> aes.encrypt(PLAINTEXT, purpose, CONTEXT)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_PURPOSE);
		assertThatThrownBy(() -> aes.decrypt(data, purpose, CONTEXT)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_PURPOSE);
		assertThatThrownBy(() -> aes.encryptBase64(PLAINTEXT, purpose, CONTEXT)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_PURPOSE);
		assertThatThrownBy(() -> aes.decryptBase64(base64, purpose, CONTEXT)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_PURPOSE);
	}

	static Stream<Arguments> invalidAAD() {
		return Stream.of(
				Arguments.of((Object) null),
				Arguments.of((Object) new String[] { null }),
				Arguments.of((Object) new String[] { "" }),
				Arguments.of((Object) new String[] { CONTEXT, null }),
				Arguments.of((Object) new String[] { CONTEXT, "" }));
	}

	@ParameterizedTest
	@MethodSource("invalidAAD")
	@DisplayName("encrypt/decrypt | fehlende oder leere Bestandteile der Associated Data werden mit IllegalArgumentException abgelehnt")
	void encryptDecrypt_invalidAAD_throwsIllegalArgumentException(final String[] aad) throws Exception {
		final var aes = createCipher();
		final byte[] data = aes.encrypt(PLAINTEXT, PURPOSE, CONTEXT);
		final String base64 = aes.encryptBase64(PLAINTEXT, PURPOSE, CONTEXT);

		assertThatThrownBy(() -> aes.encrypt(PLAINTEXT, PURPOSE, aad)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_AAD);
		assertThatThrownBy(() -> aes.decrypt(data, PURPOSE, aad)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_AAD);
		assertThatThrownBy(() -> aes.encryptBase64(PLAINTEXT, PURPOSE, aad)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_AAD);
		assertThatThrownBy(() -> aes.decryptBase64(base64, PURPOSE, aad)).isInstanceOf(IllegalArgumentException.class).hasMessage(FEHLER_AAD);
	}

	@Test
	@DisplayName("encryptBase64/decryptBase64 | Roundtrip liefert die Eingabe, ungültiges Base64 wird abgelehnt")
	void decryptBase64_encryptedInput_returnsInput() throws Exception {
		final var aes = createCipher();

		assertThat(aes.decryptBase64(aes.encryptBase64(PLAINTEXT, PURPOSE, CONTEXT), PURPOSE, CONTEXT)).isEqualTo(PLAINTEXT);
		assertThatThrownBy(() -> aes.decryptBase64("%%%kein-base64%%%", PURPOSE, CONTEXT))
				.isInstanceOf(AESException.class)
				.hasCauseInstanceOf(IllegalArgumentException.class);
	}

}
