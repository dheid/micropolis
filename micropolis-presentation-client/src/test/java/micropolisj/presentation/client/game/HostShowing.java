package micropolisj.presentation.client.game;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityHost;

/** Shows one city and keeps the one played last. */
@AllArgsConstructor(access = AccessLevel.PACKAGE)
final class HostShowing implements CityHost {
  private City shown;

  @Override
  public City city() {
    return shown;
  }

  @Override
  public void play(City city) {
    shown = city;
  }

  @Override
  public void named(Optional<String> cityName) {
    // The name is not shown in these tests.
  }
}
