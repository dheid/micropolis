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
import micropolisj.presentation.client.score.accepting.ChallengeOffer
import micropolisj.presentation.client.score.challenge.ChallengeCode

/**
 * The map of a challenge while the "new city" dialog shows it: [show] founds its city off the UI
 * thread and hands it to the [chooser]; [leave] brings back what was shown before. [changed] runs
 * after the chooser shows another map.
 */
internal class ShownChallenge(
  private val chooser: NewCityChooser,
  private val offer: ChallengeOffer,
  private val scope: CoroutineScope,
  private val changed: () -> Unit,
) {
  private var request by mutableStateOf<Job?>(null)

  /** Whether a challenge is shown or on its way. */
  val asked: Boolean
    get() = request != null

  var sentence by mutableStateOf("")
    private set

  fun show(code: ChallengeCode) {
    // a press on the button that founds is kept for the challenge, not used for another map
    chooser.setAwaitingFixedMap(true)
    request = scope.launch {
      // the map is generated off the UI thread, which must stay free (AGENTS.md 6.3)
      val accepted = withContext(Dispatchers.Default) { offer.accept(code) }
      chooser.setFixedMap(accepted.map())
      sentence = accepted.sentence()
      changed()
    }
  }

  fun leave() {
    request?.cancel()
    request = null
    sentence = ""
    chooser.setFixedMap(null)
    changed()
  }
}
