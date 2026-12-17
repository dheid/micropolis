package micropolisj.presentation.client.prompt;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.text.GuiStrings;

/** Asks before something is destroyed, with the prompts of whatever dialog the front end shows. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class DialogDestructionPrompts implements DestructionPrompts {
  private static final PromptSpecs SPECS = new PromptSpecs(GuiStrings.STRINGS);

  private final PromptDialog dialog;

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    return confirm(SPECS.disaster(disaster));
  }

  @Override
  public boolean confirmDemolition() {
    return confirm(SPECS.demolition());
  }

  private boolean confirm(PromptSpec spec) {
    return PromptAnswers.isConfirmed(dialog.ask(spec));
  }
}
