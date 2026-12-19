package micropolisj.presentation.compose.budget

import androidx.compose.ui.graphics.Color
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Gains and losses of the cash flow stand out in the colors of the mockups, in each theme. */
class AmountToneColorTest {
  @Test
  fun drawsAGainInGreenOnLight() {
    assertThat(AmountTone.GAIN.color(micropolisColorScheme(InterfaceTheme.LIGHT)))
      .isEqualTo(Color(0xFF1D7A3E))
  }

  @Test
  fun drawsAGainInLightGreenOnDark() {
    assertThat(AmountTone.GAIN.color(micropolisColorScheme(InterfaceTheme.DARK)))
      .isEqualTo(Color(0xFF6FD08F))
  }

  @Test
  fun drawsALossInTheErrorColor() {
    val scheme = micropolisColorScheme(InterfaceTheme.DARK)

    assertThat(AmountTone.LOSS.color(scheme)).isEqualTo(scheme.error)
  }

  @Test
  fun drawsABalanceInTheTextColor() {
    val scheme = micropolisColorScheme(InterfaceTheme.LIGHT)

    assertThat(AmountTone.NEUTRAL.color(scheme)).isEqualTo(scheme.onSurface)
  }
}
