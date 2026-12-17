package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.awt.ComposePanel
import java.awt.Component
import java.awt.Dialog
import java.awt.Dimension
import java.util.Locale
import javax.swing.JDialog
import javax.swing.SwingUtilities
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.scenario.Scenario
import micropolisj.presentation.client.scenario.ScenarioDetails
import micropolisj.presentation.client.scenario.ShippedScenario

private const val DIALOG_WIDTH = 760
private const val DIALOG_HEIGHT = 640

/**
 * Lets the player pick a scenario in a modal dialog on top of [parent] ([ScenarioContent] in the
 * colors of [theme] at the interface size [zoom]); null if they leave without one. Java cannot
 * build the composable lambda that `setContent` takes, so this function hosts it.
 */
public fun chooseScenario(parent: Component, theme: InterfaceTheme, zoom: Float): Scenario? {
  var chosen: Scenario? = null
  val dialog = JDialog(SwingUtilities.getWindowAncestor(parent))
  dialog.title = formatGuiText(Locale.getDefault(), "scenarios.caption", emptyArray())
  dialog.modalityType = Dialog.ModalityType.APPLICATION_MODAL
  dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) {
      MicropolisTheme(theme) {
        ScenarioChooser {
          chosen = it
          dialog.dispose()
        }
      }
    }
  }
  forwardShortcuts(panel)
  panel.preferredSize = Dimension((DIALOG_WIDTH * zoom).toInt(), (DIALOG_HEIGHT * zoom).toInt())
  dialog.add(panel)
  dialog.pack()
  dialog.setLocationRelativeTo(parent)
  dialog.isVisible = true
  return chosen
}

@Composable
private fun ScenarioChooser(onDone: (Scenario?) -> Unit) {
  val details = remember { ScenarioDetails.all() }
  val items = details.map { ScenarioItem(it.title(), it.facts(), it.goal(), it.briefing()) }
  val texts =
    ScenarioTexts(
      list = guiText("scenarios.list"),
      preview = guiText("welcome.map_preview"),
      start = guiText("scenarios.open"),
      cancel = guiText("welcome.cancel"),
    )
  ScenarioContent(
    items,
    texts,
    onStart = { onDone(details[it].scenario()) },
    onCancel = { onDone(null) },
  ) { index ->
    val tiles = remember(index) { ShippedScenario.previewTiles(details[index].scenario()) }
    MapPreview(tiles)
  }
}
