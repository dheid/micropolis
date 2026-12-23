package micropolisj.presentation.compose.newcity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import java.nio.file.Path
import java.time.Clock
import java.util.Locale
import java.util.concurrent.CompletionStage
import java.util.function.Function
import java.util.function.IntSupplier
import java.util.function.Predicate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.newcity.RecentCity
import micropolisj.presentation.client.newcity.RecentCityPreview
import micropolisj.presentation.client.newcity.SavedTimeText
import micropolisj.presentation.client.text.GameFormats
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.client.text.LocalizedNumbers
import micropolisj.presentation.client.text.ManualAddress
import micropolisj.presentation.client.tutorial.GettingStartedLesson
import micropolisj.presentation.compose.MapPreview
import micropolisj.presentation.compose.MapPreviewRoom
import micropolisj.presentation.compose.MapThumbnail
import micropolisj.presentation.compose.Themed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialogTitle
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.guiText

private const val PERCENT = 100.0

/**
 * The tutorial as the "new city" dialog offers it: whether it is [suggested], so that it is chosen
 * when the dialog opens, the [map] it is played on, and what starts it.
 */
public class NewCityTutorial(
  public val suggested: Boolean,
  public val map: MapSource,
  public val start: Runnable,
)

/**
 * What the "new city" dialog needs from the game: the [chooser] with the maps, whether the window
 * was opened from a running game ([showCancelOption]), what the buttons do ([actions]), the
 * [recent] cities to continue, newest first, and how to [resume] one by its path (false: it cannot
 * be opened, so it is no longer offered), whether [openManual] could start a browser for an
 * address, and the difficulty to show again after the settings.
 */
public class NewCityParts(
  public val chooser: NewCityChooser,
  public val showCancelOption: Boolean,
  public val actions: NewCityActions,
  public val tutorial: NewCityTutorial,
  public val recent: List<RecentCity>,
  public val resume: Function<String, CompletionStage<Boolean>>,
  public val openManual: Predicate<String>,
  public val difficulty: IntSupplier,
)

/**
 * Shows the "new city" dialog of [host] in the colors of [theme] at the interface size [zoom];
 * [create] gets what closes the dialog first, because the parts close it once a city is chosen. The
 * close button leaves like Escape, so it never quits the game. Completes once the dialog is closed.
 */
public fun showNewCityDialog(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  create: Function<Runnable, NewCityParts>,
): CompletionStage<Unit> {
  lateinit var parts: NewCityParts
  val dialog =
    host.open<Unit>(
      dialogTitle("welcome.caption"),
      { parts.chooser.dismiss() },
    ) {
      Themed(theme, zoom) { NewCityScreen(parts) }
    }
  parts = create.apply { dialog.answer(Unit) }
  return dialog.answered
}

@Composable
internal fun NewCityScreen(parts: NewCityParts) {
  val chooser = parts.chooser
  var shown by remember { mutableStateOf(chooser.getShownMap()) }
  var canGoPrevious by remember { mutableStateOf(chooser.hasPrevious()) }
  var level by remember { mutableIntStateOf(chooser.getLevel()) }
  var busy by remember { mutableStateOf(false) }
  var mapNumber by remember { mutableIntStateOf(chooser.getMapNumber()) }
  var recent by remember { mutableStateOf(parts.recent) }
  var selectedRecent by remember {
    mutableIntStateOf(if (parts.tutorial.suggested) TUTORIAL_ENTRY else 0)
  }
  val previews = recent.map { city -> recentPreview(city.path) }
  val savedText = remember {
    SavedTimeText(GuiStrings.STRINGS, Locale.getDefault(), Clock.systemDefaultZone())
  }
  val rows = recent.mapIndexed { index, city ->
    val cityTime = previews[index]?.cityTime()
    RecentCityRow(
      city.name(),
      savedText.describe(city.saved()),
      cityTime?.let(GameFormats::date).orEmpty(),
    )
  }
  val scope = rememberCoroutineScope()

  fun refresh() {
    shown = chooser.getShownMap()
    canGoPrevious = chooser.hasPrevious()
    mapNumber = chooser.getMapNumber()
  }

  val view =
    NewCityView(
      level,
      canGoPrevious,
      busy,
      manualAddress(),
      parts.showCancelOption,
      rows,
      selectedRecent,
      mapNumber,
      shown.shares().let { MapShares(it.water(), it.forest(), it.land()) },
    )
  val handlers =
    NewCityHandlers(
      onPrevious = {
        chooser.showPrevious()
        refresh()
      },
      onNext = {
        if (chooser.hasNextReady()) {
          chooser.showReadyNext()
          refresh()
        } else if (!busy) {
          busy = true
          scope.launch {
            // the map is generated off the UI thread, which must stay free (AGENTS.md 6.3)
            val generated = withContext(Dispatchers.Default) { chooser.generateMap() }
            chooser.showGenerated(generated)
            refresh()
            busy = false
          }
        }
      },
      onSelectLevel = {
        chooser.selectLevel(it)
        level = chooser.getLevel()
      },
      onFound = chooser::found,
      onContinue = continued@{
          val chosen = recent.getOrNull(selectedRecent) ?: return@continued
          parts.resume.apply(chosen.path()).thenAccept { opened ->
            if (!opened) {
              recent = recent - chosen
              selectedRecent = 0
            }
          }
        },
      onLoad = parts.actions.onLoad()::run,
      onSamples = parts.actions.onSamples()::run,
      onScenarios = parts.actions.onScenarios()::run,
      onSettings = {
        parts.actions.onSettings().get().thenRun {
          chooser.selectLevel(parts.difficulty.asInt)
          level = chooser.getLevel()
        }
      },
      onOpenManual = { parts.openManual.test(manualAddress()) },
      onCancel = parts.actions.onLeave()::run,
      onDismiss = chooser::dismiss,
      onSelectRecent = { selectedRecent = it },
      onStartTutorial = parts.tutorial.start::run,
    )
  NewCityContent(
    view,
    newCityTexts(),
    handlers,
    thumbnail = { index ->
      previews.getOrNull(index)?.let {
        MapThumbnail(it.tiles(), it.graphics())
      }
    },
    tutorialPreview = {
      val tiles = remember { parts.tutorial.map.tiles() }
      MapPreview(tiles, GraphicsSet.modern())
    },
    cityPreview = { index ->
      // the room of the map while the city is read, so that the dialog keeps its size
      val city = previews.getOrNull(index)
      if (city == null) MapPreviewRoom(shown.map().tiles())
      else MapPreview(city.tiles(), city.graphics())
    },
  ) {
    val tiles = remember(shown) { shown.map().tiles() }
    MapPreview(tiles, GraphicsSet.modern())
  }
}

private fun manualAddress(): String = ManualAddress.forLocale(Locale.getDefault())

@Composable
private fun newCityTexts(): NewCityTexts {
  val manual = guiText("welcome.manual")
  return NewCityTexts(
    newCity = guiText("welcome.new_city"),
    preview = guiText("welcome.map_preview"),
    previous = guiText("welcome.previous_map"),
    next = guiText("welcome.next_map"),
    difficulty = guiText("menu.difficulty"),
    levels = (0..2).map { guiText("menu.difficulty.$it") },
    play = guiText("welcome.play_this_map"),
    openCity = guiText("welcome.open_city"),
    load = guiText("welcome.load_city"),
    samples = guiText("welcome.samples"),
    scenarios = guiText("welcome.scenarios"),
    manual = manual,
    manualOpensBrowser = guiText("about.opens_browser", manual),
    noBrowser = guiText("about.no_browser"),
    settings = guiText("menu.game.settings"),
    cancel = guiText("welcome.cancel"),
    continuePlaying = guiText("welcome.continue_playing"),
    newMap = guiText("welcome.new_map"),
    newMapHint = guiText("welcome.new_map_hint"),
    loadHint = guiText("welcome.load_city_hint"),
    samplesHint = guiText("welcome.samples_hint"),
    scenariosHint = guiText("welcome.scenarios_hint"),
    tutorial = guiText("welcome.tutorial"),
    tutorialHint = guiText("welcome.tutorial_hint"),
    tutorialTitle = guiText(GettingStartedLesson.LESSON.titleKey()),
    tutorialDescription = guiText("${GettingStartedLesson.KEY}.description"),
    startTutorial = guiText("welcome.start_tutorial"),
    mapNumber = { number ->
      formatGuiText(Locale.getDefault(), "welcome.map_number", arrayOf(number))
    },
    firstMap = guiText("welcome.first_map"),
    generatingMap = guiText("welcome.generating_map"),
    water = guiText("welcome.water"),
    forest = guiText("welcome.forest"),
    land = guiText("welcome.land"),
    percent = { LocalizedNumbers.percent(it / PERCENT, Locale.getDefault()) },
    continueCity = { name ->
      formatGuiText(Locale.getDefault(), "welcome.continue_city", arrayOf(name))
    },
  )
}

/** The preview of the city in the file at [path], read off the UI thread; null until it is read. */
@Composable
private fun recentPreview(path: String): RecentCityPreview? {
  val preview by
    produceState<RecentCityPreview?>(null, path) {
      value = withContext(Dispatchers.IO) { RecentCityPreview.read(Path.of(path)).orElse(null) }
    }
  return preview
}
