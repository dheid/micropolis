package micropolisj.presentation.compose.query

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.query.ZoneExplanation
import micropolisj.presentation.compose.LocalWarningColor
import micropolisj.presentation.compose.card.CHECK_ICON
import micropolisj.presentation.compose.card.LineIcon
import micropolisj.presentation.compose.card.WARNING_ICON
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ICON = 20.dp

/** Why the place is as it is, each cause with what the player can do about it. */
@Composable
internal fun Explanations(explanations: List<ZoneExplanation>) {
  RemarkBox("query.why") {
    explanations.forEach {
      Remark(WARNING_ICON, LocalWarningColor.current, guiText("query.why")) {
        Text(it.cause(), style = MicropolisTheme.type.body)
        Text(
          it.action(),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MicropolisTheme.type.caption,
        )
      }
    }
  }
}

/** What is good about the place, so that the player knows what to look for elsewhere. */
@Composable
internal fun Strengths(strengths: List<String>) {
  RemarkBox("query.strengths") {
    strengths.forEach {
      Remark(CHECK_ICON, MaterialTheme.colorScheme.tertiary, guiText("query.strengths")) {
        Text(it, style = MicropolisTheme.type.body)
      }
    }
  }
}

/** Sets remarks of one kind apart from the levels by a ground of their own. */
@Composable
private fun RemarkBox(tag: String, remarks: @Composable () -> Unit) {
  val spacing = MicropolisTheme.spacing
  Column(
    Modifier.fillMaxWidth()
      .background(MaterialTheme.colorScheme.background, MicropolisTheme.shapes.button)
      .padding(horizontal = spacing.m, vertical = spacing.s)
      .testTag(tag),
    verticalArrangement = Arrangement.spacedBy(spacing.s),
  ) {
    remarks()
  }
}

/** A remark beside its icon, whose [meaning] a screen reader hears. */
@Composable
private fun Remark(icon: String, color: Color, meaning: String, words: @Composable () -> Unit) {
  Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    LineIcon(icon, color, Modifier.size(ICON).semantics { contentDescription = meaning })
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) { words() }
  }
}
