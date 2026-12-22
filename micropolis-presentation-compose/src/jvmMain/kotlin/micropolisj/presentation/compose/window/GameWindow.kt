package micropolisj.presentation.compose.window

import androidx.compose.ui.graphics.ImageBitmap
import java.util.Locale
import java.util.concurrent.CompletionStage
import micropolisj.presentation.client.loop.WindowEvents
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.title.TitleScreen

/**
 * What the game needs of the window it runs in. [GameApplication] is the window on the screen;
 * another implementation lets the game be wired without a display.
 */
public interface GameWindow {
  /** The dialogs on top of the window. */
  public val dialogs: DialogHost

  /** The living city behind the welcome dialog of the first start. */
  public val titleScreen: TitleScreen

  /** The colors and the interface size of the window. */
  public val appearance: Appearance

  /** Where the window is and how large it is. */
  public val area: WindowArea

  /** A picture of the content of the window, null while the window draws none. */
  public fun picture(): CompletionStage<ImageBitmap?>

  /** Lays out the [parts] and tells [events] what happens to the window, which then shows. */
  public fun layOut(parts: GameWindowParts, events: WindowEvents)

  /** Shows the texts of the window and its dialogs in the language of [locale]. */
  public fun showLanguage(locale: Locale)

  /** Shows [title] in the title bar of the window. */
  public fun showTitle(title: String)

  /** The window, its interface size and the screens in words, for a problem report. */
  public fun describeDisplay(): String

  /** Asks the game to close the window, as its close button does. */
  public fun requestClose()

  /** Closes the window and the dialogs, which ends the application. */
  public fun close()
}
