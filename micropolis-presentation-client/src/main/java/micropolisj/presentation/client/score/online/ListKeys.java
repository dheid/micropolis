package micropolisj.presentation.client.score.online;

import static com.google.common.base.Preconditions.checkArgument;
import static java.nio.charset.StandardCharsets.US_ASCII;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.ECKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the keys of the lists from PEM text, as OpenSSL writes it. A key is an EC key on the curve
 * P-256; no message repeats any of the text, which may be a private key.
 */
public final class ListKeys {

  private static final int CURVE_BITS = 256;

  private ListKeys() {}

  /**
   * The key of a {@code PUBLIC KEY} block.
   *
   * @throws IllegalArgumentException if the text is none
   */
  public static PublicKey publicKey(String pem) {
    byte[] encoded = decoded(pem, "PUBLIC KEY");
    try {
      return checked(factory().generatePublic(new X509EncodedKeySpec(encoded)));
    } catch (GeneralSecurityException e) {
      throw new IllegalArgumentException("not a public EC key", e);
    }
  }

  /**
   * The key of a {@code PRIVATE KEY} block (PKCS#8).
   *
   * @throws IllegalArgumentException if the text is none
   */
  public static PrivateKey privateKey(String pem) {
    byte[] encoded = decoded(pem, "PRIVATE KEY");
    try {
      return checked(factory().generatePrivate(new PKCS8EncodedKeySpec(encoded)));
    } catch (GeneralSecurityException e) {
      throw new IllegalArgumentException("not a private EC key in PKCS#8", e);
    }
  }

  private static KeyFactory factory() throws GeneralSecurityException {
    return KeyFactory.getInstance("EC");
  }

  private static <K> K checked(K key) {
    checkArgument(
        key instanceof ECKey ec
            && ec.getParams().getCurve().getField().getFieldSize() == CURVE_BITS,
        "not a key on P-256");
    return key;
  }

  private static byte[] decoded(String pem, String label) {
    Matcher block =
        Pattern.compile("\\A-----BEGIN " + label + "-----([^-]*)-----END " + label + "-----\\s*\\z")
            .matcher(new String(pem.getBytes(US_ASCII), US_ASCII));
    checkArgument(block.matches(), "no PEM block %s", label);
    return Base64.getMimeDecoder().decode(block.group(1));
  }
}
