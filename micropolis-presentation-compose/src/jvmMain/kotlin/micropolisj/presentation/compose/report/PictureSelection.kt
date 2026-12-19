package micropolisj.presentation.compose.report

import java.awt.Image
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException

/** A picture on the clipboard. */
internal class PictureSelection(private val picture: Image) : Transferable {
  override fun getTransferDataFlavors(): Array<DataFlavor> = arrayOf(DataFlavor.imageFlavor)

  override fun isDataFlavorSupported(flavor: DataFlavor): Boolean = flavor == DataFlavor.imageFlavor

  override fun getTransferData(flavor: DataFlavor): Any =
    if (isDataFlavorSupported(flavor)) picture else throw UnsupportedFlavorException(flavor)
}
