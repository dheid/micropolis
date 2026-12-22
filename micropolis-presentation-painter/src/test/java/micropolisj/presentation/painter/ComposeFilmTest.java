package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** The films of the playtest, drawn by the composables of the game. */
class ComposeFilmTest {

  private static final int TILE = 16;
  private static final int EDGE_TILES = 4;

  private final ComposeFilmStudio studio = new ComposeFilmStudio();

  private static FilmRequest request(Speed speed) {
    return new FilmRequest(
        new TileArea(0, 0, EDGE_TILES, EDGE_TILES), TILE, Set.of(), 30, LocalTime.NOON, speed);
  }

  private List<byte[]> framesOf(Speed speed, int animations) {
    List<byte[]> frames = new ArrayList<>();
    try (Film film = studio.open(new City(new Random(1)), request(speed))) {
      for (int i = 0; i < animations; i++) {
        film.animated(frame -> frames.add(frame.clone()));
      }
    }
    return frames;
  }

  @Test
  void showsTheTimeOfOneAnimationAtTheSpeedOfTheGame() {
    // eight animations of 125 ms are one second
    assertThat(framesOf(Speed.NORMAL, 8)).hasSize(30);
  }

  @Test
  void handsOutPicturesOfTheSection() {
    assertThat(framesOf(Speed.NORMAL, 1))
        .allSatisfy(frame -> assertThat(frame).hasSize(EDGE_TILES * TILE * EDGE_TILES * TILE * 4));
  }

  @Test
  void letsGoOfTheCityWhenItIsClosed() {
    assertThat(filmedCity().isReleased()).isTrue();
  }

  private ReleaseProbe filmedCity() {
    City city = new City(new Random(1));
    try (Film film = studio.open(city, request(Speed.FAST))) {
      film.animated(frame -> {});
    }
    return new ReleaseProbe(city);
  }
}
