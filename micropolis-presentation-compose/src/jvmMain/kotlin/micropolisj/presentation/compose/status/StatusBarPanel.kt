package micropolisj.presentation.compose.status

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import java.awt.BorderLayout
import java.awt.Dimension
import java.util.function.Consumer
import java.util.function.Supplier
import javax.swing.JComponent
import javax.swing.JPanel
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.Speed
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardShortcuts
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.rememberModelState

private const val BUDGET_ICON = "/game-images/icons/grmony.png"
private const val BAR_HEIGHT = 32

// from the pause to the fastest; the enum keeps the order of the city file instead
private val SLOWEST_FIRST =
  listOf(
    Speed.PAUSED,
    Speed.SUPER_SLOW,
    Speed.SLOW,
    Speed.NORMAL,
    Speed.FAST,
    Speed.SUPER_FAST,
  )

private val SPEED_KEYS =
  listOf(
    listOf(Key.Zero, Key.NumPad0),
    listOf(Key.One, Key.NumPad1),
    listOf(Key.Two, Key.NumPad2),
    listOf(Key.Three, Key.NumPad3),
    listOf(Key.Four, Key.NumPad4),
    listOf(Key.Five, Key.NumPad5),
  )

/**
 * The status bar of the main window: the Swing [demand] display on the left and the
 * [StatusBarContent] of [model] beside it, in the colors of the current theme at the current
 * interface size. Both are asked again when the look changes (`updateUI`), so that the bar follows
 * the settings. [onOpenBudget] runs on a click on the funds or the budget icon, [onChoose] on a
 * click on a speed.
 */
public fun statusBarPanel(
  demand: JComponent,
  model: StatusBarModel,
  theme: Supplier<InterfaceTheme>,
  zoom: Supplier<Float>,
  onOpenBudget: Runnable,
  onChoose: Consumer<Speed>,
): JComponent = StatusBarHost(demand, model, theme, zoom, onOpenBudget, onChoose)

private data class Look(val theme: InterfaceTheme, val zoom: Float)

private class StatusBarHost(
  demand: JComponent,
  model: StatusBarModel,
  private val theme: Supplier<InterfaceTheme>,
  private val zoom: Supplier<Float>,
  onOpenBudget: Runnable,
  onChoose: Consumer<Speed>,
) : JPanel(BorderLayout()) {
  // updateUI runs from the superclass constructor, before this field exists
  private var look: MutableState<Look>? = null
  private val content = ComposePanel()

  init {
    val shown = mutableStateOf(currentLook())
    look = shown
    content.setContent {
      val current by shown
      InterfaceScale(current.zoom) {
        MicropolisTheme(current.theme) {
          StatusBarScreen(model, { onOpenBudget.run() }, { onChoose.accept(it) })
        }
      }
    }
    forwardShortcuts(content)
    add(demand, BorderLayout.WEST)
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
    content.preferredSize = Dimension(0, (BAR_HEIGHT * zoom).toInt())
  }
}

private data class StatusReading(
  val cityName: String,
  val date: String,
  val funds: String,
  val cashFlow: String,
  val population: String,
  val speed: Speed,
)

@Composable
internal fun StatusBarScreen(
  model: StatusBarModel,
  onOpenBudget: () -> Unit,
  onChoose: (Speed) -> Unit,
) {
  val reading by
    rememberModelState(
      model,
      { StatusReading(it.cityName, it.date, it.funds, it.cashFlow, it.population, it.speed) },
      { source, changed ->
        val end = source.subscribe(changed)
        end::run
      },
    )
  val texts =
    StatusTexts(
      cityName = reading.cityName,
      dateLabel = guiText("main.date_label"),
      date = reading.date,
      fundsLabel = guiText("main.funds_label"),
      funds = reading.funds,
      fundsDescription = guiText("main.funds_accessible", reading.funds),
      cashFlow = reading.cashFlow,
      cashFlowDescription = guiText("main.cash_flow_accessible", reading.cashFlow),
      populationLabel = guiText("main.population_label"),
      population = reading.population,
      openBudget = guiText("main.funds_tooltip"),
      speedLabel = guiText("speed"),
    )
  val speeds = SLOWEST_FIRST.mapIndexed { index, speed ->
    SpeedChoice(guiText("speed.${speed.name}"), index, speed == reading.speed) { onChoose(speed) }
  }
  val icon = remember { loadGameImage(BUDGET_ICON) }
  StatusBarContent(texts, speeds, icon, Modifier.speedKeys(onChoose), onOpenBudget)
}

private fun Modifier.speedKeys(onChoose: (Speed) -> Unit): Modifier = onPreviewKeyEvent { event ->
  val index = SPEED_KEYS.indexOfFirst { event.key in it }
  val handled = event.type == KeyEventType.KeyDown && index >= 0
  if (handled) onChoose(SLOWEST_FIRST[index])
  handled
}
