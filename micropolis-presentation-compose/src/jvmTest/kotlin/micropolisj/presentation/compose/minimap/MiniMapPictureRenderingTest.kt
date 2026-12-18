package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.testing.GoldenImage
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE

/** The small map draws each view of the same city as its stored picture. */
class MiniMapPictureRenderingTest {
  @Test fun drawsAllZones() = check("all", MapState.ALL)

  @Test fun drawsResidential() = check("residential", MapState.RESIDENTIAL)

  @Test fun drawsCommercial() = check("commercial", MapState.COMMERCIAL)

  @Test fun drawsIndustrial() = check("industrial", MapState.INDUSTRIAL)

  @Test fun drawsTransport() = check("transport", MapState.TRANSPORT)

  @Test fun drawsThePowerGrid() = check("power_overlay", MapState.POWER_OVERLAY)

  @Test fun drawsTraffic() = check("traffic_overlay", MapState.TRAFFIC_OVERLAY)

  @Test fun drawsLandValue() = check("landvalue_overlay", MapState.LANDVALUE_OVERLAY)

  @Test fun drawsCrime() = check("crime_overlay", MapState.CRIME_OVERLAY)

  @Test fun drawsPollution() = check("pollute_overlay", MapState.POLLUTE_OVERLAY)

  @Test fun drawsGrowth() = check("growthrate_overlay", MapState.GROWTHRATE_OVERLAY)

  @Test
  fun drawsTheSameOnAnotherThread() {
    val city = goldenMap()
    val here = pixels(render(city, MapState.ALL))

    assertThat(OtherThread.call { pixels(render(city, MapState.ALL)) }).isEqualTo(here)
  }

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)

  private fun check(name: String, state: MapState) {
    val drawn = render(goldenMap(), state)

    assertThat(GoldenImage("minimap-$name").mismatch(drawn)).isEmpty()
  }

  private fun render(city: MapSource, state: MapState): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(city, state, frame = null, modifier = Modifier.fillMaxSize())
      }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
