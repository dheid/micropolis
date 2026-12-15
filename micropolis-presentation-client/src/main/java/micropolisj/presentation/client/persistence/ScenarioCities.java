package micropolisj.presentation.client.persistence;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.scenario.ShippedScenario;

/** Starting the scenarios of the original. */
@RequiredArgsConstructor
public final class ScenarioCities {
  private final Supplier<City> cities;
  private final Consumer<Runnable> whilePaused;
  private final BooleanSupplier mayDiscard;
  private final BiConsumer<City, Scenario> play;
  private final ScenarioChooser prompts;

  /** Lets the player pick a scenario, after offering to save the current city. */
  public void load() {
    if (mayDiscard.getAsBoolean()) {
      open(prompts);
    }
  }

  /**
   * Starts a scenario picked with the given prompts. Its city belongs to no file, so that saving it
   * asks for a name and the shipped city stays as it is.
   *
   * @return whether a scenario was started
   */
  public boolean open(ScenarioChooser chooser) {
    AtomicBoolean opened = new AtomicBoolean();
    whilePaused.accept(() ->
        chooser
            .chooseScenario()
            .ifPresent(scenario -> {
              City city = cities.get();
              ShippedScenario.startIn(city.getStorage(), scenario);
              play.accept(city, scenario);
              opened.set(true);
            }));
    return opened.get();
  }
}
