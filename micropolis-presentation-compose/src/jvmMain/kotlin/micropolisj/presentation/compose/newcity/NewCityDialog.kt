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
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.function.Function
import java.util.function.IntSupplier
import java.util.function.Predicate
import java.util.function.Supplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import micropolisj.foundation.map.TileView
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.newcity.RecentCity
import micropolisj.presentation.client.newcity.RecentCityPreview
import micropolisj.presentation.client.newcity.SavedTimeText
import micropolisj.presentation.client.score.accepting.ChallengeOffer
import micropolisj.presentation.client.score.challenge.ChallengeCode
import micropolisj.presentation.client.score.weekly.WeeklyOffer
import micropolisj.presentation.client.text.GameFormats
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.client.text.LocalizedNumbers
import micropolisj.presentation.client.text.ManualAddress
import micropolisj.presentation.compose.LocalGuiLocale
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
 * when the dialog opens, its [lessons] and the place of the one that is [selected] at first.
 */
public class NewCityTutorial(
  public val suggested: Boolean,
  public val lessons: List<NewCityLesson>,
  public val selected: Int,
)

/**
 * A lesson named [key] in the bundle: whether the player [finished] it, the [map] it is played on,
 * which may take a moment to get and is thread-safe to ask for, and what starts it.
 */
public class NewCityLesson(
  public val key: String,
  public val finished: Boolean,
  public val map: Supplier<MapSource>,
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
  public val weekly: WeeklyOffer,
  public val challenge: ChallengeOffer,
  public val difficulty: IntSupplier,
)

/**
 * Shows the "new city" dialog of [host] in the colors of [theme] at the interface size [zoom];
 * [create] gets what closes the dialog first, because the parts close it once a city is chosen. The
 * close button leaves like Escape, so it never quits the game. A [note] that is not empty, such as
 * what a lost scenario reached, stands above the choices. Completes once the dialog is closed.
 */
public fun showNewCityDialog(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  note: Supplier<String>,
  create: Function<Runnable, NewCityParts>,
): CompletionStage<Unit> {
  lateinit var parts: NewCityParts
  val dialog =
    host.open<Unit>(
      dialogTitle("welcome.caption"),
      { parts.chooser.dismiss() },
    ) {
      Themed(theme, zoom) {
        NewCityScreen(parts, { showChallengeCode(host, theme, zoom) }, note::get)
      }
    }
  parts = create.apply { dialog.answer(Unit) }
  return dialog.answered
}

@Composable
internal fun NewCityScreen(
  parts: NewCityParts,
  askCode: () -> CompletionStage<Optional<ChallengeCode>> = {
    CompletableFuture.completedStage(Optional.empty())
  },
  note: () -> String = { "" },
) {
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
  val lessons = parts.tutorial.lessons
  var selectedLesson by remember { mutableIntStateOf(parts.tutorial.selected) }
  val lessonRows = lessons.map {
    LessonRow(guiText("${it.key}.title"), guiText("${it.key}.description"), it.finished)
  }
  val previews = recent.map { city -> recentPreview(city.path) }
  val lessonMaps = lessons.map { lessonMap(it) }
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
  val locale = LocalGuiLocale.current
  val mapName = remember(shown, locale) { shown.name(locale) }

  fun refresh() {
    shown = chooser.getShownMap()
    level = chooser.getLevel()
    canGoPrevious = chooser.hasPrevious()
    mapNumber = chooser.getMapNumber()
  }

  val week = remember { ShownWeek(chooser, parts.weekly, scope, ::refresh) }
  val challenge = remember { ShownChallenge(chooser, parts.challenge, scope, ::refresh) }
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
      lessonRows,
      selectedLesson,
      mapName,
      note(),
      week.asked || challenge.asked,
      if (challenge.asked) challenge.sentence else week.sentence,
      week.best,
      challenge.asked,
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
        chooser.setChosenLevel(it)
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
          chooser.setChosenLevel(parts.difficulty.asInt)
          level = chooser.getLevel()
        }
      },
      onOpenManual = { parts.openManual.test(manualAddress()) },
      onCancel = parts.actions.onLeave()::run,
      onDismiss = chooser::dismiss,
      onSelectRecent = {
        week.leave()
        challenge.leave()
        selectedRecent = it
      },
      onToggleWeekly = {
        if (week.asked) {
          week.leave()
        } else {
          challenge.leave()
          selectedRecent = NEW_MAP_ENTRY
          week.show()
        }
      },
      onToggleChallenge = {
        if (challenge.asked) {
          challenge.leave()
        } else {
          askCode().thenAccept { code ->
            if (code.isPresent) {
              week.leave()
              selectedRecent = NEW_MAP_ENTRY
              challenge.show(code.get())
            }
          }
        }
      },
      onStartTutorial = { lessons[selectedLesson].start.run() },
      onSelectLesson = { selectedLesson = it },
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
    lessonThumbnail = { index ->
      lessonMaps[index]?.let { MapThumbnail(it, GraphicsSet.modern()) }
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
    tutorialNote = guiText("welcome.tutorial_note"),
    lessonFinished = guiText("welcome.lesson_finished"),
    startTutorial = guiText("welcome.start_tutorial"),
    weekly = guiText("welcome.weekly"),
    weeklyHint = guiText("welcome.weekly_hint"),
    weeklyBack = guiText("welcome.weekly_back"),
    weeklyBackHint = guiText("welcome.weekly_back_hint"),
    weeklyFixed = guiText("welcome.weekly_fixed"),
    challenge = guiText("welcome.challenge"),
    challengeHint = guiText("welcome.challenge_hint"),
    challengeCaption = guiText("welcome.challenge_caption"),
    challengeFixed = guiText("welcome.challenge_fixed"),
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

/**
 * The map of the [lesson], read off the UI thread, because its city is built or read from a file;
 * null until then.
 */
@Composable
private fun lessonMap(lesson: NewCityLesson): TileView? {
  val map by
    produceState<TileView?>(null, lesson) {
      value = withContext(Dispatchers.Default) { lesson.map.get().tiles() }
    }
  return map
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
