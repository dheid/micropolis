package micropolisj.gameplay.simulation;

/** Moves the simulation of a city forward. */
@FunctionalInterface
public interface SimulationStep {

  /** Advances one animation frame; the front end calls this periodically. */
  void animate();
}
