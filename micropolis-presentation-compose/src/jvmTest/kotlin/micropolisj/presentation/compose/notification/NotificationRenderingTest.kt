package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.ByteArrayInputStream
import java.io.File
import java.util.Locale
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 400
private const val HEIGHT = 480
private val SHOTS = File("build/reports/compose-shots")
private val PLACE = CityLocation(30, 24)

/**
 * Renders the notification off screen in each theme at 100 % and 200 % and keeps the pictures in
 * `build/reports/compose-shots/`, so that a pull request can show them without starting the game.
 */
private val shower = PlaceShower(MiniMapModel(City(Random(1)).mapSource, FakeViewport()))

class NotificationRenderingTest {
  private fun render(
    theme: InterfaceTheme,
    zoom: Float,
    kind: String,
    open: (NotificationBoard) -> Unit,
  ): java.awt.image.BufferedImage {
    val png = draw(theme, zoom, board(open))
    SHOTS.mkdirs()
    File(SHOTS, "notification-$kind-$theme-${(zoom * 100).toInt()}.png").writeBytes(png)
    return ImageIO.read(ByteArrayInputStream(png))
  }

  private fun board(open: (NotificationBoard) -> Unit): NotificationBoard =
    NotificationBoard(City(Random(1)).mapSource, { false }) { GameMode.CLASSIC }.also(open)

  private fun draw(theme: InterfaceTheme, zoom: Float, board: NotificationBoard): ByteArray {
    val scene =
      ImageComposeScene(
        width = (WIDTH * zoom).toInt(),
        height = (HEIGHT * zoom).toInt(),
        density = Density(1f),
      ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          InterfaceScale(zoom) {
            NotificationScreen(board, shower, GraphicsSet.classic()) { theme }
          }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    return png
  }

  private fun alert(board: NotificationBoard) =
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)

  // without a place, so that no excerpt of the map could bring the same color by chance
  private fun alertWithoutPlace(board: NotificationBoard) =
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0)

  private fun colorsOf(image: java.awt.image.BufferedImage): Set<Int> =
    image
      .getRGB(0, 0, image.width, image.height, null, 0, image.width)
      .map { it and 0xFFFFFF }
      .toSet()

  @Test
  fun paintsTheBadgeOfAnAlertInTheAlertColorOfEachTheme() {
    val missing =
      InterfaceTheme.entries.filterNot {
        InterfaceColors.forTheme(it).getValue("Micropolis.notification.alert.background") in
          colorsOf(render(it, 1f, "alert", ::alertWithoutPlace))
      }

    assertThat(missing).isEmpty()
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val board = board(::alert)
    val here = draw(InterfaceTheme.LIGHT, 1f, board)

    assertThat(OtherThread.call { draw(InterfaceTheme.LIGHT, 1f, board) }).isEqualTo(here)
  }

  @Test
  fun growsWithTheInterfaceSize() {
    val image = render(InterfaceTheme.LIGHT, 2f, "alert", ::alert)

    assertThat(image.width).isEqualTo(WIDTH * 2)
  }
}
