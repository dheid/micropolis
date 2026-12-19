package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The statistics of the evaluation are labels beside their values, so they carry no colon. */
class StatisticsLabelStyleTest {

  private static final List<String> LANGUAGES =
      List.of("", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN");

  private static final Pattern STATISTICS_LABEL = Pattern.compile("stats-.*|city-score-change");

  private static final Pattern COLON = Pattern.compile(".*[:：]\\s*");

  @Test
  void endsNoStatisticsLabelWithAColon() {
    assertThat(BundleTexts.texts(LANGUAGES))
        .filteredOn(text -> STATISTICS_LABEL.matcher(text.key()).matches())
        .noneMatch(text -> COLON.matcher(text.value()).matches());
  }
}
