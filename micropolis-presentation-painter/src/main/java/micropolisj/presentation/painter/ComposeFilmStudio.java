package micropolisj.presentation.painter;

import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.FilmStudio;

/** Makes the films of the playtest with the composables of the game. */
public final class ComposeFilmStudio implements FilmStudio {

  @Override
  public Film open(City city, FilmRequest request) {
    return new ComposeFilm(city, request);
  }
}
