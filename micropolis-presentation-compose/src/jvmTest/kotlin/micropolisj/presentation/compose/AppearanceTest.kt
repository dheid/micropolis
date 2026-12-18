package micropolisj.presentation.compose

import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AppearanceTest {
  private class Recorder : Appearance {
    val seen = mutableListOf<Pair<InterfaceTheme, Float>>()

    override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
      seen += theme to zoom
    }
  }

  @Test
  fun givesEveryPanelTheThemeAndTheSize() {
    val first = Recorder()
    val second = Recorder()

    Appearance.apply(InterfaceTheme.DARK, 2f, first, second)

    assertThat(first.seen + second.seen).containsOnly(InterfaceTheme.DARK to 2f)
  }
}
