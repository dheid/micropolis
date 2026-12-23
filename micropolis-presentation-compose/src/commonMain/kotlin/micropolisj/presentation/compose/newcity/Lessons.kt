package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

// as wide as the preview of a map, so that the window hardly changes with the choice
private val LESSONS_WIDTH = 360.dp

// the shape of the map, 120 by 100 tiles
private val LESSON_MAP_WIDTH = 72.dp
private val LESSON_MAP_HEIGHT = 60.dp

/** A lesson of the tutorial as the dialog lists it, and whether the player [finished] it. */
public data class LessonRow(val title: String, val description: String, val finished: Boolean)

/** The tutorial that is chosen: its lessons, each with a small picture of its map. */
@Composable
internal fun TutorialSide(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit,
) {
  Column(
    Modifier.width(LESSONS_WIDTH),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Heading(texts.tutorial)
    Caption(texts.tutorialNote)
    SelectableList(view.lessons.size, view.selectedLesson, handlers.onSelectLesson) {
      index,
      modifier ->
      SelectableRow(
        index == view.selectedLesson,
        modifier,
        onSelect = { handlers.onSelectLesson(index) },
        onActivate = handlers.onStartTutorial,
      ) {
        Box(Modifier.size(LESSON_MAP_WIDTH, LESSON_MAP_HEIGHT)) { thumbnail(index) }
        Lesson(view.lessons[index], texts.lessonFinished, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun Lesson(lesson: LessonRow, finished: String, modifier: Modifier) {
  Column(modifier.padding(start = MicropolisTheme.spacing.s)) {
    Text(lesson.title, style = MicropolisTheme.type.label, fontWeight = FontWeight.SemiBold)
    Text(lesson.description, style = MicropolisTheme.type.caption)
    // a sign and a word, so that the mark needs no color to be read
    if (lesson.finished) {
      Text(
        "✓ $finished",
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
