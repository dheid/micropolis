package micropolisj.gui;

import java.awt.Component;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Disaster;
import micropolisj.gui.prompt.ConfirmationPrompt;
import micropolisj.presentation.client.prompt.DestructionPrompts;
import micropolisj.presentation.client.text.GuiStrings;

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
