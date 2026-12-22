package micropolisj.presentation.compose.photo

import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.photo.PhotoArea
import micropolisj.presentation.client.photo.PhotoFrame
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The picture of a modern city shows the still plume, because it draws no moving smoke. */
class MapPhotosSmokeTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  init {
    registerGraphics()
    state.graphics = GraphicsSet.modern()
    state.chimneySmoke = true
    state.particlesRunning = true
  }

  @Test
  fun `shows a plume over a working chimney, though the smoke moves in the window`() {
    // the coal power plant and the bare land above it
    val frame = PhotoFrame(PhotoArea(16, 20, 10, 10), PhotoScale.ONE, false)
    val image = ImageIO.read(ByteArrayInputStream(MapPhotos(state).picture(frame)))
    // the row of tiles above the plant, which holds more than one color only with a plume
    val above = image.getRGB(2 * TILE, 2 * TILE, 6 * TILE, TILE, null, 0, 6 * TILE)
    val bare = image.getRGB(0, 0, 6 * TILE, TILE, null, 0, 6 * TILE)

    assertThat(above).isNotEqualTo(bare)
  }
}
