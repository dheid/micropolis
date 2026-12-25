package micropolisj.presentation.compose.forecast

import java.util.Random
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.event.Sound
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkBoard
import micropolisj.presentation.client.chalk.ChalkPen
import micropolisj.presentation.client.forecast.ForecastOutcome
import micropolisj.presentation.client.forecast.PreviewMode
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.prompt.DemolitionWarning
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.client.tool.ToolController
import micropolisj.presentation.client.tool.ToolFeedback
import micropolisj.presentation.client.tool.ToolOutcome
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer

/** A map with tools on free land, whose forecasts never finish. */
internal class ForecastMap {
  val city = City(Random(1))
  val state = CityMapState(city.mapSource, 16, StoppedTimer)
  val previews: PreviewMode

  private val tools: ToolController

  init {
    val land = city.cityMap
    for (x in 0 until land.width) {
      for (y in 0 until land.height) {
        land.setTile(x, y, Char(0))
      }
    }
    city.budget.totalFunds = FUNDS
    previews =
      PreviewMode(
        { true },
        city.storage.checkpoints::capture,
        { _, _, _ -> CompletableFuture<ForecastOutcome>() },
        Runnable::run,
      )
    val outcome =
      ToolOutcome(
        city::getToolTarget,
        city::getCityMap,
        SilentFeedback,
        Consumer {},
        { DemolitionWarning(0, false) },
        Consumer {},
      )
    tools = ToolController(state.tools, city::getToolTarget, outcome, ChalkPen(ChalkBoard()))
    previews.connect(tools, outcome)
    val view = state.view
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, { true }, {})
    val pointer = MapPointer(view, tools, cursor, DragPan(view) { false }, {}, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
    state.previews = previews
    tools.setTool(MicropolisTool.POLICE)
  }

  fun previewAPoliceStation() {
    tools.beginAt(10, 10)
    tools.finishDrawing()
  }

  companion object {
    const val FUNDS: Int = 10_000
  }
}

private object SilentFeedback : ToolFeedback {
  override fun queried(x: Int, y: Int) = Unit

  override fun confirmDemolition(warning: DemolitionWarning): CompletionStage<Boolean> =
    CompletableFuture.completedFuture(true)

  override fun built() = Unit

  override fun message(message: MicropolisMessage) = Unit

  override fun sound(sound: Sound, location: CityLocation) = Unit

  override fun builtWith(tool: MicropolisTool, location: CityLocation) = Unit

  override fun strokeGrew(at: CityLocation) = Unit
}
