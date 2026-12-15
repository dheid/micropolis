package micropolisj.presentation.client.persistence;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.prompt.UserPrompts;

/** Opening the sample cities. */
@RequiredArgsConstructor
public final class SampleCities {
  private final Supplier<City> cities;
  private final Consumer<Runnable> whilePaused;
  private final BooleanSupplier mayDiscard;
  private final BiConsumer<City, String> play;
  private final UserPrompts prompts;

  /** Lets the player pick a sample city, after offering to save the current one. */
  public void load() {
    if (mayDiscard.getAsBoolean()) {
      open(prompts);
    }
  }

  /**
   * Opens a sample city picked with the given prompts. It belongs to no file, so that saving it
   * asks for a name and the shipped city stays as it is.
   *
   * @return whether a city was opened
   */
  public boolean open(UserPrompts chooser) {
    AtomicBoolean opened = new AtomicBoolean();
    whilePaused.accept(() ->
        chooser
            .chooseSampleCity()
            .ifPresent(sample -> {
              City city = cities.get();
              sample.loadInto(city.getStorage());
              play.accept(city, sample.getTitle());
              opened.set(true);
            }));
    return opened.get();
  }
}
