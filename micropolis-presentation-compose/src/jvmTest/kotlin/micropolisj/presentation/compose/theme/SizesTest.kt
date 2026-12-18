package micropolisj.presentation.compose.theme

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class SizesTest {
  @Test
  fun theSmallestTargetMeetsWcag258() {
    assertThat(DEFAULT_SIZES.target.value).isGreaterThanOrEqualTo(24f)
  }

  @Test
  fun aCompactControlIsLargerThanTheSmallestTarget() {
    assertThat(DEFAULT_SIZES.control).isGreaterThan(DEFAULT_SIZES.target)
  }

  @Test
  fun aDividerLineFitsInsideTheSmallestTarget() {
    assertThat(DEFAULT_SIZES.divider).isLessThan(DEFAULT_SIZES.target)
  }
}
