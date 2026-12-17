package micropolisj.presentation.compose

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme

// the plain surfaces of the Swing look (FlatLaf's defaults), which InterfaceColors leaves out
private const val LIGHT_BACKGROUND = 0xf2f2f2
private const val LIGHT_FOREGROUND = 0x000000
private const val DARK_BACKGROUND = 0x3c3f41
private const val DARK_FOREGROUND = 0xbbbbbb
private const val LIGHT_ERROR = 0xb00020
private const val DARK_ERROR = 0xff8a80
private const val OPAQUE = 0xFF000000.toInt()

private fun opaque(rgb: Int): Color = Color(OPAQUE or rgb)

/**
 * The Material 3 colors of [theme], built from the colors the Swing look uses ([InterfaceColors]):
 * primary is the accent of the default button and the focus, the surfaces are those of the Swing
 * panels.
 */
public fun micropolisColorScheme(theme: InterfaceTheme): ColorScheme {
  val colors = InterfaceColors.forTheme(theme)
  val primary = opaque(colors.getValue("Button.default.background"))
  val onPrimary = opaque(colors.getValue("Button.default.foreground"))
  val background = opaque(colors["@background"] ?: backgroundOf(theme))
  val foreground = opaque(colors["@foreground"] ?: foregroundOf(theme))
  val error = opaque(if (theme == InterfaceTheme.LIGHT) LIGHT_ERROR else DARK_ERROR)
  val onError = if (theme == InterfaceTheme.LIGHT) Color.White else Color.Black
  val base = if (theme == InterfaceTheme.LIGHT) lightColorScheme() else darkColorScheme()
  return base.copy(
    primary = primary,
    onPrimary = onPrimary,
    secondary = primary,
    onSecondary = onPrimary,
    background = background,
    onBackground = foreground,
    surface = background,
    onSurface = foreground,
    surfaceVariant = background,
    onSurfaceVariant = foreground,
    error = error,
    onError = onError,
  )
}

private fun backgroundOf(theme: InterfaceTheme): Int =
  if (theme == InterfaceTheme.LIGHT) LIGHT_BACKGROUND else DARK_BACKGROUND

private fun foregroundOf(theme: InterfaceTheme): Int =
  if (theme == InterfaceTheme.LIGHT) LIGHT_FOREGROUND else DARK_FOREGROUND

/**
 * Gives [content] the colors of the interface [theme], on a surface of the theme, so that text is
 * drawn in the theme's text color. It keeps the default typography. A new [theme] recomposes the
 * content with the new scheme.
 */
@Composable
public fun MicropolisTheme(theme: InterfaceTheme, content: @Composable () -> Unit) {
  val scheme = remember(theme) { micropolisColorScheme(theme) }
  MaterialTheme(colorScheme = scheme) { Surface(color = scheme.surface, content = content) }
}
