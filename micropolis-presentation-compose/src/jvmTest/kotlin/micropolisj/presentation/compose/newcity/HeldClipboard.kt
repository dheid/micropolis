package micropolisj.presentation.compose.newcity

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.NativeClipboard
import java.awt.datatransfer.StringSelection

/** A clipboard that holds [text], in place of the one of the system, which needs a display. */
@OptIn(ExperimentalComposeUiApi::class)
internal class HeldClipboard(text: String) : Clipboard {
  private var held: ClipEntry? = ClipEntry(StringSelection(text))

  override suspend fun getClipEntry(): ClipEntry? = held

  override suspend fun setClipEntry(clipEntry: ClipEntry?) {
    held = clipEntry
  }

  @Deprecated("Deprecated in Clipboard, but it has to be implemented")
  override val nativeClipboard: NativeClipboard
    get() = java.awt.datatransfer.Clipboard("test")
}
