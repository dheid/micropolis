package micropolisj.presentation.client.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A timeline keeps the buildings of the modern mode (#398). */
class ModernTimelineFileTest {

  private static final byte[] CITY_BYTES = {1, 2, 3};

  @TempDir private Path dir;

  @Test
  void keepsAWindPlantInTheCheckpointsOfTheTimeline() throws IOException {
    City city = new City(new Random(1));
    city.getSettings().setMode(GameMode.MODERN);
    city.getCityMap().setTile(10, 10, TileConstants.DIRT);
    city.getBudget().setTotalFunds(1000);
    MicropolisTool.WIND.beginStroke(city.getToolTarget(), 10, 10).apply();

    City restored = throughATimelineFile(city);

    assertThat(restored.getCityMap().getTile(10, 10)).isEqualTo(TileConstants.WIND_PLANT);
  }

  /** A city restored from the moment of a city that went through a timeline file. */
  private City throughATimelineFile(City city) throws IOException {
    CityTimeline timeline = new CityTimeline();
    timeline.record(
        new Moment(MomentKind.YEAR, 0, 0, city.getStorage().getCheckpoints().capture()));
    Path file = dir.resolve("town.cty.history");
    TimelineFile.write(timeline, CITY_BYTES, file);
    Moment read =
        TimelineFile.read(CITY_BYTES, file)
            .orElseThrow()
            .branches()
            .getFirst()
            .moments()
            .getFirst();
    City restored = new City(new Random(2));
    restored.getStorage().getCheckpoints().restore(read.checkpoint());
    return restored;
  }
}
