package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import java.util.function.IntSupplier
import kotlin.math.roundToInt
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
import micropolisj.presentation.compose.forwardShortcuts

/**
 * The panel right of the map in one Swing [panel]: the mini map of [miniMap], the messages of
 * [messages], the evaluation given to [setCity], and the notification of [board]. Its width is that
 * of the mini map at the interface size [zoom]; the window lays it out beside the map.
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

  /** The panel that the window lays out. */
  public val panel: ComposePanel = ComposePanel()

  init {
    panel.setContent {
      InterfaceScale(currentZoom) {
        MicropolisTheme(currentTheme) {
          SidePanelScreen(state, miniMap, messages, shown, board) { currentTheme }
        }
      }
    }
    forwardShortcuts(panel)
    setAppearance(currentTheme, zoom)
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
    panel.preferredSize = Dimension((MiniMapLayout.WIDTH * zoom).roundToInt(), 0)
    panel.revalidate()
  }
}

internal class ShownEvaluation(val model: EvaluationModel, val events: CityEventSource)
