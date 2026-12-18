package micropolisj.presentation.compose.window

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.unit.Density
import java.io.File
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private const val WIDTH = 480
private const val HEIGHT = 40

/**
 * Draws the flat menu bar of Windows and Linux off screen, with the second menu open and Alt held,
 * and keeps the picture as `menu-bar-*.png` in `build/reports/compose-shots/`, so that it can be
 * looked at on any system.
 */
// the factory of key events is the only way to make one without a window
@OptIn(InternalComposeUiApi::class)
class MenuBarShotTest {
  private val menus =
    listOf("Game" to 'G', "Options" to 'O', "Disasters" to 'D', "Help" to 'H').map {
      MenuGroup(it.first, it.second, listOf())
    }

  /** Draws the bar in [theme] and returns the number of colors in its picture. */
  private fun shoot(theme: InterfaceTheme): Int {
    val state = MenuBarState()
    state.opened = 1
    state.track(KeyEvent(Key.AltLeft, KeyEventType.KeyDown, isAltPressed = true))
    val scene =
      ImageComposeScene(WIDTH, HEIGHT, Density(1f)) {
        MicropolisTheme(theme) { MenuBarContent(menus, state) }
      }
    try {
      scene.render()
      val image = scene.render()
      SHOTS.mkdirs()
      val png = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))
      File(SHOTS, "menu-bar-${theme.name.lowercase()}.png").writeBytes(png.bytes)
      val bitmap = Bitmap.makeFromImage(image)
      return (0 until bitmap.width)
        .flatMap { x -> (0 until bitmap.height).map { y -> bitmap.getColor(x, y) } }
        .distinct()
        .size
    } finally {
      scene.close()
    }
  }

  @Test
  fun `draws the bar in the light theme`() {
    assertThat(shoot(InterfaceTheme.LIGHT)).isGreaterThan(2)
  }

  @Test
  fun `draws the bar in the dark theme`() {
    assertThat(shoot(InterfaceTheme.DARK)).isGreaterThan(2)
  }
}
