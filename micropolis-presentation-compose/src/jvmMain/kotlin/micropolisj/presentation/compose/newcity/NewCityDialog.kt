package micropolisj.presentation.compose.newcity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dialog
import java.awt.Dimension
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.util.Locale
import java.util.function.BooleanSupplier
import java.util.function.Function
import java.util.function.IntSupplier
import java.util.function.Predicate
import javax.swing.JDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.text.ManualAddress
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MapPreview
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.forwardShortcuts
import micropolisj.presentation.compose.guiText

private const val DIALOG_WIDTH = 820
private const val DIALOG_HEIGHT = 520

/** Height kept free for the title bar, which the system draws at its own size. */
private const val TITLE_BAR = 48

/**
 * What the "new city" dialog needs from the game: the [chooser] with the maps, whether the window
 * was opened from a running game ([showCancelOption]), what the buttons do ([actions]), the name of
 * the city to continue and how to [resume] it (null name: none; false from [resume]: it cannot be
 * opened, so the offer is withdrawn), whether [openManual] could start a browser for an address,
 * and the difficulty to show again after the settings.
 */
public class NewCityParts(
  public val chooser: NewCityChooser,
  public val showCancelOption: Boolean,
  public val actions: NewCityActions,
  public val continueName: String?,
  public val resume: BooleanSupplier,
  public val openManual: Predicate<String>,
  public val difficulty: IntSupplier,
)

/**
 * Shows the modal "new city" dialog of [owner] in the colors of [theme] at the interface size
 * [zoom]; [create] gets the dialog first, because the parts need it as the parent of their prompts
 * and to close it. The close button leaves like Escape, so it never quits the game.
 */
public fun showNewCityDialog(
  owner: Window,
  theme: InterfaceTheme,
  zoom: Float,
  create: Function<Dialog, NewCityParts>,
) {
  val dialog = JDialog(owner)
  dialog.title = formatGuiText(Locale.getDefault(), "welcome.caption", emptyArray())
  dialog.isModal = true
  val parts = create.apply(dialog)
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) { MicropolisTheme(theme) { NewCityScreen(parts) } }
  }
  forwardShortcuts(panel)
  panel.preferredSize = fittingSize(owner, zoom)
  dialog.contentPane.add(panel)
  dialog.pack()
  dialog.setLocationRelativeTo(owner)
  dialog.defaultCloseOperation = JDialog.DO_NOTHING_ON_CLOSE
  dialog.addWindowListener(
    object : WindowAdapter() {
      override fun windowClosing(event: WindowEvent) {
        parts.chooser.dismiss()
      }
    }
  )
  dialog.isVisible = true
}

private fun fittingSize(owner: Window, zoom: Float): Dimension {
  val screen = owner.graphicsConfiguration.bounds
  return Dimension(
    minOf((DIALOG_WIDTH * zoom).toInt(), screen.width),
    minOf((DIALOG_HEIGHT * zoom).toInt(), screen.height - TITLE_BAR),
  )
}

@Composable
private fun NewCityScreen(parts: NewCityParts) {
  val chooser = parts.chooser
  var shown by remember { mutableStateOf(chooser.getShownMap()) }
  var canGoPrevious by remember { mutableStateOf(chooser.hasPrevious()) }
  var level by remember { mutableIntStateOf(chooser.getLevel()) }
  var busy by remember { mutableStateOf(false) }
  var continueName by remember { mutableStateOf(parts.continueName) }
  val scope = rememberCoroutineScope()

  fun refresh() {
    shown = chooser.getShownMap()
    canGoPrevious = chooser.hasPrevious()
  }

  val view =
    NewCityView(level, canGoPrevious, busy, continueName, manualAddress(), parts.showCancelOption)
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
      onContinue = { if (!parts.resume.asBoolean) continueName = null },
      onLoad = parts.actions.onLoad()::run,
      onSamples = parts.actions.onSamples()::run,
      onScenarios = parts.actions.onScenarios()::run,
      onSettings = {
        parts.actions.onSettings().run()
        chooser.selectLevel(parts.difficulty.asInt)
        level = chooser.getLevel()
      },
      onOpenManual = { parts.openManual.test(manualAddress()) },
      onCancel = parts.actions.onLeave()::run,
      onDismiss = chooser::dismiss,
    )
  NewCityContent(view, newCityTexts(), handlers) {
    val tiles = remember(shown) { shown.map().tiles() }
    MapPreview(tiles)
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
    settings = guiText("menu.options.settings"),
    cancel = guiText("welcome.cancel"),
    continueTitle = guiText("welcome.continue"),
  )
}
