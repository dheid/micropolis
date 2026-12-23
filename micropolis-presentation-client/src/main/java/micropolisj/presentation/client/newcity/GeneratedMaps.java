package micropolisj.presentation.client.newcity;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/** Generates the maps of the "new city" window, each in an empty city of its own. */
@RequiredArgsConstructor
public final class GeneratedMaps implements Supplier<NewMap> {
  private final Supplier<City> cities;
  private final Supplier<GameMode> mode;

  /** Plays the city under its generated name. */
  private final BiConsumer<City, String> onPlay;

  @Override
  public NewMap get() {
    City city = cities.get();
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    return new NewMap(
        city.getMapSource(), TerrainShares.ofTiles(city.getCityMap()), level -> play(city, level));
  }

  private void play(City city, int level) {
    city.getSettings().setMode(mode.get());
    city.getSettings().setGameLevel(level);
    city.getBudget().setTotalFunds(GameLevel.getStartingFunds(level));
    onPlay.accept(city, CityNames.forMap(city.getCityMap(), Locale.getDefault()));
  }
}
