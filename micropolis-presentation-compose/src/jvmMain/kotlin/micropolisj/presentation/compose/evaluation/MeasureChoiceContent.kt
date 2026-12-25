package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import micropolisj.presentation.client.evaluation.MeasureSection
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

/** A check box for every measure of [section]; a fourth is refused with a note. */
@Composable
internal fun MeasureChoiceContent(section: MeasureSection, onClose: () -> Unit) {
  val choices by rememberModelState(section, { it.choices() }, ::listenTo)
  MeasureCheckList(
    choices.map { choice ->
      MeasureBox(guiText("measures.name.${choice.measure().name}"), choice.chosen()) { wanted ->
        section.choose(choice.measure(), wanted)
      }
    },
    guiText("measures.limit"),
    DialogAction(guiText("measures.close"), onClose),
  )
}
