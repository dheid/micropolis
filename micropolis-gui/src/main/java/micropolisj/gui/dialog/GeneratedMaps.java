package micropolisj.gui.dialog;

import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.generation.MapGenerator;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.render.MapSource;

/** Generates the maps of the "new city" window, each in an empty city of its own. */
@RequiredArgsConstructor
public final class GeneratedMaps implements Supplier<NewMap> {
  private final Supplier<Micropolis> cities;
  private final Consumer<Micropolis> onPlay;

  @Override
  public NewMap get() {
    Micropolis city = cities.get();
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    return new NewMap(MapSource.from(city), level -> play(city, level));
  }

  private void play(Micropolis city, int level) {
    city.getSettings().setGameLevel(level);
    city.getBudget().setTotalFunds(GameLevel.getStartingFunds(level));
    onPlay.accept(city);
  }
}
