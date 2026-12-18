package micropolisj.presentation.compose.graph

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import micropolisj.presentation.client.graph.GraphData
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CurveSwatchTest {
  private fun pattern(data: GraphData): List<Boolean> {
    val scene =
      ImageComposeScene(width = 12, height = 4, density = Density(1f)) {
        CurveSwatch(data, Color.Black)
      }
    val pixels = scene.render().toComposeImageBitmap().toPixelMap()
    scene.close()
    return (0 until 12).map { pixels[it, 2].alpha > 0.5f }
  }

  @Test
  fun tellsTheCurvesApartWithoutColor() {
    assertThat(GraphData.entries.map { pattern(it) }).doesNotHaveDuplicates()
  }
}
