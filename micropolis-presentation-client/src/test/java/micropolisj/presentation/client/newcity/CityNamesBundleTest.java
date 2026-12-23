package micropolisj.presentation.client.newcity;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Every name that the parts in the bundles can make is usable for a city and its file. */
class CityNamesBundleTest {
  /** What Windows, the strictest of the systems, does not allow in the name of a file. */
  private static final String FORBIDDEN_IN_FILES = ".*[\\\\/:*?\"<>|].*";

  /** The longest name that the status bar shows in full on a small window. */
  private static final int LONGEST_NAME = 32;

  @ParameterizedTest
  @ValueSource(strings = {"", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN"})
  void everyNameIsAFileName(String language) throws IOException {
    Properties parts = load(language);

    assertThat(names(parts))
        .noneMatch(name -> name.matches(FORBIDDEN_IN_FILES))
        .allMatch(name -> name.equals(name.strip()) && name.length() <= LONGEST_NAME);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN"})
  void everyLandscapeHasManyDifferentNames(String language) throws IOException {
    Properties parts = load(language);

    assertThat(Landscape.values()).allMatch(land -> names(parts, land).distinct().count() >= 40);
  }

  /** Compounds of these parts would be the names of concentration camps. */
  @ParameterizedTest
  @ValueSource(strings = {"Buchenwald", "Birkenau", "Sachsenhausen", "Ravensbrück", "Sonnenburg"})
  void noGermanNameRecallsTheCamps(String camp) throws IOException {
    assertThat(names(load("_de"))).doesNotContain(camp);
  }

  private static List<String> names(Properties parts) {
    return Arrays.stream(Landscape.values()).flatMap(land -> names(parts, land)).toList();
  }

  private static Stream<String> names(Properties parts, Landscape landscape) {
    String land = landscape.name().toLowerCase(Locale.ROOT);
    return words(parts, land + ".start")
        .flatMap(start ->
            words(parts, land + ".end")
                .map(end -> MessageFormat.format(parts.getProperty("pattern"), start, end)));
  }

  private static Stream<String> words(Properties parts, String key) {
    return Arrays.stream(parts.getProperty(key, "").split(",")).map(String::strip);
  }

  private static Properties load(String language) throws IOException {
    String resource = "/strings/CityNames" + language + ".properties";
    Properties properties = new Properties();
    try (InputStream in =
            checkNotNull(CityNamesBundleTest.class.getResourceAsStream(resource), resource);
        Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    return properties;
  }
}
