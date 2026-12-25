package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads JSON that somebody else wrote: no unknown member and no other type. A member that must be
 * there is marked with {@code @JsonProperty(required = true)}.
 */
final class StrictJson {

  private static final JsonMapper MAPPER =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
          .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .build();

  private StrictJson() {}

  /**
   * The value of the bytes. The caller limits their number.
   *
   * @throws tools.jackson.core.JacksonException if they are none
   * @throws IllegalArgumentException if they are {@code null}
   */
  static <T> T read(byte[] json, Class<T> type) {
    T value = MAPPER.readValue(json, type);
    checkArgument(value != null, "no %s", type.getSimpleName());
    return value;
  }
}
