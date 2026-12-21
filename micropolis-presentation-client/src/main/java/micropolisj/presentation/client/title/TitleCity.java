package micropolisj.presentation.client.title;

import java.util.Random;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.sample.SampleCity;

/**
 * The city that lives behind the welcome dialog: the Berlin of the sample cities, which the Berlin
 * milestone made to look its best. It is read from the game itself, never written, and no
 * simulation runs on it; whoever shows it lets go of it when the dialog closes.
 */
public final class TitleCity {
  /** The seed is arbitrary: nothing random happens to a city that is only looked at. */
  private static final long SEED = 0L;

  private TitleCity() {}

  /** Reads the city; it takes a moment, so call it off the thread of the user interface. */
  public static MapSource load() {
    City city = new City(new Random(SEED));
    SampleCity.BERLIN.loadInto(city.getStorage());
    return city.getMapSource();
  }
}
