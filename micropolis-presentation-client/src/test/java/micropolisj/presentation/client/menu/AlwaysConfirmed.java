package micropolisj.presentation.client.menu;

import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Lets everything be destroyed. */
final class AlwaysConfirmed implements DestructionPrompts {

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    return true;
  }

  @Override
  public boolean confirmDemolition() {
    return true;
  }
}
