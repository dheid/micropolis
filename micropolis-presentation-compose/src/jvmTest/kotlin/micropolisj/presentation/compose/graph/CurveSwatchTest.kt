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
      ImageComposeScene(width = 28, height = 3, density = Density(1f)) {
        CurveSwatch(data, Color.Black)
      }
    val pixels = scene.render().toComposeImageBitmap().toPixelMap()
    scene.close()
    return (0 until 28).map { pixels[it, 1].alpha > 0.5f }
  }

  @Test
  fun tellsTheCurvesApartWithoutColor() {
    assertThat(GraphData.entries.map { pattern(it) }).doesNotHaveDuplicates()
  }
}
