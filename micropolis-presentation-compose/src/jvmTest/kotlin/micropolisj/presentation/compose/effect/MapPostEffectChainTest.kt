package micropolisj.presentation.compose.effect

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SWAP =
  """
  uniform shader content;
  half4 main(float2 position) { return content.eval(position).bgra; }
  """

private const val INVERT =
  """
  uniform shader content;
  half4 main(float2 position) {
    half4 color = content.eval(position);
    return half4(1.0 - color.rgb, 1.0);
  }
  """

private const val MOVE_RIGHT =
  """
  uniform shader content;
  half4 main(float2 position) { return content.eval(position - float2(8.0, 0.0)); }
  """

/** Several post effects run one after the other, in the order of the list. */
class MapPostEffectChainTest {
  private fun pictureOf(vararg effects: String): IntArray =
    stripes(effects.map { MapPostEffect(it) }).buffer

  @Test
  fun `shows both of two effects`() {
    assertThat(pictureOf(SWAP, INVERT))
      .isNotEqualTo(pictureOf(SWAP))
      .isNotEqualTo(pictureOf(INVERT))
  }

  @Test
  fun `gives the same picture for effects that commute`() {
    assertThat(pictureOf(SWAP, INVERT)).isEqualTo(pictureOf(INVERT, SWAP))
  }

  @Test
  fun `runs the effects in the order of the list`() {
    assertThat(pictureOf(MOVE_RIGHT, INVERT)).isNotEqualTo(pictureOf(INVERT, MOVE_RIGHT))
  }
}
