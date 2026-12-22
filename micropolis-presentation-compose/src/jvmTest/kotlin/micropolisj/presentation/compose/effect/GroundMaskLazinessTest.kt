package micropolisj.presentation.compose.effect

import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A mask costs nothing as long as no shader asks for it, because most effects may be off. */
class GroundMaskLazinessTest {
  private var reads = 0
  private val tiles = AnimatedTiles(builtCity().mapSource.tiles())
  private val mask = GroundMask(tiles, MapMotion(StoppedTimer) {}) { reads++ }

  @Test
  fun `reads no tile before the first picture`() {
    mask.markAll()
    mask.mark(1, 1)

    assertThat(reads).isZero()
  }

  @Test
  fun `reads every tile once for the first picture`() {
    mask.markAll()
    mask.picture()

    assertThat(reads).isEqualTo(tiles.width * tiles.height)
  }
}
