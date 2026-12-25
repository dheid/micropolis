package micropolisj.presentation.client.persistence;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.scenario.ShippedScenario;

/** Starting the scenarios of the original. */
@RequiredArgsConstructor
public final class ScenarioCities {
  private final Supplier<City> cities;
  private final SimulationPause simulation;
  private final Supplier<CompletionStage<Boolean>> mayDiscard;
  private final BiConsumer<City, Scenario> play;
  private final ScenarioChooser prompts;

  /** The seeds and the ids of the runs, never taken from a running city. */
  private final LongSupplier numbers;

  /**
   * Lets the player pick a scenario, after offering to save the current city.
   *
   * @return whether a scenario was started, once the player has decided
   */
  public CompletionStage<Boolean> load() {
    return mayDiscard
        .get()
        .thenCompose(discard -> discard ? open(prompts) : CompletableFuture.completedStage(false));
  }

  /**
   * Starts a scenario picked with the given prompts. Its city belongs to no file, so that saving it
   * asks for a name and the shipped city stays as it is.
   *
   * @return whether a scenario was started, once the player has picked one or none
   */
  public CompletionStage<Boolean> open(ScenarioChooser chooser) {
    return simulation.pausedUntil(() ->
        chooser
            .chooseScenario()
            .thenApply(chosen -> {
              chosen.ifPresent(this::start);
              return chosen.isPresent();
            }));
  }

  private void start(Scenario scenario) {
    City city = cities.get();
    ShippedScenario.startIn(city.getStorage(), scenario);
    long seed = numbers.getAsLong();
    city.getRun().plant(seed);
    RunFoundings.begin(city, RunStart.SCENARIO, seed, numbers.getAsLong());
    play.accept(city, scenario);
  }
}
