package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class MiniMapUnknownTileTest {
  @Test
  fun `a number without a tile looks like dirt`() {
    registerGraphics()
    val images = MiniMapTileImages(TileFrames.load())

    assertThat(images.of(1028)).isEqualTo(images.of(TileConstants.DIRT.code))
  }
}
