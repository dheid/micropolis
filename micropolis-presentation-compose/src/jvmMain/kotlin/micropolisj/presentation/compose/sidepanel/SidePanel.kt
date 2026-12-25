package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.Chronicle
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.bestcity.BestCityRow
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.MeasuredCity
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.layout.WindowViews
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.scenario.ScenarioCardBoard
import micropolisj.presentation.client.scenario.ScenarioCardDisplay
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.evaluation.PlayerMeasures
import micropolisj.presentation.compose.evaluation.ShownMeasures
import micropolisj.presentation.compose.notification.NoticeCard

/**
 * The width the side panel would like at an interface size of 100 %, in which the whole panel fits
 * a window of 1920 x 1080 pixels without scrolling.
 */
internal const val SIDE_PANEL_WIDTH: Int = 340

/**
 * The panel right of the map: the mini map of [views], the messages of [messages], the evaluation
 * and the chronicle given to [setCity], and the notice of [board] as a card over the map, at the
 * interface size [zoom]; the window lays it out beside the map, [SIDE_PANEL_WIDTH] wide.
 */
public class SidePanel(
  /** What the window and its menu can show beside the map. */
  public val views: WindowViews,
  private val messages: MessageLog,
  private val board: NotificationBoard,
  theme: InterfaceTheme,
  zoom: Float,
  private val measures: PlayerMeasures,
) : Appearance {
  /** How the card of a running scenario is shown, which outlives the cities. */
  public val scenarioCard: ScenarioCardDisplay = ScenarioCardDisplay()

  /** The row that compares the city with the best one, which outlives the cities. */
  public val bestCity: BestCityRow = BestCityRow()

  private val state = views.sidePanel
  private val shower = PlaceShower(views.miniMap)
  private var shown by mutableStateOf<ShownCity?>(null)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The panel, as the window lays it out. */
  @Composable
  internal fun Content(
    graphics: GraphicsSet,
    smoothOverlay: Boolean = false,
    miniMapLook: MiniMapLook? = null,
  ) {
    InterfaceScale(currentZoom) {
      MicropolisTheme(currentTheme) {
        SidePanelScreen(
          state,
          views.miniMap,
          messages,
          shown,
          shower,
          graphics,
          smoothOverlay,
          miniMapLook,
        )
      }
    }
  }

  /**
   * The open notice as a card over what it is laid on, its map with the pictures of [graphics];
   * [onClosed] runs when it goes.
   */
  @Composable
  internal fun Notice(graphics: GraphicsSet, onClosed: () -> Unit) {
    InterfaceScale(currentZoom) {
      NoticeCard(board, shower, { currentTheme }, graphics, onClosed = onClosed)
    }
  }

  /**
   * Shows the evaluation, the chronicle, the scenario card, the chosen goals and measures of
   * another city, whose parts [city] the measures are read from; the views stop listening to the
   * previous one.
   */
  public fun setCity(
    model: EvaluationModel,
    events: CityEventSource,
    chronicle: Chronicle,
    goals: GoalBoard,
    scenario: ScenarioCardBoard,
    city: MeasuredCity,
  ) {
    val section = measures.of(city)
    val choice = ShownMeasures(section) { measures.choose(section, currentTheme, currentZoom) }
    shown = ShownCity(model, events, chronicle, goals, scenario, choice, bestCity)
  }

  /** Unfolds the evaluation, if it is folded. */
  public fun showEvaluation() {
    state.showEvaluation()
  }

  /** Draws in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

/**
 * What the panel shows of the city: its evaluation and, below it, the card of its scenario, its
 * goals and its chronicle.
 */
internal class ShownCity(
  val model: EvaluationModel,
  val events: CityEventSource,
  val chronicle: Chronicle? = null,
  val goals: GoalBoard? = null,
  val scenario: ScenarioCardBoard? = null,
  val measures: ShownMeasures? = null,
  val bestCity: BestCityRow? = null,
)
