package micropolisj.presentation.compose.file

import java.awt.Component
import java.awt.Dialog
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.Locale
import javax.swing.SwingUtilities
import micropolisj.presentation.client.persistence.CityFileNames
import micropolisj.presentation.compose.formatGuiText

/**
 * Asks for a city file with the native file dialog of the system on top of [parent], titled with
 * the text of the key [titleKey]: the one to save to if [saving], otherwise the one to open,
 * starting in [directory] when given. Only city files are offered where the system supports
 * filters. Null if the player leaves without a file.
 */
public fun chooseCityFile(
  parent: Component,
  titleKey: String,
  saving: Boolean,
  directory: File?,
): File? {
  val title = formatGuiText(Locale.getDefault(), titleKey, emptyArray()).replace("…", "")
  val mode = if (saving) FileDialog.SAVE else FileDialog.LOAD
  val owner = SwingUtilities.getWindowAncestor(parent) ?: parent
  val dialog =
    when (owner) {
      is Frame -> FileDialog(owner, title, mode)
      is Dialog -> FileDialog(owner, title, mode)
      else -> FileDialog(null as Frame?, title, mode)
    }
  dialog.setFilenameFilter { _, name -> CityFileNames.isCityFile(name) }
  directory?.let { dialog.directory = it.path }
  dialog.isVisible = true
  val name = dialog.file ?: return null
  return File(dialog.directory, name)
}
