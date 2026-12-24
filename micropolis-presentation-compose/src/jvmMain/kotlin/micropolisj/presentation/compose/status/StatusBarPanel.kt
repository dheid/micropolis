package micropolisj.presentation.compose.status

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import java.util.function.Consumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.WindDirection
import micropolisj.gameplay.setting.Speed
import micropolisj.presentation.client.setting.MapLight
import micropolisj.presentation.client.status.LongestValues
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

// between the category of the city and the game level
private const val RANK_SEPARATOR = " · "

/** The height of the status bar at an interface size of 100 %. */
internal const val STATUS_BAR_HEIGHT: Int = 56

/**
 * The width the status bar needs at an interface size of 100 % to show the labels of every language
 * and all speeds, with room for the wider fonts of some systems.
 */
internal const val STATUS_BAR_WIDTH: Int = 1240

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
 * The status bar of the main window right of the demand gauge: the [StatusBarContent] of [model].
 * [onOpenBudget] runs on a click on the funds or the budget icon, [onChoose] on a click on a speed
 * and [onChooseLight] on one on the light of the map.
 */
public class StatusBar(
  private val model: StatusBarModel,
  private val onOpenBudget: Runnable,
  private val onChoose: Consumer<Speed>,
  private val onChooseLight: Consumer<MapLight>,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The bar with the [demand] in it, as the window lays it out. */
  @Composable
  internal fun Content(demand: @Composable () -> Unit) {
    InterfaceScale(currentZoom) {
      MicropolisTheme(currentTheme) {
        StatusBarScreen(
          model,
          { onOpenBudget.run() },
          { onChoose.accept(it) },
          { onChooseLight.accept(it) },
          demand,
        )
      }
    }
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

private data class StatusReading(
  val cityName: String,
  val date: String,
  val funds: String,
  val cashFlow: String,
  val trend: Int,
  val cityClass: String,
  val gameLevel: String,
  val population: String,
  val speed: Speed,
  val light: MapLight,
  val lightChangeable: Boolean,
  val batterySaving: Boolean,
  val progress: ProgressTexts?,
  val wind: WindDirection?,
)

@Composable
internal fun StatusBarScreen(
  model: StatusBarModel,
  onOpenBudget: () -> Unit,
  onChoose: (Speed) -> Unit,
  onChooseLight: (MapLight) -> Unit = {},
  demand: @Composable () -> Unit = {},
) {
  val reading by
    rememberModelState(
      model,
      {
        StatusReading(
          it.cityName,
          it.date,
          it.funds,
          it.cashFlow,
          it.cashFlowTrend,
          it.cityClass,
          it.gameLevel,
          it.population,
          it.speed,
          it.light,
          it.isLightChangeable,
          it.isBatterySaving,
          it.progress
            .map { next -> ProgressTexts(next.label, next.value, next.description, next.share) }
            .orElse(null),
          it.wind.orElse(null),
        )
      },
      { source, changed ->
        val end = source.subscribe(changed)
        end::run
      },
    )
  val texts =
    StatusTexts(
      cityName = reading.cityName,
      cityRank =
        listOf(reading.cityClass, reading.gameLevel)
          .filter { it.isNotEmpty() }
          .joinToString(RANK_SEPARATOR),
      dateLabel = guiText("main.date_label"),
      date = reading.date,
      fundsLabel = guiText("main.funds_label"),
      funds = reading.funds,
      fundsDescription = guiText("main.funds_accessible", reading.funds),
      cashFlowLabel = guiText("main.cash_flow_label"),
      cashFlow = arrow(reading.trend) + reading.cashFlow,
      cashFlowDescription = guiText("main.cash_flow_accessible", reading.trend, reading.cashFlow),
      populationLabel = guiText("main.population_label"),
      population = reading.population,
      openBudget = guiText("main.funds_tooltip"),
      speedLabel = guiText("speed"),
      slots =
        remember(LocalGuiLocale.current) { statusSlots(LongestValues.ofDefaultLocale()) }
          .copy(winds = WindDirection.entries.map { guiText("status.wind.${it.name}") }),
      batterySaving = if (reading.batterySaving) guiText("main.battery_saver") else "",
      progress = reading.progress,
      wind = reading.wind?.let { windTexts(it) },
    )
  val speeds = SLOWEST_FIRST.mapIndexed { index, speed ->
    SpeedChoice(guiText("speed.${speed.name}"), index, speed == reading.speed) { onChoose(speed) }
  }
  StatusBarContent(
    texts,
    speeds,
    Modifier.speedKeys(onChoose),
    demand,
    lightChoices(reading.light, reading.lightChangeable, onChooseLight),
    onOpenBudget,
  )
}

@Composable
internal fun windTexts(direction: WindDirection): WindTexts =
  WindTexts(quarterTurns(direction), guiText("status.wind.${direction.name}"))

/** How far [direction] is turned to the right from north. */
internal fun quarterTurns(direction: WindDirection): Int =
  when (direction) {
    WindDirection.NORTH -> 0
    WindDirection.EAST -> 1
    WindDirection.SOUTH -> 2
    WindDirection.WEST -> 3
  }

// the order of the day, which starts with following the clock
private val LIGHTS =
  listOf(
    MapLight.TIME_OF_DAY to LightIcon.CLOCK,
    MapLight.DAY to LightIcon.SUN,
    MapLight.NIGHT to LightIcon.MOON,
  )

@Composable
private fun lightChoices(
  shown: MapLight,
  changeable: Boolean,
  onChoose: (MapLight) -> Unit,
): LightChoices =
  LightChoices(
    guiText("light"),
    LIGHTS.map { (light, icon) ->
      LightChoice(guiText("light.${light.name}"), icon, light == shown) { onChoose(light) }
    },
    if (changeable) "" else guiText("light.needs_modern"),
  )

// gain and loss are told apart by the direction of the arrow, not by color
private fun arrow(trend: Int): String =
  when {
    trend > 0 -> "▲ "
    trend < 0 -> "▼ "
    else -> ""
  }

/** The room of the values as the bar shows them: the change of the funds with its arrow. */
internal fun statusSlots(longest: LongestValues): StatusSlots =
  StatusSlots(
    longest.dates(),
    longest.funds(),
    listOf(arrow(1) + longest.cashFlows()[0], arrow(-1) + longest.cashFlows()[1]),
    longest.populations(),
  )

private fun Modifier.speedKeys(onChoose: (Speed) -> Unit): Modifier = onPreviewKeyEvent { event ->
  val index = SPEED_KEYS.indexOfFirst { event.key in it }
  val handled = event.type == KeyEventType.KeyDown && index >= 0
  if (handled) onChoose(SLOWEST_FIRST[index])
  handled
}
