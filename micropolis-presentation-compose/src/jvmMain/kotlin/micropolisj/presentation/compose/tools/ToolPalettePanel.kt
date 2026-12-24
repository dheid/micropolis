package micropolisj.presentation.compose.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import java.text.MessageFormat
import java.util.function.Consumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.CityOptions
import micropolisj.gameplay.setting.Tuning
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.keys.ToolKeys
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.client.tool.ToolPrice
import micropolisj.presentation.client.tool.ToolSelection
import micropolisj.presentation.client.tutorial.ShownStep
import micropolisj.presentation.client.tutorial.Tutorial
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadIcon
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.shortcutText
import micropolisj.presentation.compose.tutorial.rememberTutorial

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

  /** The palette, as the window lays it out, with the tool that [tutorial] asks for marked. */
  @Composable
  internal fun Content(graphics: GraphicsSet, tutorial: Tutorial? = null) {
    InterfaceScale(currentZoom) {
      val step = tutorial?.let { rememberTutorial(it).value.step }
      MicropolisTheme(currentTheme) { ToolPaletteScreen(model, graphics, step) }
    }
  }

  /** Takes the rules and the prices of a city; see [ToolPaletteModel.offer]. */
  public fun offer(options: CityOptions) {
    model.offer(options)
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
  step: ShownStep? = null,
) {
  val shown by
    rememberModelState(
      model,
      { Triple(it.selected(), it.offeredRows(), it.tuning) },
      { source, changed ->
        val end = source.subscribe(changed)
        end::run
      },
    )
  val (chosen, rows, tuning) = shown
  val choices = rows.map { row ->
    row.map { tool ->
      val key = "tool.${tool.name}"
      val icon = icon(graphics, guiText("$key.flat_icon"))
      val selectedIcon = icon(graphics, guiText("$key.selected_icon"))
      val mark = markOf(tool, step)
      ToolChoice(
        guiText("$key.name"),
        tipOf(tool, tuning),
        icon,
        selectedIcon,
        tool == chosen,
        mark,
      ) {
        model.select(tool)
      }
    }
  }
  ToolPaletteContent(
    choices,
    chosen?.let { guiText("tool.${it.name}.name") } ?: "",
    ToolPrice.textOf(chosen, tuning),
  )
}

// a step that is done asks for nothing any more
@Composable
private fun markOf(tool: MicropolisTool, step: ShownStep?): ToolMark? {
  val asked = step != null && !step.completed() && step.step().tool() == tool
  return if (asked) ToolMark(guiText("tutorial.tool"), step.number()) else null
}

@Composable
private fun tipOf(tool: MicropolisTool, tuning: Tuning): String {
  val tip = guiText("tool.${tool.name}.tip")
  val cost = ToolPrice.textOf(tool, tuning)
  val priced = if (cost.isEmpty()) tip else "$tip ($cost)"
  val key = ToolKeys.keyOf(tool).orElse(null) ?: return priced
  val keyText = shortcutText(Shortcut.withoutModifiers(key)) ?: key
  return "$priced · ${MessageFormat.format(guiText("tool.hold_key"), keyText)}"
}

@Composable
private fun icon(graphics: GraphicsSet, resource: String): ImageBitmap =
  remember(graphics, resource) { loadIcon(graphics, resource) }
