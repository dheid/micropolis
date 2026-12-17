package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

/**
 * The game image at [resource], for example `/game-images/icons/icdozr.png`, from the JAR resources
 * of micropolis-foundation, which Swing reads as well.
 */
public fun loadGameImage(resource: String): ImageBitmap {
  val stream = checkNotNull(GameImagesAnchor::class.java.getResourceAsStream(resource)) { resource }
  return Image.makeFromEncoded(stream.use { it.readBytes() }).toComposeImageBitmap()
}

private object GameImagesAnchor
