package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The answer of a query with the district of its place. */
class ZoneAnswerDistrictTest {
  private static final ZoneDistrict DISTRICT =
      new ZoneDistrict(
          "District 2", List.of(new ZoneLevel("Crime", "Safe", 1, /* worseWhenHigher= */ true)));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneAnswer answer() {
    return new ZoneAnswer(
            1,
            2,
            "Park",
            List.of(new ZoneLevel("Crime", "Light", 2, /* worseWhenHigher= */ true)),
            List.of(),
            List.of(),
            List.of(),
            "",
            ZoneDistrict.NONE)
        .withDistrict(DISTRICT);
  }

  @Test
  void readsTheDistrictToAScreenReader() {
    assertThat(answer().spoken()).isEqualTo("Park. Crime: Light. District 2. Crime: Safe");
  }

  @Test
  void keepsTheDistrictWhenTheQueryOpensTheEvaluation() {
    assertThat(answer().withEvaluationOpened().district()).isEqualTo(DISTRICT);
  }
}
