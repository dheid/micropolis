package micropolisj.presentation.compose.title

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import java.util.function.Supplier
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.title.TitleCity
import micropolisj.presentation.compose.map.CityMapState

/**
 * What the title screen shows: the effects the player switched on, whether motion is reduced and
 * whether the game saves battery.
 */
internal class TitleSetup(
  val effects: Set<EffectSwitch>,
  val reducedMotion: Boolean,
  val batterySaving: Boolean,
)

/**
 * The living city behind the welcome dialog on the first start: a sample city, read off the UI
 * thread by [loader] on [loadOn], drawn read-only in the modern mode with the effects the player
 * switched on and a scrim over it. It shows nothing until the city is read, so the dialog never
 * waits for it, and lets go of the city when it is hidden. Java cannot build composables, so the
 * window draws [Content] and the dialog host calls [show] and [hide].
 */
public class TitleScreen
@JvmOverloads
constructor(
  internal val loader: Supplier<MapSource> = Supplier { TitleCity.load() },
  internal val loadOn: CoroutineContext = Dispatchers.Default,
) {
  // state without accessors, which SpotBugs would take for setters of a mutable class
  private val setup = mutableStateOf<TitleSetup?>(null)
  private val inSight = mutableStateOf(true)

  /** The map while it is shown, for the tests. */
  internal var shownMap: CityMapState? = null

  /** Whether the window is in sight and in front, which the game reports; it decides the motion. */
  internal var watched: Boolean
    get() = inSight.value
    set(value) {
      inSight.value = value
    }

  /**
   * Shows the title city behind the dialog with the [effects] the player switched on; with
   * [reducedMotion] or [batterySaving] it is a still picture.
   */
  public fun show(effects: Set<EffectSwitch>, reducedMotion: Boolean, batterySaving: Boolean) {
    setup.value = TitleSetup(effects, reducedMotion, batterySaving)
  }

  /** Stops showing the title city, which lets go of it. */
  public fun hide() {
    setup.value = null
  }

  /** The title city, or nothing while it is hidden or still being read. */
  @Composable
  internal fun Content() {
    val shown = setup.value ?: return
    TitleBackdrop(this, shown)
  }
}
