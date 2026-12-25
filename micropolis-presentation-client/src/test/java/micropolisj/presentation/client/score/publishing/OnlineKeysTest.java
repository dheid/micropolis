package micropolisj.presentation.client.score.publishing;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OnlineKeysTest {

  private static final String KEY = "scores-public.pem";

  private static final String SPARE = "scores-public-spare.pem";

  private static PublicKey generated() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
      generator.initialize(new ECGenParameterSpec("secp256r1"));
      return generator.generateKeyPair().getPublic();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  private static String pem(PublicKey key) {
    String body = Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(key.getEncoded());
    return "-----BEGIN PUBLIC KEY-----\n" + body + "\n-----END PUBLIC KEY-----\n";
  }

  private static List<PublicKey> read(Map<String, String> files) {
    return OnlineKeys.read(name -> {
      String content = files.get(name);
      return content == null ? null : stream(content);
    });
  }

  private static @Nullable InputStream stream(String content) {
    return new ByteArrayInputStream(content.getBytes(US_ASCII));
  }

  @Test
  void readsTheKeyAndTheSpare() {
    PublicKey first = generated();
    PublicKey spare = generated();

    assertThat(read(Map.of(KEY, pem(first), SPARE, pem(spare)))).containsExactly(first, spare);
  }

  @Test
  void readsOneKeyAlone() {
    PublicKey spare = generated();

    assertThat(read(Map.of(SPARE, pem(spare)))).containsExactly(spare);
  }

  @Test
  void hasNoneInAGameBuiltWithoutThem() {
    assertThat(read(Map.of())).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"", "no key", "-----BEGIN PUBLIC KEY-----\nAAAA\n-----END PUBLIC KEY-----"})
  void takesADamagedKeyForAMissingOne(String damaged) {
    PublicKey spare = generated();

    assertThat(read(Map.of(KEY, damaged, SPARE, pem(spare)))).containsExactly(spare);
  }
}
