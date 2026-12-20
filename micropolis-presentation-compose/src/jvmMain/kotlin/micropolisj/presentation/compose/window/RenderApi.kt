package micropolisj.presentation.compose.window

import java.awt.Component
import java.awt.Container
import org.jetbrains.skiko.SkiaLayer

private const val UNKNOWN_API = "UNKNOWN"
private const val SOFTWARE_PREFIX = "SOFTWARE"

/** The first component of [type] below [container], searching depth first, or null. */
internal fun <T : Component> firstComponent(container: Container, type: Class<T>): T? {
  for (child in container.components) {
    if (type.isInstance(child)) {
      return type.cast(child)
    }
    if (child is Container) {
      firstComponent(child, type)?.let {
        return it
      }
    }
  }
  return null
}

/** The name of the graphics API that draws [window] (`GraphicsApi` of Skiko), or `UNKNOWN`. */
internal fun renderApiOf(window: Container): String =
  firstComponent(window, SkiaLayer::class.java)?.renderApi?.name ?: UNKNOWN_API

/** The details Skiko reports about the renderer of [window], on one line; empty without one. */
internal fun renderInfoOf(window: Container): String =
  firstComponent(window, SkiaLayer::class.java)?.renderInfo?.lines()?.joinToString(", ") ?: ""

/** Whether [api] is drawn by a GPU: neither `UNKNOWN` nor a software renderer. */
internal fun drawsWithGpu(api: String): Boolean =
  api != UNKNOWN_API && !api.startsWith(SOFTWARE_PREFIX)
