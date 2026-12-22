package micropolisj.presentation.compose.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import java.text.MessageFormat
import java.util.function.Consumer
import java.util.function.Predicate
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.keys.ToolKeys
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.client.tool.ToolSelection
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadIcon
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.shortcutText

/**
 * The width of the tool palette at an interface size of 100 %: the road and the rail button of 56
 * pixels with their gap and the ring of the chosen tool, and the card of the chosen tool beside
 * them.
 */
internal const val PALETTE_WIDTH: Int = 156

/**
 * The tool palette of the main window, which is the tool selection of the game as well; [onSelect]
 * hears of every choice.
 */
public class ToolPalettePanel
private constructor(
  private val model: ToolPaletteModel,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance, ToolSelection by model {
  public constructor(
    onSelect: Consumer<MicropolisTool?>,
    theme: InterfaceTheme,
    zoom: Float,
  ) : this(ToolPaletteModel(onSelect), theme, zoom)

  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The palette, as the window lays it out. */
  @Composable
  internal fun Content(graphics: GraphicsSet) {
    InterfaceScale(currentZoom) {
      MicropolisTheme(currentTheme) { ToolPaletteScreen(model, graphics) }
    }
  }

  /** Takes the rules of the modern mode that are on; see [ToolPaletteModel.offer]. */
  public fun offer(hasRule: Predicate<CityRule>) {
    model.offer(hasRule)
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

@Composable
internal fun ToolPaletteScreen(
  model: ToolPaletteModel,
  graphics: GraphicsSet = GraphicsSet.classic(),
) {
  val shown by
    rememberModelState(
      model,
      { it.selected() to it.offeredRows() },
      { source, changed ->
        val end = source.subscribe(changed)
        end::run
      },
    )
  val (chosen, rows) = shown
  val choices = rows.map { row ->
    row.map { tool ->
      val key = "tool.${tool.name}"
      val icon = icon(graphics, guiText("$key.flat_icon"))
      val selectedIcon = icon(graphics, guiText("$key.selected_icon"))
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
  val priced = if (cost.isEmpty()) tip else "$tip ($cost)"
  val key = ToolKeys.keyOf(tool).orElse(null) ?: return priced
  val keyText = shortcutText(Shortcut.withoutModifiers(key)) ?: key
  return "$priced · ${MessageFormat.format(guiText("tool.hold_key"), keyText)}"
}

@Composable
private fun icon(graphics: GraphicsSet, resource: String): ImageBitmap =
  remember(graphics, resource) { loadIcon(graphics, resource) }
