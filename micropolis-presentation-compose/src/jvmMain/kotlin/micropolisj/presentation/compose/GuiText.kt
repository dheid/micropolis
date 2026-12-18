package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import java.text.MessageFormat
import java.util.Locale
import java.util.ResourceBundle

/** The locale of the texts that composables show; the language setting provides it. */
public val LocalGuiLocale: ProvidableCompositionLocal<Locale> = compositionLocalOf {
  Locale.getDefault()
}

/**
 * The localized text of [key] in the locale of [LocalGuiLocale]; [arguments] fill its placeholders.
 * A missing key throws, as it does on the Swing side.
 */
@Composable
public fun guiText(key: String, vararg arguments: Any): String =
  formatGuiText(LocalGuiLocale.current, key, arguments)

// the base name of GuiStrings in micropolis-presentation-client
private const val GUI_BUNDLE = "strings.GuiStrings"

internal fun formatGuiText(locale: Locale, key: String, arguments: Array<out Any>): String {
  val pattern: String = ResourceBundle.getBundle(GUI_BUNDLE, locale).getString(key)
  // only a text with placeholders is a MessageFormat pattern; in any other one an apostrophe stays
  return if (arguments.isEmpty()) pattern else MessageFormat(pattern, locale).format(arguments)
}

/** The localized text of [key], or `null` where the bundle has none. */
@Composable
public fun guiTextOrNull(key: String): String? {
  val locale = LocalGuiLocale.current
  return if (hasGuiText(locale, key)) formatGuiText(locale, key, emptyArray()) else null
}

internal fun hasGuiText(locale: Locale, key: String): Boolean =
  ResourceBundle.getBundle(GUI_BUNDLE, locale).containsKey(key)
