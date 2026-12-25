package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.security.KeyPair;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ListKeysTest {

  private final KeyPair pair = Keys.pair();

  @Test
  void readsThePublicKeyOfAPemFile() {
    String pem = Keys.pem("PUBLIC KEY", pair.getPublic().getEncoded());

    assertThat(ListKeys.publicKey(pem)).isEqualTo(pair.getPublic());
  }

  @Test
  void readsThePrivateKeyOfAPemFile() {
    String pem = Keys.pem("PRIVATE KEY", pair.getPrivate().getEncoded());

    assertThat(ListKeys.privateKey(pem)).isEqualTo(pair.getPrivate());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "secret",
        "-----BEGIN PRIVATE KEY-----\n***\n-----END PRIVATE KEY-----\n",
        "-----BEGIN PRIVATE KEY-----\nAAAA\n-----END PRIVATE KEY-----\n",
        "-----BEGIN EC PRIVATE KEY-----\nAAAA\n-----END EC PRIVATE KEY-----\n"
      })
  void refusesWhatIsNoPrivateKey(String text) {
    assertThatIllegalArgumentException().isThrownBy(() -> ListKeys.privateKey(text));
  }

  @Test
  void refusesAKeyOfAnotherCurve() {
    String pem = Keys.pem("PUBLIC KEY", Keys.pair("secp384r1").getPublic().getEncoded());

    assertThatIllegalArgumentException().isThrownBy(() -> ListKeys.publicKey(pem));
  }
}
