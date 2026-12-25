package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.client.score.ScoreBoard;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * What a player says about a submitted run.
 *
 * @param board the list the result is for, written as in the score file of the game
 * @param value the points or weeks; only compared with the replay, never taken
 */
record Submission(
    @JsonProperty(required = true) ScoreBoard board, @JsonProperty(required = true) int value) {

  /** A submission is a few hundred bytes. */
  static final int MAX_BYTES = 4096;

  private static final JsonMapper STRICT =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
          .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .build();

  Submission {
    checkNotNull(board);
  }

  /**
   * The submission of the bytes.
   *
   * @throws tools.jackson.core.JacksonException if they are none
   */
  static Submission parse(byte[] json) {
    return checkNotNull(STRICT.readValue(json, Submission.class), "no submission");
  }
}
