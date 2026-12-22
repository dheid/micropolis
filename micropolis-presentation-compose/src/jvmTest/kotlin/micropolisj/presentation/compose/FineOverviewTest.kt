package micropolisj.presentation.compose

import androidx.compose.ui.graphics.toPixelMap
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.QUARTERS
import micropolisj.presentation.compose.map.emptyFineSet
import micropolisj.presentation.compose.map.fineSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The overview of a map reads the sheets of a set of 32 pixels. */
class FineOverviewTest {
  init {
    registerGraphics()
  }

  private fun overview(set: GraphicsSet): PixelGrid =
    mapOverview(City(Random(7)).mapSource.tiles(), set)

  @Test
  fun showsTheQuartersOfAFineTileInItsCorners() {
    val pixels =
      overview(fineSet).toImageBitmap().toPixelMap(0, 0, OVERVIEW_TILE, OVERVIEW_TILE).buffer

    assertThat(listOf(pixels[0], pixels[2], pixels[6], pixels[8])).isEqualTo(QUARTERS)
  }

  @Test
  fun looksTheSameFromClassicSheetsInAFineSet() {
    assertThat(overview(emptyFineSet).toImageBitmap().toPixelMap().buffer)
      .isEqualTo(overview(GraphicsSet.classic()).toImageBitmap().toPixelMap().buffer)
  }
}
