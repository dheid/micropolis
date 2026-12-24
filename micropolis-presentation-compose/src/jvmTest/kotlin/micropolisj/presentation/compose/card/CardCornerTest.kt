package micropolisj.presentation.compose.card

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val GAP = 10f
private val ROOM = IntSize(800, 700)
private val CARD = IntSize(500, 200)

/** A card leaves the place free that it tells about, wherever that is on the map. */
class CardCornerTest {
  private fun cornerFor(x: Int, y: Int, card: IntSize = CARD): IntOffset =
    cardCorner(Rect(Offset(x.toFloat(), y.toFloat()), Size(20f, 20f)), card, ROOM, GAP)

  @Test
  fun liesRightOfThePlace() {
    assertThat(cornerFor(100, 340)).isEqualTo(IntOffset(130, 250))
  }

  @Test
  fun liesLeftWhereTheRightHasNoRoom() {
    assertThat(cornerFor(700, 340)).isEqualTo(IntOffset(190, 250))
  }

  @Test
  fun liesBelowWhereNeitherSideHasRoom() {
    assertThat(cornerFor(390, 340)).isEqualTo(IntOffset(150, 370))
  }

  @Test
  fun liesAboveWhereThePlaceIsAtTheBottomToo() {
    assertThat(cornerFor(390, 600)).isEqualTo(IntOffset(150, 390))
  }

  @Test
  fun staysOnTheMap() {
    assertThat(cornerFor(100, 0)).isEqualTo(IntOffset(130, 0))
  }

  @Test
  fun coversAsLittleAsItCanWhereNothingIsFree() {
    // to the left it would end 10 pixels into the place, elsewhere it would cover all of it
    assertThat(cornerFor(490, 340, IntSize(500, 600))).isEqualTo(IntOffset(0, 50))
  }
}
