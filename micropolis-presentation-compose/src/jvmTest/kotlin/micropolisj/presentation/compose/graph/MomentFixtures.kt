package micropolisj.presentation.compose.graph

import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.gameplay.statistics.History
import micropolisj.presentation.client.graph.GraphBoard

// weeks before the newest census of the seeded history, a quarter of the short range
internal const val QUARTER_AGO = 120

/** A board of a modern city whose chronicle holds [moments], given as weeks ago. */
internal fun momentBoard(
  vararg moments: Pair<ChronicleEvent, Int>,
  history: History = seededHistory(),
): GraphBoard {
  for ((event, weeksAgo) in moments) {
    history.chronicle.enter(event, history.cityTime - weeksAgo)
  }
  return GraphBoard(history, seededEvents()) { true }
}
