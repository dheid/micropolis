package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.awt.Container;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.prompt.ErrorChoice;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.prompt.SaveChoice;
import org.junit.jupiter.api.Test;

class ComposeUserPromptsTest {

  private final List<PromptSpec> asked = new ArrayList<>();

  private ComposeUserPrompts answering(int button) {
    return new ComposeUserPrompts(
        new Container(),
        spec -> {
          asked.add(spec);
          return button;
        },
        () -> InterfaceTheme.LIGHT,
        1);
  }

  @Test
  void savingChoosesTheLastButton() {
    assertThat(answering(2).askSaveChanges()).isEqualTo(SaveChoice.SAVE);
  }

  @Test
  void leavingWithoutSavingDiscards() {
    assertThat(answering(0).askSaveChanges()).isEqualTo(SaveChoice.DISCARD);
  }

  @Test
  void quittingAfterAnUnexpectedErrorShutsDown() {
    assertThat(answering(0).showUnexpectedError("m", "d")).isEqualTo(ErrorChoice.SHUT_DOWN);
  }

  @Test
  void closingAfterAnUnexpectedErrorKeepsPlaying() {
    assertThat(answering(1).showUnexpectedError("m", "d")).isEqualTo(ErrorChoice.CLOSE);
  }

  @Test
  void confirmsReplacingWithTheFirstButton() {
    assertThat(answering(0).confirmReplace(new File("city.cty"))).isTrue();
  }

  @Test
  void cancelsReplacingWithTheSecondButton() {
    assertThat(answering(1).confirmReplace(new File("city.cty"))).isFalse();
  }

  @Test
  void showsAPlainErrorWithItsMessage() {
    answering(0).showError("Broken");

    assertThat(asked).extracting(PromptSpec::message).containsExactly("Broken");
  }

  @Test
  void showsInformationWithItsTitleAndText() {
    answering(0).showInformation("Secrets", "list");

    assertThat(asked)
        .extracting(PromptSpec::title, PromptSpec::message)
        .containsExactly(tuple("Secrets", "list"));
  }

  @Test
  void confirmsShuttingDown() {
    assertThat(answering(0).confirmShutdown()).isTrue();
  }
}
