package micropolisj.presentation.client.persistence;

import java.util.List;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;

/** Begins the run of a city that a player founds or a scenario that a player starts. */
public final class NewRuns {
  private NewRuns() {}

  /**
   * Begins a run in the week the city is in, with the level, mode and rules set in it now.
   *
   * @param seed the seed that was planted in the city
   */
  public static void begin(City city, RunStart start, long seed, long id) {
    CityOptions options = city.getSettings().getOptions();
    city.getRun()
        .begin(
            new RunState(
                id,
                start,
                seed,
                city.getSimulation().time().getCityTime(),
                options.gameLevel(),
                options.mode(),
                options.rules(),
                List.of()));
  }
}
