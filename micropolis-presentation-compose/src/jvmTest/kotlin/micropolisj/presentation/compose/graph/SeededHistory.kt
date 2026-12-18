package micropolisj.presentation.compose.graph

import java.util.Random
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.statistics.History
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.graph.GraphBoard

/** A history of fixed numbers: every curve wanders from its own start with the same seed. */
internal fun seededHistory(): History {
  val history = History()
  history.cityTime = 4 * 12 * 130
  val random = Random(7)
  for (series in
    listOf(
      history.res,
      history.com,
      history.ind,
      history.money,
      history.crime,
      history.pollution,
    )) {
    var value = 40 + random.nextInt(80)
    for (position in series.indices.reversed()) {
      value = (value + random.nextInt(41) - 15).coerceAtLeast(0)
      series[position] = value
    }
  }
  return history
}

/** A board of the seeded history in a city that never announces a census. */
internal fun seededBoard(): GraphBoard = GraphBoard(seededHistory(), seededEvents())

/** The events of a city that never announces a census. */
internal fun seededEvents(): CityEventSource =
  object : CityEventSource {
    override fun subscribe(listener: CityListener) = Unit

    override fun unsubscribe(listener: CityListener) = Unit
  }
