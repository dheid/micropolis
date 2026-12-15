package micropolisj.presentation.window;

import java.awt.Component;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DestructionPrompts;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.prompt.ConfirmationPrompt;

/** Asks with dialogs on top of a window before something is destroyed. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingDestructionPrompts implements DestructionPrompts {
  private final Component parent;

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    return ConfirmationPrompt.disaster(GuiStrings.STRINGS, disaster).confirm(parent);
  }

  @Override
  public boolean confirmDemolition() {
    return ConfirmationPrompt.demolition(GuiStrings.STRINGS).confirm(parent);
  }
}
