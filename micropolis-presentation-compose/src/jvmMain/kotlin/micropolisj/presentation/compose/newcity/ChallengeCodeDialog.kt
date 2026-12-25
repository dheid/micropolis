package micropolisj.presentation.compose.newcity

import java.util.Optional
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.accepting.ChallengeReading
import micropolisj.presentation.client.score.challenge.ChallengeCode
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText

/**
 * Asks for the code of a challenge in a dialog of [host]; the stage completes with the challenge,
 * or with nothing if the player left.
 */
internal fun showChallengeCode(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<Optional<ChallengeCode>> =
  host.askThemed("highscore.challenge.enter.title", theme, zoom, Optional.empty()) { answer ->
    ChallengeCodeContent(
      ChallengeCodeTexts(
        guiText("highscore.challenge.enter.label"),
        guiText("highscore.challenge.enter.show"),
        guiText("welcome.cancel"),
      ),
      { entered ->
        val reading = ChallengeReading.ofText(entered)
        reading.code().ifPresent { answer(Optional.of(it)) }
        reading.refusal()
      },
    ) {
      answer(Optional.empty())
    }
  }
