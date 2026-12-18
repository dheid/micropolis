package micropolisj.presentation.compose.prompt

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A prompt sets its question in bold and the explanation after it in muted text. */
class PromptMessageTest {
  @Test
  fun keepsTheExplanationApartFromTheQuestion() {
    assertThat(promptMessageOf("Quit now? Your city will not be saved."))
      .isEqualTo(PromptMessage("Quit now?", "Your city will not be saved."))
  }

  @Test
  fun splitsAtAFullWidthQuestionMark() {
    assertThat(promptMessageOf("終了しますか？保存されません。")).isEqualTo(PromptMessage("終了しますか？", "保存されません。"))
  }

  @Test
  fun keepsAQuestionAtTheEndWhole() {
    assertThat(promptMessageOf("A fire will break out. Start it?"))
      .isEqualTo(PromptMessage("A fire will break out. Start it?", ""))
  }

  @Test
  fun keepsAMessageWithoutQuestionWhole() {
    assertThat(promptMessageOf("The file is broken."))
      .isEqualTo(PromptMessage("The file is broken.", ""))
  }

  @Test
  fun keepsAQuestionMarkInsideAWordWhole() {
    assertThat(promptMessageOf("Cannot open file?x=1 now."))
      .isEqualTo(PromptMessage("Cannot open file?x=1 now.", ""))
  }
}
