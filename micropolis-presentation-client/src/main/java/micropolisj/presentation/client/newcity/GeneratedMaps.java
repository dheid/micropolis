package micropolisj.presentation.client.newcity;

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

/** Generates the maps of the "new city" window, each in an empty city of its own. */
@RequiredArgsConstructor
public final class GeneratedMaps implements Supplier<NewMap> {
  private final Supplier<City> cities;
  private final Supplier<GameMode> mode;

  /** Plays the city under its generated name. */
  private final BiConsumer<City, String> onPlay;

  /** The seeds of the maps and the ids of the runs, never taken from a running city. */
  private final LongSupplier numbers;

  @Override
  public NewMap get() {
    City city = cities.get();
    long seed = numbers.getAsLong();
    RunFoundings.generateMap(city, seed);
    return new NewMap(
        city.getMapSource(),
        TerrainShares.ofTiles(city.getCityMap()),
        level -> play(city, level, seed));
  }

  private void play(City city, int level, long seed) {
    RunFoundings.choose(city, mode.get(), level);
    RunFoundings.begin(city, RunStart.NEW_MAP, seed, numbers.getAsLong());
    onPlay.accept(city, CityNames.forMap(city.getCityMap(), Locale.getDefault()));
  }
}
