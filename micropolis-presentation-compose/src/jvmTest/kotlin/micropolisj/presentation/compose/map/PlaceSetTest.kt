package micropolisj.presentation.compose.map

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The places of a map that have to be looked at again, as a set of numbers. */
class PlaceSetTest {
  private val places = PlaceSet(5)

  private fun held(): List<Int> = buildList { places.forEach { add(it) } }

  @Test
  fun `holds each place once`() {
    places.set(3, held = true)
    places.set(3, held = true)

    assertThat(held()).containsExactly(3)
  }

  @Test
  fun `forgets a place and keeps the others`() {
    places.set(1, held = true)
    places.set(3, held = true)
    places.set(4, held = true)

    places.set(1, held = false)

    assertThat(held()).containsExactlyInAnyOrder(3, 4)
  }

  @Test
  fun `forgetting a place it does not hold changes nothing`() {
    places.set(2, held = true)

    places.set(0, held = false)

    assertThat(held()).containsExactly(2)
  }
}
