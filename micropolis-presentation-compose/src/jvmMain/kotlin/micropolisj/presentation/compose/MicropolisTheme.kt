package micropolisj.presentation.compose

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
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
private const val OPAQUE = 0xFF000000.toInt()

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

private fun opaque(rgb: Int): Color = Color(OPAQUE or rgb)

/**
 * The Material 3 colors of [theme], built from the [InterfaceColors] of the theme: primary is the
 * accent of the default button and the focus; the window chrome is `surfaceContainer`, panels and
 * dialogs are `surface` and `background`, cards and tables `surfaceContainerLowest`, dividers
 * `outlineVariant`, text `onSurface` and muted text `onSurfaceVariant`.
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
    surfaceContainerLowest = role("Micropolis.card.background"),
    surfaceContainerLow = panel,
    surfaceContainer = chrome,
    surfaceContainerHigh = chrome,
    surfaceContainerHighest = chrome,
    outlineVariant = role("Micropolis.divider"),
    error = error,
    onError = onError,
  )
}

/**
 * Gives [content] the colors of the interface [theme], on a surface of the theme, so that text is
 * drawn in the theme's text color, with the spacing, sizes, shapes and type roles of
 * [micropolisj.presentation.compose.theme.MicropolisTheme]. No text style is smaller than 16 sp.
 * Focus rings show only while the keyboard is used ([KeyboardFocusIndication]). A new [theme]
 * recomposes the content with the new scheme.
 */
@Composable
public fun MicropolisTheme(theme: InterfaceTheme, content: @Composable () -> Unit) {
  val scheme = remember(theme) { micropolisColorScheme(theme) }
  CompositionLocalProvider(
    LocalSpacing provides DEFAULT_SPACING,
    LocalSizes provides DEFAULT_SIZES,
    LocalShapeRoles provides DEFAULT_SHAPES,
  ) {
    MaterialTheme(colorScheme = scheme, typography = TYPOGRAPHY) {
      Surface(color = scheme.surface) { KeyboardFocusIndication(content) }
    }
  }
}
