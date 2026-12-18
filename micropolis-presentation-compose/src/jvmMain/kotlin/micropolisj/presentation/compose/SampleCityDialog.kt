package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Component
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.sample.SampleCity

private const val DIALOG_WIDTH = 620
private const val DIALOG_HEIGHT = 560

/**
 * Lets the player pick a sample city in a modal dialog on top of [parent] ([SampleCityContent] in
 * the colors of [theme] at the interface size [zoom]); null if they leave without one. Java cannot
 * build the composable lambda that `setContent` takes, so this function hosts it.
 */
public fun chooseSampleCity(parent: Component, theme: InterfaceTheme, zoom: Float): SampleCity? {
  var chosen: SampleCity? = null
  val title = formatGuiText(Locale.getDefault(), "samples.caption", emptyArray())
  modalDialog(windowOf(parent), title, scaledSize(DIALOG_WIDTH, DIALOG_HEIGHT, zoom)) { dialog ->
      InterfaceScale(zoom) {
        MicropolisTheme(theme) {
          SampleCityChooser {
            chosen = it
            dialog.dispose()
          }
        }
      }
    }
    .isVisible = true
  return chosen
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
    MapPreview(tiles)
  }
}
