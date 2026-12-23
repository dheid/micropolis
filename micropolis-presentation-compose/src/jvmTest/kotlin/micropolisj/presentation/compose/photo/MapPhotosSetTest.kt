package micropolisj.presentation.compose.photo

import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.gameplay.City
import micropolisj.presentation.client.photo.PhotoArea
import micropolisj.presentation.client.photo.PhotoFrame
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TEST_TERRAIN
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.testSet
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A photo shows the pictures of the set the map of the window draws from. */
class MapPhotosSetTest {
  init {
    registerGraphics()
  }

  private val state = CityMapState(City(Random(7)).mapSource, TILE, StoppedTimer)

  @Test
  fun `draws the tiles of the set of the map`() {
    state.graphics = testSet

    val png = MapPhotos(state).picture(PhotoFrame(PhotoArea(0, 0, 2, 2), PhotoScale.ONE, false))

    val image = ImageIO.read(ByteArrayInputStream(png))
    assertThat(image.getRGB(0, 0, image.width, image.height, null, 0, image.width))
      .containsOnly(TEST_TERRAIN)
  }
}
