package micropolisj.presentation.painter;

import java.util.function.Consumer;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.maplook.FireworkShow;
import micropolisj.presentation.compose.film.FilmShot;
import micropolisj.presentation.compose.film.MapFilm;
import micropolisj.presentation.compose.picture.MapSection;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.TileArea;
import org.jspecify.annotations.Nullable;

/** A film of the city as the window would show it, with its fireworks and its mood. */
final class ComposeFilm implements Film, CityListener {

  private final City city;
  private final MapFilm film;
  private final int millisPerAnimation;
  private final int animationsPerTick;
  private int animations;

  ComposeFilm(City city, FilmRequest request) {
    this.city = city;
    TileArea area = request.area();
    animationsPerTick = request.speed().getSimStepsPerUpdate();
    millisPerAnimation = request.speed().getAnimationDelay() / animationsPerTick;
    film =
        new MapFilm(
            city.getMapSource(),
            new FilmShot(
                new MapSection(area.x(), area.y(), area.width(), area.height(), request.tileSize()),
                request.effects(),
                city.getSettings().getOptions().mode(),
                request.framesPerSecond(),
                request.time(),
                request.speed().getAnimationDelay()));
    city.getCityEvents().subscribe(this);
  }

  @Override
  public void animated(Consumer<byte[]> frames) {
    animations++;
    if (animations % animationsPerTick == 0) {
      film.animated(city.getEvaluation().getCityScore());
    }
    film.roll(millisPerAnimation, frames);
  }

  @Override
  public void built(MicropolisTool tool, CityRect area) {
    film.built(tool, area);
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (FireworkShow.celebrates(message)) {
      film.celebrate();
    }
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // a film has no sound
  }

  @Override
  public void fundsChanged() {
    // the map shows no funds
  }

  @Override
  public void optionsChanged() {
    // a film keeps the options it was started with
  }

  @Override
  public void close() {
    city.getCityEvents().unsubscribe(this);
    film.close();
  }
}
