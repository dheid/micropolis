package micropolisj.presentation.compose.demand

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.demand.DemandBars
import micropolisj.presentation.compose.loadGameImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 39
private const val HEIGHT = 47

/** The gauge must look as the classic indicator did; the pictures were drawn by it. */
class DemandPictureRenderingTest {
  @Test fun drawsLowDemandAsTheClassicIndicatorDid() = check("low", FixedDemand(-800, -400, -1600))

  @Test
  fun drawsBalancedDemandAsTheClassicIndicatorDid() = check("balanced", FixedDemand(300, -300, 0))

  @Test fun drawsHighDemandAsTheClassicIndicatorDid() = check("high", FixedDemand(1500, 900, 1200))

  private fun check(name: String, demand: FixedDemand) {
    val expected =
      ImageIO.read(checkNotNull(javaClass.getResourceAsStream("/demand/$name.png")) { name })

    val drawn = render(demand)

    assertThat(differing(drawn, expected)).isZero()
  }

  private fun differing(first: BufferedImage, second: BufferedImage): Int =
    (0 until HEIGHT).sumOf { y ->
      (0 until WIDTH).count { x -> first.getRGB(x, y) != second.getRGB(x, y) }
    }

  private fun render(demand: FixedDemand): BufferedImage {
    val background = loadGameImage("/game-images/icons/demandg.png")
    val colors = DemandColors.forTheme(InterfaceTheme.LIGHT)
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        DemandPicture(DemandBars.barsOf(demand), background, colors)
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
