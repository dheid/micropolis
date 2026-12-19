package micropolisj.presentation.compose.window

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.junit.jupiter.api.Test

private const val WIDTH = 480
private const val HEIGHT = 40

/** The menu bar takes its colors from the roles of the chrome and the accent. */
class MenuBarColorsTest {
  private val menus = listOf(MenuGroup("Game", 'G', listOf()), MenuGroup("Help", 'H', listOf()))

  /** The color of the bar's pixel at [x], [y] in [theme] while the first menu is [open]. */
  private fun pixel(theme: InterfaceTheme, open: Boolean, x: Int, y: Int): Int {
    val state = MenuBarState()
    if (open) state.open(0) else state.close()
    val scene =
      ImageComposeScene(WIDTH, HEIGHT, Density(1f)) {
        MicropolisTheme(theme) { MenuBarContent(menus, state) }
      }
    try {
      scene.render()
      return Bitmap.makeFromImage(scene.render()).getColor(x, y)
    } finally {
      scene.close()
    }
  }

  @Test
  fun `the title of the open menu is filled with the accent`() {
    assertThat(pixel(InterfaceTheme.DARK, open = true, 2, 2))
      .isEqualTo(micropolisColorScheme(InterfaceTheme.DARK).primary.toArgb())
  }

  @Test
  fun `the bar has the color of the window chrome`() {
    assertThat(pixel(InterfaceTheme.LIGHT, open = false, WIDTH - 2, 2))
      .isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surfaceContainer.toArgb())
  }
}
