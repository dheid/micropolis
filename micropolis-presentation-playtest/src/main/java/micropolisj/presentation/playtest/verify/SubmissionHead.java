package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * What a submission of every version of the game says, so that one of a newer game, which may hold
 * more or other values than this program knows, can be told from a damaged one.
 *
 * @param game the version of the game of the run
 * @param key what a request for removal must fit
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record SubmissionHead(@JsonProperty(required = true) String game, @Nullable String key) {

  private static final Pattern VERSION =
      Pattern.compile("(?:(?:0|[1-9][0-9]{0,3})\\.){2}(?:0|[1-9][0-9]{0,3})");

  private static final Pattern KEY = Pattern.compile("[0-9a-f]{64}");

  SubmissionHead {
    checkArgument(VERSION.matcher(game).matches(), "game");
    checkArgument(key == null || KEY.matcher(key).matches(), "key");
  }

  /**
   * The head of the bytes.
   *
   * @throws tools.jackson.core.JacksonException if they hold none
   * @throws IllegalArgumentException if a field is wrong
   */
  static SubmissionHead parse(byte[] json) {
    checkArgument(json.length <= SubmittedRun.MAX_BYTES, "too large");
    return StrictJson.read(json, SubmissionHead.class);
  }
}
