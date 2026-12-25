package micropolisj.presentation.client.score.profile;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.base.Splitter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** The numbers of a name mean a word in every language. */
class ScoreNamesBundleTest {
  private static Stream<Arguments> lists() {
    return Stream.of("", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN")
        .flatMap(
            language -> Stream.of("adjectives", "nouns").map(key -> Arguments.of(language, key)));
  }

  @ParameterizedTest
  @MethodSource("lists")
  void hasSixtyFourDifferentWords(String language, String key) throws IOException {
    List<String> words =
        Splitter.on(',')
            .trimResults()
            .omitEmptyStrings()
            .splitToList(load(language).getProperty(key));

    assertThat(words).hasSize(64).doesNotHaveDuplicates();
  }

  private static Properties load(String language) throws IOException {
    String resource = "/strings/ScoreNames" + language + ".properties";
    Properties properties = new Properties();
    try (InputStream in =
            checkNotNull(ScoreNamesBundleTest.class.getResourceAsStream(resource), resource);
        Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    return properties;
  }
}
