package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.scenario.Scenario
import micropolisj.presentation.client.scenario.ScenarioDetails
import micropolisj.presentation.client.scenario.ShippedScenario
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.DialogSize

internal val SCENARIO_DIALOG_SIZE = DialogSize(760, 640)

/**
 * Lets the player pick a scenario in a dialog of [host] ([ScenarioContent] in the colors of [theme]
 * at the interface size [zoom]); completes with null if they leave without one. Java cannot build
 * composables, so this function hosts them.
 */
public fun chooseScenario(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<Scenario?> =
  host.ask<Scenario?>(dialogTitle("scenarios.caption"), SCENARIO_DIALOG_SIZE, null) { answer ->
    Themed(theme, zoom) { ScenarioChooser(answer) }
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
