package micropolisj.gui.text;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every offered language is complete: no text falls back to English. */
class BundleCompletenessTest {

  /**
   * Settings that live in the bundles but are not texts: shortcuts, colors of the tool cursor and
   * image names.
   */
  private static final Pattern NOT_A_TEXT =
      Pattern.compile(
          ".*\\.(key|shortcut|icon|selected_icon|border|bgcolor)"
              + "|(graph_button|legend_image)\\..*");

  /** The product name and patterns without words, which every language can inherit. */
  private static final Set<String> NEEDS_NO_TRANSLATION =
      Set.of(
          "PRODUCT", "main.caption_unnamed_city", "main.caption_named_city", "citytime", "funds");

  @ParameterizedTest
  @CsvSource({
    "CityMessages, de",
    "CityMessages, fr",
    "CityMessages, ja",
    "CityMessages, sv",
    "CityStrings, de",
    "CityStrings, fr",
    "CityStrings, ja",
    "CityStrings, sv",
    "GuiStrings, de",
    "GuiStrings, fr",
    "GuiStrings, ja",
    "GuiStrings, sv",
    "StatusMessages, de",
    "StatusMessages, fr",
    "StatusMessages, ja",
    "StatusMessages, sv"
  })
  void translatesEveryText(String bundle, String language) throws IOException {
    Properties english = load(bundle);
    Properties translated = load(bundle + "_" + language);

    List<String> missing =
        english.stringPropertyNames().stream()
            .filter(key -> !english.getProperty(key).isBlank())
            .filter(key -> !NOT_A_TEXT.matcher(key).matches())
            .filter(key -> !NEEDS_NO_TRANSLATION.contains(key))
            .filter(key -> translated.getProperty(key, "").isBlank())
            .sorted()
            .toList();

    assertThat(missing).as("untranslated keys of %s_%s", bundle, language).isEmpty();
  }

  private static Properties load(String name) throws IOException {
    String resource = "/strings/" + name + ".properties";
    Properties properties = new Properties();
    try (InputStream in =
            checkNotNull(BundleCompletenessTest.class.getResourceAsStream(resource), resource);
        Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    return properties;
  }
}
