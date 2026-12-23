package micropolisj.presentation.compose.tutorial

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import java.awt.image.BufferedImage
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import micropolisj.presentation.compose.tools.ToolChoice
import micropolisj.presentation.compose.tools.ToolMark
import micropolisj.presentation.compose.tools.ToolPaletteContent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FILLED_PIXELS = 1000

/** The card and the mark of the tutorial in light, dark and high contrast. */
class TutorialRenderingTest {
  private fun card(theme: InterfaceTheme, done: Boolean = true): BufferedImage {
    val lesson = LessonFixture().start()
    if (done) {
      lesson.complete(1)
    }
    val name = "tutorial-card-${theme.name.lowercase()}".takeIf { done }
    return pictureOf(380, 320, name) {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        TutorialCard(lesson.tutorial, { theme }, lessonText = { "Build a road beside the zone." })
      }
    }
  }

  // the check of the step and the filled button that goes on
  private fun accentAddedByDoing(theme: InterfaceTheme): Int {
    val accent = micropolisColorScheme(theme).primary.toArgb()
    return card(theme).count(accent) - card(theme, done = false).count(accent)
  }

  private fun palette(theme: InterfaceTheme): BufferedImage =
    pictureOf(160, 120, "tutorial-mark-${theme.name.lowercase()}") {
      MicropolisTheme(theme) {
        ToolPaletteContent(
          listOf(
            listOf(
              ToolChoice(
                "Roads",
                "Build",
                ImageBitmap(48, 48),
                ImageBitmap(48, 48),
                false,
                ToolMark("Asked for", 1),
              ) {}
            )
          ),
          "",
          "",
        )
      }
    }

  @Test
  fun drawsTheCardOnTheGroundOfEveryTheme() {
    assertThat(InterfaceTheme.entries).allMatch {
      card(it).shows(micropolisColorScheme(it).surfaceContainerLowest.toArgb())
    }
  }

  @Test
  fun fillsADoneStepWithTheAccentInEveryTheme() {
    assertThat(InterfaceTheme.entries).allMatch { accentAddedByDoing(it) > FILLED_PIXELS }
  }

  @Test
  fun drawsTheBadgeOfTheMarkedToolInTheAccentOfEveryTheme() {
    assertThat(InterfaceTheme.entries).allMatch {
      palette(it).shows(micropolisColorScheme(it).primary.toArgb())
    }
  }
}
