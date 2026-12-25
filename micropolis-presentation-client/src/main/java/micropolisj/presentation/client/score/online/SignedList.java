package micropolisj.presentation.client.score.online;

import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A file of the online lists as it is stored.
 *
 * @param content the JSON of the list, as text, so that the signature is over exactly these bytes
 * @param signature the signature of {@link ListSignature}, as Base64
 */
public record SignedList(
    @JsonProperty(required = true) String content,
    @JsonProperty(required = true) String signature) {

  /** Refuses a file without one of both. */
  public SignedList {
    checkNotNull(content);
    checkNotNull(signature);
  }
}
