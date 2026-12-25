package micropolisj.presentation.compose.newcity

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.score.weekly.WeeklyCity
import micropolisj.presentation.client.score.weekly.WeeklyOffer

/**
 * The map of the week while the "new city" dialog shows it: [show] founds its city off the UI
 * thread, once for the dialog, and hands it to the [chooser]; [leave] brings back what was shown
 * before. [changed] runs after the chooser shows another map.
 */
internal class ShownWeek(
  private val chooser: NewCityChooser,
  private val offer: WeeklyOffer,
  private val scope: CoroutineScope,
  private val changed: () -> Unit,
) {
  private var founded: WeeklyCity? = null
  private var request by mutableStateOf<Job?>(null)

  /** Whether the map of the week is shown or on its way. */
  val asked: Boolean
    get() = request != null

  var sentence by mutableStateOf("")
    private set

  var best by mutableStateOf("")
    private set

  fun show() {
    // a press on the button that founds is kept for the map of the week, not used for another one
    chooser.setAwaitingFixedMap(true)
    request = scope.launch {
      // up to some maps are generated, which the UI thread must not wait for (AGENTS.md 6.3)
      val city = founded ?: withContext(Dispatchers.Default) { offer.find() }
      founded = city
      chooser.setFixedMap(city.map())
      sentence = city.sentence()
      changed()
      offer.whenBestKnown(city) { if (asked) best = it }
    }
  }

  fun leave() {
    request?.cancel()
    request = null
    sentence = ""
    best = ""
    chooser.setFixedMap(null)
    changed()
  }
}
