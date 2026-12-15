package micropolisj.presentation.client.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import micropolisj.gameplay.City;

/** Remembers the city shown and the names it was given. */
@AllArgsConstructor(access = AccessLevel.PACKAGE)
final class FakeCityHost implements CityHost {
  private City shown;

  @Getter private final List<String> names = new ArrayList<>();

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
    names.add(cityName.orElse(""));
  }
}
