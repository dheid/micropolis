package micropolisj.presentation.compose.tools

import androidx.compose.ui.graphics.ImageBitmap
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.tutorial.pictureOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 160
private const val HEIGHT = 120

// the one button of 48 px in the middle
private const val BUTTON_LEFT = 56

/**
 * The mark of the tutorial differs by its shape from the ring of the chosen and of the focused
 * tool, which run around the whole button: it is a badge at one corner.
 */
class ToolPaletteBadgeTest {
  private fun picture(mark: ToolMark?) =
    pictureOf(WIDTH, HEIGHT) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        ToolPaletteContent(
          listOf(
            listOf(
              ToolChoice("Roads", "Build", ImageBitmap(48, 48), ImageBitmap(48, 48), true, mark) {}
            )
          ),
          "",
          "",
        )
      }
    }

  // the columns in which the mark changes the picture
  private fun changedColumns(): List<Int> {
    val plain = picture(null)
    val marked = picture(ToolMark("Asked for", 1))
    return (0 until WIDTH).filter { x ->
      (0 until HEIGHT).any { y -> plain.getRGB(x, y) != marked.getRGB(x, y) }
    }
  }

  // the palette has no room beside its buttons at a large interface size
  @Test
  fun drawsItsBadgeWithinTheButton() {
    assertThat(changedColumns()).isNotEmpty.allMatch { it >= BUTTON_LEFT }
  }

  @Test
  fun drawsItsBadgeOnTheLeftCornerOnly() {
    assertThat(changedColumns()).isNotEmpty.allMatch { it < WIDTH / 2 }
  }
}
