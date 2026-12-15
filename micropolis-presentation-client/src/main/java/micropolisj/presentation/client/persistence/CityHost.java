package micropolisj.presentation.client.persistence;

import java.util.Optional;
import micropolisj.gameplay.City;

/** The part of the game that shows the city being played. */
public interface CityHost {
  City city();

  void play(City city);

  /** Shows the name of the city, or that it has none yet. */
  void named(Optional<String> cityName);
}
