package micropolisj.presentation.client.score.online;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Collection;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Signs and checks the files of the online lists: ECDSA on P-256 with SHA-256, in the DER form of
 * the JDK, over the line {@value #FIRST_LINE} and the content. The line keeps the signature of
 * anything else, such as of a request of the checker, from being one of a list.
 */
public final class ListSignature {

  private static final String FIRST_LINE = "micropolis-scores-list";

  private static final String ALGORITHM = "SHA256withECDSA";

  private static final JsonMapper STRICT =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .build();

  private ListSignature() {}

  /**
   * The content with its signature.
   *
   * @throws IllegalArgumentException if the key cannot sign
   */
  public static SignedList sign(String content, PrivateKey key) {
    try {
      Signature signature = Signature.getInstance(ALGORITHM);
      signature.initSign(key);
      signature.update(signedBytes(content));
      return new SignedList(content, Base64.getEncoder().encodeToString(signature.sign()));
    } catch (GeneralSecurityException e) {
      throw new IllegalArgumentException("the key cannot sign", e);
    }
  }

  /**
   * The content of a stored file, only if one of the keys signed it and it names {@code path} as
   * its own. Nothing of the content is read before the signature is right. The caller limits the
   * size of the file, and compares the time of the content with what it already has.
   */
  public static Optional<String> open(byte[] file, String path, Collection<PublicKey> keys) {
    try {
      SignedList list = STRICT.readValue(file, SignedList.class);
      if (list == null || !isSigned(list, keys)) {
        return Optional.empty();
      }
      ListAddress address = STRICT.readValue(list.content(), ListAddress.class);
      return address != null && path.equals(address.path())
          ? Optional.of(list.content())
          : Optional.empty();
    } catch (JacksonException e) {
      return Optional.empty();
    }
  }

  private static boolean isSigned(SignedList list, Collection<PublicKey> keys) {
    return keys.stream().anyMatch(key -> isSignedBy(list, key));
  }

  private static boolean isSignedBy(SignedList list, PublicKey key) {
    try {
      Signature signature = Signature.getInstance(ALGORITHM);
      signature.initVerify(key);
      signature.update(signedBytes(list.content()));
      return signature.verify(Base64.getDecoder().decode(list.signature()));
    } catch (GeneralSecurityException | IllegalArgumentException e) {
      return false;
    }
  }

  private static byte[] signedBytes(String content) {
    return (FIRST_LINE + "\n" + content).getBytes(UTF_8);
  }
}
