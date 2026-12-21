package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import java.awt.Dimension
import java.awt.EventQueue
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.layout.WindowLayout
import micropolisj.presentation.client.loop.WindowEvents
import micropolisj.presentation.client.setting.ScreenArea
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.GuiLanguage
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.Dialogs
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.title.TitleScreen

private const val APP_ICON = "/micropolism-128.png"

private val LOG: System.Logger =
  System.getLogger("micropolisj.presentation.compose.window.GameApplication")

/**
 * The game as a Compose application: its main window with all parts in one composition, in the
 * colors of the theme at the interface size, and the [dialogs] on top of it. The Space key goes to
 * the map first, while it drags the map; the keys that no composable uses go to the
 * [GameKeys][micropolisj.presentation.client.keys.GameKeys] of the parts, then to the menu bar.
 * Java cannot build composables, so this class hosts them.
 */
public class GameApplication private constructor(theme: InterfaceTheme, zoom: Float) {
  // state without accessors, which SpotBugs would take for setters of a mutable class
  private val currentTheme = mutableStateOf(theme)
  private val currentZoom = mutableStateOf(zoom)
  private val shownParts = mutableStateOf<GameWindowParts?>(null)
  private val title = mutableStateOf("")
  private val language = mutableStateOf(Locale.getDefault())
  private var events: WindowEvents? = null
  private var scope: ApplicationScope? = null
  private val menuBar = MenuBarState()
  private val systemMenuBar = isMacOs()
  private val focusedWindows = mutableStateMapOf<Any, Boolean>()
  private val state = WindowState()
  private var drawn: java.awt.Container? = null
  private val gpuDraws = mutableStateOf(false)

  /** The dialogs on top of the window. */
  public val dialogs: DialogHost = DialogHost()

  /** The living city behind the welcome dialog of the first start. */
  public val titleScreen: TitleScreen = TitleScreen()

  private val windowPicture = WindowPicture()

  /** A picture of the content of the window, null while the window draws none. */
  public fun picture(): CompletionStage<ImageBitmap?> =
    if (shownParts.value == null || state.isMinimized) CompletableFuture.completedStage(null)
    else windowPicture.take()

  /** The colors and the interface size of the window. */
  public val appearance: Appearance =
    object : Appearance {
      override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
        currentTheme.value = theme
        currentZoom.value = zoom
      }
    }

  /** Lays out the [parts] and tells [events] what happens to the window, which then shows. */
  public fun layOut(parts: GameWindowParts, events: WindowEvents) {
    this.events = events
    shownParts.value = parts
  }

  /** Shows the texts of the window and its dialogs in the language of [locale]. */
  public fun showLanguage(locale: Locale) {
    language.value = locale
  }

  /** Shows [title] in the title bar of the window. */
  public fun showTitle(title: String) {
    this.title.value = title
  }

  /** Places the window at [area] on the screen, in dp. */
  public fun placeAt(area: ScreenArea) {
    state.position = WindowPosition(area.x().dp, area.y().dp)
    state.size = DpSize(area.width().dp, area.height().dp)
  }

  /** Makes the window fill the screen, as its maximize button does. */
  public fun maximize() {
    state.placement = WindowPlacement.Maximized
  }

  /** Where the window is on the screen and how large it is, in dp. */
  public fun bounds(): ScreenArea {
    val position = state.position
    val x = if (position.isSpecified) position.x.value.toInt() else 0
    val y = if (position.isSpecified) position.y.value.toInt() else 0
    return ScreenArea(x, y, state.size.width.value.toInt(), state.size.height.value.toInt())
  }

  /** The window, its interface size and the screens in words, for a problem report. */
  public fun describeDisplay(): String {
    val area = bounds()
    val size = "${area.width()} x ${area.height()}"
    return "${state.placement} window $size, interface size ${currentZoom.value}, screens " +
      describeScreens() +
      ", renderer " +
      (drawn?.let(::renderApiOf) ?: "UNKNOWN")
  }

  /** Whether the window fills the screen. */
  public fun isMaximized(): Boolean = state.placement == WindowPlacement.Maximized

  /** Asks the game to close the window, as its close button does. */
  public fun requestClose() {
    events?.closeRequested()
  }

  /** Closes the window and the dialogs, which ends the application. */
  public fun close() {
    scope?.exitApplication()
  }

  @OptIn(ExperimentalComposeUiApi::class)
  @Composable
  private fun Windows() {
    val shown = shownParts.value ?: return
    val listener = checkNotNull(events)
    Window(
      onCloseRequest = listener::closeRequested,
      state = state,
      title = title.value,
      icon = remember { BitmapPainter(loadGameImage(APP_ICON)) },
      onPreviewKeyEvent = {
        menuBar.track(it)
        shown.drag.handle(it)
      },
      onKeyEvent = {
        shown.photo.handle(it) || shown.keys.handle(it) || menuBar.handle(it, shown.menu.menus())
      },
    ) {
      Focus(this@GameApplication)
      MinimumSize(windowLayout(menuBar = !systemMenuBar), currentZoom.value)
      ActiveWindow(listener)
      TitleWatch()
      LaunchedEffect(Unit) { listener.shown() }
      LaunchedEffect(Unit) {
        // Skiko chooses the API, and may fall back, while it draws the first frame
        withFrameNanos {}
        withFrameNanos {}
        val frame: java.awt.Container = window
        drawn = frame
        gpuDraws.value = drawsWithGpu(renderApiOf(frame))
        dialogs.gpuRendering = gpuDraws.value
        LOG.log(
          System.Logger.Level.INFO,
          "Renderer: " + renderApiOf(frame) + ", " + renderInfoOf(frame),
        )
      }
      if (systemMenuBar) {
        NativeMenuBar(shown.menu)
      }
      GuiLanguage(language.value) {
        CompositionLocalProvider(LocalGpuRendering provides gpuDraws.value) {
          GameWindowContent(
            shown,
            { if (!systemMenuBar) GameMenuBar(shown.menu, menuBar) },
            windowLayout(menuBar = !systemMenuBar),
            currentTheme.value,
            currentZoom.value,
            windowPicture,
            titleScreen,
          )
        }
        // inside the window, which owns the dialogs, so that they are modal
        Dialogs(dialogs, remember { firstScreen() }) { Focus(it) }
      }
    }
    WindowChanges(listener)
  }

  // the window as an AWT window, because no class depends on the AWT host of Compose
  @Composable
  private fun FrameWindowScope.MinimumSize(layout: WindowLayout, zoom: Float) {
    LaunchedEffect(zoom) {
      val frame: java.awt.Window = window
      val insets = frame.insets
      val screen = usableArea(frame.graphicsConfiguration)
      // the title bar and the borders are part of the window, but not of the parts
      val frameWidth = insets.left + insets.right
      val frameHeight = insets.top + insets.bottom
      val content =
        layout.minimum(
          zoom,
          ScreenArea(0, 0, screen.width() - frameWidth, screen.height() - frameHeight),
        )
      frame.minimumSize = Dimension(content.width() + frameWidth, content.height() + frameHeight)
    }
  }

  @Composable
  private fun ActiveWindow(listener: WindowEvents) {
    val active = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(active) {
      if (!active) menuBar.hideMnemonics()
      listener.activeChanged(active)
    }
  }

  // the title city moves only while a window of the game is in front and the window is not
  // minimized
  @Composable
  private fun TitleWatch() {
    val watched = focusedWindows.values.any { it } && !state.isMinimized
    SideEffect { titleScreen.watched = watched }
  }

  @Composable
  private fun Focus(window: Any) {
    val focused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) { focusedWindows[window] = focused }
    DisposableEffect(window) { onDispose { focusedWindows.remove(window) } }
  }

  @Composable
  private fun WindowChanges(listener: WindowEvents) {
    LaunchedEffect(listener) {
      snapshotFlow { focusedWindows.values.any { it } }
        .distinctUntilChanged()
        .collect { listener.foregroundChanged(it) }
    }
    LaunchedEffect(listener) {
      snapshotFlow { state.isMinimized }.drop(1).collect { listener.minimizedChanged(it) }
    }
    LaunchedEffect(listener) {
      snapshotFlow { Triple(state.position, state.size, state.placement) }
        .drop(1)
        .collect { listener.boundsChanged() }
    }
  }

  public companion object {
    /**
     * Runs the game until its window closes, then ends the program: [start] gets the application on
     * its UI thread, places the window and lays out the parts, and the window shows.
     */
    @JvmStatic
    public fun run(theme: InterfaceTheme, zoom: Float, start: Consumer<GameApplication>) {
      if (isMacOs()) {
        // before the first window, so that its menus go to the menu bar at the top of the screen
        System.setProperty("apple.laf.useScreenMenuBar", "true")
      }
      val game = GameApplication(theme, zoom)
      // before the application composes, which ends at once without a window
      EventQueue.invokeAndWait { start.accept(game) }
      application {
        game.scope = this
        game.Windows()
      }
    }
  }
}

/** Whether the game runs on macOS, which shows the menus of a program at the top of the screen. */
private fun isMacOs(): Boolean = System.getProperty("os.name").startsWith("Mac")

/** The size of the first screen, which no dialog may exceed. */
private fun firstScreen(): DpSize =
  usableScreens().firstOrNull()?.let { DpSize(it.width().dp, it.height().dp) } ?: DpSize.Unspecified
