package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.text.GuiStrings;

/** Offers a newer release with the prompts of whatever dialog the front end shows. */
@RequiredArgsConstructor
public final class DialogReleasePrompts implements ReleasePrompts {
  private static final ReleasePromptSpecs SPECS = new ReleasePromptSpecs(GuiStrings.STRINGS);

  private final PromptDialog dialog;

  @Override
  public CompletionStage<Boolean> confirmOpenRelease(String version) {
    return dialog.ask(SPECS.newRelease(version)).thenApply(PromptAnswers::isConfirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmStartupChecks() {
    return dialog.ask(SPECS.updateConsent()).thenApply(PromptAnswers::isConfirmed);
  }
}
