package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Only a text with placeholders is a MessageFormat pattern, where an apostrophe has to be doubled;
 * in every other text it is written once.
 */
class BundleApostropheTest {
  private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\d");

  private static final Pattern LONE_APOSTROPHE = Pattern.compile("(?<!')(?:'')*'(?!')");

  @ParameterizedTest
  @ValueSource(strings = {"", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN"})
  void doublesApostrophesExactlyInPatterns(String suffix) throws IOException {
    Properties texts = load("/strings/GuiStrings" + suffix + ".properties");

    List<String> wrong =
        texts.stringPropertyNames().stream()
            .filter(key -> isWrong(texts.getProperty(key)))
            .sorted()
            .toList();

    assertThat(wrong).isEmpty();
  }

  private static boolean isWrong(String text) {
    return PLACEHOLDER.matcher(text).find()
        ? LONE_APOSTROPHE.matcher(text).find()
        : text.contains("''");
  }

  private static Properties load(String resource) throws IOException {
    Properties properties = new Properties();
    try (InputStream in =
            checkNotNull(BundleApostropheTest.class.getResourceAsStream(resource), resource);
        Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    return properties;
  }
}
