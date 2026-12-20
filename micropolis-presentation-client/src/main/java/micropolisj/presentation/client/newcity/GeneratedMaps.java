package micropolisj.presentation.client.newcity;

import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.setting.GameLevel;

/** Generates the maps of the "new city" window, each in an empty city of its own. */
@RequiredArgsConstructor
public final class GeneratedMaps implements Supplier<NewMap> {
  private final Supplier<City> cities;
  private final Consumer<City> onPlay;

  @Override
  public NewMap get() {
    City city = cities.get();
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    return new NewMap(
        city.getMapSource(), TerrainShares.ofTiles(city.getCityMap()), level -> play(city, level));
  }

  private void play(City city, int level) {
    city.getSettings().setGameLevel(level);
    city.getBudget().setTotalFunds(GameLevel.getStartingFunds(level));
    onPlay.accept(city);
  }
}
