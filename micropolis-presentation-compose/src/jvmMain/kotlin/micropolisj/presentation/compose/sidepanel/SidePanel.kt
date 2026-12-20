package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.function.IntSupplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.gameplay.statistics.Chronicle
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme

/**
 * The width the side panel would like at an interface size of 100 %, in which the whole panel fits
 * a window of 1920 x 1080 pixels without scrolling.
 */
internal const val SIDE_PANEL_WIDTH: Int = 340

/**
 * The panel right of the map: the mini map of [miniMap], the messages of [messages], the evaluation
 * and the chronicle given to [setCity], and the notification of [board], at the interface size
 * [zoom]; the window lays it out beside the map, [SIDE_PANEL_WIDTH] wide.
 */
public class SidePanel(
  private val miniMap: MiniMapModel,
  private val messages: MessageLog,
  private val board: NotificationBoard,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  private val state = SidePanelState()
  private var shown by mutableStateOf<ShownCity?>(null)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The panel, as the window lays it out. */
  @Composable
  internal fun Content() {
    InterfaceScale(currentZoom) {
      MicropolisTheme(currentTheme) {
        SidePanelScreen(state, miniMap, messages, shown, board) { currentTheme }
      }
    }
  }

  /**
   * Shows the evaluation and the chronicle of another city; the views stop listening to the
   * previous one.
   */
  public fun setCity(
    evaluation: EvaluationView,
    gameLevel: IntSupplier,
    events: CityEventSource,
    chronicle: Chronicle,
  ) {
    shown = ShownCity(EvaluationModel(evaluation, gameLevel), events, chronicle)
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

/** What the panel shows of the city: its evaluation and, below it, its chronicle. */
internal class ShownCity(
  val model: EvaluationModel,
  val events: CityEventSource,
  val chronicle: Chronicle? = null,
)
