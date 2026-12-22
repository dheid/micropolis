package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.MapEffect;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.TileArea;
import org.junit.jupiter.api.Test;

/** What a film shows of the events of its city. */
class ComposeFilmEventsTest {

  private static final int ANIMATIONS = 8;

  private final ComposeFilmStudio studio = new ComposeFilmStudio();

  private List<byte[]> framesOf(EffectSwitch effect, BiConsumer<City, Film> happening) {
    City city = new City(new Random(1));
    city.getSettings().setMode(GameMode.MODERN);
    FilmRequest request =
        new FilmRequest(
            new TileArea(0, 0, 6, 6), 16, Set.of(effect), 30, LocalTime.NOON, Speed.NORMAL);
    List<byte[]> frames = new ArrayList<>();
    try (Film film = studio.open(city, request)) {
      happening.accept(city, film);
      for (int i = 0; i < ANIMATIONS; i++) {
        film.animated(frame -> frames.add(frame.clone()));
      }
    }
    return frames;
  }

  @Test
  void celebratesWithFireworks() {
    assertThat(
            framesOf(
                MapEffect.FIREWORKS,
                (city, film) ->
                    city.getCityEvents().cityMessage(MicropolisMessage.POP_2K_REACHED, null)))
        .isNotEqualTo(framesOf(MapEffect.FIREWORKS, (city, film) -> {}));
  }

  @Test
  void showsWhereAToolBuilt() {
    assertThat(
            framesOf(
                MapEffect.BUILD_FEEDBACK,
                (city, film) -> film.built(MicropolisTool.RESIDENTIAL, new CityRect(1, 1, 3, 3))))
        .isNotEqualTo(framesOf(MapEffect.BUILD_FEEDBACK, (city, film) -> {}));
  }

  @Test
  void keepsFilmingWhateverElseHappens() {
    assertThat(
            framesOf(
                MapEffect.FIREWORKS,
                (city, film) -> {
                  city.getCityEvents().fundsChanged();
                  city.getCityEvents().citySound(Sound.BUILD, new CityLocation(1, 1));
                  city.getSettings().setMode(GameMode.CLASSIC);
                }))
        .hasSize(30);
  }
}
