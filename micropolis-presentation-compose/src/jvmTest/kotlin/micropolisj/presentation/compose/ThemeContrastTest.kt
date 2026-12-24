package micropolisj.presentation.compose

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.NoticeKind
import micropolisj.presentation.compose.status.segmentTrack
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** WCAG 2.2: 4.5 : 1 for text (AA), 7 : 1 in the high-contrast theme (AAA). */
class ThemeContrastTest {
  private fun pairs(scheme: ColorScheme): Map<String, Double> =
    mapOf(
      "background" to contrastRatio(scheme.onBackground, scheme.background),
      "surface" to contrastRatio(scheme.onSurface, scheme.surface),
      "surfaceVariant" to contrastRatio(scheme.onSurfaceVariant, scheme.surfaceVariant),
      "primary" to contrastRatio(scheme.onPrimary, scheme.primary),
      "secondary" to contrastRatio(scheme.onSecondary, scheme.secondary),
      "error" to contrastRatio(scheme.onError, scheme.error),
    )

  private fun lowest(theme: InterfaceTheme): Double =
    pairs(micropolisColorScheme(theme)).values.min()

  @Test
  fun lightPairsMeetAA() {
    assertThat(lowest(InterfaceTheme.LIGHT)).isGreaterThanOrEqualTo(4.5)
  }

  @Test
  fun darkPairsMeetAA() {
    assertThat(lowest(InterfaceTheme.DARK)).isGreaterThanOrEqualTo(4.5)
  }

  @Test
  fun highContrastPairsMeetAAA() {
    assertThat(lowest(InterfaceTheme.HIGH_CONTRAST)).isGreaterThanOrEqualTo(7.0)
  }

  // the captions of empty parts, on the side panel and on the plot of the graph
  private fun captions(theme: InterfaceTheme): Double {
    val scheme = micropolisColorScheme(theme)
    val plot = InterfaceColors.forTheme(theme).getValue("Micropolis.graph.background")
    return listOf(scheme.background, scheme.surface, Color(0xFF000000.toInt() or plot)).minOf {
      contrastRatio(scheme.onSurfaceVariant, it)
    }
  }

  @Test
  fun captionsMeetAAInEveryTheme() {
    assertThat(InterfaceTheme.entries.map { captions(it) }).allSatisfy {
      assertThat(it).isGreaterThanOrEqualTo(4.5)
    }
  }

  // the badge of each sort of notice: its icon on it, and the sort written beside it on the card
  private fun badges(theme: InterfaceTheme): Double {
    val colors = InterfaceColors.forTheme(theme)
    fun color(key: String) = Color(0xFF000000.toInt() or colors.getValue(key))
    val icon = color("Micropolis.notification.foreground")
    val card = micropolisColorScheme(theme).surfaceContainerLowest
    return NoticeKind.entries.minOf {
      val badge = color("Micropolis.notification.${it.name.lowercase()}.background")
      minOf(contrastRatio(icon, badge), contrastRatio(badge, card))
    }
  }

  @Test
  fun noticeBadgesAndKindsMeetAAInEveryTheme() {
    assertThat(InterfaceTheme.entries.map { badges(it) }).allSatisfy {
      assertThat(it).isGreaterThanOrEqualTo(4.5)
    }
  }

  // text and muted text on the panels, the cards and the window chrome
  private fun surfaces(theme: InterfaceTheme): Double {
    val scheme = micropolisColorScheme(theme)
    val texts = listOf(scheme.onSurface, scheme.onSurfaceVariant)
    val grounds = listOf(scheme.surface, scheme.surfaceContainerLowest, scheme.surfaceContainer)
    return texts.minOf { text -> grounds.minOf { contrastRatio(text, it) } }
  }

  @Test
  fun textAndMutedTextMeetAAOnEverySurface() {
    assertThat(InterfaceTheme.entries.map { surfaces(it) }).allSatisfy {
      assertThat(it).isGreaterThanOrEqualTo(4.5)
    }
  }

  // the fill of a chosen button and the focus ring against the bar, what is drawn on the fill, and
  // the bar under a chosen button (WCAG 2.2, 1.4.11)
  private fun indicators(scheme: ColorScheme): List<Double> =
    listOf(
      contrastRatio(scheme.primary, scheme.surface),
      contrastRatio(scheme.onPrimary, scheme.primary),
      contrastRatio(scheme.onSurface, scheme.surface),
    )

  // the muted icons of disabled segments on their track (WCAG 2.2, 1.4.11)
  @Test
  fun iconsOfDisabledSegmentsStandOutInEveryTheme() {
    val ratios =
      InterfaceTheme.entries.map {
        val scheme = micropolisColorScheme(it)
        contrastRatio(scheme.onSurfaceVariant, segmentTrack(scheme))
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  @Test
  fun selectionIndicatorsStandOutInEveryTheme() {
    val ratios = InterfaceTheme.entries.flatMap { indicators(micropolisColorScheme(it)) }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  // the triangle and the check beside the remarks of a query (WCAG 2.2, 1.4.11)
  @Test
  fun iconsOfRemarksStandOutInEveryTheme() {
    val ratios =
      InterfaceTheme.entries.flatMap {
        val scheme = micropolisColorScheme(it)
        listOf(warningColor(it), scheme.tertiary).map { icon ->
          contrastRatio(icon, scheme.background)
        }
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }
}
