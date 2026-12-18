package micropolisj.presentation.compose.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.graphics.ImageBitmap
import java.awt.BorderLayout
import java.awt.Dimension
import java.util.function.Consumer
import java.util.function.Supplier
import javax.swing.JPanel
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.client.tool.ToolSelection
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardShortcuts
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.rememberModelState

// the width of three buttons of 34 pixels and the name of the longest tool at 100 %
private const val PALETTE_WIDTH = 140

/**
 * The tool palette for the main window, a Swing panel in the colors of the current theme at the
 * current interface size. [onSelect] hears of every choice. The panel asks for theme and size again
 * when the look changes (`updateUI`), so that it follows the settings.
 */
public fun palette(
  onSelect: Consumer<MicropolisTool?>,
  theme: Supplier<InterfaceTheme>,
  zoom: Supplier<Float>,
): ToolPalettePanel = ToolPalettePanel(ToolPaletteModel(onSelect), theme, zoom)

private data class Look(val theme: InterfaceTheme, val zoom: Float)

/** The panel of [palette]; it is the tool selection of the game as well. */
public class ToolPalettePanel
internal constructor(
  private val model: ToolPaletteModel,
  private val theme: Supplier<InterfaceTheme>,
  private val zoom: Supplier<Float>,
) : JPanel(BorderLayout()), ToolSelection by model {
  // updateUI runs from the superclass constructor, before this field exists
  private var look: MutableState<Look>? = null

  init {
    val shown = mutableStateOf(currentLook())
    look = shown
    val content = ComposePanel()
    content.setContent {
      val current by shown
      InterfaceScale(current.zoom) {
        MicropolisTheme(current.theme) { ToolPaletteScreen(model) }
      }
    }
    forwardShortcuts(content)
    add(content, BorderLayout.CENTER)
    sizeContent(shown.value.zoom)
  }

  override fun updateUI() {
    super.updateUI()
    look?.let {
      it.value = currentLook()
      sizeContent(it.value.zoom)
    }
  }

  private fun currentLook() = Look(theme.get(), zoom.get())

  private fun sizeContent(zoom: Float) {
    preferredSize = Dimension((PALETTE_WIDTH * zoom).toInt(), 0)
    revalidate()
  }
}

@Composable
internal fun ToolPaletteScreen(model: ToolPaletteModel) {
  val chosen by
    rememberModelState(
      model,
      { it.selected() },
      { source, changed ->
        val end = source.subscribe(changed)
        end::run
      },
    )
  val rows = ToolPaletteModel.rows()
  val choices = rows.map { row ->
    row.map { tool ->
      val key = "tool.${tool.name}"
      val icon = icon(guiText("$key.flat_icon"))
      val selectedIcon = icon(guiText("$key.selected_icon"))
      ToolChoice(guiText("$key.name"), tipOf(tool), icon, selectedIcon, tool == chosen) {
        model.select(tool)
      }
    }
  }
  ToolPaletteContent(
    choices,
    chosen?.let { guiText("tool.${it.name}.name") } ?: "",
    ToolPaletteModel.costOf(chosen),
  )
}

@Composable
private fun tipOf(tool: MicropolisTool): String {
  val tip = guiText("tool.${tool.name}.tip")
  val cost = ToolPaletteModel.costOf(tool)
  return if (cost.isEmpty()) tip else "$tip ($cost)"
}

@Composable
private fun icon(resource: String): ImageBitmap = remember(resource) { loadGameImage(resource) }
