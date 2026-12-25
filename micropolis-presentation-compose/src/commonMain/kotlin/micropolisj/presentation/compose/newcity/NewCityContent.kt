package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// wide enough for the name and the time a recent city was saved beside its thumbnail
private val CHOICE_WIDTH = 300.dp

// the least width that has room for the choices and, beside them, the row of the difficulty
private val BESIDE_FROM = 700.dp

// about as wide as the row of the difficulty above
private val NOTE_WIDTH = 340.dp

/** The selection of a new map instead of a recent city. */
public const val NEW_MAP_ENTRY: Int = -1

/** The selection of the tutorial instead of a map. */
public const val TUTORIAL_ENTRY: Int = -2
private val PREVIEW_SHAPE = RoundedCornerShape(8.dp)

/** The texts of the "new city" dialog. */
public data class NewCityTexts(
  val newCity: String,
  val preview: String,
  val previous: String,
  val next: String,
  val difficulty: String,
  val levels: List<String>,
  val play: String,
  val openCity: String,
  val load: String,
  val samples: String,
  val scenarios: String,
  val manual: String,
  val manualOpensBrowser: String,
  val noBrowser: String,
  val settings: String,
  val cancel: String,
  val continuePlaying: String,
  val continueCity: (String) -> String,
  val newMap: String,
  val newMapHint: String,
  val mapNumber: (Int) -> String,
  val firstMap: String,
  val generatingMap: String,
  val water: String,
  val forest: String,
  val land: String,
  val percent: (Int) -> String,
  val loadHint: String,
  val samplesHint: String,
  val scenariosHint: String,
  val tutorial: String,
  val tutorialHint: String,
  val tutorialNote: String,
  val lessonFinished: String,
  val startTutorial: String,
  val weekly: String,
  val weeklyHint: String,
  val weeklyBack: String,
  val weeklyBackHint: String,
  val weeklyFixed: String,
  val challenge: String,
  val challengeHint: String,
  val challengeCaption: String,
  val challengeFixed: String,
)

/**
 * What the dialog shows of the state it does not keep: the selected difficulty [level], whether a
 * map [canGoPrevious], the [mapNumber] of the shown new map, whether a map is being generated
 * ([busy]), the [manualAddress] shown where no browser starts, whether a cancel button is offered
 * ([showCancel]), the [recent] cities to continue, newest first, and which of them is selected
 * ([selectedRecent]; none, as -1: the new map), and the [lessons] of the tutorial with the one that
 * is selected ([selectedLesson]). [mapName] is the name of the city on the shown new map. A [note]
 * that is not empty stands above the choices. While [mapFixed], the map of the week or, if
 * [challenge], of a challenge is shown or on its way, so that there is no other map and no other
 * difficulty to choose; its [sentence] says what is fixed, and [best] what the player reached on
 * it.
 */
public data class NewCityView(
  val level: Int,
  val canGoPrevious: Boolean,
  val busy: Boolean,
  val manualAddress: String,
  val showCancel: Boolean,
  val recent: List<RecentCityRow>,
  val selectedRecent: Int,
  val mapNumber: Int = 1,
  val shares: MapShares? = null,
  val lessons: List<LessonRow> = emptyList(),
  val selectedLesson: Int = 0,
  val mapName: String = "",
  val note: String = "",
  val mapFixed: Boolean = false,
  val sentence: String = "",
  val best: String = "",
  val challenge: Boolean = false,
)

/** What the controls of the dialog do. [onOpenManual] answers whether a browser started. */
public data class NewCityHandlers(
  val onPrevious: () -> Unit,
  val onNext: () -> Unit,
  val onSelectLevel: (Int) -> Unit,
  val onFound: () -> Unit,
  val onContinue: () -> Unit,
  val onLoad: () -> Unit,
  val onSamples: () -> Unit,
  val onScenarios: () -> Unit,
  val onSettings: () -> Unit,
  val onOpenManual: () -> Boolean,
  val onCancel: () -> Unit,
  val onDismiss: () -> Unit,
  val onSelectRecent: (Int) -> Unit,
  val onStartTutorial: () -> Unit = {},
  val onSelectLesson: (Int) -> Unit = {},
  val onToggleWeekly: () -> Unit = {},
  val onToggleChallenge: () -> Unit = {},
)

/**
 * The "new city" dialog: what to play is chosen in the list on the left (a new map, a recent city
 * or a city to open), and the right side shows what is chosen: the map drawn by [preview] with its
 * difficulty, or the recent city drawn by [cityPreview] by its index. The one default button below
 * founds the city or continues the chosen one; [thumbnail] draws the small map of a recent city by
 * its index, [lessonThumbnail] that of a lesson. Escape calls [NewCityHandlers.onDismiss].
 */
@Composable
public fun NewCityContent(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit = {},
  cityPreview: @Composable (Int) -> Unit = {},
  lessonThumbnail: @Composable (Int) -> Unit = {},
  preview: @Composable () -> Unit,
) {
  val selected = view.recent.getOrNull(view.selectedRecent)
  val tutorialSelected = view.selectedRecent == TUTORIAL_ENTRY
  DialogButtons(
    primary =
      when {
        tutorialSelected -> DialogAction(texts.startTutorial, handlers.onStartTutorial)
        selected == null -> DialogAction(texts.play, handlers.onFound)
        else -> DialogAction(texts.continueCity(selected.name), handlers.onContinue)
      },
    cancel = DialogAction(texts.cancel, handlers.onCancel).takeIf { view.showCancel },
    onEscape = handlers.onDismiss,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    if (view.note.isNotEmpty()) {
      Heading(view.note, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
    Sides({ ChoiceColumn(view, texts, handlers, thumbnail) }) {
      when {
        tutorialSelected -> TutorialSide(view, texts, handlers, lessonThumbnail)
        selected == null -> NewMapSide(view, texts, handlers, preview)
        else -> CitySide(selected) { cityPreview(view.selectedRecent) }
      }
    }
  }
}

/**
 * The [choices] and what is [chosen] of them side by side, with a divider between them, or below
 * each other where there is no room for both, as at a large interface size on a small screen.
 */
@Composable
private fun Sides(choices: @Composable () -> Unit, chosen: @Composable () -> Unit) {
  BoxWithConstraints {
    if (maxWidth >= BESIDE_FROM) {
      Row(
        Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l),
      ) {
        choices()
        VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
        chosen()
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l)) {
        choices()
        chosen()
      }
    }
  }
}

@Composable
internal fun Heading(text: String, modifier: Modifier = Modifier) {
  Text(text, modifier, style = MicropolisTheme.type.section)
}

@Composable
private fun NewMapSide(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  preview: @Composable () -> Unit,
) {
  Column(
    verticalArrangement =
      Arrangement.spacedBy(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs)
  ) {
    // the name of another map is read out after a press on an arrow, as its number is
    Heading(
      view.mapName.ifEmpty { texts.newMap },
      Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    Framed(
      caption = {
        // a new number is read out after a press on an arrow
        Caption(
          when {
            view.challenge -> texts.challengeCaption
            view.mapFixed -> texts.weekly
            else -> texts.mapNumber(view.mapNumber)
          },
          Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        view.shares?.let { MapSharesLegend(it, texts) }
      }
    ) {
      // at least as wide as both arrows, so that they never cover each other
      Box(Modifier.widthIn(min = ARROW_ROOM * 2), contentAlignment = Alignment.Center) {
        Box(Modifier.semantics { contentDescription = texts.preview }) { preview() }
        ArrowButton(
          ArrowDirection.PREVIOUS,
          texts.previous,
          if (view.mapFixed) fixedReason(view, texts)
          else texts.firstMap.takeUnless { view.canGoPrevious },
          handlers.onPrevious,
          Modifier.align(Alignment.CenterStart),
        )
        ArrowButton(
          ArrowDirection.NEXT,
          texts.next,
          if (view.mapFixed) fixedReason(view, texts) else texts.generatingMap.takeIf { view.busy },
          handlers.onNext,
          Modifier.align(Alignment.CenterEnd),
        )
      }
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Heading(texts.difficulty)
      SegmentedChoice(
        texts.levels.indices.toList(),
        view.level,
        { texts.levels[it] },
        texts.difficulty,
        enabled = !view.mapFixed,
        onChoose = handlers.onSelectLevel,
      )
    }
    WeekNote(view.sentence, view.best)
  }
}

private fun fixedReason(view: NewCityView, texts: NewCityTexts) =
  if (view.challenge) texts.challengeFixed else texts.weeklyFixed

/**
 * What is fixed on the map of the week or of a challenge and what the player reached on it, below
 * the difficulty, so that nothing above moves. It is there with no text too, because a screen
 * reader only reads out the changes of a region that it knows.
 */
@Composable
private fun WeekNote(sentence: String, best: String) {
  Column(
    Modifier.widthIn(max = NOTE_WIDTH),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    Caption(sentence, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    if (best.isNotEmpty()) Caption(best)
  }
}

/** The recent [city] that is chosen: its name, its map drawn by [preview], when it was saved. */
@Composable
private fun CitySide(city: RecentCityRow, preview: @Composable () -> Unit) {
  Column(
    verticalArrangement =
      Arrangement.spacedBy(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs)
  ) {
    Heading(city.name)
    val dates = listOf(city.saved, city.cityDate).filter { it.isNotEmpty() }.joinToString(" · ")
    Framed(caption = { Caption(dates) }) {
      preview()
    }
  }
}

@Composable
internal fun Caption(text: String, modifier: Modifier = Modifier) {
  Text(text, modifier, style = MicropolisTheme.type.caption)
}

/** A [map] on a card with rounded corners, with the [caption] below it. */
@Composable
private fun Framed(caption: @Composable () -> Unit, map: @Composable () -> Unit) {
  Column(
    // as wide as the map, so that the legend below wraps instead of widening the card
    Modifier.width(IntrinsicSize.Min)
      .clip(PREVIEW_SHAPE)
      .background(MaterialTheme.colorScheme.surfaceContainerLowest)
      .border(
        MicropolisTheme.sizes.divider,
        MaterialTheme.colorScheme.outlineVariant,
        PREVIEW_SHAPE,
      )
      .padding(MicropolisTheme.spacing.s),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    map()
    caption()
  }
}

/** The list to choose from: the new map, the recent cities, the cities to open, and the links. */
@Composable
private fun ChoiceColumn(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit,
) {
  var noBrowser by remember { mutableStateOf(false) }
  Column(
    Modifier.width(CHOICE_WIDTH),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Heading(texts.newCity)
    NewMapRow(
      texts.newMap,
      texts.newMapHint,
      !view.mapFixed &&
        view.selectedRecent != TUTORIAL_ENTRY &&
        view.recent.getOrNull(view.selectedRecent) == null,
      onSelect = { handlers.onSelectRecent(NEW_MAP_ENTRY) },
      // Enter does not select first, and founds a new map also while the week is shown
      onFound = {
        if (view.mapFixed) handlers.onSelectRecent(NEW_MAP_ENTRY)
        handlers.onFound()
      },
    )
    TutorialRow(
      texts.tutorial,
      texts.tutorialHint,
      view.selectedRecent == TUTORIAL_ENTRY,
      onSelect = { handlers.onSelectRecent(TUTORIAL_ENTRY) },
      onStart = handlers.onStartTutorial,
    )
    if (view.recent.isNotEmpty()) {
      Spacer(Modifier.height(MicropolisTheme.spacing.xs))
      Heading(texts.continuePlaying)
      RecentCities(view.recent, view.selectedRecent, handlers, thumbnail)
    }
    Spacer(Modifier.height(MicropolisTheme.spacing.xs))
    Heading(texts.openCity)
    OpenButton(OpenIcon.FOLDER, texts.load, texts.loadHint, handlers.onLoad)
    OpenButton(OpenIcon.CITIES, texts.samples, texts.samplesHint, handlers.onSamples)
    OpenButton(OpenIcon.FLAG, texts.scenarios, texts.scenariosHint, handlers.onScenarios)
    val weekShown = view.mapFixed && !view.challenge
    FixedMapButton(
      OpenIcon.CALENDAR,
      if (weekShown) texts.weeklyBack else texts.weekly,
      if (weekShown) texts.weeklyBackHint else texts.weeklyHint,
      handlers.onToggleWeekly,
    )
    FixedMapButton(
      OpenIcon.TARGET,
      if (view.challenge) texts.weeklyBack else texts.challenge,
      if (view.challenge) texts.weeklyBackHint else texts.challengeHint,
      handlers.onToggleChallenge,
    )
    Spacer(Modifier.weight(1f))
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
      LinkButton(
        "${texts.manual} ↗",
        { noBrowser = !handlers.onOpenManual() },
        Modifier.semantics { contentDescription = texts.manualOpensBrowser },
      )
      LinkButton(texts.settings, handlers.onSettings)
    }
    if (noBrowser) {
      SelectionContainer { Text("${texts.noBrowser}\n${view.manualAddress}") }
    }
  }
}

/**
 * Shows a map that is played as it is, or leads back from it. It takes the focus when pressed,
 * because the arrows and the difficulty turn disabled and one of them may have had it.
 */
@Composable
private fun FixedMapButton(icon: OpenIcon, text: String, hint: String, onToggle: () -> Unit) {
  val focus = remember { FocusRequester() }
  OpenButton(
    icon,
    text,
    hint,
    {
      focus.requestFocus()
      onToggle()
    },
    Modifier.focusRequester(focus),
  )
}

@Composable
private fun OpenButton(
  icon: OpenIcon,
  text: String,
  hint: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedButton(
    clicking(onClick),
    // a ring on the edge, as the rows of the list have it, so that the buttons line up with them
    modifier.fillMaxWidth().focusRing(MicropolisTheme.shapes.button),
    shape = MicropolisTheme.shapes.button,
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    contentPadding =
      PaddingValues(
        horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs,
        vertical = MicropolisTheme.spacing.s,
      ),
  ) {
    OpenIconImage(icon)
    Spacer(Modifier.width(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs))
    Column(Modifier.weight(1f)) {
      Text(text)
      Text(
        hint,
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  TextButton(
    clicking(onClick),
    modifier.focusRing(),
    contentPadding = PaddingValues(horizontal = MicropolisTheme.spacing.xs),
  ) {
    Text(text)
  }
}
