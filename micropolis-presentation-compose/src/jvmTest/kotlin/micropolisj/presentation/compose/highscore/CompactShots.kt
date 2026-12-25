package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.Themed
import micropolisj.presentation.compose.dialog.DialogFrame
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

private const val DIALOG = "dialog"
private const val SCREEN_WIDTH = 1280
private const val SCREEN_HEIGHT = 800
private val SHOTS = File("build/reports/compose-shots")

/**
 * The size of the dialog [content] at 100 % once [act] has brought it into the wanted state,
 * without the title bar of the system. Its picture is kept as `highscore-[name].png` beside those
 * of the other dialogs.
 */
@OptIn(ExperimentalTestApi::class)
internal fun sizeOfDialog(
  name: String,
  content: @Composable () -> Unit,
  act: ComposeUiTest.() -> Unit = {},
): IntSize {
  var size = IntSize.Zero
  runDesktopComposeUiTest(SCREEN_WIDTH, SCREEN_HEIGHT) {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        DialogFrame(DpSize(SCREEN_WIDTH.dp, SCREEN_HEIGHT.dp), onPreferredSize = { size = it }) {
          Box(Modifier.testTag(DIALOG)) { Themed(InterfaceTheme.LIGHT, 1f, content) }
        }
      }
    }
    act()
    waitForIdle()
    val picture = Image.makeFromBitmap(onNodeWithTag(DIALOG).captureToImage().asSkiaBitmap())
    SHOTS.mkdirs()
    File(SHOTS, "highscore-$name.png")
      .writeBytes(checkNotNull(picture.encodeToData(EncodedImageFormat.PNG)).bytes)
  }
  return size
}
