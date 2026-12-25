package micropolisj.presentation.compose.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import micropolisj.presentation.client.score.sharing.RemoveAllModel
import micropolisj.presentation.compose.rememberModelState

/** The button that removes all published results, with the sentence about what came of it. */
@Composable
internal fun RemoveAllRow(model: RemoveAllModel) {
  val view by
    rememberModelState(model, RemoveAllModel::view) { listed, changed ->
      val leave = listed.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  if (view.shown()) {
    ActionRow(
      "highscore.unpublish.all.button",
      view.sentence().ifEmpty { null },
      view.enabled(),
      model::press,
    )
  }
}
