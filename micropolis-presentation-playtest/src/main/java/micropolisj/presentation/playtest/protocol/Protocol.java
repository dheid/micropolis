package micropolisj.presentation.playtest.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.StringUtils;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * The command protocol: JSON Lines in both directions, with camel case member names, ISO 8601
 * dates, errors with the member names of RFC 9457 and kinds of things named like the enum constants
 * of the engine.
 */
public final class Protocol {

  /** Raised with every change that stored commands or agent instructions could notice. */
  public static final int VERSION = 4;

  /** Writes records in member order without absent ones and reads commands strictly. */
  public static final JsonMapper JSON =
      JsonMapper.builder()
          .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
          .changeDefaultPropertyInclusion(
              inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
          .build();

  private static final int MAX_DETAIL_CHARS = 500;

  private Protocol() {}

  /** Keeps error texts from filling the context of the reader. */
  public static String limit(String detail) {
    return StringUtils.abbreviate(detail, "...", MAX_DETAIL_CHARS);
  }
}
