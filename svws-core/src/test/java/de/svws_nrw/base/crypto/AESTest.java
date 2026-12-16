package de.svws_nrw.base.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("AES (Hilfsmethoden)")
class AESTest {

	private static final String FEHLER_EINGABE_ZU_KURZ = "Das übergebene Array ist zu klein für die Daten des Verfahrens.";


	@Nested
	@DisplayName("Schlüssel")
	class KeyTests {

		@Test
		@DisplayName("getKey256 | gleiches Kennwort und gleicher Salt ergeben denselben 256-Bit-Schlüssel")
		void getKey256_samePasswordAndSalt_returnsSameKey() throws Exception {
			final SecretKey first = AES.getKey256("Streng geheim", "Salz");
			final SecretKey second = AES.getKey256("Streng geheim", "Salz");

			assertThat(first.getEncoded()).hasSize(32).isEqualTo(second.getEncoded());
		}

		@Test
		@DisplayName("getKey256 | ein anderer Salt ergibt einen anderen Schlüssel")
		void getKey256_differentSalt_returnsDifferentKey() throws Exception {
			final SecretKey first = AES.getKey256("Streng geheim", "Salz");
			final SecretKey second = AES.getKey256("Streng geheim", "Pfeffer");

			assertThat(first.getEncoded()).isNotEqualTo(second.getEncoded());
		}

		@Test
		@DisplayName("getRandomKey256 | liefert einen 256-Bit-Schlüssel")
		void getRandomKey256_called_returnsKeyWith256Bit() throws Exception {
			assertThat(AES.getRandomKey256().getEncoded()).hasSize(32);
		}

		@Test
		@DisplayName("getKeyFromByteArray | liefert einen AES-Schlüssel mit den übergebenen Bytes")
		void getKeyFromByteArray_bytes_returnsAESKey() {
			final SecretKey key = AES.getKeyFromByteArray(new byte[] { 1, 2, 3 });

			assertThat(key.getAlgorithm()).isEqualTo("AES");
			assertThat(key.getEncoded()).containsExactly(1, 2, 3);
		}

		@ParameterizedTest
		@ValueSource(ints = { 5, 16, 24, 33 })
		@DisplayName("checkKeyLength256 | Schlüssel mit einer anderen Länge als 256 Bit werden abgelehnt")
		void checkKeyLength256_otherLength_throwsIllegalArgumentException(final int lengthBytes) {
			final SecretKey key = AES.getKeyFromByteArray(new byte[lengthBytes]);

			assertThatThrownBy(() -> AES.checkKeyLength256(key))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessage("Der AES-Schlüssel muss eine Länge von 256 Bit haben.");
		}

		@Test
		@DisplayName("checkKeyLength256 | Schlüssel ohne Kodierung werden abgelehnt")
		void checkKeyLength256_withoutEncoding_throwsIllegalArgumentException() {
			final SecretKey key = mock(SecretKey.class);
			when(key.getEncoded()).thenReturn(null);

			assertThatThrownBy(() -> AES.checkKeyLength256(key)).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("checkKeyLength256 | ein 256-Bit-Schlüssel wird akzeptiert")
		void checkKeyLength256_256Bit_doesNotThrow() {
			assertThatCode(() -> AES.checkKeyLength256(AES.getKeyFromByteArray(new byte[32]))).doesNotThrowAnyException();
		}

	}


	@Nested
	@DisplayName("Initialisierungsvektor")
	class IVTests {

		@Test
		@DisplayName("createRandomIV | liefert einen zufälligen IV der angegebenen Länge")
		void createRandomIV_length_returnsRandomBytes() {
			final byte[] first = AES.createRandomIV(12);
			final byte[] second = AES.createRandomIV(12);

			assertThat(first).hasSize(12).isNotEqualTo(second);
		}

		@Test
		@DisplayName("prependIV | stellt den IV dem Chiffrat voran")
		void prependIV_ivAndCiphertext_returnsConcatenation() {
			assertThat(AES.prependIV(new byte[] { 1, 2 }, new byte[] { 3, 4, 5 })).containsExactly(1, 2, 3, 4, 5);
		}

		@Test
		@DisplayName("checkMinLength | kürzere Eingaben werden abgelehnt, die Mindestlänge wird akzeptiert")
		void checkMinLength_shorterInput_throwsAESException() {
			assertThatThrownBy(() -> AES.checkMinLength(new byte[3], 4))
					.isInstanceOf(AESException.class)
					.hasMessage(FEHLER_EINGABE_ZU_KURZ);
			assertThatCode(() -> AES.checkMinLength(new byte[4], 4)).doesNotThrowAnyException();
		}

	}


	@Nested
	@DisplayName("Base64")
	class Base64Tests {

		@Test
		@DisplayName("encodeBase64/decodeBase64 | Roundtrip liefert die Eingabe")
		void decodeBase64_encoded_returnsInput() throws Exception {
			final byte[] data = { 0, 1, 2, (byte) 0xFF };

			assertThat(AES.decodeBase64(AES.encodeBase64(data))).isEqualTo(data);
			assertThat(AES.encodeBase64(data)).isEqualTo(Base64.getEncoder().encodeToString(data));
		}

		@Test
		@DisplayName("decodeBase64 | ungültiges Base64 wird als AESException abgelehnt")
		void decodeBase64_invalid_throwsAESException() {
			assertThatThrownBy(() -> AES.decodeBase64("%%%kein-base64%%%"))
					.isInstanceOf(AESException.class)
					.hasMessage("Fehler beim Dekodieren des Base64-Inputs zu einem byte[]")
					.hasCauseInstanceOf(IllegalArgumentException.class);
		}

	}

}
