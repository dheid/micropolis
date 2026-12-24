package micropolisj.presentation.compose.sound

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.net.URI
import java.util.Random
import micropolisj.foundation.audio.SoundCue
import micropolisj.foundation.audio.SoundOutput
import micropolisj.foundation.map.CityRect
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.audio.CitySounds
import micropolisj.presentation.client.audio.InterfaceSounds
import micropolisj.presentation.client.audio.SoundChoices
import micropolisj.presentation.client.audio.SoundPacing
import micropolisj.presentation.client.audio.SoundRepeats
import micropolisj.presentation.client.audio.SoundSet
import micropolisj.presentation.client.audio.SoundStage
import micropolisj.presentation.client.audio.SoundVariants
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class PlayedInterfaceAudioTest {
  private val played = mutableListOf<String>()
  private var time = 0L

  private val output =
    object : SoundOutput {
      override fun play(cue: SoundCue) {
        played.add(cue.file().path.substringAfterLast('/'))
      }

      override fun stopAll() = played.clear()
    }

  private val city =
    CitySounds(
      output,
      SoundChoices({ true }, { false }, { 80 }, { SoundSet.modern() }),
      { true },
      SoundStage { CityRect(0, 0, 40, 30) },
      SoundRepeats(
        SoundPacing { time },
        SoundVariants({ _, name -> listOf(URI("file:/$name").toURL()) }, Random(0)),
      ),
    )

  private val audio = PlayedInterfaceAudio(InterfaceSounds(city, { true }, { time }))

  @Test
  fun `a clicked button reaches the sounds of the game`() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalInterfaceAudio provides audio) {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          DialogButtons(DialogAction("Save") {}) { Text("Body") }
        }
      }
    }

    onNodeWithText("Save").performClick()

    assertThat(played).containsExactly("ui-click")
  }

  @Test
  fun `switches and dialogs reach the sounds of the game too`() {
    audio.toggle {}
    time += 1_000
    audio.dialogOpened()
    time += 1_000
    audio.dialogClosed()

    assertThat(played).containsExactly("ui-toggle", "ui-dialog-open", "ui-dialog-close")
  }
}
