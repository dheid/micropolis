package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;

/** Loads the texts of the resource bundles in the given languages for the style tests. */
final class BundleTexts {

  private static final List<String> BUNDLES =
      List.of("CityMessages", "CityStrings", "GuiStrings", "StatusMessages");

  /** Keys that name a value of the program, not a text a player reads. */
  private static final Pattern NOT_A_TEXT =
      Pattern.compile(
          ".*\\.(key|shortcut|icon|selected_icon|flat_icon|border|bgcolor)" + "|graph_button\\..*");

  private BundleTexts() {}

  static List<Text> texts(List<String> languages) {
    List<Text> texts = new ArrayList<>();
    BUNDLES.stream()
        .flatMap(bundle -> languages.stream().map(language -> bundle + language))
        .forEach(name -> texts.addAll(textsOf(name)));
    return texts;
  }

  private static List<Text> textsOf(String name) {
    Properties properties = load(name);
    return properties.stringPropertyNames().stream()
        .filter(key -> !NOT_A_TEXT.matcher(key).matches())
        .sorted()
        .map(key -> new Text(name, key, properties.getProperty(key)))
        .toList();
  }

  private static Properties load(String name) {
    Properties properties = new Properties();
    try (InputStream in =
            BundleTexts.class.getResourceAsStream("/strings/" + name + ".properties");
        Reader reader = new InputStreamReader(checkNotNull(in, name), StandardCharsets.UTF_8)) {
      properties.load(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read bundle " + name, e);
    }
    return properties;
  }
}
