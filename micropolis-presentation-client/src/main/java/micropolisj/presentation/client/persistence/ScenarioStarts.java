package micropolisj.presentation.client.persistence;

import java.util.function.LongSupplier;
import micropolisj.presentation.client.prompt.ScenarioChooser;

/**
 * What starting a scenario takes from the front end.
 *
 * @param chooser lets the player pick the scenario
 * @param numbers the seeds and the ids of the runs
 */
public record ScenarioStarts(ScenarioChooser chooser, LongSupplier numbers) {}
