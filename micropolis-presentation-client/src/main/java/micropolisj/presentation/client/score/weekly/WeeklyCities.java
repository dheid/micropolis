package micropolisj.presentation.client.score.weekly;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.CityNames;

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

  /** Founds a new city on the map of the week and plays it. */
  public void play(WeeklyMap week) {
    // a new city has the disasters off
    City city = cities.get();
    RunFoundings.generateMap(city, week.seed());
    RunFoundings.choose(city, GameMode.MODERN, week.level());
    RunFoundings.begin(city, RunStart.WEEKLY, week.seed(), ids.getAsLong());
    onPlay.accept(city, CityNames.forMap(city.getCityMap(), Locale.getDefault()));
  }
}
