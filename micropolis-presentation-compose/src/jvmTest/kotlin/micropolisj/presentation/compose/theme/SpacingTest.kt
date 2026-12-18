package micropolisj.presentation.compose.theme

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The distances keep the 4 dp grid, and those between controls and groups the 8 dp grid. */
class SpacingTest {
  private val spacing = DEFAULT_SPACING

  @Test
  fun everyDistanceIsAMultipleOf4Dp() {
    val distances = listOf(spacing.xs, spacing.s, spacing.m, spacing.l, spacing.apart)

    assertThat(distances.map { it.value % 4 }).containsOnly(0f)
  }

  @Test
  fun theDistancesFromRelatedControlsOnAreMultiplesOf8Dp() {
    val distances = listOf(spacing.s, spacing.m, spacing.l, spacing.apart)

    assertThat(distances.map { it.value % 8 }).containsOnly(0f)
  }

  @Test
  fun theDistancesGrowFromSmallToApart() {
    val distances = listOf(spacing.xs, spacing.s, spacing.m, spacing.l, spacing.apart)

    assertThat(distances.map { it.value }).isSorted().doesNotHaveDuplicates()
  }
}
