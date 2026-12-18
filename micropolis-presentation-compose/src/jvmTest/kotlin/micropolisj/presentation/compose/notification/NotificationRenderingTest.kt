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
import micropolisj.gameplay.ZoneStatus
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 260
private const val HEIGHT = 380
private val SHOTS = File("build/reports/compose-shots")
private val PLACE = CityLocation(30, 24)

/**
 * Renders the notification off screen in each theme at 100 % and 200 % and keeps the pictures in
 * `build/reports/compose-shots/`, so that a pull request can show them without starting the game.
 */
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
    NotificationBoard(City(Random(1)).mapSource).also(open)

  private fun draw(theme: InterfaceTheme, zoom: Float, board: NotificationBoard): ByteArray {
    val scene =
      ImageComposeScene(
        width = (WIDTH * zoom).toInt(),
        height = (HEIGHT * zoom).toInt(),
        density = Density(1f),
      ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          InterfaceScale(zoom) { NotificationScreen(board) { theme } }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    return png
  }

  private fun alert(board: NotificationBoard) =
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)

  private fun query(board: NotificationBoard) {
    val zone = ZoneStatus()
    zone.building = 10
    zone.popDensity = 2
    zone.landValue = 6
    zone.crimeLevel = 10
    zone.pollution = 15
    zone.growthRate = 18
    board.showZoneStatus(PLACE.x, PLACE.y, zone)
  }

  @Test
  fun paintsTheHeadingOfAnAlertInTheAlertColorOfEachTheme() {
    val headings =
      InterfaceTheme.entries.associateWith {
        render(it, 1f, "alert", ::alert).getRGB(2, 2) and 0xFFFFFF
      }

    assertThat(headings)
      .isEqualTo(
        InterfaceTheme.entries.associateWith {
          InterfaceColors.forTheme(it).getValue("Micropolis.notification.alert.background")
        }
      )
  }

  @Test
  fun paintsTheHeadingOfAQueryInTheQueryColor() {
    val heading = render(InterfaceTheme.LIGHT, 1f, "query", ::query).getRGB(2, 2) and 0xFFFFFF

    assertThat(heading)
      .isEqualTo(
        InterfaceColors.forTheme(InterfaceTheme.LIGHT)
          .getValue("Micropolis.notification.query.background")
      )
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val board = board(::query)
    val here = draw(InterfaceTheme.LIGHT, 1f, board)

    assertThat(OtherThread.call { draw(InterfaceTheme.LIGHT, 1f, board) }).isEqualTo(here)
  }

  @Test
  fun growsWithTheInterfaceSize() {
    val image = render(InterfaceTheme.LIGHT, 2f, "alert", ::alert)

    assertThat(image.width).isEqualTo(WIDTH * 2)
  }
}
