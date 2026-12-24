package micropolisj.presentation.compose.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.client.photo.PhotoMode
import micropolisj.presentation.client.photo.PhotoRegion
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

/** What the bar shows of the mode, read again after each change. */
private data class BarState(
  val region: PhotoRegion,
  val scale: PhotoScale,
  val withChalk: Boolean,
  val withCaption: Boolean,
  val saving: Boolean,
  val status: String,
)

/**
 * The bar of photo mode below the map: the button that saves the picture, what the picture shows
 * and how large it is, whether the chalk and the caption are in it, how the last picture went, and
 * the button that leaves the mode. Everything is reachable with the Tab key and the mouse alone;
 * [onSave] saves.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PhotoBar(mode: PhotoMode, onSave: () -> Unit) {
  val shown by
    rememberModelState(
      mode,
      read = {
        BarState(
          it.choices.region,
          it.choices.scale,
          it.choices.isWithChalk,
          it.choices.isWithCaption,
          it.isSaving,
          it.status,
        )
      },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val name = guiText("photo.bar")
  val regionNames = PhotoRegion.entries.associateWith { guiText("photo.region.${it.name}") }
  val scaleNames = PhotoScale.entries.associateWith { guiText("photo.scale.${it.name}") }
  FlowRow(
    Modifier.fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .padding(MicropolisTheme.spacing.s)
      .semantics { contentDescription = name },
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Button(onClick = clicking(onSave), enabled = !shown.saving) { Text(guiText("photo.save")) }
    SegmentedChoice(
      PhotoRegion.entries,
      shown.region,
      regionNames::getValue,
      guiText("photo.region"),
    ) {
      mode.choices.chooseRegion(it)
    }
    SegmentedChoice(
      PhotoScale.entries,
      shown.scale,
      scaleNames::getValue,
      guiText("photo.scale"),
    ) {
      mode.choices.chooseScale(it)
    }
    PhotoCheckBox(guiText("photo.chalk"), shown.withChalk, mode.choices::includeChalk)
    PhotoCheckBox(
      guiText("photo.caption_choice"),
      shown.withCaption,
      mode.choices::includeCaption,
    )
    if (shown.status.isNotEmpty()) {
      // spoken when it appears, since the focus stays on the button
      Text(shown.status, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
    OutlinedButton(onClick = clicking(mode::leave)) { Text(guiText("photo.close")) }
  }
}

@Composable
private fun PhotoCheckBox(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.focusRing()
      .toggleable(value = on, role = Role.Checkbox, onValueChange = toggling(onChange)),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(on, null)
    Text(label)
  }
}
