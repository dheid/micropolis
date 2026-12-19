package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.text.GuiStrings;

/** Asks before something is destroyed, with the prompts of whatever dialog the front end shows. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class DialogDestructionPrompts implements DestructionPrompts {
  private static final PromptSpecs SPECS = new PromptSpecs(GuiStrings.STRINGS);
  private static final CheckpointSpecs CHECKPOINT = new CheckpointSpecs(SPECS, GuiStrings.STRINGS);

  private final PromptDialog dialog;

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return confirm(SPECS.disaster(disaster));
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition() {
    return confirm(SPECS.demolition());
  }

  @Override
  public CompletionStage<Boolean> confirmCheckpointRestore() {
    return confirm(CHECKPOINT.restore());
  }

  private CompletionStage<Boolean> confirm(PromptSpec spec) {
    return dialog.ask(spec).thenApply(PromptAnswers::isConfirmed);
  }
}
