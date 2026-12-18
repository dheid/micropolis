package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import java.util.Locale
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.DialogSize

/**
 * Asks with a dialog of this host titled with the text of [titleKey] and of the size [size], whose
 * [content] is drawn in the colors of [theme] at the interface size [zoom]. Its close button
 * answers [closed].
 */
internal fun <T> DialogHost.askThemed(
  titleKey: String,
  size: DialogSize,
  theme: InterfaceTheme,
  zoom: Float,
  closed: T,
  content: @Composable (answer: (T) -> Unit) -> Unit,
): CompletionStage<T> =
  ask(dialogTitle(titleKey), size, closed) { answer -> Themed(theme, zoom) { content(answer) } }

/** The title of a dialog: the text of [key] in the language of the game. */
internal fun dialogTitle(key: String): String =
  formatGuiText(Locale.getDefault(), key, emptyArray())

/** Draws [content] in the colors of [theme] at the interface size [zoom]. */
@Composable
internal fun Themed(theme: InterfaceTheme, zoom: Float, content: @Composable () -> Unit) {
  InterfaceScale(zoom) { MicropolisTheme(theme, content) }
}
