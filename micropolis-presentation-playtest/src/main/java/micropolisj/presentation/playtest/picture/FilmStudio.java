package micropolisj.presentation.playtest.picture;

import micropolisj.gameplay.City;

/**
 * Makes films of a city. Like the {@link CityPainter} this is a service of the front end, because
 * the engine has no graphics of its own.
 */
@FunctionalInterface
public interface FilmStudio {

  /** Starts a film of the city. Filming never changes the city. */
  Film open(City city, FilmRequest request);
}
