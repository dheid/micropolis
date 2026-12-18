package micropolisj.presentation.compose.graph

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The years under the plot stand in one row and skip lines rather than overlap. */
class YearLabelStepTest {
  @Test
  fun writesEveryYearWhereTheLabelsFit() {
    assertThat(yearLabelStep(80.0, 40f)).isEqualTo(1)
  }

  @Test
  fun skipsLinesWhereTheLabelsWouldOverlap() {
    assertThat(yearLabelStep(30.0, 40f)).isEqualTo(2)
  }

  @Test
  fun writesTheOnlyYear() {
    assertThat(yearLabelStep(0.0, 40f)).isEqualTo(1)
  }
}
