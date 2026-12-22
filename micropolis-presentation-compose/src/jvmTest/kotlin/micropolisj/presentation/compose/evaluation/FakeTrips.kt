package micropolisj.presentation.compose.evaluation

import java.util.OptionalInt
import micropolisj.gameplay.view.TripStatistics

/** The trips of a city whose last two years ended with the given shares. */
internal class FakeTrips(percent: Int?, before: Int?) : TripStatistics {
  private val last = percent?.let { OptionalInt.of(it) } ?: OptionalInt.empty()
  private val earlier = before?.let { OptionalInt.of(it) } ?: OptionalInt.empty()

  override fun getArrivedPercent(): OptionalInt = last

  override fun getArrivedPercentBefore(): OptionalInt = earlier

  override fun getTripsWithoutDestination(): Int = 0

  override fun getTripsWithoutRoad(): Int = 0
}
