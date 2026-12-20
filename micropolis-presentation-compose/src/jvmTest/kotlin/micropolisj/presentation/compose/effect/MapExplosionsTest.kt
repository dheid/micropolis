package micropolisj.presentation.compose.effect

import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.compose.map.ExplosionSpriteStub
import micropolisj.presentation.compose.map.HoveringSprite
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The map notices each explosion once. */
class MapExplosionsTest {
  private val explosions = MapExplosions()

  @Test
  fun `notes where a new explosion is`() {
    explosions.moved(ExplosionSpriteStub(40, 56))

    assertThat(explosions.last).isEqualTo(IntOffset(40, 56))
  }

  @Test
  fun `counts an explosion that already shows its second image when it is reported first`() {
    explosions.moved(ExplosionSpriteStub(40, 56, shown = 2))

    assertThat(explosions.version).isEqualTo(1)
  }

  @Test
  fun `counts an explosion once`() {
    val explosion = ExplosionSpriteStub(40, 56, shown = 2)
    explosions.moved(explosion)

    explosions.moved(explosion)

    assertThat(explosions.version).isEqualTo(1)
  }

  @Test
  fun `ignores an explosion that is half over`() {
    explosions.moved(ExplosionSpriteStub(40, 56, shown = 3))

    assertThat(explosions.version).isZero()
  }

  @Test
  fun `ignores another sprite`() {
    explosions.moved(HoveringSprite(SpriteKind.AIR, 1, 16))

    assertThat(explosions.version).isZero()
  }
}
