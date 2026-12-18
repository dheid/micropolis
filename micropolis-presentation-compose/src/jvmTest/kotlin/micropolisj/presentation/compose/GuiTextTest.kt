package micropolisj.presentation.compose

import java.util.Locale
import java.util.MissingResourceException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class GuiTextTest {
  @Test
  fun returnsTheEnglishText() {
    assertThat(formatGuiText(Locale.ENGLISH, "per_year", arrayOf("42"))).isEqualTo("42/Year")
  }

  @Test
  fun returnsTheGermanText() {
    assertThat(formatGuiText(Locale.GERMAN, "per_year", arrayOf("42"))).isEqualTo("42/Jahr")
  }

  @Test
  fun formatsTheArgumentIntoTheText() {
    assertThat(formatGuiText(Locale.ENGLISH, "main.replace_query", arrayOf("Park")))
      .isEqualTo("Park already exists. Replace it?")
  }

  @Test
  fun keepsTheApostropheOfATextWithoutArguments() {
    assertThat(formatGuiText(Locale.FRENCH, "settings.smooth_scaling", arrayOf()))
      .isEqualTo("Mise à l'échelle lissée")
  }

  @Test
  fun unescapesTheDoubledApostropheOfAPattern() {
    assertThat(formatGuiText(Locale.FRENCH, "main.error_open_city", arrayOf("a.cty")))
      .startsWith("Impossible d'ouvrir a.cty.")
  }

  @Test
  fun failsLoudlyForAKeyThatDoesNotExist() {
    assertThatThrownBy { formatGuiText(Locale.ENGLISH, "no.such.key", arrayOf()) }
      .isInstanceOf(MissingResourceException::class.java)
  }

  @Test
  fun knowsAKeyThatExists() {
    assertThat(hasGuiText(Locale.ENGLISH, "per_year")).isTrue()
  }

  @Test
  fun knowsAKeyThatDoesNotExist() {
    assertThat(hasGuiText(Locale.ENGLISH, "no.such.key")).isFalse()
  }
}
