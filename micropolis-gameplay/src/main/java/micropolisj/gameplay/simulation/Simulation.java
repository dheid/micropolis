package micropolisj.gameplay.simulation;

/** The two roles of the running simulation: moving it forward and reading its time. */
public record Simulation(SimulationStep step, SimulationTime time) {}
