package micropolisj.gui;

import java.awt.Component;
import micropolisj.engine.Disaster;
import micropolisj.gui.prompt.ConfirmationPrompt;
import micropolisj.gui.prompt.DestructionPrompts;
import micropolisj.gui.text.GuiStrings;

/** Asks with dialogs on top of a window before something is destroyed. */
final class SwingDestructionPrompts implements DestructionPrompts {
  private final Component parent;

  SwingDestructionPrompts(Component parent) {
    this.parent = parent;
  }

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    return ConfirmationPrompt.disaster(GuiStrings.STRINGS, disaster).confirm(parent);
  }

  @Override
  public boolean confirmDemolition() {
    return ConfirmationPrompt.demolition(GuiStrings.STRINGS).confirm(parent);
  }
}
