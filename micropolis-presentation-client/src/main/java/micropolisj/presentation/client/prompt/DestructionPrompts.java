package micropolisj.presentation.client.prompt;

import micropolisj.engine.Disaster;

/** Asks the player before something is destroyed that cannot be brought back. */
public interface DestructionPrompts {

  boolean confirmDisaster(Disaster disaster);

  boolean confirmDemolition();
}
