package micropolisj.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.generation.MapGenerator;
import micropolisj.engine.map.MapState;
import micropolisj.playtest.picture.CityPainter;
import micropolisj.playtest.picture.PictureRequest;
import micropolisj.playtest.picture.PictureView;
import micropolisj.playtest.picture.Tile;
import micropolisj.playtest.picture.TileArea;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What painting leaves of the city. */
class PaintedCityTest {

  private final CityPainter painter = new SwingCityPainter();

  private static Micropolis city() {
    Micropolis city = new Micropolis(new Random(42));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(42);
    return city;
  }

  private static PictureRequest request(PictureView view, @Nullable Tile mark) {
    return new PictureRequest(
        view,
        new TileArea(10, 10, 30, 20),
        8,
        MapState.ALL,
        mark,
        List.of(MicropolisMessage.MONSTER_REPORT),
        Locale.US);
  }

  private ReleaseProbe paintedAndDiscarded(PictureRequest request) throws IOException {
    Micropolis city = city();
    painter.paint(city, request);
    return new ReleaseProbe(city);
  }

  // Swing's look and feel holds on to what it painted last, so another city is painted first
  @ParameterizedTest
  @EnumSource(PictureView.class)
  void letsGoOfThePaintedCityForTheNextOne(PictureView view) throws IOException {
    PictureRequest request = request(view, new Tile(12, 13));
    ReleaseProbe probe = paintedAndDiscarded(request);

    painter.paint(city(), request);

    assertThat(probe.isReleased()).isTrue();
  }

  @Test
  void leavesTheBudgetOfTheCityAsItIs() throws IOException {
    Micropolis city = city();
    city.getBudget().setCityTax(9);
    city.getBudget().setRoadPercent(0.505);

    painter.paint(city, request(PictureView.BUDGET, null));

    assertThat(city.getBudget().getRoadPercent()).isEqualTo(0.505);
  }

  @Test
  void leavesTheSimulationOfTheCityAsItIs() throws IOException {
    Micropolis city = city();
    city.getCityMap().setTile(2, 2, (char) 244);
    int before = city.getOverlays().center().getCenterX();

    painter.paint(city, request(PictureView.MINIMAP, null));

    assertThat(city.getOverlays().center().getCenterX()).isEqualTo(before);
  }
}
