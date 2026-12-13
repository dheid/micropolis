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
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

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

  private static final List<String> BUNDLES =
      List.of("CityMessages", "CityStrings", "GuiStrings", "StatusMessages");

  private static final List<String> LANGUAGES =
      List.of("bn", "de", "es", "fr", "hi", "ja", "pt_BR", "sv", "zh_CN");

  private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\d+|<[^>]*>");

  private static Stream<Arguments> translations() {
    return BUNDLES.stream()
        .flatMap(bundle -> LANGUAGES.stream().map(language -> Arguments.of(bundle, language)));
  }

  @ParameterizedTest
  @MethodSource("translations")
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

  @ParameterizedTest
  @MethodSource("translations")
  void keepsPlaceholdersAndMarkup(String bundle, String language) throws IOException {
    Properties english = load(bundle);
    Properties translated = load(bundle + "_" + language);

    List<String> changed =
        translated.stringPropertyNames().stream()
            .filter(key ->
                !placeholders(translated.getProperty(key))
                    .equals(placeholders(english.getProperty(key, ""))))
            .sorted()
            .toList();

    assertThat(changed).as("changed placeholders of %s_%s", bundle, language).isEmpty();
  }

  private static List<String> placeholders(String text) {
    return PLACEHOLDER.matcher(text).results().map(MatchResult::group).sorted().toList();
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
