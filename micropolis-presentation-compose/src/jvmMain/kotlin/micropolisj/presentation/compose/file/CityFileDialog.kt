package micropolisj.presentation.compose.file

import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.concurrent.Executor
import micropolisj.presentation.client.persistence.CityFileNames
import micropolisj.presentation.client.photo.PhotoFileNames
import micropolisj.presentation.client.photo.PictureFiles
import micropolisj.presentation.compose.dialogTitle

/** Runs the file dialog after the event that asked for it, so that this event is not held up. */
private val LATER = Executor { EventQueue.invokeLater(it) }

/**
 * Asks for a city file with the native file dialog of the system, titled with the text of the key
 * [titleKey]: the one to save to if [saving], otherwise the one to open, starting in [directory]
 * when given and with the file name [proposed] filled in when given. Only city files are offered
 * where the system supports filters. Completes with null if the player leaves without a file. The
 * game window owns the dialog, so that it is modal.
 */
public fun chooseCityFile(
  titleKey: String,
  saving: Boolean,
  directory: File?,
  proposed: String?,
): CompletionStage<File?> =
  CompletableFuture.supplyAsync(
    { showFileDialog(titleKey, saving, directory, proposed = proposed) },
    LATER,
  )

/**
 * Asks for the PNG file of a picture to save with the native file dialog, titled with the text of
 * the key `photo.save_title` and proposing [PhotoFileNames.SUGGESTED]. Completes with an empty
 * answer if the player leaves without a file.
 */
public class PictureFileChooser : PictureFiles {
  override fun choosePictureToSave(): CompletionStage<Optional<File>> =
    CompletableFuture.supplyAsync(
      {
        Optional.ofNullable(
          showFileDialog(
            "photo.save_title",
            true,
            null,
            PhotoFileNames::isPicture,
            PhotoFileNames.SUGGESTED,
          )
        )
      },
      LATER,
    )
}

private fun showFileDialog(
  titleKey: String,
  saving: Boolean,
  directory: File?,
  accepts: (String) -> Boolean = CityFileNames::isCityFile,
  proposed: String? = null,
): File? {
  val title = dialogTitle(titleKey).replace("…", "")
  val mode = if (saving) FileDialog.SAVE else FileDialog.LOAD
  val dialog = FileDialog(Frame.getFrames().firstOrNull { it.isShowing }, title, mode)
  dialog.setFilenameFilter { _, name -> accepts(name) }
  proposed?.let { dialog.file = it }
  startDirectory(directory, System.getProperty("os.name"), System.getProperty("user.home"))?.let {
    dialog.directory = it.path
  }
  dialog.isVisible = true
  val name = dialog.file ?: return null
  return File(dialog.directory, name)
}

/**
 * Where the dialog starts: [requested] if given. Otherwise Windows and macOS keep the folder they
 * remember, while the dialog of Linux would show the working directory, so it gets [home].
 */
internal fun startDirectory(requested: File?, os: String, home: String): File? =
  requested ?: if (os.startsWith("Windows") || os.startsWith("Mac")) null else File(home)
