package micropolisj.presentation.compose.photo

import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.presentation.client.photo.PhotoArea
import micropolisj.presentation.client.photo.PhotoBand
import micropolisj.presentation.client.photo.PhotoFrame
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CAPTION = "Springfield · 1994 · 23,400 people · City"
private const val MAP_HEIGHT = 12 * 16
private const val PAPER = 0xFFF4F1E8.toInt()

/** The band with the caption below the map picture. */
class MapCaptionTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  init {
    registerGraphics()
  }

  private val photos = MapPhotos(state)

  private fun frame(scale: PhotoScale = PhotoScale.ONE) =
    PhotoFrame(PhotoArea(14, 18, 24, 12), scale, false)

  private fun captioned(scale: PhotoScale = PhotoScale.ONE): PhotoFrame {
    val frame = frame(scale)
    return frame.with(PhotoBand(CAPTION, photos.bandHeight(CAPTION, frame)))
  }

  private fun picture(frame: PhotoFrame): BufferedImage =
    ImageIO.read(ByteArrayInputStream(photos.picture(frame)))

  private fun pixels(image: BufferedImage, height: Int): IntArray =
    image.getRGB(0, 0, image.width, height, null, 0, image.width)

  @Test
  fun `adds the band below the map`() {
    assertThat(picture(captioned()).height).isGreaterThan(MAP_HEIGHT)
  }

  @Test
  fun `leaves the map above the band as it is without a caption`() {
    val plain = pixels(picture(frame()), MAP_HEIGHT)

    assertThat(pixels(picture(captioned()), MAP_HEIGHT)).isEqualTo(plain)
  }

  @Test
  fun `fills the band with paper`() {
    val image = picture(captioned())

    assertThat(image.getRGB(0, image.height - 1)).isEqualTo(PAPER)
  }

  @Test
  fun `writes the caption into the band`() {
    val image = picture(captioned())

    val ink =
      (MAP_HEIGHT + 4 until image.height).sumOf { y ->
        (0 until image.width).count { x -> image.getRGB(x, y) and 0xFF < 0x80 }
      }
    assertThat(ink).isGreaterThan(100)
  }

  @Test
  fun `makes the band twice as high at twice the scale`() {
    val once = picture(captioned()).height - MAP_HEIGHT

    assertThat(picture(captioned(PhotoScale.TWO)).height - 2 * MAP_HEIGHT).isEqualTo(2 * once)
  }
}
