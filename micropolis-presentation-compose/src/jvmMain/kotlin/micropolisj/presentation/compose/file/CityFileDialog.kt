package micropolisj.presentation.compose.file

import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.concurrent.Executor
import micropolisj.presentation.client.persistence.CityFileNames
import micropolisj.presentation.compose.dialogTitle

/** Runs the file dialog after the event that asked for it, so that this event is not held up. */
private val LATER = Executor { EventQueue.invokeLater(it) }

/**
 * Asks for a city file with the native file dialog of the system, titled with the text of the key
 * [titleKey]: the one to save to if [saving], otherwise the one to open, starting in [directory]
 * when given. Only city files are offered where the system supports filters. Completes with null if
 * the player leaves without a file. The dialog has no owner window, because the windows of the game
 * are Compose windows that the game does not handle as AWT windows.
 */
public fun chooseCityFile(
  titleKey: String,
  saving: Boolean,
  directory: File?,
): CompletionStage<File?> =
  CompletableFuture.supplyAsync({ showFileDialog(titleKey, saving, directory) }, LATER)

private fun showFileDialog(titleKey: String, saving: Boolean, directory: File?): File? {
  val title = dialogTitle(titleKey).replace("…", "")
  val mode = if (saving) FileDialog.SAVE else FileDialog.LOAD
  val dialog = FileDialog(null as Frame?, title, mode)
  dialog.setFilenameFilter { _, name -> CityFileNames.isCityFile(name) }
  directory?.let { dialog.directory = it.path }
  dialog.isVisible = true
  val name = dialog.file ?: return null
  return File(dialog.directory, name)
}
