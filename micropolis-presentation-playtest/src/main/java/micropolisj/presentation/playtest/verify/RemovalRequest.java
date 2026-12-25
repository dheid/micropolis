package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.hash.Hashing;
import java.security.MessageDigest;
import java.util.regex.Pattern;

/**
 * A request to take a run out of the lists. It is checked here and not only by the server, so that
 * not even a server that was broken into can remove entries.
 *
 * @param secret the deletion key, whose SHA-256 is the key of the entry
 */
record RemovalRequest(
    @JsonProperty(required = true) String id, @JsonProperty(required = true) String secret) {

  /** A request is some hundred bytes. */
  static final int MAX_BYTES = 1024;

  private static final Pattern SECRET = Pattern.compile("[0-9a-f]{64}");

  RemovalRequest {
    checkArgument(SubmissionFolder.ID.matcher(id).matches(), "id");
    checkArgument(SECRET.matcher(secret).matches(), "secret");
  }

  /**
   * The request of the file of an id.
   *
   * @throws tools.jackson.core.JacksonException if the bytes hold none
   * @throws IllegalArgumentException if a field is wrong or names another id
   */
  static RemovalRequest parse(String id, byte[] json) {
    checkArgument(json.length <= MAX_BYTES, "too large");
    RemovalRequest request = StrictJson.read(json, RemovalRequest.class);
    checkArgument(request.id.equals(id), "another id");
    return request;
  }

  /** Whether the secret is the one of the key. */
  boolean fits(String key) {
    String own = Hashing.sha256().hashString(secret, UTF_8).toString();
    return MessageDigest.isEqual(own.getBytes(UTF_8), key.getBytes(UTF_8));
  }
}
