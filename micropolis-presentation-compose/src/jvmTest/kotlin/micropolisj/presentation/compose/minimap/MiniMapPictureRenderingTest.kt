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
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE

/** The map must look as the Swing map did; its pictures were drawn by it for the same city. */
class MiniMapPictureRenderingTest {
  @Test fun drawsAllZonesAsTheSwingMapDid() = check("all", MapState.ALL)

  @Test fun drawsResidentialAsTheSwingMapDid() = check("residential", MapState.RESIDENTIAL)

  @Test fun drawsCommercialAsTheSwingMapDid() = check("commercial", MapState.COMMERCIAL)

  @Test fun drawsIndustrialAsTheSwingMapDid() = check("industrial", MapState.INDUSTRIAL)

  @Test fun drawsTransportAsTheSwingMapDid() = check("transport", MapState.TRANSPORT)

  @Test fun drawsThePowerGridAsTheSwingMapDid() = check("power_overlay", MapState.POWER_OVERLAY)

  @Test fun drawsTrafficAsTheSwingMapDid() = check("traffic_overlay", MapState.TRAFFIC_OVERLAY)

  @Test
  fun drawsLandValueAsTheSwingMapDid() = check("landvalue_overlay", MapState.LANDVALUE_OVERLAY)

  @Test fun drawsCrimeAsTheSwingMapDid() = check("crime_overlay", MapState.CRIME_OVERLAY)

  @Test fun drawsPollutionAsTheSwingMapDid() = check("pollute_overlay", MapState.POLLUTE_OVERLAY)

  @Test fun drawsGrowthAsTheSwingMapDid() = check("growthrate_overlay", MapState.GROWTHRATE_OVERLAY)

  private fun check(name: String, state: MapState) {
    val expected =
      ImageIO.read(checkNotNull(javaClass.getResourceAsStream("/minimap/$name.png")) { name })

    val drawn = render(goldenMap(), state)

    assertThat(differing(drawn, expected)).isZero()
  }

  private fun differing(first: BufferedImage, second: BufferedImage): Int =
    (0 until HEIGHT).sumOf { y ->
      (0 until WIDTH).count { x -> first.getRGB(x, y) != second.getRGB(x, y) }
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
