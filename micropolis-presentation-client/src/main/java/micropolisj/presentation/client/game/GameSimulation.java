package micropolisj.presentation.client.game;

import micropolisj.presentation.client.persistence.SimulationPause;

/** The simulation as the menus control it: stopped and started around a change of the speed. */
public interface GameSimulation extends SimulationPause {

  /** Halts the simulation until {@link #start()}. */
  void stop();

  /** Lets the simulation run again at the speed the city has. */
  void start();
}
