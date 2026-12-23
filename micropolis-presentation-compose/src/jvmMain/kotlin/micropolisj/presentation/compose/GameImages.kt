package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import micropolisj.presentation.client.maplook.GraphicsSet
import org.jetbrains.skia.Image

/**
 * The game image at [resource], for example `/game-images/icons/icdozr.png`, from the JAR resources
 * of micropolis-foundation, which Swing reads as well.
 */
public fun loadGameImage(resource: String): ImageBitmap {
  val stream = checkNotNull(GameImagesAnchor::class.java.getResourceAsStream(resource)) { resource }
  return Image.makeFromEncoded(stream.use { it.readBytes() }).toComposeImageBitmap()
}

/**
 * The picture [file] of the [kind], for example `tiles`, as the [set] has it, else the classic one.
 * It fails if there is neither.
 */
public fun loadGameImage(set: GraphicsSet, kind: String, file: String): ImageBitmap =
  loadGamePicture(set, kind, file).image

/** Like [loadGameImage], with the resolution of the picture. */
internal fun loadGamePicture(set: GraphicsSet, kind: String, file: String): GamePicture =
  checkNotNull(findGamePicture(set, kind, file)) { "No picture $kind/$file" }

/**
 * The icon at [resource] as the [set] has it, else the classic one. A picture outside of the icons
 * is the same in every set.
 */
internal fun loadIcon(set: GraphicsSet, resource: String): ImageBitmap =
  if (resource.startsWith(ICONS)) {
    loadGameImage(set, "icons", resource.removePrefix(ICONS))
  } else {
    loadGameImage(resource)
  }

/** Like [loadGamePicture], but none if neither the [set] nor the classic set has the picture. */
internal fun findGamePicture(set: GraphicsSet, kind: String, file: String): GamePicture? =
  set
    .candidates(kind, file)
    .firstOrNull { GameImagesAnchor::class.java.getResource(it) != null }
    ?.let { GamePicture(loadGameImage(it), set.tileSizeOf(it), set.isAveraged) }

private const val ICONS = "/game-images/icons/"

private object GameImagesAnchor
