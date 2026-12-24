package micropolisj.presentation.compose

import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.focus.KeyboardFocusIndication
import micropolisj.presentation.compose.theme.DEFAULT_SHAPES
import micropolisj.presentation.compose.theme.DEFAULT_SIZES
import micropolisj.presentation.compose.theme.DEFAULT_SPACING
import micropolisj.presentation.compose.theme.LocalShapeRoles
import micropolisj.presentation.compose.theme.LocalSizes
import micropolisj.presentation.compose.theme.LocalSpacing

private const val LIGHT_ERROR = 0xb00020
private const val DARK_ERROR = 0xff8a80
// gains, such as the income of the cash flow, as the losses take the error color
private const val LIGHT_GAIN = 0x1d7a3e
private const val DARK_GAIN = 0x6fd08f
private const val OPAQUE = 0xFF000000.toInt()
private val SCROLLBAR_THICKNESS = 6.dp
private val SCROLLBAR_MINIMAL_LENGTH = 24.dp
private const val SCROLLBAR_HOVER_MILLIS = 300
// the least opacity at which the thumb keeps 3 : 1 against the panels of every theme
private const val SCROLLBAR_ALPHA = 0.6f

// a font of 16 sp spans at least 18 px from ascender to descender, the threshold at 1080p
private val SMALLEST_TEXT = 16.sp
private val SMALLEST_LINE = 20.sp

private fun TextStyle.readable(): TextStyle =
  if (fontSize >= SMALLEST_TEXT) this
  else
    copy(
      fontSize = SMALLEST_TEXT,
      lineHeight = if (lineHeight >= SMALLEST_LINE) lineHeight else SMALLEST_LINE,
    )

// Material's default typography, with the small styles raised to the smallest readable size
private val TYPOGRAPHY =
  with(Typography()) {
    copy(
      titleSmall = titleSmall.readable(),
      bodyMedium = bodyMedium.readable(),
      bodySmall = bodySmall.readable(),
      labelLarge = labelLarge.readable(),
      labelMedium = labelMedium.readable(),
      labelSmall = labelSmall.readable(),
    )
  }

/** The color of a warning that is no error, such as the triangle beside a problem of a place. */
internal val LocalWarningColor: ProvidableCompositionLocal<Color> = staticCompositionLocalOf {
  warningColor(InterfaceTheme.LIGHT)
}

/** The warning color of [theme], which the badges of alerts have as well. */
internal fun warningColor(theme: InterfaceTheme): Color =
  opaque(InterfaceColors.forTheme(theme).getValue("Micropolis.notification.alert.background"))

private fun opaque(rgb: Int): Color = Color(OPAQUE or rgb)

/**
 * The Material 3 colors of [theme], built from the [InterfaceColors] of the theme: primary is the
 * accent of the default button and the focus; the window chrome is `surfaceContainer`, panels and
 * dialogs are `surface` and `background`, cards and tables `surfaceContainerLowest`, dividers
 * `outlineVariant`, text `onSurface` and muted text `onSurfaceVariant`; gains are `tertiary`.
 */
public fun micropolisColorScheme(theme: InterfaceTheme): ColorScheme {
  val colors = InterfaceColors.forTheme(theme)
  val role = { key: String -> opaque(colors.getValue(key)) }
  val primary = role("Button.default.background")
  val onPrimary = role("Button.default.foreground")
  val panel = role("@background")
  val chrome = role("Micropolis.chrome.background")
  val text = role("@foreground")
  val error = opaque(if (theme == InterfaceTheme.LIGHT) LIGHT_ERROR else DARK_ERROR)
  val onError = if (theme == InterfaceTheme.LIGHT) Color.White else Color.Black
  // the chosen segment of a segmented control, inverted in high contrast (WCAG 2.2, 1.4.11)
  val card = role("Micropolis.card.background")
  val inverted = theme == InterfaceTheme.HIGH_CONTRAST
  val base = if (theme == InterfaceTheme.LIGHT) lightColorScheme() else darkColorScheme()
  return base.copy(
    primary = primary,
    onPrimary = onPrimary,
    secondary = primary,
    onSecondary = onPrimary,
    background = panel,
    onBackground = text,
    surface = panel,
    onSurface = text,
    surfaceVariant = panel,
    onSurfaceVariant = role("Micropolis.muted.foreground"),
    surfaceContainerLowest = card,
    secondaryContainer = if (inverted) text else card,
    onSecondaryContainer = if (inverted) panel else text,
    surfaceContainerLow = panel,
    surfaceContainer = chrome,
    surfaceContainerHigh = chrome,
    surfaceContainerHighest = chrome,
    outlineVariant = role("Micropolis.divider"),
    error = error,
    onError = onError,
    tertiary = opaque(if (theme == InterfaceTheme.LIGHT) LIGHT_GAIN else DARK_GAIN),
  )
}

/**
 * Gives [content] the colors of the interface [theme], on a surface of the theme, so that text is
 * drawn in the theme's text color, with the spacing, sizes, shapes and type roles of
 * [micropolisj.presentation.compose.theme.MicropolisTheme]. No text style is smaller than 16 sp.
 * Focus rings show only while the keyboard is used ([KeyboardFocusIndication]), scroll bars are
 * thin ([micropolisScrollbarStyle]). A new [theme] recomposes the content with the new scheme.
 */
@Composable
public fun MicropolisTheme(theme: InterfaceTheme, content: @Composable () -> Unit) {
  ThemeValues(theme) {
    Surface(color = MaterialTheme.colorScheme.surface) { KeyboardFocusIndication(content) }
  }
}

/**
 * The colors, spacing, sizes, shapes and type roles of [MicropolisTheme] without its surface, for
 * [content] that brings a surface of its own, such as a card with rounded corners over the map.
 */
@Composable
internal fun ThemeValues(theme: InterfaceTheme, content: @Composable () -> Unit) {
  val scheme = remember(theme) { micropolisColorScheme(theme) }
  CompositionLocalProvider(
    LocalSpacing provides DEFAULT_SPACING,
    LocalSizes provides DEFAULT_SIZES,
    LocalShapeRoles provides DEFAULT_SHAPES,
    LocalWarningColor provides warningColor(theme),
    LocalScrollbarStyle provides remember(scheme) { micropolisScrollbarStyle(scheme) },
  ) {
    MaterialTheme(colorScheme = scheme, typography = TYPOGRAPHY, content = content)
  }
}

/**
 * Thin, rounded scroll bars of [scheme]: a thumb of the text color, translucent, so that it is
 * never black but still stands out from its track by 3 : 1 (WCAG 2.2, 1.4.11), and of the accent
 * color under the pointer.
 */
public fun micropolisScrollbarStyle(scheme: ColorScheme): ScrollbarStyle =
  ScrollbarStyle(
    minimalHeight = SCROLLBAR_MINIMAL_LENGTH,
    thickness = SCROLLBAR_THICKNESS,
    shape = RoundedCornerShape(percent = 50),
    hoverDurationMillis = SCROLLBAR_HOVER_MILLIS,
    unhoverColor = scheme.onSurface.copy(alpha = SCROLLBAR_ALPHA),
    hoverColor = scheme.primary,
  )
