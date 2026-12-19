package micropolisj.presentation.compose

import androidx.compose.ui.graphics.Color
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The surface roles of [InterfaceColors] take the places of the Material 3 color roles. */
class SurfaceRolesTest {
  private val keys =
    listOf(
      "Micropolis.chrome.background",
      "@background",
      "Micropolis.card.background",
      "Micropolis.divider",
      "@foreground",
      "Micropolis.muted.foreground",
    )

  private fun defined(theme: InterfaceTheme): List<Color> = keys.map {
    Color(0xFF000000.toInt() or InterfaceColors.forTheme(theme).getValue(it))
  }

  private fun mapped(theme: InterfaceTheme): List<Color> =
    with(micropolisColorScheme(theme)) {
      listOf(
        surfaceContainer,
        surface,
        surfaceContainerLowest,
        outlineVariant,
        onSurface,
        onSurfaceVariant,
      )
    }

  @Test
  fun lightThemeMapsItsSurfaceRoles() {
    assertThat(mapped(InterfaceTheme.LIGHT)).isEqualTo(defined(InterfaceTheme.LIGHT))
  }

  @Test
  fun darkThemeMapsItsSurfaceRoles() {
    assertThat(mapped(InterfaceTheme.DARK)).isEqualTo(defined(InterfaceTheme.DARK))
  }

  @Test
  fun highContrastThemeMapsItsSurfaceRoles() {
    assertThat(mapped(InterfaceTheme.HIGH_CONTRAST))
      .isEqualTo(defined(InterfaceTheme.HIGH_CONTRAST))
  }
}
