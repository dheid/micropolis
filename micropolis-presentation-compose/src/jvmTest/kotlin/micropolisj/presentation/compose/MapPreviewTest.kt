package micropolisj.presentation.compose

import androidx.compose.ui.ImageComposeScene
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.gameplay.scenario.Scenario
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.scenario.ShippedScenario
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 360
private const val HEIGHT = 300

class MapPreviewTest {
  private fun render(scenario: Scenario): java.awt.image.BufferedImage {
    val tiles = ShippedScenario.previewTiles(scenario)
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) { MapPreview(tiles, GraphicsSet.classic()) }
    val bytes = scene.render().encodeToData(EncodedImageFormat.PNG)!!.bytes
    scene.close()
    return ImageIO.read(ByteArrayInputStream(bytes))
  }

  @Test
  fun coversTheWholeMapWithOpaqueTiles() {
    val image = render(Scenario.BOSTON)

    val transparent =
      (0 until HEIGHT).sumOf { y ->
        (0 until WIDTH).count { x -> image.getRGB(x, y) ushr 24 != 0xFF }
      }

    assertThat(transparent).isZero()
  }

  @Test
  fun showsADifferentPictureForEachCity() {
    val boston = render(Scenario.BOSTON)
    val tokyo = render(Scenario.TOKYO)

    val differing =
      (0 until HEIGHT).sumOf { y ->
        (0 until WIDTH).count { x -> boston.getRGB(x, y) != tokyo.getRGB(x, y) }
      }

    assertThat(differing).isPositive()
  }
}
