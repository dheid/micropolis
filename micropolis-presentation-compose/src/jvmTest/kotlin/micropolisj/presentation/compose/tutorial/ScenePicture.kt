package micropolisj.presentation.compose.tutorial

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.nio.file.Files
import java.nio.file.Path
import javax.imageio.ImageIO
import org.jetbrains.skia.EncodedImageFormat

/**
 * What [content] draws in a scene of that size without a display, once it has settled; [name], if
 * given, keeps the picture under `build/rendering` for review.
 */
internal fun pictureOf(
  width: Int,
  height: Int,
  name: String? = null,
  content: @Composable () -> Unit,
): BufferedImage {
  val scene = ImageComposeScene(width, height, Density(1f), content = content)
  scene.render()
  val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
  scene.close()
  if (name != null) {
    val file = Path.of("build/rendering/$name.png")
    Files.createDirectories(file.parent)
    Files.write(file, png)
  }
  return ImageIO.read(ByteArrayInputStream(png))
}

/** Whether any pixel of the picture has that color. */
internal fun BufferedImage.shows(argb: Int): Boolean = count(argb) > 0

/** How many pixels of the picture have that color. */
internal fun BufferedImage.count(argb: Int): Int =
  getRGB(0, 0, width, height, null, 0, width).count { it == argb }
