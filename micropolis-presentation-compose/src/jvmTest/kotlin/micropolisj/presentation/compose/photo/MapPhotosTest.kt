package micropolisj.presentation.compose.photo

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkPen
import micropolisj.presentation.client.chalk.ChalkPoint
import micropolisj.presentation.client.photo.PhotoArea
import micropolisj.presentation.client.photo.PhotoFrame
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.motion.HazeLook
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.junit.jupiter.api.Test

/** The picture of the city that photo mode saves, drawn off screen with the effects switched on. */
class MapPhotosTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  init {
    // Compose registers its graphics with the first scene; a layer made before it fails
    ImageComposeScene(1, 1) {}.close()
  }

  private val photos = MapPhotos(state)
  private val area = PhotoArea(14, 18, 24, 12)

  private fun shot(
    scale: PhotoScale = PhotoScale.ONE,
    chalk: Boolean = false,
    of: PhotoArea = area,
  ): BufferedImage =
    ImageIO.read(ByteArrayInputStream(photos.picture(PhotoFrame(of, scale, chalk))))

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, image.width, image.height, null, 0, image.width)

  @Test
  fun `draws the tiles of the city as a golden image`() {
    assertThat(GoldenImage("photo-city").mismatch(shot())).isEmpty()
  }

  @Test
  fun `draws an effect that is switched on as a golden image`() {
    state.tiltShift = true

    assertThat(GoldenImage("photo-city-tilt-shift").mismatch(shot())).isEmpty()
  }

  @Test
  fun `draws an effect that is switched off without it`() {
    val without = pixels(shot())
    state.tiltShift = true

    assertThat(pixels(shot())).isNotEqualTo(without)
  }

  @Test
  fun `leaves out the heat haze of the window, which lies over the places of its own view`() {
    val without = pixels(shot())
    val hot =
      Image.makeRaster(
        ImageInfo(1, 1, ColorType.ALPHA_8, ColorAlphaType.PREMUL),
        byteArrayOf(-1),
        1,
      )
    state.heatHazeEffect.look = HazeLook(hot, 0f, 0f, 16f, 0)
    state.showHeatHaze(true)

    assertThat(pixels(shot())).isEqualTo(without)
  }

  @Test
  fun `is as large as the frame says`() {
    assertThat(shot(PhotoScale.TWO).width).isEqualTo(24 * 16 * 2)
  }

  @Test
  fun `shows no tool cursor`() {
    val without = pixels(shot())
    state.tools.showCursor(CityRect(16, 20, 3, 3), null, emptySet())

    assertThat(pixels(shot())).isEqualTo(without)
  }

  @Test
  fun `shows the chalk only when the frame asks for it`() {
    val pen = ChalkPen(state.chalk)
    pen.take(MicropolisTool.CHALK)
    pen.down(ChalkPoint.centreOf(16, 20))
    pen.moveTo(ChalkPoint.centreOf(20, 22))
    pen.lift()
    val without = pixels(shot(chalk = false))

    assertThat(pixels(shot(chalk = true))).isNotEqualTo(without)
  }

  @Test
  fun `keeps the picture clear of the haze and clouds that belong to a view far out`() {
    val without = pixels(shot())
    state.highClouds = true

    assertThat(pixels(shot())).isEqualTo(without)
  }

  @Test
  fun `knows the whole map`() {
    assertThat(photos.wholeMap()).isEqualTo(PhotoArea(0, 0, 120, 100))
  }

  @Test
  fun `knows the tiles that the view shows`() {
    state.view.resize(640, 480)

    assertThat(photos.visibleTiles()).isEqualTo(PhotoArea(0, 0, 40, 30))
  }
}
