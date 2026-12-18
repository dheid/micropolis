package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.util.function.IntSupplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardShortcuts

/** The evaluation of the city given to [setCity] in a Swing [panel], for the side panel. */
public class EvaluationPanel(theme: InterfaceTheme, zoom: Float) : Appearance {
  private var shown by mutableStateOf<ShownEvaluation?>(null)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The panel that the side panel lays out. */
  public val panel: ComposePanel = ComposePanel()

  init {
    panel.setContent {
      InterfaceScale(currentZoom) {
        MicropolisTheme(currentTheme) {
          shown?.let { EvaluationScreen(it.model, it.events) }
        }
      }
    }
    forwardShortcuts(panel)
  }

  /** Shows the evaluation of another city; the table stops listening to the previous one. */
  public fun setCity(evaluation: EvaluationView, gameLevel: IntSupplier, events: CityEventSource) {
    shown = ShownEvaluation(EvaluationModel(evaluation, gameLevel), events)
  }

  /** Draws the table in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

private class ShownEvaluation(val model: EvaluationModel, val events: CityEventSource)
