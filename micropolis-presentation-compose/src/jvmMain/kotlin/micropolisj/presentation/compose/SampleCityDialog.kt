package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.sample.SampleCity
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Lets the player pick a sample city in a dialog of [host] ([SampleCityContent] in the colors of
 * [theme] at the interface size [zoom]); completes with null if they leave without one. Java cannot
 * build composables, so this function hosts them.
 */
public fun chooseSampleCity(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<SampleCity?> =
  host.ask<SampleCity?>(dialogTitle("samples.caption"), null) { answer ->
    Themed(theme, zoom) { SampleCityChooser(answer) }
  }

@Composable
private fun SampleCityChooser(onDone: (SampleCity?) -> Unit) {
  val cities = remember { SampleCity.values().toList() }
  val items = cities.map { SampleCityItem(it.title, it.description()) }
  val texts =
    SampleCityTexts(
      list = guiText("samples.list"),
      preview = guiText("welcome.map_preview"),
      open = guiText("samples.open"),
      cancel = guiText("welcome.cancel"),
    )
  SampleCityContent(items, texts, onOpen = { onDone(cities[it]) }, onCancel = { onDone(null) }) {
    index ->
    val tiles = remember(index) { cities[index].previewTiles() }
    MapThumbnail(tiles, GraphicsSet.modern())
  }
}
