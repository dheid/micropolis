package micropolisj.presentation.client.score.recording;

import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.CityEventSource;
import org.jspecify.annotations.Nullable;

/**
 * What the recorder keeps of the city it watches.
 *
 * @param events tells when the options changed, and tells the city from others
 * @param run the run of the city
 * @param settings the choices of the player
 * @param time dates the moves in frames
 * @param scenario the scenario the city played when it was first watched, {@code null} for none
 */
record RecordedCity(
    CityEventSource events,
    CityRun run,
    CitySettings settings,
    SimulationTime time,
    @Nullable Scenario scenario) {}
