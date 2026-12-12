package micropolisj.gui;

import micropolisj.engine.Disaster;

/** Asks the player before something is destroyed that cannot be brought back. */
interface DestructionPrompts {

  boolean confirmDisaster(Disaster disaster);

  boolean confirmDemolition();
}
