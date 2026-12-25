package micropolisj.presentation.playtest.verify;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.score.recording.MoveRecorder;

/**
 * The cities a run starts from, founded as the game founds them, and the recorders that watch them.
 */
final class Foundings {

  /** The seed of the map of a new city; the same seed founds the same map in every replay. */
  static final long NEW_MAP_SEED = 23;

  /** The number of the run on a new map, as the replays of the tests number it. */
  static final long NEW_MAP_RUN_ID = 7;

  /** The number of the run of a scenario, as the game numbers its runs. */
  static final long RUN_ID = 13;

  /** The seed of the run of the scenario; the replay founds the scenario with it. */
  static final long SCENARIO_SEED = 12;

  private Foundings() {}

  /**
   * A new city on the map of {@link #NEW_MAP_SEED}, founded as the replay founds it, so that the
   * recorded moves give the same city when they are played again.
   */
  static PlayedCity newMap() {
    City city = new City(new Random(0));
    RunFoundings.generateMap(city, NEW_MAP_SEED);
    RunFoundings.choose(city, GameMode.MODERN, 0);
    Set<CityRule> rules = Set.copyOf(GameMode.MODERN.startingRules());
    for (CityRule rule :
        Sets.symmetricDifference(city.getSettings().getOptions().rules(), rules).immutableCopy()) {
      city.getSettings().switchRule(rule, rules.contains(rule));
    }
    RunFoundings.begin(city, RunStart.NEW_MAP, NEW_MAP_SEED, NEW_MAP_RUN_ID);
    MoveRecorder recorder = new MoveRecorder();
    watch(city, recorder);
    return new PlayedCity(city, recorder);
  }

  /** The scenario of Bern, started as the game starts it, and watched. */
  static PlayedCity scenario() {
    City city = new City(new Random(0));
    ShippedScenario.startIn(city.getStorage(), Scenario.BERN);
    city.getRun().plant(SCENARIO_SEED);
    RunFoundings.begin(city, RunStart.SCENARIO, SCENARIO_SEED, RUN_ID);
    MoveRecorder recorder = new MoveRecorder();
    watch(city, recorder);
    return new PlayedCity(city, recorder);
  }

  /** Lets the recorder watch the city, which starts the log of a run that was founded here. */
  static void watch(City city, MoveRecorder recorder) {
    recorder.follow(
        city.getCityEvents(),
        city.getRun(),
        city.getSettings(),
        city.getSimulation().time(),
        city.getEvaluation().getScenario());
  }
}
