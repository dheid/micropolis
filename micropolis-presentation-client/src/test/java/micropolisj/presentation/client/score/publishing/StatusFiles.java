package micropolisj.presentation.client.score.publishing;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import micropolisj.presentation.client.score.online.ListSignature;
import tools.jackson.databind.json.JsonMapper;

/** Signed status files for the tests. */
final class StatusFiles {

  static final String PATH = "status/" + Samples.ID + ".json";

  private StatusFiles() {}

  static KeyPair pair() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
      generator.initialize(new ECGenParameterSpec("secp256r1"));
      return generator.generateKeyPair();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  /** The file as the server holds it. */
  static byte[] signed(String path, String rest, KeyPair signer) {
    String content =
        "{\"path\":\"" + path + "\",\"updated\":\"2027-01-05T12:00:00Z\"," + rest + "}";
    return JsonMapper.shared()
        .writeValueAsString(ListSignature.sign(content, signer.getPrivate()))
        .getBytes(UTF_8);
  }
}
