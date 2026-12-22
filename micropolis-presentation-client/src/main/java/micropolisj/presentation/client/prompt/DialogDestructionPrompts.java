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
  private static final TimeTravelSpecs TIME_TRAVEL = new TimeTravelSpecs(SPECS, GuiStrings.STRINGS);

  private final PromptDialog dialog;

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return confirm(SPECS.disaster(disaster));
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return confirm(SPECS.demolition(warning));
  }

  @Override
  public CompletionStage<Boolean> confirmTimeTravel() {
    return confirm(TIME_TRAVEL.restore());
  }

  @Override
  public CompletionStage<Boolean> confirmDiscardTimeline(String branchName) {
    return confirm(TIME_TRAVEL.discard(branchName));
  }

  private CompletionStage<Boolean> confirm(PromptSpec spec) {
    return dialog.ask(spec).thenApply(PromptAnswers::isConfirmed);
  }
}
