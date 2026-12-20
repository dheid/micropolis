package micropolisj.presentation.client.newcity;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;

/**
 * Creates the empty cities of the game in the mode the player chose for new ones; a city that is
 * loaded into one takes the mode of its file.
 */
@RequiredArgsConstructor
public final class NewCities implements Supplier<City> {
  private final Supplier<City> empty;
  private final Supplier<GameMode> mode;

  @Override
  public City get() {
    City city = empty.get();
    city.getSettings().setMode(mode.get());
    return city;
  }
}
