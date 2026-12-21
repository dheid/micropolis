package micropolisj.presentation.compose.title

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Text over the title city stays readable, as docs/UI_GUIDELINES.md demands. */
class TitleScrimTest {
  private val brightestPixel = Color.White
  private val scrim = Color.Black.copy(alpha = TITLE_SCRIM_ALPHA)

  @Test
  fun keepsWhiteTextReadableOverTheBrightestPixelOfTheMap() {
    val dimmed = scrim.compositeOver(brightestPixel)

    assertThat(contrastRatio(Color.White, dimmed)).isGreaterThanOrEqualTo(MIN_TEXT_CONTRAST)
  }

  private companion object {
    const val MIN_TEXT_CONTRAST = 4.5
  }
}
