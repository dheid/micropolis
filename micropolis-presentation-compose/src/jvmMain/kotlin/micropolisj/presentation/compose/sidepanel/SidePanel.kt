package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.function.IntSupplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapLayout
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme

/** The width the side panel would like at an interface size of 100 %: that of the mini map. */
internal const val SIDE_PANEL_WIDTH: Int = MiniMapLayout.WIDTH

/**
 * The panel right of the map: the mini map of [miniMap], the messages of [messages], the evaluation
 * given to [setCity], and the notification of [board], at the interface size [zoom]; the window
 * lays it out beside the map, [SIDE_PANEL_WIDTH] wide.
 */
public class SidePanel(
  private val miniMap: MiniMapModel,
  private val messages: MessageLog,
  private val board: NotificationBoard,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  private val state = SidePanelState()
  private var shown by mutableStateOf<ShownEvaluation?>(null)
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

  /** Shows the evaluation of another city; the table stops listening to the previous one. */
  public fun setCity(evaluation: EvaluationView, gameLevel: IntSupplier, events: CityEventSource) {
    shown = ShownEvaluation(EvaluationModel(evaluation, gameLevel), events)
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

internal class ShownEvaluation(val model: EvaluationModel, val events: CityEventSource)
