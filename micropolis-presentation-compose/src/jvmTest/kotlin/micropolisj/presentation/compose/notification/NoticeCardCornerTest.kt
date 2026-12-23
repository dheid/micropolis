package micropolisj.presentation.compose.notification

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.ByteArrayInputStream
import java.util.Locale
import javax.imageio.ImageIO
import kotlin.random.Random
import kotlin.random.asJavaRandom
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SCENE_WIDTH = 440
private const val SCENE_HEIGHT = 720

// the card stands this far from the top and the right of its box
private const val INSET = 8
private const val OPAQUE_ALPHA = 0xFF

class NoticeCardCornerTest {
  private val city = City(Random(1).asJavaRandom())
  private val board =
    NotificationBoard(city.mapSource, { false }) { GameMode.CLASSIC }
      .also { it.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0) }

  private fun cornerAlpha(theme: InterfaceTheme): Int {
    val shower = PlaceShower(MiniMapModel(city.mapSource, FakeViewport()))
    val scene =
      ImageComposeScene(SCENE_WIDTH, SCENE_HEIGHT, Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          NoticeCard(board, shower, { theme }, GraphicsSet.classic())
        }
      }
    scene.render()
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    return ImageIO.read(ByteArrayInputStream(png)).getRGB(SCENE_WIDTH - INSET - 1, INSET) ushr 24
  }

  @Test
  fun leavesTheRoundedCornersToWhatLiesBelow() {
    assertThat(InterfaceTheme.entries.map { cornerAlpha(it) }).allSatisfy {
      assertThat(it).isLessThan(OPAQUE_ALPHA)
    }
  }
}
