package micropolisj.presentation.compose.picture

import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.util.Locale
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.differing
import micropolisj.presentation.compose.map.painted
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMNS = 40
private const val ROWS = 32
private const val MAGENTA = 0xFFFF00FF.toInt()

private fun decoded(png: ByteArray): BufferedImage = ImageIO.read(ByteArrayInputStream(png))

/** The pictures of the playtest, which the painter module draws a city with. */
class PlaytestPicturesTest {
  private val city = builtCity()
  private val section = MapSection(0, 0, COLUMNS, ROWS, TILE)

  @Test
  fun drawsTheMapAsTheSwingMapDid() {
    val drawn = decoded(PlaytestPictures.map(city.mapSource, section, null))

    assertThat(differing(drawn, painted(city, COLUMNS * TILE, ROWS * TILE))).isZero()
  }

  @Test
  fun drawsASectionAsLargeAsItsTiles() {
    val drawn = decoded(PlaytestPictures.map(city.mapSource, MapSection(3, 4, 10, 6, 8), null))

    assertThat(listOf(drawn.width, drawn.height)).containsExactly(80, 48)
  }

  @Test
  fun framesTheMarkedTileInMagenta() {
    val drawn =
      decoded(
        PlaytestPictures.map(city.mapSource, MapSection(10, 10, 8, 8, 8), CityLocation(12, 13))
      )

    assertThat(drawn.getRGB(2 * 8, 3 * 8)).isEqualTo(MAGENTA)
  }

  @Test
  fun drawsThreePixelsForEachTileOnTheMiniMap() {
    val drawn = decoded(PlaytestPictures.miniMap(city.mapSource, MapState.ALL))

    assertThat(drawn.width).isEqualTo(city.mapSource.tiles().width * 3)
  }

  @Test
  fun drawsTheSamePictureAgain() {
    assertThat(PlaytestPictures.miniMap(city.mapSource, MapState.ALL))
      .isEqualTo(PlaytestPictures.miniMap(city.mapSource, MapState.ALL))
  }

  @Test
  fun makesAnEmptyMessageLogOneLineHigh() {
    val drawn = decoded(PlaytestPictures.messages(MessageLog(), Locale.US))

    assertThat(drawn.height).isEqualTo(32)
  }

  @Test
  fun makesTheMessagesAsHighAsTheirLines() {
    val log = MessageLog()
    repeat(5) { log.append("line $it") }

    val drawn = decoded(PlaytestPictures.messages(log, Locale.US))

    assertThat(drawn.height).isGreaterThan(32 * 2)
  }
}
