package micropolisj.presentation.client.game;

import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Answers the questions before destructive actions as the test sets them. */
final class FakeDestructionPrompts implements DestructionPrompts {
  @Setter private boolean disasterConfirmed = true;

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    return disasterConfirmed;
  }

  @Override
  public boolean confirmDemolition() {
    return true;
  }
}
