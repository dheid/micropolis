package micropolisj.presentation.client.score.recording;

import java.util.Optional;
import java.util.function.Supplier;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.view.CityEventSource;

/**
 * What the recorder keeps of the city it watches.
 *
 * @param events tells when the options changed, and tells the city from others
 * @param run the run of the city, empty for a city without one
 * @param options the choices of the player
 */
record RecordedCity(
    CityEventSource events, Supplier<Optional<RunState>> run, Supplier<CityOptions> options) {}
