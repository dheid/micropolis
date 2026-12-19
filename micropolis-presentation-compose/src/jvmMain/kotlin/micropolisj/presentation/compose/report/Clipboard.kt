package micropolisj.presentation.compose.report

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/** Puts [text] on the clipboard of the system. */
internal fun copyText(text: String) {
  Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
}

/** Puts [picture] on the clipboard of the system, to be pasted into the form. */
internal fun copyPicture(picture: ImageBitmap) {
  Toolkit.getDefaultToolkit()
    .systemClipboard
    .setContents(PictureSelection(picture.toAwtImage()), null)
}

/** [picture] as the bytes of a PNG file. */
internal fun pngOf(picture: ImageBitmap): ByteArray {
  val bytes = ByteArrayOutputStream()
  ImageIO.write(picture.toAwtImage(), "png", bytes)
  return bytes.toByteArray()
}
