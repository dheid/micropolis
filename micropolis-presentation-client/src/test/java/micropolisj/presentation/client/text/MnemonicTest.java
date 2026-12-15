package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** No two entries of one menu or dialog share a mnemonic, in any offered language. */
class MnemonicTest {

  private static final String SUFFIX = ".key";

  @ParameterizedTest
  @ValueSource(strings = {"", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN"})
  void areUniqueWithinEachMenuAndDialog(String suffix) throws IOException {
    Properties english = load("GuiStrings");
    Properties translated = load("GuiStrings" + suffix);

    // a language without a letter of its own inherits the English one
    Map<String, List<String>> keysByMnemonic =
        english.stringPropertyNames().stream()
            .filter(key -> key.endsWith(SUFFIX))
            .sorted()
            .collect(
                Collectors.groupingBy(key ->
                    menuOf(key) + " " + translated.getProperty(key, english.getProperty(key))));

    assertThat(keysByMnemonic.values()).allSatisfy(keys -> assertThat(keys).hasSize(1));
  }

  /** The menu or dialog of an entry: its name without the last part. */
  private static String menuOf(String key) {
    String entry = key.substring(0, key.length() - SUFFIX.length());
    return entry.substring(0, Math.max(entry.lastIndexOf('.'), 0));
  }

  private static Properties load(String name) throws IOException {
    String resource = "/strings/" + name + ".properties";
    Properties properties = new Properties();
    try (InputStream in = checkNotNull(MnemonicTest.class.getResourceAsStream(resource), resource);
        Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    return properties;
  }
}
