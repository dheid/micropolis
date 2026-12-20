package micropolisj.presentation.client.history;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityHost;

/** A front end that keeps playing one city. */
@RequiredArgsConstructor
final class SameCityHost implements CityHost {

  private final City played;

  @Override
  public City city() {
    return played;
  }

  @Override
  public void play(City next) {
    // the tests look at the city itself
  }

  @Override
  public void named(Optional<String> cityName) {
    // no title here
  }
}
