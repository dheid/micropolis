package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val TICKS = 500

/** The police overlay of a road-bound station follows its roads (#394). */
class RoadCoverageRenderingTest {
  @Test
  fun drawsThePoliceCoverageAlongTheRoads() {
    val drawn = render(townWithStation().mapSource)

    assertThat(GoldenImage.blended("minimap-police-along-roads").mismatch(drawn)).isEmpty()
  }

  private fun townWithStation(): City {
    val city = City(Random(1))
    city.settings.setMode(GameMode.MODERN)
    city.budget.totalFunds = 1_000_000
    build(city, MicropolisTool.POLICE, 20, 50)
    for (x in 19..60) build(city, MicropolisTool.ROADS, x, 48)
    for (y in 49..80) build(city, MicropolisTool.ROADS, 36, y)
    repeat(TICKS) { city.simulation.step().animate() }
    return city
  }

  private fun build(city: City, tool: MicropolisTool, x: Int, y: Int) {
    tool.beginStroke(city.toolTarget, x, y).apply()
  }

  private fun render(city: MapSource): java.awt.image.BufferedImage {
    val scene =
      ImageComposeScene(
        width = city.tiles().width * MiniMapScene.TILE_SIZE,
        height = city.tiles().height * MiniMapScene.TILE_SIZE,
      ) {
        MiniMapPicture(
          city,
          MapState.POLICE_OVERLAY,
          frame = null,
          modifier = Modifier.fillMaxSize(),
        )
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
