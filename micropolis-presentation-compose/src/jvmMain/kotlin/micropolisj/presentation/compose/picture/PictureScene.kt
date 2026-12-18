package micropolisj.presentation.compose.picture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.jetbrains.skia.EncodedImageFormat

/** The tallest picture of a panel; the panels are far lower. */
private const val TALLEST_PANEL = 4096

/** Pictures show the light theme, as the Swing pictures did. */
private val THEME = InterfaceTheme.LIGHT

/**
 * Compose keeps observers that belong to the thread that first laid out a scene, so every picture
 * is drawn on this one thread, whichever thread asks for it.
 */
private val DRAWING_THREAD: ExecutorService = Executors.newSingleThreadExecutor { task ->
  Thread(task, "playtest-pictures").apply { isDaemon = true }
}

private fun <T> onDrawingThread(drawing: () -> T): T =
  try {
    DRAWING_THREAD.submit(Callable(drawing)).get()
  } catch (failed: ExecutionException) {
    throw failed.cause ?: failed
  }

/** The PNG file of [content] drawn without a window in a picture [width] by [height] pixels. */
internal fun renderPng(width: Int, height: Int, content: @Composable () -> Unit): ByteArray =
  onDrawingThread {
    draw(width, height, content)
  }

private fun draw(width: Int, height: Int, content: @Composable () -> Unit): ByteArray {
  val scene = ImageComposeScene(width = width, height = height, content = content)
  return try {
    checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }.bytes
  } finally {
    scene.close()
  }
}

/**
 * The PNG file of the panel [content] in [locale], [width] pixels wide and as high as the panel is,
 * but not lower than [minimumHeight].
 */
internal fun renderPanel(
  width: Int,
  minimumHeight: Int,
  locale: Locale,
  content: @Composable () -> Unit,
): ByteArray {
  var measured = 0
  val panel: @Composable (Modifier) -> Unit = { modifier ->
    CompositionLocalProvider(LocalGuiLocale provides locale) {
      MicropolisTheme(THEME) { Box(modifier.fillMaxWidth()) { content() } }
    }
  }
  return onDrawingThread {
    measure(width) { panel(Modifier.onSizeChanged { measured = it.height }) }
    draw(width, maxOf(measured, minimumHeight)) { panel(Modifier) }
  }
}

/** The PNG file of the panel [content] in [locale], [width] by [height] pixels. */
internal fun renderFixedPanel(
  width: Int,
  height: Int,
  locale: Locale,
  content: @Composable () -> Unit,
): ByteArray =
  renderPng(width, height) {
    CompositionLocalProvider(LocalGuiLocale provides locale) { MicropolisTheme(THEME, content) }
  }

// lays the content out in a scene that is too high for it, so that its height shows
private fun measure(width: Int, content: @Composable () -> Unit) {
  val scene = ImageComposeScene(width = width, height = TALLEST_PANEL, content = content)
  try {
    scene.render()
  } finally {
    scene.close()
  }
}
