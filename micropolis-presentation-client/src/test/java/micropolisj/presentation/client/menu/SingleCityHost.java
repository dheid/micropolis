package micropolisj.presentation.client.menu;

import java.util.Optional;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityHost;

/** Shows the city that was played last. */
final class SingleCityHost implements CityHost {
  private City shown;

  SingleCityHost(City first) {
    shown = first;
  }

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
    // the caption is of no interest here
  }
}
