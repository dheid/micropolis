package micropolisj.presentation.compose.demand

import micropolisj.gameplay.CityListener
import micropolisj.gameplay.DemandView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.gameplay.view.DemandBrake

/** A demand with fixed valves that tells its listeners when the valves change. */
class FixedDemand(var res: Int, var com: Int, var ind: Int) : DemandView, CityEventSource {
  private val listeners: MutableList<CityListener> = mutableListOf()

  val listenerCount: Int
    get() = listeners.size

  override fun getResValve(): Int = res

  override fun getComValve(): Int = com

  override fun getIndValve(): Int = ind

  override fun isResCap(): Boolean = false

  override fun isComCap(): Boolean = false

  override fun isIndCap(): Boolean = false

  override fun getTotalPopulation(): Int = 0

  override fun getResBrake(): DemandBrake = DemandBrake.NONE

  override fun getComBrake(): DemandBrake = DemandBrake.NONE

  override fun getIndBrake(): DemandBrake = DemandBrake.NONE

  override fun subscribe(listener: CityListener) {
    listeners.add(listener)
  }

  override fun unsubscribe(listener: CityListener) {
    listeners.remove(listener)
  }

  fun change(newRes: Int) {
    res = newRes
    listeners.toList().forEach { it.demandChanged() }
  }
}
