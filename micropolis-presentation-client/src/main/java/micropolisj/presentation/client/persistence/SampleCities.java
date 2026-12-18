package micropolisj.presentation.client.persistence;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.sample.SampleCity;

/** Opening the sample cities. */
@RequiredArgsConstructor
public final class SampleCities {
  private final Supplier<City> cities;
  private final SimulationPause simulation;
  private final Supplier<CompletionStage<Boolean>> mayDiscard;
  private final BiConsumer<City, String> play;
  private final UserPrompts prompts;

  /**
   * Lets the player pick a sample city, after offering to save the current one.
   *
   * @return whether a city was opened, once the player has decided
   */
  public CompletionStage<Boolean> load() {
    return mayDiscard
        .get()
        .thenCompose(discard -> discard ? open(prompts) : CompletableFuture.completedStage(false));
  }

  /**
   * Opens a sample city picked with the given prompts. It belongs to no file, so that saving it
   * asks for a name and the shipped city stays as it is.
   *
   * @return whether a city was opened, once the player has picked one or none
   */
  public CompletionStage<Boolean> open(UserPrompts chooser) {
    return simulation.pausedUntil(() ->
        chooser
            .chooseSampleCity()
            .thenApply(chosen -> {
              chosen.ifPresent(this::playSample);
              return chosen.isPresent();
            }));
  }

  private void playSample(SampleCity sample) {
    City city = cities.get();
    sample.loadInto(city.getStorage());
    play.accept(city, sample.getTitle());
  }
}
