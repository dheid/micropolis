package micropolisj.presentation.compose.photo

import java.util.Locale
import micropolisj.presentation.client.photo.PhotoCaption
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LONG_NAME = "Llanfairpwllgwyngyllgogerychwyrndrobwllllantysiliogogogoch upon Sea"

/** One tile at the classic size, the narrowest picture photo mode can make. */
private const val NARROWEST = 16

private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")

private fun caption(language: String = "de") =
  PhotoCaption(LONG_NAME, 4_512, 2_000_000, 5).line(Locale.forLanguageTag(language))

/** The caption is wrapped or made smaller, and never cut off. */
class CaptionLayoutTest {
  init {
    // Compose registers its text layout with the first scene
    registerGraphics()
  }

  @Test
  fun `shows the whole caption in the narrowest picture in every language`() {
    val cut = LANGUAGES.filter { captionLayout(caption(it), NARROWEST, 1).text.hasVisualOverflow }

    assertThat(cut).isEmpty()
  }

  @Test
  fun `wraps a long caption in a narrow picture`() {
    assertThat(captionLayout(caption(), 320, 1).text.lineCount).isGreaterThan(1)
  }

  @Test
  fun `makes the text smaller rather than breaking a word`() {
    val layout = captionLayout(caption(), 160, 1).text

    assertThat(layout.multiParagraph.intrinsics.minIntrinsicWidth)
      .isLessThanOrEqualTo(layout.size.width.toFloat())
  }

  @Test
  fun `keeps the lines of a picture at a larger scale`() {
    val lines = captionLayout(caption(), 320, 1).text.lineCount

    assertThat(captionLayout(caption(), 1280, 4).text.lineCount).isEqualTo(lines)
  }
}
