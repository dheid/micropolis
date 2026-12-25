package micropolisj.presentation.client.score.online;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ListSignatureTest {

  private static final String PATH = "after-10-years/none/modern/medium/all/everyone/summary.json";

  private static final String CONTENT = "{\"path\":\"" + PATH + "\",\"count\":1}";

  private static final KeyPair SIGNER = Keys.pair();

  private static final KeyPair SPARE = Keys.pair();

  private static final List<PublicKey> BOTH = List.of(SIGNER.getPublic(), SPARE.getPublic());

  private static byte[] file(SignedList list) {
    return JsonMapper.shared().writeValueAsBytes(list);
  }

  private static byte[] signed(String content) {
    return file(ListSignature.sign(content, SIGNER.getPrivate()));
  }

  @Test
  void opensAListOfItsPath() {
    assertThat(ListSignature.open(signed(CONTENT), PATH, BOTH)).contains(CONTENT);
  }

  @Test
  void opensAListThatTheSpareKeySigned() {
    byte[] file = file(ListSignature.sign(CONTENT, SPARE.getPrivate()));

    assertThat(ListSignature.open(file, PATH, BOTH)).contains(CONTENT);
  }

  @Test
  void noticesAChangedCharacter() {
    SignedList list = ListSignature.sign(CONTENT, SIGNER.getPrivate());
    SignedList changed = new SignedList(CONTENT.replace(":1}", ":2}"), list.signature());

    assertThat(ListSignature.open(file(changed), PATH, BOTH)).isEmpty();
  }

  @Test
  void noticesAFileOfAnotherPath() {
    assertThat(ListSignature.open(signed(CONTENT), PATH.replace("all", "2027-q1"), BOTH)).isEmpty();
  }

  @Test
  void noticesASignatureOfAnotherKey() {
    byte[] file = file(ListSignature.sign(CONTENT, Keys.pair().getPrivate()));

    assertThat(ListSignature.open(file, PATH, BOTH)).isEmpty();
  }

  @Test
  void signsTheLineOfTheListsAndTheContent() throws GeneralSecurityException {
    SignedList list = ListSignature.sign(CONTENT, SIGNER.getPrivate());
    String text = "micropolis-scores-list\n" + CONTENT;

    assertThat(Keys.isSignatureOf(SIGNER.getPublic(), text, list.signature())).isTrue();
  }

  @Test
  void refusesTheSignatureOfARequest() throws GeneralSecurityException {
    String request = "micropolis-scores-request\nPOST\nstore.php\n1\nab";
    Signature signature = Signature.getInstance("SHA256withECDSA");
    signature.initSign(SIGNER.getPrivate());
    signature.update(request.getBytes(UTF_8));
    String forged = Base64.getEncoder().encodeToString(signature.sign());

    assertThat(ListSignature.open(file(new SignedList(request, forged)), PATH, BOTH)).isEmpty();
  }
}
