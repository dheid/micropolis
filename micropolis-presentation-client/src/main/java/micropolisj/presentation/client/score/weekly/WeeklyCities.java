package micropolisj.presentation.client.score.weekly;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.CityNames;
import micropolisj.presentation.client.newcity.NewMap;

/**
 * Founds the city of the map of a week: in the modern mode with its starting rules and without
 * disasters, which the player may switch on.
 */
@RequiredArgsConstructor
public final class WeeklyCities {
  private final Supplier<City> cities;

  /** Plays the city under its generated name. */
  private final BiConsumer<City, String> onPlay;

  /** The ids of the runs. */
  private final LongSupplier ids;

  /**
   * Founds a city on the map of the week: the returned map shows it, and playing that map plays
   * this very city, at the difficulty of the week whatever is asked for.
   */
  public NewMap map(WeeklyMap week) {
    // a new city has the disasters off
    City city = cities.get();
    RunFoundings.generateMap(city, week.seed());
    return new NewMap(
        city.getMapSource(), TerrainShares.ofTiles(city.getCityMap()), asked -> play(city, week));
  }

  private void play(City city, WeeklyMap week) {
    RunFoundings.choose(city, GameMode.MODERN, week.level());
    RunFoundings.begin(city, RunStart.WEEKLY, week.seed(), ids.getAsLong());
    onPlay.accept(city, CityNames.forMap(city.getCityMap(), Locale.getDefault()));
  }
}
