package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.district.Districts
import micropolisj.presentation.client.minimap.DistrictShades
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE

/** The map of the districts. */
class MiniMapDistrictTest {
  @Test
  fun drawsTheShadesAndBordersOfTheDistricts() {
    val city = dividedMap()
    val shades = DistrictShades.shadesOf(Districts.divide(city.tiles()))
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(
          city,
          MapState.DISTRICT_OVERLAY,
          frame = null,
          modifier = Modifier.fillMaxSize(),
          // smoothing would blur the borders, so it must not apply to this map
          smoothOverlay = true,
          districts = shades,
        )
      }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }

    val drawn = ImageIO.read(ByteArrayInputStream(png.bytes))

    assertThat(GoldenImage.blended("minimap-district_overlay").mismatch(drawn)).isEmpty()
  }
}
